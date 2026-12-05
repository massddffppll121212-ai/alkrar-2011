package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiAdvisorRepository
import com.example.data.CampaignStorage
import com.example.data.GameDataRepository
import com.example.data.InMemoryCampaignStorage
import com.example.data.PersistedCampaignState
import com.example.domain.ActionPreset
import com.example.domain.AiAdvisorState
import com.example.domain.AppPage
import com.example.domain.BudgetPolicy
import com.example.domain.CampaignEndingInfo
import com.example.domain.ChronicleCategory
import com.example.domain.ChronicleEntryItem
import com.example.domain.CityControlStatus
import com.example.domain.CityProjectTemplate
import com.example.domain.CommandActionId
import com.example.domain.CrisisOption
import com.example.domain.DecisionEvalState
import com.example.domain.GovernanceStats
import com.example.domain.SuddenCrisis
import com.example.domain.YemenMapCity
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class GameUiState(
  val currentPage: AppPage = AppPage.MAIN_HOME,
  val campaignId: String = "",
  val isCloudLoading: Boolean = true,
  val isSavingCloud: Boolean = false,
  val cloudErrorMessage: String? = null,
  val isMapVisible: Boolean = true,
  val mapCities: List<YemenMapCity> = GameDataRepository.yemenMapCities,
  val selectedCity: YemenMapCity? = null,
  val stats: GovernanceStats = GovernanceStats(),
  val openPopupId: CommandActionId? = null,
  val quickInspectId: CommandActionId? = null,
  val actionFeedbackMessage: String? = null,
  val statusBannerMessage: String? = null,
  val aiSearchQuery: String = "",
  val aiAdvisorState: AiAdvisorState = AiAdvisorState.Idle,
  val showDecisionDialog: Boolean = false,
  val decisionInputText: String = "",
  val decisionEvalState: DecisionEvalState = DecisionEvalState.Idle,
  val activeCrisis: SuddenCrisis? = null,
  val showCrisisDialog: Boolean = false,
  val showBudgetDialog: Boolean = false,
  val chronicleEntries: List<ChronicleEntryItem> = emptyList(),
  val showChronicleDialog: Boolean = false,
  val endingInfo: CampaignEndingInfo? = null,
)

class GameViewModel(
  private val campaignStorage: CampaignStorage = InMemoryCampaignStorage(),
  private val aiRepository: AiAdvisorRepository = AiAdvisorRepository(),
  private val currentUserId: String = "local_preview",
) : ViewModel() {

  private val _uiState = MutableStateFlow(GameUiState())
  val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

  private var cityControllers: Map<String, CityControlStatus> =
    GameDataRepository.initialCityControllers
  private var builtProjectKeys: List<String> = emptyList()
  private var chronicleObserverJob: Job? = null
  private var observedCampaignId: String? = null
  private var seedInFlight = false

  init {
    startObservingCloudState()
  }

  private fun startObservingCloudState() {
    if (currentUserId.isBlank()) {
      _uiState.update { it.copy(isCloudLoading = false) }
      return
    }
    viewModelScope.launch {
      campaignStorage
        .observeLatestCampaign(currentUserId)
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val rootError = firestoreError ?: error
          _uiState.update {
            it.copy(
              isCloudLoading = false,
              cloudErrorMessage = rootError.localizedMessage ?: "تعذر تحميل بيانات الحملة من ذاكرة الهاتف.",
            )
          }
        }
        .collect { persisted ->
          if (persisted == null) {
            if (!seedInFlight) {
              seedInFlight = true
              createInitialOrNewCampaign(isReset = false)
            }
          } else {
            applyPersistedState(persisted)
            if (observedCampaignId != persisted.campaignId) {
              observedCampaignId = persisted.campaignId
              startObservingChronicle(persisted.campaignId)
            }
          }
        }
    }
  }

  private fun startObservingChronicle(campaignId: String) {
    chronicleObserverJob?.cancel()
    chronicleObserverJob =
      viewModelScope.launch {
        campaignStorage
          .observeChronicle(currentUserId, campaignId)
          .catch { error ->
            val firestoreError =
              generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            _uiState.update {
              it.copy(
                cloudErrorMessage =
                  rootError.localizedMessage ?: "تعذر مزامنة سجل القرارات في ذاكرة الهاتف."
              )
            }
          }
          .collect { entries ->
            _uiState.update { it.copy(chronicleEntries = entries) }
          }
      }
  }

  private fun applyPersistedState(persisted: PersistedCampaignState) {
    cityControllers =
      if (persisted.cityControllers.isEmpty()) GameDataRepository.initialCityControllers
      else persisted.cityControllers
    builtProjectKeys = persisted.builtProjectKeys
    val cities = GameDataRepository.buildMapCities(cityControllers, builtProjectKeys)
    val selectedId = _uiState.value.selectedCity?.id
    val updatedSelected = selectedId?.let { id -> cities.firstOrNull { it.id == id } }
    val crisis = GameDataRepository.findCrisisById(persisted.pendingCrisisId)
    val ending =
      persisted.stats.endingCode?.let { GameDataRepository.endingInfoForCode(it, persisted.stats) }
        ?: if (persisted.stats.campaignStatus == "ENDED") {
          GameDataRepository.evaluateCampaignEnding(persisted.stats, cities)
        } else {
          null
        }

    _uiState.update {
      it.copy(
        campaignId = persisted.campaignId,
        isCloudLoading = false,
        cloudErrorMessage = null,
        stats = persisted.stats,
        mapCities = cities,
        selectedCity = updatedSelected,
        activeCrisis = crisis,
        endingInfo = ending,
      )
    }
  }

  fun toggleMap() {
    _uiState.update { it.copy(isMapVisible = !it.isMapVisible, selectedCity = null) }
  }

  fun selectMapCity(city: YemenMapCity) {
    _uiState.update { state ->
      val fresh = state.mapCities.firstOrNull { it.id == city.id } ?: city
      state.copy(selectedCity = fresh)
    }
  }

  fun dismissMapCity() {
    _uiState.update { it.copy(selectedCity = null) }
  }

  fun openSecondPage() {
    _uiState.update {
      it.copy(
        currentPage = AppPage.ALL_MINISTRIES,
        quickInspectId = null,
      )
    }
  }

  fun returnToHomePage() {
    _uiState.update {
      it.copy(
        currentPage = AppPage.MAIN_HOME,
        quickInspectId = null,
      )
    }
  }

  fun onButtonClick(id: CommandActionId) {
    if (id == CommandActionId.TAKE_DECISION) {
      openDecisionDialog()
    } else {
      _uiState.update {
        it.copy(
          openPopupId = id,
          quickInspectId = null,
          actionFeedbackMessage = null,
        )
      }
    }
  }

  fun closePopup() {
    _uiState.update { it.copy(openPopupId = null, actionFeedbackMessage = null) }
  }

  fun onButtonLongPress(id: CommandActionId) {
    _uiState.update { it.copy(quickInspectId = id) }
  }

  fun dismissQuickInspect() {
    _uiState.update { it.copy(quickInspectId = null) }
  }

  fun dismissStatusBanner() {
    _uiState.update { it.copy(statusBannerMessage = null, cloudErrorMessage = null) }
  }

  fun openCrisisDialog() {
    if (_uiState.value.activeCrisis != null) {
      _uiState.update { it.copy(showCrisisDialog = true) }
    }
  }

  fun dismissCrisisDialog() {
    _uiState.update { it.copy(showCrisisDialog = false) }
  }

  fun openChronicleDialog() {
    _uiState.update { it.copy(showChronicleDialog = true) }
  }

  fun dismissChronicleDialog() {
    _uiState.update { it.copy(showChronicleDialog = false) }
  }

  fun openBudgetDialog() {
    _uiState.update { it.copy(showBudgetDialog = true) }
  }

  fun dismissBudgetDialog() {
    _uiState.update { it.copy(showBudgetDialog = false) }
  }

  // الخطوة 1: التقدم للشهر التالي + إطلاق الأزمات المفاجئة
  fun advanceNextMonth() {
    val state = _uiState.value
    if (state.endingInfo != null) return
    if (state.activeCrisis != null) {
      _uiState.update {
        it.copy(
          showCrisisDialog = true,
          statusBannerMessage = "يرجى حسم الأزمة الطارئة الحالية قبل الانتقال للشهر التالي.",
        )
      }
      return
    }

    val current = state.stats
    val nextMonth = (current.monthNumber + 1).coerceAtMost(120)
    val nextLabel = GameDataRepository.formatMonthLabel(nextMonth)
    val netBudget = current.monthlyIncomeMillions - current.monthlyExpenseMillions
    val newTreasury = (current.treasuryMillions + netBudget).coerceAtLeast(0)

    val serviceHealthAvg = (current.electricityPercent + current.waterPercent + current.healthPercent) / 3
    val serviceStabilityDrift = if (serviceHealthAvg >= 60) 1 else if (serviceHealthAvg < 45) -2 else 0
    val newStability = (current.stabilityPercent + serviceStabilityDrift).coerceIn(0, 100)
    val newSatisfaction = (current.satisfactionPercent + serviceStabilityDrift).coerceIn(0, 100)
    val newEarned = ((current.earnedMillions + current.monthlyIncomeMillions / 1000.0) * 100.0).roundToInt() / 100.0
    val newSpent = ((current.spentMillions + current.monthlyExpenseMillions / 1000.0) * 100.0).roundToInt() / 100.0

    val updatedStats =
      current.copy(
        monthNumber = nextMonth,
        monthLabel = nextLabel,
        treasuryMillions = newTreasury,
        dailyIncomeMillions = (current.monthlyIncomeMillions / 30).coerceAtLeast(1),
        stabilityPercent = newStability,
        satisfactionPercent = newSatisfaction,
        earnedMillions = newEarned,
        spentMillions = newSpent,
      )

    val triggeredCrisis = GameDataRepository.pickCrisisForMonth(nextMonth, updatedStats)
    val netStr = if (netBudget >= 0) "+$netBudget" else "$netBudget"

    commitStateMutation(
      newStats = updatedStats,
      newCrisis = triggeredCrisis,
      openCrisisNow = triggeredCrisis != null,
      statusBanner =
        if (triggeredCrisis != null) {
          "بدأ شهر $nextLabel (${netStr} مليون) • طرأت: ${triggeredCrisis.title}"
        } else {
          "بدأ شهر $nextLabel • صافي الخزينة الشهري: $netStr مليون"
        },
      chronicleCategory = ChronicleCategory.MONTH,
      chronicleTitle = "تقرير شهر $nextLabel",
      chronicleSummary =
        if (triggeredCrisis != null) {
          "تم التحصيل الشهري وظهرت أزمة طارئة: ${triggeredCrisis.title}."
        } else {
          "استقرت الميزانية الشهرية بصافي $netStr مليون."
        },
      chronicleImpact = "الخزينة ${updatedStats.treasuryMillions} مليون • الشهر $nextMonth",
    )
  }

  fun resolveCrisisOption(option: CrisisOption) {
    val state = _uiState.value
    if (state.endingInfo != null) return
    val crisis = state.activeCrisis ?: return
    val current = state.stats

    val newTreasury = (current.treasuryMillions + option.treasuryDelta).coerceAtLeast(0)
    val newStability = (current.stabilityPercent + option.stabilityDelta).coerceIn(0, 100)
    val newSatisfaction = (current.satisfactionPercent + option.satisfactionDelta).coerceIn(0, 100)
    val newPeace = (current.peacePercent + option.peaceDelta).coerceIn(0, 100)
    val newMilitary = (current.militaryReadinessPercent + option.militaryDelta).coerceIn(0, 100)
    val newElectricity = (current.electricityPercent + option.electricityDelta).coerceIn(0, 100)
    val newWater = (current.waterPercent + option.waterDelta).coerceIn(0, 100)
    val newSecurity = (current.securityPercent + option.securityDelta).coerceIn(0, 100)
    val newHealth = (current.healthPercent + option.healthDelta).coerceIn(0, 100)

    val spentAdd = if (option.treasuryDelta < 0) (-option.treasuryDelta) / 1000.0 else 0.0
    val earnedAdd = if (option.treasuryDelta > 0) option.treasuryDelta / 1000.0 else 0.0
    val newSpent = ((current.spentMillions + spentAdd) * 100.0).roundToInt() / 100.0
    val newEarned = ((current.earnedMillions + earnedAdd) * 100.0).roundToInt() / 100.0
    val successBoost = if (option.stabilityDelta + option.satisfactionDelta >= 0) 2 else -2
    val newSuccess = (current.successRatePercent + successBoost).coerceIn(0, 100)

    val updatedStats =
      current.copy(
        treasuryMillions = newTreasury,
        stabilityPercent = newStability,
        satisfactionPercent = newSatisfaction,
        peacePercent = newPeace,
        militaryReadinessPercent = newMilitary,
        electricityPercent = newElectricity,
        waterPercent = newWater,
        securityPercent = newSecurity,
        healthPercent = newHealth,
        spentMillions = newSpent,
        earnedMillions = newEarned,
        successRatePercent = newSuccess,
      )

    val impact = buildString {
      if (option.treasuryDelta != 0) append("الخزينة ${formatSigned(option.treasuryDelta)}م ")
      if (option.stabilityDelta != 0) append("• الاستقرار ${formatSigned(option.stabilityDelta)}% ")
      if (option.satisfactionDelta != 0) append("• الشعب ${formatSigned(option.satisfactionDelta)}% ")
      if (option.peaceDelta != 0) append("• السلام ${formatSigned(option.peaceDelta)}%")
    }.ifBlank { "تمت معالجة الأزمة" }

    _uiState.update { it.copy(showCrisisDialog = false) }
    commitStateMutation(
      newStats = updatedStats,
      newCrisis = null,
      statusBanner = option.outcomeSummary,
      chronicleCategory = ChronicleCategory.CRISIS,
      chronicleTitle = "${crisis.title}: ${option.title}",
      chronicleSummary = option.outcomeSummary,
      chronicleImpact = impact.trim(),
    )
  }

  // الخطوة 2: ربط الخريطة بالحرب والمفاوضات والمشاريع المحلية
  fun launchMilitaryOperationOnCity(cityId: String) {
    val state = _uiState.value
    if (state.endingInfo != null) return
    val targetCity = state.mapCities.firstOrNull { it.id == cityId } ?: return
    if (targetCity.controller == CityControlStatus.STATE) {
      _uiState.update {
        it.copy(actionFeedbackMessage = "${targetCity.name} تحت سيطرة الدولة بالفعل.")
      }
      return
    }

    val current = state.stats
    val cost = 180
    if (current.treasuryMillions < cost) {
      _uiState.update {
        it.copy(
          actionFeedbackMessage = "الرصيد غير كافٍ للتحرك العسكري (المطلوب $cost مليون).",
          statusBannerMessage = "الرصيد غير كافٍ لتنفيذ العملية العسكرية في ${targetCity.name}.",
        )
      }
      return
    }

    val nextControl =
      when (targetCity.controller) {
        CityControlStatus.OPPOSITION -> CityControlStatus.CONTESTED
        CityControlStatus.CONTESTED -> CityControlStatus.STATE
        CityControlStatus.STATE -> CityControlStatus.STATE
      }
    cityControllers = cityControllers + (cityId to nextControl)

    val monthlyBonus = if (nextControl == CityControlStatus.STATE) 75 else 25
    val updatedStats =
      current.copy(
        treasuryMillions = (current.treasuryMillions - cost).coerceAtLeast(0),
        monthlyIncomeMillions = current.monthlyIncomeMillions + monthlyBonus,
        dailyIncomeMillions = ((current.monthlyIncomeMillions + monthlyBonus) / 30).coerceAtLeast(1),
        militaryReadinessPercent = (current.militaryReadinessPercent + 4).coerceIn(0, 100),
        securityPercent = (current.securityPercent + 5).coerceIn(0, 100),
        peacePercent = (current.peacePercent - 3).coerceIn(0, 100),
        stabilityPercent = (current.stabilityPercent + 4).coerceIn(0, 100),
        spentMillions = ((current.spentMillions + 0.18) * 100.0).roundToInt() / 100.0,
        successRatePercent = (current.successRatePercent + 3).coerceIn(0, 100),
      )

    val summary =
      if (nextControl == CityControlStatus.STATE) {
        "بسطت القوات السيادة الكاملة على ${targetCity.name} وارتفعت عوائدها الشهرية +$monthlyBonus مليون."
      } else {
        "تقدمت القوات إلى تخوم ${targetCity.name} وتحوّلت إلى محور جبهة متنازع عليه تمهيداً لتحريرها."
      }

    commitStateMutation(
      newStats = updatedStats,
      newCrisis = state.activeCrisis,
      actionFeedback = summary,
      statusBanner = summary,
      chronicleCategory = ChronicleCategory.MILITARY,
      chronicleTitle = "عملية ميدانية في ${targetCity.name}",
      chronicleSummary = summary,
      chronicleImpact = "وضع ${targetCity.name}: ${nextControl.arabicLabel} • الخزينة -180م",
    )
  }

  fun negotiateCityControl(cityId: String) {
    val state = _uiState.value
    if (state.endingInfo != null) return
    val targetCity = state.mapCities.firstOrNull { it.id == cityId } ?: return
    if (targetCity.controller == CityControlStatus.STATE) {
      _uiState.update {
        it.copy(actionFeedbackMessage = "${targetCity.name} ضمن الإدارة الوطنية المستقرة.")
      }
      return
    }

    val current = state.stats
    val cost = 90
    if (current.treasuryMillions < cost) {
      _uiState.update {
        it.copy(
          actionFeedbackMessage = "الخزينة تحتاج $cost مليون لتمويل حزمة التفاوض.",
          statusBannerMessage = "الخزينة تحتاج $cost مليون لإتمام المفاوضات في ${targetCity.name}.",
        )
      }
      return
    }

    val nextControl =
      when (targetCity.controller) {
        CityControlStatus.OPPOSITION -> CityControlStatus.CONTESTED
        CityControlStatus.CONTESTED -> CityControlStatus.STATE
        CityControlStatus.STATE -> CityControlStatus.STATE
      }
    cityControllers = cityControllers + (cityId to nextControl)

    val monthlyBonus = if (nextControl == CityControlStatus.STATE) 65 else 20
    val updatedStats =
      current.copy(
        treasuryMillions = (current.treasuryMillions - cost).coerceAtLeast(0),
        monthlyIncomeMillions = current.monthlyIncomeMillions + monthlyBonus,
        dailyIncomeMillions = ((current.monthlyIncomeMillions + monthlyBonus) / 30).coerceAtLeast(1),
        peacePercent = (current.peacePercent + 9).coerceIn(0, 100),
        stabilityPercent = (current.stabilityPercent + 6).coerceIn(0, 100),
        satisfactionPercent = (current.satisfactionPercent + 6).coerceIn(0, 100),
        spentMillions = ((current.spentMillions + 0.09) * 100.0).roundToInt() / 100.0,
        earnedMillions = ((current.earnedMillions + 0.20) * 100.0).roundToInt() / 100.0,
        successRatePercent = (current.successRatePercent + 3).coerceIn(0, 100),
      )

    val summary =
      if (nextControl == CityControlStatus.STATE) {
        "أثمر اتفاق التفاوض عن عودة ${targetCity.name} لإدارة الدولة سلمياً مع قفزة في مؤشر السلام."
      } else {
        "تم توقيع هدنة وتهدئة محلية في ${targetCity.name} فتحت المجال لحل نهائي."
      }

    commitStateMutation(
      newStats = updatedStats,
      newCrisis = state.activeCrisis,
      actionFeedback = summary,
      statusBanner = summary,
      chronicleCategory = ChronicleCategory.NEGOTIATION,
      chronicleTitle = "مفاوضات محلية: ${targetCity.name}",
      chronicleSummary = summary,
      chronicleImpact = "السلام +9% • وضع ${targetCity.name}: ${nextControl.arabicLabel}",
    )
  }

  fun buildProjectInCity(cityId: String, template: CityProjectTemplate) {
    val state = _uiState.value
    if (state.endingInfo != null) return
    val city = state.mapCities.firstOrNull { it.id == cityId } ?: return
    if (city.controller != CityControlStatus.STATE) {
      _uiState.update {
        it.copy(
          actionFeedbackMessage =
            "لا يمكن تنفيذ مشاريع في ${city.name} قبل إخضاعها لسيطرة الدولة عبر المفاوضات أو الأوامر العسكرية.",
          statusBannerMessage = "حرّر أو فاوض على ${city.name} أولاً لتنفيذ المشاريع.",
        )
      }
      return
    }
    val projectKey = "${cityId}:${template.id}"
    if (builtProjectKeys.contains(projectKey)) {
      _uiState.update {
        it.copy(actionFeedbackMessage = "مشروع «${template.title}» منفّذ بالفعل في ${city.name}.")
      }
      return
    }

    val current = state.stats
    if (current.treasuryMillions < template.costMillions) {
      _uiState.update {
        it.copy(
          actionFeedbackMessage = "تكلفة المشروع (${template.costMillions} مليون) تفوق رصيد الخزينة.",
          statusBannerMessage = "الرصيد غير كافٍ لمشروع ${template.title} في ${city.name}.",
        )
      }
      return
    }

    builtProjectKeys = (builtProjectKeys + projectKey).take(35)
    val newIncome = current.monthlyIncomeMillions + template.monthlyIncomeBonus
    val updatedStats =
      current.copy(
        treasuryMillions = (current.treasuryMillions - template.costMillions).coerceAtLeast(0),
        monthlyIncomeMillions = newIncome,
        dailyIncomeMillions = (newIncome / 30).coerceAtLeast(1),
        stabilityPercent = (current.stabilityPercent + template.stabilityDelta).coerceIn(0, 100),
        satisfactionPercent = (current.satisfactionPercent + template.satisfactionDelta).coerceIn(0, 100),
        electricityPercent = (current.electricityPercent + template.electricityDelta).coerceIn(0, 100),
        waterPercent = (current.waterPercent + template.waterDelta).coerceIn(0, 100),
        securityPercent = (current.securityPercent + template.securityDelta).coerceIn(0, 100),
        oilProductionBarrelsK = current.oilProductionBarrelsK + template.oilBonusK,
        spentMillions =
          ((current.spentMillions + template.costMillions / 1000.0) * 100.0).roundToInt() / 100.0,
        earnedMillions =
          ((current.earnedMillions + template.monthlyIncomeBonus / 250.0) * 100.0).roundToInt() / 100.0,
        successRatePercent = (current.successRatePercent + 2).coerceIn(0, 100),
      )

    val summary = "اكتمل بناء «${template.title}» في ${city.name} وزاد الدخل الشهري +${template.monthlyIncomeBonus} مليون."
    commitStateMutation(
      newStats = updatedStats,
      newCrisis = state.activeCrisis,
      actionFeedback = summary,
      statusBanner = summary,
      chronicleCategory = ChronicleCategory.PROJECT,
      chronicleTitle = "مشروع في ${city.name}: ${template.title}",
      chronicleSummary = summary,
      chronicleImpact = "الخزينة -${template.costMillions}م • الدخل الشهري +${template.monthlyIncomeBonus}م",
    )
  }

  fun executeStopProject() {
    val state = _uiState.value
    if (state.endingInfo != null) return
    val current = state.stats
    if (current.activeProjectStopped) {
      _uiState.update { it.copy(actionFeedbackMessage = "تم إيقاف المشروع مسبقاً.") }
      return
    }
    val lossMillions = 420
    val newTreasury = (current.treasuryMillions - lossMillions).coerceAtLeast(0)
    val newLost = ((current.lostMillions + 0.42) * 100.0).roundToInt() / 100.0
    val newSuccess = (current.successRatePercent - 3).coerceIn(0, 100)
    val updatedStats =
      current.copy(
        treasuryMillions = newTreasury,
        lostMillions = newLost,
        successRatePercent = newSuccess,
        activeProjectStopped = true,
        activeExplorationPlan = "متوقف مؤقتاً",
      )
    val note = "تم إيقاف المشروع: خسرت 420 مليون وبقي في الخزينة $newTreasury مليون."
    commitStateMutation(
      newStats = updatedStats,
      newCrisis = state.activeCrisis,
      actionFeedback = note,
      chronicleCategory = ChronicleCategory.PROJECT,
      chronicleTitle = "إيقاف مشروع التنقيب النفطي",
      chronicleSummary = note,
      chronicleImpact = "خسارة 420 مليون • المتبقي $newTreasury مليون",
    )
  }

  fun executeActionPreset(preset: ActionPreset, buttonId: CommandActionId) {
    val state = _uiState.value
    if (state.endingInfo != null) return
    val current = state.stats
    val newTreasury = (current.treasuryMillions + preset.treasuryDelta).coerceAtLeast(0)
    val newPeace = (current.peacePercent + preset.peaceDelta).coerceIn(0, 100)
    val newMilitary = (current.militaryReadinessPercent + preset.militaryDelta).coerceIn(0, 100)
    val newStability = (current.stabilityPercent + preset.stabilityDelta).coerceIn(0, 100)
    val newSatisfaction = (current.satisfactionPercent + preset.satisfactionDelta).coerceIn(0, 100)
    val newSpent = ((current.spentMillions + preset.spentDeltaM) * 100.0).roundToInt() / 100.0
    val newEarned = ((current.earnedMillions + preset.earnedDeltaM) * 100.0).roundToInt() / 100.0
    val newLost = ((current.lostMillions + preset.lostDeltaM) * 100.0).roundToInt() / 100.0
    val successBoost = if (preset.earnedDeltaM >= preset.lostDeltaM) 2 else -2
    val newSuccess = (current.successRatePercent + successBoost).coerceIn(0, 100)

    val updatedPlan =
      if (buttonId == CommandActionId.ALTERNATIVE_PLAN) preset.title else current.activeExplorationPlan
    val updatedStopped =
      if (buttonId == CommandActionId.ALTERNATIVE_PLAN && preset.id != "alt_postpone") false else current.activeProjectStopped

    val updatedStats =
      current.copy(
        treasuryMillions = newTreasury,
        peacePercent = newPeace,
        militaryReadinessPercent = newMilitary,
        stabilityPercent = newStability,
        satisfactionPercent = newSatisfaction,
        spentMillions = newSpent,
        earnedMillions = newEarned,
        lostMillions = newLost,
        successRatePercent = newSuccess,
        activeExplorationPlan = updatedPlan,
        activeProjectStopped = updatedStopped,
      )

    val cat =
      when (buttonId) {
        CommandActionId.NEGOTIATIONS -> ChronicleCategory.NEGOTIATION
        CommandActionId.MILITARY_ORDERS -> ChronicleCategory.MILITARY
        CommandActionId.PROJECTS, CommandActionId.ALTERNATIVE_PLAN -> ChronicleCategory.PROJECT
        else -> ChronicleCategory.DECISION
      }

    commitStateMutation(
      newStats = updatedStats,
      newCrisis = state.activeCrisis,
      actionFeedback = preset.resultNote,
      chronicleCategory = cat,
      chronicleTitle = preset.title,
      chronicleSummary = preset.resultNote,
      chronicleImpact = "الخزينة ${formatSigned(preset.treasuryDelta)}م • السلام ${formatSigned(preset.peaceDelta)}%",
    )
  }

  fun onAiSearchQueryChange(query: String) {
    _uiState.update { it.copy(aiSearchQuery = query) }
  }

  fun submitAiQuestion() {
    val question = _uiState.value.aiSearchQuery.trim()
    if (question.isEmpty()) return
    val currentStats = _uiState.value.stats
    val controlledCount =
      _uiState.value.mapCities.count { it.controller == CityControlStatus.STATE }

    viewModelScope.launch {
      _uiState.update { it.copy(aiAdvisorState = AiAdvisorState.Loading) }
      try {
        var lastText = ""
        aiRepository.askAdvisorStream(question, currentStats, controlledCount).collect { accumulated ->
          lastText = accumulated
          _uiState.update { it.copy(aiAdvisorState = AiAdvisorState.Streaming(question, accumulated)) }
        }
        _uiState.update {
          it.copy(
            aiAdvisorState = AiAdvisorState.Success(question, lastText),
            aiSearchQuery = "",
          )
        }
      } catch (_: TimeoutCancellationException) {
        _uiState.update {
          it.copy(
            aiAdvisorState =
              AiAdvisorState.Error(question, "انتهت مهلة الاتصال بالمستشار الذكي. حاول مرة أخرى.")
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            aiAdvisorState =
              AiAdvisorState.Error(
                question,
                e.localizedMessage ?: "تعذر الاتصال بالذكاء الاصطناعي. تحقق من الاتصال وإعدادات App Check.",
              )
          )
        }
      }
    }
  }

  fun dismissAiDialog() {
    _uiState.update { it.copy(aiAdvisorState = AiAdvisorState.Idle) }
  }

  fun openDecisionDialog() {
    if (_uiState.value.endingInfo != null) return
    _uiState.update {
      it.copy(
        showDecisionDialog = true,
        decisionInputText = "",
        decisionEvalState = DecisionEvalState.Idle,
      )
    }
  }

  fun onDecisionInputChange(text: String) {
    _uiState.update { it.copy(decisionInputText = text) }
  }

  fun dismissDecisionDialog() {
    _uiState.update {
      it.copy(
        showDecisionDialog = false,
        decisionEvalState = DecisionEvalState.Idle,
      )
    }
  }

  fun submitCustomDecision() {
    val state = _uiState.value
    if (state.endingInfo != null) return
    val text = state.decisionInputText.trim()
    if (text.isEmpty()) return
    val current = state.stats
    val controlledCount = state.mapCities.count { it.controller == CityControlStatus.STATE }

    viewModelScope.launch {
      _uiState.update { it.copy(decisionEvalState = DecisionEvalState.Evaluating) }
      try {
        val result = aiRepository.evaluateDecision(text, current, controlledCount)
        val newTreasury = (current.treasuryMillions + result.treasuryDeltaMillions).coerceAtLeast(0)
        val newPeace = (current.peacePercent + result.peaceDelta).coerceIn(0, 100)
        val newMilitary = (current.militaryReadinessPercent + result.militaryDelta).coerceIn(0, 100)
        val newStability = (current.stabilityPercent + result.stabilityDelta).coerceIn(0, 100)
        val newSatisfaction = (current.satisfactionPercent + result.satisfactionDelta).coerceIn(0, 100)
        val newElectricity = (current.electricityPercent + result.electricityDelta).coerceIn(0, 100)
        val newWater = (current.waterPercent + result.waterDelta).coerceIn(0, 100)
        val newSecurity = (current.securityPercent + result.securityDelta).coerceIn(0, 100)

        val newSpent = ((current.spentMillions + result.spentMillions / 1000.0) * 100.0).roundToInt() / 100.0
        val newEarned = ((current.earnedMillions + result.earnedMillions / 1000.0) * 100.0).roundToInt() / 100.0
        val newLost = ((current.lostMillions + result.lostMillions / 1000.0) * 100.0).roundToInt() / 100.0
        val netSuccessDelta =
          ((result.peaceDelta + result.stabilityDelta + result.satisfactionDelta) / 4.0).roundToInt()
        val newSuccess = (current.successRatePercent + netSuccessDelta).coerceIn(0, 100)

        val deltaPills = buildList {
          if (result.treasuryDeltaMillions != 0) add("الخزينة: ${formatSigned(result.treasuryDeltaMillions)} مليون")
          if (result.peaceDelta != 0) add("السلام: ${formatSigned(result.peaceDelta)}%")
          if (result.militaryDelta != 0) add("الدفاع: ${formatSigned(result.militaryDelta)}%")
          if (result.stabilityDelta != 0) add("الاستقرار: ${formatSigned(result.stabilityDelta)}%")
          if (result.satisfactionDelta != 0) add("الشعب: ${formatSigned(result.satisfactionDelta)}%")
          if (result.electricityDelta != 0) add("الكهرباء: ${formatSigned(result.electricityDelta)}%")
          if (result.waterDelta != 0) add("المياه: ${formatSigned(result.waterDelta)}%")
          if (result.securityDelta != 0) add("الأمن: ${formatSigned(result.securityDelta)}%")
        }

        val updatedStats =
          current.copy(
            treasuryMillions = newTreasury,
            peacePercent = newPeace,
            militaryReadinessPercent = newMilitary,
            stabilityPercent = newStability,
            satisfactionPercent = newSatisfaction,
            electricityPercent = newElectricity,
            waterPercent = newWater,
            securityPercent = newSecurity,
            spentMillions = newSpent,
            earnedMillions = newEarned,
            lostMillions = newLost,
            successRatePercent = newSuccess,
          )

        _uiState.update {
          it.copy(
            decisionEvalState =
              DecisionEvalState.Completed(
                decisionText = text,
                summary = result.summary,
                deltasText = deltaPills,
              )
          )
        }

        commitStateMutation(
          newStats = updatedStats,
          newCrisis = _uiState.value.activeCrisis,
          chronicleCategory = ChronicleCategory.DECISION,
          chronicleTitle = text.take(80),
          chronicleSummary = result.summary.take(450),
          chronicleImpact = deltaPills.take(3).joinToString(" • "),
        )
      } catch (_: TimeoutCancellationException) {
        _uiState.update {
          it.copy(decisionEvalState = DecisionEvalState.Error("انتهت مهلة تحليل القرار. يرجى المحاولة مرة أخرى."))
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            decisionEvalState =
              DecisionEvalState.Error(
                e.localizedMessage ?: "تعذر تقييم القرار عبر الذكاء الاصطناعي."
              )
          )
        }
      }
    }
  }

  fun adjustMinistryAllocation(ministryId: CommandActionId, deltaMillions: Int) {
    val current = _uiState.value.stats
    if (_uiState.value.endingInfo != null) return

    val newExpense = (current.monthlyExpenseMillions + deltaMillions).coerceIn(150, 4000)
    val actualDelta = newExpense - current.monthlyExpenseMillions
    if (actualDelta == 0) return

    val isIncrease = actualDelta > 0
    val satisfactionChange = if (isIncrease) 2 else -2
    val newSatisfaction = (current.satisfactionPercent + satisfactionChange).coerceIn(0, 100)

    val updatedStats = when (ministryId) {
      CommandActionId.DEFENSE, CommandActionId.INTERIOR, CommandActionId.SECURITY -> {
        val readinessDelta = if (isIncrease) 3 else -3
        val secDelta = if (isIncrease) 2 else -2
        current.copy(
          monthlyExpenseMillions = newExpense,
          militaryReadinessPercent = (current.militaryReadinessPercent + readinessDelta).coerceIn(0, 100),
          securityPercent = (current.securityPercent + secDelta).coerceIn(0, 100),
          satisfactionPercent = newSatisfaction,
        )
      }
      CommandActionId.ELECTRICITY -> {
        val delta = if (isIncrease) 4 else -4
        current.copy(
          monthlyExpenseMillions = newExpense,
          electricityPercent = (current.electricityPercent + delta).coerceIn(0, 100),
          satisfactionPercent = newSatisfaction,
        )
      }
      CommandActionId.WATER -> {
        val delta = if (isIncrease) 4 else -4
        current.copy(
          monthlyExpenseMillions = newExpense,
          waterPercent = (current.waterPercent + delta).coerceIn(0, 100),
          satisfactionPercent = newSatisfaction,
        )
      }
      CommandActionId.HEALTH -> {
        val delta = if (isIncrease) 4 else -4
        current.copy(
          monthlyExpenseMillions = newExpense,
          healthPercent = (current.healthPercent + delta).coerceIn(0, 100),
          satisfactionPercent = newSatisfaction,
        )
      }
      CommandActionId.EDUCATION -> {
        val delta = if (isIncrease) 4 else -4
        current.copy(
          monthlyExpenseMillions = newExpense,
          educationPercent = (current.educationPercent + delta).coerceIn(0, 100),
          satisfactionPercent = newSatisfaction,
        )
      }
      CommandActionId.SERVICES -> {
        val delta = if (isIncrease) 4 else -4
        current.copy(
          monthlyExpenseMillions = newExpense,
          servicesPercent = (current.servicesPercent + delta).coerceIn(0, 100),
          satisfactionPercent = newSatisfaction,
        )
      }
      else -> {
        current.copy(
          monthlyExpenseMillions = newExpense,
          satisfactionPercent = newSatisfaction,
        )
      }
    }

    val ministryName = when (ministryId) {
      CommandActionId.DEFENSE, CommandActionId.INTERIOR, CommandActionId.SECURITY -> "وزارة الدفاع والأمن"
      CommandActionId.ELECTRICITY -> "وزارة الكهرباء والطاقة"
      CommandActionId.WATER -> "وزارة المياه والبيئة"
      CommandActionId.HEALTH -> "وزارة الصحة العامة"
      CommandActionId.EDUCATION -> "وزارة التربية والتعليم"
      CommandActionId.SERVICES -> "وزارة الخدمات والبلديات"
      else -> "الوزارة"
    }

    val actionText = if (isIncrease) "زيادة مخصص" else "تقليص مخصص"
    val diffText = formatSigned(actualDelta)

    commitStateMutation(
      newStats = updatedStats,
      newCrisis = _uiState.value.activeCrisis,
      actionFeedback = "$actionText $ministryName بنحو $diffText مليون شهرياً",
      chronicleCategory = ChronicleCategory.DECISION,
      chronicleTitle = "$actionText $ministryName",
      chronicleSummary = "تم اعتماد تعديل في مخصصات $ministryName بقيمة $diffText مليون في الموازنة العامة.",
      chronicleImpact = "النفقات الشهرية: $newExpense مليون | الرضا الشعبي: $newSatisfaction%",
    )
  }

  fun applyBudgetPolicy(policy: BudgetPolicy) {
    val current = _uiState.value.stats
    if (_uiState.value.endingInfo != null) return

    val updatedStats = when (policy) {
      BudgetPolicy.EXPANSION -> {
        val extraExpense = 120
        current.copy(
          monthlyExpenseMillions = (current.monthlyExpenseMillions + extraExpense).coerceIn(200, 4000),
          electricityPercent = (current.electricityPercent + 5).coerceIn(0, 100),
          waterPercent = (current.waterPercent + 5).coerceIn(0, 100),
          healthPercent = (current.healthPercent + 5).coerceIn(0, 100),
          educationPercent = (current.educationPercent + 5).coerceIn(0, 100),
          servicesPercent = (current.servicesPercent + 5).coerceIn(0, 100),
          satisfactionPercent = (current.satisfactionPercent + 6).coerceIn(0, 100),
          economyGrowthPercent = (current.economyGrowthPercent + 5).coerceIn(0, 100),
        )
      }
      BudgetPolicy.BALANCED -> {
        val targetExpense = (current.monthlyIncomeMillions * 0.82).roundToInt()
        current.copy(
          monthlyExpenseMillions = targetExpense.coerceIn(200, 3500),
          stabilityPercent = (current.stabilityPercent + 3).coerceIn(0, 100),
          satisfactionPercent = (current.satisfactionPercent + 2).coerceIn(0, 100),
          cashRatioPercent = (current.cashRatioPercent + 4).coerceIn(0, 100),
        )
      }
      BudgetPolicy.AUSTERITY -> {
        val targetExpense = (current.monthlyExpenseMillions * 0.75).roundToInt()
        current.copy(
          monthlyExpenseMillions = targetExpense.coerceIn(150, 3500),
          satisfactionPercent = (current.satisfactionPercent - 4).coerceIn(0, 100),
          treasuryMillions = current.treasuryMillions + 60,
          cashRatioPercent = (current.cashRatioPercent + 8).coerceIn(0, 100),
        )
      }
    }

    commitStateMutation(
      newStats = updatedStats,
      newCrisis = _uiState.value.activeCrisis,
      actionFeedback = "تم إقرار سياسة مالية: ${policy.arabicTitle}",
      chronicleCategory = ChronicleCategory.DECISION,
      chronicleTitle = "إقرار سياسة مالية: ${policy.arabicTitle}",
      chronicleSummary = "تمت إعادة هيكلة الموازنة العامة وفق سياسة ${policy.arabicTitle} لتناسب متطلبات المرحلة.",
      chronicleImpact = "النفقات: ${updatedStats.monthlyExpenseMillions}م | الخزينة: ${updatedStats.treasuryMillions}م | الرضا: ${updatedStats.satisfactionPercent}%",
    )
  }

  // الخطوة 3: بدء حملة جديدة وحفظها تلقائياً
  fun startNewCampaign() {
    createInitialOrNewCampaign(isReset = true)
  }

  private fun uniqueSuffix(): String =
    java.util.UUID.randomUUID().toString().replace("-", "").take(8)

  private fun createInitialOrNewCampaign(isReset: Boolean) {
    val newCampaignId = "camp_${System.currentTimeMillis()}_${uniqueSuffix()}"
    val freshStats = GovernanceStats()
    cityControllers = GameDataRepository.initialCityControllers
    builtProjectKeys = emptyList()
    val freshCities = GameDataRepository.buildMapCities(cityControllers, builtProjectKeys)

    val initialPersisted =
      PersistedCampaignState(
        campaignId = newCampaignId,
        stats = freshStats,
        pendingCrisisId = null,
        cityControllers = cityControllers,
        builtProjectKeys = builtProjectKeys,
      )

    val firstEntry =
      ChronicleEntryItem(
        id = "entry_${System.currentTimeMillis()}_${uniqueSuffix()}",
        monthNumber = 1,
        monthLabel = freshStats.monthLabel,
        category = ChronicleCategory.SYSTEM,
        title = if (isReset) "بدء حملة رئاسية جديدة" else "انطلاق القيادة الرئاسية",
        summary = "تسلّمت مهام القيادة في ${freshStats.monthLabel} لإدارة شؤون الدولة والمحافظات.",
        impactSummary = "الخزينة ${freshStats.treasuryMillions}م • السلام ${freshStats.peacePercent}%",
      )

    _uiState.update {
      it.copy(
        campaignId = newCampaignId,
        isCloudLoading = false,
        stats = freshStats,
        mapCities = freshCities,
        selectedCity = null,
        activeCrisis = null,
        showCrisisDialog = false,
        endingInfo = null,
        openPopupId = null,
        actionFeedbackMessage = null,
        statusBannerMessage = if (isReset) "بدأت حملة جديدة بنجاح." else null,
        chronicleEntries = listOf(firstEntry),
      )
    }

    if (observedCampaignId != newCampaignId) {
      observedCampaignId = newCampaignId
      startObservingChronicle(newCampaignId)
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isSavingCloud = true) }
      val createRes = campaignStorage.createCampaign(currentUserId, initialPersisted)
      if (createRes.isSuccess) {
        campaignStorage.appendChronicle(currentUserId, newCampaignId, firstEntry)
      } else {
        _uiState.update {
          it.copy(
            cloudErrorMessage =
              createRes.exceptionOrNull()?.localizedMessage ?: "تعذر إنشاء ملف الحملة في السحابة."
          )
        }
      }
      seedInFlight = false
      _uiState.update { it.copy(isSavingCloud = false) }
    }
  }

  private fun commitStateMutation(
    newStats: GovernanceStats,
    newCrisis: SuddenCrisis?,
    openCrisisNow: Boolean = false,
    actionFeedback: String? = null,
    statusBanner: String? = null,
    chronicleCategory: ChronicleCategory,
    chronicleTitle: String,
    chronicleSummary: String,
    chronicleImpact: String,
  ) {
    val updatedCities = GameDataRepository.buildMapCities(cityControllers, builtProjectKeys)
    val ending = GameDataRepository.evaluateCampaignEnding(newStats, updatedCities)
    val finalStats =
      if (ending != null) {
        newStats.copy(campaignStatus = "ENDED", endingCode = ending.code)
      } else {
        newStats
      }
    val finalCrisis = if (ending != null) null else newCrisis

    val selectedId = _uiState.value.selectedCity?.id
    val updatedSelected = selectedId?.let { id -> updatedCities.firstOrNull { it.id == id } }

    val activeCampId =
      _uiState.value.campaignId.ifBlank { "camp_${System.currentTimeMillis()}_${uniqueSuffix()}" }

    val entry =
      ChronicleEntryItem(
        id = "entry_${System.currentTimeMillis()}_${uniqueSuffix()}",
        monthNumber = finalStats.monthNumber,
        monthLabel = finalStats.monthLabel,
        category = chronicleCategory,
        title = chronicleTitle,
        summary = chronicleSummary,
        impactSummary = chronicleImpact,
      )

    _uiState.update { state ->
      state.copy(
        campaignId = activeCampId,
        stats = finalStats,
        mapCities = updatedCities,
        selectedCity = updatedSelected,
        activeCrisis = finalCrisis,
        showCrisisDialog = if (ending != null) false else openCrisisNow,
        actionFeedbackMessage = actionFeedback ?: state.actionFeedbackMessage,
        statusBannerMessage = statusBanner ?: state.statusBannerMessage,
        endingInfo = ending,
        chronicleEntries = (listOf(entry) + state.chronicleEntries).take(60),
      )
    }

    val persisted =
      PersistedCampaignState(
        campaignId = activeCampId,
        stats = finalStats,
        pendingCrisisId = finalCrisis?.id,
        cityControllers = cityControllers,
        builtProjectKeys = builtProjectKeys,
      )

    viewModelScope.launch {
      _uiState.update { it.copy(isSavingCloud = true) }
      val updateRes = campaignStorage.updateCampaign(currentUserId, persisted)
      if (updateRes.isSuccess) {
        campaignStorage.appendChronicle(currentUserId, activeCampId, entry)
      } else {
        _uiState.update {
          it.copy(
            cloudErrorMessage =
              updateRes.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ التقدم في ذاكرة الهاتف."
          )
        }
      }
      _uiState.update { it.copy(isSavingCloud = false) }
    }
  }

  private fun formatSigned(value: Int): String = if (value > 0) "+$value" else "$value"
}

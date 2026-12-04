package com.example.data

import android.util.Log
import androidx.annotation.Keep
import com.example.domain.CampaignEndingCode
import com.example.domain.ChronicleCategory
import com.example.domain.ChronicleEntryItem
import com.example.domain.CityControlStatus
import com.example.domain.GovernanceStats
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
  CREATE("create"),
  UPDATE("update"),
  DELETE("delete"),
  LIST("list"),
  GET("get"),
  WRITE("write"),
}

fun handleFirestoreError(
  exception: Throwable,
  operationType: OperationType,
  path: String?,
): String {
  val causes = generateSequence(exception) { it.cause }
  val rootError =
    causes.firstOrNull { it is FirebaseFirestoreException }
      ?: causes.firstOrNull { it !is CancellationException }
      ?: exception

  val currentUser = try {
    FirebaseAuth.getInstance().currentUser
  } catch (_: Exception) {
    null
  }

  val providerInfoList =
    currentUser?.providerData?.map { provider ->
      JSONObject().apply {
        put("providerId", provider.providerId)
        put("email", provider.email)
      }
    } ?: emptyList()

  val authInfoJson =
    JSONObject().apply {
      put("userId", currentUser?.uid)
      put("email", currentUser?.email)
      put("emailVerified", currentUser?.isEmailVerified)
      put("tenantId", currentUser?.tenantId)
      put("providerInfo", JSONArray(providerInfoList))
    }

  val errorInfoJson =
    JSONObject().apply {
      put("error", rootError.message ?: rootError.toString())
      put("operationType", operationType.value)
      put("path", path)
      put("authInfo", authInfoJson)
    }

  val jsonString = errorInfoJson.toString()
  Log.e("FirestoreError", "Firestore Error: $jsonString")
  return jsonString
}

@Keep
@IgnoreExtraProperties
data class CampaignDocument(
  @DocumentId val id: String = "",
  val userId: String = "",
  val monthNumber: Long = 1L,
  val monthLabel: String = "يناير 2026",
  val treasuryMillions: Long = 1850L,
  val monthlyIncomeMillions: Long = 1020L,
  val monthlyExpenseMillions: Long = 740L,
  val soldiersCount: Long = 85000L,
  val tanksCount: Long = 320L,
  val militaryReadinessPercent: Long = 72L,
  val securityPercent: Long = 68L,
  val stabilityPercent: Long = 62L,
  val satisfactionPercent: Long = 57L,
  val peacePercent: Long = 44L,
  val electricityPercent: Long = 48L,
  val waterPercent: Long = 61L,
  val healthPercent: Long = 54L,
  val educationPercent: Long = 59L,
  val servicesPercent: Long = 52L,
  val economyGrowthPercent: Long = 63L,
  val oilProductionBarrelsK: Long = 65L,
  val spentMillions: Double = 1.24,
  val earnedMillions: Double = 3.80,
  val lostMillions: Double = 0.56,
  val successRatePercent: Long = 78L,
  val activeProjectName: String = "مشروع التنقيب النفطي مع شركة أجنبية",
  val activeProjectStopped: Boolean = false,
  val activeExplorationPlan: String = "شركة أجنبية (قيد المراجعة)",
  val campaignStatus: String = "ACTIVE",
  val endingCode: String? = null,
  val pendingCrisisId: String? = null,
  val controlledCityIds: List<String> = listOf("aden", "marib", "mukalla", "hadhramaut"),
  val contestedCityIds: List<String> = listOf("taiz", "hudaydah"),
  val opponentCityIds: List<String> = listOf("sanaa"),
  val builtProjectKeys: List<String> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChronicleEntryDocument(
  @DocumentId val id: String = "",
  val userId: String = "",
  val campaignId: String = "",
  val monthNumber: Long = 1L,
  val monthLabel: String = "يناير 2026",
  val category: String = ChronicleCategory.DECISION.name,
  val title: String = "",
  val summary: String = "",
  val impactSummary: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

data class PersistedCampaignState(
  val campaignId: String,
  val stats: GovernanceStats,
  val pendingCrisisId: String?,
  val cityControllers: Map<String, CityControlStatus>,
  val builtProjectKeys: List<String>,
)

fun CampaignDocument.toPersistedState(): PersistedCampaignState {
  val status = if (campaignStatus == "ENDED") "ENDED" else "ACTIVE"
  val parsedEnding =
    endingCode?.let { raw ->
      enumValues<CampaignEndingCode>().firstOrNull { it.name == raw }
    }
  val controllers = buildMap {
    controlledCityIds.forEach { put(it, CityControlStatus.STATE) }
    contestedCityIds.forEach { put(it, CityControlStatus.CONTESTED) }
    opponentCityIds.forEach { put(it, CityControlStatus.OPPOSITION) }
  }
  val safeMonthlyIncome = monthlyIncomeMillions.toInt().coerceIn(0, 50000)
  return PersistedCampaignState(
    campaignId = id,
    stats =
      GovernanceStats(
        monthNumber = monthNumber.toInt().coerceIn(1, 120),
        monthLabel = monthLabel.ifBlank { "يناير 2026" },
        treasuryMillions = treasuryMillions.toInt().coerceIn(0, 100000),
        dailyIncomeMillions = (safeMonthlyIncome / 30).coerceAtLeast(1),
        monthlyIncomeMillions = safeMonthlyIncome,
        monthlyExpenseMillions = monthlyExpenseMillions.toInt().coerceIn(0, 50000),
        soldiersCount = soldiersCount.toInt().coerceIn(0, 1000000),
        tanksCount = tanksCount.toInt().coerceIn(0, 50000),
        militaryReadinessPercent = militaryReadinessPercent.toInt().coerceIn(0, 100),
        securityPercent = securityPercent.toInt().coerceIn(0, 100),
        stabilityPercent = stabilityPercent.toInt().coerceIn(0, 100),
        satisfactionPercent = satisfactionPercent.toInt().coerceIn(0, 100),
        peacePercent = peacePercent.toInt().coerceIn(0, 100),
        electricityPercent = electricityPercent.toInt().coerceIn(0, 100),
        waterPercent = waterPercent.toInt().coerceIn(0, 100),
        healthPercent = healthPercent.toInt().coerceIn(0, 100),
        educationPercent = educationPercent.toInt().coerceIn(0, 100),
        servicesPercent = servicesPercent.toInt().coerceIn(0, 100),
        economyGrowthPercent = economyGrowthPercent.toInt().coerceIn(0, 100),
        oilProductionBarrelsK = oilProductionBarrelsK.toInt().coerceIn(0, 2000),
        spentMillions = spentMillions.coerceIn(0.0, 100000.0),
        earnedMillions = earnedMillions.coerceIn(0.0, 100000.0),
        lostMillions = lostMillions.coerceIn(0.0, 100000.0),
        successRatePercent = successRatePercent.toInt().coerceIn(0, 100),
        activeProjectName = activeProjectName.ifBlank { "مشروع التنقيب النفطي مع شركة أجنبية" },
        activeProjectStopped = activeProjectStopped,
        activeExplorationPlan = activeExplorationPlan.ifBlank { "شركة أجنبية (قيد المراجعة)" },
        campaignStatus = status,
        endingCode = parsedEnding,
      ),
    pendingCrisisId = pendingCrisisId?.takeIf { it.isNotBlank() },
    cityControllers = controllers,
    builtProjectKeys = builtProjectKeys.take(35),
  )
}

fun PersistedCampaignState.toCreatePayload(userId: String): Map<String, Any> {
  val controlled =
    cityControllers.filterValues { it == CityControlStatus.STATE }.keys.take(10).toList()
  val contested =
    cityControllers.filterValues { it == CityControlStatus.CONTESTED }.keys.take(10).toList()
  val opponent =
    cityControllers.filterValues { it == CityControlStatus.OPPOSITION }.keys.take(10).toList()

  return buildMap<String, Any?> {
    put("userId", userId)
    put("monthNumber", stats.monthNumber.toLong().coerceIn(1L, 120L))
    put("monthLabel", stats.monthLabel.take(60))
    put("treasuryMillions", stats.treasuryMillions.toLong().coerceIn(0L, 100000L))
    put("monthlyIncomeMillions", stats.monthlyIncomeMillions.toLong().coerceIn(0L, 50000L))
    put("monthlyExpenseMillions", stats.monthlyExpenseMillions.toLong().coerceIn(0L, 50000L))
    put("soldiersCount", stats.soldiersCount.toLong().coerceIn(0L, 1000000L))
    put("tanksCount", stats.tanksCount.toLong().coerceIn(0L, 50000L))
    put("militaryReadinessPercent", stats.militaryReadinessPercent.toLong().coerceIn(0L, 100L))
    put("securityPercent", stats.securityPercent.toLong().coerceIn(0L, 100L))
    put("stabilityPercent", stats.stabilityPercent.toLong().coerceIn(0L, 100L))
    put("satisfactionPercent", stats.satisfactionPercent.toLong().coerceIn(0L, 100L))
    put("peacePercent", stats.peacePercent.toLong().coerceIn(0L, 100L))
    put("electricityPercent", stats.electricityPercent.toLong().coerceIn(0L, 100L))
    put("waterPercent", stats.waterPercent.toLong().coerceIn(0L, 100L))
    put("healthPercent", stats.healthPercent.toLong().coerceIn(0L, 100L))
    put("educationPercent", stats.educationPercent.toLong().coerceIn(0L, 100L))
    put("servicesPercent", stats.servicesPercent.toLong().coerceIn(0L, 100L))
    put("economyGrowthPercent", stats.economyGrowthPercent.toLong().coerceIn(0L, 100L))
    put("oilProductionBarrelsK", stats.oilProductionBarrelsK.toLong().coerceIn(0L, 2000L))
    put("spentMillions", stats.spentMillions.coerceIn(0.0, 100000.0))
    put("earnedMillions", stats.earnedMillions.coerceIn(0.0, 100000.0))
    put("lostMillions", stats.lostMillions.coerceIn(0.0, 100000.0))
    put("successRatePercent", stats.successRatePercent.toLong().coerceIn(0L, 100L))
    put("activeProjectName", stats.activeProjectName.take(120))
    put("activeProjectStopped", stats.activeProjectStopped)
    put("activeExplorationPlan", stats.activeExplorationPlan.take(120))
    put("campaignStatus", "ACTIVE")
    put("pendingCrisisId", pendingCrisisId?.take(80))
    put("controlledCityIds", controlled)
    put("contestedCityIds", contested)
    put("opponentCityIds", opponent)
    put("builtProjectKeys", builtProjectKeys.take(35))
    put("createdAt", FieldValue.serverTimestamp())
    put("updatedAt", FieldValue.serverTimestamp())
  }.filterValues { it != null } as Map<String, Any>
}

fun PersistedCampaignState.toUpdatePayload(): Map<String, Any> {
  val controlled =
    cityControllers.filterValues { it == CityControlStatus.STATE }.keys.take(10).toList()
  val contested =
    cityControllers.filterValues { it == CityControlStatus.CONTESTED }.keys.take(10).toList()
  val opponent =
    cityControllers.filterValues { it == CityControlStatus.OPPOSITION }.keys.take(10).toList()

  return buildMap {
    put("monthNumber", stats.monthNumber.toLong().coerceIn(1L, 120L))
    put("monthLabel", stats.monthLabel.take(60))
    put("treasuryMillions", stats.treasuryMillions.toLong().coerceIn(0L, 100000L))
    put("monthlyIncomeMillions", stats.monthlyIncomeMillions.toLong().coerceIn(0L, 50000L))
    put("monthlyExpenseMillions", stats.monthlyExpenseMillions.toLong().coerceIn(0L, 50000L))
    put("soldiersCount", stats.soldiersCount.toLong().coerceIn(0L, 1000000L))
    put("tanksCount", stats.tanksCount.toLong().coerceIn(0L, 50000L))
    put("militaryReadinessPercent", stats.militaryReadinessPercent.toLong().coerceIn(0L, 100L))
    put("securityPercent", stats.securityPercent.toLong().coerceIn(0L, 100L))
    put("stabilityPercent", stats.stabilityPercent.toLong().coerceIn(0L, 100L))
    put("satisfactionPercent", stats.satisfactionPercent.toLong().coerceIn(0L, 100L))
    put("peacePercent", stats.peacePercent.toLong().coerceIn(0L, 100L))
    put("electricityPercent", stats.electricityPercent.toLong().coerceIn(0L, 100L))
    put("waterPercent", stats.waterPercent.toLong().coerceIn(0L, 100L))
    put("healthPercent", stats.healthPercent.toLong().coerceIn(0L, 100L))
    put("educationPercent", stats.educationPercent.toLong().coerceIn(0L, 100L))
    put("servicesPercent", stats.servicesPercent.toLong().coerceIn(0L, 100L))
    put("economyGrowthPercent", stats.economyGrowthPercent.toLong().coerceIn(0L, 100L))
    put("oilProductionBarrelsK", stats.oilProductionBarrelsK.toLong().coerceIn(0L, 2000L))
    put("spentMillions", stats.spentMillions.coerceIn(0.0, 100000.0))
    put("earnedMillions", stats.earnedMillions.coerceIn(0.0, 100000.0))
    put("lostMillions", stats.lostMillions.coerceIn(0.0, 100000.0))
    put("successRatePercent", stats.successRatePercent.toLong().coerceIn(0L, 100L))
    put("activeProjectName", stats.activeProjectName.take(120))
    put("activeProjectStopped", stats.activeProjectStopped)
    put("activeExplorationPlan", stats.activeExplorationPlan.take(120))
    if (stats.campaignStatus == "ENDED" && stats.endingCode != null) {
      put("campaignStatus", "ENDED")
      put("endingCode", stats.endingCode.name)
    } else {
      put("campaignStatus", "ACTIVE")
    }
    if (pendingCrisisId.isNullOrBlank()) {
      put("pendingCrisisId", FieldValue.delete())
    } else {
      put("pendingCrisisId", pendingCrisisId.take(80))
    }
    put("controlledCityIds", controlled)
    put("contestedCityIds", contested)
    put("opponentCityIds", opponent)
    put("builtProjectKeys", builtProjectKeys.take(35))
    put("updatedAt", FieldValue.serverTimestamp())
  }
}

fun ChronicleEntryDocument.toDomainItem(): ChronicleEntryItem {
  val parsedCategory =
    enumValues<ChronicleCategory>().firstOrNull { it.name == category }
      ?: ChronicleCategory.DECISION
  return ChronicleEntryItem(
    id = id,
    monthNumber = monthNumber.toInt().coerceIn(1, 120),
    monthLabel = monthLabel.ifBlank { "يناير 2026" },
    category = parsedCategory,
    title = title,
    summary = summary,
    impactSummary = impactSummary,
  )
}

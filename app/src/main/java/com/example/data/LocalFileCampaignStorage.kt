package com.example.data

import android.content.Context
import android.util.Log
import com.example.domain.CampaignEndingCode
import com.example.domain.ChronicleCategory
import com.example.domain.ChronicleEntryItem
import com.example.domain.CityControlStatus
import com.example.domain.GovernanceStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private const val TAG = "LocalFileCampaignStorage"
private const val CAMPAIGN_FILENAME = "qarar_campaign_state.json"
private const val CHRONICLE_FILENAME = "qarar_chronicle_entries.json"

class LocalFileCampaignStorage(
  private val context: Context,
) : CampaignStorage {

  private val campaignFile = File(context.filesDir, CAMPAIGN_FILENAME)
  private val chronicleFile = File(context.filesDir, CHRONICLE_FILENAME)

  private val _campaignFlow = MutableStateFlow<PersistedCampaignState?>(null)
  private val _chronicleFlow = MutableStateFlow<List<ChronicleEntryItem>>(emptyList())

  init {
    loadFromDisk()
  }

  private fun loadFromDisk() {
    try {
      if (campaignFile.exists()) {
        val text = campaignFile.readText()
        if (text.isNotBlank()) {
          val json = JSONObject(text)
          _campaignFlow.value = deserializeCampaignState(json)
        }
      }
    } catch (e: Exception) {
      Log.e(TAG, "Failed to load campaign state from local phone storage", e)
    }

    try {
      if (chronicleFile.exists()) {
        val text = chronicleFile.readText()
        if (text.isNotBlank()) {
          val array = JSONArray(text)
          val list = mutableListOf<ChronicleEntryItem>()
          for (i in 0 until array.length()) {
            list.add(deserializeChronicleEntry(array.getJSONObject(i)))
          }
          _chronicleFlow.value = list
        }
      }
    } catch (e: Exception) {
      Log.e(TAG, "Failed to load chronicle entries from local phone storage", e)
    }
  }

  override fun observeLatestCampaign(userId: String): Flow<PersistedCampaignState?> =
    _campaignFlow.asStateFlow()

  override fun observeChronicle(userId: String, campaignId: String): Flow<List<ChronicleEntryItem>> =
    _chronicleFlow.asStateFlow()

  override suspend fun createCampaign(
    userId: String,
    state: PersistedCampaignState,
  ): Result<Unit> = saveCampaignState(state)

  override suspend fun updateCampaign(
    userId: String,
    state: PersistedCampaignState,
  ): Result<Unit> = saveCampaignState(state)

  private suspend fun saveCampaignState(state: PersistedCampaignState): Result<Unit> {
    return withContext(Dispatchers.IO) {
      try {
        _campaignFlow.value = state
        val json = serializeCampaignState(state)
        val tempFile = File(context.filesDir, "$CAMPAIGN_FILENAME.tmp")
        tempFile.writeText(json.toString(2))
        if (!tempFile.renameTo(campaignFile)) {
          campaignFile.delete()
          tempFile.renameTo(campaignFile)
        }
        Result.success(Unit)
      } catch (e: Exception) {
        Log.e(TAG, "Error writing campaign state to device storage", e)
        Result.failure(e)
      }
    }
  }

  override suspend fun appendChronicle(
    userId: String,
    campaignId: String,
    entry: ChronicleEntryItem,
  ): Result<Unit> {
    return withContext(Dispatchers.IO) {
      try {
        val currentList = _chronicleFlow.value
        val updated = (listOf(entry) + currentList).take(60)
        _chronicleFlow.value = updated

        val array = JSONArray()
        updated.forEach { item ->
          array.put(serializeChronicleEntry(item))
        }

        val tempFile = File(context.filesDir, "$CHRONICLE_FILENAME.tmp")
        tempFile.writeText(array.toString(2))
        if (!tempFile.renameTo(chronicleFile)) {
          chronicleFile.delete()
          tempFile.renameTo(chronicleFile)
        }
        Result.success(Unit)
      } catch (e: Exception) {
        Log.e(TAG, "Error appending chronicle entry to device storage", e)
        Result.failure(e)
      }
    }
  }

  private fun serializeCampaignState(state: PersistedCampaignState): JSONObject {
    val json = JSONObject()
    json.put("campaignId", state.campaignId)
    json.put("pendingCrisisId", state.pendingCrisisId ?: JSONObject.NULL)

    val statsObj = JSONObject()
    val s = state.stats
    statsObj.put("monthNumber", s.monthNumber)
    statsObj.put("monthLabel", s.monthLabel)
    statsObj.put("treasuryMillions", s.treasuryMillions)
    statsObj.put("dailyIncomeMillions", s.dailyIncomeMillions)
    statsObj.put("monthlyIncomeMillions", s.monthlyIncomeMillions)
    statsObj.put("monthlyExpenseMillions", s.monthlyExpenseMillions)
    statsObj.put("cashRatioPercent", s.cashRatioPercent)
    statsObj.put("treasuryRatioPercent", s.treasuryRatioPercent)
    statsObj.put("soldiersCount", s.soldiersCount)
    statsObj.put("tanksCount", s.tanksCount)
    statsObj.put("militaryReadinessPercent", s.militaryReadinessPercent)
    statsObj.put("securityPercent", s.securityPercent)
    statsObj.put("stabilityPercent", s.stabilityPercent)
    statsObj.put("satisfactionPercent", s.satisfactionPercent)
    statsObj.put("peacePercent", s.peacePercent)
    statsObj.put("electricityPercent", s.electricityPercent)
    statsObj.put("waterPercent", s.waterPercent)
    statsObj.put("healthPercent", s.healthPercent)
    statsObj.put("educationPercent", s.educationPercent)
    statsObj.put("servicesPercent", s.servicesPercent)
    statsObj.put("economyGrowthPercent", s.economyGrowthPercent)
    statsObj.put("oilProductionBarrelsK", s.oilProductionBarrelsK)
    statsObj.put("spentMillions", s.spentMillions)
    statsObj.put("earnedMillions", s.earnedMillions)
    statsObj.put("lostMillions", s.lostMillions)
    statsObj.put("successRatePercent", s.successRatePercent)
    statsObj.put("activeProjectName", s.activeProjectName)
    statsObj.put("activeProjectStopped", s.activeProjectStopped)
    statsObj.put("activeExplorationPlan", s.activeExplorationPlan)
    statsObj.put("campaignStatus", s.campaignStatus)
    statsObj.put("endingCode", s.endingCode?.name ?: JSONObject.NULL)
    json.put("stats", statsObj)

    val controllersObj = JSONObject()
    state.cityControllers.forEach { (cityId, status) ->
      controllersObj.put(cityId, status.name)
    }
    json.put("cityControllers", controllersObj)

    val projectsArr = JSONArray()
    state.builtProjectKeys.forEach { projectsArr.put(it) }
    json.put("builtProjectKeys", projectsArr)

    return json
  }

  private fun deserializeCampaignState(json: JSONObject): PersistedCampaignState {
    val campaignId = json.optString("campaignId", "camp_local_saved")
    val pendingCrisisId =
      if (json.isNull("pendingCrisisId")) null else json.optString("pendingCrisisId", "")

    val statsObj = json.optJSONObject("stats") ?: JSONObject()
    val rawEnding = if (statsObj.isNull("endingCode")) null else statsObj.optString("endingCode", "")
    val endingCode =
      rawEnding?.takeIf { it.isNotBlank() }?.let { name ->
        try {
          CampaignEndingCode.valueOf(name)
        } catch (_: Exception) {
          null
        }
      }

    val stats =
      GovernanceStats(
        monthNumber = statsObj.optInt("monthNumber", 1).coerceIn(1, 120),
        monthLabel = statsObj.optString("monthLabel", "يناير 2026"),
        treasuryMillions = statsObj.optInt("treasuryMillions", 1850).coerceIn(0, 100000),
        dailyIncomeMillions = statsObj.optInt("dailyIncomeMillions", 34).coerceAtLeast(1),
        monthlyIncomeMillions = statsObj.optInt("monthlyIncomeMillions", 1020).coerceIn(0, 50000),
        monthlyExpenseMillions = statsObj.optInt("monthlyExpenseMillions", 740).coerceIn(0, 50000),
        cashRatioPercent = statsObj.optInt("cashRatioPercent", 64).coerceIn(0, 100),
        treasuryRatioPercent = statsObj.optInt("treasuryRatioPercent", 36).coerceIn(0, 100),
        soldiersCount = statsObj.optInt("soldiersCount", 85000),
        tanksCount = statsObj.optInt("tanksCount", 320),
        militaryReadinessPercent = statsObj.optInt("militaryReadinessPercent", 72).coerceIn(0, 100),
        securityPercent = statsObj.optInt("securityPercent", 68).coerceIn(0, 100),
        stabilityPercent = statsObj.optInt("stabilityPercent", 62).coerceIn(0, 100),
        satisfactionPercent = statsObj.optInt("satisfactionPercent", 57).coerceIn(0, 100),
        peacePercent = statsObj.optInt("peacePercent", 44).coerceIn(0, 100),
        electricityPercent = statsObj.optInt("electricityPercent", 48).coerceIn(0, 100),
        waterPercent = statsObj.optInt("waterPercent", 61).coerceIn(0, 100),
        healthPercent = statsObj.optInt("healthPercent", 54).coerceIn(0, 100),
        educationPercent = statsObj.optInt("educationPercent", 59).coerceIn(0, 100),
        servicesPercent = statsObj.optInt("servicesPercent", 52).coerceIn(0, 100),
        economyGrowthPercent = statsObj.optInt("economyGrowthPercent", 63).coerceIn(0, 100),
        oilProductionBarrelsK = statsObj.optInt("oilProductionBarrelsK", 65).coerceIn(0, 2000),
        spentMillions = statsObj.optDouble("spentMillions", 1.24),
        earnedMillions = statsObj.optDouble("earnedMillions", 3.80),
        lostMillions = statsObj.optDouble("lostMillions", 0.56),
        successRatePercent = statsObj.optInt("successRatePercent", 68).coerceIn(0, 100),
        activeProjectName = statsObj.optString("activeProjectName", "مشروع التنقيب النفطي مع شركة أجنبية"),
        activeProjectStopped = statsObj.optBoolean("activeProjectStopped", false),
        activeExplorationPlan = statsObj.optString("activeExplorationPlan", "شركة أجنبية (قيد المراجعة)"),
        campaignStatus = statsObj.optString("campaignStatus", "ACTIVE"),
        endingCode = endingCode,
      )

    val controllers = mutableMapOf<String, CityControlStatus>()
    val controllersObj = json.optJSONObject("cityControllers")
    if (controllersObj != null) {
      val keys = controllersObj.keys()
      while (keys.hasNext()) {
        val cityId = keys.next()
        val statusName = controllersObj.optString(cityId, CityControlStatus.STATE.name)
        val status =
          try {
            CityControlStatus.valueOf(statusName)
          } catch (_: Exception) {
            CityControlStatus.STATE
          }
        controllers[cityId] = status
      }
    } else {
      controllers.putAll(GameDataRepository.initialCityControllers)
    }

    val projects = mutableListOf<String>()
    val projectsArr = json.optJSONArray("builtProjectKeys")
    if (projectsArr != null) {
      for (i in 0 until projectsArr.length()) {
        projects.add(projectsArr.getString(i))
      }
    }

    return PersistedCampaignState(
      campaignId = campaignId,
      stats = stats,
      pendingCrisisId = pendingCrisisId,
      cityControllers = controllers,
      builtProjectKeys = projects,
    )
  }

  private fun serializeChronicleEntry(entry: ChronicleEntryItem): JSONObject {
    val obj = JSONObject()
    obj.put("id", entry.id)
    obj.put("monthNumber", entry.monthNumber)
    obj.put("monthLabel", entry.monthLabel)
    obj.put("category", entry.category.name)
    obj.put("title", entry.title)
    obj.put("summary", entry.summary)
    obj.put("impactSummary", entry.impactSummary)
    return obj
  }

  private fun deserializeChronicleEntry(json: JSONObject): ChronicleEntryItem {
    val categoryName = json.optString("category", ChronicleCategory.DECISION.name)
    val category =
      try {
        ChronicleCategory.valueOf(categoryName)
      } catch (_: Exception) {
        ChronicleCategory.DECISION
      }

    return ChronicleEntryItem(
      id = json.optString("id", "entry_${System.currentTimeMillis()}"),
      monthNumber = json.optInt("monthNumber", 1),
      monthLabel = json.optString("monthLabel", "يناير 2026"),
      category = category,
      title = json.optString("title", ""),
      summary = json.optString("summary", ""),
      impactSummary = json.optString("impactSummary", ""),
    )
  }
}

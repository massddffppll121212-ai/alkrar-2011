package com.example.domain

enum class AppPage {
  MAIN_HOME,
  ALL_MINISTRIES,
}

enum class CommandActionId {
  // الصفحة الرئيسية (12 زر - 4 صفوف × 3)
  INTERIOR,
  FINANCE,
  DEFENSE,
  GOVERNORATES,
  RESOURCES,
  PEOPLE,
  ECONOMY,
  ELECTRICITY,
  WATER,
  HEALTH,
  EDUCATION,
  SERVICES,

  // الصفحة الثانية - 1. وزارات السيادة
  FOREIGN_AFFAIRS,
  JUSTICE,
  SECURITY,
  PRESIDENTIAL_COUNCIL,

  // الصفحة الثانية - 2. وزارات الاقتصاد
  OIL,
  AGRICULTURE,
  TRADE,
  TRANSPORT,
  TELECOM,
  TOURISM,

  // الصفحة الثانية - 3. وزارات الشعب
  SOCIAL_AFFAIRS,
  ENDOWMENTS,
  YOUTH,
  MEDIA,
  ENVIRONMENT,
  EXPATRIATES,

  // الصفحة الثانية - 4. الأوامر والقرارات
  TAKE_DECISION,
  NEGOTIATIONS,
  MILITARY_ORDERS,
  PROJECTS,
  STOP_PROJECT,
  ALTERNATIVE_PLAN,
}

enum class CityControlStatus(val arabicLabel: String) {
  STATE("تحت سيطرة الدولة"),
  CONTESTED("جبهة متنازع عليها"),
  OPPOSITION("خارج السيطرة"),
}

enum class MapResourceType {
  OIL,
  PORT,
  AGRICULTURE,
  CAPITAL,
}

enum class ChronicleCategory(val arabicLabel: String) {
  DECISION("قرار رئاسي"),
  CRISIS("أزمة طارئة"),
  MILITARY("أمر عسكري"),
  NEGOTIATION("مفاوضات"),
  PROJECT("مشروع تنموي"),
  MONTH("تقرير شهري"),
  SYSTEM("حالة الحملة"),
}

enum class CampaignEndingCode {
  PEACE_VICTORY,
  MILITARY_TRIUMPH,
  ECONOMIC_COLLAPSE,
  UNREST_COLLAPSE,
  TERM_COMPLETED,
}

data class CampaignEndingInfo(
  val code: CampaignEndingCode,
  val title: String,
  val subtitle: String,
  val badgeLabel: String,
  val isVictory: Boolean,
)

enum class BudgetPolicy(val arabicTitle: String) {
  EXPANSION("توسعية وتنموية"),
  BALANCED("متوازنة ومستدامة"),
  AUSTERITY("تقشفية وإسعافية"),
}

data class MinistryBudgetLine(
  val ministryId: CommandActionId,
  val ministryName: String,
  val categoryLabel: String,
  val allocatedMonthlyMillions: Int,
  val currentMetricPercent: Int,
  val metricLabel: String,
)

data class StateBudgetSummary(
  val totalMonthlyRevenueMillions: Int,
  val totalMonthlyExpenseMillions: Int,
  val netMonthlySurplusMillions: Int,
  val treasuryBalanceMillions: Int,
  val oilRevenuesMillions: Int,
  val tradeAndPortsRevenuesMillions: Int,
  val domesticRevenuesMillions: Int,
  val ministryLines: List<MinistryBudgetLine>,
)

data class CommandButtonSpec(
  val id: CommandActionId,
  val title: String,
  val categoryLabel: String,
)

data class GovernanceStats(
  val monthNumber: Int = 1,
  val monthLabel: String = "يناير 2026",
  val treasuryMillions: Int = 1850,
  val dailyIncomeMillions: Int = 34,
  val monthlyIncomeMillions: Int = 1020,
  val monthlyExpenseMillions: Int = 740,
  val cashRatioPercent: Int = 64,
  val treasuryRatioPercent: Int = 36,
  val soldiersCount: Int = 85000,
  val tanksCount: Int = 320,
  val militaryReadinessPercent: Int = 72,
  val securityPercent: Int = 68,
  val stabilityPercent: Int = 62,
  val satisfactionPercent: Int = 57,
  val peacePercent: Int = 44,
  val electricityPercent: Int = 48,
  val waterPercent: Int = 61,
  val healthPercent: Int = 54,
  val educationPercent: Int = 59,
  val servicesPercent: Int = 52,
  val economyGrowthPercent: Int = 63,
  val oilProductionBarrelsK: Int = 65,
  val spentMillions: Double = 1.24,
  val earnedMillions: Double = 3.80,
  val lostMillions: Double = 0.56,
  val successRatePercent: Int = 78,
  val activeProjectName: String = "مشروع التنقيب النفطي مع شركة أجنبية",
  val activeProjectStopped: Boolean = false,
  val activeExplorationPlan: String = "شركة أجنبية (قيد المراجعة)",
  val campaignStatus: String = "ACTIVE",
  val endingCode: CampaignEndingCode? = null,
)

data class MetricLine(
  val label: String,
  val value: String,
)

data class ActionPreset(
  val id: String,
  val title: String,
  val description: String,
  val treasuryDelta: Int = 0,
  val peaceDelta: Int = 0,
  val militaryDelta: Int = 0,
  val stabilityDelta: Int = 0,
  val satisfactionDelta: Int = 0,
  val spentDeltaM: Double = 0.0,
  val earnedDeltaM: Double = 0.0,
  val lostDeltaM: Double = 0.0,
  val resultNote: String,
)

data class CityProjectTemplate(
  val id: String,
  val title: String,
  val description: String,
  val costMillions: Int,
  val monthlyIncomeBonus: Int = 0,
  val stabilityDelta: Int = 0,
  val satisfactionDelta: Int = 0,
  val electricityDelta: Int = 0,
  val waterDelta: Int = 0,
  val securityDelta: Int = 0,
  val oilBonusK: Int = 0,
)

data class YemenMapCity(
  val id: String,
  val name: String,
  val normalizedX: Float,
  val normalizedY: Float,
  val resourceLabel: String,
  val resourceType: MapResourceType,
  val population: String,
  val statusNote: String,
  val controller: CityControlStatus = CityControlStatus.STATE,
  val builtProjectIds: List<String> = emptyList(),
)

data class CrisisOption(
  val id: String,
  val title: String,
  val description: String,
  val treasuryDelta: Int = 0,
  val stabilityDelta: Int = 0,
  val satisfactionDelta: Int = 0,
  val peaceDelta: Int = 0,
  val militaryDelta: Int = 0,
  val electricityDelta: Int = 0,
  val waterDelta: Int = 0,
  val securityDelta: Int = 0,
  val healthDelta: Int = 0,
  val outcomeSummary: String,
)

data class SuddenCrisis(
  val id: String,
  val title: String,
  val categoryLabel: String,
  val description: String,
  val urgentNote: String,
  val options: List<CrisisOption>,
)

data class ChronicleEntryItem(
  val id: String,
  val monthNumber: Int,
  val monthLabel: String,
  val category: ChronicleCategory,
  val title: String,
  val summary: String,
  val impactSummary: String,
)

sealed interface AiAdvisorState {
  data object Idle : AiAdvisorState
  data object Loading : AiAdvisorState
  data class Streaming(val question: String, val answer: String) : AiAdvisorState
  data class Success(val question: String, val answer: String) : AiAdvisorState
  data class Error(val question: String, val message: String) : AiAdvisorState
}

sealed interface DecisionEvalState {
  data object Idle : DecisionEvalState
  data object Evaluating : DecisionEvalState
  data class Completed(
    val decisionText: String,
    val summary: String,
    val deltasText: List<String>,
  ) : DecisionEvalState
  data class Error(val message: String) : DecisionEvalState
}

package com.example

import com.example.data.GameDataRepository
import com.example.data.InMemoryCampaignStorage
import com.example.domain.AppPage
import com.example.domain.BudgetPolicy
import com.example.domain.CampaignEndingCode
import com.example.domain.ChronicleCategory
import com.example.domain.CityControlStatus
import com.example.domain.CommandActionId
import com.example.ui.GameViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun pageLayouts_haveExactRequestedButtonsAndMapCities() {
    assertEquals(12, GameDataRepository.mainPageButtons.size)
    assertEquals(4, GameDataRepository.sovereignButtons.size)
    assertEquals(6, GameDataRepository.economyButtons.size)
    assertEquals(6, GameDataRepository.peopleButtons.size)
    assertEquals(6, GameDataRepository.ordersButtons.size)

    val cityNames = GameDataRepository.yemenMapCities.map { it.name }.toSet()
    assertEquals(
      setOf("صنعاء", "مأرب", "عدن", "تعز", "الحديدة", "المكلا", "حضرموت"),
      cityNames,
    )
  }

  @Test
  fun everyCommandButton_hasQuickInspectMetrics() {
    val viewModel = GameViewModel(campaignStorage = InMemoryCampaignStorage())
    val stats = viewModel.uiState.value.stats

    CommandActionId.entries.forEach { id ->
      val lines = GameDataRepository.getQuickInspectLines(id, stats)
      assertTrue("Expected quick-inspect lines for $id", lines.isNotEmpty())
    }

    val financeLines = GameDataRepository.getQuickInspectLines(CommandActionId.FINANCE, stats)
    assertEquals(6, financeLines.size)

    val defenseLines = GameDataRepository.getQuickInspectLines(CommandActionId.DEFENSE, stats)
    assertTrue(defenseLines.any { it.label.contains("الجنود") })
    assertTrue(defenseLines.any { it.label.contains("الدبابات") })
    assertTrue(defenseLines.any { it.label.contains("الجاهزية") })
  }

  @Test
  fun mapToggleAndPageNavigation_workCorrectly() {
    val viewModel = GameViewModel(campaignStorage = InMemoryCampaignStorage())
    assertTrue(viewModel.uiState.value.isMapVisible)

    viewModel.toggleMap()
    assertFalse(viewModel.uiState.value.isMapVisible)
    viewModel.toggleMap()
    assertTrue(viewModel.uiState.value.isMapVisible)

    viewModel.openSecondPage()
    assertEquals(AppPage.ALL_MINISTRIES, viewModel.uiState.value.currentPage)
    viewModel.returnToHomePage()
    assertEquals(AppPage.MAIN_HOME, viewModel.uiState.value.currentPage)
  }

  @Test
  fun stopProjectAndAlternativePlan_updateStatsAndFeedback() {
    val viewModel = GameViewModel(campaignStorage = InMemoryCampaignStorage())
    val initialTreasury = viewModel.uiState.value.stats.treasuryMillions

    viewModel.executeStopProject()
    assertTrue(viewModel.uiState.value.stats.activeProjectStopped)
    assertEquals(initialTreasury - 420, viewModel.uiState.value.stats.treasuryMillions)
    assertNotNull(viewModel.uiState.value.actionFeedbackMessage)

    val gulfPlan =
      GameDataRepository.getActionPresetsFor(CommandActionId.ALTERNATIVE_PLAN)
        .first { it.id == "alt_gulf" }
    viewModel.executeActionPreset(gulfPlan, CommandActionId.ALTERNATIVE_PLAN)
    assertFalse(viewModel.uiState.value.stats.activeProjectStopped)
    assertEquals("شركة خليجية", viewModel.uiState.value.stats.activeExplorationPlan)
  }

  @Test
  fun step1_monthlyLoopAndSuddenCrisis_advanceAndResolveCleanly() {
    val viewModel = GameViewModel(campaignStorage = InMemoryCampaignStorage())
    assertEquals(1, viewModel.uiState.value.stats.monthNumber)
    assertEquals("يناير 2026", viewModel.uiState.value.stats.monthLabel)

    val startTreasury = viewModel.uiState.value.stats.treasuryMillions
    viewModel.advanceNextMonth()

    assertEquals(2, viewModel.uiState.value.stats.monthNumber)
    assertEquals("فبراير 2026", viewModel.uiState.value.stats.monthLabel)
    assertTrue(viewModel.uiState.value.stats.treasuryMillions > startTreasury)

    val crisis = viewModel.uiState.value.activeCrisis
    assertNotNull("Month 2 should trigger a sudden crisis", crisis)
    assertTrue(viewModel.uiState.value.showCrisisDialog)

    // Cannot advance to month 3 while crisis is unresolved
    viewModel.advanceNextMonth()
    assertEquals(2, viewModel.uiState.value.stats.monthNumber)

    // Resolve crisis
    viewModel.resolveCrisisOption(crisis!!.options.first())
    assertNull(viewModel.uiState.value.activeCrisis)
    assertFalse(viewModel.uiState.value.showCrisisDialog)
    assertTrue(
      viewModel.uiState.value.chronicleEntries.any { it.category == ChronicleCategory.CRISIS }
    )
  }

  @Test
  fun step2_mapWarfareNegotiationAndCityProjects_updateMapControlAndTreasury() {
    val viewModel = GameViewModel(campaignStorage = InMemoryCampaignStorage())

    // Sanaa starts under OPPOSITION; projects cannot be built there yet
    val solar = GameDataRepository.cityProjectTemplates.first { it.id == "solar_grid" }
    viewModel.buildProjectInCity("sanaa", solar)
    assertFalse(
      viewModel.uiState.value.mapCities.first { it.id == "sanaa" }.builtProjectIds.contains("solar_grid")
    )

    // Negotiate Taiz (CONTESTED -> STATE)
    viewModel.negotiateCityControl("taiz")
    assertEquals(
      CityControlStatus.STATE,
      viewModel.uiState.value.mapCities.first { it.id == "taiz" }.controller,
    )

    // Military operation on Hudaydah (CONTESTED -> STATE)
    viewModel.launchMilitaryOperationOnCity("hudaydah")
    assertEquals(
      CityControlStatus.STATE,
      viewModel.uiState.value.mapCities.first { it.id == "hudaydah" }.controller,
    )

    // Now build project in newly controlled Taiz
    val prevIncome = viewModel.uiState.value.stats.monthlyIncomeMillions
    viewModel.buildProjectInCity("taiz", solar)
    assertTrue(
      viewModel.uiState.value.mapCities.first { it.id == "taiz" }.builtProjectIds.contains("solar_grid")
    )
    assertEquals(
      prevIncome + solar.monthlyIncomeBonus,
      viewModel.uiState.value.stats.monthlyIncomeMillions,
    )
  }

  @Test
  fun step3_chronicleAndCampaignEnding_triggerAndResetProperly() {
    val viewModel = GameViewModel(campaignStorage = InMemoryCampaignStorage())
    val trucePreset =
      GameDataRepository.getActionPresetsFor(CommandActionId.NEGOTIATIONS)
        .first { it.id == "neg_truce" }

    // Push peace >= 90 to achieve PEACE_VICTORY
    repeat(5) {
      viewModel.executeActionPreset(trucePreset, CommandActionId.NEGOTIATIONS)
    }

    val ending = viewModel.uiState.value.endingInfo
    assertNotNull(ending)
    assertEquals(CampaignEndingCode.PEACE_VICTORY, ending?.code)
    assertTrue(ending!!.isVictory)
    assertTrue(viewModel.uiState.value.chronicleEntries.size >= 5)

    // Start new campaign resets ending & restores month 1
    viewModel.startNewCampaign()
    assertNull(viewModel.uiState.value.endingInfo)
    assertEquals(1, viewModel.uiState.value.stats.monthNumber)
    assertEquals("ACTIVE", viewModel.uiState.value.stats.campaignStatus)
  }

  @Test
  fun popupAndLongPress_toggleCleanly() {
    val viewModel = GameViewModel(campaignStorage = InMemoryCampaignStorage())

    viewModel.onButtonLongPress(CommandActionId.FINANCE)
    assertEquals(CommandActionId.FINANCE, viewModel.uiState.value.quickInspectId)
    viewModel.dismissQuickInspect()
    assertNull(viewModel.uiState.value.quickInspectId)

    viewModel.onButtonClick(CommandActionId.FINANCE)
    assertEquals(CommandActionId.FINANCE, viewModel.uiState.value.openPopupId)
    viewModel.closePopup()
    assertNull(viewModel.uiState.value.openPopupId)

    viewModel.onButtonClick(CommandActionId.TAKE_DECISION)
    assertTrue(viewModel.uiState.value.showDecisionDialog)
    viewModel.dismissDecisionDialog()
    assertFalse(viewModel.uiState.value.showDecisionDialog)
  }

  @Test
  fun stateBudgetCalculation_computesRevenuesAndMinistryLinesCorrectly() {
    val viewModel = GameViewModel(campaignStorage = InMemoryCampaignStorage())
    val stats = viewModel.uiState.value.stats
    val cities = viewModel.uiState.value.mapCities

    val summary = GameDataRepository.calculateStateBudget(stats, cities)

    assertEquals(stats.treasuryMillions, summary.treasuryBalanceMillions)
    assertEquals(stats.monthlyExpenseMillions, summary.totalMonthlyExpenseMillions)
    assertTrue(summary.totalMonthlyRevenueMillions > 0)
    assertEquals(
      summary.totalMonthlyRevenueMillions - summary.totalMonthlyExpenseMillions,
      summary.netMonthlySurplusMillions,
    )
    assertEquals(6, summary.ministryLines.size)
    val ministryIds = summary.ministryLines.map { it.ministryId }.toSet()
    assertTrue(ministryIds.contains(CommandActionId.ELECTRICITY))
    assertTrue(ministryIds.contains(CommandActionId.WATER))
    assertTrue(ministryIds.contains(CommandActionId.DEFENSE))
    assertTrue(ministryIds.contains(CommandActionId.HEALTH))
    assertTrue(ministryIds.contains(CommandActionId.EDUCATION))
    assertTrue(ministryIds.contains(CommandActionId.SERVICES))
  }

  @Test
  fun adjustMinistryAllocation_updatesExpensesAndIndicators() {
    val viewModel = GameViewModel(campaignStorage = InMemoryCampaignStorage())
    val initialExpense = viewModel.uiState.value.stats.monthlyExpenseMillions
    val initialElec = viewModel.uiState.value.stats.electricityPercent

    viewModel.adjustMinistryAllocation(CommandActionId.ELECTRICITY, 20)

    assertEquals(initialExpense + 20, viewModel.uiState.value.stats.monthlyExpenseMillions)
    assertEquals(initialElec + 4, viewModel.uiState.value.stats.electricityPercent)
    assertNotNull(viewModel.uiState.value.actionFeedbackMessage)
    assertEquals(ChronicleCategory.DECISION, viewModel.uiState.value.chronicleEntries.first().category)

    val initialDefense = viewModel.uiState.value.stats.militaryReadinessPercent
    viewModel.adjustMinistryAllocation(CommandActionId.DEFENSE, -20)
    assertEquals(initialExpense, viewModel.uiState.value.stats.monthlyExpenseMillions)
    assertEquals(initialDefense - 3, viewModel.uiState.value.stats.militaryReadinessPercent)
  }

  @Test
  fun budgetPolicies_applyMacroShiftsCorrectly() {
    val viewModel = GameViewModel(campaignStorage = InMemoryCampaignStorage())

    viewModel.applyBudgetPolicy(BudgetPolicy.EXPANSION)
    assertTrue(viewModel.uiState.value.stats.monthlyExpenseMillions >= 800)
    assertTrue(viewModel.uiState.value.stats.satisfactionPercent >= 60)

    val expenseBeforeAusterity = viewModel.uiState.value.stats.monthlyExpenseMillions
    val treasuryBeforeAusterity = viewModel.uiState.value.stats.treasuryMillions
    viewModel.applyBudgetPolicy(BudgetPolicy.AUSTERITY)
    assertTrue(viewModel.uiState.value.stats.monthlyExpenseMillions < expenseBeforeAusterity)
    assertEquals(treasuryBeforeAusterity + 60, viewModel.uiState.value.stats.treasuryMillions)

    viewModel.applyBudgetPolicy(BudgetPolicy.BALANCED)
    assertTrue(viewModel.uiState.value.stats.cashRatioPercent >= 60)
  }

  @Test
  fun budgetDialog_opensAndClosesCleanly() {
    val viewModel = GameViewModel(campaignStorage = InMemoryCampaignStorage())
    assertFalse(viewModel.uiState.value.showBudgetDialog)

    viewModel.openBudgetDialog()
    assertTrue(viewModel.uiState.value.showBudgetDialog)

    viewModel.dismissBudgetDialog()
    assertFalse(viewModel.uiState.value.showBudgetDialog)
  }
}

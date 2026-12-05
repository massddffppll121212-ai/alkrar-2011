package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.AiAdvisorRepository
import com.example.ai.configureAppCheck
import com.example.data.GameDataRepository
import com.example.data.LocalFileCampaignStorage
import com.example.domain.AppPage
import com.example.domain.CityControlStatus
import com.example.ui.GameViewModel
import com.example.ui.components.AiAdvisorResponseDialog
import com.example.ui.components.CampaignEndingDialog
import com.example.ui.components.CrisisResolutionDialog
import com.example.ui.components.DecisionChronicleDialog
import com.example.ui.components.MinistryDetailPopupDialog
import com.example.ui.components.QuickInspectPopupCard
import com.example.ui.components.StateAndMinistryBudgetsDialog
import com.example.ui.components.TakeDecisionDialog
import com.example.ui.screens.MainHomeScreen
import com.example.ui.screens.SecondMinistriesScreen
import com.example.ui.theme.FinalDecisionTheme
import com.example.ui.theme.MidnightNavy
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Configure Firebase App Check with launch intent before any UI, ViewModels, or AI calls
    configureAppCheck(this, intent)

    enableEdgeToEdge()
    setContent {
      FinalDecisionTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          AppNavigation()
        }
      }
    }
  }
}

@Composable
fun AppNavigation() {
  val viewModel: GameViewModel =
    viewModel(
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) {
                "APPLICATION_KEY missing from CreationExtras"
              }
            GameViewModel(
              campaignStorage = LocalFileCampaignStorage(app),
              aiRepository = AiAdvisorRepository(),
              currentUserId = "local_device",
            )
          }
        },
    )
  FinalDecisionApp(viewModel = viewModel)
}

@Composable
fun FinalDecisionApp(viewModel: GameViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(uiState.quickInspectId) {
    if (uiState.quickInspectId != null) {
      delay(4000L)
      viewModel.dismissQuickInspect()
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MidnightNavy,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      AnimatedContent(
        targetState = uiState.currentPage,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        modifier = Modifier.fillMaxSize(),
        label = "app_page_transition",
      ) { page ->
        when (page) {
          AppPage.MAIN_HOME ->
            MainHomeScreen(
              uiState = uiState,
              onToggleMap = viewModel::toggleMap,
              onSelectMapCity = viewModel::selectMapCity,
              onDismissMapCity = viewModel::dismissMapCity,
              onMilitaryCity = viewModel::launchMilitaryOperationOnCity,
              onNegotiateCity = viewModel::negotiateCityControl,
              onBuildCityProject = viewModel::buildProjectInCity,
              onButtonClick = viewModel::onButtonClick,
              onButtonLongPress = viewModel::onButtonLongPress,
              onAiQueryChange = viewModel::onAiSearchQueryChange,
              onSubmitAiQuestion = viewModel::submitAiQuestion,
              onOpenTakeDecision = viewModel::openDecisionDialog,
              onOpenSecondPage = viewModel::openSecondPage,
              onNextMonth = viewModel::advanceNextMonth,
              onOpenCrisis = viewModel::openCrisisDialog,
              onOpenChronicle = viewModel::openChronicleDialog,
              onOpenBudgets = viewModel::openBudgetDialog,
              onDismissBanner = viewModel::dismissStatusBanner,
              onResetCampaign = viewModel::startNewCampaign,
            )
          AppPage.ALL_MINISTRIES ->
            SecondMinistriesScreen(
              stats = uiState.stats,
              onBackToHome = viewModel::returnToHomePage,
              onButtonClick = viewModel::onButtonClick,
              onButtonLongPress = viewModel::onButtonLongPress,
            )
        }
      }

      AnimatedVisibility(
        visible = uiState.quickInspectId != null,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .padding(horizontal = 14.dp, vertical = 12.dp),
      ) {
        uiState.quickInspectId?.let { inspectId ->
          QuickInspectPopupCard(
            id = inspectId,
            stats = uiState.stats,
            cities = uiState.mapCities,
            onDismiss = viewModel::dismissQuickInspect,
          )
        }
      }
    }
  }

  uiState.openPopupId?.let { popupId ->
    MinistryDetailPopupDialog(
      id = popupId,
      stats = uiState.stats,
      cities = uiState.mapCities,
      feedbackMessage = uiState.actionFeedbackMessage,
      onExecuteStopProject = viewModel::executeStopProject,
      onExecutePreset = { preset -> viewModel.executeActionPreset(preset, popupId) },
      onMilitaryCity = viewModel::launchMilitaryOperationOnCity,
      onNegotiateCity = viewModel::negotiateCityControl,
      onBuildCityProject = viewModel::buildProjectInCity,
      onOpenBudgets = viewModel::openBudgetDialog,
      onDismiss = viewModel::closePopup,
    )
  }

  AiAdvisorResponseDialog(
    state = uiState.aiAdvisorState,
    onDismiss = viewModel::dismissAiDialog,
  )

  if (uiState.showBudgetDialog) {
    val budgetSummary =
      remember(uiState.stats, uiState.mapCities) {
        GameDataRepository.calculateStateBudget(uiState.stats, uiState.mapCities)
      }
    StateAndMinistryBudgetsDialog(
      summary = budgetSummary,
      onAdjustMinistry = viewModel::adjustMinistryAllocation,
      onApplyPolicy = viewModel::applyBudgetPolicy,
      onDismiss = viewModel::dismissBudgetDialog,
    )
  }

  if (uiState.showDecisionDialog) {
    TakeDecisionDialog(
      inputText = uiState.decisionInputText,
      evalState = uiState.decisionEvalState,
      onInputChange = viewModel::onDecisionInputChange,
      onSubmit = viewModel::submitCustomDecision,
      onDismiss = viewModel::dismissDecisionDialog,
    )
  }

  if (uiState.showCrisisDialog && uiState.activeCrisis != null) {
    CrisisResolutionDialog(
      crisis = uiState.activeCrisis!!,
      onSelectOption = viewModel::resolveCrisisOption,
      onDismiss = viewModel::dismissCrisisDialog,
    )
  }

  if (uiState.showChronicleDialog) {
    DecisionChronicleDialog(
      entries = uiState.chronicleEntries,
      onDismiss = viewModel::dismissChronicleDialog,
    )
  }

  uiState.endingInfo?.let { ending ->
    if (!uiState.showChronicleDialog) {
      CampaignEndingDialog(
        ending = ending,
        stats = uiState.stats,
        controlledCitiesCount =
          uiState.mapCities.count { it.controller == CityControlStatus.STATE },
        totalCitiesCount = uiState.mapCities.size,
        onOpenChronicle = viewModel::openChronicleDialog,
        onStartNewCampaign = viewModel::startNewCampaign,
      )
    }
  }
}

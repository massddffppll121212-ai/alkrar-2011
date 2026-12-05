package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameDataRepository
import com.example.domain.CityProjectTemplate
import com.example.domain.CommandActionId
import com.example.domain.YemenMapCity
import com.example.ui.GameUiState
import com.example.ui.components.GoldCommandSquareButton
import com.example.ui.components.MetallicGoldButton
import com.example.ui.components.Yemen3DMapCard
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.OnGoldDark
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SovereignGoldDark
import com.example.ui.theme.SovereignGoldLight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmGoldSurface

@Composable
fun MainHomeScreen(
  uiState: GameUiState,
  onToggleMap: () -> Unit,
  onSelectMapCity: (YemenMapCity) -> Unit,
  onDismissMapCity: () -> Unit,
  onMilitaryCity: (String) -> Unit,
  onNegotiateCity: (String) -> Unit,
  onBuildCityProject: (String, CityProjectTemplate) -> Unit,
  onButtonClick: (CommandActionId) -> Unit,
  onButtonLongPress: (CommandActionId) -> Unit,
  onAiQueryChange: (String) -> Unit,
  onSubmitAiQuestion: () -> Unit,
  onOpenTakeDecision: () -> Unit,
  onOpenSecondPage: () -> Unit,
  onNextMonth: () -> Unit,
  onOpenCrisis: () -> Unit,
  onOpenChronicle: () -> Unit,
  onOpenBudgets: () -> Unit = {},
  onDismissBanner: () -> Unit,
  onResetCampaign: () -> Unit = {},
  onSignOut: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val buttonRows = GameDataRepository.mainPageButtons.chunked(3)

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xFF070A14), MidnightNavy, Color(0xFF070A14))
          )
        ),
    contentAlignment = Alignment.TopCenter,
  ) {
    val maxContentWidth = if (maxWidth > 680.dp) 620.dp else maxWidth

    LazyColumn(
      modifier = Modifier.widthIn(max = maxContentWidth).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top Campaign Bar: Month, Next Month, Chronicle, Cloud Sync, Sign Out
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ElevatedSlate.copy(alpha = 0.92f),
          border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth().testTag("top_campaign_bar"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = SovereignGold,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = uiState.stats.monthLabel,
                style = MaterialTheme.typography.titleSmall,
                color = SovereignGold,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("month_label_text"),
              )
              if (uiState.isSavingCloud || uiState.isCloudLoading) {
                CircularProgressIndicator(
                  color = SovereignGold,
                  strokeWidth = 1.8.dp,
                  modifier = Modifier.size(13.dp),
                )
              } else {
                Icon(
                  imageVector = Icons.Rounded.Save,
                  contentDescription = "محفوظ في ذاكرة الهاتف تلقائياً",
                  tint = PositiveGreen,
                  modifier = Modifier.size(15.dp),
                )
              }
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = WarmGoldSurface,
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.65f)),
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenChronicle)
                    .testTag("open_chronicle_button"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.HistoryEdu,
                    contentDescription = stringResource(R.string.chronicle_button),
                    tint = SovereignGold,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "السجل",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                  )
                }
              }

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = WarmGoldSurface,
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.65f)),
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenBudgets)
                    .testTag("open_budget_top_button"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AccountBalance,
                    contentDescription = "الموازنة العامة",
                    tint = SovereignGold,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "الموازنة",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                  )
                }
              }

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = SovereignGold,
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onNextMonth)
                    .testTag("next_month_button"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = stringResource(R.string.next_month_button),
                    style = MaterialTheme.typography.labelMedium,
                    color = OnGoldDark,
                    fontWeight = FontWeight.ExtraBold,
                  )
                  Icon(
                    imageVector = Icons.Rounded.FastForward,
                    contentDescription = null,
                    tint = OnGoldDark,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }

              IconButton(
                onClick = onResetCampaign,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("reset_campaign_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.RestartAlt,
                  contentDescription = "بدء حملة جديدة",
                  tint = TextSecondary,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }

      // Header: القرار الأخير + الجمهورية اليمنية + صورة الرئيس + زر الخريطة
      item {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Eco,
              contentDescription = null,
              tint = SovereignGold,
              modifier = Modifier.size(22.dp),
            )
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.displayLarge,
              fontSize = 34.sp,
              color = SovereignGold,
              textAlign = TextAlign.Center,
            )
            Icon(
              imageVector = Icons.Rounded.Eco,
              contentDescription = null,
              tint = SovereignGold,
              modifier = Modifier.size(22.dp),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(0.75f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            HorizontalDivider(
              modifier = Modifier.weight(1f),
              color = SovereignGold.copy(alpha = 0.45f),
            )
            Text(
              text = stringResource(R.string.republic_subtitle),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              fontWeight = FontWeight.Bold,
            )
            HorizontalDivider(
              modifier = Modifier.weight(1f),
              color = SovereignGold.copy(alpha = 0.45f),
            )
          }

          Spacer(modifier = Modifier.height(2.dp))

          // Circular President Portrait
          Image(
            painter = painterResource(id = R.drawable.img_president_portrait),
            contentDescription = stringResource(R.string.cd_president_portrait),
            contentScale = ContentScale.Crop,
            modifier =
              Modifier.size(94.dp)
                .clip(CircleShape)
                .border(2.dp, SovereignGold, CircleShape),
          )

          Text(
            text = stringResource(R.string.president_label),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
          )

          // Medium button: فتح / إغلاق الخريطة
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = WarmGoldSurface,
            border = BorderStroke(1.2.dp, SovereignGold.copy(alpha = 0.78f)),
            modifier =
              Modifier.widthIn(min = 210.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleMap)
                .testTag("toggle_map_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Text(
                text = stringResource(R.string.toggle_map_button),
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
              )
              Spacer(modifier = Modifier.size(8.dp))
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = SovereignGold,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }

      // Active Sudden Crisis Alert Banner (Step 1)
      if (uiState.activeCrisis != null) {
        item {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = DangerCrimson.copy(alpha = 0.16f),
            border = BorderStroke(1.4.dp, DangerCrimson),
            modifier = Modifier.fillMaxWidth().testTag("active_crisis_banner"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Warning,
                  contentDescription = stringResource(R.string.crisis_banner_label),
                  tint = DangerCrimson,
                  modifier = Modifier.size(22.dp),
                )
                Column {
                  Text(
                    text = uiState.activeCrisis.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = SovereignGoldLight,
                  )
                  Text(
                    text = uiState.activeCrisis.categoryLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                  )
                }
              }

              Button(
                onClick = onOpenCrisis,
                shape = RoundedCornerShape(10.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = DangerCrimson,
                    contentColor = TextPrimary,
                  ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("open_crisis_button"),
              ) {
                Text(
                  text = stringResource(R.string.resolve_crisis_button),
                  style = MaterialTheme.typography.labelMedium,
                )
              }
            }
          }
        }
      }

      // Status or Cloud Error Banner
      val activeBanner = uiState.cloudErrorMessage ?: uiState.statusBannerMessage
      if (activeBanner != null) {
        val isErr = uiState.cloudErrorMessage != null
        item {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isErr) DangerCrimson.copy(alpha = 0.14f) else WarmGoldSurface,
            border =
              BorderStroke(
                1.dp,
                if (isErr) DangerCrimson.copy(alpha = 0.6f) else SovereignGold.copy(alpha = 0.55f),
              ),
            modifier = Modifier.fillMaxWidth().testTag("status_feedback_banner"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = activeBanner,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
              )
              IconButton(
                onClick = onDismissBanner,
                modifier = Modifier.size(28.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.close_label),
                  tint = TextSecondary,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }
      }

      // 3D Yemen Map (collapsible + interactive control & projects)
      item {
        AnimatedVisibility(
          visible = uiState.isMapVisible,
          enter = fadeIn() + expandVertically(),
          exit = fadeOut() + shrinkVertically(),
        ) {
          Yemen3DMapCard(
            cities = uiState.mapCities,
            selectedCity = uiState.selectedCity,
            onSelectCity = onSelectMapCity,
            onDismissCity = onDismissMapCity,
            onMilitaryCity = onMilitaryCity,
            onNegotiateCity = onNegotiateCity,
            onBuildCityProject = onBuildCityProject,
          )
        }
      }

      // 4 rows × 3 Gold Square Buttons (icon on top, name below)
      items(buttonRows.size) { rowIndex ->
        val rowItems = buttonRows[rowIndex]
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          rowItems.forEach { spec ->
            GoldCommandSquareButton(
              spec = spec,
              onClick = { onButtonClick(spec.id) },
              onLongPress = { onButtonLongPress(spec.id) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Search box: اسأل الذكاء الاصطناعي... + زر موافقة
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0xFF121622),
          border = BorderStroke(1.2.dp, SovereignGold.copy(alpha = 0.65f)),
          modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier = Modifier.weight(1f).padding(horizontal = 6.dp, vertical = 8.dp),
              contentAlignment = Alignment.CenterStart,
            ) {
              if (uiState.aiSearchQuery.isEmpty()) {
                Text(
                  text = stringResource(R.string.ask_ai_placeholder),
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary.copy(alpha = 0.7f),
                )
              }
              BasicTextField(
                value = uiState.aiSearchQuery,
                onValueChange = onAiQueryChange,
                singleLine = true,
                textStyle =
                  TextStyle(
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                  ),
                cursorBrush = SolidColor(SovereignGold),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSubmitAiQuestion() }),
                modifier = Modifier.fillMaxWidth().testTag("ai_search_input"),
              )
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color.Transparent,
              border = BorderStroke(1.dp, SovereignGoldLight.copy(alpha = 0.8f)),
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(10.dp))
                  .background(
                    Brush.verticalGradient(
                      colors = listOf(SovereignGoldLight, SovereignGold, SovereignGoldDark)
                    )
                  )
                  .clickable(onClick = onSubmitAiQuestion)
                  .testTag("ai_confirm_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = OnGoldDark,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = stringResource(R.string.confirm_ai_button),
                  style = MaterialTheme.typography.labelLarge,
                  color = OnGoldDark,
                )
              }
            }
          }
        }
      }

      // Medium Gold CTA Button: اتخاذ قرار
      item {
        MetallicGoldButton(
          text = stringResource(R.string.take_decision_button),
          onClick = onOpenTakeDecision,
          modifier = Modifier.fillMaxWidth(0.68f).testTag("home_take_decision_button"),
        )
      }

      // Navigation Button to Page 2: باقي الوزارات والخدمات ➡️
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = WarmGoldSurface,
          border = BorderStroke(1.2.dp, SovereignGold.copy(alpha = 0.72f)),
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .clickable(onClick = onOpenSecondPage)
              .testTag("open_second_page_button"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Text(
              text = stringResource(R.string.more_ministries_button),
              style = MaterialTheme.typography.titleMedium,
              color = SovereignGold,
              fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.size(8.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              tint = SovereignGold,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      item {
        Text(
          text = stringResource(R.string.long_press_hint),
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary.copy(alpha = 0.75f),
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

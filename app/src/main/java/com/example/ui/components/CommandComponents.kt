package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Announcement
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.OilBarrel
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.GameDataRepository
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.LinearProgressIndicator
import com.example.domain.ActionPreset
import com.example.domain.AiAdvisorState
import com.example.domain.BudgetPolicy
import com.example.domain.CampaignEndingInfo
import com.example.domain.ChronicleCategory
import com.example.domain.ChronicleEntryItem
import com.example.domain.CityControlStatus
import com.example.domain.CityProjectTemplate
import com.example.domain.CommandActionId
import com.example.domain.CommandButtonSpec
import com.example.domain.CrisisOption
import com.example.domain.DecisionEvalState
import com.example.domain.GovernanceStats
import com.example.domain.MinistryBudgetLine
import com.example.domain.StateBudgetSummary
import com.example.domain.SuddenCrisis
import com.example.domain.YemenMapCity
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NorthEmerald
import com.example.ui.theme.OnGoldDark
import com.example.ui.theme.PeaceTeal
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SovereignGoldDark
import com.example.ui.theme.SovereignGoldLight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasuryGold
import com.example.ui.theme.WarmGoldSurface

fun commandActionIcon(id: CommandActionId): ImageVector =
  when (id) {
    CommandActionId.INTERIOR -> Icons.Rounded.LocalPolice
    CommandActionId.FINANCE -> Icons.Rounded.AccountBalanceWallet
    CommandActionId.DEFENSE -> Icons.Rounded.Shield
    CommandActionId.GOVERNORATES -> Icons.Rounded.LocationOn
    CommandActionId.RESOURCES -> Icons.Rounded.Inventory2
    CommandActionId.PEOPLE -> Icons.Rounded.Groups
    CommandActionId.ECONOMY -> Icons.Rounded.ShowChart
    CommandActionId.ELECTRICITY -> Icons.Rounded.Bolt
    CommandActionId.WATER -> Icons.Rounded.WaterDrop
    CommandActionId.HEALTH -> Icons.Rounded.LocalHospital
    CommandActionId.EDUCATION -> Icons.Rounded.School
    CommandActionId.SERVICES -> Icons.Rounded.HomeRepairService
    CommandActionId.FOREIGN_AFFAIRS -> Icons.Rounded.Public
    CommandActionId.JUSTICE -> Icons.Rounded.Balance
    CommandActionId.SECURITY -> Icons.Rounded.Security
    CommandActionId.PRESIDENTIAL_COUNCIL -> Icons.Rounded.AccountBalance
    CommandActionId.OIL -> Icons.Rounded.OilBarrel
    CommandActionId.AGRICULTURE -> Icons.Rounded.Agriculture
    CommandActionId.TRADE -> Icons.Rounded.Storefront
    CommandActionId.TRANSPORT -> Icons.Rounded.DirectionsBus
    CommandActionId.TELECOM -> Icons.Rounded.CellTower
    CommandActionId.TOURISM -> Icons.Rounded.FlightTakeoff
    CommandActionId.SOCIAL_AFFAIRS -> Icons.Rounded.VolunteerActivism
    CommandActionId.ENDOWMENTS -> Icons.Rounded.Mosque
    CommandActionId.YOUTH -> Icons.Rounded.Apartment
    CommandActionId.MEDIA -> Icons.AutoMirrored.Rounded.Announcement
    CommandActionId.ENVIRONMENT -> Icons.Rounded.Eco
    CommandActionId.EXPATRIATES -> Icons.Rounded.Luggage
    CommandActionId.TAKE_DECISION -> Icons.Rounded.Gavel
    CommandActionId.NEGOTIATIONS -> Icons.Rounded.Handshake
    CommandActionId.MILITARY_ORDERS -> Icons.Rounded.MilitaryTech
    CommandActionId.PROJECTS -> Icons.Rounded.Engineering
    CommandActionId.STOP_PROJECT -> Icons.Rounded.PauseCircle
    CommandActionId.ALTERNATIVE_PLAN -> Icons.Rounded.AltRoute
  }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GoldCommandSquareButton(
  spec: CommandButtonSpec,
  onClick: () -> Unit,
  onLongPress: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = Color.Transparent,
    border = BorderStroke(1.2.dp, SovereignGold.copy(alpha = 0.72f)),
    modifier =
      modifier
        .height(82.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(
          Brush.verticalGradient(
            colors = listOf(WarmGoldSurface, Color(0xFF121726))
          )
        )
        .combinedClickable(
          onClick = onClick,
          onLongClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongPress()
          },
        )
        .testTag("cmd_btn_${spec.id.name.lowercase()}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = commandActionIcon(spec.id),
        contentDescription = spec.title,
        tint = SovereignGold,
        modifier = Modifier.size(26.dp),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = spec.title,
        style = MaterialTheme.typography.labelMedium,
        color = TextPrimary,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun QuickInspectPopupCard(
  id: CommandActionId,
  stats: GovernanceStats,
  cities: List<YemenMapCity>,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val spec = GameDataRepository.allButtonSpecs[id] ?: return
  val lines = GameDataRepository.getQuickInspectLines(id, stats, cities)

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = Color(0xFF141A29),
    border = BorderStroke(1.5.dp, SovereignGold),
    shadowElevation = 14.dp,
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onDismiss)
        .testTag("quick_inspect_box"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = commandActionIcon(id),
            contentDescription = spec.title,
            tint = SovereignGold,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = "${spec.title} • معاينة سريعة",
            style = MaterialTheme.typography.titleSmall,
            color = SovereignGold,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(32.dp).testTag("close_quick_inspect"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.close_label),
            tint = TextSecondary,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      HorizontalDivider(color = SlateBorder)

      lines.forEach { line ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = line.label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
          Text(
            text = line.value,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
fun MinistryDetailPopupDialog(
  id: CommandActionId,
  stats: GovernanceStats,
  cities: List<YemenMapCity>,
  feedbackMessage: String?,
  onExecuteStopProject: () -> Unit,
  onExecutePreset: (ActionPreset) -> Unit,
  onMilitaryCity: (String) -> Unit,
  onNegotiateCity: (String) -> Unit,
  onBuildCityProject: (String, CityProjectTemplate) -> Unit,
  onOpenBudgets: () -> Unit = {},
  onDismiss: () -> Unit,
) {
  val spec = GameDataRepository.allButtonSpecs[id] ?: return
  val lines = GameDataRepository.getQuickInspectLines(id, stats, cities)
  val presets = GameDataRepository.getActionPresetsFor(id)
  val nonStateCities = cities.filter { it.controller != CityControlStatus.STATE }
  val stateCities = cities.filter { it.controller == CityControlStatus.STATE }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = SlateCard,
      border = BorderStroke(1.5.dp, SovereignGold),
      modifier = Modifier.fillMaxWidth().testTag("ministry_detail_popup"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(max = 580.dp)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = commandActionIcon(id),
              contentDescription = spec.title,
              tint = SovereignGold,
              modifier = Modifier.size(26.dp),
            )
            Column {
              Text(
                text = spec.title,
                style = MaterialTheme.typography.titleLarge,
                color = SovereignGold,
              )
              Text(
                text = spec.categoryLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = ElevatedSlate,
            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)),
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onDismiss)
                .testTag("close_popup_x"),
          ) {
            Box(
              modifier = Modifier.size(40.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.close_label),
                tint = TextPrimary,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }

        HorizontalDivider(color = SlateBorder)

        // Metrics List
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MidnightNavy.copy(alpha = 0.75f),
          border = BorderStroke(1.dp, SlateBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            lines.forEach { line ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = line.label,
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary,
                )
                Text(
                  text = line.value,
                  style = MaterialTheme.typography.titleSmall,
                  color = SovereignGoldLight,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }

        if (id == CommandActionId.FINANCE || id == CommandActionId.ECONOMY) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = SovereignGold.copy(alpha = 0.15f),
            border = BorderStroke(1.2.dp, SovereignGold),
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = {
                  onDismiss()
                  onOpenBudgets()
                })
                .testTag("open_budget_dialog_from_ministry"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.AccountBalance,
                contentDescription = null,
                tint = SovereignGold,
                modifier = Modifier.size(22.dp),
              )
              Spacer(modifier = Modifier.size(8.dp))
              Text(
                text = "إدارة ميزانية الدولة ومخصصات الوزارات 📊",
                style = MaterialTheme.typography.titleSmall,
                color = SovereignGoldLight,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        // Step 2 Map Targets for MILITARY_ORDERS / NEGOTIATIONS / PROJECTS / GOVERNORATES
        if (id == CommandActionId.MILITARY_ORDERS && nonStateCities.isNotEmpty()) {
          Text(
            text = "عمليات ميدانية على المحافظات (تغيّر خريطة السيطرة):",
            style = MaterialTheme.typography.titleSmall,
            color = SovereignGold,
          )
          nonStateCities.forEach { city ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = DangerCrimson.copy(alpha = 0.12f),
              border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.55f)),
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onMilitaryCity(city.id) }
                  .testTag("popup_military_${city.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "توجيه عملية إلى ${city.name}",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                  )
                  Text(
                    text = "الوضع الحالي: ${city.controller.arabicLabel} • التكلفة 180 مليون",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                  )
                }
                Text(
                  text = "تنفيذ ⚔️",
                  style = MaterialTheme.typography.labelLarge,
                  color = DangerCrimson,
                )
              }
            }
          }
        }

        if (id == CommandActionId.NEGOTIATIONS && nonStateCities.isNotEmpty()) {
          Text(
            text = "مفاوضات محلية لضم المحافظات سلمياً:",
            style = MaterialTheme.typography.titleSmall,
            color = SovereignGold,
          )
          nonStateCities.forEach { city ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = PeaceTeal.copy(alpha = 0.12f),
              border = BorderStroke(1.dp, PeaceTeal.copy(alpha = 0.55f)),
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onNegotiateCity(city.id) }
                  .testTag("popup_negotiate_${city.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "مسار تفاوضي في ${city.name}",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                  )
                  Text(
                    text = "الوضع الحالي: ${city.controller.arabicLabel} • التكلفة 90 مليون",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                  )
                }
                Text(
                  text = "تفاوض 🤝",
                  style = MaterialTheme.typography.labelLarge,
                  color = PeaceTeal,
                )
              }
            }
          }
        }

        if (id == CommandActionId.PROJECTS && stateCities.isNotEmpty()) {
          val nextBuildable =
            stateCities.firstNotNullOfOrNull { city ->
              GameDataRepository.cityProjectTemplates
                .firstOrNull { !city.builtProjectIds.contains(it.id) }
                ?.let { proj -> city to proj }
            }
          if (nextBuildable != null) {
            val (targetCity, proj) = nextBuildable
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = WarmGoldSurface,
              border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)),
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onBuildCityProject(targetCity.id, proj) }
                  .testTag("popup_city_project_quick"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "بناء «${proj.title}» في ${targetCity.name}",
                  style = MaterialTheme.typography.titleSmall,
                  color = SovereignGold,
                )
                Text(
                  text = "${proj.description} (التكلفة: ${proj.costMillions} مليون)",
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary,
                )
              }
            }
          }
        }

        if (id == CommandActionId.GOVERNORATES) {
          Text(
            text = "حالة المحاور على الخريطة:",
            style = MaterialTheme.typography.titleSmall,
            color = SovereignGold,
          )
          cities.forEach { city ->
            val color =
              when (city.controller) {
                CityControlStatus.STATE -> NorthEmerald
                CityControlStatus.CONTESTED -> TreasuryGold
                CityControlStatus.OPPOSITION -> DangerCrimson
              }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${city.name} (${city.builtProjectIds.size} مشاريع)",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
              )
              Text(
                text = city.controller.arabicLabel,
                style = MaterialTheme.typography.labelMedium,
                color = color,
              )
            }
          }
        }

        // Special case: إيقاف مشروع
        if (id == CommandActionId.STOP_PROJECT) {
          val remaining = (stats.treasuryMillions - 420).coerceAtLeast(0)
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = DangerCrimson.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "تفاصيل إيقاف المشروع",
                style = MaterialTheme.typography.titleSmall,
                color = DangerCrimson,
              )
              Text(
                text = "• كم خسرت عند الإيقاف: 420 مليون (0.42M)",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
              )
              Text(
                text = "• كم بقي في الخزينة: $remaining مليون",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
              )
            }
          }

          Button(
            onClick = onExecuteStopProject,
            enabled = !stats.activeProjectStopped,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DangerCrimson, contentColor = TextPrimary),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("confirm_stop_project"),
          ) {
            Text(
              text = if (stats.activeProjectStopped) "تم إيقاف المشروع" else "تأكيد إيقاف المشروع",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }

        // Presets
        if (presets.isNotEmpty()) {
          Text(
            text =
              if (id == CommandActionId.ALTERNATIVE_PLAN) "بديل للتنقيب مع شركة أجنبية:"
              else "خيارات التنفيذ الاستراتيجية:",
            style = MaterialTheme.typography.titleSmall,
            color = SovereignGold,
          )
          presets.forEach { preset ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = WarmGoldSurface,
              border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f)),
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onExecutePreset(preset) }
                  .testTag("preset_${preset.id}"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Text(
                  text = preset.title,
                  style = MaterialTheme.typography.titleSmall,
                  color = SovereignGold,
                )
                Text(
                  text = preset.description,
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary,
                )
              }
            }
          }
        }

        if (feedbackMessage != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = PositiveGreen.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, PositiveGreen.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().testTag("popup_feedback_banner"),
          ) {
            Text(
              text = feedbackMessage,
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun CrisisResolutionDialog(
  crisis: SuddenCrisis,
  onSelectOption: (CrisisOption) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = SlateCard,
      border = BorderStroke(1.6.dp, DangerCrimson),
      modifier = Modifier.fillMaxWidth().testTag("crisis_resolution_dialog"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(max = 580.dp)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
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
              contentDescription = crisis.title,
              tint = DangerCrimson,
              modifier = Modifier.size(26.dp),
            )
            Column {
              Text(
                text = crisis.title,
                style = MaterialTheme.typography.titleLarge,
                color = SovereignGold,
              )
              Text(
                text = crisis.categoryLabel,
                style = MaterialTheme.typography.labelSmall,
                color = DangerCrimson,
              )
            }
          }

          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.close_label),
              tint = TextSecondary,
            )
          }
        }

        HorizontalDivider(color = SlateBorder)

        Text(
          text = crisis.description,
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
        )

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = DangerCrimson.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = crisis.urgentNote,
            style = MaterialTheme.typography.labelMedium,
            color = SovereignGoldLight,
            modifier = Modifier.padding(10.dp),
          )
        }

        Text(
          text = "اختر قرار التعامل مع الأزمة:",
          style = MaterialTheme.typography.titleSmall,
          color = SovereignGold,
        )

        crisis.options.forEach { option ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = WarmGoldSurface,
            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.65f)),
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelectOption(option) }
                .testTag("crisis_option_${option.id}"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = option.title,
                style = MaterialTheme.typography.titleSmall,
                color = SovereignGold,
              )
              Text(
                text = option.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun DecisionChronicleDialog(
  entries: List<ChronicleEntryItem>,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = SlateCard,
      border = BorderStroke(1.5.dp, SovereignGold),
      modifier = Modifier.fillMaxWidth().testTag("decision_chronicle_dialog"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(max = 580.dp)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.HistoryEdu,
              contentDescription = stringResource(R.string.chronicle_title),
              tint = SovereignGold,
            )
            Text(
              text = stringResource(R.string.chronicle_title),
              style = MaterialTheme.typography.titleLarge,
              color = SovereignGold,
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_chronicle_dialog")) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.close_label),
              tint = TextSecondary,
            )
          }
        }

        HorizontalDivider(color = SlateBorder)

        Column(
          modifier = Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (entries.isEmpty()) {
            Text(
              text = "لم تُسجَّل قرارات بعد في هذه الحملة.",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
            )
          } else {
            entries.forEach { entry ->
              val badgeColor =
                when (entry.category) {
                  ChronicleCategory.CRISIS -> DangerCrimson
                  ChronicleCategory.MILITARY -> Color(0xFFFB7185)
                  ChronicleCategory.NEGOTIATION -> PeaceTeal
                  ChronicleCategory.PROJECT -> PositiveGreen
                  ChronicleCategory.DECISION -> SovereignGold
                  ChronicleCategory.MONTH, ChronicleCategory.SYSTEM -> SovereignGoldLight
                }
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MidnightNavy,
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = entry.category.arabicLabel,
                      style = MaterialTheme.typography.labelSmall,
                      color = badgeColor,
                    )
                    Text(
                      text = entry.monthLabel,
                      style = MaterialTheme.typography.labelSmall,
                      color = TextSecondary,
                    )
                  }
                  Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                  )
                  Text(
                    text = entry.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                  )
                  if (entry.impactSummary.isNotBlank()) {
                    Text(
                      text = entry.impactSummary,
                      style = MaterialTheme.typography.labelSmall,
                      color = SovereignGoldLight,
                    )
                  }
                }
              }
            }
          }
        }

        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = OnGoldDark),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Text(text = stringResource(R.string.close_label), style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
fun CampaignEndingDialog(
  ending: CampaignEndingInfo,
  stats: GovernanceStats,
  controlledCitiesCount: Int,
  totalCitiesCount: Int,
  onOpenChronicle: () -> Unit,
  onStartNewCampaign: () -> Unit,
) {
  val accentColor = if (ending.isVictory) SovereignGold else DangerCrimson

  Dialog(onDismissRequest = {}) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = SlateCard,
      border = BorderStroke(2.dp, accentColor),
      modifier = Modifier.fillMaxWidth().testTag("campaign_ending_dialog"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector = if (ending.isVictory) Icons.Rounded.EmojiEvents else Icons.Rounded.Warning,
          contentDescription = ending.title,
          tint = accentColor,
          modifier = Modifier.size(44.dp),
        )

        Surface(
          shape = RoundedCornerShape(99.dp),
          color = accentColor.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
        ) {
          Text(
            text = ending.badgeLabel,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
        }

        Text(
          text = ending.title,
          style = MaterialTheme.typography.headlineSmall,
          color = SovereignGold,
          textAlign = TextAlign.Center,
        )

        Text(
          text = ending.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MidnightNavy,
          border = BorderStroke(1.dp, SlateBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            MetricSummaryRow("المدة المنقضية", "${stats.monthNumber} شهراً (${stats.monthLabel})")
            MetricSummaryRow("الخزينة الختامية", "${stats.treasuryMillions} مليون")
            MetricSummaryRow("مؤشر السلام", "${stats.peacePercent}%")
            MetricSummaryRow("الاستقرار ورضا الشعب", "${stats.stabilityPercent}% / ${stats.satisfactionPercent}%")
            MetricSummaryRow("المحاور تحت السيطرة", "$controlledCitiesCount / $totalCitiesCount")
            MetricSummaryRow("نسبة النجاح العام", "${stats.successRatePercent}%")
          }
        }

        OutlinedButton(
          onClick = onOpenChronicle,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Text(text = stringResource(R.string.chronicle_button), color = SovereignGold)
        }

        Button(
          onClick = onStartNewCampaign,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = OnGoldDark),
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("new_campaign_button"),
        ) {
          Text(
            text = stringResource(R.string.new_campaign_button),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }
    }
  }
}

@Composable
private fun MetricSummaryRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    Text(
      text = value,
      style = MaterialTheme.typography.labelMedium,
      color = SovereignGoldLight,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun AiAdvisorResponseDialog(
  state: AiAdvisorState,
  onDismiss: () -> Unit,
) {
  if (state is AiAdvisorState.Idle) return

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = SlateCard,
      border = BorderStroke(1.5.dp, SovereignGold),
      modifier = Modifier.fillMaxWidth().testTag("ai_advisor_dialog"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(max = 520.dp)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = stringResource(R.string.ai_advisor_title),
              tint = SovereignGold,
            )
            Text(
              text = stringResource(R.string.ai_advisor_title),
              style = MaterialTheme.typography.titleLarge,
              color = SovereignGold,
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_ai_dialog")) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.close_label),
              tint = TextSecondary,
            )
          }
        }

        HorizontalDivider(color = SlateBorder)

        when (state) {
          AiAdvisorState.Loading -> {
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CircularProgressIndicator(color = SovereignGold, modifier = Modifier.size(28.dp))
              Spacer(modifier = Modifier.size(12.dp))
              Text(
                text = "جاري استشارة الذكاء الاصطناعي...",
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
              )
            }
          }
          is AiAdvisorState.Streaming -> {
            Text(
              text = "سؤالك: ${state.question}",
              style = MaterialTheme.typography.labelMedium,
              color = SovereignGoldLight,
            )
            Text(
              text = state.answer,
              style = MaterialTheme.typography.bodyLarge,
              color = TextPrimary,
            )
          }
          is AiAdvisorState.Success -> {
            Text(
              text = "سؤالك: ${state.question}",
              style = MaterialTheme.typography.labelMedium,
              color = SovereignGoldLight,
            )
            Text(
              text = state.answer,
              style = MaterialTheme.typography.bodyLarge,
              color = TextPrimary,
            )
          }
          is AiAdvisorState.Error -> {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = DangerCrimson.copy(alpha = 0.14f),
              border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.5f)),
            ) {
              Text(
                text = state.message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
          AiAdvisorState.Idle -> Unit
        }

        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = OnGoldDark),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Text(text = stringResource(R.string.close_label), style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TakeDecisionDialog(
  inputText: String,
  evalState: DecisionEvalState,
  onInputChange: (String) -> Unit,
  onSubmit: () -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = SlateCard,
      border = BorderStroke(1.5.dp, SovereignGold),
      modifier = Modifier.fillMaxWidth().testTag("take_decision_dialog"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(max = 540.dp)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Gavel,
              contentDescription = stringResource(R.string.decision_dialog_title),
              tint = SovereignGold,
            )
            Text(
              text = stringResource(R.string.decision_dialog_title),
              style = MaterialTheme.typography.titleLarge,
              color = SovereignGold,
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_decision_dialog")) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.close_label),
              tint = TextSecondary,
            )
          }
        }

        HorizontalDivider(color = SlateBorder)

        OutlinedTextField(
          value = inputText,
          onValueChange = onInputChange,
          placeholder = {
            Text(
              text = stringResource(R.string.decision_input_hint),
              color = TextSecondary,
            )
          },
          minLines = 3,
          maxLines = 5,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = SovereignGold,
              unfocusedBorderColor = SlateBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
              cursorColor = SovereignGold,
              focusedContainerColor = MidnightNavy,
              unfocusedContainerColor = MidnightNavy,
            ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("decision_text_field"),
        )

        when (evalState) {
          DecisionEvalState.Idle -> Unit
          DecisionEvalState.Evaluating -> {
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CircularProgressIndicator(color = SovereignGold, modifier = Modifier.size(24.dp))
              Spacer(modifier = Modifier.size(10.dp))
              Text(
                text = "جاري تحليل آثار القرار على الدولة...",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
              )
            }
          }
          is DecisionEvalState.Completed -> {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MidnightNavy,
              border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.6f)),
              modifier = Modifier.fillMaxWidth().testTag("decision_result_box"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "النتيجة على المؤشرات:",
                  style = MaterialTheme.typography.titleSmall,
                  color = SovereignGold,
                )
                Text(
                  text = evalState.summary,
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextPrimary,
                )
                if (evalState.deltasText.isNotEmpty()) {
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    evalState.deltasText.forEach { delta ->
                      Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = WarmGoldSurface,
                        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f)),
                      ) {
                        Text(
                          text = delta,
                          style = MaterialTheme.typography.labelSmall,
                          color = SovereignGoldLight,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
          is DecisionEvalState.Error -> {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = DangerCrimson.copy(alpha = 0.14f),
              border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.5f)),
            ) {
              Text(
                text = evalState.message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Text(text = stringResource(R.string.close_label), color = TextPrimary)
          }

          Button(
            onClick = onSubmit,
            enabled = inputText.isNotBlank() && evalState !is DecisionEvalState.Evaluating,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = OnGoldDark),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier.weight(1.4f).minimumInteractiveComponentSize().testTag("submit_decision_button"),
          ) {
            Text(
              text = stringResource(R.string.decision_submit),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

@Composable
fun MetallicGoldButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .height(52.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(
          Brush.verticalGradient(
            colors = listOf(SovereignGoldLight, SovereignGold, SovereignGoldDark)
          )
        )
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      color = OnGoldDark,
    )
  }
}

@Composable
fun StateAndMinistryBudgetsDialog(
  summary: StateBudgetSummary,
  onAdjustMinistry: (CommandActionId, Int) -> Unit,
  onApplyPolicy: (BudgetPolicy) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = SlateCard,
      border = BorderStroke(1.5.dp, SovereignGold),
      modifier = Modifier.fillMaxWidth().testTag("state_budgets_dialog"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(max = 640.dp)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Rounded.AccountBalance,
              contentDescription = null,
              tint = SovereignGold,
              modifier = Modifier.size(28.dp),
            )
            Column {
              Text(
                text = "ميزانية الدولة ومخصصات الوزارات",
                style = MaterialTheme.typography.titleLarge,
                color = SovereignGold,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "إدارة الموارد السيادية والإنفاق الحكومي الشهري",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = ElevatedSlate,
            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)),
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onDismiss)
                .testTag("close_budget_dialog_x"),
          ) {
            Box(
              modifier = Modifier.size(40.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.close_label),
                tint = TextPrimary,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }

        HorizontalDivider(color = SlateBorder)

        // National Macro Budget Card (Revenues vs Expenses vs Net)
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MidnightNavy.copy(alpha = 0.85f),
          border = BorderStroke(1.dp, SlateBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "الموازنة العامة للدولة (شهرياً)",
              style = MaterialTheme.typography.titleSmall,
              color = SovereignGoldLight,
              fontWeight = FontWeight.Bold,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = "إجمالي الإيرادات",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextSecondary,
                )
                Text(
                  text = "${summary.totalMonthlyRevenueMillions} مليون",
                  style = MaterialTheme.typography.titleMedium,
                  color = PositiveGreen,
                  fontWeight = FontWeight.Bold,
                )
              }
              Column {
                Text(
                  text = "إجمالي النفقات",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextSecondary,
                )
                Text(
                  text = "${summary.totalMonthlyExpenseMillions} مليون",
                  style = MaterialTheme.typography.titleMedium,
                  color = SovereignGold,
                  fontWeight = FontWeight.Bold,
                )
              }
              Column {
                Text(
                  text = if (summary.netMonthlySurplusMillions >= 0) "الفائض الشهري" else "العجز المالي",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextSecondary,
                )
                val isPositive = summary.netMonthlySurplusMillions >= 0
                val netLabel = if (isPositive) "+${summary.netMonthlySurplusMillions}م" else "${summary.netMonthlySurplusMillions}م"
                Text(
                  text = netLabel,
                  style = MaterialTheme.typography.titleMedium,
                  color = if (isPositive) PositiveGreen else DangerCrimson,
                  fontWeight = FontWeight.Bold,
                )
              }
            }

            HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "مصادر الدخل:",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
              Text(
                text = "نفط: ${summary.oilRevenuesMillions}م • موانئ: ${summary.tradeAndPortsRevenuesMillions}م • محلي: ${summary.domesticRevenuesMillions}م",
                style = MaterialTheme.typography.labelSmall,
                color = SovereignGoldLight,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "رصيد الخزينة العامة الحالية:",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
              )
              Text(
                text = "${summary.treasuryBalanceMillions} مليون",
                style = MaterialTheme.typography.titleSmall,
                color = SovereignGold,
                fontWeight = FontWeight.ExtraBold,
              )
            }
          }
        }

        // Macro Policies
        Text(
          text = "السياسات المالية الكبرى:",
          style = MaterialTheme.typography.titleSmall,
          color = SovereignGold,
          fontWeight = FontWeight.Bold,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = PositiveGreen.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, PositiveGreen.copy(alpha = 0.6f)),
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onApplyPolicy(BudgetPolicy.EXPANSION) }
                .testTag("policy_expansion"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "🟢 توسعية",
                style = MaterialTheme.typography.labelMedium,
                color = PositiveGreen,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "+120م للخدمات",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontSize = 10.sp,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = WarmGoldSurface,
            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)),
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onApplyPolicy(BudgetPolicy.BALANCED) }
                .testTag("policy_balanced"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "⚖️ متوازنة",
                style = MaterialTheme.typography.labelMedium,
                color = SovereignGold,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "فائض 20% دائم",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontSize = 10.sp,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = DangerCrimson.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.6f)),
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onApplyPolicy(BudgetPolicy.AUSTERITY) }
                .testTag("policy_austerity"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "🔴 تقشفية",
                style = MaterialTheme.typography.labelMedium,
                color = DangerCrimson,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "-25% من النفقات",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontSize = 10.sp,
              )
            }
          }
        }

        // Section: Ministry Allocations
        Text(
          text = "مخصصات ميزانيات الوزارات القطاعية:",
          style = MaterialTheme.typography.titleSmall,
          color = SovereignGold,
          fontWeight = FontWeight.Bold,
        )

        summary.ministryLines.forEach { line ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = ElevatedSlate.copy(alpha = 0.8f),
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth().testTag("ministry_budget_${line.ministryId.name}"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = commandActionIcon(line.ministryId),
                    contentDescription = null,
                    tint = SovereignGold,
                    modifier = Modifier.size(20.dp),
                  )
                  Column {
                    Text(
                      text = line.ministryName,
                      style = MaterialTheme.typography.titleSmall,
                      color = TextPrimary,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = line.categoryLabel,
                      style = MaterialTheme.typography.labelSmall,
                      color = TextSecondary,
                    )
                  }
                }

                Text(
                  text = "${line.allocatedMonthlyMillions} مليون/شهرياً",
                  style = MaterialTheme.typography.titleSmall,
                  color = SovereignGoldLight,
                  fontWeight = FontWeight.Bold,
                )
              }

              // Progress Bar of the ministry's health / metric
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = line.metricLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                  )
                  val barColor = when {
                    line.currentMetricPercent >= 60 -> PositiveGreen
                    line.currentMetricPercent >= 40 -> SovereignGold
                    else -> DangerCrimson
                  }
                  Text(
                    text = "${line.currentMetricPercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = barColor,
                    fontWeight = FontWeight.Bold,
                  )
                }

                val progressFraction = (line.currentMetricPercent / 100f).coerceIn(0f, 1f)
                LinearProgressIndicator(
                  progress = { progressFraction },
                  modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                  color = when {
                    line.currentMetricPercent >= 60 -> PositiveGreen
                    line.currentMetricPercent >= 40 -> SovereignGold
                    else -> DangerCrimson
                  },
                  trackColor = MidnightNavy,
                )
              }

              // Adjust buttons
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = DangerCrimson.copy(alpha = 0.15f),
                  border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.5f)),
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(8.dp))
                      .clickable { onAdjustMinistry(line.ministryId, -20) }
                      .testTag("budget_down_${line.ministryId.name}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Remove,
                      contentDescription = null,
                      tint = DangerCrimson,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = "-20 مليون",
                      style = MaterialTheme.typography.labelSmall,
                      color = DangerCrimson,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }

                Spacer(modifier = Modifier.size(8.dp))

                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = PositiveGreen.copy(alpha = 0.15f),
                  border = BorderStroke(1.dp, PositiveGreen.copy(alpha = 0.5f)),
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(8.dp))
                      .clickable { onAdjustMinistry(line.ministryId, 20) }
                      .testTag("budget_up_${line.ministryId.name}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Add,
                      contentDescription = null,
                      tint = PositiveGreen,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = "+20 مليون",
                      style = MaterialTheme.typography.labelSmall,
                      color = PositiveGreen,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }
          }
        }

        // Close button
        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = OnGoldDark),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("close_budget_dialog_btn"),
        ) {
          Text(
            text = "تم وحفظ تعديلات الموازنة",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}


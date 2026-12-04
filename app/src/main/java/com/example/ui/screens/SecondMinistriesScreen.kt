package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameDataRepository
import com.example.domain.CommandActionId
import com.example.domain.CommandButtonSpec
import com.example.domain.GovernanceStats
import com.example.ui.components.GoldCommandSquareButton
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmGoldSurface
import java.util.Locale

@Composable
fun SecondMinistriesScreen(
  stats: GovernanceStats,
  onBackToHome: () -> Unit,
  onButtonClick: (CommandActionId) -> Unit,
  onButtonLongPress: (CommandActionId) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler {
    onBackToHome()
  }

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xFF070A14), MidnightNavy, Color(0xFF070A14))
          )
        )
        .testTag("second_ministries_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    val maxContentWidth = if (maxWidth > 680.dp) 620.dp else maxWidth
    val columns = if (maxWidth > 540.dp) 4 else 3

    LazyColumn(
      modifier = Modifier.widthIn(max = maxContentWidth).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Top Bar: X (العودة للصفحة الرئيسية) + Title
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.page2_title),
            style = MaterialTheme.typography.headlineMedium,
            color = SovereignGold,
            modifier = Modifier.weight(1f),
          )

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = ElevatedSlate,
            border = BorderStroke(1.2.dp, SovereignGold.copy(alpha = 0.8f)),
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onBackToHome)
                .testTag("close_page2_button"),
          ) {
            Box(
              modifier = Modifier.size(44.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.back_to_home_cd),
                tint = TextPrimary,
                modifier = Modifier.size(24.dp),
              )
            }
          }
        }
      }

      // 1. وزارات السيادة
      item {
        MinistrySectionBlock(
          title = "وزارات السيادة",
          icon = Icons.Rounded.Shield,
          buttons = GameDataRepository.sovereignButtons,
          columns = columns,
          onButtonClick = onButtonClick,
          onButtonLongPress = onButtonLongPress,
        )
      }

      // 2. وزارات الاقتصاد
      item {
        MinistrySectionBlock(
          title = "وزارات الاقتصاد",
          icon = Icons.Rounded.AccountBalanceWallet,
          buttons = GameDataRepository.economyButtons,
          columns = columns,
          onButtonClick = onButtonClick,
          onButtonLongPress = onButtonLongPress,
        )
      }

      // 3. وزارات الشعب
      item {
        MinistrySectionBlock(
          title = "وزارات الشعب",
          icon = Icons.Rounded.Groups,
          buttons = GameDataRepository.peopleButtons,
          columns = columns,
          onButtonClick = onButtonClick,
          onButtonLongPress = onButtonLongPress,
        )
      }

      // 4. الأوامر والقرارات
      item {
        MinistrySectionBlock(
          title = "الأوامر والقرارات",
          icon = Icons.AutoMirrored.Rounded.ListAlt,
          buttons = GameDataRepository.ordersButtons,
          columns = columns,
          onButtonClick = onButtonClick,
          onButtonLongPress = onButtonLongPress,
        )
      }

      // 5. المنجزات (صندوق ذهبي فيه 4 مربعات)
      item {
        AchievementsGoldBox(stats = stats)
      }

      item {
        Text(
          text = stringResource(R.string.long_press_hint),
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary.copy(alpha = 0.75f),
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun MinistrySectionBlock(
  title: String,
  icon: ImageVector,
  buttons: List<CommandButtonSpec>,
  columns: Int,
  onButtonClick: (CommandActionId) -> Unit,
  onButtonLongPress: (CommandActionId) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = SovereignGold,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = SovereignGold,
      )
    }

    val rows = buttons.chunked(columns)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      rows.forEach { rowItems ->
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
          repeat(columns - rowItems.size) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
private fun AchievementsGoldBox(stats: GovernanceStats) {
  Column(
    modifier = Modifier.fillMaxWidth().testTag("achievements_gold_box"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.EmojiEvents,
        contentDescription = "المنجزات",
        tint = SovereignGold,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = "المنجزات",
        style = MaterialTheme.typography.titleLarge,
        color = SovereignGold,
      )
    }

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = WarmGoldSurface,
      border = BorderStroke(1.3.dp, SovereignGold.copy(alpha = 0.85f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          AchievementQuadCell(
            icon = Icons.Rounded.MonetizationOn,
            label = "كم صرفت",
            value = String.format(Locale.US, "%.2fM", stats.spentMillions),
            modifier = Modifier.weight(1f),
          )
          VerticalDivider(
            modifier = Modifier.height(74.dp),
            color = SovereignGold.copy(alpha = 0.35f),
          )
          AchievementQuadCell(
            icon = Icons.Rounded.TrendingUp,
            label = "كم ربحت",
            value = String.format(Locale.US, "%.2fM", stats.earnedMillions),
            modifier = Modifier.weight(1f),
          )
        }

        HorizontalDivider(color = SovereignGold.copy(alpha = 0.35f))

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          AchievementQuadCell(
            icon = Icons.Rounded.TrendingDown,
            label = "كم خسرت",
            value = String.format(Locale.US, "%.2fM", stats.lostMillions),
            modifier = Modifier.weight(1f),
          )
          VerticalDivider(
            modifier = Modifier.height(74.dp),
            color = SovereignGold.copy(alpha = 0.35f),
          )
          AchievementQuadCell(
            icon = Icons.Rounded.TrackChanges,
            label = "نسبة نجاحك %",
            value = "${stats.successRatePercent}%",
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun AchievementQuadCell(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.padding(horizontal = 12.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = SovereignGold,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = TextPrimary,
      )
    }
    Text(
      text = value,
      fontSize = 20.sp,
      fontWeight = FontWeight.ExtraBold,
      color = SovereignGold,
    )
  }
}

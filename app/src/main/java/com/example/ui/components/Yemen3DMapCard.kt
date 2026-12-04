package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Anchor
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameDataRepository
import com.example.domain.CityControlStatus
import com.example.domain.CityProjectTemplate
import com.example.domain.MapResourceType
import com.example.domain.YemenMapCity
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NorthEmerald
import com.example.ui.theme.OnGoldDark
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
import kotlin.math.roundToInt

private fun controllerColor(status: CityControlStatus): Color =
  when (status) {
    CityControlStatus.STATE -> NorthEmerald
    CityControlStatus.CONTESTED -> TreasuryGold
    CityControlStatus.OPPOSITION -> DangerCrimson
  }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Yemen3DMapCard(
  cities: List<YemenMapCity>,
  selectedCity: YemenMapCity?,
  onSelectCity: (YemenMapCity) -> Unit,
  onDismissCity: () -> Unit,
  onMilitaryCity: (String) -> Unit = {},
  onNegotiateCity: (String) -> Unit = {},
  onBuildCityProject: (String, CityProjectTemplate) -> Unit = { _, _ -> },
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = Color(0xFF070B16),
    border = BorderStroke(1.2.dp, SovereignGold.copy(alpha = 0.5f)),
    modifier = modifier.fillMaxWidth().testTag("yemen_3d_map_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      BoxWithConstraints(
        modifier =
          Modifier.fillMaxWidth()
            .height(242.dp)
            .background(
              Brush.radialGradient(
                colors = listOf(Color(0xFF1A150B), Color(0xFF090D18), Color(0xFF050811))
              )
            )
      ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          val backdropStroke = Color(0xFF28241C)
          drawLine(
            color = backdropStroke,
            start = Offset(w * 0.08f, h * 0.14f),
            end = Offset(w * 0.88f, h * 0.10f),
            strokeWidth = 1.2f,
          )
          drawLine(
            color = backdropStroke,
            start = Offset(w * 0.84f, h * 0.12f),
            end = Offset(w * 0.96f, h * 0.62f),
            strokeWidth = 1.2f,
          )

          fun yemenPath(dx: Float, dy: Float): Path =
            Path().apply {
              moveTo(w * 0.12f + dx, h * 0.25f + dy)
              lineTo(w * 0.24f + dx, h * 0.21f + dy)
              lineTo(w * 0.45f + dx, h * 0.22f + dy)
              lineTo(w * 0.68f + dx, h * 0.16f + dy)
              lineTo(w * 0.85f + dx, h * 0.15f + dy)
              lineTo(w * 0.90f + dx, h * 0.34f + dy)
              lineTo(w * 0.81f + dx, h * 0.54f + dy)
              lineTo(w * 0.61f + dx, h * 0.69f + dy)
              lineTo(w * 0.46f + dx, h * 0.74f + dy)
              lineTo(w * 0.32f + dx, h * 0.84f + dy)
              lineTo(w * 0.17f + dx, h * 0.86f + dy)
              lineTo(w * 0.13f + dx, h * 0.66f + dy)
              lineTo(w * 0.11f + dx, h * 0.44f + dy)
              close()
            }

          drawPath(path = yemenPath(dx = 6f, dy = 12f), color = Color(0xFF1F1606))
          drawPath(path = yemenPath(dx = 3f, dy = 7f), color = Color(0xFF47330F))

          val mainLand = yemenPath(dx = 0f, dy = 0f)
          drawPath(
            path = mainLand,
            brush =
              Brush.linearGradient(
                colors = listOf(Color(0xFF8C6A22), Color(0xFFC89E3C), Color(0xFF5D4313)),
                start = Offset(w * 0.12f, h * 0.20f),
                end = Offset(w * 0.88f, h * 0.80f),
              ),
          )

          val ridgePath =
            Path().apply {
              moveTo(w * 0.19f, h * 0.32f)
              quadraticTo(w * 0.28f, h * 0.48f, w * 0.24f, h * 0.69f)
              moveTo(w * 0.36f, h * 0.35f)
              quadraticTo(w * 0.56f, h * 0.36f, w * 0.72f, h * 0.45f)
            }
          drawPath(
            path = ridgePath,
            color = SovereignGoldLight.copy(alpha = 0.28f),
            style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round),
          )

          drawPath(
            path = mainLand,
            color = SovereignGold,
            style = Stroke(width = 2.2f, join = StrokeJoin.Round),
          )

          val socotra =
            Path().apply {
              moveTo(w * 0.74f, h * 0.85f)
              lineTo(w * 0.85f, h * 0.83f)
              lineTo(w * 0.87f, h * 0.89f)
              lineTo(w * 0.75f, h * 0.91f)
              close()
            }
          drawPath(path = socotra, color = Color(0xFF8C6A22))
          drawPath(path = socotra, color = SovereignGold, style = Stroke(width = 1.6f))
        }

        // Interactive City Markers reflecting live control status
        cities.forEach { city ->
          val isSelected = selectedCity?.id == city.id
          val statusColor = controllerColor(city.controller)
          val xOffset = (city.normalizedX * widthPx).roundToInt() - 42
          val yOffset = (city.normalizedY * heightPx).roundToInt() - 28

          val icon =
            when (city.resourceType) {
              MapResourceType.OIL -> Icons.Rounded.LocalGasStation
              MapResourceType.PORT -> Icons.Rounded.Anchor
              MapResourceType.AGRICULTURE -> Icons.Rounded.Agriculture
              MapResourceType.CAPITAL -> Icons.Rounded.LocationCity
            }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
              Modifier.offset { IntOffset(xOffset, yOffset) }
                .clip(RoundedCornerShape(10.dp))
                .clickable { onSelectCity(city) }
                .padding(2.dp)
                .testTag("map_city_${city.id}"),
          ) {
            Box(
              modifier =
                Modifier.size(if (isSelected) 28.dp else 24.dp)
                  .clip(CircleShape)
                  .background(if (isSelected) SovereignGold else Color(0xFF141824))
                  .border(1.8.dp, statusColor, CircleShape)
                  .padding(3.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = icon,
                contentDescription = "${city.name} - ${city.controller.arabicLabel}",
                tint = if (isSelected) MidnightNavy else SovereignGold,
                modifier = Modifier.size(14.dp),
              )
            }
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = MidnightNavy.copy(alpha = 0.88f),
              border =
                BorderStroke(
                  0.9.dp,
                  if (isSelected) SovereignGold else statusColor.copy(alpha = 0.78f),
                ),
            ) {
              Text(
                text = city.name,
                color = if (isSelected) SovereignGold else TextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
              )
            }
          }
        }

        // Legend bar at bottom-start
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MidnightNavy.copy(alpha = 0.86f),
          border = BorderStroke(0.8.dp, SlateBorder),
          modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(text = "🛢️ نفط", style = MaterialTheme.typography.labelSmall, color = SovereignGold)
            Text(text = "⚓ ميناء", style = MaterialTheme.typography.labelSmall, color = SovereignGold)
            Text(text = "🌾 زراعة", style = MaterialTheme.typography.labelSmall, color = SovereignGold)
          }
        }

        // Control legend pill at top-start
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MidnightNavy.copy(alpha = 0.86f),
          border = BorderStroke(0.8.dp, SlateBorder),
          modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(text = "● دولة", style = MaterialTheme.typography.labelSmall, color = NorthEmerald)
            Text(text = "● جبهة", style = MaterialTheme.typography.labelSmall, color = TreasuryGold)
            Text(text = "● خصم", style = MaterialTheme.typography.labelSmall, color = DangerCrimson)
          }
        }
      }

      AnimatedVisibility(visible = selectedCity != null) {
        selectedCity?.let { city ->
          val statusColor = controllerColor(city.controller)
          Surface(
            color = SlateCard,
            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
            modifier = Modifier.fillMaxWidth().testTag("map_city_detail_box"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text(
                      text = city.name,
                      style = MaterialTheme.typography.titleMedium,
                      color = SovereignGold,
                    )
                    Surface(
                      shape = RoundedCornerShape(99.dp),
                      color = statusColor.copy(alpha = 0.16f),
                      border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f)),
                    ) {
                      Text(
                        text = city.controller.arabicLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                      )
                    }
                    Text(
                      text = city.resourceLabel,
                      style = MaterialTheme.typography.labelSmall,
                      color = TextPrimary,
                    )
                  }
                  Text(
                    text = "السكان: ${city.population} • ${city.statusNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                  )
                }
                IconButton(onClick = onDismissCity) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "إغلاق",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }

              HorizontalDivider(color = SlateBorder)

              if (city.controller == CityControlStatus.STATE) {
                if (city.builtProjectIds.isNotEmpty()) {
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    city.builtProjectIds.forEach { projId ->
                      Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = PositiveGreen.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, PositiveGreen.copy(alpha = 0.45f)),
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = PositiveGreen,
                            modifier = Modifier.size(13.dp),
                          )
                          Text(
                            text = GameDataRepository.getProjectTitle(projId),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                          )
                        }
                      }
                    }
                  }
                }

                val availableProjects =
                  GameDataRepository.cityProjectTemplates.filterNot {
                    city.builtProjectIds.contains(it.id)
                  }
                if (availableProjects.isNotEmpty()) {
                  Text(
                    text = "مشاريع متاحة للتنفيذ في ${city.name}:",
                    style = MaterialTheme.typography.labelMedium,
                    color = SovereignGoldLight,
                  )
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    availableProjects.forEach { proj ->
                      OutlinedButton(
                        onClick = { onBuildCityProject(city.id, proj) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier =
                          Modifier.minimumInteractiveComponentSize()
                            .testTag("map_build_${city.id}_${proj.id}"),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.Engineering,
                          contentDescription = null,
                          tint = SovereignGold,
                          modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.size(5.dp))
                        Text(
                          text = "${proj.title} (${proj.costMillions}م)",
                          style = MaterialTheme.typography.labelSmall,
                          color = TextPrimary,
                        )
                      }
                    }
                  }
                } else {
                  Text(
                    text = "✅ اكتملت جميع المشاريع التنموية في ${city.name}.",
                    style = MaterialTheme.typography.labelMedium,
                    color = PositiveGreen,
                  )
                }
              } else {
                Text(
                  text = "المحافظة خارج الإدارة الكاملة — حرّرها عسكرياً أو تفاوض عليها لتشييد المشاريع:",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextSecondary,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Button(
                    onClick = { onMilitaryCity(city.id) },
                    shape = RoundedCornerShape(10.dp),
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = DangerCrimson,
                        contentColor = TextPrimary,
                      ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier =
                      Modifier.weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("map_military_${city.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.MilitaryTech,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(text = "أمر عسكري (180م)", style = MaterialTheme.typography.labelMedium)
                  }

                  Button(
                    onClick = { onNegotiateCity(city.id) },
                    shape = RoundedCornerShape(10.dp),
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = OnGoldDark,
                      ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier =
                      Modifier.weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("map_negotiate_${city.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Handshake,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(text = "مفاوضات (90م)", style = MaterialTheme.typography.labelMedium)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

package com.northfield.lugtone.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.lugtone.R
import com.northfield.lugtone.domain.tuning.LugAction
import com.northfield.lugtone.domain.tuning.StarPatternSequencer
import com.northfield.lugtone.ui.theme.BrandCopperStroke
import com.northfield.lugtone.ui.theme.BrandEmeraldStroke
import com.northfield.lugtone.ui.theme.TabularMonoLarge
import com.northfield.lugtone.ui.theme.TabularMonoSmall
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Signature bespoke Compose Canvas control:
 * Interactive 4-to-12-lug radial drumhead polygon radar showing live Hz per tension rod,
 * target pitch ring, +/-0.5 Hz tolerance halo, and animated star-pattern torque arrow.
 */
@Composable
fun RadialDrumheadCanvas(
    lugCount: Int,
    lugsHz: List<Double?>,
    targetHz: Double,
    activeLugIndex: Int,
    nextStarLugIndex: Int,
    liveDetectedHz: Double,
    fundamentalHz: Double,
    onSelectLug: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "starArrowPulse")
    val arrowProgress by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "arrowTravel",
    )

    BoxWithConstraints(
        modifier = modifier.testTag("radial_drumhead_canvas"),
        contentAlignment = Alignment.Center,
    ) {
        val density = LocalDensity.current
        val sidePx = with(density) { minOf(maxWidth, maxHeight).toPx() }
        val centerPx = Offset(sidePx / 2f, sidePx / 2f)
        val hoopRadius = sidePx * 0.39f
        val targetRingRadius = hoopRadius * 0.72f
        val nodeOrbitRadius = sidePx * 0.43f

        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)

            // Outer brushed anodized drum hoop
            drawCircle(
                color = colorScheme.surfaceVariant,
                radius = hoopRadius + 16f,
                center = c,
            )
            drawCircle(
                color = colorScheme.outlineVariant,
                radius = hoopRadius + 16f,
                center = c,
                style = Stroke(width = 6f),
            )

            // Mylar / Coated head membrane surface
            drawCircle(
                color = colorScheme.surface,
                radius = hoopRadius,
                center = c,
            )

            // +/- 0.5 Hz emerald tolerance zone band
            drawCircle(
                color = BrandEmeraldStroke.copy(alpha = 0.16f),
                radius = targetRingRadius,
                center = c,
                style = Stroke(width = 16f),
            )

            // Target pitch ring
            drawCircle(
                color = BrandEmeraldStroke.copy(alpha = 0.8f),
                radius = targetRingRadius,
                center = c,
                style = Stroke(
                    width = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                ),
            )

            // Radial spoke guides
            for (i in 0 until lugCount) {
                val angle = -PI / 2.0 + (2.0 * PI * i / lugCount)
                val outer = Offset(
                    x = c.x + (hoopRadius * cos(angle)).toFloat(),
                    y = c.y + (hoopRadius * sin(angle)).toFloat(),
                )
                drawLine(
                    color = colorScheme.outlineVariant.copy(alpha = 0.45f),
                    start = c,
                    end = outer,
                    strokeWidth = 1.5f,
                )
            }

            // Measured lug polygon radar
            val polygonPath = Path()
            val vertices = mutableListOf<Offset>()
            for (i in 0 until lugCount) {
                val angle = -PI / 2.0 + (2.0 * PI * i / lugCount)
                val measured = lugsHz.getOrNull(i)
                val ratio = if (measured != null && targetHz > 1.0) {
                    val deltaRatio = (measured - targetHz) / (targetHz * 0.25)
                    (0.72f + deltaRatio.toFloat() * 0.24f).coerceIn(0.32f, 0.98f)
                } else {
                    0.50f
                }
                val r = hoopRadius * ratio
                val pt = Offset(
                    x = c.x + (r * cos(angle)).toFloat(),
                    y = c.y + (r * sin(angle)).toFloat(),
                )
                vertices.add(pt)
                if (i == 0) polygonPath.moveTo(pt.x, pt.y) else polygonPath.lineTo(pt.x, pt.y)
            }
            if (vertices.isNotEmpty()) {
                polygonPath.close()
                drawPath(
                    path = polygonPath,
                    color = BrandCopperStroke.copy(alpha = 0.20f),
                )
                drawPath(
                    path = polygonPath,
                    color = BrandCopperStroke,
                    style = Stroke(width = 3.5f, cap = StrokeCap.Round),
                )
            }

            // Animated star-pattern torque arrow from active lug -> next star lug
            if (lugCount >= 4 && activeLugIndex in 0 until lugCount && nextStarLugIndex in 0 until lugCount) {
                val a1 = -PI / 2.0 + (2.0 * PI * activeLugIndex / lugCount)
                val a2 = -PI / 2.0 + (2.0 * PI * nextStarLugIndex / lugCount)
                val startPt = Offset(
                    c.x + (hoopRadius * 0.80f * cos(a1)).toFloat(),
                    c.y + (hoopRadius * 0.80f * sin(a1)).toFloat(),
                )
                val endPt = Offset(
                    c.x + (hoopRadius * 0.80f * cos(a2)).toFloat(),
                    c.y + (hoopRadius * 0.80f * sin(a2)).toFloat(),
                )
                drawLine(
                    color = colorScheme.tertiary.copy(alpha = 0.35f),
                    start = startPt,
                    end = endPt,
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                )
                val pulsePt = Offset(
                    startPt.x + (endPt.x - startPt.x) * arrowProgress,
                    startPt.y + (endPt.y - startPt.y) * arrowProgress,
                )
                drawLine(
                    color = colorScheme.primary,
                    start = startPt,
                    end = pulsePt,
                    strokeWidth = 4.5f,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = colorScheme.primary,
                    radius = 7f,
                    center = pulsePt,
                )
            }
        }

        // Center (0,1) fundamental & active readout hub
        Column(
            modifier = Modifier
                .clip(CircleShape)
                .background(colorScheme.surfaceVariant.copy(alpha = 0.94f))
                .border(1.5.dp, colorScheme.outlineVariant, CircleShape)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val activeMeasured = lugsHz.getOrNull(activeLugIndex)
            val heroHz = when {
                liveDetectedHz > 1.0 -> liveDetectedHz
                activeMeasured != null -> activeMeasured
                else -> targetHz
            }
            Text(
                text = String.format(Locale.US, "%.1f", heroHz),
                style = TabularMonoLarge,
                color = if (StarPatternSequencer.isWithinLockTolerance(activeMeasured, targetHz)) {
                    colorScheme.secondary
                } else {
                    colorScheme.onSurface
                },
                modifier = Modifier.testTag("txt_center_hz"),
            )
            Text(
                text = stringResource(R.string.workbench_hz_format, targetHz),
                style = TabularMonoSmall,
                color = colorScheme.onSurfaceVariant,
            )
            if (fundamentalHz > 1.0) {
                Text(
                    text = "(0,1) ${String.format(Locale.US, "%.0f", fundamentalHz)}Hz",
                    style = TabularMonoSmall,
                    color = colorScheme.tertiary,
                )
            }
        }

        // Interactive >= 48dp tension-rod lug nodes placed around the rim
        val nodeSizePx = with(density) { 48.dp.toPx() }
        for (i in 0 until lugCount) {
            val angle = -PI / 2.0 + (2.0 * PI * i / lugCount)
            val cx = centerPx.x + (nodeOrbitRadius * cos(angle)).toFloat()
            val cy = centerPx.y + (nodeOrbitRadius * sin(angle)).toFloat()
            val measured = lugsHz.getOrNull(i)
            val action = StarPatternSequencer.classifyLug(measured, targetHz)
            val isSelected = i == activeLugIndex
            val isNextStar = i == nextStarLugIndex

            val bg = when {
                action == LugAction.LOCKED -> colorScheme.secondaryContainer
                isSelected -> colorScheme.primaryContainer
                isNextStar -> colorScheme.tertiaryContainer
                else -> colorScheme.surface
            }
            val borderColor = when {
                isSelected -> colorScheme.primary
                action == LugAction.LOCKED -> colorScheme.secondary
                isNextStar -> colorScheme.tertiary
                else -> colorScheme.outline
            }
            val fg = when {
                action == LugAction.LOCKED -> colorScheme.onSecondaryContainer
                isSelected -> colorScheme.onPrimaryContainer
                else -> colorScheme.onSurface
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        IntOffset(
                            (cx - nodeSizePx / 2f).roundToInt(),
                            (cy - nodeSizePx / 2f).roundToInt(),
                        )
                    }
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .border(if (isSelected) 2.5.dp else 1.5.dp, borderColor, CircleShape)
                    .clickable { onSelectLug(i) }
                    .semantics {
                        contentDescription = "Lug ${i + 1}"
                    }
                    .testTag("lug_node_${i + 1}"),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "#${i + 1}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = fg,
                    )
                    Text(
                        text = measured?.let { String.format(Locale.US, "%.0f", it) } ?: "--",
                        style = TabularMonoSmall.copy(fontSize = 10.sp),
                        color = fg,
                    )
                }
            }
        }
    }
}

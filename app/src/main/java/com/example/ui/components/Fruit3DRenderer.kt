package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.FruitType
import com.example.game.SpecialType
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPalm
import com.example.ui.theme.FruitBerryDeep
import com.example.ui.theme.FruitBerryLight
import com.example.ui.theme.FruitBerryMid
import com.example.ui.theme.FruitDragonDeep
import com.example.ui.theme.FruitDragonLight
import com.example.ui.theme.FruitDragonMid
import com.example.ui.theme.FruitKiwiDeep
import com.example.ui.theme.FruitKiwiLight
import com.example.ui.theme.FruitKiwiMid
import com.example.ui.theme.FruitMangoDeep
import com.example.ui.theme.FruitMangoLight
import com.example.ui.theme.FruitMangoMid
import com.example.ui.theme.FruitPineappleDeep
import com.example.ui.theme.FruitPineappleLight
import com.example.ui.theme.FruitPineappleMid
import com.example.ui.theme.FruitStrawberryDeep
import com.example.ui.theme.FruitStrawberryLight
import com.example.ui.theme.FruitStrawberryMid
import com.example.ui.theme.MangoGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MiniFruitIcon(
    fruit: FruitType,
    modifier: Modifier = Modifier,
    special: SpecialType = SpecialType.NONE,
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension * 0.44f
        drawTropicalFruit3D(
            center = Offset(size.width / 2f, size.height / 2f),
            radius = radius,
            fruit = fruit,
            special = special,
            pulse = 0.5f,
            rotationDeg = 0f,
        )
    }
}

fun DrawScope.drawTropicalFruit3D(
    center: Offset,
    radius: Float,
    fruit: FruitType,
    special: SpecialType,
    pulse: Float,
    rotationDeg: Float,
    alpha: Float = 1f,
) {
    if (radius <= 1f || alpha <= 0.01f) return

    // Wrapped crystalline glowing wrapper behind the fruit
    if (special == SpecialType.WRAPPED) {
        val auraRadius = radius * (1.16f + 0.08f * pulse)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    fruit.splashColor.copy(alpha = 0.72f * alpha),
                    Color.White.copy(alpha = 0.35f * alpha),
                    Color.Transparent,
                ),
                center = center,
                radius = auraRadius,
            ),
            radius = auraRadius,
            center = center,
        )
        // Translucent 3D candy cushion shell
        val boxSide = radius * 1.88f
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.48f * alpha),
                    fruit.splashColor.copy(alpha = 0.45f * alpha),
                    Color.White.copy(alpha = 0.25f * alpha),
                ),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius),
            ),
            topLeft = Offset(center.x - boxSide / 2f, center.y - boxSide / 2f),
            size = Size(boxSide, boxSide),
            cornerRadius = CornerRadius(radius * 0.55f, radius * 0.55f),
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.85f * alpha),
            topLeft = Offset(center.x - boxSide / 2f, center.y - boxSide / 2f),
            size = Size(boxSide, boxSide),
            cornerRadius = CornerRadius(radius * 0.55f, radius * 0.55f),
            style = Stroke(width = radius * 0.11f),
        )
    }

    // Color Bomb (Prismatic 3D Rainbow Starfruit) replaces base fruit shape
    if (special == SpecialType.COLOR_BOMB) {
        drawRainbowStarfruit3D(center, radius * 1.06f, pulse, rotationDeg, alpha)
        return
    }

    // Soft cast shadow beneath fruit for floating 3D pop
    drawOval(
        color = Color.Black.copy(alpha = 0.30f * alpha),
        topLeft = Offset(center.x - radius * 0.76f, center.y + radius * 0.56f),
        size = Size(radius * 1.52f, radius * 0.46f),
    )

    when (fruit) {
        FruitType.MANGO -> drawMango3D(center, radius, alpha)
        FruitType.DRAGONFRUIT -> drawDragonfruit3D(center, radius, alpha)
        FruitType.KIWI -> drawKiwi3D(center, radius, alpha)
        FruitType.PASSIONBERRY -> drawPassionberry3D(center, radius, alpha)
        FruitType.STRAWBERRY -> drawStrawberry3D(center, radius, alpha)
        FruitType.PINEAPPLE -> drawPineapple3D(center, radius, alpha)
    }

    // Striped energy glow bands overlay
    if (special == SpecialType.STRIPED_H || special == SpecialType.STRIPED_V) {
        drawStripedOverlay(
            center = center,
            radius = radius,
            isHorizontal = special == SpecialType.STRIPED_H,
            pulse = pulse,
            alpha = alpha,
        )
    }
}

private fun DrawScope.drawMango3D(center: Offset, r: Float, alpha: Float) {
    // Plump angled mango silhouette
    rotate(degrees = -16f, pivot = center) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    FruitMangoLight.copy(alpha = alpha),
                    FruitMangoMid.copy(alpha = alpha),
                    FruitMangoDeep.copy(alpha = alpha),
                ),
                center = Offset(center.x - r * 0.28f, center.y - r * 0.32f),
                radius = r * 1.35f,
            ),
            topLeft = Offset(center.x - r * 0.80f, center.y - r * 0.94f),
            size = Size(r * 1.60f, r * 1.88f),
        )
        // Warm rosy sunset blush
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFF3B5C).copy(alpha = 0.42f * alpha),
                    Color.Transparent,
                ),
                center = Offset(center.x + r * 0.32f, center.y - r * 0.15f),
                radius = r * 0.78f,
            ),
            topLeft = Offset(center.x - r * 0.80f, center.y - r * 0.94f),
            size = Size(r * 1.60f, r * 1.88f),
        )
        // Wet specular highlight
        drawOval(
            color = Color.White.copy(alpha = 0.68f * alpha),
            topLeft = Offset(center.x - r * 0.50f, center.y - r * 0.64f),
            size = Size(r * 0.36f, r * 0.62f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.85f * alpha),
            radius = r * 0.10f,
            center = Offset(center.x - r * 0.20f, center.y - r * 0.72f),
        )
    }
    // Crisp emerald tropical leaf at top
    val leaf = Path().apply {
        moveTo(center.x - r * 0.05f, center.y - r * 0.78f)
        quadraticTo(center.x + r * 0.42f, center.y - r * 1.15f, center.x + r * 0.68f, center.y - r * 0.74f)
        quadraticTo(center.x + r * 0.32f, center.y - r * 0.56f, center.x - r * 0.05f, center.y - r * 0.78f)
        close()
    }
    drawPath(
        path = leaf,
        brush = Brush.linearGradient(
            colors = listOf(EmeraldPalm.copy(alpha = alpha), EmeraldDeep.copy(alpha = alpha)),
            start = Offset(center.x, center.y - r),
            end = Offset(center.x + r * 0.65f, center.y - r * 0.65f),
        ),
    )
}

private fun DrawScope.drawDragonfruit3D(center: Offset, r: Float, alpha: Float) {
    // Lime-tipped outer dragon scales
    val scaleAngles = listOf(-145f, -90f, -35f, 30f, 150f)
    for (deg in scaleAngles) {
        val rad = deg * PI / 180.0
        val tip = Offset(center.x + (cos(rad) * r * 1.06f).toFloat(), center.y + (sin(rad) * r * 1.06f).toFloat())
        val leftRad = (deg - 24f) * PI / 180.0
        val rightRad = (deg + 24f) * PI / 180.0
        val p1 = Offset(center.x + (cos(leftRad) * r * 0.68f).toFloat(), center.y + (sin(leftRad) * r * 0.68f).toFloat())
        val p2 = Offset(center.x + (cos(rightRad) * r * 0.68f).toFloat(), center.y + (sin(rightRad) * r * 0.68f).toFloat())
        val fin = Path().apply {
            moveTo(p1.x, p1.y)
            lineTo(tip.x, tip.y)
            lineTo(p2.x, p2.y)
            close()
        }
        drawPath(
            path = fin,
            brush = Brush.linearGradient(
                colors = listOf(FruitDragonMid.copy(alpha = alpha), Color(0xFFA8F944).copy(alpha = alpha)),
                start = center,
                end = tip,
            ),
        )
    }
    // Glossy magenta sphere core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                FruitDragonLight.copy(alpha = alpha),
                FruitDragonMid.copy(alpha = alpha),
                FruitDragonDeep.copy(alpha = alpha),
            ),
            center = Offset(center.x - r * 0.25f, center.y - r * 0.28f),
            radius = r * 1.15f,
        ),
        radius = r * 0.84f,
        center = center,
    )
    // Inner cream jewel window with dragonfruit seeds
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF5FA).copy(alpha = 0.92f * alpha), Color(0xFFFFC2E2).copy(alpha = 0.85f * alpha)),
            center = center,
            radius = r * 0.48f,
        ),
        radius = r * 0.44f,
        center = center,
    )
    for (i in 0 until 6) {
        val ang = i * 60.0 * PI / 180.0
        drawCircle(
            color = Color(0xFF2B0A22).copy(alpha = alpha),
            radius = r * 0.055f,
            center = Offset(center.x + (cos(ang) * r * 0.22f).toFloat(), center.y + (sin(ang) * r * 0.22f).toFloat()),
        )
    }
    // Top specular arc
    drawOval(
        color = Color.White.copy(alpha = 0.72f * alpha),
        topLeft = Offset(center.x - r * 0.48f, center.y - r * 0.60f),
        size = Size(r * 0.44f, r * 0.24f),
    )
}

private fun DrawScope.drawKiwi3D(center: Offset, r: Float, alpha: Float) {
    // Deep emerald rim
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                FruitKiwiLight.copy(alpha = alpha),
                FruitKiwiMid.copy(alpha = alpha),
                FruitKiwiDeep.copy(alpha = alpha),
            ),
            center = Offset(center.x - r * 0.22f, center.y - r * 0.25f),
            radius = r * 1.2f,
        ),
        radius = r * 0.92f,
        center = center,
    )
    // Bright juicy lime ring
    drawCircle(
        color = Color(0xFF8EF54C).copy(alpha = 0.72f * alpha),
        radius = r * 0.72f,
        center = center,
    )
    // Pale golden-cream starburst core
    drawCircle(
        color = Color(0xFFEAFFBC).copy(alpha = 0.95f * alpha),
        radius = r * 0.30f,
        center = center,
    )
    // Crisp dark kiwi seed ring
    for (i in 0 until 8) {
        val ang = i * 45.0 * PI / 180.0
        drawCircle(
            color = Color(0xFF143618).copy(alpha = alpha),
            radius = r * 0.065f,
            center = Offset(center.x + (cos(ang) * r * 0.48f).toFloat(), center.y + (sin(ang) * r * 0.48f).toFloat()),
        )
    }
    // Glossy specular crescent
    drawOval(
        color = Color.White.copy(alpha = 0.65f * alpha),
        topLeft = Offset(center.x - r * 0.56f, center.y - r * 0.66f),
        size = Size(r * 0.54f, r * 0.26f),
    )
}

private fun DrawScope.drawPassionberry3D(center: Offset, r: Float, alpha: Float) {
    // 3D glossy sapphire berry cluster (3 overlapping spheres + central gem)
    val orbs = listOf(
        Offset(center.x - r * 0.34f, center.y + r * 0.10f) to r * 0.52f,
        Offset(center.x + r * 0.34f, center.y + r * 0.10f) to r * 0.52f,
        Offset(center.x, center.y + r * 0.34f) to r * 0.54f,
        Offset(center.x, center.y - r * 0.16f) to r * 0.64f,
    )
    for ((orbCenter, orbRadius) in orbs) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    FruitBerryLight.copy(alpha = alpha),
                    FruitBerryMid.copy(alpha = alpha),
                    FruitBerryDeep.copy(alpha = alpha),
                ),
                center = Offset(orbCenter.x - orbRadius * 0.30f, orbCenter.y - orbRadius * 0.34f),
                radius = orbRadius * 1.25f,
            ),
            radius = orbRadius,
            center = orbCenter,
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.72f * alpha),
            radius = orbRadius * 0.22f,
            center = Offset(orbCenter.x - orbRadius * 0.28f, orbCenter.y - orbRadius * 0.30f),
        )
    }
    // Small tropical turquoise calyx leaf
    val leaf = Path().apply {
        moveTo(center.x, center.y - r * 0.72f)
        lineTo(center.x - r * 0.38f, center.y - r * 0.96f)
        lineTo(center.x - r * 0.08f, center.y - r * 0.60f)
        lineTo(center.x + r * 0.38f, center.y - r * 0.96f)
        close()
    }
    drawPath(leaf, color = Color(0xFF00E5B8).copy(alpha = alpha))
}

private fun DrawScope.drawStrawberry3D(center: Offset, r: Float, alpha: Float) {
    // Heart-berry sculpted silhouette
    val berryPath = Path().apply {
        moveTo(center.x, center.y + r * 0.92f)
        cubicTo(
            center.x - r * 0.98f, center.y + r * 0.35f,
            center.x - r * 0.98f, center.y - r * 0.62f,
            center.x, center.y - r * 0.66f,
        )
        cubicTo(
            center.x + r * 0.98f, center.y - r * 0.62f,
            center.x + r * 0.98f, center.y + r * 0.35f,
            center.x, center.y + r * 0.92f,
        )
        close()
    }
    drawPath(
        path = berryPath,
        brush = Brush.radialGradient(
            colors = listOf(
                FruitStrawberryLight.copy(alpha = alpha),
                FruitStrawberryMid.copy(alpha = alpha),
                FruitStrawberryDeep.copy(alpha = alpha),
            ),
            center = Offset(center.x - r * 0.25f, center.y - r * 0.26f),
            radius = r * 1.3f,
        ),
    )
    // Golden seeds
    val seedOffsets = listOf(
        Offset(-0.34f, -0.18f), Offset(0.0f, -0.05f), Offset(0.34f, -0.18f),
        Offset(-0.22f, 0.26f), Offset(0.22f, 0.26f), Offset(0.0f, 0.54f),
    )
    for (s in seedOffsets) {
        drawOval(
            color = MangoGold.copy(alpha = 0.92f * alpha),
            topLeft = Offset(center.x + s.x * r - r * 0.055f, center.y + s.y * r - r * 0.08f),
            size = Size(r * 0.11f, r * 0.16f),
        )
    }
    // Gloss highlight
    drawOval(
        color = Color.White.copy(alpha = 0.68f * alpha),
        topLeft = Offset(center.x - r * 0.50f, center.y - r * 0.44f),
        size = Size(r * 0.30f, r * 0.44f),
    )
    // Lush 3-leaf emerald crown
    val crown = Path().apply {
        moveTo(center.x - r * 0.54f, center.y - r * 0.64f)
        lineTo(center.x - r * 0.16f, center.y - r * 0.54f)
        lineTo(center.x, center.y - r * 0.98f)
        lineTo(center.x + r * 0.16f, center.y - r * 0.54f)
        lineTo(center.x + r * 0.54f, center.y - r * 0.64f)
        lineTo(center.x + r * 0.22f, center.y - r * 0.38f)
        lineTo(center.x, center.y - r * 0.48f)
        lineTo(center.x - r * 0.22f, center.y - r * 0.38f)
        close()
    }
    drawPath(
        path = crown,
        brush = Brush.verticalGradient(
            colors = listOf(EmeraldPalm.copy(alpha = alpha), EmeraldDeep.copy(alpha = alpha)),
            startY = center.y - r,
            endY = center.y - r * 0.35f,
        ),
    )
}

private fun DrawScope.drawPineapple3D(center: Offset, r: Float, alpha: Float) {
    // Leafy emerald crown plume on top
    val plume = Path().apply {
        moveTo(center.x, center.y - r * 0.42f)
        lineTo(center.x - r * 0.46f, center.y - r * 0.92f)
        lineTo(center.x - r * 0.16f, center.y - r * 0.72f)
        lineTo(center.x, center.y - r * 1.06f)
        lineTo(center.x + r * 0.16f, center.y - r * 0.72f)
        lineTo(center.x + r * 0.46f, center.y - r * 0.92f)
        close()
    }
    drawPath(
        path = plume,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF4CF085).copy(alpha = alpha), EmeraldDeep.copy(alpha = alpha)),
            startY = center.y - r * 1.05f,
            endY = center.y - r * 0.35f,
        ),
    )
    // Faceted golden pineapple oval body
    val topY = center.y - r * 0.52f
    val bodyH = r * 1.44f
    val bodyW = r * 1.40f
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(
                FruitPineappleLight.copy(alpha = alpha),
                FruitPineappleMid.copy(alpha = alpha),
                FruitPineappleDeep.copy(alpha = alpha),
            ),
            center = Offset(center.x - r * 0.24f, center.y - r * 0.12f),
            radius = r * 1.18f,
        ),
        topLeft = Offset(center.x - bodyW / 2f, topY),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(r * 0.58f, r * 0.58f),
    )
    // Crisscross diamond facet lines
    val strokeW = r * 0.065f
    val facetColor = FruitPineappleDeep.copy(alpha = 0.48f * alpha)
    drawLine(facetColor, Offset(center.x - r * 0.42f, topY + r * 0.25f), Offset(center.x + r * 0.42f, topY + r * 1.08f), strokeW, StrokeCap.Round)
    drawLine(facetColor, Offset(center.x + r * 0.42f, topY + r * 0.25f), Offset(center.x - r * 0.42f, topY + r * 1.08f), strokeW, StrokeCap.Round)
    drawLine(facetColor, Offset(center.x - r * 0.48f, topY + r * 0.68f), Offset(center.x + r * 0.06f, topY + r * 1.24f), strokeW, StrokeCap.Round)
    drawLine(facetColor, Offset(center.x + r * 0.48f, topY + r * 0.68f), Offset(center.x - r * 0.06f, topY + r * 1.24f), strokeW, StrokeCap.Round)

    // Bright glossy shine strip
    drawOval(
        color = Color.White.copy(alpha = 0.72f * alpha),
        topLeft = Offset(center.x - r * 0.44f, topY + r * 0.14f),
        size = Size(r * 0.30f, r * 0.54f),
    )
}

private fun DrawScope.drawStripedOverlay(
    center: Offset,
    radius: Float,
    isHorizontal: Boolean,
    pulse: Float,
    alpha: Float,
) {
    val glowAlpha = (0.72f + 0.25f * pulse) * alpha
    val bandThickness = radius * 0.20f
    val offsets = listOf(-radius * 0.42f, 0f, radius * 0.42f)

    for (off in offsets) {
        if (isHorizontal) {
            val halfW = radius * (if (off == 0f) 0.88f else 0.68f)
            drawLine(
                color = Color.White.copy(alpha = glowAlpha),
                start = Offset(center.x - halfW, center.y + off),
                end = Offset(center.x + halfW, center.y + off),
                strokeWidth = bandThickness,
                cap = StrokeCap.Round,
            )
        } else {
            val halfH = radius * (if (off == 0f) 0.88f else 0.68f)
            drawLine(
                color = Color.White.copy(alpha = glowAlpha),
                start = Offset(center.x + off, center.y - halfH),
                end = Offset(center.x + off, center.y + halfH),
                strokeWidth = bandThickness,
                cap = StrokeCap.Round,
            )
        }
    }

    // Crisp neon outer halo ring so striped tiles pop instantly on the board
    drawCircle(
        color = Color.White.copy(alpha = 0.75f * alpha),
        radius = radius * 0.96f,
        center = center,
        style = Stroke(width = radius * 0.09f),
    )
}

private fun DrawScope.drawRainbowStarfruit3D(
    center: Offset,
    r: Float,
    pulse: Float,
    rotationDeg: Float,
    alpha: Float,
) {
    // Prismatic aura glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFE066).copy(alpha = (0.75f + 0.20f * pulse) * alpha),
                Color(0xFFFF2E7E).copy(alpha = 0.40f * alpha),
                Color(0xFF00E5D4).copy(alpha = 0.25f * alpha),
                Color.Transparent,
            ),
            center = center,
            radius = r * (1.28f + 0.10f * pulse),
        ),
        radius = r * (1.28f + 0.10f * pulse),
        center = center,
    )

    rotate(degrees = rotationDeg, pivot = center) {
        val starPath = Path()
        val points = 5
        val outerR = r * 0.98f
        val innerR = r * 0.48f
        for (i in 0 until points * 2) {
            val ang = (i * 36.0 - 90.0) * PI / 180.0
            val rad = if (i % 2 == 0) outerR else innerR
            val x = center.x + (cos(ang) * rad).toFloat()
            val y = center.y + (sin(ang) * rad).toFloat()
            if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
        }
        starPath.close()

        drawPath(
            path = starPath,
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFFFFD166).copy(alpha = alpha),
                    Color(0xFFFF3B7F).copy(alpha = alpha),
                    Color(0xFF7C4DFF).copy(alpha = alpha),
                    Color(0xFF00E5FF).copy(alpha = alpha),
                    Color(0xFF2ED573).copy(alpha = alpha),
                    Color(0xFFFFD166).copy(alpha = alpha),
                ),
                center = center,
            ),
        )
        drawPath(
            path = starPath,
            color = Color.White.copy(alpha = 0.90f * alpha),
            style = Stroke(width = r * 0.10f),
        )
    }

    // Gleaming diamond core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = alpha), MangoGold.copy(alpha = 0.90f * alpha)),
            center = center,
            radius = r * 0.34f,
        ),
        radius = r * 0.34f,
        center = center,
    )
}

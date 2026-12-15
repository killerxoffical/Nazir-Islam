package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepOcean
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.MangoAmber
import com.example.ui.theme.MangoGold
import com.example.ui.theme.TropicalCoral
import com.example.ui.theme.TropicalCoralDark
import com.example.ui.theme.TropicalCoralLight

@Composable
fun Glossy3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String = "",
    enabled: Boolean = true,
    topColor: Color = TropicalCoralLight,
    midColor: Color = TropicalCoral,
    lipColor: Color = TropicalCoralDark,
    contentColor: Color = Color.White,
    leadingIcon: ImageVector? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "glossy_btn_scale",
    )

    val resolvedTop = if (enabled) topColor else Color(0xFF5A737C)
    val resolvedMid = if (enabled) midColor else Color(0xFF435961)
    val resolvedLip = if (enabled) lipColor else Color(0xFF2B3A40)

    Box(
        modifier = modifier
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
            .scale(scale)
            .heightIn(min = 52.dp)
            .shadow(elevation = if (enabled) 10.dp else 2.dp, shape = RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(resolvedLip)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(bottom = 5.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 47.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(listOf(resolvedTop, resolvedMid))
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.10f))
                    ),
                    shape = RoundedCornerShape(24.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Top glossy arcade reflection pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = if (enabled) 0.28f else 0.10f))
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun GlassHudPill(
    modifier: Modifier = Modifier,
    borderColor: Color = Color.White.copy(alpha = 0.35f),
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(50))
            .background(FrostedGlassDark)
            .border(1.2.dp, borderColor, RoundedCornerShape(50))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        content = content,
    )
}

@Composable
fun CoinStatPill(
    coins: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    GlassHudPill(
        modifier = modifier,
        borderColor = MangoGold.copy(alpha = 0.70f),
        onClick = onClick,
    ) {
        Icon(
            imageVector = Icons.Rounded.MonetizationOn,
            contentDescription = "Tropical Coins",
            tint = MangoGold,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = coins.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
        )
    }
}

@Composable
fun StarStatPill(
    stars: Int,
    maxStars: Int = 45,
    modifier: Modifier = Modifier,
) {
    GlassHudPill(
        modifier = modifier,
        borderColor = Color(0xAA00E5D4),
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = "Total Stars",
            tint = MangoGold,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = "$stars/$maxStars",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
        )
    }
}

@Composable
fun StarRatingRow3D(
    stars: Int,
    modifier: Modifier = Modifier,
    starSize: Dp = 28.dp,
    spacing: Dp = 4.dp,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 1..3) {
            val earned = i <= stars
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(starSize)
                    .then(
                        if (earned) {
                            Modifier
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(MangoGold.copy(alpha = 0.35f), Color.Transparent)
                                    )
                                )
                        } else Modifier
                    ),
            ) {
                Icon(
                    imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = if (earned) "Earned star $i" else "Locked star $i",
                    tint = if (earned) MangoGold else Color.White.copy(alpha = 0.35f),
                    modifier = Modifier.size(starSize),
                )
            }
        }
    }
}

@Composable
fun FrostedCard3D(
    modifier: Modifier = Modifier,
    borderColor: Color = Color.White.copy(alpha = 0.30f),
    fillBrush: Brush = Brush.verticalGradient(
        listOf(Color(0xEB0E4357), Color(0xF0062633))
    ),
    cornerRadius: Dp = 28.dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .shadow(16.dp, RoundedCornerShape(cornerRadius))
            .clip(RoundedCornerShape(cornerRadius))
            .background(fillBrush)
            .border(1.5.dp, borderColor, RoundedCornerShape(cornerRadius)),
    ) {
        content()
    }
}

val GoldButtonTop = Color(0xFFFFE57F)
val GoldButtonMid = MangoGold
val GoldButtonLip = MangoAmber
val GoldButtonText = DeepOcean

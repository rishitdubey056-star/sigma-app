package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CosmicDeep
import com.example.ui.theme.CosmicMid
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.LumenGold
import com.example.ui.theme.LumenGoldDark
import com.example.ui.theme.LumenGoldLight
import com.example.ui.theme.PanelOuterShadow
import com.example.ui.theme.PrismCyan
import com.example.ui.theme.PrismCyanDark
import com.example.ui.theme.PrismCyanLight
import com.example.ui.theme.SanctuaryCardBorder
import com.example.ui.theme.SanctuarySlate
import com.example.ui.theme.SanctuarySurface
import com.example.ui.theme.SanctuarySurfaceBottom
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoidObsidian

enum class ArcadeTone(
    val top: Color,
    val bottom: Color,
    val lip: Color,
    val rim: Color,
    val textColor: Color
) {
    GREEN(
        top = EmeraldLight,
        bottom = EmeraldVital,
        lip = EmeraldDark,
        rim = Color(0xFFD6FFB8),
        textColor = Color(0xFF0A2E02)
    ),
    CYAN(
        top = PrismCyanLight,
        bottom = PrismCyan,
        lip = PrismCyanDark,
        rim = Color(0xFFD4F6FF),
        textColor = Color(0xFF05224D)
    ),
    BLUE(
        top = Color(0xFF2D6CE0),
        bottom = SanctuarySurface,
        lip = PanelOuterShadow,
        rim = SanctuaryCardBorder,
        textColor = TextPrimary
    ),
    GOLD(
        top = LumenGoldLight,
        bottom = LumenGold,
        lip = LumenGoldDark,
        rim = Color(0xFFFFF7B8),
        textColor = Color(0xFF3E2200)
    ),
    RED(
        top = CrimsonLight,
        bottom = CrimsonAlert,
        lip = CrimsonDark,
        rim = Color(0xFFFFCFCB),
        textColor = TextPrimary
    ),
    DISABLED(
        top = Color(0xFF425A8A),
        bottom = Color(0xFF2C3F69),
        lip = Color(0xFF1A2847),
        rim = Color(0xFF6B85BA),
        textColor = Color(0xFFB3C7ED)
    )
}

/**
 * Rich cosmic indigo-navy starry backdrop matching the user's attached reference style.
 */
@Composable
fun CosmicBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(CosmicMid, VoidObsidian, CosmicDeep),
                    center = Offset(size.width * 0.45f, size.height * 0.35f),
                    radius = size.width * 0.85f
                )
            )
            // Soft floating golden nebula dust
            drawCircle(
                color = Color(0x168A4BFF),
                radius = size.height * 0.45f,
                center = Offset(size.width * 0.14f, size.height * 0.2f)
            )
            drawCircle(
                color = Color(0x142CCBFF),
                radius = size.height * 0.4f,
                center = Offset(size.width * 0.88f, size.height * 0.78f)
            )

            // Crisp starfield specks
            val stars = listOf(
                Triple(0.06f, 0.12f, 2.6f), Triple(0.14f, 0.34f, 1.8f), Triple(0.22f, 0.08f, 3.2f),
                Triple(0.31f, 0.21f, 1.6f), Triple(0.42f, 0.07f, 2.2f), Triple(0.55f, 0.14f, 1.9f),
                Triple(0.68f, 0.09f, 2.8f), Triple(0.79f, 0.22f, 1.7f), Triple(0.91f, 0.11f, 3.0f),
                Triple(0.94f, 0.42f, 2.1f), Triple(0.86f, 0.58f, 2.5f), Triple(0.73f, 0.84f, 1.8f),
                Triple(0.61f, 0.91f, 2.6f), Triple(0.47f, 0.82f, 1.7f), Triple(0.33f, 0.93f, 2.9f),
                Triple(0.18f, 0.79f, 2.2f), Triple(0.07f, 0.65f, 3.1f), Triple(0.11f, 0.89f, 1.8f),
                Triple(0.27f, 0.52f, 1.5f), Triple(0.64f, 0.37f, 1.6f), Triple(0.76f, 0.33f, 2.2f),
                Triple(0.83f, 0.17f, 1.4f), Triple(0.48f, 0.26f, 1.5f), Triple(0.38f, 0.68f, 1.9f)
            )
            stars.forEach { (fx, fy, r) ->
                drawCircle(
                    color = Color.White.copy(alpha = if (r > 2.5f) 0.75f else 0.42f),
                    radius = r,
                    center = Offset(size.width * fx, size.height * fy)
                )
            }
            // Small cosmic planet accent in upper-right corner
            val pCenter = Offset(size.width * 0.91f, size.height * 0.19f)
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFB64D), Color(0xFFD96420)),
                    start = Offset(pCenter.x - 24f, pCenter.y - 24f),
                    end = Offset(pCenter.x + 24f, pCenter.y + 24f)
                ),
                radius = 24f,
                center = pCenter,
                alpha = 0.35f
            )
            drawRoundRect(
                color = Color(0x33FFD470),
                topLeft = Offset(pCenter.x - 42f, pCenter.y - 5f),
                size = Size(84f, 10f),
                cornerRadius = CornerRadius(5f, 5f)
            )
        }
        content()
    }
}

/**
 * Chunky cobalt-blue beveled panel with outer navy 3D lip, cyan rim, and subtle top gloss sheen.
 */
@Composable
fun ArcadePanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    lipHeight: Dp = 5.dp,
    borderColor: Color = SanctuaryCardBorder,
    topColor: Color = Color(0xFF1D55BF),
    bottomColor: Color = SanctuarySurfaceBottom,
    contentPadding: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier) {
        // 3D bottom lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .clip(shape)
                .background(PanelOuterShadow)
                .border(2.dp, Color(0xFF0A2463), shape)
        )
        // Main beveled glossy panel face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(2.dp, borderColor, shape)
        ) {
            // Subtle glossy top highlight strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
                    .clip(RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius, bottomStart = 12.dp, bottomEnd = 12.dp))
                    .background(Color.White.copy(alpha = 0.14f))
            )
            Box(modifier = Modifier.fillMaxWidth().padding(contentPadding), content = content)
        }
    }
}

/**
 * Glossy cyan-blue ribbon title pill perched above dialogs & panels.
 */
@Composable
fun ArcadeHeaderRibbon(
    title: String,
    modifier: Modifier = Modifier,
    tone: ArcadeTone = ArcadeTone.CYAN
) {
    val shape = RoundedCornerShape(50)
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .clip(shape)
                .background(tone.lip)
        )
        Box(
            modifier = Modifier
                .clip(shape)
                .background(Brush.verticalGradient(listOf(tone.top, tone.bottom)))
                .border(2.dp, tone.rim, shape)
                .padding(horizontal = 20.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                ),
                color = tone.textColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Tactile 3D glossy game button with animated spring press depression into its darker lip.
 */
@Composable
fun ArcadeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: ArcadeTone = ArcadeTone.GREEN,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    cornerRadius: Dp = 14.dp,
    lipHeight: Dp = 4.dp,
    testTag: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    val activeTone = if (enabled) tone else ArcadeTone.DISABLED
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) lipHeight else 0.dp,
        animationSpec = spring(stiffness = 700f),
        label = "arcade_btn_press"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val taggedMod = if (testTag != null) modifier.testTag(testTag) else modifier

    Box(
        modifier = taggedMod
            .minimumInteractiveComponentSize()
            .height(height + lipHeight)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // 3D Lip base
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(shape)
                .background(activeTone.lip)
                .border(1.5.dp, Color(0xFF0A1D4D).copy(alpha = 0.65f), shape)
        )
        // Glossy face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(activeTone.top, activeTone.bottom)))
                .border(2.dp, activeTone.rim, shape)
        ) {
            // Crisp glossy shine across top half
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height * 0.36f)
                    .padding(horizontal = 6.dp, vertical = 3.dp)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(Color.White.copy(alpha = 0.28f))
            )
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/**
 * Chunky square 3D icon button (like the ref image's blue/red/gold icon buttons).
 */
@Composable
fun ArcadeIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: ArcadeTone = ArcadeTone.CYAN,
    enabled: Boolean = true,
    size: Dp = 44.dp,
    testTag: String? = null
) {
    ArcadeButton(
        onClick = onClick,
        tone = tone,
        enabled = enabled,
        height = size,
        cornerRadius = 12.dp,
        lipHeight = 3.dp,
        testTag = testTag,
        modifier = modifier.width(size)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tone.textColor else ArcadeTone.DISABLED.textColor,
            modifier = Modifier.size(21.dp)
        )
    }
}

/**
 * Glossy dark-navy currency/stat counter pill with leading vibrant icon.
 */
@Composable
fun ArcadeStatPill(
    icon: ImageVector,
    value: String,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF0E2B6B), Color(0xFF0A1D4D))))
            .border(1.5.dp, PrismCyan.copy(alpha = 0.85f), shape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Vibrant segmented bar matching the Options volume bars in the reference image.
 */
@Composable
fun SegmentedGaugeBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    segments: Int = 10,
    warmToGreen: Boolean = true,
    solidColor: Color = PrismCyan
) {
    val filled = (fraction.coerceIn(0f, 1f) * segments).toInt()
    Row(
        modifier = modifier
            .height(22.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SanctuarySlate)
            .border(1.5.dp, PrismCyan.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        for (i in 0 until segments) {
            val active = i < filled
            val segColor = if (!active) {
                Color(0xFF172C61)
            } else if (warmToGreen) {
                val t = i.toFloat() / (segments - 1).coerceAtLeast(1)
                when {
                    t < 0.35f -> CrimsonAlert
                    t < 0.65f -> SolarAmber
                    t < 0.82f -> LumenGold
                    else -> EmeraldVital
                }
            } else {
                solidColor
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(segColor)
            )
        }
    }
}

/**
 * Glossy round dot/badge helper used for alerts like "NEW" or affordable upgrades.
 */
@Composable
fun ArcadeAlertDot(
    color: Color = EmeraldVital,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(11.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.5.dp, Color.White, CircleShape)
    )
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgressState
import com.example.game.model.CampaignStage
import com.example.game.model.Difficulty
import com.example.game.model.DiscoveryId
import com.example.game.model.PermanentUpgradeType
import com.example.game.simulation.CampaignDefinitions
import com.example.ui.components.OpticalComponentBadge
import com.example.ui.theme.BeamAmberGlow
import com.example.ui.theme.BeamCyanGlow
import com.example.ui.theme.BeamVioletGlow
import com.example.ui.theme.BeamWhiteCore
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.LumenGold
import com.example.ui.theme.MapGridHairline
import com.example.ui.theme.PrismCyan
import com.example.ui.theme.SanctuaryCardBorder
import com.example.ui.theme.SanctuarySurface
import com.example.ui.theme.SanctuarySurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian

/**
 * Refined landscape architectural Main Menu:
 * - Flat matte slate surfaces, hairline drafting motif, antique brass primary CTA.
 * - Direct 1-tap launch for both Campaign Stage progression and the 3-emitter Endless Sanctum.
 * - Stage cards preview unlocked optics, wave count, and stars at a glance.
 */
@Composable
fun MainMenuScreen(
    progress: PlayerProgressState,
    onPlayCampaignStage: (Int) -> Unit,
    onPlayEndless: () -> Unit,
    onOpenCodex: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit
) {
    val recommendedStage = CampaignDefinitions.getStage(progress.nextRecommendedStage)
    val canAffordAnyUpgrade = PermanentUpgradeType.entries.any { type ->
        val lv = progress.permanentUpgrades[type] ?: 0
        lv < type.maxLevel && progress.lightShards >= type.costForNextLevel(lv)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
    ) {
        // Crisp architectural optical blueprint grid (flat vector, zero gradients)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 68f
            var x = 0f
            while (x < size.width) {
                drawLine(MapGridHairline.copy(alpha = 0.4f), Offset(x, 0f), Offset(x, size.height), 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(MapGridHairline.copy(alpha = 0.4f), Offset(0f, y), Offset(size.width, y), 1f)
                y += step
            }
            // Minimal prism refraction motif on left side
            val prismC = Offset(size.width * 0.24f, size.height * 0.29f)
            drawLine(BeamWhiteCore.copy(alpha = 0.2f), Offset(0f, prismC.y), prismC, 3f, StrokeCap.Butt)
            drawLine(BeamVioletGlow.copy(alpha = 0.2f), prismC, Offset(size.width * 0.47f, prismC.y - 68f), 2.8f, StrokeCap.Butt)
            drawLine(BeamAmberGlow.copy(alpha = 0.2f), prismC, Offset(size.width * 0.47f, prismC.y), 2.8f, StrokeCap.Butt)
            drawLine(BeamCyanGlow.copy(alpha = 0.2f), prismC, Offset(size.width * 0.47f, prismC.y + 68f), 2.8f, StrokeCap.Butt)
            val tri = Path().apply {
                moveTo(prismC.x, prismC.y - 32f)
                lineTo(prismC.x + 28f, prismC.y + 22f)
                lineTo(prismC.x - 28f, prismC.y + 22f)
                close()
            }
            drawPath(tri, color = SanctuarySurface)
            drawPath(tri, color = SanctuaryCardBorder, style = Stroke(2f))
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // LEFT COLUMN: Title, Currencies, Active Mission + Direct Campaign / Endless Launch
            Column(
                modifier = Modifier
                    .weight(0.48f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "LUMEN BASTION",
                                style = MaterialTheme.typography.displayMedium.copy(letterSpacing = 2.4.sp),
                                color = TextPrimary
                            )
                            Text(
                                text = "OPTICAL DEFENCE • ${progress.highestStageCleared}/5 CLEARED",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                                color = LumenGold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CurrencyTag(Icons.Filled.Diamond, "${progress.lightShards} Shards", PrismCyan)
                        CurrencyTag(Icons.Filled.AutoAwesome, "${progress.ancientCores} Cores", LumenGold)
                        if (progress.endlessBestWave > 0) {
                            CurrencyTag(Icons.Filled.AllInclusive, "Best W${progress.endlessBestWave}", EmeraldVital)
                        }
                    }
                }

                // Active Mission + Launch Card
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SanctuarySurface,
                    border = BorderStroke(1.dp, SanctuaryCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (progress.highestStageCleared == 0) "GUIDED START" else "NEXT MISSION",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                color = LumenGold
                            )
                            Text(
                                text = "${recommendedStage.waves.size} Waves",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Stage ${recommendedStage.stageNumber}: ${recommendedStage.title}",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = recommendedStage.teachesLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = PrismCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = recommendedStage.objectiveSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Difficulty Selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Difficulty.entries.forEach { diff ->
                                val selected = progress.selectedDifficulty == diff
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (selected) LumenGold else SanctuarySurfaceElevated,
                                    border = BorderStroke(1.dp, if (selected) LumenGold else SanctuaryCardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(34.dp)
                                        .testTag("difficulty_${diff.name.lowercase()}")
                                        .clickable { onSelectDifficulty(diff) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = diff.displayName,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) VoidObsidian else TextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Primary Campaign + Featured Endless CTA row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onPlayCampaignStage(recommendedStage.stageNumber) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LumenGold,
                                    contentColor = VoidObsidian
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .height(48.dp)
                                    .testTag("play_campaign_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "PLAY S${recommendedStage.stageNumber}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SanctuarySurfaceElevated,
                                border = BorderStroke(1.2.dp, PrismCyan),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("endless_mode_button")
                                    .clickable { onPlayEndless() }
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Filled.AllInclusive, contentDescription = null, tint = PrismCyan, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "ENDLESS",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PrismCyan,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (progress.endlessBestWave > 0) "Best W${progress.endlessBestWave}" else "3 Emitters",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = TextSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // RIGHT COLUMN: 5-Stage Campaign Roster + 3 Crisp Utility Tiles
            Column(
                modifier = Modifier
                    .weight(0.52f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CAMPAIGN STAGES",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                        color = TextSecondary
                    )
                    Text(
                        text = "${progress.totalStarsEarned}/15 ★",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = LumenGold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(CampaignDefinitions.stages) { stage ->
                        val unlocked = stage.stageNumber <= progress.highestStageCleared + 1
                        val stars = progress.stageRecords[stage.stageNumber]?.bestStars ?: 0
                        val isNext = stage.stageNumber == recommendedStage.stageNumber
                        CampaignStageRow(
                            stage = stage,
                            unlocked = unlocked,
                            stars = stars,
                            isRecommended = isNext,
                            onClick = { if (unlocked) onPlayCampaignStage(stage.stageNumber) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactMenuTile(
                        label = "Codex",
                        sub = "${progress.unlockedDiscoveries.size}/${DiscoveryId.entries.size} Found",
                        icon = Icons.Filled.MenuBook,
                        accent = PrismCyan,
                        highlight = false,
                        testTag = "codex_button",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenCodex
                    )
                    CompactMenuTile(
                        label = "Upgrades",
                        sub = if (canAffordAnyUpgrade) "Available" else "${progress.lightShards} Sh",
                        icon = Icons.Filled.Upgrade,
                        accent = if (canAffordAnyUpgrade) EmeraldVital else LumenGold,
                        highlight = canAffordAnyUpgrade,
                        testTag = "upgrades_button",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenUpgrades
                    )
                    CompactMenuTile(
                        label = "Settings",
                        sub = "Audio & Save",
                        icon = Icons.Filled.Settings,
                        accent = TextSecondary,
                        highlight = false,
                        testTag = "settings_button",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrencyTag(icon: ImageVector, label: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = SanctuarySurface,
        border = BorderStroke(1.dp, SanctuaryCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
        }
    }
}

@Composable
private fun CampaignStageRow(
    stage: CampaignStage,
    unlocked: Boolean,
    stars: Int,
    isRecommended: Boolean,
    onClick: () -> Unit
) {
    val border = when {
        isRecommended -> LumenGold
        unlocked -> SanctuaryCardBorder
        else -> SanctuaryCardBorder.copy(alpha = 0.4f)
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (unlocked) SanctuarySurface else SanctuarySurface.copy(alpha = 0.5f),
        border = BorderStroke(if (isRecommended) 1.5.dp else 1.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stage_card_${stage.stageNumber}")
            .clickable(enabled = unlocked) { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (isRecommended) LumenGold else SanctuarySurfaceElevated,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (!unlocked) {
                            Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = TextMuted, modifier = Modifier.size(14.dp))
                        } else {
                            Text(
                                text = "${stage.stageNumber}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isRecommended) VoidObsidian else TextPrimary
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stage.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (unlocked) TextPrimary else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "${stage.waves.size}W • ${stage.lightSources.size}E",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            stage.unlockedComponents.forEach { comp ->
                                OpticalComponentBadge(
                                    type = comp,
                                    size = 14.dp,
                                    tintAlpha = if (unlocked) 0.9f else 0.3f
                                )
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (stars > 0) {
                    for (i in 1..3) {
                        Icon(
                            imageVector = if (i <= stars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = null,
                            tint = if (i <= stars) LumenGold else TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                } else if (unlocked) {
                    Text(
                        text = if (isRecommended) "PLAY →" else "OPEN",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isRecommended) LumenGold else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactMenuTile(
    label: String,
    sub: String,
    icon: ImageVector,
    accent: Color,
    highlight: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (highlight) EmeraldVital.copy(alpha = 0.1f) else SanctuarySurface,
        border = BorderStroke(1.dp, if (highlight) EmeraldVital else SanctuaryCardBorder),
        modifier = modifier
            .height(54.dp)
            .testTag(testTag)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary, maxLines = 1)
                Text(sub, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = if (highlight) EmeraldVital else TextSecondary, maxLines = 1)
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgressState
import com.example.game.model.CampaignStage
import com.example.game.model.Difficulty
import com.example.game.model.PermanentUpgradeType
import com.example.game.simulation.CampaignDefinitions
import com.example.ui.components.ArcadeAlertDot
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeHeaderRibbon
import com.example.ui.components.ArcadeIconButton
import com.example.ui.components.ArcadePanel
import com.example.ui.components.ArcadeStatPill
import com.example.ui.components.ArcadeTone
import com.example.ui.components.CosmicBackdrop
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.LumenGold
import com.example.ui.theme.PrismCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Glossy cosmic royal-blue 3D mobile-game Main Menu inspired by the user's attached reference:
 * - Left: Chunky beveled MENU card with START, ENDLESS, UPGRADES, CODEX, and difficulty toggle.
 * - Right: Chunky 4x3 starry Level Select pedestal grid showing all 12 campaign levels & 3-star ratings!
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

    CosmicBackdrop {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT: Chunky MENU Panel
            Box(
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Big chunky title header
                    Text(
                        text = "LUMEN BASTION",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.6.sp
                        ),
                        color = LumenGold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // Currency stat pills
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArcadeStatPill(Icons.Filled.Diamond, "${progress.lightShards}", PrismCyan)
                        ArcadeStatPill(Icons.Filled.AutoAwesome, "${progress.ancientCores}", LumenGold)
                        ArcadeStatPill(Icons.Filled.Star, "${progress.totalStarsEarned}/${CampaignDefinitions.TOTAL_CAMPAIGN_STAGES * 3}", LumenGold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ArcadePanel(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        contentPadding = 12.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Primary Green START / PLAY button
                            ArcadeButton(
                                onClick = { onPlayCampaignStage(recommendedStage.stageNumber) },
                                tone = ArcadeTone.GREEN,
                                height = 46.dp,
                                testTag = "play_campaign_button",
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = ArcadeTone.GREEN.textColor, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "PLAY LV ${recommendedStage.stageNumber}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ArcadeTone.GREEN.textColor
                                )
                            }

                            // Cyan Endless Mode button
                            ArcadeButton(
                                onClick = onPlayEndless,
                                tone = ArcadeTone.CYAN,
                                height = 42.dp,
                                testTag = "endless_mode_button",
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.AllInclusive, contentDescription = null, tint = ArcadeTone.CYAN.textColor, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (progress.endlessBestWave > 0) "ENDLESS • W${progress.endlessBestWave}" else "ENDLESS MODE",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ArcadeTone.CYAN.textColor
                                )
                            }

                            // Difficulty Pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Difficulty.entries.forEach { diff ->
                                    val selected = progress.selectedDifficulty == diff
                                    ArcadeButton(
                                        onClick = { onSelectDifficulty(diff) },
                                        tone = if (selected) ArcadeTone.GOLD else ArcadeTone.BLUE,
                                        height = 32.dp,
                                        cornerRadius = 10.dp,
                                        lipHeight = 2.dp,
                                        testTag = "difficulty_${diff.name.lowercase()}",
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = diff.displayName.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = if (selected) ArcadeTone.GOLD.textColor else TextSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            // Bottom icon action deck (Upgrades / Codex / Settings)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    ArcadeIconButton(
                                        icon = Icons.Filled.Upgrade,
                                        contentDescription = "Upgrades",
                                        tone = ArcadeTone.GOLD,
                                        size = 44.dp,
                                        testTag = "upgrades_button",
                                        onClick = onOpenUpgrades
                                    )
                                    if (canAffordAnyUpgrade) {
                                        ArcadeAlertDot(
                                            color = EmeraldVital,
                                            modifier = Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp)
                                        )
                                    }
                                }
                                ArcadeIconButton(
                                    icon = Icons.Filled.MenuBook,
                                    contentDescription = "Codex",
                                    tone = ArcadeTone.CYAN,
                                    size = 44.dp,
                                    testTag = "codex_button",
                                    onClick = onOpenCodex
                                )
                                ArcadeIconButton(
                                    icon = Icons.Filled.Settings,
                                    contentDescription = "Settings",
                                    tone = ArcadeTone.BLUE,
                                    size = 44.dp,
                                    testTag = "settings_button",
                                    onClick = onOpenSettings
                                )
                            }
                        }
                    }
                }
            }

            // RIGHT: Chunky 12-Level Select Pedestal Grid (4×3)
            Box(
                modifier = Modifier
                    .weight(0.60f)
                    .fillMaxHeight()
                    .padding(top = 12.dp)
            ) {
                ArcadePanel(
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = 22.dp,
                    contentPadding = 12.dp
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(CampaignDefinitions.stages) { stage ->
                                val unlocked = stage.stageNumber <= progress.highestStageCleared + 1
                                val stars = progress.stageRecords[stage.stageNumber]?.bestStars ?: 0
                                val isNext = stage.stageNumber == recommendedStage.stageNumber
                                LevelPedestalCard(
                                    stage = stage,
                                    unlocked = unlocked,
                                    stars = stars,
                                    isRecommended = isNext,
                                    onClick = { if (unlocked) onPlayCampaignStage(stage.stageNumber) }
                                )
                            }
                        }
                    }
                }

                // Ribbon header perched cleanly on top of the level panel
                ArcadeHeaderRibbon(
                    title = "LEVELS (${progress.highestStageCleared}/${CampaignDefinitions.TOTAL_CAMPAIGN_STAGES})",
                    tone = ArcadeTone.CYAN,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-14).dp)
                )
            }
        }
    }
}

@Composable
private fun LevelPedestalCard(
    stage: CampaignStage,
    unlocked: Boolean,
    stars: Int,
    isRecommended: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val rimColor = when {
        isRecommended -> LumenGold
        unlocked -> PrismCyan
        else -> Color(0xFF425A8A)
    }
    val topBg = when {
        isRecommended -> Color(0xFF2869D9)
        unlocked -> Color(0xFF1F52B0)
        else -> Color(0xFF19326A)
    }

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(82.dp)
            .testTag("stage_card_${stage.stageNumber}")
            .clickable(enabled = unlocked) { onClick() }
    ) {
        // Pedestal 3D lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .clip(shape)
                .background(if (unlocked) Color(0xFF0A2054) else Color(0xFF0A1636))
        )
        // Main pedestal face
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topBg, Color(0xFF102A66))))
                .border(if (isRecommended) 2.5.dp else 1.5.dp, rimColor, shape)
                .padding(horizontal = 4.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 3 Star row
            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                for (i in 1..3) {
                    Icon(
                        imageVector = if (i <= stars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = null,
                        tint = if (i <= stars) LumenGold else Color(0xFF3E5E9C),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            if (unlocked) {
                Text(
                    text = "${stage.stageNumber}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isRecommended) LumenGold else TextPrimary
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Locked",
                    tint = TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Bottom subtle pill badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        when {
                            isRecommended -> EmeraldVital
                            unlocked -> PrismCyan.copy(alpha = 0.25f)
                            else -> Color(0xFF14244D)
                        }
                    )
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        isRecommended -> "PLAY"
                        unlocked -> "${stage.waves.size}W"
                        else -> "LOCK"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = when {
                        isRecommended -> Color(0xFF0A2E02)
                        unlocked -> TextPrimary
                        else -> TextMuted
                    },
                    maxLines = 1
                )
            }
        }
    }
}

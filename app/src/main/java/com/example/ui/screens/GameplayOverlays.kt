package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.GameMode
import com.example.game.model.GameSnapshot
import com.example.game.model.OpticalComponentType
import com.example.game.model.UpgradeOption
import com.example.game.model.UpgradeRarity
import com.example.game.simulation.CampaignDefinitions
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeHeaderRibbon
import com.example.ui.components.ArcadeIconButton
import com.example.ui.components.ArcadePanel
import com.example.ui.components.ArcadeStatPill
import com.example.ui.components.ArcadeTone
import com.example.ui.components.OpticalComponentBadge
import com.example.ui.components.OpticalPhysicsDiagram
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.LumenGold
import com.example.ui.theme.PrismCyan
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityRare
import com.example.ui.theme.SanctuarySlate
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val CosmicScrim = Color(0xD80A0826)

@Composable
fun UpgradeChoiceOverlay(
    options: List<UpgradeOption>,
    onSelect: (UpgradeOption) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicScrim)
            .safeDrawingPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 880.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ArcadeHeaderRibbon(title = "CHOOSE AN UPGRADE!", tone = ArcadeTone.GOLD)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                options.forEachIndexed { idx, opt ->
                    val rarityColor = when (opt.rarity) {
                        UpgradeRarity.COMMON -> RarityCommon
                        UpgradeRarity.RARE -> RarityRare
                        UpgradeRarity.EPIC -> RarityEpic
                        UpgradeRarity.LEGENDARY -> RarityLegendary
                    }
                    ArcadePanel(
                        borderColor = rarityColor,
                        contentPadding = 12.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upgrade_option_$idx")
                            .clickable { onSelect(opt) }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(rarityColor.copy(alpha = 0.25f))
                                    .border(1.dp, rarityColor, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = opt.rarity.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = rarityColor
                                )
                            }
                            Text(
                                text = opt.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "+ ${opt.benefitText}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldVital,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "− ${opt.tradeoffText}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SolarAmber,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            ArcadeButton(
                                onClick = { onSelect(opt) },
                                tone = ArcadeTone.GREEN,
                                height = 38.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("PICK", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = ArcadeTone.GREEN.textColor)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PauseOverlay(
    snapshot: GameSnapshot,
    onResume: () -> Unit,
    onOpenCodex: () -> Unit,
    onReplayTutorial: () -> Unit,
    onRestart: () -> Unit,
    onReturnMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicScrim)
            .safeDrawingPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth()) {
            ArcadePanel(contentPadding = 18.dp, cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = snapshot.stageTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = LumenGold
                        )
                        Text(snapshot.stageObjective, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        StatBox(
                            wave = if (snapshot.mode == GameMode.ENDLESS) "W${snapshot.waveNumber}" else "W${snapshot.waveNumber}/${snapshot.totalWaves}",
                            hp = "${snapshot.gateHp}/${snapshot.maxGateHp}",
                            kills = "${snapshot.enemiesDefeated}",
                            score = "${snapshot.score}"
                        )
                    }

                    Column(modifier = Modifier.weight(0.95f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ArcadeButton(
                            onClick = onResume,
                            tone = ArcadeTone.GREEN,
                            height = 46.dp,
                            testTag = "resume_button",
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = ArcadeTone.GREEN.textColor, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("RESUME", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = ArcadeTone.GREEN.textColor)
                        }

                        ArcadeButton(
                            onClick = onOpenCodex,
                            tone = ArcadeTone.CYAN,
                            height = 42.dp,
                            testTag = "pause_codex_button",
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.MenuBook, contentDescription = null, tint = ArcadeTone.CYAN.textColor, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("CODEX", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = ArcadeTone.CYAN.textColor)
                        }

                        if (snapshot.mode == GameMode.CAMPAIGN && snapshot.stageNumber in listOf(1, 3, 5, 7)) {
                            ArcadeButton(
                                onClick = onReplayTutorial,
                                tone = ArcadeTone.GOLD,
                                height = 40.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.School, contentDescription = null, tint = ArcadeTone.GOLD.textColor, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("TUTORIAL", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = ArcadeTone.GOLD.textColor)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            ArcadeButton(
                                onClick = onRestart,
                                tone = ArcadeTone.BLUE,
                                height = 42.dp,
                                testTag = "restart_button",
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("RESTART", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                            }
                            ArcadeButton(
                                onClick = onReturnMenu,
                                tone = ArcadeTone.RED,
                                height = 42.dp,
                                testTag = "menu_return_button",
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("MENU", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                            }
                        }
                    }
                }
            }
            ArcadeHeaderRibbon(
                title = if (snapshot.mode == GameMode.ENDLESS) "ENDLESS PAUSED" else "PAUSED",
                tone = ArcadeTone.CYAN,
                modifier = Modifier.align(Alignment.TopCenter).offset(y = (-14).dp)
            )
            ArcadeIconButton(
                icon = Icons.Filled.Close,
                contentDescription = "Resume",
                tone = ArcadeTone.RED,
                size = 38.dp,
                onClick = onResume,
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-12).dp)
            )
        }
    }
}

@Composable
fun VictoryOverlay(
    snapshot: GameSnapshot,
    onNextStage: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onReplay: () -> Unit,
    onReturnMenu: () -> Unit
) {
    val hasNextStage = snapshot.mode == GameMode.CAMPAIGN && snapshot.stageNumber < CampaignDefinitions.TOTAL_CAMPAIGN_STAGES
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicScrim)
            .safeDrawingPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth()) {
            ArcadePanel(borderColor = LumenGold, contentPadding = 18.dp, cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(snapshot.stageTitle, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ArcadeStatPill(Icons.Filled.Diamond, "+${snapshot.earnedShards}", PrismCyan)
                            if (snapshot.earnedCores > 0) {
                                ArcadeStatPill(Icons.Filled.AutoAwesome, "+${snapshot.earnedCores}", LumenGold)
                            }
                        }
                        StatBox(
                            wave = "CLEAR!",
                            hp = "${snapshot.gateHp}/${snapshot.maxGateHp}",
                            kills = "${snapshot.enemiesDefeated}",
                            score = "${snapshot.score}"
                        )
                    }

                    Column(modifier = Modifier.weight(0.95f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (hasNextStage) {
                            ArcadeButton(
                                onClick = onNextStage,
                                tone = ArcadeTone.GREEN,
                                height = 48.dp,
                                testTag = "next_stage_button",
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = ArcadeTone.GREEN.textColor, modifier = Modifier.size(21.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("LEVEL ${snapshot.stageNumber + 1}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = ArcadeTone.GREEN.textColor)
                            }
                        }
                        ArcadeButton(
                            onClick = onOpenUpgrades,
                            tone = ArcadeTone.GOLD,
                            height = 42.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Upgrade, contentDescription = null, tint = ArcadeTone.GOLD.textColor, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("UPGRADES", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = ArcadeTone.GOLD.textColor)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            ArcadeButton(onClick = onReplay, tone = ArcadeTone.CYAN, height = 42.dp, modifier = Modifier.weight(1f)) {
                                Text("REPLAY", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = ArcadeTone.CYAN.textColor)
                            }
                            ArcadeButton(onClick = onReturnMenu, tone = ArcadeTone.BLUE, height = 42.dp, modifier = Modifier.weight(1f)) {
                                Text("MENU", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                            }
                        }
                    }
                }
            }

            // Big 3-star trophy crown perched on top just like the reference WIN! modal!
            Column(
                modifier = Modifier.align(Alignment.TopCenter).offset(y = (-26).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
                    for (i in 1..3) {
                        val sz = if (i == 2) 42.dp else 32.dp
                        Icon(
                            imageVector = if (i <= snapshot.earnedStars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = null,
                            tint = if (i <= snapshot.earnedStars) LumenGold else Color(0xFF395085),
                            modifier = Modifier.size(sz)
                        )
                    }
                }
                ArcadeHeaderRibbon(title = "WIN!", tone = ArcadeTone.GOLD)
            }
        }
    }
}

@Composable
fun DefeatOverlay(
    snapshot: GameSnapshot,
    onRetry: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onReturnMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicScrim)
            .safeDrawingPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth()) {
            ArcadePanel(borderColor = CrimsonAlert, contentPadding = 18.dp, cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.05f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (snapshot.mode == GameMode.ENDLESS) "Reached Wave ${snapshot.waveNumber}" else "Fell on Wave ${snapshot.waveNumber}/${snapshot.totalWaves}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SanctuarySlate)
                                .border(1.5.dp, LumenGold.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("TIP", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = LumenGold)
                                Text(snapshot.defeatTip, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ArcadeStatPill(Icons.Filled.Diamond, "+${snapshot.earnedShards}", PrismCyan)
                            if (snapshot.earnedCores > 0) {
                                ArcadeStatPill(Icons.Filled.AutoAwesome, "+${snapshot.earnedCores}", LumenGold)
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(0.95f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatBox(
                            wave = "W${snapshot.waveNumber}",
                            hp = "0/${snapshot.maxGateHp}",
                            kills = "${snapshot.enemiesDefeated}",
                            score = "${snapshot.score}"
                        )
                        ArcadeButton(
                            onClick = onRetry,
                            tone = ArcadeTone.GREEN,
                            height = 48.dp,
                            testTag = "retry_button",
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = ArcadeTone.GREEN.textColor, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("TRY AGAIN", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = ArcadeTone.GREEN.textColor)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            ArcadeButton(onClick = onOpenUpgrades, tone = ArcadeTone.GOLD, height = 42.dp, modifier = Modifier.weight(1f)) {
                                Text("UPGRADES", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = ArcadeTone.GOLD.textColor)
                            }
                            ArcadeButton(onClick = onReturnMenu, tone = ArcadeTone.BLUE, height = 42.dp, modifier = Modifier.weight(1f)) {
                                Text("MENU", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                            }
                        }
                    }
                }
            }
            ArcadeHeaderRibbon(
                title = if (snapshot.mode == GameMode.ENDLESS) "RUN OVER" else "BREACHED!",
                tone = ArcadeTone.RED,
                modifier = Modifier.align(Alignment.TopCenter).offset(y = (-14).dp)
            )
        }
    }
}

@Composable
fun ComponentInfoOverlay(
    type: OpticalComponentType,
    cost: Int,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicScrim)
            .safeDrawingPadding()
            .clickable { onDismiss() }
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            ArcadePanel(contentPadding = 16.dp, cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OpticalComponentBadge(type = type, size = 38.dp)
                            Column {
                                Text(type.displayName, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                                Text("Cost: ${cost}L • 85% Refund", style = MaterialTheme.typography.labelSmall, color = LumenGold)
                            }
                        }
                        OpticalPhysicsDiagram(
                            type = type,
                            modifier = Modifier.fillMaxWidth().height(106.dp).clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(type.detailedDescription, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SanctuarySlate)
                                .border(1.dp, PrismCyan.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                .padding(9.dp)
                        ) {
                            Text("TIP: ${type.placementTip}", style = MaterialTheme.typography.bodySmall, color = PrismCyan)
                        }
                        ArcadeButton(
                            onClick = onDismiss,
                            tone = ArcadeTone.GREEN,
                            height = 44.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("GOT IT!", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = ArcadeTone.GREEN.textColor)
                        }
                    }
                }
            }
            ArcadeHeaderRibbon(
                title = "OPTIC INFO",
                tone = ArcadeTone.CYAN,
                modifier = Modifier.align(Alignment.TopCenter).offset(y = (-14).dp)
            )
        }
    }
}

@Composable
private fun StatBox(wave: String, hp: String, kills: String, score: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SanctuarySlate)
            .border(1.5.dp, PrismCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        StatLine("Wave", wave)
        StatLine("Gate HP", hp)
        StatLine("Defeated", kills)
        StatLine("Score", score)
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = LumenGold)
    }
}

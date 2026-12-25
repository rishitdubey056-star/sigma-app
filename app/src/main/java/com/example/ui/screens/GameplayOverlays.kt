package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.theme.SanctuaryCardBorder
import com.example.ui.theme.SanctuarySurface
import com.example.ui.theme.SanctuarySurfaceElevated
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian

private val ScrimColor = Color(0xE00B0D11)

@Composable
fun UpgradeChoiceOverlay(
    options: List<UpgradeOption>,
    onSelect: (UpgradeOption) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScrimColor)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 860.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "OPTICAL ENHANCEMENT — CHOOSE ONE",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                color = LumenGold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Each enhancement boosts your optics with a deliberate tactical trade-off.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))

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

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SanctuarySurface,
                        border = BorderStroke(1.5.dp, rarityColor),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upgrade_option_$idx")
                            .clickable { onSelect(opt) }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = rarityColor.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = opt.rarity.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = rarityColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "PICK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = rarityColor
                                )
                            }
                            Text(
                                text = opt.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            HorizontalDivider(color = SanctuaryCardBorder)
                            Text(
                                text = "+ ${opt.benefitText}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldVital
                            )
                            Text(
                                text = "− ${opt.tradeoffText}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SolarAmber
                            )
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
            .background(ScrimColor)
            .safeDrawingPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = SanctuarySurface,
            border = BorderStroke(1.dp, SanctuaryCardBorder),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT: Status & Objective
                Column(modifier = Modifier.weight(1.05f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (snapshot.mode == GameMode.ENDLESS) {
                            Icon(Icons.Filled.AllInclusive, contentDescription = null, tint = PrismCyan, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = if (snapshot.mode == GameMode.ENDLESS) "ENDLESS PAUSED" else "SANCTUARY PAUSED",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                            color = PrismCyan
                        )
                    }
                    Text(snapshot.stageTitle, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(snapshot.stageObjective, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    HorizontalDivider(color = SanctuaryCardBorder)
                    StatRow(
                        label = "Current Wave",
                        value = if (snapshot.mode == GameMode.ENDLESS) "W${snapshot.waveNumber}" else "W${snapshot.waveNumber}/${snapshot.totalWaves}"
                    )
                    StatRow("Gate Integrity", "${snapshot.gateHp} / ${snapshot.maxGateHp}")
                    StatRow("Shadows Defeated", "${snapshot.enemiesDefeated}")
                    StatRow("Score", "${snapshot.score}")
                }

                // RIGHT: Actions
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onResume,
                        colors = ButtonDefaults.buttonColors(containerColor = LumenGold, contentColor = VoidObsidian),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("resume_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Resume Battle", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }

                    OutlinedButton(
                        onClick = onOpenCodex,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, PrismCyan),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_codex_button")
                    ) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = PrismCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Optical Codex", color = PrismCyan)
                    }

                    if (snapshot.mode == GameMode.CAMPAIGN && snapshot.stageNumber <= 4) {
                        OutlinedButton(
                            onClick = onReplayTutorial,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, SanctuaryCardBorder),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Filled.School, contentDescription = null, tint = LumenGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Restart With Tutorial", color = TextPrimary)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRestart,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, SanctuaryCardBorder),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("restart_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Restart", color = TextPrimary, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onReturnMenu,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("menu_return_button")
                        ) {
                            Text("Menu", color = CrimsonAlert, maxLines = 1)
                        }
                    }
                }
            }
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
    val hasNextStage = snapshot.mode == GameMode.CAMPAIGN && snapshot.stageNumber < 5
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScrimColor)
            .safeDrawingPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = SanctuarySurface,
            border = BorderStroke(1.5.dp, LumenGold),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT: Stars & Results
                Column(
                    modifier = Modifier.weight(1.05f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "BASTION PRESERVED",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = EmeraldVital
                    )
                    Text(snapshot.stageTitle, style = MaterialTheme.typography.headlineMedium, color = LumenGold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 1..3) {
                            Icon(
                                imageVector = if (i <= snapshot.earnedStars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = null,
                                tint = if (i <= snapshot.earnedStars) LumenGold else SanctuaryCardBorder,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SanctuarySurfaceElevated,
                        border = BorderStroke(1.dp, SanctuaryCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            StatRow("Shadows Defeated", "${snapshot.enemiesDefeated}")
                            StatRow("Gate Integrity", "${snapshot.gateHp} / ${snapshot.maxGateHp}")
                            StatRow("Score", "${snapshot.score}")
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                RewardChip(Icons.Filled.Diamond, "+${snapshot.earnedShards} Shards", PrismCyan)
                                if (snapshot.earnedCores > 0) {
                                    RewardChip(Icons.Filled.AutoAwesome, "+${snapshot.earnedCores} Cores", LumenGold)
                                }
                            }
                        }
                    }
                }

                // RIGHT: Navigation Actions
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (hasNextStage) {
                        Button(
                            onClick = onNextStage,
                            colors = ButtonDefaults.buttonColors(containerColor = LumenGold, contentColor = VoidObsidian),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("next_stage_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Stage ${snapshot.stageNumber + 1}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenUpgrades,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, PrismCyan),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.Upgrade, contentDescription = null, tint = PrismCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sanctuary Upgrades", color = PrismCyan)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReplay,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, SanctuaryCardBorder),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Replay", color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = onReturnMenu,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, SanctuaryCardBorder),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Menu", color = TextSecondary)
                        }
                    }
                }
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
            .background(ScrimColor)
            .safeDrawingPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = SanctuarySurface,
            border = BorderStroke(1.5.dp, CrimsonAlert),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT: Outcome & Tactical Insight
                Column(modifier = Modifier.weight(1.1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (snapshot.mode == GameMode.ENDLESS) "ENDLESS RUN ENDED" else "GATE BREACHED",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = CrimsonAlert
                    )
                    Text(
                        text = if (snapshot.mode == GameMode.ENDLESS) {
                            "Survived to Wave ${snapshot.waveNumber}"
                        } else {
                            "Fell on Wave ${snapshot.waveNumber}/${snapshot.totalWaves}"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SanctuarySurfaceElevated,
                        border = BorderStroke(1.dp, LumenGold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("TACTICAL INSIGHT", style = MaterialTheme.typography.labelSmall, color = LumenGold)
                            Text(snapshot.defeatTip, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RewardChip(Icons.Filled.Diamond, "+${snapshot.earnedShards} Shards", PrismCyan)
                        if (snapshot.earnedCores > 0) {
                            RewardChip(Icons.Filled.AutoAwesome, "+${snapshot.earnedCores} Cores", LumenGold)
                        }
                    }
                }

                // RIGHT: Stats & Actions
                Column(modifier = Modifier.weight(0.95f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SanctuarySurfaceElevated,
                        border = BorderStroke(1.dp, SanctuaryCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StatRow("Shadows Defeated", "${snapshot.enemiesDefeated}")
                            StatRow("Final Score", "${snapshot.score}")
                        }
                    }

                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = LumenGold, contentColor = VoidObsidian),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("retry_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Try Again", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenUpgrades,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, PrismCyan),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Upgrades", color = PrismCyan, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onReturnMenu,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, SanctuaryCardBorder),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Menu", color = TextSecondary, maxLines = 1)
                        }
                    }
                }
            }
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
            .background(ScrimColor)
            .safeDrawingPadding()
            .clickable { onDismiss() }
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = SanctuarySurface,
            border = BorderStroke(1.2.dp, PrismCyan.copy(alpha = 0.75f)),
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Row(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OpticalComponentBadge(type = type, size = 38.dp)
                        Column {
                            Text(type.displayName, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text("Cost: ${cost}L • 80% Refund", style = MaterialTheme.typography.labelSmall, color = LumenGold)
                        }
                    }
                    OpticalPhysicsDiagram(
                        type = type,
                        modifier = Modifier.fillMaxWidth().height(112.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(type.detailedDescription, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SanctuarySurfaceElevated,
                        border = BorderStroke(1.dp, PrismCyan.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "TIP: ${type.placementTip}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PrismCyan,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = LumenGold, contentColor = VoidObsidian),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Got It", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
    }
}

@Composable
private fun RewardChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = color)
    }
}

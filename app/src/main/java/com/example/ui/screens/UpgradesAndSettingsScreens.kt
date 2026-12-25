package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgressState
import com.example.game.model.PermanentUpgradeType
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeHeaderRibbon
import com.example.ui.components.ArcadeIconButton
import com.example.ui.components.ArcadePanel
import com.example.ui.components.ArcadeStatPill
import com.example.ui.components.ArcadeTone
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.SegmentedGaugeBar
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.LumenGold
import com.example.ui.theme.PrismCyan
import com.example.ui.theme.SanctuaryCardBorder
import com.example.ui.theme.SanctuarySlate
import com.example.ui.theme.SanctuarySurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun UpgradesScreen(
    progress: PlayerProgressState,
    onPurchaseUpgrade: (PermanentUpgradeType) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Chunky Glossy Shop Header
            Row(
                modifier = Modifier
                    .widthIn(max = 1060.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ArcadeIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    tone = ArcadeTone.CYAN,
                    size = 44.dp,
                    testTag = "upgrades_back_button"
                )
                ArcadeHeaderRibbon(title = "UPGRADES", tone = ArcadeTone.GOLD)
                Spacer(modifier = Modifier.weight(1f))
                ArcadeStatPill(
                    icon = Icons.Filled.Diamond,
                    value = "${progress.lightShards}",
                    iconTint = PrismCyan
                )
                ArcadeStatPill(
                    icon = Icons.Filled.AutoAwesome,
                    value = "${progress.ancientCores}",
                    iconTint = LumenGold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 1060.dp)
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val rows = PermanentUpgradeType.entries.chunked(2)
                items(rows) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { type ->
                            val level = progress.permanentUpgrades[type] ?: 0
                            val isMaxed = level >= type.maxLevel
                            val nextCost = type.costForNextLevel(level)
                            val canAfford = !isMaxed && progress.lightShards >= nextCost

                            ArcadePanel(
                                cornerRadius = 16.dp,
                                lipHeight = 4.dp,
                                borderColor = if (canAfford) EmeraldVital else SanctuaryCardBorder,
                                contentPadding = 13.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = type.displayName,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = type.stepBonusLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = PrismCyan
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(SanctuarySlate)
                                                .border(1.5.dp, LumenGold.copy(alpha = 0.85f), RoundedCornerShape(50))
                                                .padding(horizontal = 9.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "LV $level/${type.maxLevel}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = LumenGold
                                            )
                                        }
                                    }

                                    Text(
                                        text = type.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 2
                                    )

                                    SegmentedGaugeBar(
                                        fraction = level.toFloat() / type.maxLevel.coerceAtLeast(1),
                                        segments = type.maxLevel,
                                        warmToGreen = false,
                                        solidColor = LumenGold,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        if (!isMaxed) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Diamond,
                                                    contentDescription = null,
                                                    tint = PrismCyan,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "$nextCost Shards",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = if (canAfford) LumenGold else TextSecondary
                                                )
                                            }
                                        } else {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = EmeraldVital,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "FULLY UPGRADED",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = EmeraldVital
                                                )
                                            }
                                        }

                                        ArcadeButton(
                                            onClick = { onPurchaseUpgrade(type) },
                                            enabled = canAfford,
                                            tone = if (isMaxed) ArcadeTone.GOLD else ArcadeTone.GREEN,
                                            height = 42.dp,
                                            cornerRadius = 12.dp,
                                            lipHeight = 3.dp,
                                            testTag = "upgrade_buy_${type.name.lowercase()}",
                                            modifier = Modifier.width(126.dp)
                                        ) {
                                            Text(
                                                text = if (isMaxed) "MAXED" else "BUY",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 0.8.sp
                                                ),
                                                color = when {
                                                    isMaxed -> ArcadeTone.GOLD.textColor
                                                    canAfford -> ArcadeTone.GREEN.textColor
                                                    else -> ArcadeTone.DISABLED.textColor
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    progress: PlayerProgressState,
    onUpdateVolumes: (Float, Float) -> Unit,
    onToggleReplayTutorial: (Boolean) -> Unit,
    onResetSave: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var showResetConfirm by remember { mutableStateOf(false) }

    fun stepVolume(value: Float, delta: Float): Float =
        ((value * 10f).roundToInt() / 10f + delta).coerceIn(0f, 1f)

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 980.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ArcadeIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    tone = ArcadeTone.CYAN,
                    size = 44.dp,
                    testTag = "settings_back_button"
                )
                ArcadeHeaderRibbon(title = "OPTIONS", tone = ArcadeTone.CYAN)
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .widthIn(max = 980.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                // LEFT: Segmented Audio Gauges matching the reference image OPTIONS panel!
                ArcadePanel(
                    cornerRadius = 20.dp,
                    lipHeight = 5.dp,
                    contentPadding = 18.dp,
                    modifier = Modifier.weight(1.1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "AUDIO",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            ),
                            color = LumenGold
                        )

                        VolumeStepperRow(
                            icon = Icons.Filled.VolumeUp,
                            label = "SFX",
                            value = progress.sfxVolume,
                            onDecrease = {
                                onUpdateVolumes(stepVolume(progress.sfxVolume, -0.1f), progress.musicVolume)
                            },
                            onIncrease = {
                                onUpdateVolumes(stepVolume(progress.sfxVolume, 0.1f), progress.musicVolume)
                            }
                        )

                        VolumeStepperRow(
                            icon = Icons.Filled.MusicNote,
                            label = "MUSIC",
                            value = progress.musicVolume,
                            onDecrease = {
                                onUpdateVolumes(progress.sfxVolume, stepVolume(progress.musicVolume, -0.1f))
                            },
                            onIncrease = {
                                onUpdateVolumes(progress.sfxVolume, stepVolume(progress.musicVolume, 0.1f))
                            }
                        )
                    }
                }

                // RIGHT: Tutorial ON/OFF Toggle + Local Save Reset
                Column(
                    modifier = Modifier.weight(0.95f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ArcadePanel(
                        cornerRadius = 20.dp,
                        lipHeight = 5.dp,
                        contentPadding = 16.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SanctuarySlate)
                                        .border(1.5.dp, PrismCyan, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.School,
                                        contentDescription = null,
                                        tint = LumenGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "TUTORIAL",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Guided hints on next stage",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            ArcadeButton(
                                onClick = { onToggleReplayTutorial(!progress.replayTutorialNextRun) },
                                tone = if (progress.replayTutorialNextRun) ArcadeTone.GREEN else ArcadeTone.RED,
                                height = 44.dp,
                                cornerRadius = 12.dp,
                                lipHeight = 3.dp,
                                modifier = Modifier.width(86.dp)
                            ) {
                                Text(
                                    text = if (progress.replayTutorialNextRun) "ON" else "OFF",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (progress.replayTutorialNextRun) ArcadeTone.GREEN.textColor else ArcadeTone.RED.textColor
                                )
                            }
                        }
                    }

                    ArcadePanel(
                        cornerRadius = 20.dp,
                        lipHeight = 5.dp,
                        borderColor = CrimsonAlert.copy(alpha = 0.9f),
                        contentPadding = 16.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "LOCAL SAVE DATA",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                color = CrimsonAlert
                            )
                            Text(
                                text = "Stored safely offline on this device. Save Schema v1.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            ArcadeButton(
                                onClick = { showResetConfirm = true },
                                tone = ArcadeTone.RED,
                                height = 46.dp,
                                cornerRadius = 12.dp,
                                lipHeight = 4.dp,
                                testTag = "reset_save_button",
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "RESET PROGRESS",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = ArcadeTone.RED.textColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = SanctuarySurface,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = "RESET SAVE?",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = LumenGold
                )
            },
            text = {
                Text(
                    text = "This clears your campaign stars, Light Shards, permanent upgrades, and Codex discoveries.",
                    color = TextPrimary
                )
            },
            confirmButton = {
                ArcadeButton(
                    onClick = {
                        showResetConfirm = false
                        onResetSave()
                    },
                    tone = ArcadeTone.RED,
                    height = 42.dp,
                    modifier = Modifier.width(104.dp)
                ) {
                    Text("RESET", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                ArcadeButton(
                    onClick = { showResetConfirm = false },
                    tone = ArcadeTone.CYAN,
                    height = 42.dp,
                    modifier = Modifier.width(104.dp)
                ) {
                    Text("NO", color = ArcadeTone.CYAN.textColor, fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }
}

@Composable
private fun VolumeStepperRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: Float,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, contentDescription = null, tint = PrismCyan, modifier = Modifier.size(18.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    ),
                    color = TextPrimary
                )
            }
            Text(
                text = "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = LumenGold
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ArcadeIconButton(
                icon = Icons.Filled.Remove,
                contentDescription = "Decrease $label",
                onClick = onDecrease,
                tone = ArcadeTone.CYAN,
                size = 42.dp
            )
            SegmentedGaugeBar(
                fraction = value,
                segments = 10,
                warmToGreen = true,
                modifier = Modifier.weight(1f)
            )
            ArcadeIconButton(
                icon = Icons.Filled.Add,
                contentDescription = "Increase $label",
                onClick = onIncrease,
                tone = ArcadeTone.CYAN,
                size = 42.dp
            )
        }
    }
}

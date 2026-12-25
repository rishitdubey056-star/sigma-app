package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgressState
import com.example.game.model.PermanentUpgradeType
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.LumenGold
import com.example.ui.theme.PrismCyan
import com.example.ui.theme.SanctuaryCardBorder
import com.example.ui.theme.SanctuarySurface
import com.example.ui.theme.SanctuarySurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian

@Composable
fun UpgradesScreen(
    progress: PlayerProgressState,
    onPurchaseUpgrade: (PermanentUpgradeType) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
            .safeDrawingPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("upgrades_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SANCTUARY UPGRADES",
                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.4.sp),
                    color = LumenGold
                )
                Text(
                    text = "Permanent optical enhancements saved locally",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SanctuarySurface,
                    border = BorderStroke(1.dp, PrismCyan.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Filled.Diamond, contentDescription = "Light Shards", tint = PrismCyan, modifier = Modifier.size(15.dp))
                        Text("${progress.lightShards}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SanctuarySurface,
                    border = BorderStroke(1.dp, LumenGold.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Ancient Cores", tint = LumenGold, modifier = Modifier.size(15.dp))
                        Text("${progress.ancientCores}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val rows = PermanentUpgradeType.entries.chunked(2)
            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { type ->
                        val level = progress.permanentUpgrades[type] ?: 0
                        val isMaxed = level >= type.maxLevel
                        val nextCost = type.costForNextLevel(level)
                        val canAfford = !isMaxed && progress.lightShards >= nextCost

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SanctuarySurface,
                            border = BorderStroke(1.dp, if (canAfford) EmeraldVital.copy(alpha = 0.8f) else SanctuaryCardBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(type.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(type.stepBonusLabel, style = MaterialTheme.typography.labelSmall, color = PrismCyan)
                                    }
                                    Text(
                                        text = "LV $level/${type.maxLevel}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = LumenGold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(type.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    for (i in 1..type.maxLevel) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(if (i <= level) LumenGold else SanctuarySurfaceElevated)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { onPurchaseUpgrade(type) },
                                    enabled = canAfford,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LumenGold,
                                        contentColor = VoidObsidian,
                                        disabledContainerColor = SanctuarySurfaceElevated,
                                        disabledContentColor = TextMuted
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("upgrade_buy_${type.name.lowercase()}")
                                ) {
                                    Icon(Icons.Filled.Upgrade, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (isMaxed) "MAX LEVEL" else "Upgrade • $nextCost Sh",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
            item { Spacer(modifier = Modifier.height(10.dp)) }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
            .safeDrawingPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 960.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text(
                text = "SETTINGS",
                style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.4.sp),
                color = LumenGold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .widthIn(max = 960.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // LEFT: Audio
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SanctuarySurface,
                border = BorderStroke(1.dp, SanctuaryCardBorder),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("AUDIO & FEEDBACK", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp), color = PrismCyan)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sound Effects", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text("${(progress.sfxVolume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = LumenGold)
                    }
                    Slider(
                        value = progress.sfxVolume,
                        onValueChange = { onUpdateVolumes(it, progress.musicVolume) },
                        colors = SliderDefaults.colors(thumbColor = LumenGold, activeTrackColor = LumenGold)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Ambient Sanctuary Music", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text("${(progress.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = PrismCyan)
                    }
                    Slider(
                        value = progress.musicVolume,
                        onValueChange = { onUpdateVolumes(progress.sfxVolume, it) },
                        colors = SliderDefaults.colors(thumbColor = PrismCyan, activeTrackColor = PrismCyan)
                    )
                }
            }

            // RIGHT: Tutorial & Local Save
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SanctuarySurface,
                    border = BorderStroke(1.dp, SanctuaryCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text("Replay Interactive Tutorial", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "Re-enable guided step hints on your next Campaign stage",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = progress.replayTutorialNextRun,
                            onCheckedChange = onToggleReplayTutorial,
                            colors = SwitchDefaults.colors(checkedThumbColor = VoidObsidian, checkedTrackColor = LumenGold)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SanctuarySurface,
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("LOCAL SAVE DATA", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp), color = CrimsonAlert)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Progress is stored reliably offline on this device. Save Schema Version 1.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            border = BorderStroke(1.dp, CrimsonAlert),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_save_button")
                        ) {
                            Text("Reset All Local Progress", color = CrimsonAlert)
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
            shape = RoundedCornerShape(8.dp),
            title = { Text("Reset Local Save?", color = TextPrimary) },
            text = {
                Text(
                    "This clears your campaign stars, Light Shards, permanent upgrades, and Codex discoveries.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetSave()
                    }
                ) {
                    Text("Reset", color = CrimsonAlert)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = TextPrimary)
                }
            }
        )
    }
}

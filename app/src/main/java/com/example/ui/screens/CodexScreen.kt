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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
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
import com.example.data.PlayerProgressState
import com.example.game.model.DiscoveryId
import com.example.game.model.EnemyType
import com.example.game.model.OpticalComponentType
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeHeaderRibbon
import com.example.ui.components.ArcadeIconButton
import com.example.ui.components.ArcadePanel
import com.example.ui.components.ArcadeStatPill
import com.example.ui.components.ArcadeTone
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.EnemyTacticalDiagram
import com.example.ui.components.OpticalComponentBadge
import com.example.ui.components.OpticalPhysicsDiagram
import com.example.ui.theme.ArcaneViolet
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.LumenGold
import com.example.ui.theme.PrismCyan
import com.example.ui.theme.SanctuarySlate
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class CodexTab(val label: String) {
    OPTICS("Optics"),
    SHADOWS("Shadows"),
    TACTICS("Tactics"),
    DISCOVERIES("Discoveries")
}

@Composable
fun CodexScreen(
    progress: PlayerProgressState,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var activeTab by remember { mutableStateOf(CodexTab.OPTICS) }

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Chunky Glossy Header + Inline Tabs
            Row(
                modifier = Modifier
                    .widthIn(max = 1080.dp)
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
                    testTag = "codex_back_button"
                )

                ArcadeHeaderRibbon(
                    title = "CODEX",
                    tone = ArcadeTone.CYAN
                )

                ArcadeStatPill(
                    icon = Icons.Filled.AutoAwesome,
                    value = "${progress.unlockedDiscoveries.size}/${DiscoveryId.entries.size}",
                    iconTint = LumenGold
                )

                Spacer(modifier = Modifier.weight(0.15f))

                Row(
                    modifier = Modifier.weight(1.5f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CodexTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        ArcadeButton(
                            onClick = { activeTab = tab },
                            tone = if (selected) ArcadeTone.GOLD else ArcadeTone.BLUE,
                            height = 40.dp,
                            cornerRadius = 12.dp,
                            lipHeight = 3.dp,
                            testTag = "codex_tab_${tab.name.lowercase()}",
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (selected) ArcadeTone.GOLD.textColor else TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 1080.dp)
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeTab) {
                    CodexTab.OPTICS -> {
                        val rows = OpticalComponentType.entries.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { type ->
                                    OpticCodexCard(type = type, modifier = Modifier.weight(1f))
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    CodexTab.SHADOWS -> {
                        val rows = EnemyType.entries.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { enemy ->
                                    EnemyCodexCard(enemy = enemy, modifier = Modifier.weight(1f))
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    CodexTab.TACTICS -> {
                        val tactics = listOf(
                            "1. Drag, Preview & Aim" to
                                "Drag any optic from the right rail onto a glowing socket (or tap to stage). Rotate the golden Aim Handle or tap ±3°/±15° to preview live beams before pressing Place.",
                            "2. Economy & Reclaiming" to
                                "Defeated shadows drop Lumen and cleared waves pay bonus Lumen. Drag placed optics by their center to reposition for free, or Reclaim for an 85% Lumen refund.",
                            "3. Focus Lens Convergence" to
                                "Route 2 or more beams into a Focus Lens to fuse them into a blazing Gold super-beam. Converged beams smash straight through Shadow Brute armour.",
                            "4. Endless Sanctum Surges" to
                                "Endless Mode features a 3-emitter courtyard with twin lanes. Upgrades appear every 2 waves, and giant named Surge waves arrive every 5th wave with bonus Cores."
                        )
                        val rows = tactics.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { (title, body) ->
                                    TacticCard(title = title, body = body, modifier = Modifier.weight(1f))
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    CodexTab.DISCOVERIES -> {
                        val rows = DiscoveryId.entries.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { disc ->
                                    DiscoveryCodexCard(
                                        disc = disc,
                                        unlocked = disc in progress.unlockedDiscoveries,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun OpticCodexCard(type: OpticalComponentType, modifier: Modifier = Modifier) {
    ArcadePanel(
        cornerRadius = 16.dp,
        lipHeight = 4.dp,
        contentPadding = 12.dp,
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SanctuarySlate)
                        .border(1.5.dp, PrismCyan.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    OpticalComponentBadge(type = type, size = 32.dp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = type.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                    Text(
                        text = "${type.cost}L • ${type.shortSummary}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = LumenGold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.5.dp, PrismCyan.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            ) {
                OpticalPhysicsDiagram(type = type, modifier = Modifier.fillMaxSize())
            }
            Text(type.detailedDescription, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            Text(
                text = "TIP: ${type.placementTip}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = PrismCyan
            )
        }
    }
}

@Composable
private fun EnemyCodexCard(enemy: EnemyType, modifier: Modifier = Modifier) {
    ArcadePanel(
        cornerRadius = 16.dp,
        lipHeight = 4.dp,
        contentPadding = 12.dp,
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = enemy.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SanctuarySlate)
                        .border(1.5.dp, LumenGold.copy(alpha = 0.8f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "HP ${enemy.baseHp.toInt()} • +${enemy.rewardLumen}L",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = LumenGold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.5.dp, PrismCyan.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            ) {
                EnemyTacticalDiagram(type = enemy, modifier = Modifier.fillMaxSize())
            }
            Text(enemy.roleSummary, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            Text(
                text = "COUNTER: ${enemy.counterStrategy}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = EmeraldVital
            )
        }
    }
}

@Composable
private fun DiscoveryCodexCard(
    disc: DiscoveryId,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    ArcadePanel(
        cornerRadius = 16.dp,
        lipHeight = 4.dp,
        borderColor = if (unlocked) LumenGold else Color(0xFF4B6BA8),
        topColor = if (unlocked) Color(0xFF1F58C4) else Color(0xFF15316F),
        bottomColor = if (unlocked) Color(0xFF0E2F78) else Color(0xFF0B1C4A),
        contentPadding = 12.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (unlocked) EmeraldVital.copy(alpha = 0.22f) else SanctuarySlate)
                    .border(
                        1.5.dp,
                        if (unlocked) EmeraldVital else Color(0xFF5372AD),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                    contentDescription = if (unlocked) "Unlocked" else "Locked",
                    tint = if (unlocked) EmeraldVital else TextMuted,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = disc.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (unlocked) TextPrimary else TextMuted
                )
                Text(
                    text = disc.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (unlocked) TextSecondary else TextMuted
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SanctuarySlate)
                    .border(1.5.dp, if (unlocked) LumenGold else Color(0xFF4B6BA8), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (unlocked) LumenGold else TextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "+${disc.rewardShards}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (unlocked) LumenGold else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun TacticCard(title: String, body: String, modifier: Modifier = Modifier) {
    ArcadePanel(
        cornerRadius = 16.dp,
        lipHeight = 4.dp,
        borderColor = ArcaneViolet.copy(alpha = 0.85f),
        contentPadding = 14.dp,
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = LumenGold
            )
            Text(body, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
        }
    }
}

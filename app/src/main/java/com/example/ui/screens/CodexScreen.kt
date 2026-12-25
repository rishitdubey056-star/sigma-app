package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.game.model.DiscoveryId
import com.example.game.model.EnemyType
import com.example.game.model.OpticalComponentType
import com.example.ui.components.EnemyTacticalDiagram
import com.example.ui.components.OpticalComponentBadge
import com.example.ui.components.OpticalPhysicsDiagram
import com.example.ui.theme.ArcaneViolet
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
            .safeDrawingPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header + Inline Landscape Tabs
        Row(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("codex_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(0.9f)) {
                Text(
                    text = "OPTICAL CODEX",
                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.4.sp),
                    color = LumenGold
                )
                Text(
                    text = "Field Guide • ${progress.unlockedDiscoveries.size}/${DiscoveryId.entries.size} Discoveries",
                    style = MaterialTheme.typography.labelSmall,
                    color = PrismCyan
                )
            }

            Row(
                modifier = Modifier.weight(1.3f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CodexTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (selected) LumenGold else SanctuarySurface,
                        border = BorderStroke(1.dp, if (selected) LumenGold else SanctuaryCardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(40.dp)
                            .testTag("codex_tab_${tab.name.lowercase()}")
                            .clickable { activeTab = tab }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) VoidObsidian else TextSecondary,
                                maxLines = 1
                            )
                        }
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
            when (activeTab) {
                CodexTab.OPTICS -> {
                    val rows = OpticalComponentType.entries.chunked(2)
                    items(rows) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                            "Drag any optic from the right command rail onto a green socket (or tap to stage). Rotate the brass Aim Handle or tap ±3°/±15° to preview live beams before pressing Place.",
                        "2. Economy & Reclaiming" to
                            "Defeated shadows drop Lumen and cleared waves pay bonus Lumen. Reposition placed optics for free by dragging their center, or Reclaim for an 80% Lumen refund.",
                        "3. Focus Lens Convergence" to
                            "Route 2 or more beams into a Focus Lens to fuse them into a high-intensity Gold super-beam. Converged beams shatter Shadow Brute armour easily.",
                        "4. Endless Sanctum Surges" to
                            "Endless Mode uses a 3-emitter courtyard with twin lanes. Upgrades appear every 2 waves, and massive named Surge waves arrive every 5th wave with bonus Cores."
                    )
                    val rows = tactics.chunked(2)
                    items(rows) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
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
            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun OpticCodexCard(type: OpticalComponentType, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SanctuarySurface,
        border = BorderStroke(1.dp, SanctuaryCardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OpticalComponentBadge(type = type, size = 34.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(type.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("${type.cost}L • ${type.shortSummary}", style = MaterialTheme.typography.labelSmall, color = LumenGold)
                }
            }
            OpticalPhysicsDiagram(
                type = type,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
            Text(type.detailedDescription, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            Text("TIP: ${type.placementTip}", style = MaterialTheme.typography.labelSmall, color = PrismCyan)
        }
    }
}

@Composable
private fun EnemyCodexCard(enemy: EnemyType, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SanctuarySurface,
        border = BorderStroke(1.dp, SanctuaryCardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(enemy.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    text = "HP ${enemy.baseHp.toInt()} • +${enemy.rewardLumen}L",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = LumenGold
                )
            }
            EnemyTacticalDiagram(
                type = enemy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
            Text(enemy.roleSummary, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            Text("COUNTER: ${enemy.counterStrategy}", style = MaterialTheme.typography.labelSmall, color = EmeraldVital)
        }
    }
}

@Composable
private fun DiscoveryCodexCard(
    disc: DiscoveryId,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (unlocked) SanctuarySurface else SanctuarySurface.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, if (unlocked) LumenGold.copy(alpha = 0.7f) else SanctuaryCardBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                contentDescription = if (unlocked) "Unlocked" else "Locked",
                tint = if (unlocked) EmeraldVital else TextMuted,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = disc.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked) TextPrimary else TextMuted
                )
                Text(
                    text = disc.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = if (unlocked) LumenGold.copy(alpha = 0.18f) else SanctuarySurfaceElevated
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (unlocked) LumenGold else TextMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "+${disc.rewardShards}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (unlocked) LumenGold else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun TacticCard(title: String, body: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SanctuarySurface,
        border = BorderStroke(1.dp, ArcaneViolet.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = LumenGold)
            Text(body, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
        }
    }
}

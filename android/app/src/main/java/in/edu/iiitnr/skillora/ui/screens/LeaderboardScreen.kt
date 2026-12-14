package `in`.edu.iiitnr.skillora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.edu.iiitnr.skillora.ui.SkilloraUiState
import `in`.edu.iiitnr.skillora.ui.components.GlassCard
import `in`.edu.iiitnr.skillora.ui.components.InitialsAvatar
import `in`.edu.iiitnr.skillora.ui.components.SkilloraFooter
import `in`.edu.iiitnr.skillora.ui.components.TagChip
import `in`.edu.iiitnr.skillora.ui.theme.SkilloraThemeTokens
import java.util.Locale

@Composable
fun LeaderboardScreen(
    state: SkilloraUiState,
    onSelectBranch: (String?) -> Unit
) {
    val palette = SkilloraThemeTokens.colors
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Live Rankings, 1=Hall of Fame
    var selectedBranch by remember { mutableStateOf("All") }
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgPrimary)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = statusTop + 82.dp, bottom = navBottom + 104.dp)
    ) {
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Campus Leaderboard",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Verified, cheat-proof peer mentorship rankings.",
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Global mean ★ ${String.format(Locale.US, "%.2f", state.globalMean)}",
                            fontSize = 11.sp,
                            color = palette.primaryLight,
                            fontWeight = FontWeight.Bold
                        )
                        if (state.myRank != null) {
                            Text(
                                text = "Your rank #${state.myRank.rank}",
                                fontSize = 12.sp,
                                color = palette.warning,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(palette.glassBg)
                        .border(1.dp, palette.glassBorder, RoundedCornerShape(50))
                        .padding(4.dp)
                ) {
                    listOf("🏆 Live Rankings", "🌟 Hall of Fame").forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) palette.primary else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) palette.btnPrimaryText else palette.textSecondary
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "DSAI", "CSE", "ECE").forEach { br ->
                            FilterChip(
                                selected = selectedBranch == br,
                                onClick = {
                                    selectedBranch = br
                                    onSelectBranch(if (br == "All") null else br)
                                },
                                label = { Text(if (br == "All") "All Branches" else br, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }
        }

        if (selectedTab == 0) {
            val top3 = state.leaderboard.take(3)
            val rest = state.leaderboard.drop(3)

            if (top3.isNotEmpty()) {
                item {
                    // Top-3 Podium Cards matching LeaderboardPage.jsx
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        top3.forEachIndexed { idx, u ->
                            val medal = when (idx) {
                                0 -> "🥇"
                                1 -> "🥈"
                                else -> "🥉"
                            }
                            val medalBorder = when (idx) {
                                0 -> Color(0xFFF59E0B)
                                1 -> Color(0xFF9CA3AF)
                                else -> Color(0xFFB45309)
                            }
                            GlassCard(
                                modifier = Modifier.weight(1f),
                                borderColor = medalBorder.copy(alpha = 0.65f)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(medal, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    InitialsAvatar(name = u.fullName, size = 40.dp, fontSize = 13)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = u.fullName.split(" ").firstOrNull() ?: u.fullName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = palette.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "★ ${String.format(Locale.US, "%.2f", u.bayesianScore)}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = palette.warning
                                    )
                                    Text(
                                        text = "${String.format(Locale.US, "%.1f", u.totalHours)}h",
                                        fontSize = 10.sp,
                                        color = palette.textTertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(rest, key = { it.userId }) { entry ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "#${entry.rank}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = palette.primary,
                                modifier = Modifier.width(34.dp)
                            )
                            InitialsAvatar(name = entry.fullName, size = 36.dp, fontSize = 12)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = entry.fullName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "${entry.branch} · ${entry.sessionCount} sessions · ${String.format(Locale.US, "%.1f", entry.totalHours)}h",
                                    fontSize = 11.sp,
                                    color = palette.textSecondary
                                )
                                if (!entry.badge.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    TagChip(entry.badge, palette.secondary)
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "★ ${String.format(Locale.US, "%.2f", entry.bayesianScore)}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = palette.warning
                            )
                            Text(
                                text = "${entry.rawAvg} raw",
                                fontSize = 10.sp,
                                color = palette.textTertiary
                            )
                        }
                    }
                }
            }
        } else {
            if (state.hallOfFame.isEmpty()) {
                item {
                    GlassCard {
                        Text("No Hall of Fame awards loaded yet.", color = palette.textSecondary)
                    }
                }
            } else {
                items(state.hallOfFame, key = { it.id }) { award ->
                    GlassCard(borderColor = palette.warning.copy(alpha = 0.5f)) {
                        val tierIcon = when (award.awardTier) {
                            "Campus Fellow" -> "👑"
                            "Distinguished Mentor" -> "🏅"
                            else -> "🌟"
                        }
                        TagChip("$tierIcon ${award.awardTier} · ${award.academicYear}", palette.warning)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = award.fullName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "${award.branch} · ${award.rollNumber} · ★ ${String.format(Locale.US, "%.2f", award.bayesianScore)}",
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                        if (!award.citation.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = award.citation, fontSize = 12.sp, color = palette.primaryLight)
                        }
                    }
                }
            }
        }

        item { SkilloraFooter() }
    }
}

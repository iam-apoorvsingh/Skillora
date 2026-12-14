package `in`.edu.iiitnr.skillora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.edu.iiitnr.skillora.data.RatingRequest
import `in`.edu.iiitnr.skillora.data.Swap
import `in`.edu.iiitnr.skillora.ui.SkilloraUiState
import `in`.edu.iiitnr.skillora.ui.components.GlassCard
import `in`.edu.iiitnr.skillora.ui.components.GradientPrimaryButton
import `in`.edu.iiitnr.skillora.ui.components.InitialsAvatar
import `in`.edu.iiitnr.skillora.ui.components.SecondaryGlassButton
import `in`.edu.iiitnr.skillora.ui.components.SkilloraFooter
import `in`.edu.iiitnr.skillora.ui.components.StatusPill
import `in`.edu.iiitnr.skillora.ui.theme.SkilloraThemeTokens

@Composable
fun SwapsScreen(
    state: SkilloraUiState,
    onFilterStatus: (String?) -> Unit,
    onUpdateStatus: (swapId: Int, status: String) -> Unit,
    onSubmitRating: (RatingRequest) -> Unit
) {
    val palette = SkilloraThemeTokens.colors
    var selectedStatus by remember { mutableStateOf("All") }
    var ratingTargetSwap by remember { mutableStateOf<Swap?>(null) }

    val currentUserId = state.user?.id ?: -1
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgPrimary)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = statusTop + 82.dp, bottom = navBottom + 104.dp)
    ) {
        item {
            Column {
                Text(
                    text = "My Swap Requests",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary
                )
                Text(
                    text = "Track all your skill exchange sessions — from request to completion.",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "All" to "All",
                        "PENDING" to "🕐 Pending",
                        "ACCEPTED" to "✅ Accepted",
                        "SCHEDULED" to "📅 Scheduled",
                        "COMPLETED" to "🏆 Completed"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = selectedStatus == key,
                            onClick = {
                                selectedStatus = key
                                onFilterStatus(if (key == "All") null else key)
                            },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }
            }
        }

        if (state.swaps.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            "No swaps in this column yet. Explore Discover to propose your first skill swap!",
                            color = palette.textSecondary
                        )
                    }
                }
            } else {
                items(state.swaps, key = { it.id }) { swap ->
                    val isRequester = swap.requesterId == currentUserId
                    val peerName = if (isRequester) swap.responderName ?: "Peer" else swap.requesterName ?: "Peer"
                    val peerRoll = if (isRequester) swap.responderRoll ?: "" else swap.requesterRoll ?: ""
                    val myOffer = if (isRequester) swap.requesterTeaches else swap.responderTeaches
                    val peerOffer = if (isRequester) swap.responderTeaches else swap.requesterTeaches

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
                                InitialsAvatar(name = peerName, size = 38.dp, fontSize = 13)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = peerName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = peerRoll,
                                        fontSize = 11.sp,
                                        color = palette.textTertiary
                                    )
                                }
                            }
                            StatusPill(swap.status)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "You teach: $myOffer",
                            fontSize = 13.sp,
                            color = palette.success,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "They teach: $peerOffer",
                            fontSize = 13.sp,
                            color = palette.primaryLight,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "📍 ${swap.locationType ?: "Central Library"}  ·  🕐 ${swap.proposedTime?.take(16)?.replace("T", " ") ?: "Flexible"}",
                            fontSize = 12.sp,
                            color = palette.textTertiary
                        )

                        if (!swap.message.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "\"${swap.message}\"",
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            when (swap.status) {
                                "PENDING" -> {
                                    if (!isRequester) {
                                        GradientPrimaryButton(
                                            text = "Accept",
                                            onClick = { onUpdateStatus(swap.id, "ACCEPTED") },
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedButton(
                                            onClick = { onUpdateStatus(swap.id, "DECLINED") },
                                            modifier = Modifier.weight(1f).height(44.dp)
                                        ) {
                                            Text("Decline", color = palette.error, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { onUpdateStatus(swap.id, "CANCELLED") },
                                            modifier = Modifier.fillMaxWidth().height(42.dp)
                                        ) {
                                            Text("Cancel Request", color = palette.error)
                                        }
                                    }
                                }
                                "ACCEPTED" -> {
                                    GradientPrimaryButton(
                                        text = "📅 Schedule Session",
                                        onClick = { onUpdateStatus(swap.id, "SCHEDULED") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                "SCHEDULED" -> {
                                    GradientPrimaryButton(
                                        text = "✅ Mark Completed",
                                        onClick = { onUpdateStatus(swap.id, "COMPLETED") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                "COMPLETED" -> {
                                    if (swap.sessionId != null && swap.ratingUnlocked == 1) {
                                        SecondaryGlassButton(
                                            text = "⭐ Rate Session",
                                            onClick = { ratingTargetSwap = swap },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else {
                                        Text(
                                            text = if (swap.ratingUnlocked == 0)
                                                "Rating locked (min 20 min session required)"
                                            else "Completed",
                                            fontSize = 11.sp,
                                            color = palette.textTertiary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

        item { SkilloraFooter() }
    }

    if (ratingTargetSwap != null) {
        val target = ratingTargetSwap!!
        val rateeId = if (target.requesterId == currentUserId) target.responderId else target.requesterId
        val peerName = if (target.requesterId == currentUserId) target.responderName ?: "Peer" else target.requesterName ?: "Peer"
        RatingDialog(
            peerName = peerName,
            onDismiss = { ratingTargetSwap = null },
            onSubmit = { stars, punc, clar, dep, feedback ->
                onSubmitRating(
                    RatingRequest(
                        sessionId = target.sessionId!!,
                        rateeId = rateeId,
                        overallStars = stars.toDouble(),
                        punctuality = punc,
                        clarity = clar,
                        depth = dep,
                        feedbackText = feedback
                    )
                )
                ratingTargetSwap = null
            }
        )
    }
}

@Composable
private fun RatingDialog(
    peerName: String,
    onDismiss: () -> Unit,
    onSubmit: (Int, Int, Int, Int, String) -> Unit
) {
    val palette = SkilloraThemeTokens.colors
    var overall by remember { mutableIntStateOf(5) }
    var punctuality by remember { mutableIntStateOf(5) }
    var clarity by remember { mutableIntStateOf(5) }
    var depth by remember { mutableIntStateOf(5) }
    var feedback by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.bgSecondary,
        title = { Text("Rate $peerName", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StarPickerRow("Overall Stars", overall) { overall = it }
                StarPickerRow("Punctuality", punctuality) { punctuality = it }
                StarPickerRow("Clarity", clarity) { clarity = it }
                StarPickerRow("Subject Depth", depth) { depth = it }
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    label = { Text("Feedback testimonial") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            GradientPrimaryButton(
                text = "Submit Review",
                onClick = { onSubmit(overall, punctuality, clarity, depth, feedback.trim()) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun StarPickerRow(label: String, value: Int, onSelect: (Int) -> Unit) {
    val palette = SkilloraThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = palette.textPrimary)
        Row {
            (1..5).forEach { n ->
                IconButton(onClick = { onSelect(n) }, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "$n stars",
                        tint = if (n <= value) palette.warning else palette.textTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

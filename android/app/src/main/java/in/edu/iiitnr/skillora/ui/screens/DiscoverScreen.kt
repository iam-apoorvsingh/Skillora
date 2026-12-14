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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.edu.iiitnr.skillora.data.*
import `in`.edu.iiitnr.skillora.ui.SkilloraUiState
import `in`.edu.iiitnr.skillora.ui.components.GlassCard
import `in`.edu.iiitnr.skillora.ui.components.GradientPrimaryButton
import `in`.edu.iiitnr.skillora.ui.components.InitialsAvatar
import `in`.edu.iiitnr.skillora.ui.components.SkilloraFooter
import `in`.edu.iiitnr.skillora.ui.components.TagChip
import `in`.edu.iiitnr.skillora.ui.theme.SkilloraThemeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    state: SkilloraUiState,
    onFilterChanged: (category: String?, type: String?, branch: String?, search: String?) -> Unit,
    onRefreshMatches: () -> Unit,
    onProposeSwap: (CreateSwapRequest) -> Unit
) {
    val palette = SkilloraThemeTokens.colors
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Browse Skills, 1=Barter Matches, 2=Mentors
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedType by remember { mutableStateOf("All") }
    var selectedBranch by remember { mutableStateOf("All") }

    var swapTargetId by remember { mutableStateOf<Int?>(null) }
    var swapTargetName by remember { mutableStateOf("") }
    var swapResponderTeaches by remember { mutableStateOf("") }
    var swapRequesterTeaches by remember { mutableStateOf("") }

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
                    text = "Skill Marketplace",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary
                )
                Text(
                    text = "Browse peer skills across IIIT-NR or find your 2-way barter match.",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Pill Tabs matching DiscoverPage.jsx
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(palette.glassBg)
                        .border(1.dp, palette.glassBorder, RoundedCornerShape(50))
                        .padding(4.dp)
                ) {
                    listOf(
                        "Browse Skills",
                        "🔄 Barter (${state.barterMatches.size})",
                        "🎓 Mentors (${state.mentorships.size})"
                    ).forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) palette.primary else Color.Transparent)
                                .clickable {
                                    selectedTab = idx
                                    if (idx > 0) onRefreshMatches()
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) palette.btnPrimaryText else palette.textSecondary
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            onFilterChanged(selectedCategory, selectedType, selectedBranch, it)
                        },
                        placeholder = { Text("Search skills, peers, or roll numbers...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = palette.primary)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Teaching", "Learning").forEach { typeOpt ->
                            FilterChip(
                                selected = selectedType == typeOpt,
                                onClick = {
                                    selectedType = typeOpt
                                    onFilterChanged(selectedCategory, typeOpt, selectedBranch, searchQuery)
                                },
                                label = { Text(typeOpt, fontSize = 12.sp) }
                            )
                        }
                        listOf("All", "Academic/Core", "Creative/Campus Life").forEach { catOpt ->
                            FilterChip(
                                selected = selectedCategory == catOpt,
                                onClick = {
                                    selectedCategory = catOpt
                                    onFilterChanged(catOpt, selectedType, selectedBranch, searchQuery)
                                },
                                label = { Text(if (catOpt == "All") "Any Category" else catOpt, fontSize = 12.sp) }
                            )
                        }
                        listOf("All", "DSAI", "CSE", "ECE").forEach { brOpt ->
                            FilterChip(
                                selected = selectedBranch == brOpt,
                                onClick = {
                                    selectedBranch = brOpt
                                    onFilterChanged(selectedCategory, selectedType, brOpt, searchQuery)
                                },
                                label = { Text(if (brOpt == "All") "All Branches" else brOpt, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }
        }

        when (selectedTab) {
                0 -> {
                    if (state.discoverSkills.isEmpty()) {
                        item {
                            GlassCard {
                                Text(
                                    "No matching skills found. Try clearing filters or add your own skills in Profile.",
                                    color = palette.textSecondary
                                )
                            }
                        }
                    } else {
                        items(state.discoverSkills, key = { it.id }) { skill ->
                            GlassCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    InitialsAvatar(name = skill.fullName ?: "Peer", size = 44.dp, fontSize = 14)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = skill.skillName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = "${skill.fullName ?: "Peer"} · ${skill.branch ?: ""} · ${skill.academicYear ?: ""}",
                                            fontSize = 12.sp,
                                            color = palette.textSecondary
                                        )
                                    }
                                    if ((skill.avgRating ?: 0.0) > 0) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = palette.warning, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                String.format(Locale.US, "%.1f", skill.avgRating),
                                                fontWeight = FontWeight.Bold,
                                                color = palette.warning,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (skill.isTeaching == 1) TagChip("✦ Teaches", palette.success)
                                    if (skill.isLearning == 1) TagChip("⟳ Wants", palette.primary)
                                    TagChip(skill.proficiency, palette.secondary)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                GradientPrimaryButton(
                                    text = "⇄ Propose Swap",
                                    onClick = {
                                        val myTeaching = state.mySkills.firstOrNull { it.isTeaching == 1 }?.skillName
                                            ?: "Peer Mentorship"
                                        swapTargetId = skill.userId
                                        swapTargetName = skill.fullName ?: "Student"
                                        swapResponderTeaches = if (skill.isTeaching == 1) skill.skillName else "Mutual Study"
                                        swapRequesterTeaches = if (skill.isLearning == 1) skill.skillName else myTeaching
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                1 -> {
                    if (state.barterMatches.isEmpty()) {
                        item {
                            GlassCard {
                                Text(
                                    "No direct 2-way barter matches yet. Add both skills you can teach AND want to learn in Profile!",
                                    color = palette.textSecondary
                                )
                            }
                        }
                    } else {
                        items(state.barterMatches, key = { it.matchUserId }) { match ->
                            GlassCard(borderColor = palette.success.copy(alpha = 0.5f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    InitialsAvatar(name = match.matchUserName, size = 46.dp, fontSize = 15)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = match.matchUserName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = "${match.matchRollNumber} · ${match.matchBranch} · ${match.matchYear}",
                                            fontSize = 11.sp,
                                            color = palette.textSecondary
                                        )
                                    }
                                    TagChip("🔄 Match", palette.success)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "✦ You teach: ${match.iTeachThem}",
                                    color = palette.success,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "⟳ They teach: ${match.theyTeachMe}",
                                    color = palette.primary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (!match.matchBio.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "\"${match.matchBio}\"",
                                        fontSize = 12.sp,
                                        color = palette.textTertiary
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                GradientPrimaryButton(
                                    text = "⇄ Propose Barter",
                                    onClick = {
                                        swapTargetId = match.matchUserId
                                        swapTargetName = match.matchUserName
                                        swapRequesterTeaches = match.iTeachThem?.split(",")?.firstOrNull()?.trim() ?: ""
                                        swapResponderTeaches = match.theyTeachMe?.split(",")?.firstOrNull()?.trim() ?: ""
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                2 -> {
                    if (state.mentorships.isEmpty()) {
                        item {
                            GlassCard {
                                Text(
                                    "No senior mentorship opportunities found for your current learning list.",
                                    color = palette.textSecondary
                                )
                            }
                        }
                    } else {
                        items(state.mentorships, key = { it.mentorId }) { mentor ->
                            GlassCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    InitialsAvatar(name = mentor.mentorName, size = 46.dp, fontSize = 15)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mentor.mentorName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = "${mentor.mentorBranch} · ${mentor.mentorYear} · ${mentor.sessionCount} sessions",
                                            fontSize = 11.sp,
                                            color = palette.textSecondary
                                        )
                                    }
                                    TagChip("🎓 Mentor", palette.primary)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Teaches: ${mentor.mentorTeaches}",
                                    color = palette.primaryLight,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                GradientPrimaryButton(
                                    text = "Request Mentorship →",
                                    onClick = {
                                        val mySkill = state.mySkills.firstOrNull { it.isTeaching == 1 }?.skillName
                                            ?: "Peer Mentorship Credit"
                                        swapTargetId = mentor.mentorId
                                        swapTargetName = mentor.mentorName
                                        swapResponderTeaches = mentor.mentorTeaches?.split(",")?.firstOrNull()?.trim() ?: ""
                                        swapRequesterTeaches = mySkill
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

        item { SkilloraFooter() }
    }

    if (swapTargetId != null) {
        ProposeSwapDialog(
            peerName = swapTargetName,
            initialReqTeaches = swapRequesterTeaches,
            initialResTeaches = swapResponderTeaches,
            onDismiss = { swapTargetId = null },
            onSubmit = { reqTeaches, resTeaches, isoTime, location, meetLink, msg ->
                onProposeSwap(
                    CreateSwapRequest(
                        responderId = swapTargetId!!,
                        requesterTeaches = reqTeaches,
                        responderTeaches = resTeaches,
                        proposedTime = isoTime,
                        locationType = location,
                        meetLink = meetLink.takeIf { it.isNotBlank() },
                        message = msg
                    )
                )
                swapTargetId = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProposeSwapDialog(
    peerName: String,
    initialReqTeaches: String,
    initialResTeaches: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, String) -> Unit
) {
    val palette = SkilloraThemeTokens.colors
    var reqTeaches by remember { mutableStateOf(initialReqTeaches) }
    var resTeaches by remember { mutableStateOf(initialResTeaches) }
    var location by remember { mutableStateOf("Central Library") }
    var locationExpanded by remember { mutableStateOf(false) }
    var hoursAhead by remember { mutableIntStateOf(3) }
    var meetLink by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Hey! Would love to swap skills.") }

    val isoFormatter = remember {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.bgSecondary,
        title = { Text("Propose Swap with $peerName", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = reqTeaches,
                    onValueChange = { reqTeaches = it },
                    label = { Text("You will teach") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = resTeaches,
                    onValueChange = { resTeaches = it },
                    label = { Text("They will teach you") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = locationExpanded,
                    onExpandedChange = { locationExpanded = !locationExpanded }
                ) {
                    OutlinedTextField(
                        value = location,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Campus Meetup Location") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(locationExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = locationExpanded,
                        onDismissRequest = { locationExpanded = false }
                    ) {
                        SkilloraConstants.CAMPUS_LOCATIONS.forEach { loc ->
                            DropdownMenuItem(text = { Text(loc) }, onClick = { location = loc; locationExpanded = false })
                        }
                    }
                }
                if (location == "Online") {
                    OutlinedTextField(
                        value = meetLink,
                        onValueChange = { meetLink = it },
                        label = { Text("Google Meet / Discord Link") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text("Proposed Time:", fontSize = 12.sp, color = palette.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(2 to "+2h", 5 to "+5h", 24 to "Tomorrow").forEach { (h, lbl) ->
                        FilterChip(
                            selected = hoursAhead == h,
                            onClick = { hoursAhead = h },
                            label = { Text(lbl, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            GradientPrimaryButton(
                text = "Send Proposal",
                onClick = {
                    val proposedIso = isoFormatter.format(Date(System.currentTimeMillis() + hoursAhead * 3600_000L))
                    if (reqTeaches.isNotBlank() && resTeaches.isNotBlank()) {
                        onSubmit(reqTeaches.trim(), resTeaches.trim(), proposedIso, location, meetLink, message)
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.textSecondary)
            }
        }
    )
}

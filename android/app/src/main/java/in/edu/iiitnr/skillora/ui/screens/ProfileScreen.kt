package `in`.edu.iiitnr.skillora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.edu.iiitnr.skillora.data.AddSkillRequest
import `in`.edu.iiitnr.skillora.data.SkilloraConstants
import `in`.edu.iiitnr.skillora.ui.SkilloraUiState
import `in`.edu.iiitnr.skillora.ui.components.GlassCard
import `in`.edu.iiitnr.skillora.ui.components.GradientPrimaryButton
import `in`.edu.iiitnr.skillora.ui.components.InitialsAvatar
import `in`.edu.iiitnr.skillora.ui.components.SkilloraFooter
import `in`.edu.iiitnr.skillora.ui.components.TagChip
import `in`.edu.iiitnr.skillora.ui.theme.SkilloraThemeTokens
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: SkilloraUiState,
    onAddSkill: (AddSkillRequest) -> Unit,
    onDeleteSkill: (Int) -> Unit,
    onOpenServerSelector: () -> Unit,
    onLogout: () -> Unit
) {
    val palette = SkilloraThemeTokens.colors
    var showAddSkillDialog by remember { mutableStateOf(false) }
    val user = state.user ?: return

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
        // Centered Profile Card matching ProfilePage.jsx
        item {
            GlassCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    InitialsAvatar(name = user.fullName, size = 86.dp, fontSize = 28)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = user.fullName,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 21.sp,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "${user.rollNumber} · ${user.email}",
                        fontSize = 12.sp,
                        color = palette.textTertiary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TagChip(user.branch, palette.primary)
                        TagChip(user.academicYear, palette.secondary)
                        TagChip(user.hostel ?: "Campus", palette.success)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2x2 Stats Grid matching ProfilePage.jsx
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatBox("★ ${String.format(Locale.US, "%.2f", state.myRatingStats.bayesianScore)}", "Fair Rating Score", Modifier.weight(1f))
                            StatBox("★ ${String.format(Locale.US, "%.2f", state.myRatingStats.rawAvg)}", "Raw Average", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatBox(state.myRatingStats.totalReviews.toString(), "Peer Reviews", Modifier.weight(1f))
                            StatBox(state.mySkills.size.toString(), "Skills Listed", Modifier.weight(1f))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Sub-criteria rows
                    listOf(
                        Triple("⏰ Punctuality", state.myRatingStats.subCriteria.punctuality, palette.warning),
                        Triple("💬 Clarity", state.myRatingStats.subCriteria.clarity, palette.warning),
                        Triple("📖 Depth", state.myRatingStats.subCriteria.depth, palette.warning)
                    ).forEach { (label, score, col) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, fontSize = 13.sp, color = palette.textSecondary)
                            Text("★ $score", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = col)
                        }
                    }
                }
            }
        }

        // My Skills Header + Add Skill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "My Skills (${state.mySkills.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = palette.textPrimary
                )
                GradientPrimaryButton(
                    text = "+ Add Skill",
                    onClick = { showAddSkillDialog = true }
                )
            }
        }

        if (state.mySkills.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        "You haven't added any skills yet! Add at least one skill so peers can discover you on Skillora.",
                        color = palette.warning,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(state.mySkills, key = { it.id }) { skill ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = skill.skillName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (skill.isTeaching == 1) TagChip("Teaching", palette.success)
                                if (skill.isLearning == 1) TagChip("Learning", palette.primary)
                                TagChip(skill.proficiency, palette.secondary)
                            }
                        }
                        IconButton(onClick = { onDeleteSkill(skill.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete skill", tint = palette.error)
                        }
                    }
                }
            }
        }

        // Peer Reviews
        if (state.myRatings.isNotEmpty()) {
            item {
                Text(
                    "Peer Reviews (${state.myRatings.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = palette.textPrimary
                )
            }
            items(state.myRatings, key = { it.id }) { rev ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(rev.raterName ?: "Student", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = palette.warning, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(rev.overallStars.toString(), color = palette.warning, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (!rev.feedbackText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(rev.feedbackText, fontSize = 12.sp, color = palette.textSecondary)
                    }
                }
            }
        }

        // Server & Logout Card
        item {
            GlassCard {
                Text("Server Connection", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.textPrimary)
                Text(state.serverUrl, fontSize = 11.sp, color = palette.textSecondary)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onOpenServerSelector,
                        border = BorderStroke(1.dp, palette.glassBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Switch Local/Cloud", fontSize = 12.sp, color = palette.primary)
                    }
                    OutlinedButton(
                        onClick = onLogout,
                        border = BorderStroke(1.dp, palette.error.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(0.75f)
                    ) {
                        Text("Log Out", fontSize = 12.sp, color = palette.error, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { SkilloraFooter() }
    }

    if (showAddSkillDialog) {
        AddSkillDialog(
            onDismiss = { showAddSkillDialog = false },
            onAdd = { req ->
                onAddSkill(req)
                showAddSkillDialog = false
            }
        )
    }
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    val palette = SkilloraThemeTokens.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.bgTertiary)
            .border(1.dp, palette.borderSubtle, RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = palette.primaryLight)
        Text(label, fontSize = 11.sp, color = palette.textTertiary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSkillDialog(
    onDismiss: () -> Unit,
    onAdd: (AddSkillRequest) -> Unit
) {
    val palette = SkilloraThemeTokens.colors
    var skillName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Academic/Core") }
    var proficiency by remember { mutableStateOf("Intermediate") }
    var isTeaching by remember { mutableStateOf(true) }
    var isLearning by remember { mutableStateOf(false) }

    var catExpanded by remember { mutableStateOf(false) }
    var profExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.bgSecondary,
        title = { Text("Add a Skill", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = skillName,
                    onValueChange = { skillName = it },
                    label = { Text("Skill Name (e.g. Machine Learning)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        SkilloraConstants.SKILL_CATEGORIES.forEach { c ->
                            DropdownMenuItem(text = { Text(c) }, onClick = { category = c; catExpanded = false })
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = profExpanded, onExpandedChange = { profExpanded = !profExpanded }) {
                    OutlinedTextField(
                        value = proficiency,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Proficiency") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(profExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = profExpanded, onDismissRequest = { profExpanded = false }) {
                        SkilloraConstants.PROFICIENCIES.forEach { p ->
                            DropdownMenuItem(text = { Text(p) }, onClick = { proficiency = p; profExpanded = false })
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChip(selected = isTeaching, onClick = { isTeaching = !isTeaching }, label = { Text("I Can Teach") })
                    FilterChip(selected = isLearning, onClick = { isLearning = !isLearning }, label = { Text("Want to Learn") })
                }
            }
        },
        confirmButton = {
            GradientPrimaryButton(
                text = "Save Skill",
                onClick = {
                    if (skillName.isNotBlank() && (isTeaching || isLearning)) {
                        onAdd(
                            AddSkillRequest(
                                skillName = skillName.trim(),
                                category = category,
                                proficiency = proficiency,
                                isTeaching = isTeaching,
                                isLearning = isLearning
                            )
                        )
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

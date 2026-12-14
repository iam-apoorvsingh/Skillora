package `in`.edu.iiitnr.skillora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.edu.iiitnr.skillora.data.RegisterRequest
import `in`.edu.iiitnr.skillora.data.SkilloraConstants
import `in`.edu.iiitnr.skillora.ui.components.GlassCard
import `in`.edu.iiitnr.skillora.ui.components.GradientPrimaryButton
import `in`.edu.iiitnr.skillora.ui.components.SkilloraBrand
import `in`.edu.iiitnr.skillora.ui.theme.SkilloraThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    initialRegister: Boolean = false,
    isLoading: Boolean,
    errorMessage: String?,
    onBackToHome: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (RegisterRequest) -> Unit
) {
    val palette = SkilloraThemeTokens.colors

    var isRegisterMode by remember(initialRegister) { mutableStateOf(initialRegister) }
    var email by remember { mutableStateOf("apoorv26102@iiitnr.edu.in") }
    var password by remember { mutableStateOf("Password@123") }
    var showPassword by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var rollNumber by remember { mutableStateOf("") }
    var branch by remember { mutableStateOf("DSAI") }
    var academicYear by remember { mutableStateOf("B.Tech 1st Year") }
    var batch by remember { mutableStateOf("2026") }
    var hostel by remember { mutableStateOf("Ramanujan") }
    var bio by remember { mutableStateOf("") }

    var branchExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }
    var hostelExpanded by remember { mutableStateOf(false) }

    val domainValid = remember(email) {
        email.trim().matches(Regex("^[a-zA-Z0-9._%+\\-]+@iiitnr\\.edu\\.in$"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgPrimary)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackToHome) {
                Text("← Back to Home", color = palette.primary, fontWeight = FontWeight.SemiBold)
            }
            SkilloraBrand(onClick = onBackToHome)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Brand Summary Banner (mirrors left panel of AuthPage.jsx)
        GlassCard {
            Text(
                text = if (isRegisterMode) "Join DSPM IIIT-NR's Peer Network" else "Welcome Back to Skillora",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "100% free reciprocal skill exchange exclusively for @iiitnr.edu.in students.",
                fontSize = 12.sp,
                color = palette.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard {
            // Mode Switcher Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(palette.bgTertiary)
                    .padding(4.dp)
            ) {
                listOf(false to "Log In", true to "Register").forEach { (mode, label) ->
                    val active = isRegisterMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(if (active) palette.primary else Color.Transparent)
                            .clickable { isRegisterMode = mode }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontWeight = FontWeight.Bold,
                            color = if (active) palette.btnPrimaryText else palette.textSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.error.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, palette.error.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "✕ $errorMessage",
                        color = palette.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("IIIT-NR Email (@iiitnr.edu.in)") },
                supportingText = {
                    if (email.isNotBlank()) {
                        Text(
                            text = if (domainValid) "✓ Valid @iiitnr.edu.in email" else "Must end with @iiitnr.edu.in",
                            color = if (domainValid) palette.success else palette.warning,
                            fontSize = 11.sp
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle password",
                            tint = palette.textSecondary
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (isRegisterMode) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = rollNumber,
                    onValueChange = { roll ->
                        rollNumber = roll
                        val match = Regex("^(\\d{2})(100|101|102)(\\d{4})$").find(roll.trim())
                        if (match != null) {
                            val (yr, code, _) = match.destructured
                            branch = when (code) {
                                "100" -> "CSE"
                                "101" -> "ECE"
                                "102" -> "DSAI"
                                else -> branch
                            }
                            when (yr) {
                                "26" -> { academicYear = "B.Tech 1st Year"; batch = "2026" }
                                "25" -> { academicYear = "B.Tech 2nd Year"; batch = "2025" }
                                "24" -> { academicYear = "B.Tech 3rd Year"; batch = "2024" }
                                "23" -> { academicYear = "B.Tech 4th Year"; batch = "2023" }
                                else -> { batch = "20$yr" }
                            }
                        }
                    },
                    label = { Text("9-Digit Roll No (e.g. 261020416)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = branchExpanded,
                        onExpandedChange = { branchExpanded = !branchExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = branch,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Branch") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = branchExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = branchExpanded, onDismissRequest = { branchExpanded = false }) {
                            SkilloraConstants.BRANCHES.forEach { b ->
                                DropdownMenuItem(text = { Text(b) }, onClick = { branch = b; branchExpanded = false })
                            }
                        }
                    }
                    OutlinedTextField(
                        value = batch,
                        onValueChange = { batch = it },
                        label = { Text("Batch") },
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(expanded = yearExpanded, onExpandedChange = { yearExpanded = !yearExpanded }) {
                    OutlinedTextField(
                        value = academicYear,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Academic Year") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = yearExpanded, onDismissRequest = { yearExpanded = false }) {
                        SkilloraConstants.ACADEMIC_YEARS.forEach { yr ->
                            DropdownMenuItem(text = { Text(yr) }, onClick = { academicYear = yr; yearExpanded = false })
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(expanded = hostelExpanded, onExpandedChange = { hostelExpanded = !hostelExpanded }) {
                    OutlinedTextField(
                        value = hostel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Hostel") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = hostelExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = hostelExpanded, onDismissRequest = { hostelExpanded = false }) {
                        SkilloraConstants.HOSTELS.forEach { h ->
                            DropdownMenuItem(text = { Text(h) }, onClick = { hostel = h; hostelExpanded = false })
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio (optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            GradientPrimaryButton(
                text = if (isLoading) "Please wait..." else if (isRegisterMode) "Create Free Account →" else "Sign In →",
                enabled = !isLoading,
                onClick = {
                    if (isRegisterMode) {
                        onRegister(
                            RegisterRequest(
                                email = email.trim(),
                                password = password,
                                fullName = fullName.trim(),
                                rollNumber = rollNumber.trim(),
                                branch = branch,
                                academicYear = academicYear,
                                batch = batch.trim(),
                                hostel = hostel,
                                bio = bio.trim()
                            )
                        )
                    } else {
                        onLogin(email, password)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (!isRegisterMode) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Quick Demo Accounts (Password@123):",
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Apoorv" to "apoorv26102@iiitnr.edu.in",
                        "Sufal" to "sufal@iiitnr.edu.in",
                        "Arjun" to "arjun.sharma@iiitnr.edu.in"
                    ).forEach { (name, demoEmail) ->
                        OutlinedButton(
                            onClick = {
                                email = demoEmail
                                password = "Password@123"
                            },
                            border = BorderStroke(1.dp, palette.glassBorder),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(name, fontSize = 11.sp, color = palette.primary)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(30.dp))
    }
}

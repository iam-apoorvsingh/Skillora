package `in`.edu.iiitnr.skillora.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeChild
import `in`.edu.iiitnr.skillora.data.LiveNotification
import `in`.edu.iiitnr.skillora.data.ServerPreset
import `in`.edu.iiitnr.skillora.ui.theme.SkilloraThemeTokens

/**
 * Official Skillora Geometric Intersecting Circles Logo (from SkilloraLogo.jsx)
 * Left Circle: #2962FF | Right Circle: #00C49F | Center Synergy Circle: #FFFFFF
 */
@Composable
fun SkilloraLogoMark(width: Dp = 38.dp) {
    val height = width * (28f / 44f)
    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val scaleX = size.width / 44f
        val scaleY = size.height / 28f
        val rOuter = 14f * minOf(scaleX, scaleY)
        val rInner = 6f * minOf(scaleX, scaleY)

        drawCircle(
            color = Color(0xFF2962FF),
            radius = rOuter,
            center = Offset(14f * scaleX, 14f * scaleY)
        )
        drawCircle(
            color = Color(0xFF00C49F),
            radius = rOuter,
            center = Offset(30f * scaleX, 14f * scaleY)
        )
        drawCircle(
            color = Color.White,
            radius = rInner,
            center = Offset(22f * scaleX, 14f * scaleY)
        )
    }
}

@Composable
fun SkilloraBrand(onClick: () -> Unit) {
    val palette = SkilloraThemeTokens.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { onClick() }
    ) {
        SkilloraLogoMark(width = 36.dp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Skillora",
            style = TextStyle(
                brush = Brush.linearGradient(palette.logoTextColors),
                fontWeight = FontWeight.Black,
                fontSize = 21.sp,
                letterSpacing = (-0.3).sp
            )
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = SkilloraThemeTokens.colors
    val cardBorder = borderColor ?: palette.glassBorder
    val baseModifier = modifier
        .fillMaxWidth()
        .shadow(
            elevation = if (palette.isDark) 10.dp else 8.dp,
            shape = RoundedCornerShape(18.dp),
            ambientColor = if (palette.isDark) Color.Black else Color(0x1F192341),
            spotColor = if (palette.isDark) Color.Black else Color(0x1F192341)
        )
        .clip(RoundedCornerShape(18.dp))
        .background(palette.glassBg)
        .border(1.dp, cardBorder, RoundedCornerShape(18.dp))

    val clickableModifier = if (onClick != null) baseModifier.clickable { onClick() } else baseModifier

    Column(
        modifier = clickableModifier.padding(16.dp),
        content = content
    )
}

@Composable
fun GradientPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = SkilloraThemeTokens.colors
    val brush = Brush.linearGradient(listOf(palette.btnGradientStart, palette.btnGradientEnd))
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .background(if (enabled) brush else Brush.linearGradient(listOf(palette.textTertiary, palette.textTertiary)))
            .border(1.dp, Color.White.copy(alpha = if (palette.isDark) 0.25f else 0.6f), RoundedCornerShape(50))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = palette.btnPrimaryText,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SecondaryGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SkilloraThemeTokens.colors
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .background(palette.btnSecondaryBg)
            .border(1.dp, palette.btnSecondaryBorder, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = palette.btnSecondaryText,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun InitialsAvatar(
    name: String,
    size: Dp = 44.dp,
    fontSize: Int = 15
) {
    val palette = SkilloraThemeTokens.colors
    val initials = name.trim().split(" ")
        .filter { it.isNotBlank() }
        .map { it.first().uppercaseChar() }
        .joinToString("")
        .take(2)
        .ifBlank { "?" }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(palette.avatarGradient))
            .border(2.dp, palette.primary.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize.sp
        )
    }
}

@Composable
fun StatusPill(status: String) {
    val palette = SkilloraThemeTokens.colors
    val (bg, fg) = when (status.uppercase()) {
        "PENDING" -> palette.warning.copy(alpha = 0.16f) to palette.warning
        "ACCEPTED" -> palette.success.copy(alpha = 0.16f) to palette.success
        "SCHEDULED" -> palette.primary.copy(alpha = 0.16f) to palette.primary
        "COMPLETED" -> palette.secondary.copy(alpha = 0.2f) to palette.primaryLight
        "DECLINED", "CANCELLED" -> palette.error.copy(alpha = 0.16f) to palette.error
        else -> palette.primary.copy(alpha = 0.15f) to palette.primary
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.uppercase(),
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TagChip(text: String, color: Color? = null) {
    val palette = SkilloraThemeTokens.colors
    val c = color ?: palette.primary
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(c.copy(alpha = 0.13f))
            .border(1.dp, c.copy(alpha = 0.3f), RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = c,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Top Bar mirroring client/src/components/Navbar/Navbar.jsx
 * Left: Unencapsulated SkilloraLogo + gradient wordmark
 * Right: Theme Toggle (☀️ / 🌙) + Bell + User Initials Pill (or Log In)
 */
@Composable
fun SkilloraTopBar(
    hazeState: HazeState,
    userName: String?,
    isAuthenticated: Boolean,
    isDark: Boolean,
    serverUrl: String,
    isSocketConnected: Boolean,
    unreadCount: Int,
    onLogoClick: () -> Unit,
    onToggleTheme: () -> Unit,
    onServerClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileOrLoginClick: () -> Unit
) {
    val palette = SkilloraThemeTokens.colors
    val isCloud = serverUrl.contains("onrender.com")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = Color.Black.copy(alpha = 0.35f)
                )
                .clip(RoundedCornerShape(50))
                .hazeChild(
                    state = hazeState,
                    shape = RoundedCornerShape(50),
                    style = HazeStyle(
                        tint = palette.glassBg.copy(alpha = if (palette.isDark) 0.55f else 0.65f),
                        blurRadius = 24.dp,
                        noiseFactor = 0.06f
                    )
                )
                .border(1.2.dp, palette.glassBorder, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SkilloraBrand(onClick = onLogoClick)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Server Mode Mini Pill (LOCAL / CLOUD)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.bgTertiary,
                    border = BorderStroke(1.dp, palette.glassBorder),
                    modifier = Modifier.clickable { onServerClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isCloud) Icons.Default.Cloud else Icons.Default.Storage,
                            contentDescription = "Server mode",
                            tint = if (isCloud) palette.primary else palette.warning,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isCloud) "CLOUD" else "LOCAL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                }

                // ☀️ / 🌙 Theme Toggle Pill (like Navbar.jsx)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.bgTertiary,
                    border = BorderStroke(1.dp, palette.glassBorder),
                    modifier = Modifier.clickable { onToggleTheme() }
                ) {
                    Text(
                        text = if (isDark) "🌙" else "☀️",
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                if (isAuthenticated && userName != null) {
                    // Notification Bell with live WebSocket dot
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(palette.bgTertiary)
                            .border(1.dp, palette.glassBorder, CircleShape)
                            .clickable { onNotificationsClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(containerColor = palette.error) {
                                        Text(unreadCount.toString(), color = Color.White, fontSize = 9.sp)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        // Live socket indicator dot
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isSocketConnected) palette.success else palette.warning)
                        )
                    }

                    // Profile Avatar
                    Box(modifier = Modifier.clickable { onProfileOrLoginClick() }) {
                        InitialsAvatar(name = userName, size = 34.dp, fontSize = 12)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Brush.linearGradient(listOf(palette.btnGradientStart, palette.btnGradientEnd)))
                            .clickable { onProfileOrLoginClick() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "Log In",
                            color = palette.btnPrimaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

enum class CapsuleDestination(val label: String, val icon: ImageVector) {
    DISCOVER("Discover", Icons.Default.Explore),
    SWAPS("My Swaps", Icons.Default.SwapHoriz),
    LEADERBOARD("Leaderboard", Icons.Default.EmojiEvents)
}

/**
 * Floating Liquid Glass Bottom Capsule (matching navbar__nav-capsule in navbar.css)
 */
@Composable
fun FloatingLiquidCapsule(
    hazeState: HazeState,
    activeRoute: String,
    onSelect: (CapsuleDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SkilloraThemeTokens.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = Color.Black.copy(alpha = 0.4f)
                )
                .clip(RoundedCornerShape(50))
                .hazeChild(
                    state = hazeState,
                    shape = RoundedCornerShape(50),
                    style = HazeStyle(
                        tint = palette.glassBg.copy(alpha = if (palette.isDark) 0.55f else 0.65f),
                        blurRadius = 24.dp,
                        noiseFactor = 0.06f
                    )
                )
                .border(1.2.dp, palette.glassBorder, RoundedCornerShape(50))
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CapsuleDestination.entries.forEach { dest ->
                val isSelected = activeRoute == dest.name
                val pillModifier = if (isSelected) {
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Brush.linearGradient(listOf(palette.btnGradientStart, palette.btnGradientEnd)))
                } else {
                    Modifier.clip(RoundedCornerShape(50))
                }
                Row(
                    modifier = pillModifier
                        .clickable { onSelect(dest) }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = dest.icon,
                        contentDescription = dest.label,
                        tint = if (isSelected) palette.btnPrimaryText else palette.textSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = dest.label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) palette.btnPrimaryText else palette.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun ServerSelectorDialog(
    currentUrl: String,
    onDismiss: () -> Unit,
    onSaveUrl: (String) -> Unit
) {
    val palette = SkilloraThemeTokens.colors
    var selectedUrl by remember { mutableStateOf(currentUrl) }
    var customUrl by remember { mutableStateOf(currentUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.bgSecondary,
        title = {
            Text(
                "Backend Server Target",
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Switch effortlessly between your local PC backend and Render Cloud:",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
                ServerPreset.entries.forEach { preset ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedUrl = preset.baseUrl
                                customUrl = preset.baseUrl
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedUrl.equals(preset.baseUrl, ignoreCase = true),
                            onClick = {
                                selectedUrl = preset.baseUrl
                                customUrl = preset.baseUrl
                            }
                        )
                        Column {
                            Text(
                                preset.label,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = palette.textPrimary
                            )
                            Text(
                                preset.subtitle,
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = customUrl,
                    onValueChange = {
                        customUrl = it
                        selectedUrl = it
                    },
                    label = { Text("Custom / LAN IP URL") },
                    placeholder = { Text("http://192.168.1.5:5000") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            GradientPrimaryButton(
                text = "Apply",
                onClick = { if (customUrl.isNotBlank()) onSaveUrl(customUrl.trim()) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.textSecondary)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<LiveNotification>,
    onDismiss: () -> Unit,
    onClearAll: () -> Unit
) {
    val palette = SkilloraThemeTokens.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.bgSecondary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Real-Time Socket Alerts",
                    style = MaterialTheme.typography.headlineMedium
                )
                if (notifications.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text("Clear All", color = palette.primary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (notifications.isEmpty()) {
                Text(
                    "No notifications yet. Incoming swap requests and status changes appear here live via Socket.IO.",
                    color = palette.textSecondary,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(notifications) { item ->
                        GlassCard {
                            Text(
                                item.title,
                                fontWeight = FontWeight.Bold,
                                color = palette.primary,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                item.message,
                                color = palette.textPrimary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(top = 12.dp),
                color = palette.borderSubtle
            )
        }
    }
}

private data class TeamCreditMember(
    val name: String,
    val role: String,
    val initials: String,
    val email: String? = null,
    val isLead: Boolean = false
)

private val SKILLORA_TEAM_CREDITS = listOf(
    TeamCreditMember(
        name = "Apoorv",
        role = "Team Lead · Full-Stack Integration, WebSockets & Network Architecture",
        initials = "AP",
        email = "apoorv26102@iiitnr.edu.in",
        isLead = true
    ),
    TeamCreditMember(
        name = "Ayanna Jain",
        role = "Frontend UI/UX · CSS Design System & Theming Engine",
        initials = "AJ"
    ),
    TeamCreditMember(
        name = "Chesta Kamle",
        role = "Frontend Engineering · React 18, Vite SPA & Client State",
        initials = "CK"
    ),
    TeamCreditMember(
        name = "Sufal Singh Thakur",
        role = "Backend Architecture · Node.js Runtime & Express REST APIs",
        initials = "ST"
    ),
    TeamCreditMember(
        name = "Parth Sharma",
        role = "Database Architecture · SQLite Persistence, Security & Barter Algorithms",
        initials = "PS"
    )
)

/**
 * Campus Project Footer matching client/src/components/Footer/Footer.jsx
 */
@Composable
fun SkilloraFooter(modifier: Modifier = Modifier) {
    val palette = SkilloraThemeTokens.colors
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HorizontalDivider(color = palette.glassBorder)

        // 1. 5-Member Team Credits Showcase
        GlassCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.bgTertiary)
                        .border(1.dp, palette.glassBorder, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "👥 B.Tech 1st Year (DSAI) · DSPM IIIT Naya Raipur",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Crafted by the Skillora Team (5 Students)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Developed as an academic collaborative project to make peer knowledge exchange free, transparent, and accessible across the campus.",
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SKILLORA_TEAM_CREDITS.forEach { member ->
                    val cardBg = if (member.isLead) {
                        palette.primary.copy(alpha = 0.08f)
                    } else {
                        palette.bgTertiary.copy(alpha = if (palette.isDark) 0.55f else 0.75f)
                    }
                    val cardBorder = if (member.isLead) {
                        palette.primary.copy(alpha = 0.4f)
                    } else {
                        palette.borderSubtle
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(cardBg)
                            .border(1.dp, cardBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(palette.avatarGradient)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = member.initials,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = member.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = palette.textPrimary
                                )
                                if (member.isLead) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(palette.primary.copy(alpha = 0.18f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Lead",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.primary
                                        )
                                    }
                                }
                            }
                            Text(
                                text = member.role,
                                fontSize = 11.5.sp,
                                color = palette.textSecondary,
                                lineHeight = 16.sp
                            )
                            if (member.email != null) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "✉️ ${member.email}",
                                    fontSize = 11.sp,
                                    color = palette.primaryLight,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.clickable {
                                        runCatching {
                                            context.startActivity(
                                                Intent(
                                                    Intent.ACTION_SENDTO,
                                                    Uri.parse("mailto:${member.email}")
                                                )
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Campus Hubs & Contact Info
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SkilloraLogoMark(width = 28.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Skillora",
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp,
                    color = palette.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "A student-powered reciprocal learning network where students teach skills they know and learn skills they need — completely free.",
                fontSize = 12.sp,
                color = palette.textSecondary,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TagChip("✨ 100% Free", palette.success)
                TagChip("⇄ Skill Barter", palette.primary)
                TagChip("🎓 Campus Peers", palette.secondary)
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = palette.borderSubtle)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Campus Meetup Hubs",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "📚 Central Library · 🎭 New Amphi Theatre & SAC · ☕ Canteen · 🏢 Raman, Shabri, Bose, Bhabha & Ramanujan Common Rooms · 🌐 Google Meet / Discord",
                fontSize = 11.5.sp,
                color = palette.textSecondary,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Campus Location",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Dr. SPM IIIT Naya Raipur, Plot No. 7, Sector 24, Atal Nagar, Chhattisgarh — 493661",
                fontSize = 11.5.sp,
                color = palette.textSecondary
            )
        }

        // 3. Academic Project Disclaimer & Copyright
        GlassCard {
            Text(
                text = "ℹ️ Academic Project Disclaimer: Skillora is an independent student academic project developed by a team of 5 B.Tech students. It is designed solely for campus peer-to-peer knowledge sharing and is not an official administrative service of DSPM IIIT Naya Raipur.",
                fontSize = 11.sp,
                color = palette.textSecondary,
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "© 2026 Skillora Team · Built with 💙 by Apoorv, Parth, Ayanna, Chesta & Sufal (IIIT-NR)",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.primaryLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

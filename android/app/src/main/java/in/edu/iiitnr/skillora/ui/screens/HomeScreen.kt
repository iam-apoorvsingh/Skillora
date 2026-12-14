package `in`.edu.iiitnr.skillora.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.edu.iiitnr.skillora.ui.components.GlassCard
import `in`.edu.iiitnr.skillora.ui.components.GradientPrimaryButton
import `in`.edu.iiitnr.skillora.ui.components.SecondaryGlassButton
import `in`.edu.iiitnr.skillora.ui.components.SkilloraFooter
import `in`.edu.iiitnr.skillora.ui.theme.SkilloraThemeTokens

private data class HomeFeature(val icon: String, val title: String, val desc: String)
private data class HowStep(val n: String, val title: String, val desc: String)

private val HOME_FEATURES = listOf(
    HomeFeature("⇄", "Skill Barter Engine", "Automatically matches students with complementary skills. No credits, no money — pure knowledge exchange."),
    HomeFeature("🎓", "Senior Mentorship", "M.Tech and Ph.D. scholars mentor juniors in exchange for peer reputation and Hall of Fame recognition."),
    HomeFeature("📍", "Campus Location Tagger", "Tag sessions at Central Library, New Amphi Theatre, Canteen, or hostel common room. Or meet online."),
    HomeFeature("🛡️", "Fair & Cheat-Proof Ratings", "Ratings cannot be gamed. One lucky 5-star review won't jump anyone to #1, and repeated fake reviews between friends are automatically discounted.")
)

private val HOW_STEPS = listOf(
    HowStep("1", "List Your Skills", "Add what you can teach and what you want to learn — Academic or Creative."),
    HowStep("2", "Find Your Match", "Skillora's engine finds students with complementary skill pairs automatically."),
    HowStep("3", "Schedule a Session", "Agree on a campus location or online link, confirm the time, and book it."),
    HowStep("4", "Rate & Earn Recognition", "Rate each other after the session. Accumulate hours and earn badges & institute awards.")
)

@Composable
fun HomeScreen(
    isAuthenticated: Boolean,
    onPrimaryCta: () -> Unit,
    onSecondaryCta: () -> Unit,
    onRegisterClick: () -> Unit
) {
    val palette = SkilloraThemeTokens.colors

    // Infinite shifting gradient matching @keyframes gradientShift (4s linear infinite)
    val infiniteTransition = rememberInfiniteTransition(label = "heroGradient")
    val shift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gradientOffset"
    )

    val animatedGradientBrush = Brush.linearGradient(
        colors = palette.heroGradientColors,
        start = Offset(shift, 0f),
        end = Offset(shift + 500f, 0f)
    )

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgPrimary)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = statusTop + 82.dp, bottom = navBottom + 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Hero Badge Pill ──
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(palette.glassBg)
                .border(1.dp, palette.glassBorder, RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 7.dp)
        ) {
            Text(
                text = "🎓 By Students, For Students · IIIT Naya Raipur",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.primaryLight
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // ── Hero Title (Trade Skills. / Build Knowledge. / Grow Together.) ──
        Text(
            text = "Trade Skills.",
            fontSize = 38.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 42.sp,
            letterSpacing = (-0.8).sp,
            color = palette.textPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Build Knowledge.",
            style = TextStyle(
                brush = animatedGradientBrush,
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 44.sp,
                letterSpacing = (-0.8).sp,
                textAlign = TextAlign.Center
            )
        )
        Text(
            text = "Grow Together.",
            fontSize = 38.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 42.sp,
            letterSpacing = (-0.8).sp,
            color = palette.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Skillora connects IIIT-NR students through reciprocal learning — no money, no credits. Just students helping students master what matters.",
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(22.dp))

        // ── Hero CTA Buttons ──
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GradientPrimaryButton(
                text = if (isAuthenticated) "Discover Skills →" else "Join Skillora Free →",
                onClick = onPrimaryCta,
                modifier = Modifier.weight(1.25f)
            )
            SecondaryGlassButton(
                text = if (isAuthenticated) "Leaderboard" else "Log In",
                onClick = onSecondaryCta,
                modifier = Modifier.weight(0.85f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── 4 Claim Bubbles (2x2 Grid) ──
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClaimBubble("✨", "100% Free", "Zero Fees · No Credits", Modifier.weight(1f))
                ClaimBubble("⇄", "Skill Barter", "Pure Knowledge Swap", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClaimBubble("🎓", "Campus Only", "Verified IIIT-NR Peers", Modifier.weight(1f))
                ClaimBubble("👥", "1-on-1", "Library, Amphi or Canteen", Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(34.dp))

        // ── Why Skillora? Section ──
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Why ",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary
            )
            Text(
                text = "Skillora?",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = palette.primary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Built exclusively for IIIT-NR — every feature designed around campus life and real academic goals.",
            fontSize = 13.sp,
            color = palette.textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HOME_FEATURES.forEach { feat ->
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.primary.copy(alpha = 0.14f))
                                .border(1.dp, palette.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(feat.icon, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = feat.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = palette.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = feat.desc,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = palette.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(34.dp))

        // ── How It Works ──
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "How It ",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary
            )
            Text(
                text = "Works",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = palette.primary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "From skill listing to institute recognition — four simple steps.",
            fontSize = 13.sp,
            color = palette.textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HOW_STEPS.forEach { step ->
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(palette.btnGradientStart, palette.btnGradientEnd))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = step.n,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = palette.btnPrimaryText
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = step.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = step.desc,
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }

        if (!isAuthenticated) {
            Spacer(modifier = Modifier.height(28.dp))
            GlassCard(borderColor = palette.primary.copy(alpha = 0.4f)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Ready to Start Learning?",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Join your fellow IIIT-NR students already exchanging knowledge on Skillora.",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    GradientPrimaryButton(
                        text = "Create Your Free Account →",
                        onClick = onRegisterClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        SkilloraFooter()
    }
}

@Composable
private fun ClaimBubble(
    emoji: String,
    title: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val palette = SkilloraThemeTokens.colors
    GlassCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = palette.textPrimary
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

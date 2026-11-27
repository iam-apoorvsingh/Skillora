package `in`.edu.iiitnr.skillora

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import `in`.edu.iiitnr.skillora.ui.SkilloraViewModel
import `in`.edu.iiitnr.skillora.ui.components.*
import `in`.edu.iiitnr.skillora.ui.screens.*
import `in`.edu.iiitnr.skillora.ui.theme.SkilloraTheme
import `in`.edu.iiitnr.skillora.ui.theme.SkilloraThemeTokens

private enum class AppPage {
    HOME, AUTH, DISCOVER, SWAPS, LEADERBOARD, PROFILE
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            SkilloraAppRoot()
        }
    }
}

@Composable
private fun SkilloraAppRoot(vm: SkilloraViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val notifications by vm.socketManager.notifications.collectAsState()
    val isSocketConnected by vm.socketManager.isConnected.collectAsState()

    var currentPage by remember { mutableStateOf(AppPage.HOME) }
    var authStartInRegister by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.successMessage, state.errorMessage) {
        val msg = state.successMessage ?: state.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearMessages()
        }
    }

    SkilloraTheme(isDark = state.isDarkTheme) {
        val palette = SkilloraThemeTokens.colors

        if (state.isRestoringSession) {
            Box(
                modifier = Modifier.fillMaxSize().background(palette.bgPrimary),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SkilloraLogoMark(width = 64.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    CircularProgressIndicator(color = palette.primary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Loading Skillora...", color = palette.primaryLight, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            val unreadCount = notifications.count { !it.read }
            val isAuthenticated = state.user != null
            val hazeState = remember { HazeState() }
            val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

            Box(modifier = Modifier.fillMaxSize().background(palette.bgPrimary)) {
                // Full-bleed scrollable content area marked as Haze source
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .haze(state = hazeState)
                ) {
                    when (currentPage) {
                        AppPage.HOME -> HomeScreen(
                            isAuthenticated = isAuthenticated,
                            onPrimaryCta = {
                                if (isAuthenticated) {
                                    vm.refreshDiscover()
                                    currentPage = AppPage.DISCOVER
                                } else {
                                    authStartInRegister = true
                                    currentPage = AppPage.AUTH
                                }
                            },
                            onSecondaryCta = {
                                if (isAuthenticated) {
                                    vm.refreshLeaderboard()
                                    currentPage = AppPage.LEADERBOARD
                                } else {
                                    authStartInRegister = false
                                    currentPage = AppPage.AUTH
                                }
                            },
                            onRegisterClick = {
                                authStartInRegister = true
                                currentPage = AppPage.AUTH
                            }
                        )

                        AppPage.AUTH -> Box(modifier = Modifier.statusBarsPadding().navigationBarsPadding()) {
                            AuthScreen(
                                initialRegister = authStartInRegister,
                                isLoading = state.isLoading,
                                errorMessage = state.errorMessage,
                                onBackToHome = { currentPage = AppPage.HOME },
                                onLogin = { email, pass ->
                                    vm.login(email, pass) { currentPage = AppPage.DISCOVER }
                                },
                                onRegister = { req ->
                                    vm.register(req) { currentPage = AppPage.DISCOVER }
                                }
                            )
                        }

                        AppPage.DISCOVER -> DiscoverScreen(
                            state = state,
                            onFilterChanged = vm::refreshDiscover,
                            onRefreshMatches = vm::refreshMatches,
                            onProposeSwap = vm::createSwap
                        )

                        AppPage.SWAPS -> SwapsScreen(
                            state = state,
                            onFilterStatus = vm::refreshSwaps,
                            onUpdateStatus = vm::updateSwapStatus,
                            onSubmitRating = vm::submitRating
                        )

                        AppPage.LEADERBOARD -> LeaderboardScreen(
                            state = state,
                            onSelectBranch = vm::refreshLeaderboard
                        )

                        AppPage.PROFILE -> ProfileScreen(
                            state = state,
                            onAddSkill = vm::addSkill,
                            onDeleteSkill = vm::deleteSkill,
                            onOpenServerSelector = { showServerDialog = true },
                            onLogout = { vm.logout { currentPage = AppPage.HOME } }
                        )
                    }
                }

                // Soft gradient mist behind status bar so scrolled content dissolves seamlessly
                if (currentPage != AppPage.AUTH) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(statusTop + 26.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        palette.bgPrimary.copy(alpha = 0.78f),
                                        palette.bgPrimary.copy(alpha = 0.28f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

                // Floating Liquid Glass Top Bar (real-time frosted blur via Haze)
                if (currentPage != AppPage.AUTH) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                    ) {
                        SkilloraTopBar(
                            hazeState = hazeState,
                            userName = state.user?.fullName,
                            isAuthenticated = isAuthenticated,
                            isDark = state.isDarkTheme,
                            serverUrl = state.serverUrl,
                            isSocketConnected = isSocketConnected,
                            unreadCount = unreadCount,
                            onLogoClick = { currentPage = AppPage.HOME },
                            onToggleTheme = vm::toggleTheme,
                            onServerClick = { showServerDialog = true },
                            onNotificationsClick = {
                                vm.socketManager.markAllRead()
                                showNotificationsSheet = true
                            },
                            onProfileOrLoginClick = {
                                if (isAuthenticated) {
                                    vm.refreshProfile()
                                    currentPage = AppPage.PROFILE
                                } else {
                                    authStartInRegister = false
                                    currentPage = AppPage.AUTH
                                }
                            }
                        )
                    }
                }

                // Floating Liquid Glass Capsule Dock (real-time frosted blur via Haze)
                if (currentPage != AppPage.AUTH) {
                    FloatingLiquidCapsule(
                        hazeState = hazeState,
                        activeRoute = currentPage.name,
                        onSelect = { dest ->
                            if (!isAuthenticated) {
                                authStartInRegister = false
                                currentPage = AppPage.AUTH
                            } else {
                                currentPage = when (dest) {
                                    CapsuleDestination.DISCOVER -> {
                                        vm.refreshDiscover()
                                        vm.refreshMatches()
                                        AppPage.DISCOVER
                                    }
                                    CapsuleDestination.SWAPS -> {
                                        vm.refreshSwaps()
                                        AppPage.SWAPS
                                    }
                                    CapsuleDestination.LEADERBOARD -> {
                                        vm.refreshLeaderboard()
                                        AppPage.LEADERBOARD
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                    )
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 82.dp)
                )
            }
        }
    }

    if (showServerDialog) {
        ServerSelectorDialog(
            currentUrl = state.serverUrl,
            onDismiss = { showServerDialog = false },
            onSaveUrl = { newUrl ->
                vm.updateServerUrl(newUrl)
                showServerDialog = false
            }
        )
    }

    if (showNotificationsSheet) {
        NotificationsSheet(
            notifications = notifications,
            onDismiss = { showNotificationsSheet = false },
            onClearAll = vm.socketManager::clearAll
        )
    }
}

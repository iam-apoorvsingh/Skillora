package `in`.edu.iiitnr.skillora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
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

            Box(modifier = Modifier.fillMaxSize().background(palette.bgPrimary)) {
                Scaffold(
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(bottom = 76.dp)
                        )
                    },
                    containerColor = palette.bgPrimary
                ) { padding ->
                    val topOffset = if (currentPage != AppPage.AUTH) 72.dp else 0.dp
                    Box(
                        modifier = Modifier
                            .padding(padding)
                            .padding(top = topOffset)
                            .fillMaxSize()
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

                            AppPage.AUTH -> AuthScreen(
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
                }

                // Floating Liquid Glass Top Bar (matching bottom capsule)
                if (currentPage != AppPage.AUTH) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                    ) {
                        SkilloraTopBar(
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

                // Floating Liquid Glass Capsule Dock (matching Navbar.jsx)
                if (currentPage != AppPage.AUTH) {
                    FloatingLiquidCapsule(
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
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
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

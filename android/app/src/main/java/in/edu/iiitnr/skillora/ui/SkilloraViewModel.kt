package `in`.edu.iiitnr.skillora.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import `in`.edu.iiitnr.skillora.SkilloraApplication
import `in`.edu.iiitnr.skillora.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SkilloraUiState(
    val user: User? = null,
    val isDarkTheme: Boolean = true,
    val isRestoringSession: Boolean = true,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val serverUrl: String = ServerPreset.LOCAL_EMULATOR.baseUrl,

    // Discover
    val discoverSkills: List<Skill> = emptyList(),
    val barterMatches: List<BarterMatch> = emptyList(),
    val mentorships: List<MentorOpportunity> = emptyList(),

    // Swaps
    val swaps: List<Swap> = emptyList(),

    // Leaderboard
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val hallOfFame: List<AwardItem> = emptyList(),
    val myRank: LeaderboardEntry? = null,
    val globalMean: Double = 4.0,

    // Profile
    val mySkills: List<Skill> = emptyList(),
    val myRatings: List<RatingItem> = emptyList(),
    val myRatingStats: RatingStats = RatingStats()
)

class SkilloraViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as SkilloraApplication
    private val tokenStore = app.tokenStore
    private val networkClient = app.networkClient
    val socketManager = app.socketManager

    private val _uiState = MutableStateFlow(
        SkilloraUiState(
            user = tokenStore.getUser(),
            isDarkTheme = tokenStore.isDarkTheme(),
            serverUrl = tokenStore.getServerUrl()
        )
    )
    val uiState: StateFlow<SkilloraUiState> = _uiState.asStateFlow()

    init {
        socketManager.onSwapEvent = {
            refreshSwaps()
        }
        restoreSession()
    }

    private fun api() = networkClient.api()

    fun toggleTheme() {
        val next = !_uiState.value.isDarkTheme
        tokenStore.saveDarkTheme(next)
        _uiState.value = _uiState.value.copy(isDarkTheme = next)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun updateServerUrl(newUrl: String) {
        tokenStore.saveServerUrl(newUrl)
        networkClient.invalidate()
        _uiState.value = _uiState.value.copy(
            serverUrl = tokenStore.getServerUrl(),
            successMessage = "Server updated to ${tokenStore.getServerUrl()}"
        )
        if (_uiState.value.user != null) {
            socketManager.connect()
            loadAllData()
        }
    }

    private fun restoreSession() {
        val token = tokenStore.getToken()
        if (token.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(isRestoringSession = false, user = null)
            return
        }
        viewModelScope.launch {
            try {
                val res = api().getMe()
                if (res.isSuccessful && res.body()?.user != null) {
                    val u = res.body()!!.user!!
                    tokenStore.saveUser(u)
                    _uiState.value = _uiState.value.copy(user = u, isRestoringSession = false)
                    socketManager.connect()
                    loadAllData()
                } else {
                    tokenStore.clearAuth()
                    _uiState.value = _uiState.value.copy(user = null, isRestoringSession = false)
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(isRestoringSession = false)
            }
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api().login(LoginRequest(email.trim(), password))
                if (res.isSuccessful && res.body()?.accessToken != null && res.body()?.user != null) {
                    val token = res.body()!!.accessToken!!
                    val user = res.body()!!.user!!
                    tokenStore.saveToken(token)
                    tokenStore.saveUser(user)
                    _uiState.value = _uiState.value.copy(
                        user = user,
                        isLoading = false,
                        successMessage = "Welcome back, ${user.fullName}!"
                    )
                    socketManager.connect()
                    loadAllData()
                    onSuccess()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = NetworkClient.extractErrorMessage(res)
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Cannot reach server (${_uiState.value.serverUrl}): ${e.localizedMessage ?: "Network error"}"
                )
            }
        }
    }

    fun register(request: RegisterRequest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api().register(request)
                if (res.isSuccessful && res.body()?.accessToken != null && res.body()?.user != null) {
                    val token = res.body()!!.accessToken!!
                    val user = res.body()!!.user!!
                    tokenStore.saveToken(token)
                    tokenStore.saveUser(user)
                    _uiState.value = _uiState.value.copy(
                        user = user,
                        isLoading = false,
                        successMessage = "Account created! Add your skills in Profile."
                    )
                    socketManager.connect()
                    loadAllData()
                    onSuccess()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = NetworkClient.extractErrorMessage(res)
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Network error: ${e.localizedMessage ?: "Failed to connect"}"
                )
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit = {}) {
        viewModelScope.launch {
            runCatching { api().logout() }
            socketManager.disconnect()
            tokenStore.clearAuth()
            _uiState.value = SkilloraUiState(
                user = null,
                isDarkTheme = tokenStore.isDarkTheme(),
                isRestoringSession = false,
                serverUrl = tokenStore.getServerUrl()
            )
            onLoggedOut()
        }
    }

    fun loadAllData() {
        refreshDiscover()
        refreshMatches()
        refreshSwaps()
        refreshLeaderboard()
        refreshProfile()
    }

    fun refreshDiscover(
        category: String? = null,
        type: String? = null,
        branch: String? = null,
        search: String? = null
    ) {
        viewModelScope.launch {
            runCatching {
                val res = api().discoverSkills(
                    category = category?.takeIf { it.isNotBlank() && it != "All" },
                    type = type?.takeIf { it.isNotBlank() && it != "All" }?.lowercase(),
                    branch = branch?.takeIf { it.isNotBlank() && it != "All" },
                    search = search?.takeIf { it.isNotBlank() }
                )
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        discoverSkills = res.body()?.skills ?: emptyList()
                    )
                }
            }
        }
    }

    fun refreshMatches() {
        viewModelScope.launch {
            runCatching {
                val res = api().getMatches()
                if (res.isSuccessful && res.body() != null) {
                    _uiState.value = _uiState.value.copy(
                        barterMatches = res.body()!!.barterMatches,
                        mentorships = res.body()!!.mentorshipOpportunities
                    )
                }
            }
        }
    }

    fun refreshSwaps(status: String? = null) {
        viewModelScope.launch {
            runCatching {
                val res = api().getMySwaps(status?.takeIf { it != "All" })
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(swaps = res.body()?.swaps ?: emptyList())
                }
            }
        }
    }

    fun createSwap(request: CreateSwapRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api().createSwap(request)
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Swap proposal sent!"
                    )
                    refreshSwaps()
                    refreshMatches()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = NetworkClient.extractErrorMessage(res)
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to send proposal: ${e.localizedMessage}"
                )
            }
        }
    }

    fun updateSwapStatus(swapId: Int, status: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api().updateSwapStatus(swapId, UpdateSwapStatusRequest(status))
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Swap marked as $status"
                    )
                    refreshSwaps()
                    refreshLeaderboard()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = NetworkClient.extractErrorMessage(res)
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error updating swap: ${e.localizedMessage}"
                )
            }
        }
    }

    fun submitRating(request: RatingRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api().submitRating(request)
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Peer review submitted! Thank you."
                    )
                    refreshSwaps()
                    refreshLeaderboard()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = NetworkClient.extractErrorMessage(res)
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Rating error: ${e.localizedMessage}"
                )
            }
        }
    }

    fun refreshLeaderboard(branch: String? = null) {
        viewModelScope.launch {
            runCatching {
                val lbRes = api().getLeaderboard(branch = branch?.takeIf { it != "All" })
                if (lbRes.isSuccessful && lbRes.body() != null) {
                    _uiState.value = _uiState.value.copy(
                        leaderboard = lbRes.body()!!.leaderboard,
                        globalMean = lbRes.body()!!.globalMean
                    )
                }
                val hofRes = api().getHallOfFame()
                if (hofRes.isSuccessful && hofRes.body() != null) {
                    _uiState.value = _uiState.value.copy(hallOfFame = hofRes.body()!!.raw)
                }
                val meRes = api().getMyRank()
                if (meRes.isSuccessful && meRes.body() != null) {
                    _uiState.value = _uiState.value.copy(myRank = meRes.body()!!.myRank)
                }
            }
        }
    }

    fun refreshProfile() {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            runCatching {
                val skillsRes = api().getMySkills()
                if (skillsRes.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        mySkills = skillsRes.body()?.skills ?: emptyList()
                    )
                }
                val ratingsRes = api().getUserRatings(currentUser.id)
                if (ratingsRes.isSuccessful && ratingsRes.body() != null) {
                    _uiState.value = _uiState.value.copy(
                        myRatingStats = ratingsRes.body()!!.stats,
                        myRatings = ratingsRes.body()!!.ratings
                    )
                }
            }
        }
    }

    fun addSkill(request: AddSkillRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api().addSkill(request)
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Skill '${request.skillName}' added!"
                    )
                    refreshProfile()
                    refreshMatches()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = NetworkClient.extractErrorMessage(res)
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to add skill: ${e.localizedMessage}"
                )
            }
        }
    }

    fun deleteSkill(skillId: Int) {
        viewModelScope.launch {
            runCatching {
                val res = api().deleteSkill(skillId)
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(successMessage = "Skill deleted.")
                    refreshProfile()
                    refreshMatches()
                }
            }
        }
    }
}

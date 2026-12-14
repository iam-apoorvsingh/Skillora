package `in`.edu.iiitnr.skillora.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface SkilloraApi {

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/logout")
    suspend fun logout(): Response<ApiMessageResponse>

    @GET("api/auth/me")
    suspend fun getMe(): Response<MeResponse>

    @GET("api/skills/mine")
    suspend fun getMySkills(): Response<MySkillsResponse>

    @GET("api/skills/user/{userId}")
    suspend fun getUserSkills(@Path("userId") userId: Int): Response<MySkillsResponse>

    @GET("api/skills/discover")
    suspend fun discoverSkills(
        @Query("category") category: String? = null,
        @Query("type") type: String? = null,
        @Query("branch") branch: String? = null,
        @Query("search") search: String? = null
    ): Response<DiscoverResponse>

    @GET("api/skills/matches")
    suspend fun getMatches(): Response<MatchesResponse>

    @POST("api/skills")
    suspend fun addSkill(@Body body: AddSkillRequest): Response<AddSkillResponse>

    @DELETE("api/skills/{id}")
    suspend fun deleteSkill(@Path("id") id: Int): Response<ApiMessageResponse>

    @GET("api/swaps")
    suspend fun getMySwaps(@Query("status") status: String? = null): Response<SwapsResponse>

    @POST("api/swaps")
    suspend fun createSwap(@Body body: CreateSwapRequest): Response<SwapResponse>

    @PATCH("api/swaps/{id}")
    suspend fun updateSwapStatus(
        @Path("id") id: Int,
        @Body body: UpdateSwapStatusRequest
    ): Response<SwapResponse>

    @POST("api/ratings")
    suspend fun submitRating(@Body body: RatingRequest): Response<ApiMessageResponse>

    @GET("api/ratings/user/{userId}")
    suspend fun getUserRatings(@Path("userId") userId: Int): Response<RatingsResponse>

    @GET("api/leaderboard")
    suspend fun getLeaderboard(
        @Query("branch") branch: String? = null,
        @Query("academic_year") academicYear: String? = null
    ): Response<LeaderboardResponse>

    @GET("api/leaderboard/hof")
    suspend fun getHallOfFame(@Query("academic_year") academicYear: String? = null): Response<HallOfFameResponse>

    @GET("api/leaderboard/me")
    suspend fun getMyRank(): Response<MyRankResponse>
}

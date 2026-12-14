package `in`.edu.iiitnr.skillora.data

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int,
    val email: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("roll_number") val rollNumber: String,
    val branch: String,
    @SerializedName("academic_year") val academicYear: String,
    val batch: String,
    val hostel: String? = null,
    val bio: String? = "",
    @SerializedName("is_verified") val isVerified: Int = 1,
    @SerializedName("created_at") val createdAt: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("roll_number") val rollNumber: String,
    val branch: String,
    @SerializedName("academic_year") val academicYear: String,
    val batch: String,
    val hostel: String? = null,
    val bio: String? = ""
)

data class AuthResponse(
    val success: Boolean,
    val message: String? = null,
    @SerializedName("access_token") val accessToken: String? = null,
    val user: User? = null
)

data class MeResponse(
    val success: Boolean,
    val user: User? = null
)

data class ApiMessageResponse(
    val success: Boolean,
    val message: String? = null
)

data class Skill(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("skill_name") val skillName: String,
    val category: String,
    val proficiency: String,
    @SerializedName("is_teaching") val isTeaching: Int = 0,
    @SerializedName("is_learning") val isLearning: Int = 0,
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("roll_number") val rollNumber: String? = null,
    @SerializedName("academic_year") val academicYear: String? = null,
    val branch: String? = null,
    val hostel: String? = null,
    @SerializedName("avg_rating") val avgRating: Double? = 0.0
)

data class MySkillsResponse(
    val success: Boolean,
    val skills: List<Skill> = emptyList()
)

data class DiscoverResponse(
    val success: Boolean,
    val count: Int = 0,
    val skills: List<Skill> = emptyList()
)

data class BarterMatch(
    @SerializedName("match_user_id") val matchUserId: Int,
    @SerializedName("match_user_name") val matchUserName: String,
    @SerializedName("match_roll_number") val matchRollNumber: String,
    @SerializedName("match_branch") val matchBranch: String,
    @SerializedName("match_year") val matchYear: String,
    @SerializedName("match_bio") val matchBio: String? = "",
    @SerializedName("match_hostel") val matchHostel: String? = null,
    @SerializedName("i_teach_them") val iTeachThem: String? = "",
    @SerializedName("they_teach_me") val theyTeachMe: String? = "",
    @SerializedName("match_strength") val matchStrength: Int = 0
)

data class MentorOpportunity(
    @SerializedName("mentor_id") val mentorId: Int,
    @SerializedName("mentor_name") val mentorName: String,
    @SerializedName("mentor_roll") val mentorRoll: String,
    @SerializedName("mentor_year") val mentorYear: String,
    @SerializedName("mentor_branch") val mentorBranch: String,
    @SerializedName("mentor_bio") val mentorBio: String? = "",
    @SerializedName("mentor_teaches") val mentorTeaches: String? = "",
    @SerializedName("avg_rating") val avgRating: Double = 0.0,
    @SerializedName("session_count") val sessionCount: Int = 0
)

data class MatchesResponse(
    val success: Boolean,
    @SerializedName("barter_matches") val barterMatches: List<BarterMatch> = emptyList(),
    @SerializedName("mentorship_opportunities") val mentorshipOpportunities: List<MentorOpportunity> = emptyList()
)

data class AddSkillRequest(
    @SerializedName("skill_name") val skillName: String,
    val category: String,
    val proficiency: String,
    @SerializedName("is_teaching") val isTeaching: Boolean,
    @SerializedName("is_learning") val isLearning: Boolean
)

data class AddSkillResponse(
    val success: Boolean,
    val skill: Skill? = null
)

data class Swap(
    val id: Int,
    @SerializedName("requester_id") val requesterId: Int,
    @SerializedName("responder_id") val responderId: Int,
    @SerializedName("requester_teaches") val requesterTeaches: String,
    @SerializedName("responder_teaches") val responderTeaches: String,
    val status: String,
    @SerializedName("proposed_time") val proposedTime: String? = null,
    @SerializedName("location_type") val locationType: String? = null,
    @SerializedName("meet_link") val meetLink: String? = null,
    val message: String? = "",
    @SerializedName("requester_name") val requesterName: String? = null,
    @SerializedName("requester_roll") val requesterRoll: String? = null,
    @SerializedName("responder_name") val responderName: String? = null,
    @SerializedName("responder_roll") val responderRoll: String? = null,
    @SerializedName("session_id") val sessionId: Int? = null,
    @SerializedName("duration_minutes") val durationMinutes: Int? = 0,
    @SerializedName("is_completed") val isCompleted: Int? = 0,
    @SerializedName("rating_unlocked") val ratingUnlocked: Int? = 0,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class SwapsResponse(
    val success: Boolean,
    val swaps: List<Swap> = emptyList()
)

data class SwapResponse(
    val success: Boolean,
    val swap: Swap? = null
)

data class CreateSwapRequest(
    @SerializedName("responder_id") val responderId: Int,
    @SerializedName("requester_teaches") val requesterTeaches: String,
    @SerializedName("responder_teaches") val responderTeaches: String,
    @SerializedName("proposed_time") val proposedTime: String,
    @SerializedName("location_type") val locationType: String,
    @SerializedName("meet_link") val meetLink: String? = null,
    val message: String = ""
)

data class UpdateSwapStatusRequest(
    val status: String
)

data class RatingRequest(
    @SerializedName("session_id") val sessionId: Int,
    @SerializedName("ratee_id") val rateeId: Int,
    @SerializedName("overall_stars") val overallStars: Double,
    val punctuality: Int,
    val clarity: Int,
    val depth: Int,
    @SerializedName("feedback_text") val feedbackText: String = ""
)

data class SubCriteria(
    val punctuality: String = "0",
    val clarity: String = "0",
    val depth: String = "0"
)

data class RatingStats(
    @SerializedName("bayesian_score") val bayesianScore: Double = 0.0,
    @SerializedName("raw_avg") val rawAvg: Double = 0.0,
    @SerializedName("weighted_n") val weightedN: Double = 0.0,
    @SerializedName("total_reviews") val totalReviews: Int = 0,
    @SerializedName("global_mean") val globalMean: Double = 0.0,
    @SerializedName("sub_criteria") val subCriteria: SubCriteria = SubCriteria()
)

data class RatingItem(
    val id: Int,
    @SerializedName("session_id") val sessionId: Int,
    @SerializedName("rater_id") val raterId: Int,
    @SerializedName("ratee_id") val rateeId: Int,
    @SerializedName("overall_stars") val overallStars: Double,
    val punctuality: Int,
    val clarity: Int,
    val depth: Int,
    @SerializedName("feedback_text") val feedbackText: String? = "",
    @SerializedName("rater_name") val raterName: String? = null,
    @SerializedName("rater_roll") val raterRoll: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class RatingsResponse(
    val success: Boolean,
    val stats: RatingStats = RatingStats(),
    val ratings: List<RatingItem> = emptyList()
)

data class LeaderboardEntry(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("roll_number") val rollNumber: String,
    val branch: String,
    @SerializedName("academic_year") val academicYear: String,
    val batch: String,
    @SerializedName("session_count") val sessionCount: Int = 0,
    @SerializedName("total_hours") val totalHours: Double = 0.0,
    @SerializedName("raw_avg_rating") val rawAvgRating: Double = 0.0,
    @SerializedName("rating_count") val ratingCount: Int = 0,
    @SerializedName("bayesian_score") val bayesianScore: Double = 0.0,
    @SerializedName("raw_avg") val rawAvg: Double = 0.0,
    val rank: Int = 0,
    @SerializedName("percentile_rank") val percentileRank: Double = 0.0,
    val badge: String? = null
)

data class LeaderboardResponse(
    val success: Boolean,
    @SerializedName("global_mean") val globalMean: Double = 0.0,
    val count: Int = 0,
    val leaderboard: List<LeaderboardEntry> = emptyList()
)

data class AwardItem(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("academic_year") val academicYear: String,
    @SerializedName("award_tier") val awardTier: String,
    @SerializedName("total_hours") val totalHours: Double,
    @SerializedName("session_count") val sessionCount: Int,
    @SerializedName("bayesian_score") val bayesianScore: Double,
    val citation: String? = "",
    @SerializedName("full_name") val fullName: String,
    @SerializedName("roll_number") val rollNumber: String,
    val branch: String,
    @SerializedName("student_year") val studentYear: String? = null
)

data class HallOfFameResponse(
    val success: Boolean,
    val raw: List<AwardItem> = emptyList()
)

data class MyRankResponse(
    val success: Boolean,
    @SerializedName("my_rank") val myRank: LeaderboardEntry? = null,
    @SerializedName("total_ranked") val totalRanked: Int = 0
)

data class LiveNotification(
    val id: Long = System.currentTimeMillis(),
    val type: String,
    val title: String,
    val message: String,
    val read: Boolean = false
)

package com.f4f.arena.ui.state

enum class UserRole { PLAYER, ADMIN }

enum class PlayerPosition(val shortCode: String, val displayName: String) {
    GK("GK", "Keeper"),
    DEF("DEF", "Defender"),
    MID("MID", "Midfielder"),
    STR("STR", "Striker")
}

enum class MatchFormat(val size: Int, val label: String, val formation: String) {
    FIVE_A_SIDE(5, "5-a-side", "1 GK · 2 DEF · 1 MID · 1 STR"),
    SIX_A_SIDE(6, "6-a-side", "1 GK · 2 DEF · 2 MID · 1 STR"),
    SEVEN_A_SIDE(7, "7-a-side", "1 GK · 3 DEF · 2 MID · 1 STR"),
    EIGHT_A_SIDE(8, "8-a-side", "1 GK · 3 DEF · 3 MID · 1 STR"),
    NINE_A_SIDE(9, "9-a-side", "1 GK · 3 DEF · 3 MID · 2 STR"),
    TEN_A_SIDE(10, "10-a-side", "1 GK · 4 DEF · 3 MID · 2 STR"),
    ELEVEN_A_SIDE(11, "11-a-side", "1 GK · 4 DEF · 4 MID · 2 STR");

    fun mathSummary(playerCount: Int): String {
        val teams = playerCount / size
        val subs = playerCount % size
        val subWord = if (subs == 1) "Sub" else "Subs"
        return "$teams Teams, $subs $subWord"
    }
}

enum class TeamPolicy { STRICT_SUBS, DISTRIBUTE_ALL }

data class UserSessionUi(
    val id: String,
    val name: String,
    val username: String,
    val role: UserRole,
    val playerId: String?,
    val avatarUrl: String? = null
)

data class PlayerUi(
    val id: String,
    val name: String,
    val position: PlayerPosition,
    val age: Int? = null,
    val avatarEmoji: String = "⚽",
    val avatarUrl: String? = null,
    val isActive: Boolean = true,
    val notes: String = ""
)

data class PollVoteUi(
    val playerId: String,
    val playerName: String,
    val position: PlayerPosition,
    val avatarUrl: String? = null,
    val isIn: Boolean,
    val votedAtLabel: String
)

data class PollCommentUi(
    val id: String,
    val playerId: String? = null,
    val authorName: String,
    val isAdmin: Boolean,
    val avatarUrl: String? = null,
    val message: String,
    val createdAtLabel: String
)

data class MatchCardUi(
    val id: String,
    val title: String,
    val kickoffTime: String,
    val dateLabel: String,
    val timelineLabel: String,
    val isOngoing: Boolean = false,
    val isEnded: Boolean = false,
    val venue: String,
    val format: MatchFormat,
    val pollOpen: Boolean,
    val inCount: Int,
    val outCount: Int,
    val currentUserVoteIn: Boolean?,
    val teamsReady: Boolean,
    val finalised: Boolean,
    val voterInitials: List<String> = emptyList(),
    val turfFee: Int? = null,
    val feePerPlayer: Int? = null,
    val postMatchPhotoUrl: String? = null
)

data class FeedbackItemUi(
    val id: String,
    val authorName: String,
    val category: String,
    val message: String,
    val createdAtLabel: String
)

data class TeamSlotUi(
    val playerId: String,
    val name: String,
    val position: PlayerPosition,
    val isManual: Boolean = false
)

data class GeneratedTeamUi(
    val id: String,
    val name: String,
    val kitColorName: String,
    val kitColorHex: Long,
    val score: Int = 0,
    val players: List<TeamSlotUi>,
    val needsEmergencyGk: Boolean
)

data class SystemHealthUi(
    val baseUrl: String,
    val apiConnected: Boolean,
    val postgresConnected: Boolean,
    val latencyMs: Int,
    val lastChecked: String
)

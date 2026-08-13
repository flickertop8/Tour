package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: String = "user_001",
    val fullName: String = "Siam Hossain",
    val username: String = "ProGamer_Siam",
    val profilePhotoUrl: String = "",
    val freeFireUid: String = "8976543210",
    val freeFireNickname: String = "FF_SiamPro⚡",
    val phoneNumber: String = "+8801700112233",
    val email: String = "siam.ff@esports.com",
    val country: String = "Bangladesh",
    val district: String = "Dhaka",
    val teamId: String? = "team_vipers",
    val teamName: String? = "Viper Gaming BD",
    val isTeamCaptain: Boolean = true,
    val playerLevel: Int = 58,
    val verificationStatus: String = "VERIFIED", // "VERIFIED", "PENDING"
    val totalTournaments: Int = 24,
    val totalWins: Int = 9,
    val totalKills: Int = 142,
    val totalEarnings: Double = 3500.0,
    val referralCode: String = "SIAM777",
    val isLoggedIn: Boolean = true
)

@Entity(tableName = "tournaments")
data class Tournament(
    @PrimaryKey val id: String,
    val name: String,
    val organizer: String = "Garena Official BD",
    val bannerType: String = "BERMUDA", // "BERMUDA", "PURGATORY", "KALAHARI", "ALPINE"
    val entryFee: Double,
    val prizePool: Double,
    val matchDate: String,
    val matchTime: String,
    val registrationDeadline: String,
    val gameMode: String, // "Solo", "Duo", "Squad", "Clash Squad"
    val mapName: String, // "Bermuda", "Purgatory", "Kalahari", "Alpine"
    val totalSlots: Int,
    val registeredSlots: Int,
    val status: String, // "UPCOMING", "LIVE", "COMPLETED", "CANCELLED"
    val category: String, // "FEATURED", "FREE", "PAID", "POPULAR"
    val rules: String,
    val prizeDistribution: String,
    val tournamentFormat: String = "Single Elimination - Bo3"
)

@Entity(tableName = "registrations")
data class Registration(
    @PrimaryKey val id: String,
    val tournamentId: String,
    val tournamentName: String,
    val userId: String,
    val teamId: String? = null,
    val slotNumber: Int,
    val registeredAt: String,
    val status: String = "CONFIRMED", // "CONFIRMED", "PENDING", "CANCELLED"
    val matchDate: String,
    val matchTime: String,
    val entryFee: Double,
    val prizePool: Double,
    val gameMode: String
)

@Entity(tableName = "room_info")
data class RoomInfo(
    @PrimaryKey val tournamentId: String,
    val roomId: String,
    val roomPassword: String,
    val matchTime: String,
    val map: String,
    val mode: String,
    val isUnlocked: Boolean = false,
    val roomRules: String = "1. No hacks or modified APKs.\n2. Emulator not allowed for Solo.\n3. Join 10 minutes before match time."
)

@Entity(tableName = "match_results")
data class MatchResult(
    @PrimaryKey val id: String,
    val tournamentId: String,
    val tournamentName: String,
    val playerOrTeamName: String,
    val rank: Int,
    val kills: Int,
    val placementPoints: Int,
    val killPoints: Int,
    val bonusPoints: Int,
    val totalPoints: Int,
    val prizeWon: Double,
    val matchDate: String,
    val status: String = "PUBLISHED" // "PUBLISHED", "DISPUTED"
)

@Entity(tableName = "leaderboards")
data class LeaderboardEntry(
    @PrimaryKey val id: String,
    val name: String,
    val tag: String,
    val entityType: String, // "PLAYER", "TEAM"
    val timeframe: String, // "WEEKLY", "MONTHLY", "ALL_TIME"
    val rank: Int,
    val wins: Int,
    val kills: Int,
    val totalPoints: Int,
    val earnings: Double
)

@Entity(tableName = "wallet_transactions")
data class WalletTransaction(
    @PrimaryKey val id: String,
    val title: String,
    val type: String, // "DEPOSIT", "WITHDRAWAL", "TOURNAMENT_ENTRY", "PRIZE_WIN", "REFERRAL_REWARD", "DAILY_REWARD"
    val amount: Double,
    val timestamp: String,
    val paymentMethod: String, // "bKash", "Nagad", "Rocket", "Wallet"
    val transactionId: String = "",
    val senderNumber: String = "",
    val status: String = "COMPLETED" // "COMPLETED", "PENDING", "REJECTED"
)

@Entity(tableName = "teams")
data class Team(
    @PrimaryKey val id: String,
    val name: String,
    val logoTag: String = "⚡",
    val inviteCode: String,
    val captainId: String,
    val captainName: String,
    val totalMatches: Int = 18,
    val wins: Int = 7,
    val winRatePercent: Int = 39
)

@Entity(tableName = "team_members")
data class TeamMember(
    @PrimaryKey val id: String,
    val teamId: String,
    val userId: String,
    val name: String,
    val freeFireUid: String,
    val role: String, // "CAPTAIN", "MEMBER"
    val joinedAt: String
)

@Entity(tableName = "notifications")
data class NotificationItem(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val isRead: Boolean = false,
    val type: String // "ROOM", "TOURNAMENT", "WALLET", "REWARD", "ANNOUNCEMENT"
)

@Entity(tableName = "support_tickets")
data class SupportTicket(
    @PrimaryKey val id: String,
    val subject: String,
    val category: String, // "Account", "Tournament", "Payment", "Prize", "Result", "Technical"
    val description: String,
    val createdAt: String,
    val status: String = "OPEN", // "OPEN", "IN_PROGRESS", "RESOLVED"
    val adminReply: String? = null
)

@Entity(tableName = "coupons")
data class Coupon(
    @PrimaryKey val code: String,
    val discountType: String, // "PERCENTAGE", "FIXED"
    val value: Double,
    val minEntryFee: Double,
    val description: String,
    val isUsed: Boolean = false
)

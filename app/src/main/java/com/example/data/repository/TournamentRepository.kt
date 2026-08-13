package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.Coupon
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchResult
import com.example.data.model.NotificationItem
import com.example.data.model.Registration
import com.example.data.model.RoomInfo
import com.example.data.model.SupportTicket
import com.example.data.model.Team
import com.example.data.model.TeamMember
import com.example.data.model.Tournament
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TournamentRepository(private val db: AppDatabase) {

    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        scope.launch {
            seedInitialDataIfNeeded()
        }
    }

    val userProfileFlow: Flow<UserProfile?> = db.userDao().getUserProfileFlow("user_001")
    val tournamentsFlow: Flow<List<Tournament>> = db.tournamentDao().getAllTournaments()
    val registrationsFlow: Flow<List<Registration>> = db.registrationDao().getAllRegistrations()
    val transactionsFlow: Flow<List<WalletTransaction>> = db.walletDao().getAllTransactions()
    val notificationsFlow: Flow<List<NotificationItem>> = db.notificationDao().getAllNotifications()
    val ticketsFlow: Flow<List<SupportTicket>> = db.ticketDao().getAllTickets()
    val resultsFlow: Flow<List<MatchResult>> = db.matchResultDao().getAllResults()

    fun getRoomInfoFlow(tournamentId: String): Flow<RoomInfo?> = db.roomDao().getRoomInfoFlow(tournamentId)
    fun getTeamFlow(teamId: String): Flow<Team?> = db.teamDao().getTeamFlow(teamId)
    fun getTeamMembersFlow(teamId: String): Flow<List<TeamMember>> = db.teamDao().getTeamMembersFlow(teamId)
    fun getLeaderboardFlow(timeframe: String, entityType: String): Flow<List<LeaderboardEntry>> =
        db.leaderboardDao().getLeaderboard(timeframe, entityType)

    suspend fun updateProfile(profile: UserProfile) {
        db.userDao().insertOrUpdateProfile(profile)
    }

    suspend fun joinTournament(
        tournamentId: String,
        appliedCouponCode: String? = null
    ): Result<String> {
        val user = db.userDao().getUserProfile("user_001")
            ?: return Result.failure(Exception("User not authenticated. Please log in."))

        if (user.freeFireUid.isBlank()) {
            return Result.failure(Exception("Please update your Free Fire UID in profile before joining!"))
        }

        val tournament = db.tournamentDao().getTournamentById(tournamentId)
            ?: return Result.failure(Exception("Tournament not found."))

        if (tournament.registeredSlots >= tournament.totalSlots) {
            return Result.failure(Exception("Tournament is full! All slots are filled."))
        }

        val existingRegistration = db.registrationDao().getRegistration(tournamentId, user.id)
        if (existingRegistration != null) {
            return Result.failure(Exception("You have already joined this tournament! Slot #${existingRegistration.slotNumber}"))
        }

        var finalFee = tournament.entryFee
        if (!appliedCouponCode.isNullOrBlank()) {
            val coupon = db.couponDao().getCoupon(appliedCouponCode.uppercase().trim())
            if (coupon != null && !coupon.isUsed) {
                if (coupon.discountType == "PERCENTAGE") {
                    finalFee -= (finalFee * (coupon.value / 100.0))
                } else {
                    finalFee = maxOf(0.0, finalFee - coupon.value)
                }
                db.couponDao().updateCoupon(coupon.copy(isUsed = true))
            }
        }

        // Server-like wallet balance check
        val currentBalance = user.totalEarnings
        if (finalFee > 0 && currentBalance < finalFee) {
            return Result.failure(Exception("Insufficient wallet balance! Needed ৳${finalFee.toInt()}, available ৳${currentBalance.toInt()}."))
        }

        // Deduct entry fee
        val updatedEarnings = currentBalance - finalFee
        db.userDao().insertOrUpdateProfile(user.copy(
            totalEarnings = updatedEarnings,
            totalTournaments = user.totalTournaments + 1
        ))

        // Record wallet transaction
        if (finalFee > 0) {
            db.walletDao().insertTransaction(
                WalletTransaction(
                    id = "tx_${System.currentTimeMillis()}",
                    title = "Tournament Entry: ${tournament.name}",
                    type = "TOURNAMENT_ENTRY",
                    amount = -finalFee,
                    timestamp = getCurrentFormattedTime(),
                    paymentMethod = "Wallet Balance",
                    status = "COMPLETED"
                )
            )
        }

        // Assign Slot
        val assignedSlot = tournament.registeredSlots + 1
        db.tournamentDao().updateTournament(
            tournament.copy(registeredSlots = assignedSlot)
        )

        // Save Registration
        db.registrationDao().insertRegistration(
            Registration(
                id = "reg_${tournamentId}_${user.id}",
                tournamentId = tournament.id,
                tournamentName = tournament.name,
                userId = user.id,
                teamId = user.teamId,
                slotNumber = assignedSlot,
                registeredAt = getCurrentFormattedTime(),
                status = "CONFIRMED",
                matchDate = tournament.matchDate,
                matchTime = tournament.matchTime,
                entryFee = finalFee,
                prizePool = tournament.prizePool,
                gameMode = tournament.gameMode
            )
        )

        // Notify
        db.notificationDao().insertNotification(
            NotificationItem(
                id = "notif_${System.currentTimeMillis()}",
                title = "Joined Tournament Successfully! 🏆",
                message = "Registered for ${tournament.name}. Assigned Slot #${assignedSlot}. Room details will unlock 15 minutes prior to match.",
                timestamp = getCurrentFormattedTime(),
                isRead = false,
                type = "TOURNAMENT"
            )
        )

        return Result.success("Successfully joined ${tournament.name}! Assigned Slot #$assignedSlot.")
    }

    suspend fun submitDepositRequest(
        amount: Double,
        paymentMethod: String,
        senderNumber: String,
        transactionId: String
    ): Result<String> {
        if (amount < 50.0) {
            return Result.failure(Exception("Minimum deposit amount is ৳50."))
        }
        if (senderNumber.length < 11 || transactionId.isBlank()) {
            return Result.failure(Exception("Please provide a valid sender number & Transaction ID."))
        }

        val txId = "dep_${System.currentTimeMillis()}"
        val timestamp = getCurrentFormattedTime()

        db.walletDao().insertTransaction(
            WalletTransaction(
                id = txId,
                title = "$paymentMethod Deposit Request",
                type = "DEPOSIT",
                amount = amount,
                timestamp = timestamp,
                paymentMethod = paymentMethod,
                transactionId = transactionId,
                senderNumber = senderNumber,
                status = "PENDING"
            )
        )

        db.notificationDao().insertNotification(
            NotificationItem(
                id = "notif_${System.currentTimeMillis()}",
                title = "Deposit Request Submitted ⏳",
                message = "Your ৳${amount.toInt()} deposit via $paymentMethod (Trx: $transactionId) is under verification.",
                timestamp = timestamp,
                isRead = false,
                type = "WALLET"
            )
        )

        return Result.success("Deposit request for ৳${amount.toInt()} submitted successfully! Admin will verify within 15-30 minutes.")
    }

    suspend fun submitWithdrawalRequest(
        amount: Double,
        paymentMethod: String,
        accountNumber: String
    ): Result<String> {
        val user = db.userDao().getUserProfile("user_001")
            ?: return Result.failure(Exception("User not found."))

        if (amount < 100.0) {
            return Result.failure(Exception("Minimum withdrawal amount is ৳100."))
        }
        if (user.totalEarnings < amount) {
            return Result.failure(Exception("Insufficient balance for withdrawal! Current: ৳${user.totalEarnings.toInt()}"))
        }

        val updatedBalance = user.totalEarnings - amount
        db.userDao().insertOrUpdateProfile(user.copy(totalEarnings = updatedBalance))

        val timestamp = getCurrentFormattedTime()
        db.walletDao().insertTransaction(
            WalletTransaction(
                id = "wd_${System.currentTimeMillis()}",
                title = "$paymentMethod Withdrawal Request",
                type = "WITHDRAWAL",
                amount = -amount,
                timestamp = timestamp,
                paymentMethod = paymentMethod,
                senderNumber = accountNumber,
                status = "PENDING"
            )
        )

        db.notificationDao().insertNotification(
            NotificationItem(
                id = "notif_${System.currentTimeMillis()}",
                title = "Withdrawal Requested 💸",
                message = "৳${amount.toInt()} withdrawal to $paymentMethod ($accountNumber) initiated.",
                timestamp = timestamp,
                isRead = false,
                type = "WALLET"
            )
        )

        return Result.success("Withdrawal request of ৳${amount.toInt()} submitted!")
    }

    suspend fun claimDailyReward(): Result<String> {
        val user = db.userDao().getUserProfile("user_001") ?: return Result.failure(Exception("User not found."))
        val rewardAmount = 50.0
        val newBalance = user.totalEarnings + rewardAmount
        db.userDao().insertOrUpdateProfile(user.copy(totalEarnings = newBalance))

        db.walletDao().insertTransaction(
            WalletTransaction(
                id = "daily_${System.currentTimeMillis()}",
                title = "Daily Streak Reward 🎁",
                type = "DAILY_REWARD",
                amount = rewardAmount,
                timestamp = getCurrentFormattedTime(),
                paymentMethod = "System Reward",
                status = "COMPLETED"
            )
        )

        return Result.success("Claimed ৳${rewardAmount.toInt()} daily reward! Balance updated.")
    }

    suspend fun redeemCoupon(code: String): Result<String> {
        val coupon = db.couponDao().getCoupon(code.uppercase().trim())
            ?: return Result.failure(Exception("Invalid coupon code!"))

        if (coupon.isUsed) {
            return Result.failure(Exception("Coupon code has already been redeemed!"))
        }

        val user = db.userDao().getUserProfile("user_001") ?: return Result.failure(Exception("User not found."))
        val reward = coupon.value
        val newBalance = user.totalEarnings + reward
        db.userDao().insertOrUpdateProfile(user.copy(totalEarnings = newBalance))
        db.couponDao().updateCoupon(coupon.copy(isUsed = true))

        db.walletDao().insertTransaction(
            WalletTransaction(
                id = "coupon_${System.currentTimeMillis()}",
                title = "Coupon Reward (${coupon.code}) 🎟️",
                type = "REFERRAL_REWARD",
                amount = reward,
                timestamp = getCurrentFormattedTime(),
                paymentMethod = "Promo Coupon",
                status = "COMPLETED"
            )
        )

        return Result.success("Coupon redeemed successfully! Received ৳${reward.toInt()} cash bonus.")
    }

    suspend fun submitTicket(subject: String, category: String, description: String): Result<String> {
        if (subject.isBlank() || description.isBlank()) {
            return Result.failure(Exception("Please fill in subject and description."))
        }

        val ticketId = "TCK-${(1000..9999).random()}"
        db.ticketDao().insertTicket(
            SupportTicket(
                id = ticketId,
                subject = subject,
                category = category,
                description = description,
                createdAt = getCurrentFormattedTime(),
                status = "OPEN",
                adminReply = null
            )
        )
        return Result.success("Support ticket #$ticketId submitted. Support agent will reply shortly.")
    }

    suspend fun createTeam(name: String, logoTag: String): Result<String> {
        if (name.length < 3) return Result.failure(Exception("Team name must be at least 3 characters."))
        val user = db.userDao().getUserProfile("user_001") ?: return Result.failure(Exception("User not found."))
        
        val teamId = "team_${System.currentTimeMillis()}"
        val inviteCode = "FF-" + (1000..9999).random()

        val team = Team(
            id = teamId,
            name = name,
            logoTag = logoTag,
            inviteCode = inviteCode,
            captainId = user.id,
            captainName = user.username,
            totalMatches = 0,
            wins = 0,
            winRatePercent = 0
        )

        db.teamDao().insertTeam(team)
        db.teamDao().insertMembers(listOf(
            TeamMember(
                id = "mem_cap",
                teamId = teamId,
                userId = user.id,
                name = user.username,
                freeFireUid = user.freeFireUid,
                role = "CAPTAIN",
                joinedAt = getCurrentFormattedTime()
            )
        ))

        db.userDao().insertOrUpdateProfile(user.copy(
            teamId = teamId,
            teamName = name,
            isTeamCaptain = true
        ))

        return Result.success("Team '$name' created successfully! Invite Code: $inviteCode")
    }

    private suspend fun seedInitialDataIfNeeded() {
        if (db.userDao().getUserProfile("user_001") == null) {
            db.userDao().insertOrUpdateProfile(UserProfile())
        }

        db.tournamentDao().insertTournaments(
            listOf(
                Tournament(
                    id = "tour_ff_01",
                    name = "Free Fire Grand Showdown #102",
                    organizer = "FF Esports BD",
                    bannerType = "BERMUDA",
                    entryFee = 50.0,
                    prizePool = 2500.0,
                    matchDate = "Today, 9:00 PM",
                    matchTime = "21:00",
                    registrationDeadline = "Today, 8:30 PM",
                    gameMode = "Solo",
                    mapName = "Bermuda",
                    totalSlots = 48,
                    registeredSlots = 36,
                    status = "UPCOMING",
                    category = "FEATURED",
                    rules = "1. Only mobile devices allowed.\n2. Team teaming is strictly bannable.\n3. Room ID & Password will unlock 15 minutes before match.",
                    prizeDistribution = "1st Place: ৳1200\n2nd Place: ৳700\n3rd Place: ৳400\nPer Kill: ৳10"
                ),
                Tournament(
                    id = "tour_ff_02",
                    name = "Daily Free Fire Battle Royale #45",
                    organizer = "FF Esports BD",
                    bannerType = "PURGATORY",
                    entryFee = 0.0,
                    prizePool = 500.0,
                    matchDate = "Today, 10:30 PM",
                    matchTime = "22:30",
                    registrationDeadline = "Today, 10:00 PM",
                    gameMode = "Squad",
                    mapName = "Purgatory",
                    totalSlots = 12,
                    registeredSlots = 9,
                    status = "UPCOMING",
                    category = "FREE",
                    rules = "1. Full squad registration required.\n2. Emulator players blocked.\n3. Screenshot of Booyah must be saved.",
                    prizeDistribution = "Booyah Squad: ৳300\n2nd Squad: ৳150\nTop Fragger: ৳50"
                ),
                Tournament(
                    id = "tour_ff_03",
                    name = "Clash Squad 4v4 High Stakes",
                    organizer = "Pro Gaming League",
                    bannerType = "KALAHARI",
                    entryFee = 100.0,
                    prizePool = 4000.0,
                    matchDate = "Tomorrow, 8:00 PM",
                    matchTime = "20:00",
                    registrationDeadline = "Tomorrow, 7:00 PM",
                    gameMode = "Clash Squad",
                    mapName = "Kalahari",
                    totalSlots = 8,
                    registeredSlots = 5,
                    status = "UPCOMING",
                    category = "PAID",
                    rules = "1. 7 Rounds CS Mode.\n2. Store items unrestricted except grenade launcher.\n3. Best of 3 matches.",
                    prizeDistribution = "Champion Team: ৳2800\nRunner Up: ৳1200"
                ),
                Tournament(
                    id = "tour_ff_04",
                    name = "Free Fire Pro League Qualifier",
                    organizer = "Garena Official BD",
                    bannerType = "ALPINE",
                    entryFee = 150.0,
                    prizePool = 10000.0,
                    matchDate = "Aug 15, 6:00 PM",
                    matchTime = "18:00",
                    registrationDeadline = "Aug 15, 4:00 PM",
                    gameMode = "Duo",
                    mapName = "Alpine",
                    totalSlots = 24,
                    registeredSlots = 24,
                    status = "LIVE",
                    category = "POPULAR",
                    rules = "1. Official Garena Ruleset.\n2. Anti-cheat client mandatory.",
                    prizeDistribution = "1st: ৳5000\n2nd: ৳3000\n3rd: ৳1500\n4th: ৳500"
                )
            )
        );

        // Pre-insert Room Infos for joined/live matches
        db.roomDao().insertRoomInfo(
            RoomInfo(
                tournamentId = "tour_ff_01",
                roomId = "889921",
                roomPassword = "7788(UNLOCKS AT 8:45 PM)",
                matchTime = "21:00",
                map = "Bermuda",
                mode = "Solo",
                isUnlocked = true
            )
        )
        db.roomDao().insertRoomInfo(
            RoomInfo(
                tournamentId = "tour_ff_04",
                roomId = "554412",
                roomPassword = "pass991(LIVE NOW)",
                matchTime = "18:00",
                map = "Alpine",
                mode = "Duo",
                isUnlocked = true
            )
        )

        // Seed wallet transactions
        db.walletDao().insertTransaction(
            WalletTransaction(
                id = "tx_seed_01",
                title = "Welcome Esports Signup Bonus 🎁",
                type = "REFERRAL_REWARD",
                amount = 500.0,
                timestamp = "2026-08-10 14:00",
                paymentMethod = "Signup Bonus",
                status = "COMPLETED"
            )
        )

        // Seed Coupons
        db.couponDao().insertCoupons(
            listOf(
                Coupon("FREEFIRE100", "FIXED", 100.0, 50.0, "Get ৳100 instant wallet bonus!"),
                Coupon("PROPLAYER50", "PERCENTAGE", 50.0, 0.0, "50% Off Tournament Entry Fees!")
            )
        )

        // Seed Team & Members
        db.teamDao().insertTeam(
            Team(
                id = "team_vipers",
                name = "Viper Gaming BD",
                logoTag = "🐍",
                inviteCode = "VIPER99",
                captainId = "user_001",
                captainName = "ProGamer_Siam",
                totalMatches = 22,
                wins = 11,
                winRatePercent = 50
            )
        )
        db.teamDao().insertMembers(
            listOf(
                TeamMember("tm_1", "team_vipers", "user_001", "ProGamer_Siam", "8976543210", "CAPTAIN", "2026-01-10"),
                TeamMember("tm_2", "team_vipers", "u_002", "FF_ApexKiller", "7712349900", "MEMBER", "2026-01-12"),
                TeamMember("tm_3", "team_vipers", "u_003", "Toxic_Headshot", "6655443322", "MEMBER", "2026-02-01"),
                TeamMember("tm_4", "team_vipers", "u_004", "Cyber_Shadow", "1122334455", "MEMBER", "2026-02-15")
            )
        )

        // Seed Leaderboards
        db.leaderboardDao().insertEntries(
            listOf(
                LeaderboardEntry("lb_1", "ProGamer_Siam", "FF_SiamPro⚡", "PLAYER", "WEEKLY", 1, 14, 88, 420, 3500.0),
                LeaderboardEntry("lb_2", "Apex_Predator", "Apex99🎯", "PLAYER", "WEEKLY", 2, 11, 74, 380, 2800.0),
                LeaderboardEntry("lb_3", "Booyah_King", "BK_Rider💥", "PLAYER", "WEEKLY", 3, 9, 65, 310, 2100.0),
                LeaderboardEntry("lb_4", "Viper Gaming BD", "🐍 VIPER", "TEAM", "WEEKLY", 1, 18, 140, 680, 8500.0),
                LeaderboardEntry("lb_5", "Cyber Esports BD", "💻 CYBER", "TEAM", "WEEKLY", 2, 15, 112, 590, 6200.0)
            )
        )

        // Seed Results
        db.matchResultDao().insertResults(
            listOf(
                MatchResult("res_1", "tour_ff_comp_1", "Free Fire Championship Season 8", "ProGamer_Siam", 1, 12, 20, 12, 5, 37, 1200.0, "Yesterday"),
                MatchResult("res_2", "tour_ff_comp_1", "Free Fire Championship Season 8", "Apex_Predator", 2, 8, 15, 8, 2, 25, 700.0, "Yesterday"),
                MatchResult("res_3", "tour_ff_comp_1", "Free Fire Championship Season 8", "Cyber_Ninja", 3, 5, 12, 5, 0, 17, 400.0, "Yesterday")
            )
        )

        // Seed Notifications
        db.notificationDao().insertNotification(
            NotificationItem(
                id = "notif_welcome",
                title = "Welcome to FF Tournament! 🔥",
                message = "Your account is verified. ৳500 signup bonus has been credited to your wallet balance.",
                timestamp = getCurrentFormattedTime(),
                isRead = false,
                type = "ANNOUNCEMENT"
            )
        )

        // Seed Support Ticket
        db.ticketDao().insertTicket(
            SupportTicket(
                id = "TCK-1092",
                subject = "Tournament Prize Crediting",
                category = "Prize",
                description = "Enquiring about the prize distribution timeline for yesterday's CS Booyah match.",
                createdAt = "Yesterday",
                status = "RESOLVED",
                adminReply = "Hello Siam, prize ৳1200 has been credited directly to your main wallet balance. Thank you!"
            )
        )
    }

    private fun getCurrentFormattedTime(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
    }
}

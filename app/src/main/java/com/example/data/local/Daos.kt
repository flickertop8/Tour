package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    fun getUserProfileFlow(id: String = "user_001"): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    suspend fun getUserProfile(id: String = "user_001"): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfile)

    @Update
    suspend fun updateProfile(profile: UserProfile)
}

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments")
    fun getAllTournaments(): Flow<List<Tournament>>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getTournamentById(id: String): Tournament?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournaments(tournaments: List<Tournament>)

    @Update
    suspend fun updateTournament(tournament: Tournament)
}

@Dao
interface RegistrationDao {
    @Query("SELECT * FROM registrations ORDER BY registeredAt DESC")
    fun getAllRegistrations(): Flow<List<Registration>>

    @Query("SELECT * FROM registrations WHERE tournamentId = :tournamentId AND userId = :userId LIMIT 1")
    suspend fun getRegistration(tournamentId: String, userId: String = "user_001"): Registration?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistration(registration: Registration)

    @Query("DELETE FROM registrations WHERE id = :id")
    suspend fun deleteRegistration(id: String)
}

@Dao
interface RoomDao {
    @Query("SELECT * FROM room_info WHERE tournamentId = :tournamentId LIMIT 1")
    fun getRoomInfoFlow(tournamentId: String): Flow<RoomInfo?>

    @Query("SELECT * FROM room_info WHERE tournamentId = :tournamentId LIMIT 1")
    suspend fun getRoomInfo(tournamentId: String): RoomInfo?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoomInfo(roomInfo: RoomInfo)
}

@Dao
interface MatchResultDao {
    @Query("SELECT * FROM match_results ORDER BY rank ASC")
    fun getAllResults(): Flow<List<MatchResult>>

    @Query("SELECT * FROM match_results WHERE tournamentId = :tournamentId ORDER BY rank ASC")
    fun getResultsByTournament(tournamentId: String): Flow<List<MatchResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResults(results: List<MatchResult>)

    @Update
    suspend fun updateResult(result: MatchResult)
}

@Dao
interface LeaderboardDao {
    @Query("SELECT * FROM leaderboards WHERE timeframe = :timeframe AND entityType = :entityType ORDER BY rank ASC")
    fun getLeaderboard(timeframe: String, entityType: String): Flow<List<LeaderboardEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<LeaderboardEntry>)
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<WalletTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: WalletTransaction)
}

@Dao
interface TeamDao {
    @Query("SELECT * FROM teams WHERE id = :id LIMIT 1")
    fun getTeamFlow(id: String): Flow<Team?>

    @Query("SELECT * FROM teams WHERE id = :id LIMIT 1")
    suspend fun getTeam(id: String): Team?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeam(team: Team)

    @Query("SELECT * FROM team_members WHERE teamId = :teamId")
    fun getTeamMembersFlow(teamId: String): Flow<List<TeamMember>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<TeamMember>)

    @Query("DELETE FROM team_members WHERE id = :memberId")
    suspend fun removeMember(memberId: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationItem)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: String)
}

@Dao
interface TicketDao {
    @Query("SELECT * FROM support_tickets ORDER BY createdAt DESC")
    fun getAllTickets(): Flow<List<SupportTicket>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: SupportTicket)
}

@Dao
interface CouponDao {
    @Query("SELECT * FROM coupons WHERE code = :code LIMIT 1")
    suspend fun getCoupon(code: String): Coupon?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoupons(coupons: List<Coupon>)

    @Update
    suspend fun updateCoupon(coupon: Coupon)
}

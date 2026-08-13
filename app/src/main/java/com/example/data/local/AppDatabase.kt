package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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

@Database(
    entities = [
        UserProfile::class,
        Tournament::class,
        Registration::class,
        RoomInfo::class,
        MatchResult::class,
        LeaderboardEntry::class,
        WalletTransaction::class,
        Team::class,
        TeamMember::class,
        NotificationItem::class,
        SupportTicket::class,
        Coupon::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun tournamentDao(): TournamentDao
    abstract fun registrationDao(): RegistrationDao
    abstract fun roomDao(): RoomDao
    abstract fun matchResultDao(): MatchResultDao
    abstract fun leaderboardDao(): LeaderboardDao
    abstract fun walletDao(): WalletDao
    abstract fun teamDao(): TeamDao
    abstract fun notificationDao(): NotificationDao
    abstract fun ticketDao(): TicketDao
    abstract fun couponDao(): CouponDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ff_tournament_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

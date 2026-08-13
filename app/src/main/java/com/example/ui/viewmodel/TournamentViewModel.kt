package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import com.example.data.repository.TournamentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TournamentViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    val repository = TournamentRepository(db)

    // UI Feedback Message
    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    // Search and Category Filter State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("ALL") // "ALL", "UPCOMING", "LIVE", "COMPLETED", "FREE", "PAID", "SOLO", "SQUAD", "CS"
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Selected Tournament for Details
    private val _selectedTournament = MutableStateFlow<Tournament?>(null)
    val selectedTournament: StateFlow<Tournament?> = _selectedTournament.asStateFlow()

    // Leaderboard timeframe & type
    private val _leaderboardTimeframe = MutableStateFlow("WEEKLY")
    val leaderboardTimeframe: StateFlow<String> = _leaderboardTimeframe.asStateFlow()

    private val _leaderboardType = MutableStateFlow("PLAYER")
    val leaderboardType: StateFlow<String> = _leaderboardType.asStateFlow()

    // StateFlows from Repository
    val userProfile: StateFlow<UserProfile?> = repository.userProfileFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allTournaments: StateFlow<List<Tournament>> = repository.tournamentsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val featuredTournaments: StateFlow<List<Tournament>> = repository.tournamentsFlow.map { list ->
        list.filter { it.category == "FEATURED" || it.entryFee > 0.0 }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val upcomingTournaments: StateFlow<List<Tournament>> = repository.tournamentsFlow.map { list ->
        list.filter { it.status == "UPCOMING" }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val registrations: StateFlow<List<Registration>> = repository.registrationsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val walletTransactions: StateFlow<List<WalletTransaction>> = repository.transactionsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val transactions: StateFlow<List<WalletTransaction>> = walletTransactions

    val notifications: StateFlow<List<NotificationItem>> = repository.notificationsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val tickets: StateFlow<List<SupportTicket>> = repository.ticketsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val supportTickets: StateFlow<List<SupportTicket>> = tickets

    val results: StateFlow<List<MatchResult>> = repository.resultsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val matchResults: StateFlow<List<MatchResult>> = results

    val team: StateFlow<Team?> = repository.getTeamFlow("team_vipers").stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val myTeam: StateFlow<Team?> = team

    val teamMembers: StateFlow<List<TeamMember>> = repository.getTeamMembersFlow("team_vipers").stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredTournaments: StateFlow<List<Tournament>> = combine(
        allTournaments,
        searchQuery,
        selectedCategory
    ) { tournaments, query, cat ->
        tournaments.filter { tour ->
            val matchesQuery = query.isBlank() || tour.name.contains(query, ignoreCase = true) ||
                    tour.gameMode.contains(query, ignoreCase = true) ||
                    tour.mapName.contains(query, ignoreCase = true)

            val matchesCat = when (cat) {
                "ALL" -> true
                "UPCOMING" -> tour.status == "UPCOMING"
                "LIVE" -> tour.status == "LIVE"
                "COMPLETED" -> tour.status == "COMPLETED"
                "FREE" -> tour.entryFee == 0.0
                "PAID" -> tour.entryFee > 0.0
                "SOLO" -> tour.gameMode.equals("Solo", ignoreCase = true)
                "SQUAD" -> tour.gameMode.equals("Squad", ignoreCase = true)
                "CS" -> tour.gameMode.equals("Clash Squad", ignoreCase = true)
                else -> true
            }

            matchesQuery && matchesCat
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun selectTournament(tournament: Tournament?) {
        _selectedTournament.value = tournament
    }

    fun setLeaderboardFilter(timeframe: String, type: String) {
        _leaderboardTimeframe.value = timeframe
        _leaderboardType.value = type
    }

    fun joinTournament(tournamentId: String, couponCode: String? = null) {
        viewModelScope.launch {
            val res = repository.joinTournament(tournamentId, couponCode)
            res.onSuccess { msg ->
                _userMessage.value = msg
            }.onFailure { err ->
                _userMessage.value = err.message ?: "Failed to join tournament"
            }
        }
    }

    fun submitDeposit(amount: Double, method: String, number: String, trxId: String) {
        viewModelScope.launch {
            val res = repository.submitDepositRequest(amount, method, number, trxId)
            res.onSuccess { msg ->
                _userMessage.value = msg
            }.onFailure { err ->
                _userMessage.value = err.message ?: "Deposit request failed"
            }
        }
    }

    fun submitWithdrawal(amount: Double, method: String, account: String) {
        viewModelScope.launch {
            val res = repository.submitWithdrawalRequest(amount, method, account)
            res.onSuccess { msg ->
                _userMessage.value = msg
            }.onFailure { err ->
                _userMessage.value = err.message ?: "Withdrawal request failed"
            }
        }
    }

    fun claimDailyReward() {
        viewModelScope.launch {
            val res = repository.claimDailyReward()
            res.onSuccess { msg ->
                _userMessage.value = msg
            }.onFailure { err ->
                _userMessage.value = err.message ?: "Failed to claim reward"
            }
        }
    }

    fun redeemCoupon(code: String) {
        viewModelScope.launch {
            val res = repository.redeemCoupon(code)
            res.onSuccess { msg ->
                _userMessage.value = msg
            }.onFailure { err ->
                _userMessage.value = err.message ?: "Invalid or used coupon"
            }
        }
    }

    fun submitTicket(subject: String, category: String, description: String) {
        viewModelScope.launch {
            val res = repository.submitTicket(subject, category, description)
            res.onSuccess { msg ->
                _userMessage.value = msg
            }.onFailure { err ->
                _userMessage.value = err.message ?: "Failed to submit ticket"
            }
        }
    }

    fun createTeam(name: String, logoTag: String) {
        viewModelScope.launch {
            val res = repository.createTeam(name, logoTag)
            res.onSuccess { msg ->
                _userMessage.value = msg
            }.onFailure { err ->
                _userMessage.value = err.message ?: "Failed to create team"
            }
        }
    }

    fun updateProfileInfo(
        fullName: String,
        username: String,
        ffUid: String,
        nickname: String,
        phone: String,
        district: String
    ) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(
                fullName = fullName,
                username = username,
                freeFireUid = ffUid,
                freeFireNickname = nickname,
                phoneNumber = phone,
                district = district
            )
            repository.updateProfile(updated)
            _userMessage.value = "Profile updated successfully!"
        }
    }

    fun setCategory(category: String) {
        setSelectedCategory(category)
    }

    fun submitSupportTicket(subject: String, category: String, description: String) {
        submitTicket(subject, category, description)
    }

    fun submitDepositRequest(amount: Double, method: String, number: String, trxId: String) {
        submitDeposit(amount, method, number, trxId)
    }

    fun submitWithdrawalRequest(amount: Double, method: String, account: String) {
        submitWithdrawal(amount, method, account)
    }

    fun getLeaderboard(timeframe: String, type: String): Flow<List<LeaderboardEntry>> {
        return repository.getLeaderboardFlow(timeframe, type)
    }

    fun getRoomInfo(tournamentId: String): Flow<RoomInfo?> {
        return repository.getRoomInfoFlow(tournamentId)
    }

    fun updateProfile(
        fullName: String,
        username: String,
        ffUid: String,
        nickname: String,
        phone: String,
        district: String
    ) {
        updateProfileInfo(fullName, username, ffUid, nickname, phone, district)
    }
}

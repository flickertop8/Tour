package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.data.model.Tournament
import com.example.ui.components.BottomNavBar
import com.example.ui.components.NavigationTab
import com.example.ui.components.TopBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.NotificationScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.TeamScreen
import com.example.ui.screens.TournamentDetailDialog
import com.example.ui.screens.TournamentListScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.FFTournamentTheme
import com.example.ui.viewmodel.TournamentViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TournamentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FFTournamentTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

enum class SubScreen {
    MAIN, SETTINGS, NOTIFICATIONS, SUPPORT, TEAM, LEADERBOARD, REWARDS, AUTH
}

@Composable
fun MainAppScreen(viewModel: TournamentViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val featuredTournaments by viewModel.featuredTournaments.collectAsState()
    val upcomingTournaments by viewModel.upcomingTournaments.collectAsState()
    val allTournaments by viewModel.allTournaments.collectAsState()
    val registrations by viewModel.registrations.collectAsState()
    val matchResults by viewModel.matchResults.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val supportTickets by viewModel.supportTickets.collectAsState()
    val myTeam by viewModel.myTeam.collectAsState()
    val teamMembers by viewModel.teamMembers.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    var showSplash by remember { mutableStateOf(true) }
    var currentSubScreen by remember { mutableStateOf(SubScreen.MAIN) }
    var currentTab by remember { mutableStateOf(NavigationTab.HOME) }
    var selectedTournamentForDetail by remember { mutableStateOf<Tournament?>(null) }

    var leaderboardTimeframe by remember { mutableStateOf("WEEKLY") }
    var leaderboardType by remember { mutableStateOf("PLAYER") }

    // Toast Message Handler
    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            Toast.makeText(viewModel.getApplication(), msg, Toast.LENGTH_SHORT).show()
            viewModel.clearUserMessage()
        }
    }

    if (showSplash) {
        SplashScreen(onSplashFinished = { showSplash = false })
        return
    }

    if (currentSubScreen == SubScreen.AUTH) {
        AuthScreen(
            onLoginSuccess = {
                currentSubScreen = SubScreen.MAIN
            }
        )
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (currentSubScreen == SubScreen.MAIN) {
                TopBar(
                    title = "FF TOURNAMENT",
                    walletBalance = userProfile?.totalEarnings ?: 0.0,
                    unreadNotifications = notifications.size,
                    onWalletClick = { currentTab = NavigationTab.WALLET },
                    onNotificationClick = { currentSubScreen = SubScreen.NOTIFICATIONS }
                )
            }
        },
        bottomBar = {
            if (currentSubScreen == SubScreen.MAIN) {
                BottomNavBar(
                    selectedTab = currentTab,
                    onTabSelected = { currentTab = it }
                )
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBackground)
        ) {
            when (currentSubScreen) {
                SubScreen.SETTINGS -> {
                    SettingsScreen(
                        onBackClick = { currentSubScreen = SubScreen.MAIN },
                        onLogoutClick = {
                            currentSubScreen = SubScreen.AUTH
                        }
                    )
                }
                SubScreen.NOTIFICATIONS -> {
                    NotificationScreen(
                        notifications = notifications,
                        onBackClick = { currentSubScreen = SubScreen.MAIN }
                    )
                }
                SubScreen.SUPPORT -> {
                    SupportScreen(
                        tickets = supportTickets,
                        onSubmitTicket = { subj, cat, desc ->
                            viewModel.submitSupportTicket(subj, cat, desc)
                        },
                        onBackClick = { currentSubScreen = SubScreen.MAIN }
                    )
                }
                SubScreen.TEAM -> {
                    TeamScreen(
                        team = myTeam,
                        teamMembers = teamMembers,
                        onCreateTeam = { name, tag ->
                            viewModel.createTeam(name, tag)
                        },
                        onBackClick = { currentSubScreen = SubScreen.MAIN }
                    )
                }
                SubScreen.LEADERBOARD -> {
                    LeaderboardScreen(
                        timeframe = leaderboardTimeframe,
                        leaderboardType = leaderboardType,
                        onFilterChange = { tf, type ->
                            leaderboardTimeframe = tf
                            leaderboardType = type
                        },
                        getLeaderboardFlow = { tf, type ->
                            viewModel.getLeaderboard(tf, type)
                        },
                        onBackClick = { currentSubScreen = SubScreen.MAIN }
                    )
                }
                SubScreen.REWARDS -> {
                    RewardsScreen(
                        userProfile = userProfile,
                        onClaimDailyReward = { viewModel.claimDailyReward() },
                        onRedeemCoupon = { code -> viewModel.redeemCoupon(code) },
                        onBackClick = { currentSubScreen = SubScreen.MAIN }
                    )
                }
                SubScreen.MAIN -> {
                    when (currentTab) {
                        NavigationTab.HOME -> {
                            HomeScreen(
                                userProfile = userProfile,
                                featuredTournaments = featuredTournaments,
                                upcomingTournaments = upcomingTournaments,
                                selectedCategory = selectedCategory,
                                onCategorySelect = { viewModel.setCategory(it) },
                                onTournamentClick = { selectedTournamentForDetail = it },
                                onQuickJoinClick = { tour ->
                                    viewModel.joinTournament(tour.id, null)
                                },
                                onClaimDailyReward = { viewModel.claimDailyReward() },
                                onNavigateToRewards = { currentSubScreen = SubScreen.REWARDS },
                                onNavigateToTournaments = { currentTab = NavigationTab.TOURNAMENTS }
                            )
                        }
                        NavigationTab.TOURNAMENTS -> {
                            TournamentListScreen(
                                tournaments = allTournaments,
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                onSearchChange = { viewModel.setSearchQuery(it) },
                                onCategorySelect = { viewModel.setCategory(it) },
                                onTournamentClick = { selectedTournamentForDetail = it },
                                onQuickJoinClick = { tour ->
                                    viewModel.joinTournament(tour.id, null)
                                }
                            )
                        }
                        NavigationTab.MY_MATCHES -> {
                            MyMatchesScreen(
                                registrations = registrations,
                                matchResults = matchResults,
                                getRoomInfoFlow = { tournamentId ->
                                    viewModel.getRoomInfo(tournamentId)
                                },
                                onFileDispute = { tournamentId ->
                                    viewModel.submitSupportTicket(
                                        subject = "Match Result Dispute ($tournamentId)",
                                        category = "Result",
                                        description = "Disputing reported kills/rank for tournament ID $tournamentId."
                                    )
                                    currentSubScreen = SubScreen.SUPPORT
                                },
                                onNavigateToTournaments = { currentTab = NavigationTab.TOURNAMENTS }
                            )
                        }
                        NavigationTab.WALLET -> {
                            WalletScreen(
                                userProfile = userProfile,
                                transactions = transactions,
                                onSubmitDeposit = { amount, method, senderNum, trxId ->
                                    viewModel.submitDepositRequest(amount, method, senderNum, trxId)
                                },
                                onSubmitWithdrawal = { amount, method, accountNum ->
                                    viewModel.submitWithdrawalRequest(amount, method, accountNum)
                                }
                            )
                        }
                        NavigationTab.PROFILE -> {
                            ProfileScreen(
                                userProfile = userProfile,
                                onUpdateProfile = { name, un, uid, nick, phone, dist ->
                                    viewModel.updateProfile(name, un, uid, nick, phone, dist)
                                },
                                onNavigateToSettings = { currentSubScreen = SubScreen.SETTINGS }
                            )
                        }
                    }
                }
                else -> {}
            }
        }
    }

    // Detail Dialog
    selectedTournamentForDetail?.let { tour ->
        TournamentDetailDialog(
            tournament = tour,
            onDismiss = { selectedTournamentForDetail = null },
            onJoinTournament = { tournamentId, couponCode ->
                viewModel.joinTournament(tournamentId, couponCode)
                selectedTournamentForDetail = null
            },
            onReportProblem = { tournamentId ->
                selectedTournamentForDetail = null
                currentSubScreen = SubScreen.SUPPORT
            }
        )
    }
}

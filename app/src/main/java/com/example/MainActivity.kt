package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.HapticsManager
import com.example.audio.SoundEngine
import com.example.auth.signOutUser
import com.example.data.BoardThemeCatalog
import com.example.data.PlayerRepository
import com.example.data.UiState
import com.example.ui.components.FrostedCard3D
import com.example.ui.components.Glossy3DButton
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DailyRewardsScreen
import com.example.ui.screens.GameBoardScreen
import com.example.ui.screens.IslandMapScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.ThemeShopScreen
import com.example.ui.theme.DeepOcean
import com.example.ui.theme.LagoonTurquoise
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SoftMintText
import com.example.ui.theme.TropicCrushTheme
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.PlayerViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TropicCrushTheme {
                TropicCrushRoot()
            }
        }
    }
}

private sealed interface AppScreen {
    data object IslandMap : AppScreen
    data class PlayingLevel(val levelNumber: Int) : AppScreen
    data object DailyRewards : AppScreen
    data object ThemeShop : AppScreen
}

@Composable
private fun TropicCrushRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        )
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            AuthenticatedTropicCrushApp(currentUserId = uid)
        }
    }
}

@Composable
private fun AuthenticatedTropicCrushApp(currentUserId: String) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val soundEngine = remember { SoundEngine() }
    val haptics = remember(appContext) { HapticsManager(appContext) }
    val repository = remember(appContext, currentUserId) { PlayerRepository(appContext) }

    val playerViewModel: PlayerViewModel = viewModel(
        key = "player_$currentUserId",
        factory = viewModelFactory {
            initializer { PlayerViewModel(repository) }
        },
    )
    val gameViewModel: GameViewModel = viewModel(
        key = "game_$currentUserId",
        factory = viewModelFactory {
            initializer { GameViewModel(soundEngine, haptics) }
        },
    )

    val dashboardUiState by playerViewModel.dashboardState.collectAsStateWithLifecycle()
    val statusBanner by playerViewModel.statusBanner.collectAsStateWithLifecycle()
    val isMutating by playerViewModel.isMutating.collectAsStateWithLifecycle()

    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.IslandMap) }
    var showSettings by remember { mutableStateOf(false) }

    // Keep audio & haptics synced with the cloud profile
    val loadedProfile = (dashboardUiState as? UiState.Success)?.data?.profile
    LaunchedEffect(loadedProfile?.sfxEnabled, loadedProfile?.hapticsEnabled) {
        if (loadedProfile != null) {
            soundEngine.enabled = loadedProfile.sfxEnabled
            haptics.enabled = loadedProfile.hapticsEnabled
        }
    }

    // Auto-dismiss status toast after 2.6 seconds
    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(2_600L)
            playerViewModel.clearBanner()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val uiState = dashboardUiState) {
            UiState.Loading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF063245), DeepOcean))
                        ),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MangoGold, strokeWidth = 4.dp, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Syncing Tropical Island…",
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftMintText,
                        )
                    }
                }
            }

            is UiState.Error -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DeepOcean)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(24.dp),
                ) {
                    FrostedCard3D(borderColor = MaterialTheme.colorScheme.error) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(24.dp),
                        ) {
                            Text("Cloud Sync Interrupted", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            Text(
                                text = uiState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftMintText,
                                textAlign = TextAlign.Center,
                            )
                            Glossy3DButton(
                                text = "Sign Out & Retry",
                                tag = "error_sign_out_button",
                                onClick = { signOutUser(credentialManager, scope) },
                            )
                        }
                    }
                }
            }

            is UiState.Success -> {
                val dashboard = uiState.data
                val boardTheme = BoardThemeCatalog.byId(dashboard.profile.selectedThemeId)

                when (val screen = currentScreen) {
                    AppScreen.IslandMap -> {
                        IslandMapScreen(
                            dashboard = dashboard,
                            onPlayLevel = { levelNum ->
                                gameViewModel.startLevel(levelNum)
                                currentScreen = AppScreen.PlayingLevel(levelNum)
                            },
                            onOpenDailyRewards = { currentScreen = AppScreen.DailyRewards },
                            onOpenThemes = { currentScreen = AppScreen.ThemeShop },
                            onOpenSettings = { showSettings = true },
                            onButtonSound = {
                                soundEngine.playButtonClick()
                                haptics.tickLight()
                            },
                        )
                    }

                    is AppScreen.PlayingLevel -> {
                        GameBoardScreen(
                            gameViewModel = gameViewModel,
                            boardTheme = boardTheme,
                            coins = dashboard.profile.coins,
                            sfxEnabled = dashboard.profile.sfxEnabled,
                            onToggleSfx = {
                                val nextSfx = !dashboard.profile.sfxEnabled
                                soundEngine.enabled = nextSfx
                                playerViewModel.updateSettings(
                                    displayName = dashboard.profile.displayName,
                                    sfxEnabled = nextSfx,
                                    hapticsEnabled = dashboard.profile.hapticsEnabled,
                                )
                            },
                            onVictoryAchieved = { lvl, score, stars, coinReward ->
                                playerViewModel.recordLevelVictory(lvl, score, stars, coinReward)
                            },
                            onBuyExtraMoves = { onSuccess ->
                                playerViewModel.spendCoinsForExtraMoves(100) { ok ->
                                    if (ok) onSuccess()
                                }
                            },
                            onNextLevel = { nextLevel ->
                                gameViewModel.startLevel(nextLevel)
                                currentScreen = AppScreen.PlayingLevel(nextLevel)
                            },
                            onExitToMap = {
                                soundEngine.playButtonClick()
                                currentScreen = AppScreen.IslandMap
                            },
                        )
                    }

                    AppScreen.DailyRewards -> {
                        DailyRewardsScreen(
                            dashboard = dashboard,
                            isMutating = isMutating,
                            soundEngine = soundEngine,
                            haptics = haptics,
                            onClaimStreak = { onClaimed ->
                                playerViewModel.claimDailyStreakReward(onClaimed)
                            },
                            onRecordSpinPrize = { prize, isFree, cost, onDone ->
                                playerViewModel.recordSpinWheelPrize(prize, isFree, cost, onDone)
                            },
                            onBack = { currentScreen = AppScreen.IslandMap },
                        )
                    }

                    AppScreen.ThemeShop -> {
                        ThemeShopScreen(
                            profile = dashboard.profile,
                            isMutating = isMutating,
                            onSelectOrUnlockTheme = { theme ->
                                playerViewModel.unlockOrSelectTheme(theme)
                            },
                            onButtonSound = {
                                soundEngine.playButtonClick()
                                haptics.tickLight()
                            },
                            onBack = { currentScreen = AppScreen.IslandMap },
                        )
                    }
                }

                if (showSettings) {
                    SettingsDialog(
                        profile = dashboard.profile,
                        onSaveSettings = { name, sfx, hap ->
                            soundEngine.enabled = sfx
                            haptics.enabled = hap
                            playerViewModel.updateSettings(name, sfx, hap)
                        },
                        onSignOut = {
                            signOutUser(credentialManager, scope)
                        },
                        onDismiss = { showSettings = false },
                    )
                }
            }
        }

        // Glossy floating status banner toast
        AnimatedVisibility(
            visible = statusBanner != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 20.dp, end = 20.dp),
        ) {
            statusBanner?.let { msg ->
                Box(
                    modifier = Modifier
                        .shadow(12.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(DeepOcean.copy(alpha = 0.94f))
                        .border(1.5.dp, LagoonTurquoise, RoundedCornerShape(50))
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.titleSmall,
                        color = MangoGold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

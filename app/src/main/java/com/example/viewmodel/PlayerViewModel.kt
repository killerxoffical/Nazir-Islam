package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BoardThemeSpec
import com.example.data.DailyRewardCatalog
import com.example.data.LevelRecord
import com.example.data.PlayerRepository
import com.example.data.SpinWheelPrize
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PlayerDashboardData(
    val profile: UserProfile,
    val levels: Map<Int, LevelRecord>,
    val canClaimDailyStreak: Boolean,
    val nextStreakDayToClaim: Int,
    val canFreeSpinToday: Boolean,
) {
    val hasDailyRewardAvailable: Boolean
        get() = canClaimDailyStreak || canFreeSpinToday
}

class PlayerViewModel(
    private val repository: PlayerRepository,
) : ViewModel() {

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    init {
        viewModelScope.launch {
            val defaultName = Firebase.auth.currentUser?.displayName ?: "Island Explorer"
            repository.ensureProfileExists(defaultName)
        }
    }

    val dashboardState: StateFlow<UiState<PlayerDashboardData>> = combine(
        repository.observeProfile(),
        repository.observeLevels(),
    ) { profile, levels ->
        val resolvedProfile = profile ?: UserProfile(
            userId = Firebase.auth.currentUser?.uid.orEmpty(),
            displayName = Firebase.auth.currentUser?.displayName ?: "Island Explorer",
        )
        val today = todayDateString()
        val yesterday = yesterdayDateString()
        val canClaimStreak = resolvedProfile.lastDailyClaimDate != today
        val nextDay = when {
            !canClaimStreak -> resolvedProfile.streakDay.coerceIn(1, 7)
            resolvedProfile.lastDailyClaimDate == yesterday && resolvedProfile.streakDay in 1..6 ->
                resolvedProfile.streakDay + 1
            else -> 1
        }
        val canFreeSpin = resolvedProfile.lastSpinDate != today

        UiState.Success(
            PlayerDashboardData(
                profile = resolvedProfile,
                levels = levels,
                canClaimDailyStreak = canClaimStreak,
                nextStreakDayToClaim = nextDay,
                canFreeSpinToday = canFreeSpin,
            )
        ) as UiState<PlayerDashboardData>
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        emit(UiState.Error(rootError.message ?: "Unable to sync tropical island progress"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = UiState.Loading,
    )

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun recordLevelVictory(
        levelNumber: Int,
        score: Int,
        starsEarned: Int,
        coinReward: Int,
    ) {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val result = repository.recordLevelCompletion(
                levelNumber = levelNumber,
                score = score,
                starsEarned = starsEarned,
                coinReward = coinReward,
                currentProfile = current.profile,
                existingLevel = current.levels[levelNumber],
                allLevels = current.levels,
            )
            result.onFailure {
                _statusBanner.value = "Progress saved locally; cloud sync will retry."
            }
        }
    }

    fun spendCoinsForExtraMoves(cost: Int = 100, onResult: (Boolean) -> Unit) {
        val current = (dashboardState.value as? UiState.Success)?.data
        if (current == null || current.profile.coins < cost) {
            _statusBanner.value = "Not enough Tropical Coins! Spin the Daily Wheel for more."
            onResult(false)
            return
        }
        viewModelScope.launch {
            val res = repository.spendCoins(cost, current.profile)
            onResult(res.isSuccess)
            res.onFailure {
                _statusBanner.value = "Could not complete purchase right now."
            }
        }
    }

    fun claimDailyStreakReward(onClaimed: (Int) -> Unit) {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        if (!current.canClaimDailyStreak || _isMutating.value) return
        val day = current.nextStreakDayToClaim.coerceIn(1, 7)
        val reward = DailyRewardCatalog.sevenDayStreak[day - 1]
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.claimDailyStreak(
                todayDate = todayDateString(),
                newStreakDay = day,
                rewardCoins = reward.coins,
                currentProfile = current.profile,
            )
            _isMutating.value = false
            res.onSuccess {
                _statusBanner.value = "+${reward.coins} Coins claimed for Day $day!"
                onClaimed(reward.coins)
            }.onFailure {
                _statusBanner.value = "Unable to claim streak reward right now."
            }
        }
    }

    fun recordSpinWheelPrize(
        prize: SpinWheelPrize,
        isFreeSpin: Boolean,
        spinCost: Int,
        onRecorded: () -> Unit,
    ) {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.recordDailySpin(
                todayDate = todayDateString(),
                rewardCoins = prize.coins,
                spinCost = if (isFreeSpin) 0 else spinCost,
                isFreeSpin = isFreeSpin,
                currentProfile = current.profile,
            )
            _isMutating.value = false
            res.onSuccess {
                _statusBanner.value = if (prize.isJackpot) {
                    "JACKPOT! +${prize.coins} Tropical Coins!"
                } else {
                    "You won +${prize.coins} Tropical Coins!"
                }
                onRecorded()
            }.onFailure {
                _statusBanner.value = "Could not save spin prize."
            }
        }
    }

    fun unlockOrSelectTheme(theme: BoardThemeSpec) {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        val unlocked = theme.id in current.profile.unlockedThemes
        if (!unlocked && current.profile.coins < theme.priceCoins) {
            _statusBanner.value = "Need ${theme.priceCoins} Coins to unlock ${theme.title}."
            return
        }
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.unlockOrSelectTheme(
                themeId = theme.id,
                priceCoins = theme.priceCoins,
                currentProfile = current.profile,
            )
            _isMutating.value = false
            res.onSuccess {
                _statusBanner.value = if (unlocked) {
                    "${theme.title} theme equipped!"
                } else {
                    "Unlocked & equipped ${theme.title}!"
                }
            }.onFailure {
                _statusBanner.value = "Unable to update theme."
            }
        }
    }

    fun updateSettings(displayName: String, sfxEnabled: Boolean, hapticsEnabled: Boolean) {
        viewModelScope.launch {
            val res = repository.updateSettings(displayName, sfxEnabled, hapticsEnabled)
            res.onSuccess {
                _statusBanner.value = "Settings synced to cloud"
            }.onFailure {
                _statusBanner.value = "Unable to save settings"
            }
        }
    }

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }
}

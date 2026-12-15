package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PlayerRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLevels(): Flow<Map<Int, LevelRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/levels"
        emitAll(
            db.collection("users").document(uid).collection("levels")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LevelRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).associateBy { it.levelNumber }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(rawDisplayName: String?): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val cleanName = rawDisplayName?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?.take(60)
                    ?: "Island Explorer"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "coins" to 250,
                    "highestUnlockedLevel" to 1,
                    "totalStars" to 0,
                    "streakDay" to 0,
                    "lastDailyClaimDate" to "",
                    "lastSpinDate" to "",
                    "selectedThemeId" to "lagoon",
                    "unlockedThemes" to listOf("lagoon"),
                    "sfxEnabled" to true,
                    "hapticsEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordLevelCompletion(
        levelNumber: Int,
        score: Int,
        starsEarned: Int,
        coinReward: Int,
        currentProfile: UserProfile,
        existingLevel: LevelRecord?,
        allLevels: Map<Int, LevelRecord>,
    ): Result<Unit> {
        val safeLevel = levelNumber.coerceIn(1, 15)
        val safeScore = score.coerceIn(0, 10_000_000)
        val safeStars = starsEarned.coerceIn(1, 3)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/levels/level_$safeLevel"
        return try {
            val uid = requireUserId()
            val levelDocRef = db.collection("users").document(uid)
                .collection("levels").document("level_$safeLevel")
            docPath = levelDocRef.path

            val bestScore = maxOf(existingLevel?.bestScore ?: 0, safeScore)
            val bestStars = maxOf(existingLevel?.stars ?: 0, safeStars)

            if (existingLevel == null) {
                val createPayload = mapOf(
                    "levelNumber" to safeLevel,
                    "bestScore" to bestScore,
                    "stars" to bestStars,
                    "completed" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                levelDocRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "bestScore" to bestScore,
                    "stars" to bestStars,
                    "completed" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                levelDocRef.update(updatePayload).await()
            }

            // Recompute total stars cleanly across all levels
            val updatedStarMap = allLevels.toMutableMap()
            updatedStarMap[safeLevel] = (existingLevel ?: LevelRecord(levelNumber = safeLevel))
                .copy(bestScore = bestScore, stars = bestStars, completed = true)
            val newTotalStars = updatedStarMap.values.sumOf { it.stars }.coerceIn(0, 45)
            val newHighestUnlocked = maxOf(currentProfile.highestUnlockedLevel, (safeLevel + 1).coerceAtMost(15))
                .coerceIn(1, 15)
            val newCoins = (currentProfile.coins + coinReward.coerceAtLeast(0)).coerceIn(0, 10_000_000)

            val profileRef = db.collection("users").document(uid)
            docPath = profileRef.path
            profileRef.update(
                mapOf(
                    "coins" to newCoins,
                    "highestUnlockedLevel" to newHighestUnlocked,
                    "totalStars" to newTotalStars,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun spendCoins(amount: Int, currentProfile: UserProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(amount > 0 && currentProfile.coins >= amount) { "Insufficient coins" }
            val profileRef = db.collection("users").document(uid)
            docPath = profileRef.path
            val newCoins = (currentProfile.coins - amount).coerceIn(0, 10_000_000)
            profileRef.update(
                mapOf(
                    "coins" to newCoins,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimDailyStreak(
        todayDate: String,
        newStreakDay: Int,
        rewardCoins: Int,
        currentProfile: UserProfile,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(todayDate.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) { "Invalid date string" }
            val profileRef = db.collection("users").document(uid)
            docPath = profileRef.path
            val newCoins = (currentProfile.coins + rewardCoins.coerceAtLeast(0)).coerceIn(0, 10_000_000)
            profileRef.update(
                mapOf(
                    "coins" to newCoins,
                    "streakDay" to newStreakDay.coerceIn(1, 7),
                    "lastDailyClaimDate" to todayDate,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordDailySpin(
        todayDate: String,
        rewardCoins: Int,
        spinCost: Int,
        isFreeSpin: Boolean,
        currentProfile: UserProfile,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val profileRef = db.collection("users").document(uid)
            docPath = profileRef.path
            val netCoins = (currentProfile.coins - spinCost + rewardCoins).coerceIn(0, 10_000_000)
            val updates = if (isFreeSpin) {
                require(todayDate.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) { "Invalid date string" }
                mapOf(
                    "coins" to netCoins,
                    "lastSpinDate" to todayDate,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            } else {
                mapOf(
                    "coins" to netCoins,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            }
            profileRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun unlockOrSelectTheme(
        themeId: String,
        priceCoins: Int,
        currentProfile: UserProfile,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(themeId in setOf("lagoon", "sunset", "tiki")) { "Invalid theme" }
            val alreadyUnlocked = themeId in currentProfile.unlockedThemes
            val cost = if (alreadyUnlocked) 0 else priceCoins
            require(currentProfile.coins >= cost) { "Not enough coins" }

            val newUnlocked = if (alreadyUnlocked) {
                currentProfile.unlockedThemes
            } else {
                (currentProfile.unlockedThemes + themeId).distinct().take(5)
            }
            val newCoins = (currentProfile.coins - cost).coerceIn(0, 10_000_000)
            val profileRef = db.collection("users").document(uid)
            docPath = profileRef.path
            profileRef.update(
                mapOf(
                    "coins" to newCoins,
                    "selectedThemeId" to themeId,
                    "unlockedThemes" to newUnlocked,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSettings(
        displayName: String,
        sfxEnabled: Boolean,
        hapticsEnabled: Boolean,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60).ifEmpty { "Island Explorer" }
            val profileRef = db.collection("users").document(uid)
            docPath = profileRef.path
            profileRef.update(
                mapOf(
                    "displayName" to cleanName,
                    "sfxEnabled" to sfxEnabled,
                    "hapticsEnabled" to hapticsEnabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}

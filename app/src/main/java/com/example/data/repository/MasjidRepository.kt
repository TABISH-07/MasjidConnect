package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.R
import com.example.data.local.MasjidDao
import com.example.data.local.MosqueEntity
import com.example.data.local.PendingTimingUpdateEntity
import com.example.data.local.SeedMosquesAndZikr
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.AdminRole
import com.example.data.remote.FirestoreAdminAssignment
import com.example.data.remote.FirestoreMosque
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.worker.SyncWorker
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val TAG = "MasjidRepository"
private const val BOOTSTRAP_SUPER_ADMIN_EMAIL = "masabahmed201@gmail.com"

sealed interface TimingSaveOutcome {
    data object SyncedNow : TimingSaveOutcome
    data object SavedPendingOffline : TimingSaveOutcome
    data class ConflictDetected(val serverVersion: Long) : TimingSaveOutcome
}

class MasjidRepository(
    private val appContext: Context,
    private val db: FirebaseFirestore,
    private val dao: MasjidDao,
    private val prefs: UserPreferencesRepository,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(
        context: Context,
        dao: MasjidDao,
        prefs: UserPreferencesRepository
    ) : this(
        appContext = context.applicationContext,
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        dao = dao,
        prefs = prefs
    )

    fun observeActiveMosques(): Flow<List<MosqueEntity>> = dao.observeActiveMosques()

    fun observeAllMosques(): Flow<List<MosqueEntity>> = dao.observeAllMosques()

    fun observeMosqueById(id: String): Flow<MosqueEntity?> = dao.observeMosqueById(id)

    fun observePendingUpdates(): Flow<List<PendingTimingUpdateEntity>> = dao.observePendingUpdates()

    fun observePendingUpdateForMosque(mosqueId: String): Flow<PendingTimingUpdateEntity?> =
        dao.observePendingUpdateForMosque(mosqueId)

    fun isNetworkAvailable(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun refreshMosquesFromCloud(includeInactiveForSuperAdmin: Boolean = false): Result<Int> {
        val path = "mosques"
        return try {
            val query = if (includeInactiveForSuperAdmin) {
                db.collection(path)
            } else {
                db.collection(path).whereEqualTo("active", true)
            }
            val snapshot = query.get().await()
            val cloudMosques = snapshot.documents.mapNotNull { doc ->
                doc.toObject(FirestoreMosque::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.toEntity(isSynced = true)
            }
            if (cloudMosques.isNotEmpty()) {
                dao.upsertMosques(cloudMosques)
            }
            prefs.setLastCloudSyncMillis(System.currentTimeMillis())
            Result.success(cloudMosques.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    /**
     * Resolves the signed-in Google user's role against Firestore security rules.
     */
    suspend fun resolveAdminRole(): AdminRole {
        val user = auth.currentUser ?: return AdminRole.SignedOut
        val email = user.email?.lowercase()?.trim().orEmpty()
        val displayName = user.displayName?.takeIf { it.isNotBlank() } ?: email

        if (email == BOOTSTRAP_SUPER_ADMIN_EMAIL && user.isEmailVerified) {
            // Ensure default Kahuta mosques are seeded in Firestore if cloud directory is empty
            seedKahutaMosquesIfCloudEmpty(user.uid, email)
            return AdminRole.SuperAdmin(uid = user.uid, email = email, displayName = displayName)
        }

        // Check /super_admins/{uid}
        try {
            val superDoc = db.collection("super_admins").document(user.uid).get().await()
            if (superDoc.exists()) {
                seedKahutaMosquesIfCloudEmpty(user.uid, email)
                return AdminRole.SuperAdmin(uid = user.uid, email = email, displayName = displayName)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Super admin lookup skipped: ${e.message}")
        }

        // Check /admin_assignments/{email}
        if (email.isNotBlank() && user.isEmailVerified) {
            val path = "admin_assignments/$email"
            try {
                val assignDoc = db.collection("admin_assignments").document(email).get().await()
                if (assignDoc.exists()) {
                    val assignment = assignDoc.toObject(
                        FirestoreAdminAssignment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    if (assignment != null && assignment.active && assignment.assignedMosqueId.isNotBlank()) {
                        // Cache assigned mosque locally even if newly assigned
                        refreshSingleMosque(assignment.assignedMosqueId)
                        return AdminRole.MosqueAdmin(
                            uid = user.uid,
                            email = email,
                            displayName = assignment.displayName.ifBlank { displayName },
                            assignedMosqueId = assignment.assignedMosqueId,
                            assignedMosqueName = assignment.assignedMosqueName
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.GET, path)
            }
        }

        return AdminRole.Unauthorized(
            uid = user.uid,
            email = email,
            reason = "Your Google account ($email) is not yet assigned to a mosque. Contact Super Admin ($BOOTSTRAP_SUPER_ADMIN_EMAIL) to assign your account."
        )
    }

    private suspend fun refreshSingleMosque(mosqueId: String) {
        val path = "mosques/$mosqueId"
        try {
            val doc = db.collection("mosques").document(mosqueId).get().await()
            val entity = doc.toObject(FirestoreMosque::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toEntity(isSynced = true)
            if (entity != null) {
                dao.upsertMosque(entity)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
        }
    }

    private suspend fun seedKahutaMosquesIfCloudEmpty(uid: String, email: String) {
        try {
            val existing = db.collection("mosques").limit(1).get().await()
            if (existing.isEmpty) {
                val seeds = SeedMosquesAndZikr.kahutaMosques()
                for (mosque in seeds) {
                    val payload = mapOf(
                        "name" to mosque.name,
                        "area" to mosque.area,
                        "address" to mosque.address,
                        "city" to mosque.city,
                        "fajrTime" to mosque.fajrTime,
                        "zuhrTime" to mosque.zuhrTime,
                        "asrTime" to mosque.asrTime,
                        "maghribTime" to mosque.maghribTime,
                        "ishaTime" to mosque.ishaTime,
                        "jumuahTime" to mosque.jumuahTime,
                        "active" to true,
                        "version" to 1L,
                        "updatedByUid" to uid,
                        "updatedByEmail" to email,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("mosques").document(mosque.id).set(payload).await()
                }
                refreshMosquesFromCloud(includeInactiveForSuperAdmin = true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "mosques")
        }
    }

    /**
     * Saves confirmed timing edits locally as Pending Sync first (never mutating official synced
     * public timings while offline), then attempts immediate cloud transaction if online, or
     * schedules WorkManager to upload automatically when connectivity returns.
     */
    suspend fun submitPrayerTimingUpdate(
        mosque: MosqueEntity,
        fajr: String,
        zuhr: String,
        asr: String,
        maghrib: String,
        isha: String,
        jumuah: String
    ): Result<TimingSaveOutcome> {
        return try {
            val user = auth.currentUser
                ?: error("Admin must sign in with Google before updating prayer timings.")
            val email = user.email?.lowercase()?.trim().orEmpty()
            require(fajr.length in 4..16 && zuhr.length in 4..16 && asr.length in 4..16 &&
                maghrib.length in 4..16 && isha.length in 4..16 && jumuah.length in 4..16) {
                "All prayer timings must be between 4 and 16 characters."
            }

            val pending = PendingTimingUpdateEntity(
                mosqueId = mosque.id,
                mosqueName = mosque.name,
                fajrTime = fajr.trim(),
                zuhrTime = zuhr.trim(),
                asrTime = asr.trim(),
                maghribTime = maghrib.trim(),
                ishaTime = isha.trim(),
                jumuahTime = jumuah.trim(),
                expectedVersion = mosque.version,
                updatedByUid = user.uid,
                updatedByEmail = email,
                localUpdatedAtMillis = System.currentTimeMillis(),
                syncStatus = "PENDING_SYNC"
            )
            dao.upsertPendingUpdate(pending)

            if (!isNetworkAvailable()) {
                SyncWorker.enqueueImmediateSync(appContext)
                return Result.success(TimingSaveOutcome.SavedPendingOffline)
            }

            val syncOutcome = syncSinglePendingUpdate(pending)
            if (syncOutcome.isSuccess) {
                Result.success(syncOutcome.getOrThrow())
            } else {
                // Keep as Pending Sync and schedule WorkManager retry
                SyncWorker.enqueueImmediateSync(appContext)
                Result.success(TimingSaveOutcome.SavedPendingOffline)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncAllPendingUpdates(): Result<Int> {
        val pendingList = dao.getSyncablePendingUpdates()
        var syncedCount = 0
        var lastError: Throwable? = null

        for (pending in pendingList) {
            val res = syncSinglePendingUpdate(pending)
            if (res.isSuccess) {
                if (res.getOrNull() == TimingSaveOutcome.SyncedNow) {
                    syncedCount++
                }
            } else {
                lastError = res.exceptionOrNull()
            }
        }
        return if (lastError != null && syncedCount == 0 && pendingList.isNotEmpty()) {
            Result.failure(lastError)
        } else {
            Result.success(syncedCount)
        }
    }

    private suspend fun syncSinglePendingUpdate(pending: PendingTimingUpdateEntity): Result<TimingSaveOutcome> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Admin session expired. Sign in again to sync."))
        val path = "mosques/${pending.mosqueId}"
        val docRef = db.collection("mosques").document(pending.mosqueId)

        return try {
            dao.upsertPendingUpdate(pending.copy(syncStatus = "SYNCING", errorMessage = null))

            val outcome = db.runTransaction { tx ->
                val snapshot = tx.get(docRef)
                if (!snapshot.exists()) {
                    throw IllegalStateException("Mosque record no longer exists on server.")
                }
                val serverMosque = snapshot.toObject(
                    FirestoreMosque::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: throw IllegalStateException("Invalid mosque document.")

                if (serverMosque.version != pending.expectedVersion) {
                    // Conflict detected! Do not overwrite newer server data silently.
                    return@runTransaction serverMosque
                }

                val nextVersion = serverMosque.version + 1L
                tx.update(
                    docRef,
                    mapOf(
                        "fajrTime" to pending.fajrTime,
                        "zuhrTime" to pending.zuhrTime,
                        "asrTime" to pending.asrTime,
                        "maghribTime" to pending.maghribTime,
                        "ishaTime" to pending.ishaTime,
                        "jumuahTime" to pending.jumuahTime,
                        "version" to nextVersion,
                        "updatedByUid" to user.uid,
                        "updatedByEmail" to (user.email?.lowercase() ?: pending.updatedByEmail),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()

            if (outcome != null) {
                // Server changed while offline -> store conflict details for user resolution
                dao.upsertPendingUpdate(
                    pending.copy(
                        syncStatus = "CONFLICT",
                        conflictServerFajr = outcome.fajrTime,
                        conflictServerZuhr = outcome.zuhrTime,
                        conflictServerAsr = outcome.asrTime,
                        conflictServerMaghrib = outcome.maghribTime,
                        conflictServerIsha = outcome.ishaTime,
                        conflictServerJumuah = outcome.jumuahTime,
                        conflictServerVersion = outcome.version,
                        errorMessage = "Server timings were updated (v${outcome.version}) while you were offline."
                    )
                )
                dao.upsertMosque(outcome.toEntity(isSynced = true))
                Result.success(TimingSaveOutcome.ConflictDetected(outcome.version))
            } else {
                refreshSingleMosque(pending.mosqueId)
                dao.deletePendingUpdate(pending.mosqueId)
                prefs.setLastCloudSyncMillis(System.currentTimeMillis())
                Result.success(TimingSaveOutcome.SyncedNow)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val isNetworkOrTransient = e is FirebaseFirestoreException &&
                (e.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
                    e.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED)
            dao.upsertPendingUpdate(
                pending.copy(
                    syncStatus = if (isNetworkOrTransient) "PENDING_SYNC" else "FAILED",
                    errorMessage = e.localizedMessage ?: "Sync failed"
                )
            )
            Result.failure(e)
        }
    }

    suspend fun resolveConflictKeepServer(mosqueId: String): Result<Unit> {
        return try {
            refreshSingleMosque(mosqueId)
            dao.deletePendingUpdate(mosqueId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resolveConflictForceLocal(pending: PendingTimingUpdateEntity): Result<TimingSaveOutcome> {
        val latestServerVersion = pending.conflictServerVersion ?: (pending.expectedVersion + 1L)
        val rebased = pending.copy(
            expectedVersion = latestServerVersion,
            syncStatus = "PENDING_SYNC",
            errorMessage = null
        )
        dao.upsertPendingUpdate(rebased)
        return syncSinglePendingUpdate(rebased)
    }

    // --- Super Admin Operations ---

    suspend fun createMosque(
        id: String,
        name: String,
        area: String,
        address: String,
        fajr: String,
        zuhr: String,
        asr: String,
        maghrib: String,
        isha: String,
        jumuah: String
    ): Result<Unit> {
        val sanitizedId = id.trim().lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")
        val path = "mosques/$sanitizedId"
        return try {
            val user = auth.currentUser ?: error("Sign in required.")
            require(sanitizedId.isNotBlank()) { "Mosque ID cannot be blank." }
            require(name.trim().length in 2..100) { "Mosque name must be 2–100 characters." }
            require(area.trim().length in 2..80) { "Area must be 2–80 characters." }
            require(address.trim().length in 4..200) { "Address must be 4–200 characters." }

            val payload = mapOf(
                "name" to name.trim(),
                "area" to area.trim(),
                "address" to address.trim(),
                "city" to "Kahuta",
                "fajrTime" to fajr.trim(),
                "zuhrTime" to zuhr.trim(),
                "asrTime" to asr.trim(),
                "maghribTime" to maghrib.trim(),
                "ishaTime" to isha.trim(),
                "jumuahTime" to jumuah.trim(),
                "active" to true,
                "version" to 1L,
                "updatedByUid" to user.uid,
                "updatedByEmail" to (user.email?.lowercase() ?: ""),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("mosques").document(sanitizedId).set(payload).await()
            refreshMosquesFromCloud(includeInactiveForSuperAdmin = true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMosqueBySuperAdmin(
        mosque: MosqueEntity,
        name: String,
        area: String,
        address: String,
        fajr: String,
        zuhr: String,
        asr: String,
        maghrib: String,
        isha: String,
        jumuah: String,
        active: Boolean
    ): Result<Unit> {
        val path = "mosques/${mosque.id}"
        return try {
            val user = auth.currentUser ?: error("Sign in required.")
            require(name.trim().length in 2..100) { "Mosque name must be 2–100 characters." }
            require(area.trim().length in 2..80) { "Area must be 2–80 characters." }
            require(address.trim().length in 4..200) { "Address must be 4–200 characters." }

            db.collection("mosques").document(mosque.id).update(
                mapOf(
                    "name" to name.trim(),
                    "area" to area.trim(),
                    "address" to address.trim(),
                    "fajrTime" to fajr.trim(),
                    "zuhrTime" to zuhr.trim(),
                    "asrTime" to asr.trim(),
                    "maghribTime" to maghrib.trim(),
                    "ishaTime" to isha.trim(),
                    "jumuahTime" to jumuah.trim(),
                    "active" to active,
                    "version" to mosque.version + 1L,
                    "updatedByUid" to user.uid,
                    "updatedByEmail" to (user.email?.lowercase() ?: ""),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            refreshMosquesFromCloud(includeInactiveForSuperAdmin = true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMosque(mosqueId: String): Result<Unit> {
        val path = "mosques/$mosqueId"
        return try {
            auth.currentUser ?: error("Sign in required.")
            db.collection("mosques").document(mosqueId).delete().await()
            dao.deleteMosqueById(mosqueId)
            dao.deletePendingUpdate(mosqueId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeAdminAssignments(): Flow<List<FirestoreAdminAssignment>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        db.collection("admin_assignments")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    FirestoreAdminAssignment::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError != null) {
                    handleFirestoreError(firestoreError, OperationType.LIST, "admin_assignments")
                }
                throw error
            }
            .collect { emit(it) }
    }

    suspend fun saveAdminAssignment(
        email: String,
        displayName: String,
        assignedMosqueId: String,
        assignedMosqueName: String,
        active: Boolean
    ): Result<Unit> {
        val cleanEmail = email.trim().lowercase()
        val path = "admin_assignments/$cleanEmail"
        return try {
            val user = auth.currentUser ?: error("Sign in required.")
            require(cleanEmail.matches(Regex("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$"))) {
                "Enter a valid Google email address."
            }
            require(displayName.trim().length in 2..80) { "Admin name must be 2–80 characters." }

            val docRef = db.collection("admin_assignments").document(cleanEmail)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to displayName.trim(),
                        "assignedMosqueId" to assignedMosqueId,
                        "assignedMosqueName" to assignedMosqueName,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "email" to cleanEmail,
                        "displayName" to displayName.trim(),
                        "assignedMosqueId" to assignedMosqueId,
                        "assignedMosqueName" to assignedMosqueName,
                        "active" to active,
                        "createdByUid" to user.uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminAssignment(email: String): Result<Unit> {
        val cleanEmail = email.trim().lowercase()
        val path = "admin_assignments/$cleanEmail"
        return try {
            auth.currentUser ?: error("Sign in required.")
            db.collection("admin_assignments").document(cleanEmail).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}

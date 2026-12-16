package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MosqueEntity
import com.example.data.local.PendingTimingUpdateEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.AdminRole
import com.example.data.remote.FirestoreAdminAssignment
import com.example.data.repository.MasjidRepository
import com.example.data.repository.TimingSaveOutcome
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MosqueViewModel"

sealed interface AdminActionState {
    data object Idle : AdminActionState
    data object Busy : AdminActionState
    data class Success(val message: String) : AdminActionState
    data class Error(val message: String) : AdminActionState
}

@OptIn(ExperimentalCoroutinesApi::class)
class MosqueViewModel(
    private val repository: MasjidRepository,
    private val prefs: UserPreferencesRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _syncBannerMessage = MutableStateFlow<String?>(null)
    val syncBannerMessage: StateFlow<String?> = _syncBannerMessage.asStateFlow()

    private val _adminRole = MutableStateFlow<AdminRole>(AdminRole.SignedOut)
    val adminRole: StateFlow<AdminRole> = _adminRole.asStateFlow()

    private val _adminActionState = MutableStateFlow<AdminActionState>(AdminActionState.Idle)
    val adminActionState: StateFlow<AdminActionState> = _adminActionState.asStateFlow()

    val userPreferences: StateFlow<UserPreferences> = prefs.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserPreferences())

    val activeMosques: StateFlow<List<MosqueEntity>> = repository.observeActiveMosques()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val filteredActiveMosques: StateFlow<List<MosqueEntity>> =
        combine(activeMosques, _searchQuery) { list, query ->
            val q = query.trim().lowercase()
            if (q.isBlank()) list
            else list.filter {
                it.name.lowercase().contains(q) ||
                    it.area.lowercase().contains(q) ||
                    it.address.lowercase().contains(q)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allMosquesForAdmin: StateFlow<List<MosqueEntity>> = repository.observeAllMosques()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val pendingUpdates: StateFlow<List<PendingTimingUpdateEntity>> = repository.observePendingUpdates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val selectedHomeMosque: StateFlow<MosqueEntity?> =
        combine(activeMosques, userPreferences) { list, userPref ->
            list.firstOrNull { it.id == userPref.selectedMosqueId } ?: list.firstOrNull()
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val adminAssignments: StateFlow<List<FirestoreAdminAssignment>> =
        _adminRole.flatMapLatest { role ->
            if (role is AdminRole.SuperAdmin) {
                repository.observeAdminAssignments()
                    .catch { err ->
                        val fe = generateSequence(err) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fe == null && err is CancellationException) throw err
                        Log.w(TAG, "Error observing admin assignments", err)
                        emit(emptyList())
                    }
            } else {
                flowOf(emptyList())
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        observeAuthChanges()
        refreshFromCloud(silent = true)
    }

    private fun authStateFlow(): Flow<String?> = callbackFlow {
        val auth = Firebase.auth
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.uid)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    private fun observeAuthChanges() {
        viewModelScope.launch {
            authStateFlow().collect { uid ->
                if (uid == null) {
                    _adminRole.value = AdminRole.SignedOut
                } else {
                    refreshAdminRole()
                }
            }
        }
    }

    fun refreshAdminRole() {
        viewModelScope.launch {
            val role = repository.resolveAdminRole()
            _adminRole.value = role
            if (role is AdminRole.SuperAdmin) {
                repository.refreshMosquesFromCloud(includeInactiveForSuperAdmin = true)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectHomeMosque(mosqueId: String) {
        viewModelScope.launch {
            prefs.setSelectedMosqueId(mosqueId)
        }
    }

    fun refreshFromCloud(silent: Boolean = false) {
        viewModelScope.launch {
            _isRefreshing.value = true
            val includeAll = _adminRole.value is AdminRole.SuperAdmin
            val uploadRes = if (Firebase.auth.currentUser != null) {
                repository.syncAllPendingUpdates()
            } else {
                Result.success(0)
            }
            val res = repository.refreshMosquesFromCloud(includeInactiveForSuperAdmin = includeAll)
            _isRefreshing.value = false
            if (!silent) {
                _syncBannerMessage.value = when {
                    res.isSuccess && uploadRes.isSuccess ->
                        "Synced Kahuta mosque timings with cloud."
                    !repository.isNetworkAvailable() ->
                        "Offline mode — displaying previously downloaded Kahuta data."
                    else ->
                        "Could not reach cloud. Showing locally cached mosque timings."
                }
            }
        }
    }

    fun clearSyncBanner() {
        _syncBannerMessage.value = null
    }

    fun clearAdminActionState() {
        _adminActionState.value = AdminActionState.Idle
    }

    fun observeMosque(id: String): Flow<MosqueEntity?> = repository.observeMosqueById(id)

    fun observePendingForMosque(id: String): Flow<PendingTimingUpdateEntity?> =
        repository.observePendingUpdateForMosque(id)

    fun savePrayerTimings(
        mosque: MosqueEntity,
        fajr: String,
        zuhr: String,
        asr: String,
        maghrib: String,
        isha: String,
        jumuah: String
    ) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Busy
            val result = repository.submitPrayerTimingUpdate(
                mosque = mosque,
                fajr = fajr,
                zuhr = zuhr,
                asr = asr,
                maghrib = maghrib,
                isha = isha,
                jumuah = jumuah
            )
            _adminActionState.value = result.fold(
                onSuccess = { outcome ->
                    when (outcome) {
                        TimingSaveOutcome.SyncedNow ->
                            AdminActionState.Success("Prayer timings synced to Cloud Firestore.")
                        TimingSaveOutcome.SavedPendingOffline ->
                            AdminActionState.Success("Saved locally (Pending Sync). Will upload automatically when online.")
                        is TimingSaveOutcome.ConflictDetected ->
                            AdminActionState.Error("Sync conflict detected: server has newer version v${outcome.serverVersion}. Please review conflict.")
                    }
                },
                onFailure = { e ->
                    AdminActionState.Error(e.localizedMessage ?: "Failed to save prayer timings.")
                }
            )
        }
    }

    fun syncPendingNow() {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Busy
            val res = repository.syncAllPendingUpdates()
            _adminActionState.value = res.fold(
                onSuccess = { count ->
                    AdminActionState.Success(
                        if (count > 0) "Uploaded $count pending update(s) to cloud."
                        else "Checked pending queue."
                    )
                },
                onFailure = { e ->
                    AdminActionState.Error(e.localizedMessage ?: "Pending sync could not complete.")
                }
            )
        }
    }

    fun resolveConflictKeepServer(mosqueId: String) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Busy
            val res = repository.resolveConflictKeepServer(mosqueId)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Discarded local draft and kept latest server timings.") },
                onFailure = { e -> AdminActionState.Error(e.localizedMessage ?: "Failed to refresh server data.") }
            )
        }
    }

    fun resolveConflictForceLocal(pending: PendingTimingUpdateEntity) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Busy
            val res = repository.resolveConflictForceLocal(pending)
            _adminActionState.value = res.fold(
                onSuccess = { outcome ->
                    when (outcome) {
                        TimingSaveOutcome.SyncedNow ->
                            AdminActionState.Success("Resolved conflict and published your timings to cloud.")
                        TimingSaveOutcome.SavedPendingOffline ->
                            AdminActionState.Success("Queued updated resolution for sync.")
                        is TimingSaveOutcome.ConflictDetected ->
                            AdminActionState.Error("Server changed again (v${outcome.serverVersion}). Please review.")
                    }
                },
                onFailure = { e -> AdminActionState.Error(e.localizedMessage ?: "Failed to resolve conflict.") }
            )
        }
    }

    fun createMosque(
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
    ) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Busy
            val res = repository.createMosque(id, name, area, address, fajr, zuhr, asr, maghrib, isha, jumuah)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Mosque '$name' added to Kahuta directory.") },
                onFailure = { e -> AdminActionState.Error(e.localizedMessage ?: "Failed to add mosque.") }
            )
        }
    }

    fun updateMosqueBySuperAdmin(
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
    ) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Busy
            val res = repository.updateMosqueBySuperAdmin(
                mosque, name, area, address, fajr, zuhr, asr, maghrib, isha, jumuah, active
            )
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Updated '$name' successfully.") },
                onFailure = { e -> AdminActionState.Error(e.localizedMessage ?: "Failed to update mosque.") }
            )
        }
    }

    fun deleteMosque(mosqueId: String, mosqueName: String) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Busy
            val res = repository.deleteMosque(mosqueId)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Deleted mosque '$mosqueName'.") },
                onFailure = { e -> AdminActionState.Error(e.localizedMessage ?: "Failed to delete mosque.") }
            )
        }
    }

    fun saveAdminAssignment(
        email: String,
        displayName: String,
        assignedMosqueId: String,
        assignedMosqueName: String,
        active: Boolean
    ) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Busy
            val res = repository.saveAdminAssignment(email, displayName, assignedMosqueId, assignedMosqueName, active)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Assigned $email to $assignedMosqueName.") },
                onFailure = { e -> AdminActionState.Error(e.localizedMessage ?: "Failed to save admin assignment.") }
            )
        }
    }

    fun deleteAdminAssignment(email: String) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Busy
            val res = repository.deleteAdminAssignment(email)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Removed admin assignment for $email.") },
                onFailure = { e -> AdminActionState.Error(e.localizedMessage ?: "Failed to remove assignment.") }
            )
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.core.launchGoogleSignIn
import com.example.core.signOutAdmin
import com.example.data.local.MosqueEntity
import com.example.data.local.PendingTimingUpdateEntity
import com.example.data.remote.AdminRole
import com.example.data.remote.FirestoreAdminAssignment
import com.example.ui.components.ConfirmTimingUpdateDialog
import com.example.ui.components.ConflictResolutionDialog
import com.example.ui.components.SheetDragHandle
import com.example.ui.components.SyncStatusBadge
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.MasjidTheme
import com.example.ui.theme.StatusConflict
import com.example.ui.theme.TextOnDark
import com.example.ui.viewmodel.AdminActionState

@Composable
fun AdminPortalScreen(
    adminRole: AdminRole,
    allMosques: List<MosqueEntity>,
    pendingUpdates: List<PendingTimingUpdateEntity>,
    adminAssignments: List<FirestoreAdminAssignment>,
    actionState: AdminActionState,
    onRefreshRole: () -> Unit,
    onSavePrayerTimings: (MosqueEntity, String, String, String, String, String, String) -> Unit,
    onSyncPendingNow: () -> Unit,
    onResolveConflictKeepServer: (String) -> Unit,
    onResolveConflictForceLocal: (PendingTimingUpdateEntity) -> Unit,
    onCreateMosque: (String, String, String, String, String, String, String, String, String, String) -> Unit,
    onUpdateMosqueBySuperAdmin: (MosqueEntity, String, String, String, String, String, String, String, String, String, Boolean) -> Unit,
    onDeleteMosque: (String, String) -> Unit,
    onSaveAdminAssignment: (String, String, String, String, Boolean) -> Unit,
    onDeleteAdminAssignment: (String) -> Unit,
    onClearActionState: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sectionColors = MasjidTheme.sectionColors
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningIn by remember { mutableStateOf(false) }
    var signInError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (actionState is AdminActionState.Success || actionState is AdminActionState.Error) {
                val isErr = actionState is AdminActionState.Error
                val msg = if (actionState is AdminActionState.Success) actionState.message
                else (actionState as AdminActionState.Error).message
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isErr) MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onClearActionState) { Text("Dismiss") }
                    }
                }
            }

            when (adminRole) {
                AdminRole.SignedOut -> {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = sectionColors.surfaceCardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SheetDragHandle()
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Admin Portal",
                                tint = sectionColors.amberAccent,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Mosque & Super Admin Portal",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = sectionColors.onSurfaceCard
                            )
                            Text(
                                text = "Normal users do not need an account. Authorized Mosque Admins and Super Admins can sign in with Google to manage Kahuta mosque timings.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = sectionColors.onSurfaceCardMuted
                            )
                            if (signInError != null) {
                                Text(
                                    text = signInError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Button(
                                onClick = {
                                    isSigningIn = true
                                    signInError = null
                                    launchGoogleSignIn(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onSuccess = {
                                            isSigningIn = false
                                            onRefreshRole()
                                        },
                                        onError = { msg ->
                                            isSigningIn = false
                                            signInError = msg
                                        },
                                        onCancelled = {
                                            isSigningIn = false
                                        }
                                    )
                                },
                                enabled = !isSigningIn,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = sectionColors.sageButton,
                                    contentColor = sectionColors.onSageButton
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_google_signin_btn")
                            ) {
                                if (isSigningIn) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = sectionColors.onSageButton,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = "SIGN IN WITH GOOGLE",
                                        letterSpacing = 0.8.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                is AdminRole.Unauthorized -> {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = sectionColors.surfaceCardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Access Not Assigned",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = sectionColors.onSurfaceCard
                            )
                            Text(
                                text = adminRole.reason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = sectionColors.onSurfaceCardMuted
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = onRefreshRole,
                                    shape = RoundedCornerShape(12.dp)
                                ) { Text("Check Again") }
                                Button(
                                    onClick = { signOutAdmin(credentialManager, scope) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = sectionColors.sageButton,
                                        contentColor = sectionColors.onSageButton
                                    ),
                                    modifier = Modifier.testTag("admin_signout_btn")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("SIGN OUT", letterSpacing = 0.8.sp)
                                }
                            }
                        }
                    }
                }

                is AdminRole.MosqueAdmin -> {
                    val assignedMosque = allMosques.firstOrNull { it.id == adminRole.assignedMosqueId }
                    val pendingForMosque = pendingUpdates.firstOrNull { it.mosqueId == adminRole.assignedMosqueId }
                    MosqueAdminEditorContent(
                        admin = adminRole,
                        mosque = assignedMosque,
                        pending = pendingForMosque,
                        isBusy = actionState is AdminActionState.Busy,
                        onSavePrayerTimings = onSavePrayerTimings,
                        onSyncPendingNow = onSyncPendingNow,
                        onResolveConflictKeepServer = onResolveConflictKeepServer,
                        onResolveConflictForceLocal = onResolveConflictForceLocal,
                        onSignOut = { signOutAdmin(credentialManager, scope) }
                    )
                }

                is AdminRole.SuperAdmin -> {
                    SuperAdminDashboardContent(
                        superAdmin = adminRole,
                        mosques = allMosques,
                        pendingUpdates = pendingUpdates,
                        assignments = adminAssignments,
                        isBusy = actionState is AdminActionState.Busy,
                        onCreateMosque = onCreateMosque,
                        onUpdateMosqueBySuperAdmin = onUpdateMosqueBySuperAdmin,
                        onDeleteMosque = onDeleteMosque,
                        onSaveAdminAssignment = onSaveAdminAssignment,
                        onDeleteAdminAssignment = onDeleteAdminAssignment,
                        onSyncPendingNow = onSyncPendingNow,
                        onResolveConflictKeepServer = onResolveConflictKeepServer,
                        onResolveConflictForceLocal = onResolveConflictForceLocal,
                        onSignOut = { signOutAdmin(credentialManager, scope) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MosqueAdminEditorContent(
    admin: AdminRole.MosqueAdmin,
    mosque: MosqueEntity?,
    pending: PendingTimingUpdateEntity?,
    isBusy: Boolean,
    onSavePrayerTimings: (MosqueEntity, String, String, String, String, String, String) -> Unit,
    onSyncPendingNow: () -> Unit,
    onResolveConflictKeepServer: (String) -> Unit,
    onResolveConflictForceLocal: (PendingTimingUpdateEntity) -> Unit,
    onSignOut: () -> Unit
) {
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showConflictDialog by remember { mutableStateOf(false) }

    var fajr by remember(mosque?.id, pending?.fajrTime) {
        mutableStateOf(pending?.fajrTime ?: mosque?.fajrTime ?: "")
    }
    var zuhr by remember(mosque?.id, pending?.zuhrTime) {
        mutableStateOf(pending?.zuhrTime ?: mosque?.zuhrTime ?: "")
    }
    var asr by remember(mosque?.id, pending?.asrTime) {
        mutableStateOf(pending?.asrTime ?: mosque?.asrTime ?: "")
    }
    var maghrib by remember(mosque?.id, pending?.maghribTime) {
        mutableStateOf(pending?.maghribTime ?: mosque?.maghribTime ?: "")
    }
    var isha by remember(mosque?.id, pending?.ishaTime) {
        mutableStateOf(pending?.ishaTime ?: mosque?.ishaTime ?: "")
    }
    var jumuah by remember(mosque?.id, pending?.jumuahTime) {
        mutableStateOf(pending?.jumuahTime ?: mosque?.jumuahTime ?: "")
    }

    LaunchedEffect(mosque?.version, pending) {
        if (pending == null && mosque != null) {
            fajr = mosque.fajrTime
            zuhr = mosque.zuhrTime
            asr = mosque.asrTime
            maghrib = mosque.maghribTime
            isha = mosque.ishaTime
            jumuah = mosque.jumuahTime
        }
    }

    val sectionColors = MasjidTheme.sectionColors
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = sectionColors.darkCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = sectionColors.highlightGold
                            ) {
                                Text(
                                    text = "MOSQUE ADMIN",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = sectionColors.onHighlightGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = admin.assignedMosqueName,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextOnDark,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = admin.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextOnDark.copy(alpha = 0.8f)
                            )
                        }
                        IconButton(onClick = onSignOut, modifier = Modifier.testTag("admin_signout_btn")) {
                            Icon(
                                Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign out",
                                tint = TextOnDark
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Latest Cloud Update: ${formatTimestamp(mosque?.updatedAtMillis ?: 0L)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextOnDark.copy(alpha = 0.85f)
                        )
                        SyncStatusBadge(
                            isSynced = mosque?.isSynced ?: false,
                            pendingStatus = pending?.syncStatus
                        )
                    }
                }
            }
        }

        if (pending?.syncStatus == "CONFLICT") {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusConflict.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, StatusConflict),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = StatusConflict)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sync Conflict Detected", style = MaterialTheme.typography.titleSmall, color = StatusConflict)
                            Text("Tap Resolve to compare your draft with cloud timings.", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = { showConflictDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusConflict)
                        ) { Text("Resolve") }
                    }
                }
            }
        } else if (pending != null) {
            item {
                OutlinedButton(
                    onClick = onSyncPendingNow,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload Pending Update Now")
                }
            }
        }

        if (mosque != null) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = sectionColors.surfaceCardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SheetDragHandle()
                        Text(
                            text = "Edit Daily Jamaat Timings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = sectionColors.onSurfaceCard
                        )
                        OutlinedTextField(value = fajr, onValueChange = { fajr = it }, label = { Text("Fajr") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_fajr_input"))
                        OutlinedTextField(value = zuhr, onValueChange = { zuhr = it }, label = { Text("Zuhr") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_zuhr_input"))
                        OutlinedTextField(value = asr, onValueChange = { asr = it }, label = { Text("Asr") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_asr_input"))
                        OutlinedTextField(value = maghrib, onValueChange = { maghrib = it }, label = { Text("Maghrib") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_maghrib_input"))
                        OutlinedTextField(value = isha, onValueChange = { isha = it }, label = { Text("Isha") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_isha_input"))
                        OutlinedTextField(value = jumuah, onValueChange = { jumuah = it }, label = { Text("Jumuah") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_jumuah_input"))

                        Button(
                            onClick = { showConfirmDialog = true },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = sectionColors.sageButton,
                                contentColor = sectionColors.onSageButton
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_save_timings_btn")
                        ) {
                            Text(
                                text = "SAVE PRAYER TIMINGS",
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = sectionColors.surfaceCardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Assigned Mosque Not Cached Yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = sectionColors.onSurfaceCard
                        )
                        Text(
                            text = "Connect to the internet and tap Sync to download the latest details for ${admin.assignedMosqueName}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = sectionColors.onSurfaceCardMuted
                        )
                        OutlinedButton(onClick = onSyncPendingNow, enabled = !isBusy) {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Refresh Assigned Mosque")
                        }
                    }
                }
            }
        }
    }

    if (showConfirmDialog && mosque != null) {
        ConfirmTimingUpdateDialog(
            mosqueName = mosque.name,
            onDismiss = { showConfirmDialog = false },
            onConfirm = {
                showConfirmDialog = false
                onSavePrayerTimings(mosque, fajr, zuhr, asr, maghrib, isha, jumuah)
            }
        )
    }

    if (showConflictDialog && pending != null) {
        ConflictResolutionDialog(
            pending = pending,
            onDismiss = { showConflictDialog = false },
            onKeepServer = {
                showConflictDialog = false
                onResolveConflictKeepServer(pending.mosqueId)
            },
            onUseLocal = {
                showConflictDialog = false
                onResolveConflictForceLocal(pending)
            }
        )
    }
}

@Composable
private fun SuperAdminDashboardContent(
    superAdmin: AdminRole.SuperAdmin,
    mosques: List<MosqueEntity>,
    pendingUpdates: List<PendingTimingUpdateEntity>,
    assignments: List<FirestoreAdminAssignment>,
    isBusy: Boolean,
    onCreateMosque: (String, String, String, String, String, String, String, String, String, String) -> Unit,
    onUpdateMosqueBySuperAdmin: (MosqueEntity, String, String, String, String, String, String, String, String, String, Boolean) -> Unit,
    onDeleteMosque: (String, String) -> Unit,
    onSaveAdminAssignment: (String, String, String, String, Boolean) -> Unit,
    onDeleteAdminAssignment: (String) -> Unit,
    onSyncPendingNow: () -> Unit,
    onResolveConflictKeepServer: (String) -> Unit,
    onResolveConflictForceLocal: (PendingTimingUpdateEntity) -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddMosqueDialog by remember { mutableStateOf(false) }
    var editingMosque by remember { mutableStateOf<MosqueEntity?>(null) }
    var showAddAdminDialog by remember { mutableStateOf(false) }
    var conflictToResolve by remember { mutableStateOf<PendingTimingUpdateEntity?>(null) }

    val sectionColors = MasjidTheme.sectionColors
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = sectionColors.darkCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = sectionColors.highlightGold
                    ) {
                        Text(
                            text = "SUPER ADMIN DASHBOARD",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = sectionColors.onHighlightGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = superAdmin.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextOnDark,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = superAdmin.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextOnDark.copy(alpha = 0.8f)
                    )
                }
                IconButton(onClick = onSignOut, modifier = Modifier.testTag("admin_signout_btn")) {
                    Icon(
                        Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign out",
                        tint = TextOnDark
                    )
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = sectionColors.surfaceCardBg,
            contentColor = sectionColors.onSurfaceCard
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Mosques (${mosques.size})") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Admins (${assignments.size})") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Sync (${pendingUpdates.size})") })
        }

        when (selectedTab) {
            0 -> {
                Button(
                    onClick = { showAddMosqueDialog = true },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = sectionColors.sageButton,
                        contentColor = sectionColors.onSageButton
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("super_add_mosque_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ADD NEW KAHUTA MOSQUE", letterSpacing = 0.8.sp, fontWeight = FontWeight.SemiBold)
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(mosques, key = { it.id }) { mosque ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = sectionColors.surfaceCardBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mosque.name + if (!mosque.active) " (Inactive)" else "",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = sectionColors.onSurfaceCard
                                        )
                                        Text(
                                            "${mosque.area} • ${mosque.address}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = sectionColors.onSurfaceCardMuted
                                        )
                                        Text(
                                            "Fajr ${mosque.fajrTime} • Zuhr ${mosque.zuhrTime} • Asr ${mosque.asrTime} • Maghrib ${mosque.maghribTime} • Isha ${mosque.ishaTime}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = sectionColors.amberAccent
                                        )
                                    }
                                    IconButton(onClick = { editingMosque = mosque }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit mosque", tint = sectionColors.onSurfaceCard)
                                    }
                                    IconButton(onClick = { onDeleteMosque(mosque.id, mosque.name) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete mosque", tint = StatusConflict)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                Button(
                    onClick = { showAddAdminDialog = true },
                    enabled = !isBusy && mosques.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = sectionColors.sageButton,
                        contentColor = sectionColors.onSageButton
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("super_add_admin_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ASSIGN MOSQUE ADMIN", letterSpacing = 0.8.sp, fontWeight = FontWeight.SemiBold)
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(assignments, key = { it.email }) { item ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = sectionColors.surfaceCardBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        item.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = sectionColors.onSurfaceCard
                                    )
                                    Text(item.email, style = MaterialTheme.typography.bodySmall, color = sectionColors.onSurfaceCardMuted)
                                    Text(
                                        "Assigned: ${item.assignedMosqueName} • ${if (item.active) "Active" else "Disabled"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sectionColors.amberAccent
                                    )
                                }
                                IconButton(onClick = { onDeleteAdminAssignment(item.email) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove assignment", tint = StatusConflict)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                OutlinedButton(
                    onClick = onSyncPendingNow,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sync All Pending Updates")
                }
                if (pendingUpdates.isEmpty()) {
                    Text("All mosque records are synchronized with Cloud Firestore.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(pendingUpdates, key = { it.mosqueId }) { pending ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pending.mosqueName, style = MaterialTheme.typography.titleMedium)
                                        Text(pending.errorMessage ?: "Queued for background upload", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (pending.syncStatus == "CONFLICT") {
                                        Button(onClick = { conflictToResolve = pending }) { Text("Resolve") }
                                    } else {
                                        SyncStatusBadge(isSynced = false, pendingStatus = pending.syncStatus)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddMosqueDialog) {
        MosqueFormDialog(
            title = "Add Kahuta Mosque",
            initial = null,
            onDismiss = { showAddMosqueDialog = false },
            onSave = { id, name, area, addr, f, z, a, m, i, j, _ ->
                showAddMosqueDialog = false
                onCreateMosque(id, name, area, addr, f, z, a, m, i, j)
            }
        )
    }

    editingMosque?.let { target ->
        MosqueFormDialog(
            title = "Edit Mosque",
            initial = target,
            onDismiss = { editingMosque = null },
            onSave = { _, name, area, addr, f, z, a, m, i, j, active ->
                editingMosque = null
                onUpdateMosqueBySuperAdmin(target, name, area, addr, f, z, a, m, i, j, active)
            }
        )
    }

    if (showAddAdminDialog) {
        AssignAdminDialog(
            mosques = mosques,
            onDismiss = { showAddAdminDialog = false },
            onSave = { email, name, mosqueId, mosqueName, active ->
                showAddAdminDialog = false
                onSaveAdminAssignment(email, name, mosqueId, mosqueName, active)
            }
        )
    }

    conflictToResolve?.let { pending ->
        ConflictResolutionDialog(
            pending = pending,
            onDismiss = { conflictToResolve = null },
            onKeepServer = {
                conflictToResolve = null
                onResolveConflictKeepServer(pending.mosqueId)
            },
            onUseLocal = {
                conflictToResolve = null
                onResolveConflictForceLocal(pending)
            }
        )
    }
}

@Composable
private fun MosqueFormDialog(
    title: String,
    initial: MosqueEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String, String, String, Boolean) -> Unit
) {
    var id by remember { mutableStateOf(initial?.id ?: "kahuta_${System.currentTimeMillis() % 10000}") }
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var area by remember { mutableStateOf(initial?.area ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var fajr by remember { mutableStateOf(initial?.fajrTime ?: "05:30 AM") }
    var zuhr by remember { mutableStateOf(initial?.zuhrTime ?: "01:30 PM") }
    var asr by remember { mutableStateOf(initial?.asrTime ?: "04:45 PM") }
    var maghrib by remember { mutableStateOf(initial?.maghribTime ?: "05:18 PM") }
    var isha by remember { mutableStateOf(initial?.ishaTime ?: "07:15 PM") }
    var jumuah by remember { mutableStateOf(initial?.jumuahTime ?: "01:45 PM") }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var showConfirm by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (initial == null) {
                    item { OutlinedTextField(value = id, onValueChange = { id = it }, label = { Text("Mosque ID (slug)") }, singleLine = true) }
                }
                item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Mosque Name") }, singleLine = true) }
                item { OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Kahuta Area") }, singleLine = true) }
                item { OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, singleLine = true) }
                item { OutlinedTextField(value = fajr, onValueChange = { fajr = it }, label = { Text("Fajr") }, singleLine = true) }
                item { OutlinedTextField(value = zuhr, onValueChange = { zuhr = it }, label = { Text("Zuhr") }, singleLine = true) }
                item { OutlinedTextField(value = asr, onValueChange = { asr = it }, label = { Text("Asr") }, singleLine = true) }
                item { OutlinedTextField(value = maghrib, onValueChange = { maghrib = it }, label = { Text("Maghrib") }, singleLine = true) }
                item { OutlinedTextField(value = isha, onValueChange = { isha = it }, label = { Text("Isha") }, singleLine = true) }
                item { OutlinedTextField(value = jumuah, onValueChange = { jumuah = it }, label = { Text("Jumuah") }, singleLine = true) }
                if (initial != null) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Active in Directory", modifier = Modifier.weight(1f))
                            Switch(checked = active, onCheckedChange = { active = it })
                        }
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = { showConfirm = true },
                enabled = name.isNotBlank() && area.isNotBlank() && address.isNotBlank()
            ) { Text("Save") }
        }
    )

    if (showConfirm) {
        ConfirmTimingUpdateDialog(
            mosqueName = name,
            onDismiss = { showConfirm = false },
            onConfirm = {
                showConfirm = false
                onSave(id, name, area, address, fajr, zuhr, asr, maghrib, isha, jumuah, active)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssignAdminDialog(
    mosques: List<MosqueEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Boolean) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var selectedMosque by remember { mutableStateOf(mosques.firstOrNull()) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Mosque Admin") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Admin Google Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Admin Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedMosque?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assigned Mosque") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        mosques.forEach { m ->
                            DropdownMenuItem(
                                text = { Text("${m.name} (${m.area})") },
                                onClick = {
                                    selectedMosque = m
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = {
                    val m = selectedMosque ?: return@Button
                    onSave(email, displayName, m.id, m.name, true)
                },
                enabled = email.contains("@") && displayName.length >= 2 && selectedMosque != null
            ) { Text("Assign") }
        }
    )
}

package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.IslamicLatticeBackground
import com.example.ui.components.MasjidSplashOverlay
import com.example.ui.screens.AdminPortalScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.DailyDuasScreen
import com.example.ui.screens.DeenEssentialsScreen
import com.example.ui.screens.DigitalZikrScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MosqueDetailScreen
import com.example.ui.screens.MosquesListScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DarkForestElevated
import com.example.ui.theme.ForestDark
import com.example.ui.theme.GoldenHighlight
import com.example.ui.theme.MasjidTheme
import com.example.ui.theme.SagePrimary
import com.example.ui.theme.TextOnDark
import com.example.ui.viewmodel.AiAssistantViewModel
import com.example.ui.viewmodel.IslamicContentViewModel
import com.example.ui.viewmodel.MosqueViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object MasjidRoutes {
    const val HOME = "home"
    const val MOSQUES = "mosques"
    const val MOSQUE_DETAIL = "mosque_detail/{mosqueId}"
    const val DUAS = "duas"
    const val ESSENTIALS = "essentials"
    const val ZIKR = "zikr"
    const val ASSISTANT = "assistant"
    const val ADMIN = "admin"
    const val SETTINGS = "settings"

    fun mosqueDetail(mosqueId: String) = "mosque_detail/$mosqueId"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

private val PRIMARY_TABS = listOf(
    NavDestination(MasjidRoutes.HOME, "Home", Icons.Default.Home, "nav_home"),
    NavDestination(MasjidRoutes.MOSQUES, "Mosques", Icons.Default.Mosque, "nav_mosques"),
    NavDestination(MasjidRoutes.ESSENTIALS, "Deen", Icons.Default.School, "nav_essentials"),
    NavDestination(MasjidRoutes.DUAS, "Duas", Icons.AutoMirrored.Filled.MenuBook, "nav_duas"),
    NavDestination(MasjidRoutes.ZIKR, "Zikr", Icons.Default.TouchApp, "nav_zikr"),
    NavDestination(MasjidRoutes.ASSISTANT, "AI", Icons.Default.AutoAwesome, "nav_assistant")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasjidConnectRoot(
    mosqueViewModel: MosqueViewModel,
    contentViewModel: IslamicContentViewModel,
    aiViewModel: AiAssistantViewModel
) {
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1000L)
        showSplash = false
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: MasjidRoutes.HOME
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val navigateTo: (String) -> Unit = { route ->
        scope.launch { drawerState.close() }
        navController.navigate(route) {
            popUpTo(MasjidRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val userPrefs by contentViewModel.userPreferences.collectAsStateWithLifecycle()
    val selectedHomeMosque by mosqueViewModel.selectedHomeMosque.collectAsStateWithLifecycle()
    val activeMosques by mosqueViewModel.filteredActiveMosques.collectAsStateWithLifecycle()
    val mosqueSearch by mosqueViewModel.searchQuery.collectAsStateWithLifecycle()
    val isRefreshing by mosqueViewModel.isRefreshing.collectAsStateWithLifecycle()
    val syncBanner by mosqueViewModel.syncBannerMessage.collectAsStateWithLifecycle()
    val adminRole by mosqueViewModel.adminRole.collectAsStateWithLifecycle()
    val allMosquesForAdmin by mosqueViewModel.allMosquesForAdmin.collectAsStateWithLifecycle()
    val pendingUpdates by mosqueViewModel.pendingUpdates.collectAsStateWithLifecycle()
    val adminAssignments by mosqueViewModel.adminAssignments.collectAsStateWithLifecycle()
    val adminActionState by mosqueViewModel.adminActionState.collectAsStateWithLifecycle()

    val filteredDuas by contentViewModel.filteredDuas.collectAsStateWithLifecycle()
    val duaSearch by contentViewModel.duaSearchQuery.collectAsStateWithLifecycle()
    val duaCategory by contentViewModel.selectedDuaCategory.collectAsStateWithLifecycle()
    val showFavDuas by contentViewModel.showFavoritesOnly.collectAsStateWithLifecycle()

    val deenTopics by contentViewModel.filteredDeenTopics.collectAsStateWithLifecycle()
    val deenCategory by contentViewModel.selectedDeenCategory.collectAsStateWithLifecycle()

    val zikrItems by contentViewModel.zikrItems.collectAsStateWithLifecycle()
    val selectedZikr by contentViewModel.selectedZikr.collectAsStateWithLifecycle()
    val zikrHistory by contentViewModel.zikrHistory.collectAsStateWithLifecycle()
    val todayZikrTotal by contentViewModel.todayZikrTotal.collectAsStateWithLifecycle()

    val aiUiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    val aiMessages by aiViewModel.messages.collectAsStateWithLifecycle()
    val aiSpeechPreview by aiViewModel.recognizedSpeechPreview.collectAsStateWithLifecycle()
    val aiAutoSpeak by aiViewModel.speakRepliesAutomatically.collectAsStateWithLifecycle()

    val sectionColors = MasjidTheme.sectionColors
    val topBarBg = sectionColors.appBarBg
    val screenBg = sectionColors.screenBg
    val topBarContent = sectionColors.appBarContent

    Box(modifier = Modifier.fillMaxSize()) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = sectionColors.bottomSheetBg
                ) {
                    Surface(
                        color = sectionColors.darkCardBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_masjid_emblem),
                                contentDescription = "MasjidConnect Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "MasjidConnect",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextOnDark,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Kahuta, Pakistan",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldenHighlight
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    val drawerItems = listOf(
                        NavDestination(MasjidRoutes.HOME, "Home", Icons.Default.Home, "drawer_home"),
                        NavDestination(MasjidRoutes.MOSQUES, "Mosque Timings", Icons.Default.Mosque, "drawer_mosques"),
                        NavDestination(MasjidRoutes.DUAS, "Daily Duas", Icons.AutoMirrored.Filled.MenuBook, "drawer_duas"),
                        NavDestination(MasjidRoutes.ESSENTIALS, "Deen Essentials", Icons.Default.School, "drawer_essentials"),
                        NavDestination(MasjidRoutes.ZIKR, "Digital Zikr", Icons.Default.TouchApp, "drawer_zikr"),
                        NavDestination(MasjidRoutes.ASSISTANT, "AI Islamic Assistant", Icons.Default.AutoAwesome, "drawer_assistant"),
                        NavDestination(MasjidRoutes.SETTINGS, "Settings", Icons.Default.Settings, "drawer_settings")
                    )

                    drawerItems.forEach { item ->
                        NavigationDrawerItem(
                            label = { Text(item.label) },
                            icon = { Icon(item.icon, contentDescription = null) },
                            selected = currentRoute == item.route,
                            onClick = { navigateTo(item.route) },
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag(item.testTag)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                    NavigationDrawerItem(
                        label = { Text("Admin Portal") },
                        icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
                        selected = currentRoute == MasjidRoutes.ADMIN,
                        onClick = { navigateTo(MasjidRoutes.ADMIN) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("drawer_admin_portal")
                    )
                }
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = when {
                                        currentRoute == MasjidRoutes.HOME -> "MasjidConnect"
                                        currentRoute == MasjidRoutes.MOSQUES -> "Mosque Timings"
                                        currentRoute.startsWith("mosque_detail") -> "Mosque Details"
                                        currentRoute == MasjidRoutes.DUAS -> "Daily Duas"
                                        currentRoute == MasjidRoutes.ESSENTIALS -> "Deen Essentials"
                                        currentRoute == MasjidRoutes.ZIKR -> "Digital Zikr"
                                        currentRoute == MasjidRoutes.ASSISTANT -> "AI Assistant"
                                        currentRoute == MasjidRoutes.ADMIN -> "Admin Portal"
                                        currentRoute == MasjidRoutes.SETTINGS -> "Settings"
                                        else -> "MasjidConnect"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = topBarContent
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("hamburger_menu_btn")
                                ) {
                                    Icon(
                                        Icons.Default.Menu,
                                        contentDescription = "Open navigation menu",
                                        tint = topBarContent
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = topBarBg
                            )
                        )
                    },
                    bottomBar = {
                        if (!useNavRail && currentRoute != MasjidRoutes.ADMIN && currentRoute != MasjidRoutes.SETTINGS) {
                            Surface(
                                color = sectionColors.bottomSheetBg,
                                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                                shadowElevation = 8.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                        .height(68.dp)
                                        .padding(horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PRIMARY_TABS.forEach { tab ->
                                        val selected = currentRoute == tab.route ||
                                            (tab.route == MasjidRoutes.MOSQUES && currentRoute.startsWith("mosque_detail"))
                                        val activePillBg = if (sectionColors.isDark) DarkForestElevated else ForestDark
                                        val iconColor = if (selected) {
                                            sectionColors.highlightGold
                                        } else {
                                            sectionColors.onSurfaceCardMuted
                                        }
                                        val labelColor = if (selected) {
                                            sectionColors.onSurfaceCard
                                        } else {
                                            sectionColors.onSurfaceCardMuted
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(14.dp))
                                                .testTag(tab.testTag)
                                                .clickable { navigateTo(tab.route) }
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(
                                                        if (selected) activePillBg
                                                        else Color.Transparent
                                                    )
                                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = tab.icon,
                                                    contentDescription = tab.label,
                                                    tint = iconColor,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = tab.label,
                                                fontSize = 11.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = labelColor,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(screenBg)
                            .padding(innerPadding)
                    ) {
                        IslamicLatticeBackground(
                            lineColor = if (sectionColors.isDark) SagePrimary else ForestDark,
                            alpha = 0.045f
                        )
                        Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavRail) {
                            NavigationRail(containerColor = sectionColors.bottomSheetBg) {
                                PRIMARY_TABS.forEach { tab ->
                                    val selected = currentRoute == tab.route ||
                                        (tab.route == MasjidRoutes.MOSQUES && currentRoute.startsWith("mosque_detail"))
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTo(tab.route) },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label) }
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = MasjidRoutes.HOME,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(MasjidRoutes.HOME) {
                                HomeScreen(
                                    selectedMosque = selectedHomeMosque,
                                    todayZikrTotal = todayZikrTotal,
                                    onNavigateToMosques = { navigateTo(MasjidRoutes.MOSQUES) },
                                    onNavigateToMosqueDetail = { id ->
                                        navController.navigate(MasjidRoutes.mosqueDetail(id))
                                    },
                                    onNavigateToDuas = { navigateTo(MasjidRoutes.DUAS) },
                                    onNavigateToEssentials = { navigateTo(MasjidRoutes.ESSENTIALS) },
                                    onNavigateToZikr = { navigateTo(MasjidRoutes.ZIKR) },
                                    onNavigateToAssistant = { navigateTo(MasjidRoutes.ASSISTANT) }
                                )
                            }

                            composable(MasjidRoutes.MOSQUES) {
                                MosquesListScreen(
                                    mosques = activeMosques,
                                    searchQuery = mosqueSearch,
                                    selectedHomeMosqueId = userPrefs.selectedMosqueId,
                                    isRefreshing = isRefreshing,
                                    syncBannerMessage = syncBanner,
                                    lastCloudSyncMillis = userPrefs.lastCloudSyncMillis,
                                    onSearchQueryChange = mosqueViewModel::updateSearchQuery,
                                    onRefreshClick = { mosqueViewModel.refreshFromCloud(silent = false) },
                                    onMosqueClick = { id ->
                                        navController.navigate(MasjidRoutes.mosqueDetail(id))
                                    },
                                    onSetHomeMosque = mosqueViewModel::selectHomeMosque
                                )
                            }

                            composable(
                                route = MasjidRoutes.MOSQUE_DETAIL,
                                arguments = listOf(navArgument("mosqueId") { type = NavType.StringType })
                            ) { entry ->
                                val mosqueId = entry.arguments?.getString("mosqueId").orEmpty()
                                val mosque by mosqueViewModel.observeMosque(mosqueId)
                                    .collectAsStateWithLifecycle(initialValue = null)
                                MosqueDetailScreen(
                                    mosque = mosque,
                                    isSelectedHomeMosque = mosqueId == userPrefs.selectedMosqueId,
                                    onBack = { navController.popBackStack() },
                                    onSetHomeMosque = mosqueViewModel::selectHomeMosque,
                                    onRefreshFromCloud = { mosqueViewModel.refreshFromCloud(silent = false) }
                                )
                            }

                            composable(MasjidRoutes.DUAS) {
                                DailyDuasScreen(
                                    duas = filteredDuas,
                                    searchQuery = duaSearch,
                                    selectedCategory = duaCategory,
                                    showFavoritesOnly = showFavDuas,
                                    onSearchQueryChange = contentViewModel::setDuaSearchQuery,
                                    onCategorySelected = contentViewModel::setSelectedDuaCategory,
                                    onToggleFavoritesOnly = contentViewModel::toggleFavoritesOnly,
                                    onToggleFavorite = contentViewModel::toggleDuaFavorite
                                )
                            }

                            composable(MasjidRoutes.ESSENTIALS) {
                                DeenEssentialsScreen(
                                    topics = deenTopics,
                                    selectedCategory = deenCategory,
                                    contentLanguage = userPrefs.contentLanguage,
                                    onSelectCategory = contentViewModel::selectDeenCategory,
                                    onSelectLanguage = contentViewModel::setContentLanguage
                                )
                            }

                            composable(MasjidRoutes.ZIKR) {
                                DigitalZikrScreen(
                                    zikrItems = zikrItems,
                                    selectedZikr = selectedZikr,
                                    history = zikrHistory,
                                    todayTotal = todayZikrTotal,
                                    hapticsEnabled = userPrefs.hapticsEnabled,
                                    targetReachedEvents = contentViewModel.targetReachedEvent,
                                    onSelectZikr = contentViewModel::selectZikr,
                                    onIncrement = contentViewModel::incrementSelectedZikr,
                                    onReset = contentViewModel::resetSelectedZikr,
                                    onUpdateTarget = contentViewModel::updateTarget,
                                    onToggleHaptics = contentViewModel::setHapticsEnabled,
                                    onAddCustomZikr = contentViewModel::addCustomZikr,
                                    onDeleteCustomZikr = contentViewModel::deleteCustomZikr
                                )
                            }

                            composable(MasjidRoutes.ASSISTANT) {
                                AiAssistantScreen(
                                    uiState = aiUiState,
                                    messages = aiMessages,
                                    recognizedSpeechPreview = aiSpeechPreview,
                                    autoSpeakEnabled = aiAutoSpeak,
                                    buildSpeechSegments = aiViewModel::buildSpeechSegmentsForMessage,
                                    onToggleAutoSpeak = aiViewModel::toggleAutoSpeak,
                                    onListeningStarted = aiViewModel::onListeningStarted,
                                    onPartialSpeech = aiViewModel::onPartialSpeechResult,
                                    onSpeechError = aiViewModel::onSpeechError,
                                    onSpeechEndedWithoutResult = aiViewModel::onSpeechEndedWithoutResult,
                                    onSpeakingStarted = aiViewModel::onSpeakingStarted,
                                    onSpeakingFinished = aiViewModel::onSpeakingFinished,
                                    onAskQuestion = aiViewModel::askQuestion,
                                    onClearConversation = aiViewModel::clearConversation
                                )
                            }

                            composable(MasjidRoutes.ADMIN) {
                                AdminPortalScreen(
                                    adminRole = adminRole,
                                    allMosques = allMosquesForAdmin,
                                    pendingUpdates = pendingUpdates,
                                    adminAssignments = adminAssignments,
                                    actionState = adminActionState,
                                    onRefreshRole = mosqueViewModel::refreshAdminRole,
                                    onSavePrayerTimings = mosqueViewModel::savePrayerTimings,
                                    onSyncPendingNow = mosqueViewModel::syncPendingNow,
                                    onResolveConflictKeepServer = mosqueViewModel::resolveConflictKeepServer,
                                    onResolveConflictForceLocal = mosqueViewModel::resolveConflictForceLocal,
                                    onCreateMosque = mosqueViewModel::createMosque,
                                    onUpdateMosqueBySuperAdmin = mosqueViewModel::updateMosqueBySuperAdmin,
                                    onDeleteMosque = mosqueViewModel::deleteMosque,
                                    onSaveAdminAssignment = mosqueViewModel::saveAdminAssignment,
                                    onDeleteAdminAssignment = mosqueViewModel::deleteAdminAssignment,
                                    onClearActionState = mosqueViewModel::clearAdminActionState
                                )
                            }

                            composable(MasjidRoutes.SETTINGS) {
                                SettingsScreen(
                                    preferences = userPrefs,
                                    onSetDarkMode = contentViewModel::setDarkMode,
                                    onSetLanguage = contentViewModel::setContentLanguage,
                                    onSetHaptics = contentViewModel::setHapticsEnabled
                                )
                            }
                        }
                        }
                    }
                }
            }
        }

        MasjidSplashOverlay(visible = showSplash)
    }
}

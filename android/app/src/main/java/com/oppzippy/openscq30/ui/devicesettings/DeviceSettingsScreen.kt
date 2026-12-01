package com.oppzippy.openscq30.ui.devicesettings

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.features.equalizer.storage.LegacyEqualizerProfile
import com.oppzippy.openscq30.features.soundcoredevice.service.ConnectionStatus
import com.oppzippy.openscq30.lib.bindings.translateCategoryId
import com.oppzippy.openscq30.lib.bindings.translateDeviceModel
import com.oppzippy.openscq30.lib.wrapper.QuickPreset
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.Value
import com.oppzippy.openscq30.ui.devicesettings.screens.CategorySelectionScreen
import com.oppzippy.openscq30.ui.devicesettings.screens.Disconnected
import com.oppzippy.openscq30.ui.devicesettings.screens.EditQuickPresetPage
import com.oppzippy.openscq30.ui.devicesettings.screens.LibertyDashboard
import com.oppzippy.openscq30.ui.devicesettings.screens.MigrateLegacyEqualizerProfilesScreen
import com.oppzippy.openscq30.ui.devicesettings.screens.QuickPresetsScreen
import com.oppzippy.openscq30.ui.devicesettings.screens.SettingCategoryScreen
import com.oppzippy.openscq30.ui.devicesettings.screens.StatusNotificationScreen
import com.oppzippy.openscq30.ui.theme.PrecisionStudioTheme
import com.oppzippy.openscq30.ui.utils.Loading
import kotlinx.coroutines.flow.Flow

@Composable
fun DeviceSettingsScreen(
    onBack: () -> Unit = {},
    connectionStatus: ConnectionStatus,
    setSettingValues: (settingValues: List<Pair<String, Value>>) -> Unit,
    allSettingsFlow: Flow<List<Pair<String, Setting>>>,
    categoryIdsFlow: Flow<List<String>>,
    getSettingsInCategoryFlow: (categoryId: String) -> Flow<List<Pair<String, Setting>>>,
    quickPresetSlotsFlow: Flow<List<String?>>,
    onQuickPresetSlotChange: (Int, String?) -> Unit,
    quickPresetsFlow: Flow<List<QuickPreset>>,
    activateQuickPreset: (name: String) -> Unit,
    createQuickPreset: (name: String) -> Unit,
    deleteQuickPreset: (name: String) -> Unit,
    toggleQuickPresetSetting: (name: String, settingId: String, enabled: Boolean) -> Unit,
    featuredSettingSlotsFlow: Flow<List<String?>>,
    onFeaturedSettingSlotChange: (Int, String?) -> Unit,
    onQuickPresetLoadCurrentSettings: (String) -> Unit,
    legacyEqualizerProfilesFlow: Flow<List<LegacyEqualizerProfile>>,
    onMigrateLegacyEqualizerProfile: (LegacyEqualizerProfile) -> Unit,
    demoSession: Boolean? = null,
) {
    when (connectionStatus) {
        is ConnectionStatus.Connected -> {
            DeviceSettingsNavigationScreen(
                connectionStatus = connectionStatus,
                demoSession = demoSession,
                onBack = onBack,
                setSettingValues = setSettingValues,
                allSettingsFlow = allSettingsFlow,
                categoryIdsFlow = categoryIdsFlow,
                getSettingsInCategoryFlow = getSettingsInCategoryFlow,
                quickPresetSlotsFlow = quickPresetSlotsFlow,
                onQuickPresetSlotChange = onQuickPresetSlotChange,
                quickPresetsFlow = quickPresetsFlow,
                activateQuickPreset = activateQuickPreset,
                createQuickPreset = createQuickPreset,
                deleteQuickPreset = deleteQuickPreset,
                toggleQuickPresetSetting = toggleQuickPresetSetting,
                featuredSettingSlotsFlow = featuredSettingSlotsFlow,
                onFeaturedSettingSlotChange = onFeaturedSettingSlotChange,
                onQuickPresetLoadCurrentSettings = onQuickPresetLoadCurrentSettings,
                legacyEqualizerProfilesFlow = legacyEqualizerProfilesFlow,
                onMigrateLegacyEqualizerProfile = onMigrateLegacyEqualizerProfile,
            )
        }

        ConnectionStatus.AwaitingConnection -> Loading()

        is ConnectionStatus.Connecting -> Loading()

        ConnectionStatus.Disconnected -> Disconnected()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeviceSettingsNavigationScreen(
    connectionStatus: ConnectionStatus.Connected,
    demoSession: Boolean?,
    onBack: () -> Unit = {},
    setSettingValues: (settingValues: List<Pair<String, Value>>) -> Unit,
    categoryIdsFlow: Flow<List<String>>,
    allSettingsFlow: Flow<List<Pair<String, Setting>>>,
    getSettingsInCategoryFlow: (categoryId: String) -> Flow<List<Pair<String, Setting>>>,
    quickPresetSlotsFlow: Flow<List<String?>>,
    onQuickPresetSlotChange: (Int, String?) -> Unit,
    quickPresetsFlow: Flow<List<QuickPreset>>,
    activateQuickPreset: (name: String) -> Unit,
    createQuickPreset: (name: String) -> Unit,
    deleteQuickPreset: (name: String) -> Unit,
    toggleQuickPresetSetting: (name: String, settingId: String, enabled: Boolean) -> Unit,
    featuredSettingSlotsFlow: Flow<List<String?>>,
    onFeaturedSettingSlotChange: (Int, String?) -> Unit,
    onQuickPresetLoadCurrentSettings: (String) -> Unit,
    legacyEqualizerProfilesFlow: Flow<List<LegacyEqualizerProfile>>,
    onMigrateLegacyEqualizerProfile: (LegacyEqualizerProfile) -> Unit,
) {
    val categoryIds by categoryIdsFlow.collectAsState(emptyList())

    val listedScreens: MutableList<ScreenInfo> =
        categoryIds.map { Screen.SettingsCategory(it).screenInfo() }.toMutableList()
    listedScreens.add(Screen.QuickPresets.screenInfo)
    listedScreens.add(Screen.StatusNotification.screenInfo)
    listedScreens.add(Screen.MigrateLegacyEqualizerProfiles.screenInfo)

    val navController = rememberNavController()
    PrecisionStudioTheme {
        NavHost(
            navController = navController,
            startDestination = Screen.ScreenSelection,
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
        ) {
            composable<Screen.ScreenSelection> {
                StudioDestination(
                    title = if (connectionStatus.deviceManager.device.model() == "SoundcoreA3947") {
                        "Liberty Studio"
                    } else {
                        translateDeviceModel(connectionStatus.deviceManager.device.model())
                    },
                    onBack = { if (!navController.popBackStack()) onBack() },
                    demoSession = demoSession,
                ) {
                    val navigate: (Screen) -> Unit = { screen ->
                        navController.navigate(screen) {
                            popUpTo(Screen.ScreenSelection)
                            launchSingleTop = true
                        }
                    }
                    if (connectionStatus.deviceManager.device.model() == "SoundcoreA3947") {
                        val settings by allSettingsFlow.collectAsState(emptyList())
                        val presets by quickPresetsFlow.collectAsState(emptyList())
                        LibertyDashboard(
                            screens = listedScreens,
                            settings = settings,
                            setSettings = setSettingValues,
                            onNavigation = navigate,
                            demoSession = demoSession,
                            quickPresets = presets,
                            onActivatePreset = activateQuickPreset,
                        )
                    } else {
                        CategorySelectionScreen(screens = listedScreens, onNavigation = navigate)
                    }
                }
            }
            composable<Screen.SettingsCategory> { backStackEntry ->
                StudioDestination(
                    title = translateCategoryId(backStackEntry.toRoute<Screen.SettingsCategory>().categoryId),
                    onBack = { if (!navController.popBackStack()) onBack() },
                    demoSession = demoSession,
                ) {
                    val route = backStackEntry.toRoute<Screen.SettingsCategory>()
                    val settings by getSettingsInCategoryFlow(route.categoryId).collectAsState(emptyList())
                    SettingCategoryScreen(
                        deviceModel = connectionStatus.deviceManager.device.model(),
                        categoryId = route.categoryId,
                        settings = settings,
                        setSettings = setSettingValues,
                    )
                }
            }

            composable<Screen.QuickPresets> {
                StudioDestination(
                    title = Screen.QuickPresets.screenInfo.name.translated(),
                    onBack = { if (!navController.popBackStack()) onBack() },
                    demoSession = demoSession,
                ) {
                    val quickPresets by quickPresetsFlow.collectAsState(emptyList())
                    QuickPresetsScreen(
                        quickPresets = quickPresets,
                        onActivate = activateQuickPreset,
                        onCreate = createQuickPreset,
                        onEdit = { navController.navigate(Screen.EditQuickPreset(it)) },
                        onDelete = deleteQuickPreset,
                    )
                }
            }

            composable<Screen.EditQuickPreset> { backStackEntry ->
                StudioDestination(
                    title = backStackEntry.toRoute<Screen.EditQuickPreset>().name,
                    onBack = { if (!navController.popBackStack()) onBack() },
                    demoSession = demoSession,
                ) {
                    val route = backStackEntry.toRoute<Screen.EditQuickPreset>()
                    val quickPresets by quickPresetsFlow.collectAsState(emptyList())
                    val quickPreset = quickPresets.find { it.name == route.name }
                    val settings by allSettingsFlow.collectAsState(emptyList())
                    if (quickPreset != null) {
                        EditQuickPresetPage(
                            settings = settings.toMap(),
                            quickPreset = quickPreset,
                            onToggleSetting = toggleQuickPresetSetting,
                            onLoadCurrentSettings = { onQuickPresetLoadCurrentSettings(quickPreset.name) },
                        )
                    }
                }
            }

            composable<Screen.StatusNotification> {
                StudioDestination(
                    title = Screen.StatusNotification.screenInfo.name.translated(),
                    onBack = { if (!navController.popBackStack()) onBack() },
                    demoSession = demoSession,
                ) {
                    val settings by allSettingsFlow.collectAsState(emptyList())
                    val featuredSettingSlots by featuredSettingSlotsFlow.collectAsState(emptyList())
                    val quickPresets by quickPresetsFlow.collectAsState(emptyList())
                    val quickPresetSlots by quickPresetSlotsFlow.collectAsState(emptyList())
                    StatusNotificationScreen(
                        settingIds = settings.map { it.first },
                        featuredSettingSlots = featuredSettingSlots,
                        onFeaturedSettingSlotChange = onFeaturedSettingSlotChange,
                        quickPresets = quickPresets.map { it.name },
                        quickPresetSlots = quickPresetSlots,
                        onQuickPresetSlotChange = onQuickPresetSlotChange,
                    )
                }
            }

            composable<Screen.MigrateLegacyEqualizerProfiles> {
                StudioDestination(
                    title = Screen.MigrateLegacyEqualizerProfiles.screenInfo.name.translated(),
                    onBack = { if (!navController.popBackStack()) onBack() },
                    demoSession = demoSession,
                ) {
                    val legacyEqualizerProfiles by legacyEqualizerProfilesFlow.collectAsState(emptyList())
                    MigrateLegacyEqualizerProfilesScreen(
                        legacyEqualizerProfiles = legacyEqualizerProfiles,
                        onMigrateLegacyEqualizerProfile = onMigrateLegacyEqualizerProfile,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StudioDestination(
    title: String,
    onBack: () -> Unit,
    demoSession: Boolean? = null,
    content: @Composable () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                title = {
                    Column {
                        Text(
                            title,
                            style = if (demoSession == true) {
                                MaterialTheme.typography.titleMedium
                            } else {
                                MaterialTheme.typography.titleLarge
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (demoSession == true) {
                            Text(
                                "Demo mode · simulated settings",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_back_24px),
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        androidx.compose.foundation.layout.Box(Modifier.padding(padding).padding(horizontal = 10.dp)) {
            content()
        }
    }
}

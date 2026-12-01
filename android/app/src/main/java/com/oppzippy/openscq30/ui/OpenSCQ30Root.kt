package com.oppzippy.openscq30.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.features.preferences.prefersDarkTheme
import com.oppzippy.openscq30.features.soundcoredevice.service.ConnectionStatus
import com.oppzippy.openscq30.features.soundcoredevice.service.DeviceConnectionManager
import com.oppzippy.openscq30.lib.wrapper.PairedDevice
import com.oppzippy.openscq30.ui.deviceselection.DeviceSelectionScreen
import com.oppzippy.openscq30.ui.devicesettings.DeviceSettingsScreen
import com.oppzippy.openscq30.ui.devicesettings.StudioConnectionProgress
import com.oppzippy.openscq30.ui.theme.GraphiteStudioTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn

@Composable
fun OpenSCQ30Root(viewModel: OpenSCQ30RootViewModel = hiltViewModel()) {
    viewModel.toastHandler.Show()
    GraphiteStudioTheme(darkTheme = prefersDarkTheme()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            Box(Modifier.safeDrawingPadding()) {
                if (viewModel.version2BreakingChangesMessage.shouldShow.collectAsState(false).value) {
                    WhatsNew(
                        messageHtml = stringResource(R.string.version_2_breaking_changes),
                        onClose = { viewModel.version2BreakingChangesMessage.setShown() },
                    )
                }

                val connectionStatus by viewModel.connectionStatusFlow.collectAsState()
                var selectedDevice by remember { mutableStateOf<PairedDevice?>(null) }
                var matchedDevice by remember { mutableStateOf<PairedDevice?>(null) }
                var verifiedSession by remember { mutableStateOf<Pair<DeviceConnectionManager, Boolean>?>(null) }
                LaunchedEffect(connectionStatus) {
                    when (val status = connectionStatus) {
                        is ConnectionStatus.Connecting -> {
                            matchedDevice = selectedDevice?.takeIf { it.macAddress == status.macAddress }
                            verifiedSession = null
                        }

                        is ConnectionStatus.Connected -> {
                            if (verifiedSession?.first !== status.deviceManager) {
                                verifiedSession = matchedDevice?.let { status.deviceManager to it.isDemo }
                            }
                            selectedDevice = null
                            matchedDevice = null
                        }

                        ConnectionStatus.AwaitingConnection -> {
                            matchedDevice = null
                            verifiedSession = null
                        }

                        ConnectionStatus.Disconnected -> {
                            selectedDevice = null
                            matchedDevice = null
                            verifiedSession = null
                        }
                    }
                }

                val isConnected =
                    connectionStatus is ConnectionStatus.Connected ||
                        connectionStatus is ConnectionStatus.Connecting
                BackHandler(enabled = isConnected) {
                    viewModel.stopDeviceService()
                }
                if (isConnected) {
                    val deviceSettings = viewModel.deviceSettingsManager.collectAsState().value
                    val connected = connectionStatus as? ConnectionStatus.Connected
                    if (connected != null && deviceSettings != null) {
                        val allSettings = remember(deviceSettings) {
                            deviceSettings.allSettingsFlow.distinctUntilChanged().flowOn(Dispatchers.Default)
                        }
                        val categoryIds = remember(deviceSettings) {
                            deviceSettings.categoryIdsFlow.distinctUntilChanged().flowOn(Dispatchers.Default)
                        }
                        key(deviceSettings) {
                            DeviceSettingsScreen(
                                connectionStatus = connected,
                                demoSession = verifiedSession?.takeIf { it.first === connected.deviceManager }?.second,
                                onBack = { viewModel.stopDeviceService() },
                                setSettingValues = { deviceSettings.setSettingValues(it) },
                                allSettingsFlow = allSettings,
                                categoryIdsFlow = categoryIds,
                                getSettingsInCategoryFlow = { deviceSettings.getSettingsInCategoryFlow(it) },
                                quickPresetSlotsFlow = deviceSettings.quickPresetSlots,
                                onQuickPresetSlotChange = { index, name ->
                                    deviceSettings.setQuickPresetSlot(index, name)
                                },
                                quickPresetsFlow = deviceSettings.quickPresetsFlow,
                                activateQuickPreset = { deviceSettings.activateQuickPreset(it) },
                                createQuickPreset = { deviceSettings.createQuickPreset(it) },
                                deleteQuickPreset = { deviceSettings.deleteQuickPreset(it) },
                                toggleQuickPresetSetting = { name: String, settingId: String, enabled: Boolean ->
                                    deviceSettings.toggleQuickPresetSetting(name, settingId, enabled)
                                },
                                featuredSettingSlotsFlow = deviceSettings.featuredSettingSlots,
                                onFeaturedSettingSlotChange = { index, name ->
                                    deviceSettings.setFeaturedSettingSlot(index, name)
                                },
                                onQuickPresetLoadCurrentSettings = { deviceSettings.createQuickPreset(it) },
                                legacyEqualizerProfilesFlow = deviceSettings.legacyEqualizerProfilesFlow,
                                onMigrateLegacyEqualizerProfile = { deviceSettings.migrateLegacyEqualizerProfile(it) },
                            )
                        }
                    } else {
                        StudioConnectionProgress("Connecting to your earbuds…", onBack = viewModel::stopDeviceService)
                    }
                } else {
                    DeviceSelectionScreen(
                        onDeviceSelected = {
                            selectedDevice = it
                            matchedDevice = null
                            verifiedSession = null
                            viewModel.selectDevice(it.macAddress)
                        },
                    )
                }
            }
        }
    }
}

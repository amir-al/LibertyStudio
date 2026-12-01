// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import com.oppzippy.openscq30.lib.wrapper.Setting
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class LibertyDashboardTest {
    @Test
    fun dashboardReadsOnlyItsSettingsAndSkipsIdenticalSnapshots() = runBlocking {
        var refresh = 0
        val reads = List(3) { mutableListOf<String>() }
        val snapshots = flowOf(0, 1, 2).onEach { refresh = it }.observeLibertySettings { id ->
            reads[refresh].add(id)
            when (id) {
                "ldac" -> Setting.ToggleSetting(refresh == 2)
                "resetButtonsToDefault" -> Setting.Action()
                "importCustomEqualizerProfiles" -> Setting.ImportStringSetting(null)
                else -> null
            }
        }.toList()

        assertEquals(reads[0].toSet().size, reads[0].size)
        assertEquals(reads[0], reads[1])
        assertEquals(reads[0], reads[2])
        assertFalse("importCustomEqualizerProfiles" in reads[0])
        assertEquals(2, snapshots.size)
        assertEquals(setOf("ldac", "resetButtonsToDefault"), snapshots.first().keys)
        assertEquals(Setting.ToggleSetting(false), snapshots.first()["ldac"])
        assertEquals(Setting.ToggleSetting(true), snapshots.last()["ldac"])
    }

    @Test
    fun reportedLevelsUseDeviceResolution() {
        assertEquals(0.4f, batteryFraction("2/5")!!, 0.0001f)
        assertEquals(1f, batteryFraction("5/5")!!, 0.0001f)
        assertEquals(0f, batteryFraction("0/5")!!, 0.0001f)
    }

    @Test
    fun unavailableOrInvalidLevelsAreNotZero() {
        listOf(null, "", "255/5", "-1/5", "1/0", "1/5/5", "NaN/5", "1/Infinity").forEach {
            assertNull(batteryFraction(it))
        }
    }

    @Test
    fun eqGraphBandSelectionClampsToReportedBandCount() {
        assertEquals(0, eqBandAt(-10f, 100f, 8))
        assertEquals(4, eqBandAt(57f, 100f, 8))
        assertEquals(7, eqBandAt(110f, 100f, 8))
        assertEquals(0, eqBandAt(10f, 0f, 8))
    }

    @Test
    fun eqGraphGainClampsToHardwareRange() {
        assertEquals(120.toShort(), eqGainAt(-1f, 100f, -120, 120))
        assertEquals(0.toShort(), eqGainAt(50f, 100f, -120, 120))
        assertEquals((-120).toShort(), eqGainAt(101f, 100f, -120, 120))
    }
}

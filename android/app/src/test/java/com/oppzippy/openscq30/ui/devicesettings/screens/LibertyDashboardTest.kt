// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LibertyDashboardTest {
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

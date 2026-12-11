package com.martorell.albert.meteomartocompose.ui.navigation

import android.content.Intent
import com.martorell.albert.meteomartocompose.utils.AppConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlertDeepLinkValidatorTest {

    @Test
    fun `parseAlertTemperature accepts valid meteomarto alert URIs and normalizes negative zero`() {
        assertEquals(
            38.5,
            AlertDeepLinkValidator.parseAlertTemperature(
                action = Intent.ACTION_VIEW,
                scheme = AppConstants.DEEP_LINK_SCHEME,
                host = AppConstants.DEEP_LINK_HOST_ALERT,
                pathSegments = listOf(AppConstants.DEEP_LINK_PATH_HIGH_TEMP, "38.5"),
            ),
        )
        assertEquals(
            -100.0,
            AlertDeepLinkValidator.parseAlertTemperature(
                action = Intent.ACTION_VIEW,
                scheme = AppConstants.DEEP_LINK_SCHEME,
                host = AppConstants.DEEP_LINK_HOST_ALERT,
                pathSegments = listOf(AppConstants.DEEP_LINK_PATH_HIGH_TEMP, "-100.0"),
            ),
        )
        assertEquals(
            100.0,
            AlertDeepLinkValidator.parseAlertTemperature(
                action = Intent.ACTION_VIEW,
                scheme = AppConstants.DEEP_LINK_SCHEME,
                host = AppConstants.DEEP_LINK_HOST_ALERT,
                pathSegments = listOf(AppConstants.DEEP_LINK_PATH_HIGH_TEMP, "100.0"),
            ),
        )

        val normalizedZero = AlertDeepLinkValidator.parseAlertTemperature(
            action = Intent.ACTION_VIEW,
            scheme = AppConstants.DEEP_LINK_SCHEME,
            host = AppConstants.DEEP_LINK_HOST_ALERT,
            pathSegments = listOf(AppConstants.DEEP_LINK_PATH_HIGH_TEMP, "-0.0"),
        )
        assertEquals(0.0.toBits(), normalizedZero?.toBits())
    }

    @Test
    fun `parseAlertTemperature rejects invalid action scheme host path non-numeric non-finite and out-of-range values`() {
        assertNull(
            AlertDeepLinkValidator.parseAlertTemperature(
                action = Intent.ACTION_MAIN,
                scheme = AppConstants.DEEP_LINK_SCHEME,
                host = AppConstants.DEEP_LINK_HOST_ALERT,
                pathSegments = listOf(AppConstants.DEEP_LINK_PATH_HIGH_TEMP, "38.5"),
            ),
        )
        assertNull(
            AlertDeepLinkValidator.parseAlertTemperature(
                action = null,
                scheme = AppConstants.DEEP_LINK_SCHEME,
                host = AppConstants.DEEP_LINK_HOST_ALERT,
                pathSegments = listOf(AppConstants.DEEP_LINK_PATH_HIGH_TEMP, "38.5"),
            ),
        )
        assertNull(
            AlertDeepLinkValidator.parseAlertTemperature(
                action = Intent.ACTION_VIEW,
                scheme = "https",
                host = AppConstants.DEEP_LINK_HOST_ALERT,
                pathSegments = listOf(AppConstants.DEEP_LINK_PATH_HIGH_TEMP, "38.5"),
            ),
        )
        assertNull(
            AlertDeepLinkValidator.parseAlertTemperature(
                action = Intent.ACTION_VIEW,
                scheme = AppConstants.DEEP_LINK_SCHEME,
                host = "weather",
                pathSegments = listOf(AppConstants.DEEP_LINK_PATH_HIGH_TEMP, "38.5"),
            ),
        )
        assertNull(
            AlertDeepLinkValidator.parseAlertTemperature(
                action = Intent.ACTION_VIEW,
                scheme = AppConstants.DEEP_LINK_SCHEME,
                host = AppConstants.DEEP_LINK_HOST_ALERT,
                pathSegments = null,
            ),
        )
        assertNull(
            AlertDeepLinkValidator.parseAlertTemperature(
                action = Intent.ACTION_VIEW,
                scheme = AppConstants.DEEP_LINK_SCHEME,
                host = AppConstants.DEEP_LINK_HOST_ALERT,
                pathSegments = listOf(AppConstants.DEEP_LINK_PATH_HIGH_TEMP),
            ),
        )
        assertNull(
            AlertDeepLinkValidator.parseAlertTemperature(
                action = Intent.ACTION_VIEW,
                scheme = AppConstants.DEEP_LINK_SCHEME,
                host = AppConstants.DEEP_LINK_HOST_ALERT,
                pathSegments = listOf("unknown", "38.5"),
            ),
        )
        assertNull(
            AlertDeepLinkValidator.parseAlertTemperature(
                action = Intent.ACTION_VIEW,
                scheme = AppConstants.DEEP_LINK_SCHEME,
                host = AppConstants.DEEP_LINK_HOST_ALERT,
                pathSegments = listOf(AppConstants.DEEP_LINK_PATH_HIGH_TEMP, "38.5", "extra"),
            ),
        )

        listOf("abc", "NaN", "Infinity", "-Infinity", "-100.1", "100.1").forEach { invalidTemp ->
            assertNull(
                "Expected null for temperature '$invalidTemp'",
                AlertDeepLinkValidator.parseAlertTemperature(
                    action = Intent.ACTION_VIEW,
                    scheme = AppConstants.DEEP_LINK_SCHEME,
                    host = AppConstants.DEEP_LINK_HOST_ALERT,
                    pathSegments = listOf(AppConstants.DEEP_LINK_PATH_HIGH_TEMP, invalidTemp),
                ),
            )
        }
    }
}

package com.martorell.albert.meteomartocompose.ui.navigation

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.martorell.albert.meteomartocompose.MainActivity
import com.martorell.albert.meteomartocompose.data.remoteconfig.mappers.RemoteConfigMapper
import com.martorell.albert.meteomartocompose.utils.AppConstants

private const val EXPECTED_PATH_SEGMENT_COUNT = 2

/**
 * Validates and sanitizes incoming high-temperature alert deep-link intents against strict scheme, host, path,
 * and meteorological temperature bounds (`-100.0..100.0` °C). Strips untrusted extras and flags into an explicit
 * [MainActivity] `ACTION_VIEW` intent, substituting a neutral `ACTION_MAIN` intent when malformed.
 */
internal object AlertDeepLinkValidator {

    internal fun parseAlertTemperature(
        action: String?,
        scheme: String?,
        host: String?,
        pathSegments: List<String>?,
    ): Double? {
        if (action != Intent.ACTION_VIEW) return null
        if (scheme != AppConstants.DEEP_LINK_SCHEME) return null
        if (host != AppConstants.DEEP_LINK_HOST_ALERT) return null
        if (pathSegments?.size != EXPECTED_PATH_SEGMENT_COUNT) return null
        if (pathSegments[0] != AppConstants.DEEP_LINK_PATH_HIGH_TEMP) return null

        val parsed = pathSegments[1].toDoubleOrNull() ?: return null
        if (!parsed.isFinite()) return null
        if (parsed !in RemoteConfigMapper.MIN_TEMP_LIMIT..RemoteConfigMapper.MAX_TEMP_LIMIT) return null

        return if (parsed == 0.0) 0.0 else parsed
    }

    fun sanitizeIncomingIntent(intent: Intent?, context: Context): Intent {
        if (intent == null) return neutralIntent(context)

        val data = intent.data
        val isDeepLinkCandidate =
            intent.action == Intent.ACTION_VIEW || data?.scheme == AppConstants.DEEP_LINK_SCHEME
        if (!isDeepLinkCandidate) return intent

        val temperature = parseAlertTemperature(
            action = intent.action,
            scheme = data?.scheme,
            host = data?.host,
            pathSegments = data?.pathSegments,
        ) ?: return neutralIntent(context)

        return Intent(
            Intent.ACTION_VIEW,
            "${AppConstants.DEEP_LINK_BASE}/$temperature".toUri(),
            context,
            MainActivity::class.java,
        )
    }

    fun isAlertDeepLink(intent: Intent?): Boolean {
        if (intent == null) return false
        val data = intent.data
        return parseAlertTemperature(
            action = intent.action,
            scheme = data?.scheme,
            host = data?.host,
            pathSegments = data?.pathSegments,
        ) != null
    }

    fun neutralIntent(context: Context): Intent =
        Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
        }
}

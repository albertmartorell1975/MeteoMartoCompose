package com.martorell.albert.meteomartocompose.domain.cityweather

/**
 * Measurement window reported by OpenWeather for precipitation telemetry.
 *
 * Used by domain, persistence, and presentation layers to distinguish rainfall totals
 * measured over the last hour from those measured over the last 3 hours.
 *
 * @property hours Duration of the rainfall measurement window in hours.
 */
enum class RainWindow(val hours: Int) {
    /** Precipitation accumulated over the last 1 hour (`rain.1h`). */
    LAST_HOUR(1),

    /** Precipitation accumulated over the last 3 hours (`rain.3h`). */
    LAST_3_HOURS(3),
    ;

    companion object {
        /**
         * Resolves a persisted window duration in hours to its corresponding [RainWindow].
         *
         * Returns [LAST_HOUR] for `1`, [LAST_3_HOURS] for `3`, and `null` for `null`
         * or any unsupported duration.
         *
         * @param hours Persisted rainfall window duration in hours, if available.
         * @return Matching [RainWindow] entry, or `null` when absent or unknown.
         */
        fun fromHours(hours: Int?): RainWindow? =
            when (hours) {
                LAST_HOUR.hours -> LAST_HOUR
                LAST_3_HOURS.hours -> LAST_3_HOURS
                else -> null
            }
    }
}

package com.martorell.albert.meteomartocompose.framework.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Non-destructive Room migration from schema version 2 to version 3.
 *
 * Appends `weatherConditionId` and `isNight` columns (`INTEGER NOT NULL DEFAULT 0`)
 * to the `CityWeather` table while preserving all existing city, user, and location rows.
 */
val MIGRATION_2_3: Migration = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE CityWeather ADD COLUMN weatherConditionId INTEGER NOT NULL DEFAULT 0",
        )
        db.execSQL(
            "ALTER TABLE CityWeather ADD COLUMN isNight INTEGER NOT NULL DEFAULT 0",
        )
    }
}

/**
 * Non-destructive Room migration from schema version 3 to version 4.
 *
 * Appends nullable `rainWindowHours` (`INTEGER DEFAULT NULL`) to the `CityWeather` table
 * and converts legacy v3 `Kelvin / 10` temperatures in the `18.0..35.0` band to real Celsius
 * while preserving all existing city, user, and location rows.
 */
val MIGRATION_3_4: Migration = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE CityWeather ADD COLUMN rainWindowHours INTEGER DEFAULT NULL",
        )
        db.execSQL(
            "UPDATE CityWeather " +
                "SET temperature = ROUND((temperature * 10.0) - 273.15, 1), " +
                "temperatureMin = ROUND((temperatureMin * 10.0) - 273.15, 1), " +
                "temperatureMax = ROUND((temperatureMax * 10.0) - 273.15, 1) " +
                "WHERE temperature BETWEEN 18.0 AND 35.0",
        )
    }
}

/**
 * Non-destructive Room migration from schema version 4 to version 5.
 *
 * Appends `lastUpdatedEpochMillis` (`INTEGER NOT NULL DEFAULT 0`) to the `CityWeather` table
 * while preserving all existing city, user, and location rows.
 */
val MIGRATION_4_5: Migration = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE CityWeather ADD COLUMN lastUpdatedEpochMillis INTEGER NOT NULL DEFAULT 0",
        )
    }
}

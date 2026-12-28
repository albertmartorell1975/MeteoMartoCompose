package com.martorell.albert.meteomartocompose.framework.db

import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.lang.reflect.Proxy

class MeteoMartoDatabaseMigrationTest {

    @Test
    fun `migration 2 to 3 adds weatherConditionId and isNight columns matching exported v3 schema`() {
        val executedSql = mutableListOf<String>()
        val recordingDatabase = createSqlRecorder(executedSql)

        assertEquals(2, MIGRATION_2_3.startVersion)
        assertEquals(3, MIGRATION_2_3.endVersion)

        MIGRATION_2_3.migrate(recordingDatabase)

        assertEquals(
            listOf(
                "ALTER TABLE CityWeather ADD COLUMN weatherConditionId INTEGER NOT NULL DEFAULT 0",
                "ALTER TABLE CityWeather ADD COLUMN isNight INTEGER NOT NULL DEFAULT 0",
            ),
            executedSql,
        )
        executedSql.forEach { sql ->
            val normalized = sql.uppercase()
            assertTrue("Unexpected destructive statement: $sql", !normalized.contains("DROP "))
            assertTrue("Unexpected destructive statement: $sql", !normalized.contains("DELETE "))
            assertTrue("Unexpected destructive statement: $sql", !normalized.contains("TRUNCATE "))
        }

        val schemaFile = resolveSchemaFile(version = 3)
        assertTrue("Expected exported Room schema at ${schemaFile.absolutePath}", schemaFile.isFile)

        val root = Json.parseToJsonElement(schemaFile.readText()).jsonObject
        val database = root.getValue("database").jsonObject
        assertEquals(3, database.getValue("version").jsonPrimitive.int)

        val entities = database.getValue("entities").jsonArray.map { it.jsonObject }
        val cityWeatherEntity = entities.firstOrNull {
            it.getValue("tableName").jsonPrimitive.content == "CityWeather"
        }
        assertNotNull("CityWeather entity must exist in exported v3 schema", cityWeatherEntity)

        val createSql = cityWeatherEntity!!.getValue("createSql").jsonPrimitive.content
        assertTrue(createSql.contains("`weatherConditionId` INTEGER NOT NULL DEFAULT 0"))
        assertTrue(createSql.contains("`isNight` INTEGER NOT NULL DEFAULT 0"))

        val fieldsByName = cityWeatherEntity.getValue("fields").jsonArray
            .map { it.jsonObject }
            .associateBy { it.getValue("columnName").jsonPrimitive.content }

        val conditionIdField = fieldsByName["weatherConditionId"]
        assertNotNull("weatherConditionId field missing from schema", conditionIdField)
        assertEquals("INTEGER", conditionIdField!!.getValue("affinity").jsonPrimitive.content)
        assertTrue(conditionIdField.getValue("notNull").jsonPrimitive.boolean)
        assertEquals("0", conditionIdField.getValue("defaultValue").jsonPrimitive.content)

        val isNightField = fieldsByName["isNight"]
        assertNotNull("isNight field missing from schema", isNightField)
        assertEquals("INTEGER", isNightField!!.getValue("affinity").jsonPrimitive.content)
        assertTrue(isNightField.getValue("notNull").jsonPrimitive.boolean)
        assertEquals("0", isNightField.getValue("defaultValue").jsonPrimitive.content)
    }

    @Test
    fun `migration 3 to 4 adds nullable rainWindowHours column and converts legacy temperatures matching v4 schema`() {
        val executedSql = mutableListOf<String>()
        val recordingDatabase = createSqlRecorder(executedSql)

        assertEquals(3, MIGRATION_3_4.startVersion)
        assertEquals(4, MIGRATION_3_4.endVersion)

        MIGRATION_3_4.migrate(recordingDatabase)

        assertEquals(
            listOf(
                "ALTER TABLE CityWeather ADD COLUMN rainWindowHours INTEGER DEFAULT NULL",
                "UPDATE CityWeather " +
                    "SET temperature = ROUND((temperature * 10.0) - 273.15, 1), " +
                    "temperatureMin = ROUND((temperatureMin * 10.0) - 273.15, 1), " +
                    "temperatureMax = ROUND((temperatureMax * 10.0) - 273.15, 1) " +
                    "WHERE temperature BETWEEN 18.0 AND 35.0",
            ),
            executedSql,
        )
        executedSql.forEach { sql ->
            val normalized = sql.uppercase()
            assertTrue("Unexpected destructive statement: $sql", !normalized.contains("DROP "))
            assertTrue("Unexpected destructive statement: $sql", !normalized.contains("DELETE "))
            assertTrue("Unexpected destructive statement: $sql", !normalized.contains("TRUNCATE "))
        }

        val schemaFile = resolveSchemaFile(version = 4)
        assertTrue("Expected exported Room schema at ${schemaFile.absolutePath}", schemaFile.isFile)

        val root = Json.parseToJsonElement(schemaFile.readText()).jsonObject
        val database = root.getValue("database").jsonObject
        assertEquals(4, database.getValue("version").jsonPrimitive.int)

        val entities = database.getValue("entities").jsonArray.map { it.jsonObject }
        val cityWeatherEntity = entities.firstOrNull {
            it.getValue("tableName").jsonPrimitive.content == "CityWeather"
        }
        assertNotNull("CityWeather entity must exist in exported v4 schema", cityWeatherEntity)

        val createSql = cityWeatherEntity!!.getValue("createSql").jsonPrimitive.content
        assertTrue(createSql.contains("`rainWindowHours` INTEGER"))

        val fieldsByName = cityWeatherEntity.getValue("fields").jsonArray
            .map { it.jsonObject }
            .associateBy { it.getValue("columnName").jsonPrimitive.content }

        val rainWindowField = fieldsByName["rainWindowHours"]
        assertNotNull("rainWindowHours field missing from v4 schema", rainWindowField)
        assertEquals("INTEGER", rainWindowField!!.getValue("affinity").jsonPrimitive.content)
        assertFalse(rainWindowField["notNull"]?.jsonPrimitive?.boolean ?: false)
    }

    @Test
    fun `migration 4 to 5 adds non-null lastUpdatedEpochMillis column with default 0 matching v5 schema`() {
        val executedSql = mutableListOf<String>()
        val recordingDatabase = createSqlRecorder(executedSql)

        assertEquals(4, MIGRATION_4_5.startVersion)
        assertEquals(5, MIGRATION_4_5.endVersion)

        MIGRATION_4_5.migrate(recordingDatabase)

        assertEquals(
            listOf(
                "ALTER TABLE CityWeather ADD COLUMN lastUpdatedEpochMillis INTEGER NOT NULL DEFAULT 0",
            ),
            executedSql,
        )
        executedSql.forEach { sql ->
            val normalized = sql.uppercase()
            assertTrue("Unexpected destructive statement: $sql", !normalized.contains("DROP "))
            assertTrue("Unexpected destructive statement: $sql", !normalized.contains("DELETE "))
            assertTrue("Unexpected destructive statement: $sql", !normalized.contains("TRUNCATE "))
        }

        val schemaFile = resolveSchemaFile(version = 5)
        assertTrue("Expected exported Room schema at ${schemaFile.absolutePath}", schemaFile.isFile)

        val root = Json.parseToJsonElement(schemaFile.readText()).jsonObject
        val database = root.getValue("database").jsonObject
        assertEquals(5, database.getValue("version").jsonPrimitive.int)

        val entities = database.getValue("entities").jsonArray.map { it.jsonObject }
        val cityWeatherEntity = entities.firstOrNull {
            it.getValue("tableName").jsonPrimitive.content == "CityWeather"
        }
        assertNotNull("CityWeather entity must exist in exported v5 schema", cityWeatherEntity)

        val createSql = cityWeatherEntity!!.getValue("createSql").jsonPrimitive.content
        assertTrue(createSql.contains("`lastUpdatedEpochMillis` INTEGER NOT NULL DEFAULT 0"))

        val fieldsByName = cityWeatherEntity.getValue("fields").jsonArray
            .map { it.jsonObject }
            .associateBy { it.getValue("columnName").jsonPrimitive.content }

        val lastUpdatedField = fieldsByName["lastUpdatedEpochMillis"]
        assertNotNull("lastUpdatedEpochMillis field missing from v5 schema", lastUpdatedField)
        assertEquals("INTEGER", lastUpdatedField!!.getValue("affinity").jsonPrimitive.content)
        assertTrue(lastUpdatedField.getValue("notNull").jsonPrimitive.boolean)
        assertEquals("0", lastUpdatedField.getValue("defaultValue").jsonPrimitive.content)
    }

    private fun createSqlRecorder(executedSql: MutableList<String>): SupportSQLiteDatabase =
        Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java),
        ) { _, method, args ->
            when (method.name) {
                "execSQL" -> {
                    require(args != null && args.size == 1) {
                        "Expected single-argument execSQL(String), received ${args?.size ?: 0} args"
                    }
                    executedSql.add(args[0] as String)
                    Unit
                }
                else -> throw UnsupportedOperationException("Unexpected database call: ${method.name}")
            }
        } as SupportSQLiteDatabase

    private fun resolveSchemaFile(version: Int = 3): File {
        val relativePath =
            "schemas/com.martorell.albert.meteomartocompose.framework.db.MeteoMartoDatabase/$version.json"
        val moduleRelative = File(relativePath)
        return if (moduleRelative.isFile) moduleRelative else File("app/$relativePath")
    }
}

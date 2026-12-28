package com.martorell.albert.meteomartocompose.gradleplugins

import info.solidsoft.gradle.pitest.PitestPlugin
import info.solidsoft.gradle.pitest.PitestPluginExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention plugin applying opt-in, diff-scoped PITest mutation testing strictly to pure
 * Kotlin/JVM modules (`org.jetbrains.kotlin.jvm`).
 *
 * Controlled globally via `pitest.enabled` in `gradle.properties` (defaults to `true`);
 * when set to `false`, PITest is not applied and no `pitest` tasks are registered.
 */
class JvmPitestConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        val isEnabled = providers.gradleProperty(PITEST_ENABLED_PROPERTY)
            .map(String::toBoolean)
            .getOrElse(true)
        if (!isEnabled) return

        pluginManager.withPlugin(KOTLIN_JVM_PLUGIN_ID) {
            pluginManager.apply(PitestPlugin::class.java)

            val targetClassesProvider = providers.gradleProperty(TARGET_CLASSES_PROPERTY)
                .map { raw ->
                    raw.split(",")
                        .map(String::trim)
                        .filter(String::isNotEmpty)
                        .toSet()
                }
                .orElse(setOf(DEFAULT_TARGET_CLASSES))

            extensions.configure<PitestPluginExtension> {
                targetClasses.set(targetClassesProvider)
                mutators.set(setOf("DEFAULTS"))
                outputFormats.set(setOf("XML", "HTML"))
                timestampedReports.set(false)
                failWhenNoMutations.set(false)
                useClasspathFile.set(true)
                threads.set(Runtime.getRuntime().availableProcessors().coerceAtMost(MAX_THREADS))
                avoidCallsTo.set(
                    setOf(
                        "kotlin.jvm.internal",
                        "kotlin.ResultKt",
                        "kotlinx.coroutines.DebugProbesKt",
                    )
                )
                excludedMethods.set(
                    setOf(
                        "equals",
                        "hashCode",
                        "toString",
                        "copy",
                        "copy\$default",
                        "component.*",
                        "values",
                        "valueOf",
                        "getEntries",
                    )
                )
            }
        }
    }

    private companion object {
        const val KOTLIN_JVM_PLUGIN_ID = "org.jetbrains.kotlin.jvm"
        const val PITEST_ENABLED_PROPERTY = "pitest.enabled"
        const val TARGET_CLASSES_PROPERTY = "pitestTargetClasses"
        const val DEFAULT_TARGET_CLASSES = "com.martorell.albert.meteomartocompose.*"
        const val MAX_THREADS = 4
    }
}

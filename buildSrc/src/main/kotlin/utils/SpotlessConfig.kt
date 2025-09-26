package utils

import com.diffplug.gradle.spotless.SpotlessExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType

fun Project.spotlessConfig() {
    val ktLintVersion = libs.versions.spotless.ktlint.get()
    extensions.getByType<SpotlessExtension>().apply {
        kotlin {
            ktlint(ktLintVersion)
                .editorConfigOverride(
                    mapOf(
                        "disabled_rules" to "filename",
                        "ij_kotlin_allow_trailing_comma_on_call_site" to "true",
                        "ij_kotlin_allow_trailing_comma" to "true",
                    ),
                )
            target("**/*.kt")
            targetExclude(*generatedFiles.toTypedArray())
        }
    }
}

package utils

import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType

fun Project.detektConfig() {
    extensions.getByType<DetektExtension>().apply {
        config.setFrom("$rootDir/detekt/config/detekt.yml")
    }
}

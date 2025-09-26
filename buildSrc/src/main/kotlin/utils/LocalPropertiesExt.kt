package utils

import org.gradle.api.Project
import java.util.Properties

fun Project.getLocalProperties(): Properties {
    val localProps = Properties()
    val propertyFile = rootProject.file("local.properties")
    if (propertyFile.exists()) {
        localProps.load(propertyFile.inputStream())
    }
    return localProps
}
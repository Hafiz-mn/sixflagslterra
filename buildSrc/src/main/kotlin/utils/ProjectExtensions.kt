package utils

import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.Project
import org.gradle.kotlin.dsl.the

// Workaround for using gradle version catalogues in pre-compiled scripts
val Project.libs
    get() = the<LibrariesForLibs>()

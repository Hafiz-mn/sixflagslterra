import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import utils.getLocalProperties

buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath(libs.serialization)
        classpath(libs.build.konfig)
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
        maven {
            setUrl("https://cardinalcommerceprod.jfrog.io/artifactory/android")
            credentials {
                username = "braintree_team_sdk"
                password = "AKCp8jQcoDy2hxSWhDAUQKXLDPDx6NYRkqrgFLRc3qDrayg6rrCbJpsKKyMwaykVL8FWusJpp"
            }
        }
        maven { setUrl("https://jitpack.io") }
        maven {
            setUrl("https://mobilesdk.quantummetric.com/artifactory/qm-android-local")
            credentials {
                username = "sixflags"
                password = "eFcP0sL5GFUu8FItYXJV"
            }
        }
    }
}

subprojects {
    tasks.withType<KotlinCompile>().all {
        kotlinOptions {
            jvmTarget = JavaVersion.VERSION_17.toString()
            freeCompilerArgs = freeCompilerArgs + listOf(
                "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
                "-opt-in=kotlin.Experimental",
            )
        }
    }
}

val localProps = getLocalProperties()

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}

tasks.register("generateLocalizations") {
    val rootPath = file(".").absolutePath
    val pythonPath = localProps["python.path"] ?: "python"
    exec {
        executable = "sh"
        args = listOf("-c", "$pythonPath $rootPath/kmp/build-tools/scripts/twine.py")
    }
}.apply {
    task("preBuild").dependsOn(this)
}

tasks.register("installGitHooks") {
    val gitHooksDir = File(rootDir, ".git/hooks")
    val preCommitFile = File(gitHooksDir, "pre-commit")
    val preCommitScript = File(rootDir, "/kmp/build-tools/scripts/pre-commit.sh")

    preCommitScript.copyTo(preCommitFile, true)
    preCommitFile.setExecutable(true)
}.apply {
    tasks.getByPath("clean").dependsOn(":installGitHooks")
}

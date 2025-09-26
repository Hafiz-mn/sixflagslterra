import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import utils.getLocalProperties

plugins {
    `kmm-core-module-config`
    id("kotlinx-serialization")
    id("com.codingfeline.buildkonfig")
}

android {
    namespace = "com.sixflags.kmp.core.api"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":kmp:core"))
            api(libs.ktor.client.core)
            api(libs.ktor.json)
            api(libs.multiplatform.settings.test)
            implementation(libs.ktor.content.negotiation)
            implementation(libs.ktor.client.logging)
        }

        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(libs.quantum.metric.android)
        }
    }
}

val localProps = getLocalProperties()

buildkonfig {
    packageName = "com.sixflags.kmp.core.api"
    objectName = "SixFlagsBuildConfig"

    defaultConfigs {
        buildConfigField(
            type = STRING,
            name = "CONCEPT_3D_BASE_URL",
            value =
                System.getenv("CONCEPT_3D_BASE_URL")
                    ?: localProps["CONCEPT_3D_BASE_URL"] as String,
        )

        buildConfigField(
            type = STRING,
            name = "CONCEPT_3D_API_KEY",
            value =
                System.getenv("CONCEPT_3D_API_KEY")
                    ?: localProps["CONCEPT_3D_API_KEY"] as String,
        )
    }
}

import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import utils.getLocalProperties

plugins {
    `kmm-feature-module-config`
    id("kotlinx-serialization")
    id("com.codingfeline.buildkonfig")
}

android {
    namespace = "com.sixflags.kmp.map"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.multiplatform.settings)
        }
    }
}

val localProps = getLocalProperties()

buildkonfig {
    packageName = "com.sixflags.kmp.map"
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

import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import utils.getLocalProperties

plugins {
    `kmm-core-module-config`
    id("kotlinx-serialization")
    id("com.codingfeline.buildkonfig")
}

android {
    namespace = "com.sixflags.kmp.core"

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kermit.logs)
            implementation(libs.multiplatform.settings)
            implementation(libs.korlibs.klock)
        }

        androidMain.dependencies {
            implementation(libs.androidx.appcompat)
            implementation(libs.android.gms.playServices)
            implementation(libs.ktor.client.okhttp)
        }
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar)
}

val localProps = getLocalProperties()

buildkonfig {
    packageName = "com.sixflags.kmp.core"
    objectName = "SixFlagsBuildConfig"

    defaultConfigs {
        buildConfigField(
            type = STRING,
            name = "BUILD_CONFIGURATION",
            value = getEnvironmentVar("BUILD_CONFIGURATION"),
        )

        buildConfigField(
            type = STRING,
            name = "BASE_URL_QA",
            value = getEnvironmentVar("BASE_URL_QA"),
        )
        buildConfigField(
            type = STRING,
            name = "BASE_URL_PROD",
            value = getEnvironmentVar("BASE_URL_PROD"),
        )

        // Platform specific properties
        buildConfigField(type = STRING, name = "CLIENT_ID_QA", value = "")
        buildConfigField(type = STRING, name = "CLIENT_SECRET_QA", value = "")
        buildConfigField(type = STRING, name = "CLIENT_ID_PROD", value = "")
        buildConfigField(type = STRING, name = "CLIENT_SECRET_PROD", value = "")

        targetConfigs {
            create("android") {
                buildConfigField(
                    type = STRING,
                    name = "CLIENT_ID_QA",
                    value = getEnvironmentVar("CLIENT_ID_QA_ANDROID"),
                )
                buildConfigField(
                    type = STRING,
                    name = "CLIENT_SECRET_QA",
                    value = getEnvironmentVar("CLIENT_SECRET_QA_ANDROID"),
                )
                buildConfigField(
                    type = STRING,
                    name = "CLIENT_ID_PROD",
                    value = getEnvironmentVar("CLIENT_ID_PROD_ANDROID"),
                )
                buildConfigField(
                    type = STRING,
                    name = "CLIENT_SECRET_PROD",
                    value = getEnvironmentVar("CLIENT_SECRET_PROD_ANDROID"),
                )
            }
            create("ios") {
                buildConfigField(
                    type = STRING,
                    name = "CLIENT_ID_QA",
                    value = getEnvironmentVar("CLIENT_ID_QA_IOS"),
                )
                buildConfigField(
                    type = STRING,
                    name = "CLIENT_SECRET_QA",
                    value = getEnvironmentVar("CLIENT_SECRET_QA_IOS"),
                )
                buildConfigField(
                    type = STRING,
                    name = "CLIENT_ID_PROD",
                    value = getEnvironmentVar("CLIENT_ID_PROD_IOS"),
                )
                buildConfigField(
                    type = STRING,
                    name = "CLIENT_SECRET_PROD",
                    value = getEnvironmentVar("CLIENT_SECRET_PROD_IOS"),
                )
            }
        }
    }
}

fun getEnvironmentVar(key: String) = System.getenv(key) ?: localProps[key] as String

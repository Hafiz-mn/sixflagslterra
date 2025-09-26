import utils.libs
import utils.getLocalProperties

plugins {
    `android-app-config`
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
}

val localProps = getLocalProperties()

android {
    namespace = "com.sixflags.android"

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        getByName("snapshot"){
            matchingFallbacks.addAll(listOf("release"))
        }
        getByName("production"){
            matchingFallbacks.addAll(listOf("release"))
        }
    }

    defaultConfig {
        val appCenterSecret = System.getenv("APPCENTER_SECRET_ANDROID")
            ?: localProps["APPCENTER_SECRET_ANDROID"]
        val qmSubscriptionName = System.getenv("QUANTUMMETRIC_SUBSCRIPTION") ?: localProps["QUANTUMMETRIC_SUBSCRIPTION"]
        val qmUid = System.getenv("QUANTUMMETRIC_UID") ?: localProps["QUANTUMMETRIC_UID"]
        buildConfigField("String", "APPCENTER_SECRET", "\"${appCenterSecret as String}\"")
        buildConfigField("String", "QUANTUMMETRIC_SUBSCRIPTION", "\"${qmSubscriptionName as String}\"")
        buildConfigField("String", "QUANTUMMETRIC_UID", "\"${qmUid as String}\"")
    }
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar", "quantum*.aar"))))

    implementation(project(":kmp:shared"))
    implementation(project(":android:core-ui"))
    implementation(project(":android:features:landing"))
    implementation(project(":android:features:home"))
    implementation(project(":android:features:passes"))
    implementation(project(":android:features:map"))
    implementation(project(":android:features:dining"))
    implementation(project(":android:features:retail"))
    implementation(project(":android:features:ride"))
    implementation(project(":android:features:event"))
    implementation(project(":android:features:show"))
    implementation(project(":android:features:gaming"))

    implementation(libs.androidx.splashScreen)
    implementation(libs.androidx.activity)

    implementation(libs.compose.navigation)

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.koin.android)
    implementation(libs.koin.compose)

    implementation(libs.braintree.dropin)
    implementation(libs.quantum.metric.android)
}

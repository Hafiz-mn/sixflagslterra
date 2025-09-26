import utils.libs

plugins {
    `android-module-config`
}

android {
    namespace = "com.sixflags.android.dining"
}

dependencies {
    implementation(project(":kmp:shared"))
    implementation(project(":android:core-ui"))

    implementation(libs.koin.core)
    implementation(libs.koin.compose)
    implementation(libs.compose.navigation)
    implementation(libs.accompanist.permissions)

    implementation(libs.braintree.dropin)
    implementation(libs.braintree.googlePay)
    implementation(libs.google.review)
    implementation(libs.google.review.ktx)
}

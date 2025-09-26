import utils.libs

plugins {
    `android-module-config`
}

android {
    namespace = "com.sixflags.android.passes"
}

dependencies {
    implementation(project(":kmp:shared"))
    implementation(project(":android:core-ui"))

    implementation(libs.koin.core)
    implementation(libs.koin.compose)
    implementation(libs.compose.navigation)
    implementation(libs.accompanist.permissions)

    // Androidx Camera
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.video)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.camera.ext)
    // ML Kit for barcode analyzing on camera frames
    implementation(libs.google.mlkit.barcodeScanning)
    implementation(libs.google.zxing.core)

    api(libs.play.services.pay)
}

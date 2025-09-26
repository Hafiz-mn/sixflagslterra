package android

data class AndroidBuildConfiguration(
    val buildType: AndroidBuildType,
    val isMinifyEnabled: Boolean,
    val isShrinkResources: Boolean,
    val isDebuggable: Boolean,
    val applicationIdSuffix: String?,
    val signingConfigName: String,
    val proguardFiles: Array<String>,
)

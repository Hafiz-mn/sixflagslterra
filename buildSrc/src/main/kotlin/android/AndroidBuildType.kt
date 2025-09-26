package android

enum class AndroidBuildType(val keyName: String) {
    DEBUG("debug"),
    SNAPSHOT("snapshot"),
    RELEASE("release"),
    PRODUCTION("production"),
}

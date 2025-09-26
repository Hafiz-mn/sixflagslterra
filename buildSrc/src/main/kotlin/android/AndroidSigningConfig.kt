package android

data class AndroidSigningConfig(
    val name: String,
    val storeFilePath: String,
    val storePass: String,
    val keyAlias: String,
    val keyPass: String,
)

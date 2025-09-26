package com.sixflags.kmp.core.environment.model

import com.sixflags.kmp.core.environment.model.ApiEnvironment.PROD
import com.sixflags.kmp.core.environment.model.ApiEnvironment.QA

enum class Build(val key: String, val defaultEnv: ApiEnvironment) {
    DEBUG("Debug", QA),
    SNAPSHOT("Snapshot", QA),
    RELEASE("Release", PROD),
    PRODUCTION("Production", PROD),
}

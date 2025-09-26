package com.sixflags.kmp.core.di

import org.koin.core.parameter.ParametersHolder

inline fun <reified T> ParametersHolder.getArgs(): T {
    return values.first { it is T } as T
}

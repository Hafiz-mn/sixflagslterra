package com.sixflags.kmp.core.utils

import com.sixflags.kmp.core.domain.RepositoryError

interface ErrorHandler {
    fun getErrorMessage(error: RepositoryError): String
    fun getErrorMessage(throwable: Throwable): String
}

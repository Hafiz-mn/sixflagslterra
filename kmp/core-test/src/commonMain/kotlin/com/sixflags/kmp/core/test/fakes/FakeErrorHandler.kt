package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.utils.ErrorHandler

internal class FakeErrorHandler : ErrorHandler {

    override fun getErrorMessage(error: RepositoryError): String {
        return error.cause::class.simpleName.toString()
    }

    override fun getErrorMessage(throwable: Throwable): String {
        return throwable::class.simpleName.toString()
    }
}

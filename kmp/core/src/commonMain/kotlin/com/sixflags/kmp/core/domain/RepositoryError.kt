package com.sixflags.kmp.core.domain

/**
 * [RepositoryError]'s are made for the presentation layer by Repositories and they hide away
 * the obscure complexities of network errors, server errors and unexpected api errors.
 */
sealed class RepositoryError(val cause: Throwable, val message: String? = null) {

    /**
     * The operation has failed due to internet connectivity issues
     */
    class Network(cause: Throwable) : RepositoryError(cause, null)

    /**
     * The server got the request, but responded with an error
     *
     * @param message the error message received from the server.
     * @param responseCode the response code received from the server.
     */
    class Server(
        cause: Throwable,
        message: String? = null,
        val responseCode: Int? = null,
    ) : RepositoryError(cause, message)

    /**
     * Unexpected / Unrecognised failures.
     */
    class Generic(cause: Throwable, message: String? = null) : RepositoryError(cause, message)

    // Required for ext function written in `core-api` module. Do not remove.
    companion object
}

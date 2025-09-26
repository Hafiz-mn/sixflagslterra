package com.sixflags.kmp.auth.fakes

import com.sixflags.kmp.auth.domain.auth.AuthRepository
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.test.FakeRepository

internal class FakeAuthRepository(
    override val isError: Boolean,
) : AuthRepository, FakeRepository {

    override suspend fun authenticate(): RepositoryResult<Unit> = repositoryResult {}

    override suspend fun signOut() = Unit
}

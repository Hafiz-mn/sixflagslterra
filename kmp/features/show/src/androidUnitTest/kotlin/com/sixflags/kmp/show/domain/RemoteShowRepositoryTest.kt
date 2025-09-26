package com.sixflags.kmp.show.domain

import com.sixflags.kmp.core.domain.show.ShowRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.show.data.api.ShowApi
import com.sixflags.kmp.show.fakes.FakeShowApi
import io.kotest.inspectors.shouldForAll
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.comparables.shouldBeEqualComparingTo
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import org.junit.Test
import org.koin.test.get

internal class RemoteShowRepositoryTest : BaseTest<ShowRepository>() {

    override lateinit var underTest: ShowRepository

    @Test
    fun `given api success when get all shows is invoked then all shows are returned`() =
        startTest {
            // Given
            val apiFake = FakeShowApi(isError = false)
            createRepository(showApi = apiFake)

            // When
            val repositoryResult = underTest.getShowsByStartTime(parkId = 0)

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.size.shouldBeEqualComparingTo(FakeShowApi.fakeShows.size)
            }
        }

    @Test
    fun `given api fails when get all shows is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeShowApi(isError = true)
        createRepository(showApi = apiFake)

        // When
        val repositoryResult = underTest.getShowsByStartTime(parkId = 0)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds when get featured shows is invoked then shows are returned`() =
        startTest {
            // Given
            val apiFake = FakeShowApi(isError = false)
            createRepository(showApi = apiFake)

            // When
            val repositoryResult = underTest.getFeaturedShows(parkId = 0, maxLimit = Int.MAX_VALUE)

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.shouldForAll { it.isFeatured.shouldBeTrue() }
            }
        }

    @Test
    fun `given api fails when get featured shows is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeShowApi(isError = true)
        createRepository(showApi = apiFake)

        // When
        val repositoryResult = underTest.getFeaturedShows(parkId = 0, maxLimit = Int.MAX_VALUE)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds when get show by ID is invoked then show is returned`() = startTest {
        // Given
        val apiFake = FakeShowApi(isError = false)
        createRepository(showApi = apiFake)

        // When
        val repositoryResult = underTest.getShowById(0)

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api fails when get show by ID is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeShowApi(isError = true)
        createRepository(showApi = apiFake)

        // When
        val repositoryResult = underTest.getShowById(0)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    private fun createRepository(
        dispatcherProvider: DispatcherProvider = get(),
        showApi: ShowApi,
        mapper: ShowRepositoryMapper = ShowRepositoryMapper(),
    ) {
        underTest = RemoteShowRepository(
            dispatcherProvider = dispatcherProvider,
            showApi = showApi,
            mapper = mapper,
        )
    }
}

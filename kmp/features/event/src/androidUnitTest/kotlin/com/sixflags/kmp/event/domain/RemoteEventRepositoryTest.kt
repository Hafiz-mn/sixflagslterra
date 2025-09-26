package com.sixflags.kmp.event.domain

import com.sixflags.kmp.core.domain.event.EventRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeDateTimeProvider
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.event.data.api.EventApi
import com.sixflags.kmp.event.fakes.FakeEventApi
import io.kotest.inspectors.shouldForAll
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.comparables.shouldBeEqualComparingTo
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import org.junit.Test
import org.koin.test.get

internal class RemoteEventRepositoryTest : BaseTest<EventRepository>() {

    override lateinit var underTest: EventRepository

    @Test
    fun `given api success when get all events is invoked then all events are returned`() =
        startTest {
            // Given
            val apiFake = FakeEventApi(isError = false)
            createRepository(eventApi = apiFake)

            // When
            val repositoryResult = underTest.getEvents(parkId = 0)

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.size.shouldBeEqualComparingTo(FakeEventApi.fakeEvents.size)
            }
        }

    @Test
    fun `given api fails when get all events is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeEventApi(isError = true)
        createRepository(eventApi = apiFake)

        // When
        val repositoryResult = underTest.getEvents(parkId = 0)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds when get featured events is invoked then events are returned`() =
        startTest {
            // Given
            val apiFake = FakeEventApi(isError = false)
            createRepository(eventApi = apiFake)

            // When
            val repositoryResult = underTest.getFeaturedEvents(parkId = 0, maxLimit = Int.MAX_VALUE)

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.shouldForAll { it.isFeatured.shouldBeTrue() }
            }
        }

    @Test
    fun `given api fails when get featured events is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeEventApi(isError = true)
        createRepository(eventApi = apiFake)

        // When
        val repositoryResult = underTest.getFeaturedEvents(parkId = 0, maxLimit = Int.MAX_VALUE)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds when get event by ID is invoked then event is returned`() = startTest {
        // Given
        val apiFake = FakeEventApi(isError = false)
        createRepository(eventApi = apiFake)

        // When
        val repositoryResult = underTest.getEventById(0)

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api fails when get event by ID is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeEventApi(isError = true)
        createRepository(eventApi = apiFake)

        // When
        val repositoryResult = underTest.getEventById(0)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    private fun createRepository(
        dispatcherProvider: DispatcherProvider = get(),
        eventApi: EventApi,
        mapper: EventRepositoryMapper = EventRepositoryMapper(
            dateTimeProvider = FakeDateTimeProvider(),
        ),
    ) {
        underTest = RemoteEventRepository(
            dispatcherProvider = dispatcherProvider,
            eventApi = eventApi,
            mapper = mapper,
        )
    }
}

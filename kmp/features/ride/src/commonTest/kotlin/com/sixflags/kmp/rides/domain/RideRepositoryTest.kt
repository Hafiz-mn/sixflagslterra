package com.sixflags.kmp.rides.domain

import com.sixflags.kmp.core.api.data.api.ride.RideApi
import com.sixflags.kmp.core.domain.ride.RideRepository
import com.sixflags.kmp.core.domain.ride.model.RideStatus.CLOSED
import com.sixflags.kmp.core.domain.ride.model.RideStatus.OPEN
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.ride.domain.RemoteRideRepository
import com.sixflags.kmp.ride.domain.RideRepositoryMapper
import com.sixflags.kmp.rides.domain.fakes.FakeRideApi
import com.sixflags.kmp.rides.domain.fakes.FakeRideApi.Companion.FRIGHT_FEST_RIDE_ID
import com.sixflags.kmp.rides.domain.fakes.FakeRideApi.Companion.HOLIDAY_IN_PARK_RIDE_ID
import io.kotest.inspectors.shouldForAll
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.comparables.shouldBeEqualComparingTo
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.koin.test.get
import kotlin.test.Test

@Suppress("ktlint:standard:max-line-length")
@OptIn(ExperimentalCoroutinesApi::class)
class RideRepositoryTest : BaseTest<RideRepository>() {

    override lateinit var underTest: RideRepository

    @Test
    fun `given api success when get all rides is invoked then all rides are returned`() =
        startTest {
            // Given
            val apiFake = FakeRideApi(isError = false)
            createRepository(rideApi = apiFake)

            // When
            val repositoryResult = underTest.getRides(parkId = 0)

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.size.shouldBeEqualComparingTo(FakeRideApi.fakeRides.size)
            }
        }

    @Test
    fun `given api success when get all rides is invoked then all rides are returned after being sorted`() =
        startTest {
            // Given
            val apiFake = FakeRideApi(isError = false)
            createRepository(rideApi = apiFake)

            // When
            val repositoryResult = underTest.getRides(parkId = 0)

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.size.shouldBeEqualComparingTo(FakeRideApi.fakeRides.size)
                result!!.first().status shouldBe OPEN
                result!![1].id shouldBe 2
                result!![1].status shouldBe CLOSED
            }
        }

    @Test
    fun `given api success when get all rides with seasonal rides filtered is invoked then filtered rides are returned`() =
        startTest {
            // Given
            val apiFake = FakeRideApi(isError = false)
            createRepository(rideApi = apiFake)

            // When
            val repositoryResult = underTest.getRides(parkId = 0, filterSeasonalRides = true)

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()

                result!!.map { it.id } shouldNotContain FRIGHT_FEST_RIDE_ID
                result!!.map { it.id } shouldNotContain HOLIDAY_IN_PARK_RIDE_ID
            }
        }

    @Test
    fun `given api fails when get all rides is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeRideApi(isError = true)
        createRepository(rideApi = apiFake)

        // When
        val repositoryResult = underTest.getRides(parkId = 0)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds when get featured rides is invoked then parks are returned`() =
        startTest {
            // Given
            val apiFake = FakeRideApi(isError = false)
            createRepository(rideApi = apiFake)

            // When
            val repositoryResult = underTest.getFeaturedRides(parkId = 0, maxLimit = Int.MAX_VALUE)

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.shouldForAll { it.isFeatured.shouldBeTrue() }
            }
        }

    @Test
    fun `given api fails when get featured rides is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeRideApi(isError = true)
        createRepository(rideApi = apiFake)

        // When
        val repositoryResult = underTest.getFeaturedRides(parkId = 0, maxLimit = Int.MAX_VALUE)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds when get ride by ID is invoked then ride is returned`() = startTest {
        // Given
        val apiFake = FakeRideApi(isError = false)
        val fakePark = FakeRideApi.fakeRides.first()
        createRepository(rideApi = apiFake)

        // When
        val repositoryResult = underTest.getRideById(fakePark.id)

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
            result!!.id shouldBe fakePark.id
        }
    }

    @Test
    fun `given api fails when get ride by ID is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeRideApi(isError = true)
        val fakePark = FakeRideApi.fakeRides.first()
        createRepository(rideApi = apiFake)

        // When
        val repositoryResult = underTest.getRideById(fakePark.id)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    private fun createRepository(
        dispatcherProvider: DispatcherProvider = get(),
        mapper: RideRepositoryMapper = RideRepositoryMapper(),
        rideApi: RideApi,
    ) {
        underTest = RemoteRideRepository(
            dispatcherProvider = dispatcherProvider,
            mapper = mapper,
            rideApi = rideApi,
        )
    }
}

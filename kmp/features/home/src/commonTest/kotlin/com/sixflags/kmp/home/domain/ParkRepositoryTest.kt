package com.sixflags.kmp.home.domain

import com.sixflags.kmp.core.api.data.api.park.ParkApi
import com.sixflags.kmp.core.db.ParkDbModel
import com.sixflags.kmp.core.db.ParkHoursAdapter
import com.sixflags.kmp.core.db.PromotionBannerAdapter
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.db.bagItemAdapter
import com.sixflags.kmp.core.db.dao.ParksDao
import com.sixflags.kmp.core.db.folioAdapter
import com.sixflags.kmp.core.db.folioRedeemableAdapter
import com.sixflags.kmp.core.db.gamingReservationAdapter
import com.sixflags.kmp.core.db.orderItemAdapter
import com.sixflags.kmp.core.domain.cache.ParkListCache
import com.sixflags.kmp.core.domain.park.OfflineFirstParkRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.ParkRepositoryMapper
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.TestingConstants.RADIUS_50_MILES
import com.sixflags.kmp.core.test.fakes.FakeAnalyticsBridge
import com.sixflags.kmp.core.test.testDbConnection
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.home.domain.fakes.FakeParkApi
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.comparables.shouldBeEqualComparingTo
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import org.koin.test.get
import org.koin.test.inject
import kotlin.test.Test

@Suppress("ktlint:standard:max-line-length")
@OptIn(ExperimentalCoroutinesApi::class)
class ParkRepositoryTest : BaseTest<ParkRepository>() {

    override lateinit var underTest: ParkRepository

    private val hoursAdapter = ParkHoursAdapter(
        json = Json,
    )
    private val promotionBannerAdapter = PromotionBannerAdapter(
        json = Json,
    )
    private val testDb = SixFlagsDb(
        testDbConnection(),
        bagItemAdapter,
        folioAdapter,
        folioRedeemableAdapter,
        orderItemAdapter,
        gamingReservationAdapter,
        ParkDbModel.Adapter(
            hoursAdapter = hoursAdapter,
            promotionBannerAdapter = promotionBannerAdapter,
        ),
    )
    private val parksDao = ParksDao(testDb, dispatcherProvider)
    private val dateTimeProvider: DateTimeProvider by inject()

    @Test
    fun `given api success when get all parks is invoked then all parks are returned`() =
        startTest {
            // Given
            val apiFake = FakeParkApi(isError = false)
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            createRepository(
                parkApi = apiFake,
                locationHandler = fakeLocationHandler,
                scope = backgroundScope,
            )

            // When
            val repositoryResult = underTest.observeParks().first()

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.size.shouldBeEqualComparingTo(FakeParkApi.fakeParks.parks.size)
            }
        }

    @Test
    fun `given parks are cached when get all parks is invoked then all parks are returned`() =
        startTest {
            // Given
            val apiFake = FakeParkApi(isError = false)
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            createRepository(
                parkApi = apiFake,
                locationHandler = fakeLocationHandler,
                scope = backgroundScope,
            )

            // When
            underTest.observeParks().first()
            val secondResult = underTest.observeParks().first()

            // Then
            with(secondResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.size.shouldBeEqualComparingTo(FakeParkApi.fakeParks.parks.size)
            }
        }

    @Test
    fun `given location is enabled and api succeeds when parks by location is invoked then parks are returned`() =
        startTest {
            // Given
            val apiFake = FakeParkApi(isError = false)
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            createRepository(
                parkApi = apiFake,
                locationHandler = fakeLocationHandler,
                scope = backgroundScope,
            )

            // When
            val repositoryResult = underTest.observeParksByLocation(maxLimit = 1).first()

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.size shouldBe 1
            }
        }

    @Test
    fun `given location is disabled and api succeeds when parks by location is invoked then parks are returned`() =
        startTest {
            // Given
            val apiFake = FakeParkApi(isError = false)
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = false,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            createRepository(
                parkApi = apiFake,
                locationHandler = fakeLocationHandler,
                scope = backgroundScope,
            )

            // When
            val repositoryResult = underTest.observeParksByLocation(maxLimit = 1).first()

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.size shouldBe 1
            }
        }

    @Test
    fun `given location is enabled and api fails when parks by location is invoked then parks are returned`() =
        startTest {
            // Given
            val apiFake = FakeParkApi(isError = true)
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            createRepository(
                parkApi = apiFake,
                locationHandler = fakeLocationHandler,
                scope = backgroundScope,
            )

            // When
            val repositoryResult = underTest.observeParksByLocation(maxLimit = 1).first()

            // Then
            with(repositoryResult) {
                result.shouldBeNull()
                error.shouldNotBeNull()
            }
        }

    @Test
    fun `given location is enabled and api succeeds and user is not close to any parks when parks by location is invoked then no parks are returned`() =
        startTest {
            // Given
            val apiFake = FakeParkApi(isError = false)
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            createRepository(
                parkApi = apiFake,
                locationHandler = fakeLocationHandler,
                scope = backgroundScope,
            )

            // When
            val repositoryResult =
                underTest.observeParksByLocation(maxLimit = 1, radius = RADIUS_50_MILES).first()

            // Then
            with(repositoryResult) {
                result.shouldBeEmpty()
                error.shouldBeNull()
            }
        }

    @Test
    fun `given api fails when get all parks is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeParkApi(isError = true)
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )
        createRepository(
            parkApi = apiFake,
            locationHandler = fakeLocationHandler,
            scope = backgroundScope,
        )

        // When
        val repositoryResult = underTest.observeParks().first()

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds when get featured parks is invoked then parks are returned`() =
        startTest {
            // Given
            val apiFake = FakeParkApi(isError = false)
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            createRepository(
                parkApi = apiFake,
                locationHandler = fakeLocationHandler,
                scope = backgroundScope,
            )

            // When
            val repositoryResult = underTest.getFeaturedParks()

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.count() shouldBe 3
            }
        }

    @Test
    fun `given api fails when get featured parks is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeParkApi(isError = true)
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )
        createRepository(
            parkApi = apiFake,
            locationHandler = fakeLocationHandler,
            scope = backgroundScope,
        )

        // When
        val repositoryResult = underTest.getFeaturedParks()

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds when get park by ID is invoked then park is returned`() = startTest {
        // Given
        val apiFake = FakeParkApi(isError = false)
        val fakePark = FakeParkApi.fakeParks.parks.first()
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )
        createRepository(
            parkApi = apiFake,
            locationHandler = fakeLocationHandler,
            scope = backgroundScope,
        )

        // When
        val repositoryResult = underTest.getParkById(fakePark.id)

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
            result!!.id shouldBe fakePark.id
        }
    }

    @Test
    fun `given api fails when get park by ID is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeParkApi(isError = true)
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )
        createRepository(
            parkApi = apiFake,
            locationHandler = fakeLocationHandler,
            scope = backgroundScope,
        )

        // When
        val repositoryResult = underTest.getFeaturedParks()

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds when get park by IDs is invoked then parks are returned`() = startTest {
        // Given
        val apiFake = FakeParkApi(isError = false)
        val fakeParks = FakeParkApi.fakeParks.parks
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )
        createRepository(
            parkApi = apiFake,
            locationHandler = fakeLocationHandler,
            scope = backgroundScope,
        )

        // When
        val repositoryResult = underTest.getParksByIds(fakeParks.map { it.id })

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
            result!!.count() shouldBe fakeParks.count()
        }
    }

    @Test
    fun `given api fails when get park by IDs is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeParkApi(isError = true)
        val fakeParks = FakeParkApi.fakeParks.parks
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )
        createRepository(
            parkApi = apiFake,
            locationHandler = fakeLocationHandler,
            scope = backgroundScope,
        )

        // When
        val repositoryResult = underTest.getParksByIds(fakeParks.map { it.id })

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    private fun createRepository(
        dispatcherProvider: DispatcherProvider = get(),
        mapper: ParkRepositoryMapper = ParkRepositoryMapper(dateTimeProvider),
        parkApi: ParkApi,
        locationHandler: LocationHandler,
        scope: CoroutineScope,
    ) {
        underTest = OfflineFirstParkRepository(
            dispatcherProvider = dispatcherProvider,
            mapper = mapper,
            parkApi = parkApi,
            locationHandler = locationHandler,
            memoryCache = ParkListCache(dateTimeProvider),
            parksDao = parksDao,
            scope = scope,
            analyticsBridge = FakeAnalyticsBridge(),
        )
    }
}

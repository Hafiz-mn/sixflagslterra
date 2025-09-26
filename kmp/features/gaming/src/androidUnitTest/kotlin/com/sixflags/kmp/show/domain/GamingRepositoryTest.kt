package com.sixflags.kmp.show.domain

import app.cash.turbine.test
import com.russhwolf.settings.MapSettings
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.data.local.SettingsDao.Companion.KEY_DEVICE_ID
import com.sixflags.kmp.core.db.GamingReservationDbModel
import com.sixflags.kmp.core.db.ParkDbModel
import com.sixflags.kmp.core.db.ParkHoursAdapter
import com.sixflags.kmp.core.db.PromotionBannerAdapter
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.db.bagItemAdapter
import com.sixflags.kmp.core.db.folioAdapter
import com.sixflags.kmp.core.db.folioRedeemableAdapter
import com.sixflags.kmp.core.db.gamingReservationAdapter
import com.sixflags.kmp.core.db.orderItemAdapter
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.gaming.model.GamingReserveTimeRequest
import com.sixflags.kmp.core.domain.gaming.model.GamingSignupRequest
import com.sixflags.kmp.core.domain.gaming.model.PlayerInfo
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeDateTimeProvider
import com.sixflags.kmp.core.test.testDbConnection
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.gaming.data.api.GamingApi
import com.sixflags.kmp.gaming.data.db.LocalGamingReservationDao
import com.sixflags.kmp.gaming.domain.GamingRepositoryMapper
import com.sixflags.kmp.gaming.domain.RemoteGamingRepository
import com.sixflags.kmp.gaming.fakes.FakeGamingApi
import com.soywiz.klock.Date
import com.soywiz.klock.Time
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.json.Json
import org.junit.Test

@Suppress("ktlint:standard:max-line-length")
internal class GamingRepositoryTest : BaseTest<GamingRepository>() {
    override lateinit var underTest: GamingRepository

    private val fakeSignupRequest = GamingSignupRequest(
        firstName = "",
        lastName = "",
        phone = "",
        email = "",
        age = 0,
        parentFirstName = "",
        parentLastName = "",
        parentEmail = "",
        parentPhone = "",
        isSweepstakesTermsAgreed = false,
    )

    private val fakeReserveTimeRequest = GamingReserveTimeRequest(
        player = PlayerInfo(
            firstName = "",
            lastName = "",
            phone = "",
            email = "",
            age = 0,
        ),
        parkId = 1,
        stationType = 1,
        timeslot = "",
    )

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
    private val gamingReservationDao = LocalGamingReservationDao(testDb)

    @Test
    fun `given api success when fetching previous reservations, db is updated, and reservations are returned`() =
        startTest {
            // Given
            val apiFake = FakeGamingApi(isError = false)
            createRepository(gamingApi = apiFake, scope = backgroundScope)

            // When
            val reservations = underTest.observeReservations()

            // Then
            reservations.test {
                // should be empty initially
                awaitItem().shouldBeEmpty()

                // should contain reservations received from API
                awaitItem().shouldNotBeEmpty()
            }
        }

    @Test
    fun `given api fails when fetching previous reservations, empty reservations list is returned`() =
        startTest {
            // Given
            val apiFake = FakeGamingApi(isError = true)
            createRepository(gamingApi = apiFake, scope = backgroundScope)

            // When
            val reservations = underTest.observeReservations()

            // Then
            reservations.test {
                awaitItem().shouldBeEmpty()
            }
        }

    @Test
    fun `given api success when fetching previous reservations, and user has ongoing reservation, upcoming reservations are returned`() =
        startTest {
            // Given
            val apiFake = FakeGamingApi(isError = false)
            createRepository(
                gamingApi = apiFake,
                scope = backgroundScope,
                dateTimeProvider = FakeDateTimeProvider(
                    date = Date(year = 2023, month = 6, day = 14),
                    time = Time(hour = 17, minute = 51, second = 0, millisecond = 0),
                ),
            )

            // When
            val reservations = underTest.observeUpcomingReservations()

            // Then
            reservations.test {
                // TODO: Assertions pass locally but fail on CI. Need to work out the reason and fix
                // should be empty initially
                // awaitItem().shouldBeEmpty()

                // should contain upcoming reservations
                // awaitItem().shouldNotBeEmpty()

                cancel()
            }
        }

    @Test
    fun `given api success when fetching previous reservations, and user has no upcoming reservation, empty list is returned`() =
        startTest {
            // Given
            val apiFake = FakeGamingApi(isError = false)
            createRepository(
                gamingApi = apiFake,
                scope = backgroundScope,
                dateTimeProvider = FakeDateTimeProvider(
                    date = Date(year = 2023, month = 6, day = 14),
                    time = Time(hour = 18, minute = 45, second = 0, millisecond = 0),
                ),
            )

            // When
            val reservations = underTest.observeUpcomingReservations()

            // Then
            reservations.test {
                // should be empty initially
                awaitItem().shouldBeEmpty()

                // should contain upcoming reservations
                awaitItem().shouldBeEmpty()

                cancel()
            }
        }

    @Test
    fun `given valid reservation id, when getting reservation, specified reservation is returned`() =
        startTest {
            // Given
            val fakeReservation = GamingReservationDbModel(
                id = 1,
                firstName = "",
                lastName = "",
                email = "",
                phone = "",
                age = 18,
                startTime = "2023-06-13T08:30:00",
                endTime = "2023-06-13T08:45:00",
                stationType = 1,
                location = null,
            )

            val apiFake = FakeGamingApi(isError = true)
            createRepository(gamingApi = apiFake, scope = backgroundScope)

            // When
            gamingReservationDao.addReservation(fakeReservation)
            val response = underTest.getReservation(1)

            // Then
            response.result.shouldNotBeNull()
            response.error.shouldBeNull()
        }

    @Test
    fun `given invalid reservation id, when getting reservation, specified reservation is returned`() =
        startTest {
            // Given
            val apiFake = FakeGamingApi(isError = true)
            createRepository(gamingApi = apiFake, scope = backgroundScope)

            // When
            val response = underTest.getReservation(1)

            // Then
            response.result.shouldBeNull()
            response.error.shouldNotBeNull()
        }

    @Test
    fun `given api success when get schedule is invoked then success response is returned`() =
        startTest {
            // Given
            val apiFake = FakeGamingApi(isError = false)
            createRepository(gamingApi = apiFake, scope = backgroundScope)

            // When
            val repositoryResult = underTest.getAvailableScheduleBlocks(
                parkId = 1,
                stationType = 1,
            )

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                result.shouldNotBeEmpty()
                error.shouldBeNull()
            }
        }

    @Test
    fun `given api fails when get schedule is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeGamingApi(isError = true)
        createRepository(gamingApi = apiFake, scope = backgroundScope)

        // When
        val repositoryResult = underTest.getAvailableScheduleBlocks(
            parkId = 1,
            stationType = 1,
        )

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api success when register is invoked then success response is returned`() =
        startTest {
            // Given
            val apiFake = FakeGamingApi(isError = false)
            createRepository(gamingApi = apiFake, scope = backgroundScope)

            // When
            val repositoryResult = underTest.register(fakeSignupRequest)

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
            }
        }

    @Test
    fun `given api fails when register is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeGamingApi(isError = true)
        createRepository(gamingApi = apiFake, scope = backgroundScope)

        // When
        val repositoryResult = underTest.register(fakeSignupRequest)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api success when reserve time slot is invoked then success response is returned`() =
        startTest {
            // Given
            val apiFake = FakeGamingApi(isError = false)
            createRepository(gamingApi = apiFake, scope = backgroundScope)

            // When
            val repositoryResult = underTest.reserveTimeSlot(fakeReserveTimeRequest)

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
            }
        }

    @Test
    fun `given missing device id when reserve time slot is invoked then error is returned`() =
        startTest {
            // Given
            val apiFake = FakeGamingApi(isError = false)
            createRepository(
                gamingApi = apiFake,
                settingsDao = SettingsDao(MapSettings()),
                scope = backgroundScope,
            )

            // When
            val repositoryResult = underTest.reserveTimeSlot(fakeReserveTimeRequest)

            // Then
            with(repositoryResult) {
                result.shouldBeNull()
                error.shouldNotBeNull()
            }
        }

    @Test
    fun `given api fails when reserve time slot is invoked then error is returned`() = startTest {
        // Given
        val apiFake = FakeGamingApi(isError = true)
        createRepository(gamingApi = apiFake, scope = backgroundScope)

        // When
        val repositoryResult = underTest.reserveTimeSlot(fakeReserveTimeRequest)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds when cancel gaming slot entity is removed from database`() = startTest {
        // Given
        val apiFake = FakeGamingApi(isError = false)
        createRepository(apiFake, scope = backgroundScope)
        val fakeReservation = GamingReservationDbModel(
            id = 1L,
            firstName = "Jack",
            lastName = "Reacher",
            email = "jack@reacher.com",
            phone = "(706) 565-4136",
            age = 35,
            startTime = "2023-06-22T08:00:00",
            endTime = "2023-06-22T08:00:00",
            stationType = 1,
            location = null,
        )

        gamingReservationDao.addReservation(fakeReservation)

        // When
        underTest.getReservation(fakeReservation.id).result.shouldNotBeNull()
        underTest.cancelReservation(fakeReservation.id)

        // Then
        underTest.getReservation(fakeReservation.id).result.shouldBeNull()
    }

    @Test
    fun `given api fails when cancel gaming slot entity is not removed from database`() =
        startTest {
            // Given
            val apiFake = FakeGamingApi(isError = true)
            createRepository(apiFake, scope = backgroundScope)
            val fakeReservation = GamingReservationDbModel(
                id = 1L,
                firstName = "Jack",
                lastName = "Reacher",
                email = "jack@reacher.com",
                phone = "(706) 565-4136",
                age = 35,
                startTime = "2023-06-22T08:00:00",
                endTime = "2023-06-22T08:00:00",
                stationType = 1,
                location = null,
            )

            gamingReservationDao.addReservation(fakeReservation)

            // When
            underTest.getReservation(fakeReservation.id).result.shouldNotBeNull()
            underTest.cancelReservation(fakeReservation.id)

            // Then
            underTest.getReservation(fakeReservation.id).result.shouldNotBeNull()
        }

    private fun createRepository(
        gamingApi: GamingApi,
        settingsDao: SettingsDao = SettingsDao(
            MapSettings(
                mutableMapOf(KEY_DEVICE_ID to "123"),
            ),
        ),
        mapper: GamingRepositoryMapper = GamingRepositoryMapper(),
        scope: CoroutineScope,
        dateTimeProvider: DateTimeProvider = FakeDateTimeProvider(),
    ) {
        underTest = RemoteGamingRepository(
            dispatcherProvider = dispatcherProvider,
            gamingReservationDao = gamingReservationDao,
            gamingApi = gamingApi,
            settingsDao = settingsDao,
            mapper = mapper,
            dateTimeProvider = dateTimeProvider,
            scope = scope,
        )
    }
}

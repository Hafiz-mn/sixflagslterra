package com.sixflags.kmp.show.presentation.schedule

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeDateTimeProvider
import com.sixflags.kmp.core.test.fakes.FakeGamingRepository
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.gaming.presentation.GamingUiMapper
import com.sixflags.kmp.gaming.presentation.schedule.TimeSlotSelectionViewModel
import com.sixflags.kmp.gaming.presentation.schedule.TimeSlotSelectionViewModel.Args
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotSelectionAction.BookSelectedTimeSlot
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotSelectionAction.Retry
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotSelectionAction.UpdateSelectedTimeSlot
import com.soywiz.klock.Date
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeTypeOf
import io.ktor.http.HttpStatusCode
import org.junit.Test
import org.koin.test.get

@Suppress("ktlint:standard:max-line-length")
class TimeSlotSelectionViewModelTest : BaseTest<TimeSlotSelectionViewModel>() {

    override lateinit var underTest: TimeSlotSelectionViewModel

    private val fakeArgs = Args(
        firstName = "",
        lastName = "",
        age = 13,
        email = "",
        phone = "",
        stationType = 1,
    )

    @Test
    fun `on init, state is updated with available time slots`() = startTest {
        // Given
        val parkRepository = FakeParkRepository(
            isError = false,
            locationHandler = FakeLocationHandler(),
        ).apply { setSelectedPark(1) }
        val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

        // When
        createViewModel(
            parkRepository = parkRepository,
            gamingRepository = gamingRepository,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage shouldBe null

                timeSlots.shouldNotBeEmpty()
            }
        }
    }

    @Test
    fun `on init, if there is an error, state is updated with the error`() = startTest {
        // Given
        val parkRepository = FakeParkRepository(
            isError = false,
            locationHandler = FakeLocationHandler(),
        ).apply { setSelectedPark(1) }
        val gamingRepository = FakeGamingRepository(isError = true, isEmpty = false)

        // When
        createViewModel(
            parkRepository = parkRepository,
            gamingRepository = gamingRepository,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage.shouldNotBeNull()

                timeSlots.shouldBeEmpty()
            }
        }
    }

    @Test
    fun `on retry after error, state is updated with available time slots`() = startTest {
        // Given
        val parkRepository = FakeParkRepository(
            isError = false,
            locationHandler = FakeLocationHandler(),
        ).apply { setSelectedPark(1) }
        val gamingRepository = FakeGamingRepository(isError = true, isEmpty = false)

        // When
        createViewModel(
            parkRepository = parkRepository,
            gamingRepository = gamingRepository,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage.shouldNotBeNull()

                timeSlots.shouldBeEmpty()
            }

            gamingRepository.isError = false
            underTest.onViewAction(Retry)

            with(awaitItem()) {
                inProgress shouldBe true
                errorMessage shouldBe null

                timeSlots.shouldBeEmpty()
            }

            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage shouldBe null

                timeSlots.shouldNotBeEmpty()
            }
        }
    }

    @Test
    fun `on update selected time slot, state is updated with the correct time slot selected`() = startTest {
        // Given
        val parkRepository = FakeParkRepository(
            isError = false,
            locationHandler = FakeLocationHandler(),
        ).apply { setSelectedPark(1) }
        val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

        // When
        createViewModel(
            parkRepository = parkRepository,
            gamingRepository = gamingRepository,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage shouldBe null

                timeSlots.shouldNotBeEmpty()

                selectedTimeSlot.shouldBeNull()
            }

            underTest.onViewAction(UpdateSelectedTimeSlot(1))

            with(awaitItem()) {
                selectedTimeSlot.shouldNotBeNull()
            }
        }
    }

    @Test
    fun `on book selected time slot, when booking successful, user taken to next screen`() = startTest {
        // Given
        val parkRepository = FakeParkRepository(
            isError = false,
            locationHandler = FakeLocationHandler(),
        ).apply { setSelectedPark(1) }
        val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

        // When
        createViewModel(
            parkRepository = parkRepository,
            gamingRepository = gamingRepository,
        )

        // Then
        underTest.state.test {
            skipItems(2)

            underTest.onViewAction(UpdateSelectedTimeSlot(1))

            with(awaitItem()) {
                bookingInProgress shouldBe false
                bookingId shouldBe null
                dialogState shouldBe DialogState.None
            }

            underTest.onViewAction(BookSelectedTimeSlot)

            with(awaitItem()) {
                bookingInProgress shouldBe true
                bookingId shouldBe null
                dialogState shouldBe DialogState.None
            }
            with(awaitItem()) {
                bookingInProgress shouldBe false
                bookingId shouldNotBe null
                dialogState shouldBe DialogState.None
            }
        }
    }

    @Test
    fun `on book selected time slot, when booking failed, error dialog is displayed`() = startTest {
        // Given
        val parkRepository = FakeParkRepository(
            isError = false,
            locationHandler = FakeLocationHandler(),
        ).apply { setSelectedPark(1) }
        val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

        // When
        createViewModel(
            parkRepository = parkRepository,
            gamingRepository = gamingRepository,
        )

        // Then
        underTest.state.test {
            skipItems(2)

            underTest.onViewAction(UpdateSelectedTimeSlot(1))

            with(awaitItem()) {
                bookingInProgress shouldBe false
                bookingId shouldBe null
                dialogState shouldBe DialogState.None
            }

            gamingRepository.isError = true
            underTest.onViewAction(BookSelectedTimeSlot)

            with(awaitItem()) {
                bookingInProgress shouldBe true
                bookingId shouldBe null
                dialogState shouldBe DialogState.None
            }
            with(awaitItem()) {
                bookingInProgress shouldBe false
                bookingId shouldBe null
                dialogState.shouldBeTypeOf<DialogState.MessageWithActions>()
                selectedTimeSlot.shouldNotBeNull()
            }
        }
    }

    @Test
    fun `on book selected time slot, when slot no longer available, error dialog is displayed and selected slot cleared`() = startTest {
        // Given
        val parkRepository = FakeParkRepository(
            isError = false,
            locationHandler = FakeLocationHandler(),
        ).apply { setSelectedPark(1) }
        val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

        // When
        createViewModel(
            parkRepository = parkRepository,
            gamingRepository = gamingRepository,
        )

        // Then
        underTest.state.test {
            skipItems(2)

            underTest.onViewAction(UpdateSelectedTimeSlot(1))

            with(awaitItem()) {
                bookingInProgress shouldBe false
                bookingId shouldBe null
                dialogState shouldBe DialogState.None
            }

            gamingRepository.isError = true
            gamingRepository.errorResponse = RepositoryError.Server(
                cause = IllegalStateException(),
                responseCode = HttpStatusCode.NotAcceptable.value,
            )
            underTest.onViewAction(BookSelectedTimeSlot)

            with(awaitItem()) {
                bookingInProgress shouldBe true
                bookingId shouldBe null
                dialogState shouldBe DialogState.None
            }
            with(awaitItem()) {
                bookingInProgress shouldBe false
                bookingId shouldBe null
                dialogState.shouldBeTypeOf<DialogState.MessageWithActions>()
                selectedTimeSlot.shouldBeNull()
            }
        }
    }

    private fun createViewModel(
        args: Args = fakeArgs,
        parkRepository: ParkRepository,
        gamingRepository: GamingRepository,
        uiMapper: GamingUiMapper = GamingUiMapper(
            stringResolver = get(),
            dateTimeProvider = FakeDateTimeProvider(
                date = Date(year = 2023, month = 1, day = 1),
            ),
            localeProvider = get(),
        ),
        stringResolver: StringResolver = get(),
        errorHandler: ErrorHandler = get(),
    ) {
        underTest = TimeSlotSelectionViewModel(
            args = args,
            uiMapper = uiMapper,
            parkRepository = parkRepository,
            gamingRepository = gamingRepository,
            stringResolver = stringResolver,
            errorHandler = errorHandler,
        )
    }
}

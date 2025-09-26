package com.sixflags.kmp.passes.presentation.gaming

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeGamingRepository
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState.AlertWithAction
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState.None
import com.sixflags.kmp.core.ui.presentation.gaming.GamingReservationUiMapper
import com.sixflags.kmp.passes.presentation.gaming.model.GamingPassDetailAction.CancelPass
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.string.shouldNotBeEmpty
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.Test
import org.koin.test.get

internal class GamingPassDetailViewModelTest : BaseTest<GamingPassDetailViewModel>() {

    override lateinit var underTest: GamingPassDetailViewModel

    @Test
    fun `given repository success and reservation has location data, when screen loads data is displayed`() =
        startTest {
            val fakeRepo = FakeGamingRepository(isError = false, isEmpty = false)
            val fakeReservation =
                FakeGamingRepository.fakeGamingReservations.first { it.location != null }
            createViewModel(id = fakeReservation.id, gamingRepository = fakeRepo)

            underTest.state.test {
                awaitItem().inProgress.shouldBeTrue()
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    passHolderName.shouldNotBeEmpty()
                    reservationInfo.count() shouldBe 3
                    error.shouldBeInstanceOf<None>()
                }
            }
        }

    @Test
    fun `given repository success and reservation does not have location data when screen loads data is displayed`() =
        startTest {
            val fakeRepo = FakeGamingRepository(isError = false, isEmpty = false)
            val fakeReservation =
                FakeGamingRepository.fakeGamingReservations.first { it.location == null }
            createViewModel(id = fakeReservation.id, gamingRepository = fakeRepo)

            underTest.state.test {
                awaitItem().inProgress.shouldBeTrue()
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    passHolderName.shouldNotBeEmpty()
                    reservationInfo.count() shouldBe 2
                    error.shouldBeInstanceOf<None>()
                }
            }
        }

    @Test
    fun `given repository fail when screen loads error is displayed`() = startTest {
        val fakeRepo = FakeGamingRepository(isError = true, isEmpty = false)
        createViewModel(id = 1, gamingRepository = fakeRepo)

        underTest.state.test {
            awaitItem().inProgress.shouldBeTrue()
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                error.shouldBeInstanceOf<AlertWithAction>()
            }
        }
    }

    @Test
    fun `given initial load fails when retry and success then content is displayed`() = startTest {
        val fakeRepo = FakeGamingRepository(isError = true, isEmpty = false)
        createViewModel(id = 1, gamingRepository = fakeRepo)

        // Given
        underTest.state.test {
            awaitItem().inProgress.shouldBeTrue()
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                error.shouldBeInstanceOf<AlertWithAction>()
                passHolderName.shouldBeEmpty()
                reservationInfo.shouldBeEmpty()

                // When
                fakeRepo.isError = false
                (error as AlertWithAction).action()
            }

            // Then
            awaitItem().inProgress.shouldBeTrue()
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                error.shouldBeInstanceOf<None>()
                passHolderName.shouldNotBeEmpty()
                reservationInfo.count() shouldBe 3
            }
        }
    }

    @Test
    fun `given screen is loaded when CancelPass action screen navigates back`() = startTest {
        val fakeRepo = FakeGamingRepository(isError = false, isEmpty = false)
        createViewModel(id = 1, gamingRepository = fakeRepo)

        // Given
        underTest.state.test {
            awaitItem() // Loading state
            awaitItem() // Content state

            // When
            underTest.onViewAction(CancelPass)
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                shouldNavigateBack.shouldBeFalse()
            }
            // Then
            awaitItem().shouldNavigateBack.shouldBeTrue()
        }
    }

    @Test
    fun `Given CancelPass action fails, when retry is success, then screen navigates back`() =
        startTest {
            val fakeRepo = FakeGamingRepository(isError = false, isEmpty = false)
            createViewModel(id = 1, gamingRepository = fakeRepo)

            // Given
            underTest.state.test {
                awaitItem() // Loading state
                awaitItem() // Content state

                // Given
                fakeRepo.isError = true
                underTest.onViewAction(CancelPass)

                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    shouldNavigateBack.shouldBeFalse()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    error.shouldBeInstanceOf<AlertWithAction>()
                    shouldNavigateBack.shouldBeFalse()

                    // When
                    fakeRepo.isError = false
                    (error as AlertWithAction).action()
                }
                // Then
                awaitItem().inProgress.shouldBeTrue()
                awaitItem().shouldNavigateBack.shouldBeTrue()
            }
        }

    private fun createViewModel(
        id: Long,
        gamingRepository: GamingRepository,
    ) {
        underTest = GamingPassDetailViewModel(
            args = GamingPassDetailViewModel.Args(id),
            gamingRepository = gamingRepository,
            errorHandler = get(),
            uiMapper = GamingReservationUiMapper(get(), get()),
        )
    }
}

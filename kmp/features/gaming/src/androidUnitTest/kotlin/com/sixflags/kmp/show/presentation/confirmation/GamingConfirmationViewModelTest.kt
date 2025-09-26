package com.sixflags.kmp.show.presentation.confirmation

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeGamingRepository
import com.sixflags.kmp.core.test.fakes.FakeGamingReservationHandler
import com.sixflags.kmp.core.ui.presentation.gaming.GamingReservationUiMapper
import com.sixflags.kmp.gaming.presentation.confirmation.GamingConfirmationViewModel
import com.sixflags.kmp.gaming.presentation.confirmation.model.GamingConfirmationAction.SelectGamingReservation
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.Test
import org.koin.test.get

class GamingConfirmationViewModelTest : BaseTest<GamingConfirmationViewModel>() {

    private val fakeHandler = FakeGamingReservationHandler()
    override lateinit var underTest: GamingConfirmationViewModel

    @Test
    fun `given repository success, when screen loads, then reservation data is display`() =
        startTest {
            // Given
            val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

            // When
            gamingRepository.getReservation(1)
            createViewModel(gamingRepository = gamingRepository)

            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    reservationInfo.count() shouldBe 3
                }
            }
        }

    @Test
    fun `when select gaming confirmation, reservation is scrolled to in passes screen`() =
        startTest {
            // Given
            val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
            val expectedReservationId = 1L
            // When
            gamingRepository.getReservation(expectedReservationId)
            createViewModel(gamingRepository = gamingRepository)

            fakeHandler.selectedReservationId.test selectedReservation@{
                awaitItem().shouldBeNull()

                underTest.state.test state@{
                    this@state.awaitItem()
                    this@state.awaitItem()
                    underTest.onViewAction(SelectGamingReservation)
                    this@state.expectNoEvents()

                    this@selectedReservation.awaitItem() shouldBe expectedReservationId
                }
            }
        }

    private fun createViewModel(
        gamingRepository: GamingRepository,
    ) {
        underTest = GamingConfirmationViewModel(
            args = GamingConfirmationViewModel.Args(id = 1),
            uiMapper = GamingReservationUiMapper(
                stringResolver = get(),
                localeProvider = get(),
            ),
            gamingRepository = gamingRepository,
            gamingReservationHandler = fakeHandler,
        )
    }
}

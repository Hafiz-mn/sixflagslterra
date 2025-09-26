package com.sixflags.kmp.passes.presentation.success

import app.cash.turbine.test
import com.sixflags.kmp.core.model.Event
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeEventBus
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.ui.model.RootDestination
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.success.model.LookUpSuccessAction.ContinueToPark
import com.sixflags.kmp.passes.presentation.success.model.SuccessFlowType
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import org.junit.Test
import org.koin.test.get

internal class LookUpSuccessViewModelTest : BaseTest<LookUpSuccessViewModel>() {

    override lateinit var underTest: LookUpSuccessViewModel

    private val fakeEvents = MutableSharedFlow<Event>()
    private val eventBusFake = FakeEventBus(fakeEvents)

    @Test
    fun `on init, state is updated with title and subtitle for single pass flow`() = startTest {
        createViewModel()

        underTest.state.test {
            with(awaitItem()) {
                titleText.shouldBe("2023 Gold Pass")
                subtitleText shouldNotBe ""
            }
        }
    }

    @Test
    fun `on init, state is updated with title and subtitle for multi pass flow`() = startTest {
        createViewModel(
            args = LookUpSuccessViewModel.Args(
                successTitle = "5 Passes",
                flowType = SuccessFlowType.MULTI_PASS,
                homeParkId = 1,
            ),
        )

        underTest.state.test {
            with(awaitItem()) {
                titleText.shouldBe("5 Passes")
                subtitleText shouldNotBe ""
            }
        }
    }

    @Test
    fun `given user clicks continue to park, navigate to park home`() =
        startTest {
            createViewModel()

            eventBusFake.getEvents().test events@{
                underTest.state.test {
                    awaitItem() // init state

                    // When
                    underTest.onViewAction(ContinueToPark)
                }
                with(this@events.awaitItem()) {
                    shouldBeInstanceOf<RootDestinationChange>()
                    destination.shouldBeInstanceOf<RootDestination.ParkHome>()
                }
            }
        }

    private fun createViewModel(
        args: LookUpSuccessViewModel.Args = LookUpSuccessViewModel.Args(
            successTitle = "2023 Gold Pass",
            flowType = SuccessFlowType.SINGLE_PASS,
            homeParkId = 1,
        ),
        stringResolver: StringResolver = get(),
    ) {
        underTest = LookUpSuccessViewModel(
            args,
            eventBusFake,
            stringResolver,
            FakeParkRepository(isError = false, locationHandler = FakeLocationHandler()),
        )
    }
}

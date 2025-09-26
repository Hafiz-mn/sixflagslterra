package com.sixflags.kmp.passes.presentation.scan

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.model.Event
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeEventBus
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.model.PassUpdated
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.BarcodeDetected
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.ConfirmPass
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.ConfirmUpdatePass
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.ContinueToPark
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.RestartScan
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.SetBarcode
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.SetName
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.ToggleBarcodeScanner
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassDialogState.AddPassFail
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassDialogState.AddPassSuccess
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassDialogState.Hidden
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassDialogState.NameInput
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.test.get
import kotlin.test.Test

internal class ScanPassViewModelTest : BaseTest<ScanPassViewModel>() {

    private val fakeEvents = MutableSharedFlow<Event>()
    private val eventBusFake = FakeEventBus(fakeEvents)
    override lateinit var underTest: ScanPassViewModel

    @Test
    fun `Given barcode is valid, when user scans barcode then name input is displayed`() =
        startTest {
            // Given
            val fakeBarcodeId = "12345678901234567890"
            val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
            createViewModel(fakeRepo)

            underTest.state.test {
                awaitItem().scanPassDialogState shouldBe Hidden
                // When
                underTest.onViewAction(BarcodeDetected(fakeBarcodeId))
                // Then
                awaitItem().scanPassDialogState.shouldBeInstanceOf<NameInput>()
            }
        }

    @Test
    fun `Given barcode is invalid, when user scans barcode then error message is displayed`() =
        startTest {
            // Given
            val fakeBarcodeId = "12345678"
            val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
            createViewModel(fakeRepo)

            underTest.state.test {
                awaitItem().scanPassDialogState shouldBe Hidden
                // When
                underTest.onViewAction(BarcodeDetected(fakeBarcodeId))
                // Then
                awaitItem().scanPassDialogState.shouldBeInstanceOf<AddPassFail>()
            }
        }

    @Test
    fun `when user clicks to enter barcode manually, input box is displayed`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        createViewModel(fakeRepo)

        underTest.state.test {
            awaitItem().shouldDisplayBarcodeInput.shouldBeFalse()
            // When
            underTest.onViewAction(ToggleBarcodeScanner)
            // Then
            awaitItem().shouldDisplayBarcodeInput.shouldBeTrue()
            // When
            underTest.onViewAction(ToggleBarcodeScanner)
            // Then
            awaitItem().shouldDisplayBarcodeInput.shouldBeFalse()
        }
    }

    @Test
    fun `Given manual entry, when user types barcode, only numbers are accepted`() = startTest {
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        createViewModel(fakeRepo)

        underTest.state.test {
            awaitItem() // init state
            underTest.onViewAction(ToggleBarcodeScanner)
            awaitItem() // Input state

            // When
            underTest.onViewAction(SetBarcode("a"))
            // Then
            expectNoEvents()
            // When
            underTest.onViewAction(SetBarcode("123"))
            // Then
            awaitItem().barcodeInput shouldBe "123"
            // When
            underTest.onViewAction(SetBarcode("%"))
            // Then
            expectNoEvents()
        }
    }

    @Test
    fun `Given manual entry, when user types barcode, cta is enabled after minimum length`() =
        startTest {
            val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
            createViewModel(fakeRepo)

            underTest.state.test {
                awaitItem() // init state
                underTest.onViewAction(ToggleBarcodeScanner)
                awaitItem() // Input state

                // When
                underTest.onViewAction(SetBarcode("123"))
                // Then
                awaitItem().enableContinueCta.shouldBeFalse()
                // When
                underTest.onViewAction(SetBarcode("1234567890123456789"))
                // Then
                awaitItem().enableContinueCta.shouldBeFalse()
                // When
                underTest.onViewAction(SetBarcode("12345678901234567890"))
                // Then
                awaitItem().enableContinueCta.shouldBeTrue()
            }
        }

    @Test
    fun `Given barcode is valid, when user types name, input is updated`() = startTest {
        val fakeBarcodeId = "01234567890123456789"
        val fakeName = "Legolas"
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        createViewModel(fakeRepo)

        underTest.state.test {
            awaitItem() // init state

            underTest.onViewAction(BarcodeDetected(fakeBarcodeId))
            with(awaitItem()) {
                (scanPassDialogState as NameInput).name.shouldBeEmpty()
            }

            underTest.onViewAction(SetName(fakeName))
            with(awaitItem()) {
                (scanPassDialogState as NameInput).name shouldBe fakeName
            }
        }
    }

    @Test
    fun `given repository returns an error, when user adds ticket, error is displayed`() =
        startTest {
            val fakeBarcodeId = "01234567890123456789"
            val fakeName = "Legolas"
            val fakeRepo = FakePassRepository(
                isError = true,
                isEmpty = false,
            )
            createViewModel(fakeRepo)

            underTest.state.test {
                awaitItem() // init state

                underTest.onViewAction(BarcodeDetected(fakeBarcodeId))
                awaitItem() // Barcode state

                underTest.onViewAction(SetName(fakeName))
                awaitItem() // Name input state

                // When
                underTest.onViewAction(ConfirmPass)
                with(awaitItem()) {
                    (scanPassDialogState as NameInput).inProgress.shouldBeTrue()
                }
                with(awaitItem()) {
                    scanPassDialogState.shouldBeInstanceOf<AddPassFail>()
                }
                expectNoEvents()
            }
        }

    @Test
    fun `given repository succeeds, when user adds ticket, confirmation is displayed`() =
        startTest {
            val fakeBarcodeId = "01234567890123456789"
            val fakeName = "Legolas"
            val fakeRepo = FakePassRepository(
                isError = false,
                isEmpty = false,
            )
            createViewModel(fakeRepo)

            underTest.state.test {
                awaitItem() // init state

                underTest.onViewAction(BarcodeDetected(fakeBarcodeId))
                awaitItem() // Barcode state

                underTest.onViewAction(SetName(fakeName))
                awaitItem() // Name input state

                // When
                underTest.onViewAction(ConfirmPass)
                with(awaitItem()) {
                    (scanPassDialogState as NameInput).inProgress.shouldBeTrue()
                }
                with(awaitItem()) {
                    scanPassDialogState.shouldBeInstanceOf<AddPassSuccess>()
                }
                expectNoEvents()
            }
        }

    @Test
    fun `given ticket has been added, when user clicks add another, state is reset`() =
        startTest {
            val fakeBarcodeId = "01234567890123456789"
            val fakeName = "Legolas"
            val fakeRepo = FakePassRepository(
                isError = false,
                isEmpty = false,
            )
            createViewModel(fakeRepo)

            underTest.state.test {
                awaitItem() // init state
                underTest.onViewAction(BarcodeDetected(fakeBarcodeId))
                awaitItem() // Barcode state
                underTest.onViewAction(SetName(fakeName))
                awaitItem() // Name input state
                underTest.onViewAction(ConfirmPass)
                awaitItem() // Progress state
                awaitItem() // Success State

                // When
                underTest.onViewAction(RestartScan)
                with(awaitItem()) {
                    scanPassDialogState.shouldBeInstanceOf<Hidden>()
                    barcodeInput.shouldBeEmpty()
                    shouldDisplayBarcodeInput.shouldBeFalse()
                }
            }
        }

    @Test
    fun `given ticket has been added, when user clicks continue to park, navigate to park home`() =
        startTest {
            val fakeBarcodeId = "01234567890123456789"
            val fakeName = "Legolas"
            val fakeRepo = FakePassRepository(
                isError = false,
                isEmpty = false,
            )
            createViewModel(fakeRepo)
            eventBusFake.getEvents().test events@{
                underTest.state.test {
                    awaitItem() // init state
                    underTest.onViewAction(BarcodeDetected(fakeBarcodeId))
                    awaitItem() // Barcode state
                    underTest.onViewAction(SetName(fakeName))
                    awaitItem() // Name input state
                    underTest.onViewAction(ConfirmPass)
                    awaitItem() // Progress state
                    awaitItem() // Success State

                    // When
                    underTest.onViewAction(ContinueToPark)
                }
                with(this@events.awaitItem()) {
                    shouldBeInstanceOf<RootDestinationChange>()
                    destination.shouldBeInstanceOf<ParkHome>()
                }
            }
        }

    @Test
    fun `given ticket length is too short, when user clicks submit, no state changes`() =
        startTest {
            val fakeBarcodeId = "0123456789012345678"
            val fakeRepo = FakePassRepository(
                isError = false,
                isEmpty = false,
            )
            createViewModel(fakeRepo)
            underTest.state.test {
                awaitItem().enableContinueCta.shouldBeFalse()
                underTest.onViewAction(SetBarcode(fakeBarcodeId))
                awaitItem().enableContinueCta.shouldBeFalse()
                underTest.onViewAction(BarcodeDetected(fakeBarcodeId))
                expectNoEvents()
            }
        }

    @Test
    fun `given pass has been updated, when scanned dialog is displayed`() = startTest {
        val fakeRepo = FakePassRepository(
            isError = false,
            isEmpty = false,
            isUpdatePassFlow = true,
        )
        createViewModel(fakeRepo)

        underTest.state.test state@{
            awaitItem().shouldDisplayUpdatePassDialog.shouldBeFalse() // init state

            underTest.onViewAction(BarcodeDetected("01234567890123456789"))
            awaitItem() // Barcode state

            underTest.onViewAction(SetName("name"))
            awaitItem() // Name input state

            fakeRepo.isError = true
            // When
            underTest.onViewAction(ConfirmPass)
            awaitItem() // loading state
            with(awaitItem()) {
                shouldDisplayUpdatePassDialog.shouldBeTrue()
                shouldNavigateBack.shouldBeFalse()
            }

            fakeRepo.isError = false

            eventBusFake.getEvents().test events@{
                underTest.onViewAction(ConfirmUpdatePass)
                this@state.awaitItem().shouldNavigateBack.shouldBeTrue()
                this@events.awaitItem().shouldBeInstanceOf<PassUpdated>()
            }
        }
    }

    @Test
    fun `given pass has been updated, when user cancels dialog is dismissed`() = startTest {
        val fakeRepo = FakePassRepository(
            isError = false,
            isEmpty = false,
            isUpdatePassFlow = true,
        )
        createViewModel(fakeRepo)

        underTest.state.test state@{
            awaitItem().shouldDisplayUpdatePassDialog.shouldBeFalse() // init state

            underTest.onViewAction(BarcodeDetected("01234567890123456789"))
            awaitItem() // Barcode state

            underTest.onViewAction(SetName("name"))
            awaitItem() // Name input state

            fakeRepo.isError = true
            // When
            underTest.onViewAction(ConfirmPass)
            awaitItem() // loading state
            with(awaitItem()) {
                shouldDisplayUpdatePassDialog.shouldBeTrue()
                shouldNavigateBack.shouldBeFalse()
            }

            fakeRepo.isError = false

            eventBusFake.getEvents().test events@{
                underTest.onViewAction(ScanPassAction.CancelUpdatePass)
                with(this@state.awaitItem()) {
                    shouldDisplayUpdatePassDialog.shouldBeFalse()
                    shouldNavigateBack.shouldBeFalse()
                }
                this@events.expectNoEvents()
            }
        }
    }

    private fun createViewModel(
        passRepository: PassRepository,
        parkRepository: ParkRepository = FakeParkRepository(
            isError = false,
            locationHandler = FakeLocationHandler(),
        ),
        errorHandler: ErrorHandler = get(),
        stringResolver: StringResolver = get(),
    ) {
        underTest = ScanPassViewModel(
            passRepository = passRepository,
            errorHandler = errorHandler,
            stringResolver = stringResolver,
            eventBus = eventBusFake,
            parkRepository = parkRepository,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}

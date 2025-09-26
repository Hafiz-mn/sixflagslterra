package com.sixflags.kmp.passes.presentation.mypasses

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.model.Event
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeEventBus
import com.sixflags.kmp.core.test.fakes.FakeGamingRepository
import com.sixflags.kmp.core.test.fakes.FakeGamingReservationHandler
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.ui.model.FormInput
import com.sixflags.kmp.core.ui.model.PassUpdated
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.sessionManager.FakeQMSessionManager
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.PassesUiMapper
import com.sixflags.kmp.passes.presentation.mypasses.model.EditLicensePlateInputId
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction.AddToWallet
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction.FilterPasses
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction.Refresh
import com.sixflags.kmp.passes.presentation.mypasses.model.PassFilter.ALL
import com.sixflags.kmp.passes.presentation.mypasses.model.PassFilter.DAY
import com.sixflags.kmp.passes.presentation.mypasses.model.PassFilter.EVENT
import com.sixflags.kmp.passes.presentation.mypasses.model.PassFilter.SEASON
import io.kotest.inspectors.shouldForAll
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.should
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.string.shouldNotBeEmpty
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import org.junit.Test
import org.koin.test.get
import org.koin.test.inject

class MyPassesViewModelTest : BaseTest<MyPassesViewModel>() {

    private val fakeGamingReservationHandler = FakeGamingReservationHandler()
    private val fakeWalletService = FakeDeviceWalletService(isError = false)
    private val fakeEvents = MutableSharedFlow<Event>()
    private val fakeEventBus = FakeEventBus(fakeEvents)
    private val stringResolver: StringResolver by inject()
    private var args: MyPassesViewModel.Args = MyPassesViewModel.Args(
        folioId = "",
        inputId = null,
    )

    override lateinit var underTest: MyPassesViewModel

    @Test
    fun `given repository succeeds, when screen loads, passes are displayed`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        underTest.onViewAction(Refresh)
        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                error.shouldBeNull()
                passes.shouldBeEmpty()
                addOns.isEmpty()
                addOnsStoreUrl.isEmpty()
                inputLicensePlateSelected.shouldBeNull()
                detailsForm?.isEmpty()
            }
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                error.shouldBeNull()
                passes.shouldNotBeEmpty()
                addOns.shouldNotBeEmpty()
                filters.first { it.isSelected }.id shouldBe ALL
                addOnsStoreUrl.shouldNotBeEmpty()
                inputLicensePlateSelected.shouldBeNull()
                detailsForm?.isEmpty()
            }
            fakeEvents.emit(PassUpdated(folioId = FakePassRepository.fakeFolios.first().id))
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `given repository succeeds, when screen loads, passes are displayed with no speedy`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(4)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                error.shouldBeNull()
                passes.shouldBeEmpty()
                addOns.shouldBeEmpty()
                addOnsStoreUrl.shouldBeEmpty()
                inputLicensePlateSelected.shouldBeNull()
                detailsForm?.isEmpty()
            }
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                error.shouldBeNull()
                passes.shouldBeEmpty()
                addOns.shouldBeEmpty()
                filters.first { it.isSelected }.id shouldBe ALL
                addOnsStoreUrl.shouldNotBeEmpty()
                inputLicensePlateSelected.shouldBeNull()
                detailsForm?.isEmpty()
            }
            fakeEvents.emit(PassUpdated(folioId = FakePassRepository.fakeFolios.first().id))
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `given repository succeeds, when screen loads, passes are displayed with args`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)

        underTest.onViewAction(MyPassesAction.ValidateSpeedyLicensePlate("4645745745745"))

        args = MyPassesViewModel.Args(
            folioId = "4645745745745",
            inputId = EditLicensePlateInputId.LICENSE_PLATE_ONE,
        )
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                error.shouldBeNull()
                passes.shouldBeEmpty()
                addOns.shouldBeEmpty()
                addOnsStoreUrl.shouldBeEmpty()
                inputLicensePlateSelected.shouldBeNull()
                detailsForm.shouldBeEmpty()
            }
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                error.shouldBeNull()
                passes.shouldNotBeEmpty()
                addOns.shouldNotBeEmpty()
                filters.first { it.isSelected }.id shouldBe ALL
                addOnsStoreUrl.shouldNotBeEmpty()
                inputLicensePlateSelected.shouldBeNull()
                detailsForm.shouldBeEmpty()
            }
            fakeEvents.emit(PassUpdated(folioId = FakePassRepository.fakeFolios.first().id))
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `given repository succeeds, when screen loads, passes are displayed with not SFOT`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(6)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            awaitItem()
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                error.shouldBeNull()
                passes.shouldBeEmpty()
                addOns.shouldBeEmpty()
                addOnsStoreUrl.shouldNotBeNull()
                inputLicensePlateSelected.shouldBeNull()
                detailsForm.shouldBeEmpty()
            }
            fakeEvents.emit(PassUpdated(folioId = FakePassRepository.fakeFolios.first().id))
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `given repository succeeds, when screen loads, passes includes Speedy`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                error.shouldBeNull()
                passes.shouldBeEmpty()
                addOns.shouldBeEmpty()
                addOnsStoreUrl.shouldBeEmpty()
            }
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                error.shouldBeNull()
                passes.shouldNotBeEmpty()
                addOns.shouldNotBeEmpty()
                filters.first { it.isSelected }.id shouldBe ALL
                addOnsStoreUrl.shouldNotBeEmpty()
            }
        }
    }

    @Test
    fun `when filter is selected, passes are filtered`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        createViewModel(fakeRepo, parkRepository = parkRepo)
        underTest.state.test {
            awaitItem() // Loading state
            awaitItem().filters.first { it.isSelected }.id shouldBe ALL

            // When
            underTest.onViewAction(FilterPasses(SEASON))
            // Then
            awaitItem().filters.first { it.isSelected }.id shouldBe SEASON

            // When
            underTest.onViewAction(FilterPasses(EVENT))
            // Then
            awaitItem().filters.first { it.isSelected }.id shouldBe EVENT

            // When
            underTest.onViewAction(FilterPasses(DAY))
            // Then
            awaitItem().filters.first { it.isSelected }.id shouldBe DAY

            // When
            underTest.onViewAction(FilterPasses(ALL))
            // Then
            awaitItem().filters.first { it.isSelected }.id shouldBe ALL
        }
    }

    @Test
    fun `when filter is selected, passes are filtered work`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
        createViewModel(fakeRepo, parkRepository = parkRepo, gamingRepository = gamingRepository)
        underTest.state.test {
            awaitItem() // Loading state
            awaitItem().filters.first { it.isSelected }.id shouldBe ALL

            // When
            underTest.onViewAction(FilterPasses(SEASON))
            // Then
            awaitItem().filters.first { it.isSelected }.id shouldBe SEASON

            // When
            underTest.onViewAction(FilterPasses(EVENT))
            // Then
            awaitItem().filters.first { it.isSelected }.id shouldBe EVENT

            // When
            underTest.onViewAction(FilterPasses(DAY))
            // Then
            awaitItem().filters.first { it.isSelected }.id shouldBe DAY

            // When
            underTest.onViewAction(FilterPasses(ALL))
            // Then
            awaitItem().filters.first { it.isSelected }.id shouldBe ALL
        }
    }

    @Test
    fun `given passes information, select Speedy Edit flow`() = startTest {
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        fakeWalletService.isError = true
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            awaitItem() // loading state
            val passes = awaitItem().passes // content state
            underTest.onViewAction(MyPassesAction.OpenSpeedyDialog(passes.first().folioId, { }))
            with(awaitItem()) {
                speedyCarouselDialogState.shouldBeInstanceOf<DialogState.MessageWithActions>()
                (speedyCarouselDialogState as DialogState.MessageWithActions).secondaryAction.invoke()
            }
            underTest.onViewAction(MyPassesAction.UpdateLicensePlate(passes.first().folioId, "SAGDGA", "DGADGAds"))
            with(awaitItem()) {
                speedyCarouselDialogState.shouldBeInstanceOf<DialogState.None>()
            }
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `on Update License Plate, when form has validations errors`() = startTest {
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)

        fakeWalletService.isError = true
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)

        underTest.state.test {
            awaitItem().inProgress shouldBe true
            with(awaitItem()) {
                inProgress shouldBe false
                detailsForm?.shouldForAll { it.error.shouldNotBeNull() }
            }

            underTest.onViewAction(MyPassesAction.UpdateLicensePlate("1-1", "TEST-2", ""))

            with(awaitItem()) {
                inProgress shouldBe true
                inputLicensePlateSelected?.error.shouldBeNull()
                detailsForm?.shouldForAll {
                    if (it.validationEnabled) {
                        it.error.shouldNotBeEmpty()
                    } else {
                        it.error.shouldBeNull()
                    }
                }
            }
        }
    }

    @Test
    fun `given passes information, change license Plate text`() = startTest {
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        fakeWalletService.isError = true
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.onViewAction(MyPassesAction.ValidateSpeedyLicensePlate("34364"))
        underTest.onViewAction(
            MyPassesAction.OnLicensePlateTextChange(EditLicensePlateInputId.LICENSE_PLATE_ONE, "GDSGSGSD3"),
        )
        underTest.onViewAction(MyPassesAction.UpdateLicensePlate("1", "GDSGSGSD3", ""))

        underTest.state.test {
            with(awaitItem()) {
                detailsForm?.shouldForAll {
                    if (it.id == EditLicensePlateInputId.LICENSE_PLATE_ONE) {
                        it.error.shouldBeNull()
                        it.value.contains("GDSGSGSD3")
                    } else {
                        it.error.shouldNotBeNull()
                    }
                }
            }
        }
    }

    @Test
    fun `given passes information, update license plate error`() = startTest {
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        fakeWalletService.isError = true
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.onViewAction(MyPassesAction.UpdateLicensePlate("", null, ""))

        underTest.state.test {
            with(awaitItem()) {
                detailsForm?.isEmpty()
            }
        }
    }

    @Test
    fun `given repository returns no passes, when screen loads, empty state is displayed`() =
        startTest {
            // Given
            val fakeRepo = FakePassRepository(isError = false, isEmpty = true)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
            parkRepo.setSelectedPark(1)
            createViewModel(fakeRepo, parkRepository = parkRepo)
            underTest.state.test {
                awaitItem() // Loading state
                with(awaitItem()) {
                    passes.shouldBeEmpty()
                    addOns.shouldBeEmpty()
                }
            }
        }

    @Test
    fun `given no park is selected when screen loads all passes are displayed and no add ons are displayed`() =
        startTest {
            // Given
            val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
            createViewModel(fakeRepo, parkRepository = parkRepo)
            underTest.state.test {
                awaitItem() // Loading state
                with(awaitItem()) {
                    passes.shouldNotBeEmpty()
                    addOns.shouldBeEmpty()
                }
            }
        }

    @Test
    fun `given screen has loaded, when swipe refresh then content is updated`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            awaitItem() // loading state
            awaitItem() // content state
            underTest.onViewAction(Refresh)
            awaitItem().isRefreshing.shouldBeTrue()
            awaitItem().isRefreshing.shouldBeFalse()
        }
    }

    @Test
    fun `given screen has loaded, when swipe refresh then content is updated when park doesn't have Speedy`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(6)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            awaitItem() // loading state
            awaitItem() // content state
            underTest.onViewAction(Refresh)
            awaitItem().isRefreshing.shouldBeTrue()
            awaitItem().addOns.none { it.type == AddOnTypeUiModel.SPEEDY_PASS }
        }
    }

    @Test
    fun `given screen has loaded, when add to wallet, then wallet data is emitted`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            awaitItem() // loading state
            val passes = awaitItem().passes // content state
            underTest.onViewAction(AddToWallet(passes.first().folioId))
            awaitItem().deviceWalletItem.shouldNotBeNull()
            awaitItem().deviceWalletItem.shouldBeNull()
        }
    }

    @Test
    fun `given screen has loaded and device wallet service fails, when add to wallet, then error is displayed`() =
        startTest {
            // Given
            val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
            parkRepo.setSelectedPark(1)
            fakeWalletService.isError = true
            // When
            createViewModel(fakeRepo, parkRepository = parkRepo)
            // Then
            underTest.state.test {
                awaitItem() // loading state
                val passes = awaitItem().passes // content state
                underTest.onViewAction(AddToWallet(passes.first().folioId))
                with(awaitItem()) {
                    deviceWalletItem.shouldBeNull()
                    error.shouldNotBeNull()
                }
                cancelAndConsumeRemainingEvents()
            }
        }

    @Test
    fun `given screen has loaded, update license plates is emitted`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            awaitItem() // loading state
            val passes = awaitItem().passes // content state
            underTest.onViewAction(MyPassesAction.UpdateLicensePlate(passes.first().folioId, "TEST2", "TEST4"))
            awaitItem().dialogState.shouldNotBeNull()
        }
    }

    @Test
    fun `given screen has loaded, update license plates is emitted dialog`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            awaitItem() // loading state
            val passes = awaitItem().passes // content state
            underTest.onViewAction(MyPassesAction.UpdateLicensePlate(passes.first().folioId, "TEST2", "TEST4"))
            awaitItem()
            with(awaitItem()) {
                dialogState.shouldBeInstanceOf<DialogState.MessageWithActions>()
                (dialogState as DialogState.MessageWithActions).secondaryAction.invoke()
            }
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `given screen has loaded, update license plates is emitted with invalid license plate`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)

        // Then
        underTest.state.test {
            awaitItem() // loading state
            underTest.onViewAction(
                MyPassesAction.UpdateLicensePlateFormInput(
                    FormInput(
                        id = EditLicensePlateInputId.LICENSE_PLATE_ONE,
                        label = "License 1",
                        value = "TEST2",
                        error = null,
                    ),
                ),
            )
            awaitItem()
            awaitItem().inputLicensePlateSelected?.should {
                it.label shouldBe "License 1"
                it.value shouldBe "TEST2"
                it.error.shouldBeNull()
            }
        }
        underTest.onViewAction(
            MyPassesAction.UpdateLicensePlateFormInput(
                FormInput(
                    id = EditLicensePlateInputId.LICENSE_PLATE_ONE,
                    label = "License 1",
                    value = "TEST2",
                    error = null,
                ),
            ),
        )
        underTest.onViewAction(MyPassesAction.OnLicensePlateTextChange(EditLicensePlateInputId.LICENSE_PLATE_ONE, "TEST-2"))
        underTest.onViewAction(MyPassesAction.UpdateLicensePlate("1", "TEST-2", ""))

        underTest.state.test {
            awaitItem()
            underTest.onViewAction(
                MyPassesAction.UpdateLicensePlateFormInput(
                    FormInput(
                        id = EditLicensePlateInputId.LICENSE_PLATE_ONE,
                        label = "License 1",
                        value = "TEST-2",
                        error = "ERROR",
                    ),
                ),
            )

            awaitItem().inputLicensePlateSelected?.should {
                it.label shouldBe "License 1"
                it.value shouldBe "TEST-2"
                it.error?.isNotEmpty()
            }
        }
    }

    @Test
    fun `given screen has loaded, update license plates is emitted return error`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            awaitItem() // loading state
            underTest.onViewAction(MyPassesAction.UpdateLicensePlate("", null, null))
            awaitItem().dialogState.shouldNotBeNull()
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `given screen has loaded, update license plates is emitted when folio is null`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            awaitItem() // loading state
            underTest.onViewAction(MyPassesAction.UpdateLicensePlate("", "TEST2", "TEST4"))
            awaitItem().detailsForm.shouldBeEmpty()
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `given screen has loaded, update license plate data is emitted`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            awaitItem()
            val passes = awaitItem().passes // content state
            underTest.onViewAction(MyPassesAction.ValidateSpeedyLicensePlate(passes.first().folioId))
            awaitItem().isSpeedyEditEnable shouldBe true
        }
    }

    @Test
    fun `given screen has loaded, update license plate input is emitted`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        // When
        createViewModel(fakeRepo, parkRepository = parkRepo)
        // Then
        underTest.state.test {
            underTest.onViewAction(
                MyPassesAction.UpdateLicensePlateFormInput(
                    FormInput(
                        id = EditLicensePlateInputId.LICENSE_PLATE_TWO,
                        label = "License 2",
                        value = "TEST4",
                    ),
                ),
            )
            awaitItem()
            awaitItem().inputLicensePlateSelected?.id shouldBe EditLicensePlateInputId.LICENSE_PLATE_TWO
            awaitItem().inputLicensePlateSelected?.value shouldBe "TEST4"
        }
    }

    @Test
    fun `given a gaming pass has been selected when screen loads selected Id is cleared`() =
        startTest {
            val expectedId = 1234L
            fakeGamingReservationHandler.postSelectedReservationId(expectedId)
            val fakeRepo = FakePassRepository(isError = false, isEmpty = false)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
            parkRepo.setSelectedPark(1)

            // When
            createViewModel(fakeRepo, parkRepository = parkRepo)
            underTest.state.test state@{
                awaitItem()
                awaitItem()
                awaitItem()
                fakeGamingReservationHandler.selectedReservationId.test selectedId@{
                    awaitItem().shouldBeNull()
                }
            }
        }

    private fun createViewModel(
        passRepository: PassRepository,
        parkRepository: ParkRepository,
        gamingRepository: GamingRepository = FakeGamingRepository(isError = false, isEmpty = false),
        uiMapper: PassesUiMapper = PassesUiMapper(
            stringResolver,
            dateTimeProvider = get(),
            localeProvider = get(),
        ),
    ) {
        val qmSessionManager = FakeQMSessionManager()
        underTest = MyPassesViewModel(
            args,
            passRepository = passRepository,
            uiMapper = uiMapper,
            parkRepository = parkRepository,
            gamingRepository = gamingRepository,
            stringResolver = stringResolver,
            eventBus = fakeEventBus,
            deviceWalletService = fakeWalletService,
            gamingReservationHandler = fakeGamingReservationHandler,
            qmSessionManager = qmSessionManager,
        )
    }
}

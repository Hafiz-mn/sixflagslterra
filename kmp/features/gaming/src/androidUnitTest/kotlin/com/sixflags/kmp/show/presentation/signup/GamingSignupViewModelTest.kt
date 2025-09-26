package com.sixflags.kmp.show.presentation.signup

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.extensions.firstInstanceOf
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeDateTimeProvider
import com.sixflags.kmp.core.test.fakes.FakeGamingRepository
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState.MessageWithActions
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.gaming.presentation.GamingUiMapper
import com.sixflags.kmp.gaming.presentation.signup.GamingSignupViewModel
import com.sixflags.kmp.gaming.presentation.signup.model.GameTypeUiModel.FORTNITE
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.Continue
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.EnterSweepstakes
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.FieldValueChanged
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.ResetNavigationState
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.ToggleAcceptedSweepstakesTerms
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.UpdateSelectedGame
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.UpdateSelectedPass
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.GameSelectionComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.HeaderComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.PassSelectionComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.PlayerDetailsComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.SweepstakesComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.AGE
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.Companion.PARENT_INPUT_FIELDS
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.EMAIL
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.FIRST_NAME
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.LAST_NAME
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.PARENT_EMAIL
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.PARENT_FIRST_NAME
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.PARENT_LAST_NAME
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.PARENT_PHONE
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.PHONE
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupNavigation
import com.soywiz.klock.Date
import io.kotest.inspectors.shouldForAll
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.string.shouldNotBeEmpty
import io.kotest.matchers.types.shouldBeTypeOf
import org.junit.Test
import org.koin.test.get

@Suppress("ktlint:standard:max-line-length")
class GamingSignupViewModelTest : BaseTest<GamingSignupViewModel>() {

    override lateinit var underTest: GamingSignupViewModel

    @Test
    fun `on init, state is updated with signup contents`() = startTest {
        // Given
        val passRepository = FakePassRepository(isError = false, isEmpty = false)
        val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
        val locationHandler = FakeLocationHandler()
        val parkRepository = FakeParkRepository(isError = false, locationHandler)
        parkRepository.setSelectedPark(1)

        // When
        createViewModel(
            passRepository = passRepository,
            gamingRepository = gamingRepository,
            parkRepository = parkRepository,
            locationHandler = locationHandler,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false

                content.map { it::class }.shouldContainExactly(
                    HeaderComponent::class,
                    PassSelectionComponent::class,
                    PlayerDetailsComponent::class,
                    SweepstakesComponent::class,
                    GameSelectionComponent::class,
                )
            }
        }
    }

    @Test
    fun `on init, pass selection component is not displayed if user has no passes`() = startTest {
        // Given
        val passRepository = FakePassRepository(isError = false, isEmpty = true)
        val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
        val locationHandler = FakeLocationHandler()
        val parkRepository = FakeParkRepository(isError = false, locationHandler)
        parkRepository.setSelectedPark(1)

        // When
        createViewModel(
            passRepository = passRepository,
            gamingRepository = gamingRepository,
            parkRepository = parkRepository,
            locationHandler = locationHandler,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false

                content.map { it::class }.shouldContainExactly(
                    HeaderComponent::class,
                    PlayerDetailsComponent::class,
                    SweepstakesComponent::class,
                    GameSelectionComponent::class,
                )
            }
        }
    }

    @Test
    fun `on field value changed, state is updated with the new field value`() = startTest {
        // Given
        val passRepository = FakePassRepository(isError = false, isEmpty = false)
        val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
        val locationHandler = FakeLocationHandler()
        val parkRepository = FakeParkRepository(isError = false, locationHandler)
        parkRepository.setSelectedPark(1)

        val testEmail = "john@mail.com"

        // When
        createViewModel(
            passRepository = passRepository,
            gamingRepository = gamingRepository,
            parkRepository = parkRepository,
            locationHandler = locationHandler,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false

                content.firstInstanceOf<PlayerDetailsComponent>()
                    .detailsForm.first { it.id == EMAIL }
                    .value
                    .shouldBeEmpty()
            }

            underTest.onViewAction(
                FieldValueChanged(
                    id = EMAIL,
                    value = testEmail,
                ),
            )

            with(awaitItem()) {
                inProgress shouldBe false

                content.firstInstanceOf<PlayerDetailsComponent>()
                    .detailsForm.first { it.id == EMAIL }
                    .value shouldBe testEmail
            }
        }
    }

    @Test
    fun `on user age changed, and user 18 or over, parent fields requirement is removed`() =
        startTest {
            // Given
            val passRepository = FakePassRepository(isError = false, isEmpty = false)
            val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
            val locationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                passRepository = passRepository,
                gamingRepository = gamingRepository,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe false

                    content.firstInstanceOf<PlayerDetailsComponent>()
                        .detailsForm.filter { PARENT_INPUT_FIELDS.contains(it.id) }
                        .shouldNotBeEmpty()
                        .shouldForAll { it.validationEnabled.shouldBeFalse() }
                }

                underTest.onViewAction(
                    FieldValueChanged(
                        id = AGE,
                        value = "18",
                    ),
                )

                with(awaitItem()) {
                    inProgress shouldBe false

                    content.firstInstanceOf<PlayerDetailsComponent>()
                        .detailsForm.filter { PARENT_INPUT_FIELDS.contains(it.id) }
                        .shouldNotBeEmpty()
                        .shouldForAll { it.validationEnabled.shouldBeFalse() }
                }
            }
        }

    @Test
    fun `on user age changed, and user below 18, then parent fields should be required`() =
        startTest {
            // Given
            val passRepository = FakePassRepository(isError = false, isEmpty = false)
            val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
            val locationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                passRepository = passRepository,
                gamingRepository = gamingRepository,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe false

                    content.firstInstanceOf<PlayerDetailsComponent>()
                        .detailsForm.filter { PARENT_INPUT_FIELDS.contains(it.id) }
                        .shouldNotBeEmpty()
                        .shouldForAll { it.validationEnabled.shouldBeFalse() }
                }

                underTest.onViewAction(
                    FieldValueChanged(
                        id = AGE,
                        value = "17",
                    ),
                )

                with(awaitItem()) {
                    inProgress shouldBe false

                    content.firstInstanceOf<PlayerDetailsComponent>()
                        .detailsForm.filter { PARENT_INPUT_FIELDS.contains(it.id) }
                        .shouldNotBeEmpty()
                        .shouldForAll { it.validationEnabled.shouldBeTrue() }
                }
            }
        }

    @Test
    fun `on pass selected, state is updated with the selected pass`() = startTest {
        // Given
        val passRepository = FakePassRepository(isError = false, isEmpty = false)
        val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
        val locationHandler = FakeLocationHandler()
        val parkRepository = FakeParkRepository(isError = false, locationHandler)
        parkRepository.setSelectedPark(1)

        // When
        createViewModel(
            passRepository = passRepository,
            gamingRepository = gamingRepository,
            parkRepository = parkRepository,
            locationHandler = locationHandler,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            val item = awaitItem()
            val passes = item.content.firstInstanceOf<PassSelectionComponent>()
                .passes

            with(item) {
                inProgress shouldBe false

                passes.shouldNotBeEmpty()
                    .shouldForAll { it.isSelected.shouldBeFalse() }

                val detailsForm = content.firstInstanceOf<PlayerDetailsComponent>()
                    .detailsForm

                detailsForm.first { it.id == FIRST_NAME }
                    .value.shouldBeEmpty()
                detailsForm.first { it.id == LAST_NAME }
                    .value.shouldBeEmpty()
            }

            val passToSelect = passes.first()
            underTest.onViewAction(UpdateSelectedPass(passToSelect))

            with(awaitItem()) {
                inProgress shouldBe false

                content.firstInstanceOf<PassSelectionComponent>()
                    .passes
                    .shouldForAll {
                        if (it.mediaNumber == passToSelect.mediaNumber) {
                            it.isSelected.shouldBeTrue()
                        } else {
                            it.isSelected.shouldBeFalse()
                        }
                    }

                val detailsForm = content.firstInstanceOf<PlayerDetailsComponent>()
                    .detailsForm

                detailsForm.first { it.id == FIRST_NAME }
                    .value shouldBe passToSelect.firstName
                detailsForm.first { it.id == LAST_NAME }
                    .value shouldBe passToSelect.lastName
            }
        }
    }

    @Test
    fun `on game selected, state is updated with the selected game`() = startTest {
        // Given
        val passRepository = FakePassRepository(isError = false, isEmpty = false)
        val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
        val locationHandler = FakeLocationHandler()
        val parkRepository = FakeParkRepository(isError = false, locationHandler)
        parkRepository.setSelectedPark(1)

        // When
        createViewModel(
            passRepository = passRepository,
            gamingRepository = gamingRepository,
            parkRepository = parkRepository,
            locationHandler = locationHandler,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false

                content.firstInstanceOf<GameSelectionComponent>()
                    .games
                    .shouldNotBeEmpty()
                    .shouldForAll { it.isSelected.shouldBeFalse() }
            }

            val gameToSelect = FORTNITE
            underTest.onViewAction(UpdateSelectedGame(gameToSelect))

            with(awaitItem()) {
                inProgress shouldBe false

                content.firstInstanceOf<GameSelectionComponent>()
                    .games
                    .shouldForAll {
                        if (it.type == gameToSelect) {
                            it.isSelected.shouldBeTrue()
                        } else {
                            it.isSelected.shouldBeFalse()
                        }
                    }
            }
        }
    }

    @Test
    fun `on toggle accept sweepstakes terms, when unchecked, state is updated with the accept sweepstakes terms checked`() =
        startTest {
            // Given
            val passRepository = FakePassRepository(isError = false, isEmpty = false)
            val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
            val locationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                passRepository = passRepository,
                gamingRepository = gamingRepository,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe false

                    content.firstInstanceOf<SweepstakesComponent>()
                        .acceptedSweepstakesTerms
                        .shouldBeFalse()
                }

                underTest.onViewAction(ToggleAcceptedSweepstakesTerms)

                with(awaitItem()) {
                    inProgress shouldBe false

                    content.firstInstanceOf<SweepstakesComponent>()
                        .acceptedSweepstakesTerms
                        .shouldBeTrue()
                }
            }
        }

    @Test
    fun `on continue, when form has validation errors, state is updated with the errors`() =
        startTest {
            // Given
            val passRepository = FakePassRepository(isError = false, isEmpty = false)
            val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
            val locationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                passRepository = passRepository,
                gamingRepository = gamingRepository,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()

                    content.firstInstanceOf<PlayerDetailsComponent>()
                        .detailsForm
                        .shouldForAll { it.error.shouldBeNull() }
                }

                underTest.onViewAction(Continue)

                with(awaitItem()) {
                    inProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()

                    content.firstInstanceOf<PlayerDetailsComponent>()
                        .detailsForm
                        .shouldForAll {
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
    fun `on continue, when user age is below min game age, state is updated with the error dialog`() =
        startTest {
            // Given
            val passRepository = FakePassRepository(isError = false, isEmpty = false)
            val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
            val locationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                passRepository = passRepository,
                gamingRepository = gamingRepository,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()
                    dialogState shouldBe DialogState.None
                }

                underTest.onViewAction(FieldValueChanged(FIRST_NAME, "John"))
                underTest.onViewAction(FieldValueChanged(LAST_NAME, "Doe"))
                underTest.onViewAction(FieldValueChanged(EMAIL, "john@email.com"))
                underTest.onViewAction(FieldValueChanged(PHONE, "9174551676"))
                underTest.onViewAction(FieldValueChanged(AGE, "12"))
                underTest.onViewAction(FieldValueChanged(PARENT_FIRST_NAME, "Parent First"))
                underTest.onViewAction(FieldValueChanged(PARENT_LAST_NAME, "Parent Last"))
                underTest.onViewAction(FieldValueChanged(PARENT_EMAIL, "parent@email.com"))
                underTest.onViewAction(FieldValueChanged(PARENT_PHONE, "9174551676"))
                underTest.onViewAction(UpdateSelectedGame(FORTNITE))
                underTest.onViewAction(Continue)

                with(awaitItem()) {
                    inProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()
                    dialogState.shouldBeTypeOf<MessageWithActions>()
                    (dialogState as MessageWithActions).primaryAction()
                }
            }
        }

    @Test
    fun `on continue, when parent details required and are missing, state is updated with the errors`() =
        startTest {
            // Given
            val passRepository = FakePassRepository(isError = false, isEmpty = false)
            val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
            val locationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                passRepository = passRepository,
                gamingRepository = gamingRepository,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()

                    content.firstInstanceOf<PlayerDetailsComponent>()
                        .detailsForm
                        .shouldForAll { it.error.shouldBeNull() }
                }

                underTest.onViewAction(FieldValueChanged(FIRST_NAME, "John"))
                underTest.onViewAction(FieldValueChanged(LAST_NAME, "Doe"))
                underTest.onViewAction(FieldValueChanged(EMAIL, "john@email.com"))
                underTest.onViewAction(FieldValueChanged(PHONE, "9174551676"))
                underTest.onViewAction(FieldValueChanged(AGE, "17"))
                underTest.onViewAction(Continue)

                with(awaitItem()) {
                    inProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()

                    content.firstInstanceOf<PlayerDetailsComponent>()
                        .detailsForm
                        .shouldForAll {
                            if (PARENT_INPUT_FIELDS.contains(it.id)) {
                                it.error.shouldNotBeEmpty()
                            } else {
                                it.error.shouldBeNull()
                            }
                        }
                }
            }
        }

    @Test
    fun `on continue, when form is valid, user taken to next screen`() =
        startTest {
            // Given
            val passRepository = FakePassRepository(isError = false, isEmpty = false)
            val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
            val locationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                passRepository = passRepository,
                gamingRepository = gamingRepository,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()
                }

                underTest.onViewAction(FieldValueChanged(FIRST_NAME, "John"))
                underTest.onViewAction(FieldValueChanged(LAST_NAME, "Doe"))
                underTest.onViewAction(FieldValueChanged(EMAIL, "john@email.com"))
                underTest.onViewAction(FieldValueChanged(PHONE, "9174551676"))
                underTest.onViewAction(FieldValueChanged(AGE, "18"))
                underTest.onViewAction(UpdateSelectedGame(FORTNITE))
                underTest.onViewAction(Continue)

                with(awaitItem()) {
                    inProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.SlotSelection>()
                }
            }
        }

    @Test
    fun `given form is valid, when user enters sweepstakes, state is updated with confirmation`() =
        startTest {
            // Given
            val passRepository = FakePassRepository(isError = false, isEmpty = false)
            val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
            val locationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                passRepository = passRepository,
                gamingRepository = gamingRepository,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe false
                    registrationInProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()
                }

                underTest.onViewAction(FieldValueChanged(FIRST_NAME, "John"))
                underTest.onViewAction(FieldValueChanged(LAST_NAME, "Doe"))
                underTest.onViewAction(FieldValueChanged(EMAIL, "john@email.com"))
                underTest.onViewAction(FieldValueChanged(PHONE, "9174551676"))
                underTest.onViewAction(FieldValueChanged(AGE, "18"))
                underTest.onViewAction(ToggleAcceptedSweepstakesTerms)
                underTest.onViewAction(EnterSweepstakes)

                with(awaitItem()) {
                    inProgress shouldBe false
                    registrationInProgress shouldBe true
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()
                    content.firstInstanceOf<SweepstakesComponent>().hasEnteredSweepstakes shouldBe false
                }

                with(awaitItem()) {
                    inProgress shouldBe false
                    registrationInProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()
                    with(content.firstInstanceOf<SweepstakesComponent>()) {
                        hasEnteredSweepstakes shouldBe true
                        error shouldBe null
                    }
                }
            }
        }

    @Test
    fun `given form is valid and api fails, when user enters sweepstakes, state is updated with error`() =
        startTest {
            // Given
            val passRepository = FakePassRepository(isError = false, isEmpty = false)
            val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
            val locationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                passRepository = passRepository,
                gamingRepository = gamingRepository,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe false
                    registrationInProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()
                }

                gamingRepository.isError = true
                underTest.onViewAction(FieldValueChanged(FIRST_NAME, "John"))
                underTest.onViewAction(FieldValueChanged(LAST_NAME, "Doe"))
                underTest.onViewAction(FieldValueChanged(EMAIL, "john@email.com"))
                underTest.onViewAction(FieldValueChanged(PHONE, "9174551676"))
                underTest.onViewAction(FieldValueChanged(AGE, "18"))
                underTest.onViewAction(ToggleAcceptedSweepstakesTerms)
                underTest.onViewAction(EnterSweepstakes)

                with(awaitItem()) {
                    inProgress shouldBe false
                    registrationInProgress shouldBe true
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()
                    content.firstInstanceOf<SweepstakesComponent>().hasEnteredSweepstakes shouldBe false
                }

                with(awaitItem()) {
                    inProgress shouldBe false
                    registrationInProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()
                    with(content.firstInstanceOf<SweepstakesComponent>()) {
                        hasEnteredSweepstakes shouldBe false
                        error shouldNotBe null
                    }
                }
            }
        }

    @Test
    fun `on reset navigation, state is updated with navigate to selection screen set to false`() =
        startTest {
            // Given
            val passRepository = FakePassRepository(isError = false, isEmpty = false)
            val gamingRepository = FakeGamingRepository(isError = false, isEmpty = false)
            val locationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                passRepository = passRepository,
                gamingRepository = gamingRepository,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe false
                    registrationInProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()
                }

                underTest.onViewAction(FieldValueChanged(FIRST_NAME, "John"))
                underTest.onViewAction(FieldValueChanged(LAST_NAME, "Doe"))
                underTest.onViewAction(FieldValueChanged(EMAIL, "john@email.com"))
                underTest.onViewAction(FieldValueChanged(PHONE, "9174551676"))
                underTest.onViewAction(FieldValueChanged(AGE, "18"))
                underTest.onViewAction(UpdateSelectedGame(FORTNITE))
                underTest.onViewAction(Continue)

                with(awaitItem()) {
                    inProgress shouldBe false
                    registrationInProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.SlotSelection>()
                }

                underTest.onViewAction(ResetNavigationState)

                with(awaitItem()) {
                    inProgress shouldBe false
                    registrationInProgress shouldBe false
                    navigationState.shouldBeTypeOf<GamingSignupNavigation.None>()
                }
            }
        }

    private fun createViewModel(
        passRepository: PassRepository,
        gamingRepository: GamingRepository,
        parkRepository: ParkRepository,
        locationHandler: LocationHandler,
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
        underTest = GamingSignupViewModel(
            mapper = uiMapper,
            passRepository = passRepository,
            gamingRepository = gamingRepository,
            stringResolver = stringResolver,
            parkRepository = parkRepository,
            locationHandler = locationHandler,
            errorHandler = errorHandler,
        )
    }
}

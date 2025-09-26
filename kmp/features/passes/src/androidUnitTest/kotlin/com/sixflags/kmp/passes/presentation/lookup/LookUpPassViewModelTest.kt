package com.sixflags.kmp.passes.presentation.lookup

import app.cash.turbine.test
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassAction
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassAction.LookUpPass
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassAction.SetEmail
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassAction.SetPhoneNumber
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.Test
import org.koin.test.get

internal class LookUpPassViewModelTest : BaseTest<LookUpPassViewModel>() {

    override lateinit var underTest: LookUpPassViewModel

    @Test
    fun `given email field is clicked, when user inputs email, input is updated`() {
        startTest {
            // When
            val fakeEmail = "joe@gmail.com"
            createViewModel()

            // Then
            underTest.state.test {
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetEmail(fakeEmail))
                awaitItem().emailInput.shouldBe(fakeEmail)
            }
        }
    }

    @Test
    fun `given phone number field is clicked, when user inputs phone number, input is updated`() {
        startTest {
            // When
            val fakePhoneNumber = "9174551676"
            createViewModel()

            // Then
            underTest.state.test {
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetPhoneNumber(fakePhoneNumber))
                awaitItem().phoneNumberInput.shouldBe(fakePhoneNumber)
            }
        }
    }

    @Test
    fun `given email is empty when phone number is not empty, then look up pass button is disabled`() {
        startTest {
            // When
            val fakePhoneNumber = "9174551676"
            createViewModel()

            // Then
            underTest.state.test {
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetPhoneNumber(fakePhoneNumber))
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
            }
        }
    }

    @Test
    fun `given phone number is empty when email is not empty, then look up pass button is disabled`() {
        startTest {
            // When
            val fakeEmail = "joe@gmail.com"
            createViewModel()

            // Then
            underTest.state.test {
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetEmail(fakeEmail))
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
            }
        }
    }

    @Test
    fun `given email and phone number fields are not empty, look up pass button is enabled`() {
        startTest {
            // When
            val fakeEmail = "joe@gmail.com"
            val fakePhoneNumber = "9174551676"
            createViewModel()

            // Then
            underTest.state.test {
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetEmail(fakeEmail))
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetPhoneNumber(fakePhoneNumber))
                awaitItem().shouldEnableLookUpButton.shouldBeTrue()
            }
        }
    }

    @Test
    fun `given email and phone number are valid, when look up pass is clicked then navigate to orders`() {
        startTest {
            // When
            val fakeEmail = "joe@gmail.com"
            val fakePhoneNumber = "9174551676"
            createViewModel()

            // Then
            underTest.state.test {
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetEmail(fakeEmail))
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetPhoneNumber(fakePhoneNumber))
                awaitItem().shouldEnableLookUpButton.shouldBeTrue()
                underTest.onViewAction(LookUpPass)
                awaitItem().shouldNavigateToOrders.shouldBeTrue()
            }
        }
    }

    @Test
    fun `given email is invalid, when look up pass button is clicked, then show email error`() {
        startTest {
            // When
            val fakeEmail = "invalid"
            val fakePhoneNumber = "9174551676"
            createViewModel()

            // Then
            underTest.state.test {
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetEmail(fakeEmail))
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetPhoneNumber(fakePhoneNumber))
                awaitItem().shouldEnableLookUpButton.shouldBeTrue()
                underTest.onViewAction(LookUpPass)
                awaitItem().emailValidationError.shouldNotBeNull()
            }
        }
    }

    @Test
    fun `given phone number is invalid, when look up pass button is clicked, then show phone number error`() {
        startTest {
            // When
            val fakeEmail = "joe@gmail.com"
            val fakePhoneNumber = "invalid"
            createViewModel()

            // Then
            underTest.state.test {
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetEmail(fakeEmail))
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetPhoneNumber(fakePhoneNumber))
                awaitItem().shouldEnableLookUpButton.shouldBeTrue()
                underTest.onViewAction(LookUpPass)
                awaitItem().phoneNumberValidationError.shouldNotBeNull()
            }
        }
    }

    @Test
    fun `given user navigates to orders, then navigation property is reset`() {
        startTest {
            // When
            val fakeEmail = "joe@gmail.com"
            val fakePhoneNumber = "9174551676"
            createViewModel()

            // Then
            underTest.state.test {
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetEmail(fakeEmail))
                awaitItem().shouldEnableLookUpButton.shouldBeFalse()
                underTest.onViewAction(SetPhoneNumber(fakePhoneNumber))
                awaitItem().shouldEnableLookUpButton.shouldBeTrue()
                underTest.onViewAction(LookUpPass)
                awaitItem().shouldNavigateToOrders.shouldBeTrue()
                underTest.onViewAction(LookUpPassAction.ResetNavigationState)
                awaitItem().shouldNavigateToOrders.shouldBeFalse()
            }
        }
    }

    private fun createViewModel(
        stringResolver: StringResolver = get(),
    ) {
        underTest = LookUpPassViewModel(stringResolver)
    }
}

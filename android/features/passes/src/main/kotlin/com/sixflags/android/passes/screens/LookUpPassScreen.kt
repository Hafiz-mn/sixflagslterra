package com.sixflags.android.passes.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection.Companion.Down
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.text.SixflagsTextInput
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorText
import com.sixflags.android.core.ui.theme.Dimens.PaddingScreen
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.LightGray
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.passes.R
import com.sixflags.android.passes.components.HelpTextRow
import com.sixflags.android.passes.components.LookUpPassNavHeader
import com.sixflags.kmp.passes.presentation.lookup.LookUpPassViewModel
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassAction
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassAction.LookUpPass
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassAction.SetEmail
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassAction.SetPhoneNumber
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassState
import com.sixflags.kmp.utils.UiTags.UploadPass.EMAIL_TEXT_FIELD
import com.sixflags.kmp.utils.UiTags.UploadPass.PHONE_TEXT_FIELD

@Composable
fun LookUpPassScreen(
    viewModel: LookUpPassViewModel,
    navigateToOrders: (email: String, phone: String) -> Unit,
    navigateBack: () -> Unit,
    exitPassLookup: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    setStatusBarColors(isDarkIcons = true)

    LaunchedEffect(state.shouldNavigateToOrders) {
        if (state.shouldNavigateToOrders) {
            viewModel.onViewAction(LookUpPassAction.ResetNavigationState)
            navigateToOrders(state.emailInput, state.phoneNumberInput)
        }
    }

    LookUpPassScreenContent(
        state = state,
        onEmailEntered = { email ->
            viewModel.onViewAction(SetEmail(email))
        },
        onPhoneNumberEntered = { phoneNumber ->
            viewModel.onViewAction(SetPhoneNumber(phoneNumber))
        },
        lookUpPass = {
            viewModel.onViewAction(LookUpPass)
        },
        exitPassLookup = exitPassLookup,
        navigateToScanPass = navigateBack,
    )
}

@Composable
private fun LookUpPassScreenContent(
    state: LookUpPassState,
    onEmailEntered: (String) -> Unit,
    onPhoneNumberEntered: (String) -> Unit,
    lookUpPass: () -> Unit,
    exitPassLookup: () -> Unit,
    navigateToScanPass: () -> Unit,
) {
    Screen(
        contentPadding =
        PaddingValues(
            start = PaddingScreen,
            top = StatusBarHeight + SpacingXXSmall,
            end = PaddingScreen,
            bottom = NavigationBarHeight + SpacingXXXSmall,
        ),
        backgroundColor = White,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            LookUpPassNavHeader(exitPassLookup = exitPassLookup)
            VerticalSpacer(size = SpacingXXXLarge)
            InputBodyWidget(
                email = state.emailInput,
                onEmailChange = onEmailEntered,
                emailError = state.emailValidationError,
                phoneNumber = state.phoneNumberInput,
                onPhoneNumberChange = onPhoneNumberEntered,
                phoneError = state.phoneNumberValidationError,
                onSubmit = lookUpPass,
            )
            VerticalSpacer(weight = UiConstants.ONE)
            FooterWidget(
                enableCta = state.shouldEnableLookUpButton,
                onLookupClick = lookUpPass,
                onScanPassClick = navigateToScanPass,
            )
        }
    }
}

@Composable
private fun ColumnScope.InputBodyWidget(
    email: String,
    onEmailChange: (String) -> Unit,
    emailError: String?,
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    phoneError: String?,
    onSubmit: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val softKeyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(key1 = Unit) {
        focusManager.clearFocus()
        softKeyboard?.hide()
    }
    SixflagsText.Body(
        text = stringResource(id = R.string.LookUpPass_EnterEmailAndPhone_Content),
        textColor = LightGray,
    )
    VerticalSpacer(size = SpacingXXXLarge)
    SixflagsText.Body(
        text = stringResource(id = R.string.LookUpPass_Email_Placeholder),
    )
    VerticalSpacer(size = SpacingXXXSmall)
    SixflagsTextInput.Primary(
        modifier =
        Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .tag(EMAIL_TEXT_FIELD),
        text = email,
        onTextChange = onEmailChange,
        imeAction = ImeAction.Next,
        keyboardType = KeyboardType.Email,
        errorMessage = emailError,
        capitalization = KeyboardCapitalization.None,
        onImeAction = { focusManager.moveFocus(Down) },
    )
    VerticalSpacer(size = SpacingNormal)
    SixflagsText.Body(
        text = stringResource(id = R.string.LookUpPass_PhoneNumber_Placeholder),
    )
    VerticalSpacer(size = SpacingXXXSmall)
    SixflagsTextInput.Primary(
        modifier =
        Modifier
            .fillMaxWidth()
            .tag(PHONE_TEXT_FIELD),
        text = phoneNumber,
        onTextChange = onPhoneNumberChange,
        imeAction = ImeAction.Done,
        keyboardType = KeyboardType.Phone,
        errorMessage = phoneError,
        onImeAction = {
            focusManager.clearFocus()
            softKeyboard?.hide()
            onSubmit()
        },
    )
}

@Composable
fun ColumnScope.FooterWidget(
    enableCta: Boolean,
    onLookupClick: () -> Unit,
    onScanPassClick: () -> Unit,
) {
    SixflagsButton.Primary(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(id = R.string.LookUpPass_Button_Label),
        onClick = onLookupClick,
        isEnabled = enableCta,
    )
    VerticalSpacer(size = SpacingNormal)
    HelpTextRow(
        text = stringResource(id = R.string.LookUpPass_HaveABarcode_Content),
        textColor = ColorText,
        buttonText = stringResource(id = R.string.ScanPass_Action_ScanPass),
        onTextClick = onScanPassClick,
    )
}

package com.sixflags.android.passes.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.AlertDialog
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.text.SixflagsTextInput
import com.sixflags.android.core.ui.extensions.asKeyboardCapitalization
import com.sixflags.android.core.ui.extensions.asKeyboardType
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.passes.R
import com.sixflags.kmp.core.ui.model.FormInput
import com.sixflags.kmp.core.ui.model.InputType
import com.sixflags.kmp.core.ui.model.notEmptyValidator
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.passes.presentation.mypasses.MyPassesViewModel
import com.sixflags.kmp.passes.presentation.mypasses.model.EditLicensePlateInputId
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesState
import com.sixflags.kmp.utils.UiTags

@Composable
fun EditLicensePlateHomeCard(
    viewModel: MyPassesViewModel,
    navigationBack: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    Screen(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = SpacingNormal,
            bottom = SpacingNormal,
            end = SpacingNormal,
            start = SpacingNormal,
        ),
        backgroundColor = Color.White,
    ) {
        EditLicensePlateHomeCardContent(
            state = state,
            onBackClick = navigationBack,
            onUpdateLicense = { redeemableId, licensePlate, licensePlate2 ->
                viewModel.onViewAction(
                    MyPassesAction.UpdateLicensePlate(
                        redeemableId,
                        licensePlate,
                        licensePlate2,
                    ),
                )
            },
            onTextChange = { inputFormId, licenseText ->
                viewModel.onViewAction(
                    MyPassesAction.OnLicensePlateTextChange(
                        inputFormId,
                        licenseText,
                    ),
                )
            },
        )
    }
}

@Composable
fun EditLicensePlateHomeCardContent(
    state: MyPassesState,
    onUpdateLicense: (String, String?, String?) -> Unit,
    onBackClick: () -> Unit,
    onTextChange: (EditLicensePlateInputId, String) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(SpacingNormal),
    ) {
        LazyColumn(
            modifier = Modifier.background(Color.White),
        ) {
            item {
                VerticalSpacer(size = SpacingNormal)
                Icon(
                    modifier = Modifier.clickable {
                        onBackClick()
                    },
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = null,
                    tint = ColorPrimary,
                )
                VerticalSpacer(size = SpacingNormal)
                SixflagsText.H6(
                    letterSpacing = Dimens.LetterSpacingTwentyPercent,
                    text = stringResource(id = R.string.AddOn_SpeedyPass_BottomSheet_Header).uppercase(),
                )
            }
            item {
                VerticalSpacer(size = SpacingNormal)
                SixflagsText.H4(
                    text = stringResource(id = R.string.AddOn_SpeedyPass_Edit_CTA),
                )
            }
            item {
                VerticalSpacer(size = SpacingNormal)
                SixflagsText.Body(
                    text = stringResource(id = R.string.AddOn_SpeedyPass_Edit_BottomSheet_Subtext),
                    textColor = Tertiary,
                )
            }
            item {
                EditLicensePlateForm(
                    state.speedyFolioId,
                    state.inputLicensePlateSelected,
                    state.passes.firstOrNull {
                        it.speedyRedeemableId == state.speedyFolioId
                    }?.dataForms?.filterNot { it.id == state.inputLicensePlateSelected?.id }?.firstOrNull()?.value,
                    onUpdateLicense,
                    onTextChange,
                    focusRequester,
                )
            }
        }
        SpeedyUpdateLicenseDialog(state.dialogState, onBackClick)
    }
}

@Composable
private fun EditLicensePlateForm(
    folioId: String,
    licensePlateFormInput: FormInput<EditLicensePlateInputId>?,
    secondaryLicensePlate: String?,
    onUpdateLicense: (String, String?, String?) -> Unit,
    onTextChange: (EditLicensePlateInputId, String) -> Unit,
    focusRequester: FocusRequester,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
    ) {
        VerticalSpacer(size = Dimens.SpacingXXXSmall)
        licensePlateFormInput?.let { formInput ->
            FormInputField(
                modifier = Modifier.focusRequester(focusRequester),
                uiModel = formInput,
                onTextChange = { newValue ->
                    onTextChange(formInput.id, newValue)
                },
                onImeAction = {
                    if (formInput.id == EditLicensePlateInputId.LICENSE_PLATE_ONE) {
                        onUpdateLicense(folioId, formInput.value, "")
                    } else {
                        onUpdateLicense(folioId, "", formInput.value)
                    }
                },
            )
            VerticalSpacer(size = SpacingNormal)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Bottom,
            ) {
                SixflagsButton.Primary(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(id = R.string.AddOn_LicensePlate_EditForm_Save_CTA),
                    onClick = {
                        if (formInput.id == EditLicensePlateInputId.LICENSE_PLATE_ONE) {
                            onUpdateLicense(folioId, formInput.value, secondaryLicensePlate)
                        } else {
                            onUpdateLicense(folioId, secondaryLicensePlate, formInput.value)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun FormInputField(
    modifier: Modifier = Modifier,
    uiModel: FormInput<EditLicensePlateInputId>,
    onTextChange: (String) -> Unit,
    onImeAction: KeyboardActionScope.() -> Unit,
) {
    Column {
        SixflagsText.Body(
            text = uiModel.label,
            textSize = Dimens.TextSizeSmall,
            textColor = ColorPrimary,
        )
        VerticalSpacer(size = Dimens.SpacingXXXSmall)
        SixflagsTextInput.Primary(
            modifier = modifier.fillMaxWidth(),
            text = uiModel.value,
            onTextChange = onTextChange,
            imeAction = ImeAction.Send,
            keyboardType = uiModel.inputType.asKeyboardType(),
            errorMessage = uiModel.error,
            capitalization = uiModel.inputType.asKeyboardCapitalization(),
            onImeAction = onImeAction,
        )
    }
}

@Composable
private fun SpeedyUpdateLicenseDialog(state: DialogState, onBackClick: () -> Unit) {
    when (state) {
        is DialogState.MessageWithActions -> {
            AlertDialog(
                title = { SixflagsText.H5(text = state.title) },
                message = { SixflagsText.Body(text = state.message) },
                primaryAction = {
                    SixflagsButton.Primary(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tag(UiTags.Onboarding.CONTINUE_CTA),
                        text = stringResource(id = R.string.CTA_Continue),
                        onClick = {
                            state.primaryAction()
                            onBackClick()
                        },
                    )
                },
                onDismissed = { state.primaryAction() },
                showCloseIcon = false,
            )
        }

        else -> {}
    }
}

@Preview
@Composable
fun EditLicensePlateHomeCard_Preview() {
    EditLicensePlateHomeCardContent(
        state = MyPassesState.initState().copy(
            inputLicensePlateSelected = FormInput(
                id = EditLicensePlateInputId.LICENSE_PLATE_ONE,
                inputType = InputType.TEXT,
                label = "License 1",
                value = "EB797SG",
                validator = notEmptyValidator("Error"),
            ),
        ),
        { _, _, _ -> },
        {},
        { _, _ -> },
    )
}

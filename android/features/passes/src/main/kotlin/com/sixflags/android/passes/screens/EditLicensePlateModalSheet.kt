package com.sixflags.android.passes.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.GeneralStatusContainer
import com.sixflags.android.core.ui.components.PillButton
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.theme.ColorBorder
import com.sixflags.android.core.ui.theme.ColorText
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.OneDp
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.passes.R
import com.sixflags.kmp.core.ui.model.FormInput
import com.sixflags.kmp.core.ui.model.InputType
import com.sixflags.kmp.core.ui.model.notEmptyValidator
import com.sixflags.kmp.passes.presentation.mypasses.MyPassesViewModel
import com.sixflags.kmp.passes.presentation.mypasses.model.EditLicensePlateInputId
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction

@Composable
fun EditLicensePlateModalSheet(
    viewModel: MyPassesViewModel,
    navigateToEditLicensePlateScreen: (folioId: String, inputId: EditLicensePlateInputId) -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    EditLicensePlateModalSheetContent(
        folioId = state.speedyFolioId,
        isEditable = state.isSpeedyEditEnable,
        editInputList = state.detailsForm.orEmpty(),
        onEditClick = { folioId, inputId ->
            navigateToEditLicensePlateScreen(folioId, inputId)
        },
        onUpdateLicenseFormInput = {
            viewModel.onViewAction(MyPassesAction.UpdateLicensePlateFormInput(it))
        },
    )
}

@SuppressLint("LongMethod", "SuspiciousIndentation")
@Composable
fun EditLicensePlateModalSheetContent(
    folioId: String,
    isEditable: Boolean,
    editInputList: List<FormInput<EditLicensePlateInputId>>,
    onEditClick: (String, EditLicensePlateInputId) -> Unit,
    onUpdateLicenseFormInput: (FormInput<EditLicensePlateInputId>) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(SpacingNormal),
    ) {
        VerticalSpacer(size = SpacingNormal)
        SixflagsText.H6(
            letterSpacing = Dimens.LetterSpacingTwentyPercent,
            text = stringResource(id = R.string.AddOn_SpeedyPass_BottomSheet_Header).uppercase(),
        )
        VerticalSpacer(size = SpacingNormal)
        SixflagsText.H4(
            text = stringResource(id = R.string.AddOn_SpeedyPass_Edit_CTA),
        )
        VerticalSpacer(size = SpacingNormal)
        SixflagsText.Body(
            text = stringResource(id = R.string.AddOn_SpeedyPass_BottomSheet_Subtext),
            textColor = Tertiary,
        )
        VerticalSpacer(size = SpacingXSmall)
        if (editInputList.size == 2) {
            GeneralStatusContainer(
                text = R.string.Speedy_Edit_Times_Text,
                onClick = {},
            )
        }
        VerticalSpacer(size = SpacingXSmall)
        FormatInputList(
            folioId,
            isEditable,
            editInputList,
            onEditClick,
            onUpdateLicenseFormInput,
        )
    }
}

@Composable
fun FormatInputList(
    folioId: String,
    isEditable: Boolean,
    editInputList: List<FormInput<EditLicensePlateInputId>>,
    onEditClick: (String, EditLicensePlateInputId) -> Unit,
    onUpdateLicenseFormInput: (FormInput<EditLicensePlateInputId>) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .padding(top = SpacingNormal),
    ) {
        itemsIndexed(items = editInputList) { _, item ->
            PillButton(
                modifier = Modifier.clip(RoundedCornerShape(Zero)),
                border = BorderStroke(OneDp, ColorBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SpacingXXXXSmall),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        SixflagsText.Body(
                            text = item.label,
                            textColor = Tertiary,
                            textSize = TextSizeSmall,
                            modifier = Modifier.padding(SpacingXXXXXSmall),
                        )
                        SixflagsText.Body(
                            text = item.value,
                            textColor = ColorText,
                            textSize = TextSizeLarge,
                            modifier = Modifier.padding(SpacingXXXXXSmall),
                        )
                    }
                    SixflagsButton.Secondary(
                        isEnabled = isEditable,
                        text = stringResource(id = R.string.bt_edit),
                        onClick = {
                            onUpdateLicenseFormInput(item)
                            onEditClick(folioId, item.id)
                        },
                    )
                }
            }
            VerticalSpacer(size = SpacingSmall)
        }
    }
}

@Preview
@Composable
fun EditLicensePlateForm_Preview() {
    EditLicensePlateModalSheetContent(
        "4644",
        true,
        editInputList = listOf(
            FormInput(
                id = EditLicensePlateInputId.LICENSE_PLATE_ONE,
                inputType = InputType.TEXT,
                label = "",
                validator = notEmptyValidator("Error"),
            ),
            FormInput(
                id = EditLicensePlateInputId.LICENSE_PLATE_TWO,
                inputType = InputType.TEXT,
                label = "",
                validator = notEmptyValidator("Error"),
            ),
        ),
        { _, _ -> },
    ) { }
}

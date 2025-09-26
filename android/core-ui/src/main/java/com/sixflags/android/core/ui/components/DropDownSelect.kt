package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.SecondaryDarkBlue
import com.sixflags.android.core.ui.theme.TertiaryLightBlue
import com.sixflags.kmp.passes.presentation.model.DropDownUiModel

@Composable
fun DropDownSelect(
    listElements: List<DropDownUiModel>,
    selectedItem: DropDownUiModel,
    onClickItem: (Int) -> Unit,
) {
    // Declaring a boolean value to store
    // the expanded state of the Text Field
    var isExpanded by remember { mutableStateOf(false) }
    // Create a string value to store the selected item
    var selectedText by rememberSaveable {
        mutableStateOf(
            listElements.find { it.id == selectedItem.id }?.value,
        )
    }

    var textFieldSize by remember { mutableStateOf(0) }
    Column(
        modifier = Modifier
            .padding(20.dp)
            .clip(shape = RoundedCornerShape(RadiusLarge)),
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedText.orEmpty(),
            onValueChange = { selectedText = it },
            modifier = Modifier
                .fillMaxWidth()
                .background(TertiaryLightBlue)
                .onGloballyPositioned { coordinates ->
                    // This value is used to assign to
                    // the DropDown the same width
                    textFieldSize = coordinates.size.width
                },
            trailingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_down),
                    "contentDescription",
                    Modifier.clickable { isExpanded = !isExpanded },
                    tint = SecondaryDarkBlue,
                )
            },
            colors = TextFieldDefaults.outlinedTextFieldColors(
                unfocusedBorderColor = TertiaryLightBlue,
                focusedBorderColor = TertiaryLightBlue,
            ),
        )
        // Create a drop-down menu with list of items,
        // when clicked, set the Text Field text as the item selected
        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
            modifier = Modifier.fillMaxWidth(),
        ) {
            listElements.forEach { item ->
                DropdownMenuItem(onClick = {
                    selectedText = item.value
                    onClickItem(item.id)
                    isExpanded = false
                }) {
                    Text(text = item.value)
                }
            }
        }
    }
}

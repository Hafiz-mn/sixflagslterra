package com.sixflags.android.gaming.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.text.style.TextAlign
import com.sixflags.android.core.ui.components.RoundedBox
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_50
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_50
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.SpacingSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.TertiaryLight
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotUiModel

@Composable
fun TimeSlotRow(
    timeSlots: List<TimeSlotUiModel>,
    selectTimeSlot: (Int) -> Unit,
) {
    val hasOneItem = timeSlots.size == 1
    Row(
        modifier = if (hasOneItem) Modifier.fillMaxWidth(PERCENT_50) else Modifier,
    ) {
        if (hasOneItem) {
            TimeSlotBox(
                item = timeSlots[0],
                selectTimeSlot = selectTimeSlot,
            )
        } else {
            timeSlots.forEach { timeSlot ->
                TimeSlotBox(
                    modifier = Modifier.weight(1F),
                    item = timeSlot,
                    selectTimeSlot = selectTimeSlot,
                )
            }
        }
    }
}

@Composable
private fun TimeSlotBox(
    modifier: Modifier = Modifier,
    item: TimeSlotUiModel,
    selectTimeSlot: (Int) -> Unit,
) {
    RoundedBox(
        modifier = modifier.padding(SpacingXXXXXSmall),
        backgroundColor = when {
            item.isSelected -> ColorPrimary
            item.hasSlots -> TertiaryLight
            else -> TertiaryLight.copy(alpha = ALPHA_50)
        },
        contentAlignment = Center,
        onClick = if (item.hasSlots) {
            { selectTimeSlot(item.id) }
        } else {
            null
        },
    ) {
        Column(horizontalAlignment = CenterHorizontally) {
            SixflagsText.Body(
                text = item.title,
                textColor = when {
                    item.isSelected -> White
                    item.hasSlots -> ColorPrimary
                    else -> ColorPrimary.copy(alpha = ALPHA_50)
                },
                textAlign = TextAlign.Center,
            )
            VerticalSpacer(SpacingSmall)
            SixflagsText.S4(
                text = item.subtitle,
                textColor = when {
                    item.isSelected -> White
                    item.hasSlots -> Tertiary
                    else -> Tertiary.copy(alpha = ALPHA_50)
                },
            )
        }
    }
}

package com.sixflags.android.features.dining.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.ErrorTooltip
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_50
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.kmp.dining.presentation.model.OrderTotalLineUiModel
import com.sixflags.kmp.dining.presentation.model.OrderTotalUiModel
import com.sixflags.kmp.utils.UiTags.Checkout.GRAND_TOTAL

@Composable
fun OrderTotalWidget(
    modifier: Modifier = Modifier,
    orderTotalUiModel: OrderTotalUiModel,
    reload: () -> Unit = {},
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (orderTotalUiModel.inProgress) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        AnimatedContent(targetState = orderTotalUiModel.error != null) { isError ->
            when (isError) {
                true ->
                    ErrorTooltip(
                        modifier = Modifier.padding(top = SpacingXXXSmall),
                        text = orderTotalUiModel.error.orEmpty(),
                        onRetry = reload,
                    )
                false -> OrderTotalsColumn(orderTotalUiModel = orderTotalUiModel)
            }
        }
    }
}

@Composable
private fun OrderTotalsColumn(orderTotalUiModel: OrderTotalUiModel) {
    Column {
        VerticalSpacer(SpacingLarge)
        orderTotalUiModel.lines.forEach {
            OrderTotalLine(uiModel = it, inProgress = orderTotalUiModel.inProgress)
            VerticalSpacer(SpacingXXXSmall)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = SpaceBetween,
        ) {
            SixflagsText.H5(text = stringResource(id = R.string.Checkout_Total_Label))
            SixflagsText.H5(
                modifier =
                Modifier
                    .alpha(alpha = if (orderTotalUiModel.inProgress) ALPHA_50 else ONE)
                    .tag(GRAND_TOTAL),
                text = orderTotalUiModel.grandTotalText,
            )
        }
    }
}

@Composable
private fun OrderTotalLine(
    modifier: Modifier = Modifier,
    uiModel: OrderTotalLineUiModel,
    inProgress: Boolean,
) {
    val textAlpha = Modifier.alpha(alpha = if (inProgress) ALPHA_50 else ONE)
    Column {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = SpaceBetween,
        ) {
            SixflagsText.S4(
                text = uiModel.label,
                textSize = TextSizeSmall,
            )
            HorizontalSpacer(weight = ONE)
            SixflagsText.S4(
                modifier = textAlpha.tag(uiModel.valueUiTag),
                text = uiModel.value,
                textSize = TextSizeSmall,
            )
        }
        uiModel.captions.forEach { caption ->
            SixflagsText.S4(
                modifier = Modifier.padding(start = SpacingXXXSmall),
                text = caption,
                textColor = Tertiary,
                textSize = TextSizeSmall,
            )
        }
    }
}

@Preview(backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun OrderTotalWidget_Preview() {
    val uiModel =
        OrderTotalUiModel(
            inProgress = false,
            error = null,
            lines =
            listOf(
                OrderTotalLineUiModel(
                    label = "Item Total",
                    value = "$45.86",
                    captions = emptyList(),
                    valueUiTag = "",
                ),
                OrderTotalLineUiModel(
                    label = "Tax",
                    value = "$2.03",
                    captions = emptyList(),
                    valueUiTag = "",
                ),
                OrderTotalLineUiModel(
                    label = "Dining Pass Credits Used",
                    value = "-$14.99",
                    captions =
                    listOf(
                        "1x Bottle of Water",
                        "1x Corn Dog",
                    ),
                    valueUiTag = "",
                ),
                OrderTotalLineUiModel(
                    label = "Member Benefits",
                    value = "-$3.80",
                    captions = emptyList(),
                    valueUiTag = "",
                ),
            ),
            grandTotalText = "$26.90",
        )
    OrderTotalWidget(orderTotalUiModel = uiModel, reload = {})
}

@Preview(backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun OrderTotalWidget_Error_Preview() {
    val uiModel =
        OrderTotalUiModel(
            inProgress = false,
            error = "Failed to load totals",
            lines = emptyList(),
            grandTotalText = "$26.90",
        )
    OrderTotalWidget(orderTotalUiModel = uiModel, reload = {})
}

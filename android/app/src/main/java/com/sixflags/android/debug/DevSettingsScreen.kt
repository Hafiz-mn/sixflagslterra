package com.sixflags.android.debug

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DropdownMenu
import androidx.compose.material.Icon
import androidx.compose.material.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sixflags.android.R
import com.sixflags.android.core.ui.components.SwitchWidget
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_50
import com.sixflags.android.core.ui.theme.ColorBorder
import com.sixflags.android.core.ui.theme.Dimens.IconDefault
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.kmp.utils.DevPark
import com.sixflags.kmp.utils.DevSettings

@Composable
fun DevSettingsScreen(
    isEnabled: Boolean,
    toggleEnabled: (Boolean) -> Unit,
    devPark: DevPark,
    setDevPark: (DevPark) -> Unit,
    environment: String?,
    setEnvironment: (String) -> Unit,
) {
    val alphaModifier = Modifier.alpha(if (isEnabled) ONE else PERCENT_50)
    Box(
        Modifier
            .fillMaxSize()
            .background(White)
            .padding(SpacingLarge),
    ) {
        LazyColumn {
            item {
                SixflagsText.H5(
                    modifier = Modifier.padding(bottom = SpacingNormal),
                    text = "Six Flags Developer Settings",
                )
            }
            item { EnableSettingsRow(isEnabled, toggleEnabled) }
            item { EnvironmentPicker(alphaModifier, environment, setEnvironment) }
            item { ParkSelector(alphaModifier, devPark, setDevPark) }
        }
    }
}

@Composable
private fun EnableSettingsRow(
    isEnabled: Boolean,
    toggleEnabled: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SpacingNormal),
    ) {
        SixflagsText.Body(
            modifier = Modifier.weight(ONE),
            text = "Enable Developer Settings",
        )
        SwitchWidget(
            checked = isEnabled,
            onCheckChange = { toggleEnabled(!isEnabled) },
        )
    }
}

@Suppress("MagicNumber")
@Composable
private fun ParkSelector(
    modifier: Modifier = Modifier,
    devPark: DevPark,
    setDevPark: (DevPark) -> Unit,
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = SpacingNormal),
    ) {
        SixflagsText.Body(
            modifier = Modifier.padding(bottom = SpacingXXXSmall),
            text = "Select a park to mock location",
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(1.dp, ColorBorder), RoundedCornerShape(RadiusLarge))
                .clickable(onClick = { isExpanded = !isExpanded })
                .padding(SpacingNormal),
            verticalAlignment = CenterVertically,
        ) {
            SixflagsText.Body(
                modifier = Modifier.weight(ONE),
                text = devPark.name,
            )
            Icon(
                modifier = Modifier
                    .size(IconDefault)
                    .rotate(90F),
                painter = painterResource(id = R.drawable.ic_carret_right),
                contentDescription = null,
            )
        }
        DropdownMenu(
            modifier = Modifier
                .height(300.dp)
                .padding(horizontal = SpacingLarge),
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
        ) {
            DevSettings.parks.forEach { park ->
                SixflagsText.Body(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SpacingNormal)
                        .clickable {
                            setDevPark(park)
                            isExpanded = false
                        },
                    text = park.name,
                )
            }
        }
    }
}

@Composable
private fun EnvironmentPicker(
    modifier: Modifier = Modifier,
    environment: String?,
    setEnvironment: (String) -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        listOf("QA", "PROD").forEach { env ->
            EnvironmentRow(
                environment = env,
                isSelected = env == environment,
                onClick = { setEnvironment(env) },
            )
        }
        VerticalSpacer(size = SpacingNormal)
    }
}

@Composable
fun EnvironmentRow(
    environment: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = CenterVertically,
    ) {
        SixflagsText.Body(
            modifier = Modifier.weight(ONE),
            text = environment,
        )
        RadioButton(
            selected = isSelected,
            onClick = onClick,
        )
    }
}

@Preview
@Composable
private fun DevSettingsScreen_Preview() {
    DevSettingsScreen(
        isEnabled = true,
        toggleEnabled = {},
        devPark = DevSettings.parks.last(),
        setDevPark = {},
        environment = "QA",
        setEnvironment = {},
    )
}

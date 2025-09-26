package com.sixflags.android.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.BottomStart
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.sixflags.android.R
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_20
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_80
import com.sixflags.android.core.ui.core.immutableListOf
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.theme.ColorBackground
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens.IconDefault
import com.sixflags.android.core.ui.theme.Dimens.IconSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ORIGIN_BURGER
import com.sixflags.kmp.core.ui.analytics.events.ParkEvents.SelectParkListViewed
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerItemIcon
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerItemIcon.BACK_ICON
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerItemIcon.EXCLAMATION
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerItemIcon.LOCATION
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerItemIcon.TICKET
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerSubItem
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerUiModel
import com.sixflags.kmp.core.ui.presentation.app.model.NavItemDestination.AWAY_FROM_PARK
import com.sixflags.kmp.core.ui.presentation.app.model.NavItemDestination.NONE
import com.sixflags.kmp.core.ui.presentation.app.model.NavItemDestination.SELECT_PARK
import org.koin.androidx.compose.get

@Composable
fun NavigationDrawer(
    drawerItems: ImmutableList<NavDrawerUiModel>,
    appVersion: String,
    closeNavDrawer: () -> Unit,
    navigateToPark: (parkId: Int) -> Unit,
    navigateToAwayFromPark: () -> Unit,
    navigateToSelectPark: () -> Unit,
    navigateToBuyPass: () -> Unit,
    openPrivacyPolicy: () -> Unit,
    openTermsOfUse: () -> Unit,
    giveFeedback: () -> Unit,
) {
    val analyticsHandler: AnalyticsHandler = get()

    Screen(
        modifier = Modifier.fillMaxSize(),
        backgroundColor = ColorPrimary,
    ) {
        val contentPadding = Modifier.padding(
            horizontal = SpacingLarge,
            vertical = SpacingXXXXXLarge,
        )
        Column(
            modifier = contentPadding.fillMaxWidth(PERCENT_80),
        ) {
            drawerItems.forEach { drawerItem ->
                DrawerItem(
                    item = drawerItem,
                    closeNavDrawer = closeNavDrawer,
                    navigateToPark = navigateToPark,
                    navigateToBuyPass = navigateToBuyPass,
                    onClick = {
                        when (drawerItem.destination) {
                            AWAY_FROM_PARK -> navigateToAwayFromPark()
                            SELECT_PARK -> {
                                analyticsHandler.logEvent(
                                    SelectParkListViewed(origin = ORIGIN_BURGER),
                                )
                                navigateToSelectPark()
                            }

                            else -> {}
                        }
                    },
                )
                ItemSeparator()
            }

            SixflagsText.Caption(
                text = stringResource(R.string.General_AppVersion, appVersion),
                textColor = White,
            )
        }
        FooterActionsRow(
            closeNavDrawer = closeNavDrawer,
            openPrivacyPolicy = openPrivacyPolicy,
            openTermsOfUse = openTermsOfUse,
            giveFeedback = giveFeedback,
        )
    }
}

@Composable
private fun DrawerItem(
    item: NavDrawerUiModel,
    closeNavDrawer: () -> Unit,
    navigateToPark: (parkId: Int) -> Unit,
    navigateToBuyPass: () -> Unit,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = if (item.destination == NONE) null else onClick),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ItemIcon(
                iconType = item.icon,
                size = IconDefault,
                onClick = { if (item.icon == BACK_ICON) closeNavDrawer() },
            )
            HorizontalSpacer(size = SpacingNormal)
            SixflagsText.H5(
                text = item.title,
                textColor = White,
            )
        }
        if (item.subItems.isNotEmpty()) {
            VerticalSpacer(size = SpacingXXLarge)
            Column(
                modifier = Modifier
                    .padding(start = SpacingXXXLarge),
            ) {
                item.subItems.forEachIndexed { index, subItem ->
                    when (subItem) {
                        is NavDrawerSubItem.Park -> {
                            ParkNavWidget(
                                item = subItem,
                                onClick = { navigateToPark(subItem.parkId) },
                            )
                            if (index != item.subItems.lastIndex) {
                                ItemSeparator()
                            }
                        }

                        is NavDrawerSubItem.Empty -> {
                            EmptyParkWidget(item = subItem)
                            if (index != item.subItems.lastIndex) {
                                ItemSeparator()
                            }
                        }

                        is NavDrawerSubItem.Action -> {
                            ParkActionWidget(
                                item = subItem,
                                onClick = navigateToBuyPass,
                            )
                            if (index != item.subItems.lastIndex) {
                                ItemSeparator()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParkNavWidget(
    item: NavDrawerSubItem.Park,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        SixflagsText.Body(
            text = item.parkName,
            textColor = White,
        )
        VerticalSpacer(size = SpacingXXXSmall)
        Row {
            ItemIcon(
                size = IconSmall,
                iconType = TICKET,
            )
            HorizontalSpacer(size = SpacingXXXXXSmall)
            SixflagsText.S4(
                text = item.captionText,
                textColor = ColorSecondary,
            )
        }
    }
}

@Composable
private fun EmptyParkWidget(item: NavDrawerSubItem.Empty) {
    SixflagsText.S4(
        text = item.text,
        textColor = White,
    )
}

@Composable
private fun ParkActionWidget(
    item: NavDrawerSubItem.Action,
    onClick: () -> Unit,
) {
    SixflagsButton.Secondary(
        modifier = Modifier.fillMaxWidth(),
        text = item.text,
        onClick = onClick,
    )
}

@Composable
private fun BoxScope.FooterActionsRow(
    closeNavDrawer: () -> Unit,
    openPrivacyPolicy: () -> Unit,
    openTermsOfUse: () -> Unit,
    giveFeedback: () -> Unit,
) {
    Column(
        modifier = Modifier
            .align(BottomStart)
            .padding(
                start = SpacingLarge,
                bottom = NavigationBarHeight + SpacingNormal,
            ),
    ) {
        SixflagsButton.Secondary(
            text = stringResource(id = R.string.NavDrawer_GiveFeedback_Label),
            onClick = {
                closeNavDrawer()
                giveFeedback()
            },
        )
        VerticalSpacer(SpacingXXLarge)
        Row {
            SixflagsText.Body(
                modifier = Modifier.clickable(
                    onClick = {
                        closeNavDrawer()
                        openPrivacyPolicy()
                    },
                ),
                text = stringResource(id = R.string.NavDrawer_PrivacyPolicy_Label),
                textColor = White,
            )
            HorizontalSpacer(size = SpacingXXXLarge)
            SixflagsText.Body(
                modifier = Modifier.clickable(
                    onClick = {
                        closeNavDrawer()
                        openTermsOfUse()
                    },
                ),
                text = stringResource(id = R.string.NavDrawer_TermsOfUse_Label),
                textColor = White,
            )
        }
    }
}

@Composable
private fun ItemIcon(
    size: Dp = IconSmall,
    iconType: NavDrawerItemIcon,
    onClick: (() -> Unit)? = null,
) {
    Icon(
        modifier = Modifier
            .size(size)
            .clickable(onClick = onClick),
        painter = painterResource(id = iconType.asDrawableRes()),
        contentDescription = null,
        tint = ColorSecondary,
    )
}

@Composable
private fun ItemSeparator() {
    VerticalSpacer(size = SpacingXXLarge)
    ColumnDivider(color = ColorBackground.copy(alpha = PERCENT_20))
    VerticalSpacer(size = SpacingXXLarge)
}

@DrawableRes
private fun NavDrawerItemIcon.asDrawableRes(): Int {
    return when (this) {
        BACK_ICON -> R.drawable.ic_back
        TICKET -> R.drawable.ic_passes
        LOCATION -> R.drawable.ic_location
        EXCLAMATION -> R.drawable.ic_exclamation
    }
}

@Preview(widthDp = 350)
@Composable
private fun NavDrawer_Preview() {
    val items = immutableListOf(
        NavDrawerUiModel("Six Flags Home", BACK_ICON, NONE, emptyList()),
        NavDrawerUiModel(
            "My Parks",
            TICKET,
            NONE,
            listOf(
                NavDrawerSubItem.Park(1, "Six Flags Texas", "3 passes"),
                NavDrawerSubItem.Action("Buy more passes"),
            ),
        ),
        NavDrawerUiModel("See All Parks", LOCATION, NONE, emptyList()),
    )
    NavigationDrawer(drawerItems = items, appVersion = "0.15.55", {}, {}, {}, {}, {}, {}, {}, {})
}

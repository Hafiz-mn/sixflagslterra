package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection.Ltr
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.TermsEvents.GuestSafetyViewIntent
import com.sixflags.kmp.core.ui.analytics.events.TermsEvents.HealthSafetyViewIntent
import com.sixflags.kmp.core.ui.analytics.events.TermsEvents.ParkPoliciesViewIntent
import com.sixflags.kmp.home.presentation.model.ParkVisitLink
import org.koin.androidx.compose.get

/**/
@Composable
fun GuidesWidget(
    parkVisitLinks: List<ParkVisitLink>,
    onLinkClicked: (String) -> Unit,
) {
    ContentWidget(
        titleText = stringResource(id = R.string.AwayFromPark_PlanVisitContent_Header),
        captionText = stringResource(id = R.string.AwayFromPark_PlanVisitContent_Caption),
    ) { contentPadding ->
        val analyticsHandler: AnalyticsHandler = get()
        val innerModifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = contentPadding.calculateLeftPadding(Ltr))
        parkVisitLinks.forEach { link ->
            VerticalSpacer(size = SpacingLarge)
            SixflagsButton.Secondary(
                modifier = innerModifier.tag(link.tag),
                text = link.labelText,
                onClick = {
                    analyticsHandler.logEvent(link.analyticsEvent)
                    onLinkClicked(link.url)
                },
            )
        }
    }
}

@Preview
@Composable
private fun GuidesWidget_Preview() {
    GuidesWidget(
        parkVisitLinks = listOf(
            ParkVisitLink(
                labelText = "Health & Safety Guide",
                url = "",
                analyticsEvent = HealthSafetyViewIntent,
                tag = "",
            ),
            ParkVisitLink(
                labelText = "Guest Safety",
                url = "null",
                analyticsEvent = GuestSafetyViewIntent,
                tag = "",
            ),
            ParkVisitLink(
                labelText = "Park Policies",
                url = "null",
                analyticsEvent = ParkPoliciesViewIntent,
                tag = "",
            ),
        ),
        onLinkClicked = {},
    )
}

package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.theme.Dimens.PaddingDefault
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.TermsEvents.AccessibilityViewIntent
import com.sixflags.kmp.home.presentation.model.AccessibilityLinks
import org.koin.androidx.compose.get

@Composable
fun ContentFooterWidget(
    modifier: Modifier = Modifier,
    isStartBlock: Boolean,
    onLinkClicked: (String) -> Unit,
    accessibilityLinks: AccessibilityLinks,
) {
    ContentWidget(
        modifier = modifier,
        roundedTopCorners = isStartBlock,
    ) {
        val analyticsHandler: AnalyticsHandler = get()

        if (!accessibilityLinks.accessibilityGuideUrl.isNullOrEmpty()) {
            AccessibilityWidget(
                onClick = {
                    analyticsHandler.logEvent(AccessibilityViewIntent)
                    onLinkClicked(accessibilityLinks.accessibilityGuideUrl!!)
                },
            )
            VerticalSpacer(size = PaddingDefault)
        }
        if (accessibilityLinks.parkVisitLinks.isNotEmpty()) {
            GuidesWidget(
                parkVisitLinks = accessibilityLinks.parkVisitLinks,
                onLinkClicked = onLinkClicked,
            )
        }
    }
}

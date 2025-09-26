@file:Suppress("UnusedPrivateProperty")

package com.sixflags.android.map.screens

// import com.github.barteksc.pdfviewer.PDFView
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.BottomEnd
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.components.DismissButton
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.PillButton
import com.sixflags.android.core.ui.components.RemoteImage
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.WayFindingButton
import com.sixflags.android.core.ui.components.WayFindingPill
import com.sixflags.android.core.ui.components.contentlist.ErrorTooltip
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_50
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_60
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_80
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.ColorBackground
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.ElevationDefault
import com.sixflags.android.core.ui.theme.Dimens.IconXLarge
import com.sixflags.android.core.ui.theme.Dimens.IconXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.LoadingCaptionTextHeight
import com.sixflags.android.core.ui.theme.Dimens.LoadingTitleTextHeight
import com.sixflags.android.core.ui.theme.Dimens.LocationCardDismissButtonXOffset
import com.sixflags.android.core.ui.theme.Dimens.MapCardItemYOffset
import com.sixflags.android.core.ui.theme.Dimens.MapLocationCardHeight
import com.sixflags.android.core.ui.theme.Dimens.MapReCenterButtonXOffset
import com.sixflags.android.core.ui.theme.Dimens.MapReCenterButtonYOffset
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.TertiaryLightBlue
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.map.R
import com.sixflags.android.map.components.MapWebView
import com.sixflags.android.map.utils.DownloadHelper
import com.sixflags.kmp.map.presentation.map.MapViewModel
import com.sixflags.kmp.map.presentation.map.model.MapAction.DeselectMarker
import com.sixflags.kmp.map.presentation.map.model.MapAction.ExitWayFinding
import com.sixflags.kmp.map.presentation.map.model.MapAction.InitiateWayFinding
import com.sixflags.kmp.map.presentation.map.model.MapAction.MarkerTapped
import com.sixflags.kmp.map.presentation.map.model.MapAction.RecenterMap
import com.sixflags.kmp.map.presentation.map.model.MapAction.UrlUpdated
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.EVENT
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.RESTAURANT
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.RIDE
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.SHOP
import com.sixflags.kmp.map.presentation.map.model.MapLocationUiModel
import com.sixflags.kmp.map.presentation.map.model.MapLocationUiModel.RichMapLocationUiModel
import com.sixflags.kmp.map.presentation.map.model.MapLocationUiModel.SimpleMapLocationUiModel
import com.sixflags.kmp.map.presentation.map.model.MapState
import com.sixflags.kmp.utils.UiTags.Map.CARD_PREVIEW
import com.sixflags.kmp.utils.UiTags.Map.FILTERS_PILL
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun MapScreen(
    viewModel: MapViewModel,
    openFilters: () -> Unit,
    openRide: (rideId: Int) -> Unit,
    openRestaurant: (restaurantId: Int) -> Unit,
    openEvent: (context: Context, eventUrl: String) -> Unit,
    openShop: (shopId: Int) -> Unit,
) {
    setStatusBarColors(isDarkIcons = true)
    val context = LocalContext.current
    val downloadHelper = remember { DownloadHelper() }
    val coroutineScope = rememberCoroutineScope()
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    var mapPdf by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(state.isPdfUrl) {
        if (state.isPdfUrl) {
            coroutineScope.launch {
                getPdfMap(
                    context = context,
                    pdfUrl = state.mapUrl,
                    downloadHelper = downloadHelper,
                ) {
                    mapPdf = it
                }
            }
        }
    }

    MapScreenContent(
        state = state,
        mapPdf = mapPdf,
        markerTapped = { url ->
            viewModel.onViewAction(MarkerTapped(url))
        },
        dismissLocationSelection = {
            viewModel.onViewAction(DeselectMarker)
        },
        openFilters = {
            viewModel.onViewAction(DeselectMarker)
            openFilters()
        },
        openRide = openRide,
        openRestaurant = openRestaurant,
        openEvent = { eventUrl ->
            openEvent(context, eventUrl)
        },
        openShop = openShop,
        onInitiateWayFinding = { mapLocation ->
            viewModel.onViewAction(
                InitiateWayFinding(
                    locationName = mapLocation.titleText,
                    locationLat = mapLocation.entrance.latitude,
                    locationLong = mapLocation.entrance.longitude,
                ),
            )
        },
        exitWayFinding = {
            viewModel.onViewAction(ExitWayFinding)
        },
        reCenterMap = {
            viewModel.onViewAction(RecenterMap)
        },
        updateUrl = { url ->
            viewModel.onViewAction(UrlUpdated(url))
        },
    )
}

private suspend fun getPdfMap(
    context: Context,
    pdfUrl: String,
    downloadHelper: DownloadHelper,
    onDownloadComplete: (File) -> Unit,
) {
    val fileNameRegex = PDF_NAME_PATTERN.toRegex()
    val fileName = fileNameRegex.find(pdfUrl)?.value ?: DEFAULT_PDF_NAME
    val map = downloadHelper.fetchFileFromCache(
        context = context,
        url = pdfUrl,
        fileName = fileName,
    )
    onDownloadComplete(map)
}

@Suppress("LongMethod", "LongParameterList", "UnusedParameter")
@Composable
private fun MapScreenContent(
    state: MapState,
    mapPdf: File?,
    markerTapped: (String) -> Unit,
    dismissLocationSelection: () -> Unit,
    openFilters: () -> Unit,
    openRide: (rideId: Int) -> Unit,
    openRestaurant: (restaurantId: Int) -> Unit,
    openEvent: (eventUrl: String) -> Unit,
    openShop: (shopId: Int) -> Unit,
    onInitiateWayFinding: (MapLocationUiModel) -> Unit,
    exitWayFinding: () -> Unit,
    reCenterMap: () -> Unit,
    updateUrl: (String) -> Unit,
) {
    Screen(backgroundColor = White) {
        if (state.isPdfUrl) {
            /*PdfViewerWidget(
                modifier = Modifier
                    .padding(top = StatusBarHeight)
                    .fillMaxSize(),
                pdf = mapPdf,
            )*/
        } else {
            MapWebView(
                modifier = Modifier
                    .padding(top = StatusBarHeight)
                    .fillMaxSize(),
                url = state.mapUrl,
                jsToInject = HIDE_MARKER_BALLOONS_JS,
                markerTapped = { markerId -> markerTapped(markerId) },
                shouldExitWayFinding = state.shouldExitWayFinding,
                updateUrl = updateUrl,
            )
        }

        if (state.showReCenterCTA) {
            RoundedIconButton(
                backgroundColor = White,
                iconRes = R.drawable.ic_my_location,
                iconTint = ColorPrimary,
                modifier = Modifier
                    .size(IconXLarge)
                    .align(BottomEnd)
                    .offset(
                        x = MapReCenterButtonXOffset,
                        y = MapReCenterButtonYOffset,
                    ),
                onClick = reCenterMap,
            )
        }

        when (val mapLocation = state.selectedMapLocation) {
            is RichMapLocationUiModel -> {
                RichLocationCard(
                    modifier = Modifier
                        .align(BottomCenter)
                        .offset(y = MapCardItemYOffset),
                    location = mapLocation,
                    onActionClick = { id ->
                        when (mapLocation.type) {
                            RIDE -> openRide(id)
                            RESTAURANT -> openRestaurant(id)
                            EVENT -> openEvent(mapLocation.url.orEmpty())
                            SHOP -> openShop(id)
                        }
                    },
                    onDismiss = dismissLocationSelection,
                    onInitiateWayFinding = onInitiateWayFinding,
                    showWayFindingCTA = state.showWayFindingCTA,
                )
            }

            is SimpleMapLocationUiModel -> {
                SimpleLocationCard(
                    modifier = Modifier
                        .align(BottomCenter)
                        .offset(y = MapCardItemYOffset),
                    location = mapLocation,
                    onDismiss = dismissLocationSelection,
                    onInitiateWayFinding = onInitiateWayFinding,
                    showWayFindingCTA = state.showWayFindingCTA,
                )
            }

            else -> {
                if (state.selectionInProgress) {
                    LocationLoadingCard(
                        modifier = Modifier
                            .align(BottomCenter)
                            .offset(y = MapCardItemYOffset),
                    )
                }
            }
        }

        if (state.errorMessage != null) {
            ErrorTooltip(
                text = state.errorMessage!!,
                onRetry = null,
                modifier = Modifier
                    .align(BottomCenter)
                    .offset(y = MapCardItemYOffset)
                    .padding(horizontal = SpacingLarge),
            )
        }

        if (state.isWayFindingMode) {
            ExitWayFindingButton(
                modifier = Modifier
                    .align(TopEnd)
                    .padding(
                        top = ToolbarHeightCollapsed + SpacingXXXXLarge,
                        end = SpacingLarge,
                    ),
                exitWayFinding = exitWayFinding,
            )
        }

        if (state.displayFiltersPill) {
            FiltersButton(
                text = state.filtersPillText,
                modifier = Modifier
                    .align(TopCenter)
                    .padding(top = StatusBarHeight + SpacingXXXLarge),
                onClick = openFilters,
            )
        }
    }
}
// Removing due to not compatible with 16 kb requirement and also this Mapview is not used anymore
/*@SuppressLint("InflateParams")
@Composable
private fun PdfViewerWidget(
    modifier: Modifier = Modifier,
    pdf: File?,
) {
    if (pdf != null && pdf.exists()) {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                LayoutInflater.from(context)
                    .inflate(R.layout.view_pdf, null, false)
                    .findViewById<PDFView>(R.id.pdfView)
            },
            update = { pdfView ->
                pdfView.maxZoom = PDF_MAX_ZOOM_LEVEL
                pdfView.fromFile(pdf).load()
            },
        )
    } else {
        Box(modifier = modifier.shimmerBackground())
    }
}*/

@Composable
private fun ExitWayFindingButton(
    modifier: Modifier = Modifier,
    exitWayFinding: () -> Unit,
) {
    RoundedIconButton(
        modifier = modifier,
        iconRes = R.drawable.ic_close,
        backgroundColor = PrimaryNavyBlue,
        iconTint = White,
        onClick = exitWayFinding,
    )
}

@Composable
private fun FiltersButton(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit,
) {
    PillButton(
        modifier = modifier.tag(FILTERS_PILL),
        onClick = onClick,
        backgroundColor = TertiaryLightBlue,
    ) {
        Row(
            verticalAlignment = CenterVertically,
        ) {
            SixflagsText.Button(
                text = text,
                textColor = PrimaryNavyBlue,
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_carret_right),
                contentDescription = null,
                tint = PrimaryNavyBlue,
            )
        }
    }
}

@Composable
private fun RichLocationCard(
    modifier: Modifier = Modifier,
    location: RichMapLocationUiModel,
    onActionClick: (Int) -> Unit,
    onDismiss: () -> Unit,
    showWayFindingCTA: Boolean,
    onInitiateWayFinding: (MapLocationUiModel) -> Unit,
) {
    LocationCard(
        modifier = modifier,
        onDismiss = onDismiss,
        content = {
            RichLocationCardContent(
                location = location,
            )
            VerticalSpacer(SpacingXXXSmall)
        },
        actions = {
            RichLocationCardActions(
                location = location,
                onActionClick = onActionClick,
                showWayFindingCTA = showWayFindingCTA,
                onInitiateWayFinding = onInitiateWayFinding,
            )
        },
    )
}

@Composable
private fun RichLocationCardContent(
    modifier: Modifier = Modifier,
    location: RichMapLocationUiModel,
) {
    Row(modifier = modifier) {
        RemoteImage(
            imageUrl = location.imageUrl,
            modifier = Modifier
                .clip(RoundedCornerShape(RadiusLarge))
                .size(IconXXXLarge),
        )
        HorizontalSpacer(SpacingNormal)
        Column(
            modifier = Modifier.weight(ONE),
        ) {
            if (location.captionText.isNotEmpty()) {
                SixflagsText.BodySemiBold(
                    text = location.captionText,
                    maxLines = 1,
                    textSize = TextSizeSmall,
                    textColor = Tertiary,
                )
            }
            VerticalSpacer(SpacingXXXSmall)
            SixflagsText.S5(
                text = location.titleText,
                maxLines = 2,
                textColor = PrimaryNavyBlue,
                modifier = Modifier.padding(end = SpacingNormal),
            )
            if (location.subtitleText.isNotEmpty()) {
                VerticalSpacer(SpacingXXXXSmall)
                SixflagsText.H6(
                    text = location.subtitleText,
                    textColor = Tertiary,
                    textSize = TextSizeSmall,
                )
            }
        }
    }
}

@Composable
private fun RichLocationCardActions(
    modifier: Modifier = Modifier,
    location: RichMapLocationUiModel,
    onActionClick: (Int) -> Unit,
    showWayFindingCTA: Boolean,
    onInitiateWayFinding: (MapLocationUiModel) -> Unit,
) {
    val ctaText = when (location.type) {
        RIDE -> stringResource(id = R.string.Common_ViewRide_Label)
        RESTAURANT -> stringResource(id = R.string.Common_ViewMenu_Label)
        EVENT -> stringResource(id = R.string.Common_ViewEvent_Label)
        SHOP -> stringResource(id = R.string.Common_ViewShop_Label)
    }

    Row(modifier = modifier) {
        SixflagsButton.Primary(
            text = ctaText,
            onClick = { onActionClick(location.id) },
            modifier = Modifier.weight(PERCENT_80),
        )
        if (showWayFindingCTA) {
            HorizontalSpacer(SpacingXXXSmall)
            WayFindingPill(onClick = { onInitiateWayFinding(location) })
        }
    }
}

@Composable
private fun SimpleLocationCard(
    modifier: Modifier = Modifier,
    location: SimpleMapLocationUiModel,
    showWayFindingCTA: Boolean,
    onInitiateWayFinding: (MapLocationUiModel) -> Unit,
    onDismiss: () -> Unit,
) {
    LocationCard(
        modifier = modifier,
        onDismiss = onDismiss,
        content = {
            SimpleLocationCardContent(
                location = location,
            )
        },
        actions = {
            if (showWayFindingCTA) {
                WayFindingButton(onClick = { onInitiateWayFinding(location) })
            }
        },
    )
}

@Composable
private fun SimpleLocationCardContent(
    modifier: Modifier = Modifier,
    location: SimpleMapLocationUiModel,
) {
    Row(
        modifier = modifier.padding(vertical = SpacingNormal),
        verticalAlignment = CenterVertically,
    ) {
        RemoteImage(
            imageUrl = location.imageUrl,
            modifier = Modifier
                .size(IconXLarge)
                .clip(RoundedCornerShape(RadiusLarge)),
        )
        HorizontalSpacer(SpacingNormal)
        SixflagsText.S5(
            text = location.titleText,
            maxLines = 2,
            textColor = PrimaryNavyBlue,
            modifier = Modifier.weight(ONE),
        )
    }
}

@Composable
private fun LocationCard(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    actions: @Composable ColumnScope.() -> Unit,
) {
    Card(
        backgroundColor = White,
        elevation = ElevationDefault,
        shape = RoundedCornerShape(RadiusLarge),
        modifier = modifier
            .tag(CARD_PREVIEW)
            .fillMaxWidth()
            .padding(horizontal = SpacingLarge),
    ) {
        Box {
            DismissButton(
                modifier = Modifier
                    .align(TopEnd)
                    .offset(
                        x = LocationCardDismissButtonXOffset,
                        y = SpacingXXXSmall,
                    ),
                onDismiss = onDismiss,
            )
            Column(
                modifier = Modifier.padding(SpacingLarge),
            ) {
                content()
                actions()
            }
        }
    }
}

@Suppress("LongMethod")
@Composable
private fun LocationLoadingCard(
    modifier: Modifier = Modifier,
) {
    val textShape = RoundedCornerShape(PERCENT_HALF)
    Card(
        elevation = ElevationDefault,
        modifier = modifier
            .padding(horizontal = SpacingLarge)
            .height(MapLocationCardHeight),
        shape = RoundedCornerShape(RadiusLarge),
        backgroundColor = ColorBackground,
    ) {
        Column(
            modifier = Modifier.padding(SpacingLarge),
        ) {
            Row {
                Box(
                    modifier = Modifier
                        .size(IconXXXLarge)
                        .clip(RoundedCornerShape(RadiusLarge))
                        .shimmerBackground(),
                )
                HorizontalSpacer(SpacingNormal)
                Column(
                    modifier = Modifier.weight(ONE),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(PERCENT_60)
                            .padding(start = SpacingLarge)
                            .height(LoadingCaptionTextHeight)
                            .shimmerBackground(textShape),
                    )
                    VerticalSpacer(SpacingXXXXSmall)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(PERCENT_80)
                            .padding(start = SpacingLarge)
                            .height(LoadingTitleTextHeight)
                            .shimmerBackground(textShape),
                    )
                    VerticalSpacer(SpacingXXXXSmall)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(PERCENT_50)
                            .padding(start = SpacingLarge)
                            .height(LoadingCaptionTextHeight)
                            .shimmerBackground(textShape),
                    )
                }
            }
            VerticalSpacer(SpacingXXXSmall)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(CenterHorizontally)
                    .height(ButtonHeight)
                    .shimmerBackground(textShape),
            )
        }
    }
}

private val HIDE_MARKER_BALLOONS_JS = """
    javascript:(function() { 
        var node = document.createElement('style');

        node.type = 'text/css';
        node.innerHTML = '#balloon-wrapper {
            display: none !important;
        }
        
        #turn-by-turn .top-bar {
            display: none !important;
        }';

        document.head.appendChild(node);
    })()
""".trimIndent()

private const val PDF_NAME_PATTERN = "[^/]*$"
private const val DEFAULT_PDF_NAME = "sf-park-map.pdf"
private const val PDF_MAX_ZOOM_LEVEL = 6F

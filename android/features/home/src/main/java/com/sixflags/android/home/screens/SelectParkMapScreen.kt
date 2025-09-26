package com.sixflags.android.home.screens

import android.content.Context
import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.BottomStart
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.DismissButton
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.core.UiConstants.MAP_DEFAULT_ZOOM
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.ElevationDefault
import com.sixflags.android.core.ui.theme.Dimens.IconLarge
import com.sixflags.android.core.ui.theme.Dimens.IconXLarge
import com.sixflags.android.core.ui.theme.Dimens.MAP_ZOOM_SMALL
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.home.components.ParkListItemWidget
import com.sixflags.kmp.home.presentation.selectpark.map.SelectParkMapViewModel
import com.sixflags.kmp.home.presentation.selectpark.map.model.SelectParkMapAction.ClearSelectedPark
import com.sixflags.kmp.home.presentation.selectpark.map.model.SelectParkMapAction.ExplorePark
import com.sixflags.kmp.home.presentation.selectpark.map.model.SelectParkMapAction.SelectPark
import com.sixflags.kmp.home.presentation.selectpark.map.model.SelectParkMapState
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.SelectParkUiModel
import kotlinx.coroutines.launch

@Composable
fun SelectParkMapScreen(
    viewModel: SelectParkMapViewModel,
    navigateBack: () -> Unit,
    shouldReplaceStack: Boolean,
    onParkSelected: (parkId: Int) -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    setStatusBarColors(isDarkIcons = true)
    SelectParkMapScreenContent(
        state = state,
        navigateBack = navigateBack,
        selectPark = { park ->
            viewModel.onViewAction(SelectPark(park))
        },
        clearSelectedPark = { viewModel.onViewAction(ClearSelectedPark) },
        explorePark = { park ->
            if (shouldReplaceStack) {
                viewModel.onViewAction(ExplorePark(park))
            } else {
                onParkSelected(park.parkId)
            }
        },
    )
}

@Suppress("MagicNumber", "LongMethod")
@Composable
private fun SelectParkMapScreenContent(
    state: SelectParkMapState,
    navigateBack: () -> Unit,
    selectPark: (SelectParkUiModel) -> Unit,
    clearSelectedPark: () -> Unit,
    explorePark: (SelectParkUiModel) -> Unit,
) {
    val context = LocalContext.current
    val locationIsKnown = state.userLocation != null

    val myPos =
        if (locationIsKnown) {
            LatLng(state.userLocation!!.latitude, state.userLocation!!.longitude)
        } else {
            // Use the USA's coordinates if user's location is unknown
            LatLng(37.09, -97.71)
        }

    val cameraState =
        rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(myPos, MAP_ZOOM_SMALL)
        }

    Box {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            properties =
            MapProperties(
                isMyLocationEnabled = locationIsKnown,
            ),
            uiSettings =
            MapUiSettings(
                compassEnabled = false,
                indoorLevelPickerEnabled = false,
                mapToolbarEnabled = false,
                myLocationButtonEnabled = false,
                rotationGesturesEnabled = false,
                tiltGesturesEnabled = false,
                zoomControlsEnabled = false,
            ),
            contentPadding = PaddingValues(bottom = NavigationBarHeight),
            cameraPositionState = cameraState,
            onMapClick = { clearSelectedPark() },
        ) {
            state.parks.forEach { park ->
                if (park is SelectParkUiModel) {
                    val selected = park.parkId == state.selectedPark?.parkId
                    Marker(
                        state = MarkerState(LatLng(park.latitude, park.longitude)),
                        icon = context.parkMarkerIcon(selected, park.isWaterPark),
                        onClick = {
                            selectPark(park)
                            true
                        },
                    )
                }
            }
        }

        MapIcon(
            size = IconLarge,
            align = TopEnd,
            iconRes = R.drawable.ic_close,
            onClick = navigateBack,
        )
        val scope = rememberCoroutineScope()

        // Show my location button only if user has granted location permission
        if (locationIsKnown) {
            MapIcon(
                size = IconXLarge,
                align = BottomStart,
                iconRes = R.drawable.ic_my_location,
                onClick = {
                    val pos = CameraPosition.fromLatLngZoom(myPos, MAP_DEFAULT_ZOOM)
                    scope.launch {
                        cameraState.animate(CameraUpdateFactory.newCameraPosition(pos))
                    }
                },
            )
        }

        if (state.selectedPark != null) {
            // Show park preview when a park is selected
            Box(
                modifier =
                Modifier
                    .align(BottomCenter)
                    .padding(
                        bottom = NavigationBarHeight + SpacingXXXSmall,
                        start = SpacingLarge,
                        end = SpacingLarge,
                    )
                    .clip(RoundedCornerShape(RadiusLarge))
                    .background(color = White),
            ) {
                Column {
                    ParkListItemWidget(park = state.selectedPark!!)
                    SixflagsButton.Primary(
                        text = stringResource(id = R.string.ParkCard_ExplorePark),
                        onClick = { explorePark(state.selectedPark!!) },
                        modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = SpacingLarge),
                    )
                    VerticalSpacer(size = SpacingNormal)
                }
                DismissButton(
                    modifier =
                    Modifier
                        .align(TopEnd)
                        .padding(top = SpacingXXXSmall, end = SpacingXXXSmall),
                    onDismiss = clearSelectedPark,
                )
            }
        }
    }
}

@Composable
private fun BoxScope.MapIcon(
    size: Dp,
    align: Alignment,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
) {
    RoundedIconButton(
        modifier =
        Modifier
            .align(align)
            .systemBarsPadding()
            .padding(SpacingLarge)
            .shadow(elevation = ElevationDefault, shape = RoundedCornerShape(PERCENT_HALF))
            .size(size),
        backgroundColor = White,
        iconTint = ColorPrimary,
        iconRes = iconRes,
        onClick = onClick,
    )
}

private fun Context.parkMarkerIcon(
    isSelected: Boolean,
    isWaterPark: Boolean,
): BitmapDescriptor? {
    val drawableRes =
        when {
            isSelected && isWaterPark -> R.drawable.ic_water_park_active
            isWaterPark -> R.drawable.ic_water_park
            isSelected && !isWaterPark -> R.drawable.ic_theme_park_active
            else -> R.drawable.ic_theme_park
        }
    return bitmapFromVector(this, drawableRes)
}

private fun bitmapFromVector(
    context: Context,
    drawableRes: Int,
): BitmapDescriptor? {
    val drawable = ContextCompat.getDrawable(context, drawableRes) ?: return null
    drawable.setBounds(0, 0, drawable.intrinsicWidth, drawable.intrinsicHeight)
    val bitmap =
        Bitmap.createBitmap(
            drawable.intrinsicWidth,
            drawable.intrinsicHeight,
            Bitmap.Config.ARGB_8888,
        )

    val canvas = android.graphics.Canvas(bitmap)
    drawable.draw(canvas)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

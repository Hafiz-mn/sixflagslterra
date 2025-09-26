package com.sixflags.android.passes.screens

import android.Manifest.permission.CAMERA
import android.util.Size
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign.Companion.Center
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.sixflags.android.core.ui.components.AlertDialog
import com.sixflags.android.core.ui.components.PillButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_30
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_80
import com.sixflags.android.core.ui.core.UiConstants.CARD_FLIP_CAMERA_DISTANCE
import com.sixflags.android.core.ui.core.UiConstants.DEGREES_0
import com.sixflags.android.core.ui.core.UiConstants.DEGREES_90
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.OneDp
import com.sixflags.android.core.ui.theme.Dimens.SCAN_AREA_ASPECT_RATIO
import com.sixflags.android.core.ui.theme.Dimens.ScanAreaTopPadding
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.passes.R
import com.sixflags.android.passes.components.AddPassFailWidget
import com.sixflags.android.passes.components.AddPassSuccessWidget
import com.sixflags.android.passes.components.BarcodeInputWidget
import com.sixflags.android.passes.components.CameraPreview
import com.sixflags.android.passes.components.NameInputModalContent
import com.sixflags.android.passes.components.ScanPassBottomModel
import com.sixflags.android.passes.components.ScanPassToolbar
import com.sixflags.android.passes.model.ScanArea
import com.sixflags.android.passes.utils.BarcodeAnalyzer
import com.sixflags.kmp.passes.presentation.scan.ScanPassViewModel
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.BarcodeDetected
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.CancelUpdatePass
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.ConfirmPass
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.ConfirmUpdatePass
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.ContinueToPark
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.RestartScan
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.SetBarcode
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.SetName
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.ToggleBarcodeScanner
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassDialogState
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassDialogState.AddPassFail
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassDialogState.AddPassSuccess
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassDialogState.Hidden
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassDialogState.NameInput
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassState
import com.sixflags.kmp.utils.UiTags
import com.sixflags.kmp.utils.UiTags.UploadPass.CAMERA_SCAN_AREA
import kotlinx.coroutines.launch
import androidx.compose.ui.geometry.Size as GeometrySize

@Composable
fun ScanPassScreen(
    viewModel: ScanPassViewModel,
    navigateToLookupPass: () -> Unit,
    navigateBack: () -> Unit,
    navigateToSelectPark: () -> Unit,
) {
    setStatusBarColors(isDarkIcons = false)
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    ScanPassScreenContent(
        state = state,
        onBarcodeDetected = { barcode ->
            viewModel.onViewAction(BarcodeDetected(barcode))
        },
        onToggleBarcodeClicked = {
            viewModel.onViewAction(ToggleBarcodeScanner)
        },
        onBarcodeEntered = { barcode ->
            viewModel.onViewAction(SetBarcode(barcode))
        },
        onNameEntered = { name ->
            viewModel.onViewAction(SetName(name))
        },
        onConfirmPass = {
            viewModel.onViewAction(ConfirmPass)
        },
        onAddNewPass = {
            viewModel.onViewAction(RestartScan)
        },
        onContinueToPark = {
            viewModel.onViewAction(ContinueToPark)
        },
        confirmUpdatePass = {
            viewModel.onViewAction(ConfirmUpdatePass)
        },
        cancelUpdatePass = {
            viewModel.onViewAction(CancelUpdatePass)
        },
        onLookupPass = navigateToLookupPass,
        navigateBack = navigateBack,
        navigateToSelectPark = navigateToSelectPark,
    )
}

@OptIn(ExperimentalPermissionsApi::class)
@Suppress("MagicNumber", "LongMethod", "LongParameterList")
@Composable
private fun ScanPassScreenContent(
    state: ScanPassState,
    onBarcodeDetected: (String) -> Unit,
    onToggleBarcodeClicked: () -> Unit,
    onBarcodeEntered: (String) -> Unit,
    onNameEntered: (String) -> Unit,
    onLookupPass: () -> Unit,
    onConfirmPass: () -> Unit,
    onAddNewPass: () -> Unit,
    onContinueToPark: () -> Unit,
    navigateBack: () -> Unit,
    navigateToSelectPark: () -> Unit,
    confirmUpdatePass: () -> Unit,
    cancelUpdatePass: () -> Unit,
) {
    val softKeyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val (scanArea, setScanArea) = remember { mutableStateOf(ScanArea.Default) }
    val cameraPermissionState = rememberPermissionState(permission = CAMERA)
    val scannerIsActive: Boolean = !state.shouldDisplayBarcodeInput
    val barcodeInputRotation by animateFloatAsState(
        targetValue = if (scannerIsActive) DEGREES_90 else DEGREES_0,
        animationSpec = tween(),
    )
    var previewActive by remember { mutableStateOf(true) }

    LaunchedEffect(state.shouldDisplayBarcodeInput) {
        if (state.shouldDisplayBarcodeInput) {
            focusRequester.requestFocus()
        } else {
            focusManager.clearFocus()
        }
    }

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    LaunchedEffect(state.shouldNavigateBack) {
        if (state.shouldNavigateBack) {
            navigateBack()
        }
    }

    if (state.shouldDisplayUpdatePassDialog) {
        UpdatePassDialog(
            onConfirm = confirmUpdatePass,
            onCancel = {
                previewActive = true
                cancelUpdatePass()
            },
        )
    }

    Screen(
        backgroundColor = Black,
    ) {
        if (cameraPermissionState.status.isGranted) {
            CameraBackground(
                shouldBind = previewActive,
                scanArea = scanArea,
                onBarcodeDetected = { barcode ->
                    previewActive = false
                    onBarcodeDetected(barcode)
                },
            )
        }
        CameraOverlayWidget(scanArea = scanArea)
        Column(
            modifier =
            Modifier
                .fillMaxWidth()
                .padding(bottom = NavigationBarHeight),
            horizontalAlignment = CenterHorizontally,
        ) {
            ScanPassToolbar(
                navigateBack = navigateBack,
            )
            VerticalSpacer(size = ScanAreaTopPadding)
            Box {
                // Acts as a placeholder in order to measure the area where scanning should be detected
                ScanAreaWidget(onGloballyPositioned = setScanArea)
                BarcodeInputWidget(
                    modifier =
                    Modifier
                        .graphicsLayer {
                            rotationX = barcodeInputRotation
                            cameraDistance = CARD_FLIP_CAMERA_DISTANCE * density
                        }
                        .tag(CAMERA_SCAN_AREA),
                    text = state.barcodeInput,
                    onTextChange = onBarcodeEntered,
                    isCtaEnabled = state.enableContinueCta,
                    focusRequester = focusRequester,
                    onSubmit = {
                        softKeyboard?.hide()
                        onBarcodeDetected(state.barcodeInput)
                    },
                )
            }

            if (state.shouldDisplayLookupScreenButton) {
                VerticalSpacer(size = SpacingLarge)
                SixflagsButton.Secondary(
                    text = stringResource(id = R.string.ScanPass_LookupPass_CTA),
                    onClick = onLookupPass,
                )
            }

            VerticalSpacer(size = SpacingNormal)
            PillButton(
                modifier = Modifier.animateContentSize(),
                onClick = onToggleBarcodeClicked,
                backgroundColor = Transparent,
                border = BorderStroke(OneDp, White.copy(alpha = ALPHA_30)),
                content = {
                    SixflagsText.Button(
                        text = state.pillText,
                        textColor = White,
                    )
                },
            )
        }
        ScanPassBottomDialog(
            dialogState = state.scanPassDialogState,
            scanArea = scanArea,
            onAddNewPass = {
                previewActive = true
                onAddNewPass()
            },
            onNameEntered = onNameEntered,
            onConfirmPass = onConfirmPass,
            onContinueToPark = onContinueToPark,
            onLookupPass = onLookupPass,
            navigateToSelectPark = navigateToSelectPark,
        )
    }
}

@Composable
private fun BoxScope.ScanPassBottomDialog(
    dialogState: ScanPassDialogState,
    scanArea: ScanArea,
    onAddNewPass: () -> Unit,
    onNameEntered: (String) -> Unit,
    onConfirmPass: () -> Unit,
    onLookupPass: () -> Unit,
    onContinueToPark: () -> Unit,
    navigateToSelectPark: () -> Unit,
) {
    AnimatedVisibility(
        modifier = Modifier.align(BottomCenter),
        visible = dialogState !is Hidden,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
    ) {
        ScanPassBottomModel(scanArea = scanArea) {
            AnimatedVisibility(
                visible = dialogState is AddPassSuccess,
                enter = slideInHorizontally(initialOffsetX = { it * 2 }),
                exit = slideOutHorizontally(),
            ) {
                AddPassSuccessWidget(
                    successTitle = (dialogState as? AddPassSuccess)?.passName.orEmpty(),
                    successSubtitle = stringResource(id = R.string.ScanPass_Content_HasBeenAdded),
                    onAddClicked = onAddNewPass,
                    onContinueToParkClicked = onContinueToPark,
                )
            }
            AnimatedVisibility(
                visible = dialogState is NameInput,
                // We don't want an enter transition as this should appear immediately
                enter = fadeIn(animationSpec = tween(0)),
                exit = fadeOut(),
            ) {
                NameInputModalContent(
                    nameText = (dialogState as? NameInput)?.name.orEmpty(),
                    onNameTextChange = onNameEntered,
                    onConfirmPassClick = onConfirmPass,
                    isLoading = (dialogState as? NameInput)?.inProgress ?: false,
                    onLookupClicked = onLookupPass,
                )
            }
            AnimatedVisibility(
                visible = dialogState is AddPassFail,
                enter = slideInHorizontally(initialOffsetX = { it * 2 }),
                exit = slideOutHorizontally(),
            ) {
                AddPassFailWidget(
                    title = stringResource(id = R.string.General_Error),
                    caption = (dialogState as? AddPassFail)?.reason.orEmpty(),
                    onPurchasePassClicked = navigateToSelectPark,
                    onTryAgainClicked = onAddNewPass,
                )
            }
        }
    }
}

/**
 * A Box used to represent an area of the screen where barcode detecting should be permitted. Does
 * not draw any UI components, but once measured the [onGloballyPositioned] callback is invoked
 * with the [ScanArea] on the screen which this component takes up.
 */
@Composable
private fun ScanAreaWidget(onGloballyPositioned: (ScanArea) -> Unit) {
    Box(
        modifier =
        Modifier
            .padding(horizontal = SpacingLarge)
            .fillMaxWidth()
            .aspectRatio(SCAN_AREA_ASPECT_RATIO)
            .onGloballyPositioned { coords ->
                // Once view has been measured, update the [scanArea] property so we have the
                // offset and size of this accepted scan area on the screen.
                val offset = coords.positionInRoot()
                onGloballyPositioned(
                    ScanArea(offset, Size(coords.size.width, coords.size.height)),
                )
            },
    )
}

@Stable
@Composable
private fun CameraBackground(
    shouldBind: Boolean,
    scanArea: ScanArea,
    onBarcodeDetected: (String) -> Unit,
) {
    val context = LocalContext.current
    val cameraProvider = remember { ProcessCameraProvider.getInstance(context) }
    val preview = remember { Preview.Builder().build() }
    val coroutineScope = rememberCoroutineScope()
    val screenSize =
        with(LocalDensity.current) {
            Size(
                LocalConfiguration.current.screenWidthDp.dp.roundToPx(),
                LocalConfiguration.current.screenHeightDp.dp.roundToPx(),
            )
        }
    val barcodeAnalyzer: BarcodeAnalyzer =
        remember {
            BarcodeAnalyzer(
                scope = coroutineScope,
                screenSize = screenSize,
            )
        }
    CameraPreview(
        shouldBindPreview = shouldBind,
        cameraProviderFuture = cameraProvider,
        preview = preview,
        onCameraLoadFailed = {},
        imageAnalyzer = barcodeAnalyzer,
    )

    LaunchedEffect(scanArea) {
        // Retrieves the accepted [ScanArea] of the screen, so that recognised barcodes can be
        // filtered by images that are detected within this region.
        coroutineScope.launch {
            barcodeAnalyzer.barcodesFlow(scanArea).collect { barcode ->
                cameraProvider.get().unbind(preview)
                onBarcodeDetected(barcode)
            }
        }
    }

    DisposableEffect(cameraProvider) {
        onDispose { cameraProvider.get().unbindAll() }
    }
}

@Composable
private fun CameraOverlayWidget(scanArea: ScanArea) {
    // This is a full screen canvas which draws the semi transparent background, without
    // the scan area (i.e leaving it fully transparent)
    Canvas(
        modifier = Modifier.fillMaxSize(),
        onDraw = {
            val path =
                Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect =
                            Rect(
                                offset = scanArea.offset,
                                size =
                                GeometrySize(
                                    width = scanArea.size.width.toFloat(),
                                    height = scanArea.size.height.toFloat(),
                                ),
                            ),
                            cornerRadius =
                            CornerRadius(
                                x = SpacingLarge.toPx(),
                                y = SpacingLarge.toPx(),
                            ),
                        ),
                    )
                }
            clipPath(
                path = path,
                clipOp = ClipOp.Difference,
            ) {
                drawRect(SolidColor(Black.copy(ALPHA_80)))
            }
        },
    )
}

@Composable
private fun UpdatePassDialog(
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        showCloseIcon = false,
        title = {
            SixflagsText.H5(
                text = stringResource(id = R.string.ScanPass_Alert_UpdatePass),
                textAlign = Center,
            )
        },
        primaryAction = {
            SixflagsButton.Primary(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .tag(UiTags.Onboarding.CONTINUE_CTA),
                text = stringResource(id = R.string.General_Action_Proceed),
                onClick = onConfirm,
            )
        },
        secondaryAction = {
            SixflagsButton.Secondary(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .tag(UiTags.Checkout.CANCEL_REMOVE_ITEM),
                text = stringResource(id = R.string.Action_Cancel),
                onClick = onCancel,
            )
        },
        onDismissed = onCancel,
    )
}

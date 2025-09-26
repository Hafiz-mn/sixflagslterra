package com.sixflags.android.passes.components

import android.util.Size
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageAnalysis.Analyzer
import androidx.camera.core.ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.camera.view.PreviewView.ScaleType.FILL_CENTER
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.common.util.concurrent.ListenableFuture
import com.sixflags.android.core.ui.R

@Composable
fun CameraPreview(
    shouldBindPreview: Boolean,
    cameraProviderFuture: ListenableFuture<ProcessCameraProvider>,
    preview: Preview,
    onCameraLoadFailed: () -> Unit,
    imageAnalyzer: Analyzer? = null,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        factory = { context ->
            PreviewView(context).apply {
                setBackgroundColor(ContextCompat.getColor(context, R.color.black))
                scaleType = FILL_CENTER
                layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            }
        },
        update = { previewView ->
            preview.setSurfaceProvider(previewView.surfaceProvider)
            val cameraSelector = CameraSelector.Builder()
                .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                .build()
            // If we have an [imageAnalyzer] then generate an imageAnalysis use case
            // to pass to the camera provider.
            val imageAnalysis = imageAnalyzer?.let { analyzer ->
                ImageAnalysis.Builder()
                    .setTargetResolution(Size(previewView.width, previewView.height))
                    .setBackpressureStrategy(STRATEGY_KEEP_ONLY_LATEST)
                    .build().apply {
                        setAnalyzer(ContextCompat.getMainExecutor(previewView.context!!), analyzer)
                    }
            }
            if (shouldBindPreview) {
                try {
                    val cameraUseCases = listOfNotNull(preview, imageAnalysis)
                    cameraProviderFuture.addListener(
                        {
                            with(cameraProviderFuture.get()) {
                                // Recommended as per google codelabs
                                // https://developer.android.com/codelabs/camerax-getting-started#3
                                unbindAll()
                                @Suppress("SpreadOperator")
                                bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    *cameraUseCases.toTypedArray(),
                                )
                            }
                        },
                        ContextCompat.getMainExecutor(previewView.context!!),
                    )
                } catch (e: Exception) {
                    when (e) {
                        // when the camera is unable to be resolved for the required use case.
                        is IllegalStateException -> onCameraLoadFailed()
                        else -> throw e
                    }
                }
            }
        },
    )
}

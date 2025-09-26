package com.sixflags.android.passes.utils

import android.util.Size
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODABAR
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODE_128
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODE_39
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODE_93
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_EAN_13
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_EAN_8
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_ITF
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_QR_CODE
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_UPC_A
import com.google.mlkit.vision.barcode.common.Barcode.FORMAT_UPC_E
import com.google.mlkit.vision.common.InputImage
import com.sixflags.android.passes.model.ScaleBarcode
import com.sixflags.android.passes.model.ScanArea
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * An implementation of [ImageAnalysis.Analyzer] used to analyze frames received from a PreviewView
 * to attempt to detect barcodes within each frame. Barcode detection is done via MLKit using the
 * [BarcodeScanning] client.
 *
 * Each barcode detected is emitted via a [barcodesChannel] a [Flow] of [Barcode] which can be consumed
 * by a caller.
 */
@OptIn(ExperimentalGetImage::class)
class BarcodeAnalyzer(
    private val scope: CoroutineScope,
    private val screenSize: Size,
) : ImageAnalysis.Analyzer {

    private val barcodeScanner: BarcodeScanner = BarcodeScanning.getClient(barcodeScanningOptions)
    private val barcodesChannel = MutableSharedFlow<ScaleBarcode>()

    override fun analyze(imageProxy: ImageProxy) {
        // If we do not have an image, then don't perform any operation
        if (imageProxy.image != null) {
            val inputImage = InputImage.fromMediaImage(
                imageProxy.image!!,
                imageProxy.imageInfo.rotationDegrees,
            )
            val scale = screenSize.height / inputImage.width.toFloat()
            // Attempts to retrieve any barcodes from the image
            barcodeScanner.process(inputImage)
                .addOnCompleteListener { taskResult ->
                    if (taskResult.isSuccessful) {
                        onBarcodesDetected(taskResult.result.orEmpty(), scale)
                    }
                    imageProxy.close()
                }
        }
    }

    fun barcodesFlow(scanArea: ScanArea): Flow<String> {
        return barcodesChannel
            .filter { scaleBarcode -> scaleBarcode.isInBounds(scanArea) }
            .map { it.barcode.rawValue.orEmpty() }
            .distinctUntilChanged()
    }

    private fun onBarcodesDetected(barcodes: List<Barcode>, scale: Float) {
        if (barcodes.isNotEmpty()) {
            scope.launch {
                val barcode = barcodes.first()
                barcodesChannel.emit(ScaleBarcode(barcode, scale))
            }
        }
    }

    /**
     * Validates if the [ScaleBarcode.barcode] detected is within the [scanArea] provided, taking
     * into account the [ScaleBarcode.scale] of the image.
     */
    private fun ScaleBarcode.isInBounds(scanArea: ScanArea): Boolean {
        return barcode.boundingBox?.run {
            // Top of the barcode boundingBox is within the ScanArea top line
            top * scale > scanArea.offset.y &&
                // Bottom of the barcode boundingBox is within the ScanArea bottom line
                bottom * scale < scanArea.offset.y + scanArea.size.height &&
                // Left of the barcode boundingBox is within the ScanArea left line
                left > scanArea.offset.x &&
                // Right of the barcode boundingBox is within the ScanArea right line
                right < scanArea.offset.y + scanArea.size.width
        } ?: false
    }
}

/* Accepted list of barcode types */
private val barcodeScanningOptions: BarcodeScannerOptions = BarcodeScannerOptions.Builder()
    .setBarcodeFormats(
        FORMAT_CODE_128,
        FORMAT_CODE_39,
        FORMAT_CODE_93,
        FORMAT_CODABAR,
        FORMAT_EAN_13,
        FORMAT_EAN_8,
        FORMAT_ITF,
        FORMAT_UPC_A,
        FORMAT_UPC_E,
        FORMAT_QR_CODE,
    )
    .build()

package com.sixflags.android.passes.model

import com.google.mlkit.vision.barcode.common.Barcode

data class ScaleBarcode(
    val barcode: Barcode,
    val scale: Float,
)

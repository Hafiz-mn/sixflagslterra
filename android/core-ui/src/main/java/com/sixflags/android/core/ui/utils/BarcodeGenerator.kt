package com.sixflags.android.core.ui.utils

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix

object BarcodeGenerator {
    fun getBarcodeBitmap(
        content: String,
        format: BarcodeFormat = BarcodeFormat.CODE_128,
        width: Int,
        height: Int,
    ): Bitmap {
        return MultiFormatWriter().encode(
            // contents =
            content,
            // format =
            format,
            // width =
            width,
            // height =
            height,
            // hints =
            mapOf(EncodeHintType.MARGIN to 0),
        ).toBitmap()
    }

    private fun BitMatrix.toBitmap(): Bitmap {
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            val pixels = IntArray(width * height)
            repeat(height) { y ->
                val offset = y * width
                repeat(width) { x ->
                    pixels[offset + x] =
                        if (get(x, y)) {
                            Color.BLACK
                        } else {
                            Color.TRANSPARENT
                        }
                }
            }
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }
}

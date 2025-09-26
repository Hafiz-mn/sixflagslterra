package com.sixflags.kmp.core.domain.park.model

sealed class ParkMap(open val imageUrl: String) {

    data class Interactive(
        val mapId: Int,
        override val imageUrl: String,
    ) : ParkMap(imageUrl)

    data class Pdf(
        val pdfUrl: String,
        override val imageUrl: String,
    ) : ParkMap(imageUrl)

    data class Image(
        override val imageUrl: String,
    ) : ParkMap(imageUrl)
}

package com.sixflags.kmp.core.api.data.api.park.model

import com.sixflags.kmp.core.api.data.api.core.model.ImageApiModel
import com.sixflags.kmp.core.api.data.api.core.model.LocationApiModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ParksApiModel(
    @SerialName("parks")
    val parks: List<ParkApiModel>,
)

@Serializable
data class ParkApiModel(
    @SerialName("parkId")
    val id: Int,
    @SerialName("name")
    val name: String,
    @SerialName("location")
    val location: LocationApiModel,
    @SerialName("city")
    val city: String,
    @SerialName("state")
    val state: String,
    @SerialName("image")
    val parkImages: ImageApiModel,
    @SerialName("parkMapImageURL")
    val mapImages: ImageApiModel,
    @SerialName("upcomingHours")
    val hours: List<ParkHoursApiModel>? = null,
    @SerialName("isWaterPark")
    val isWaterPark: Boolean,
    @SerialName("parkMapPdf")
    val pdfUrl: String? = null,
    @SerialName("concept3dMapId")
    val concept3dMapId: String? = null,
    @SerialName("parkingUrl_en")
    val parkingUrl: String?,
    @SerialName("storeUrl")
    val storeUrl: String?,
    @SerialName("flashPassStoreUrl")
    val flashPassUrl: String? = null,
    @SerialName("diningStoreUrl")
    val diningUrl: String?,
    @SerialName("accessibilityGuideUrl")
    val accessibilityGuideUrl: String? = null,
    @SerialName("healthSafetyUrl")
    val healthSafetyUrl: String? = null,
    @SerialName("guestSafetyUrl")
    val guestSafetyUrl: String? = null,
    @SerialName("parkPoliciesUrl")
    val parkPoliciesUrl: String? = null,
    @SerialName("accessibilityFaqUrl")
    val accessibilityFaqUrl: String? = null,
    @SerialName("groupStoreUrl")
    val groupPassPurchaseUrl: String?,
    // TODO: remove nullability once the API is sending reliably non-null responses
    @SerialName("groupSalesInquiryUrl")
    val groupPassInquiryUrl: String? = null,
    @SerialName("flashPassUrl")
    val bookFlashPassUrl: String? = null,
    @SerialName("chatUrl")
    val chatUrl: String?,
    @SerialName("speedyDailyStoreUrl")
    val speedyDailyStoreUrl: String?,
    @SerialName("speedySeasonStoreUrl")
    val speedySeasonStoreUrl: String?,
    @SerialName("promotionBanner")
    val promotionBanner: PromotionBannerApiModel? = null,
    @SerialName("parkMapPreviewImageUrl")
    val parkMapPreviewImageUrl: String?,
    @SerialName("pictureStoreUrl")
    val pictureStoreUrl: String?,
    @SerialName("pomVomUrl")
    val pomVomUrl: String?,
    @SerialName("allParkPassportStoreUrl")
    val allParkPassportStoreUrl: String?,
) {
    fun getAbbreviation(): String {
        return when (id) {
            1 -> "SFOT"
            2 -> "SFOG"
            3 -> "SFSL"
            5 -> "SFGA"
            6 -> "SFMM"
            7 -> "SFGR"
            8 -> "SFFT"
            10 -> "SFHHA"
            11 -> "SFHHLA"
            13 -> "SFHHCH"
            14 -> "SFAM"
            17 -> "SFDK"
            20 -> "SFNE"
            23 -> "SFHHNJ"
            24 -> "SFGE"
            25 -> "SFWWA"
            28 -> "SFMX"
            29 -> "SFMC"
            32 -> "SFHHOX"
            42 -> "SFHHCO"
            43 -> "SFFC"
            44 -> "SFWWB"
            45 -> "SFDL"
            46 -> "SFWWP"
            47 -> "SFWWST"
            48 -> "SFMW"
            else -> ""
        }
    }

    fun hasSpeedyLogoAccess(): Boolean {
        return when (id) {
            10, 11, 13, 23, 24, 25, 29, 31, 32, 42, 43, 44, 45, 46, 47, 48 -> false
            else -> true
        }
    }
}

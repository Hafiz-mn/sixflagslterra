package com.sixflags.kmp.passes.data.api

import com.sixflags.kmp.core.api.data.api.core.ApiQueryParams.BARCODE
import com.sixflags.kmp.core.api.data.api.core.ApiQueryParams.STORE_CODE
import com.sixflags.kmp.core.api.data.api.core.Endpoints
import com.sixflags.kmp.core.api.data.api.core.Endpoints.FOLIO
import com.sixflags.kmp.core.api.data.api.core.Endpoints.ORDERS
import com.sixflags.kmp.core.api.data.api.core.Endpoints.couponDetail
import com.sixflags.kmp.core.api.data.api.core.Endpoints.folioCoupons
import com.sixflags.kmp.core.api.data.api.core.Endpoints.folioRedeemables
import com.sixflags.kmp.core.api.data.api.core.Endpoints.licensePlatesUpdate
import com.sixflags.kmp.core.api.data.api.core.Endpoints.licensePlatesValidation
import com.sixflags.kmp.core.api.data.api.core.Endpoints.orderItems
import com.sixflags.kmp.core.api.data.api.core.Endpoints.passesForPark
import com.sixflags.kmp.core.api.data.api.core.execute
import com.sixflags.kmp.core.api.data.api.core.get
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.model.ErrorApiModel
import com.sixflags.kmp.core.api.data.api.core.post
import com.sixflags.kmp.core.api.data.api.core.put
import com.sixflags.kmp.passes.data.api.model.CouponDetailApiModel
import com.sixflags.kmp.passes.data.api.model.CouponsApiModel
import com.sixflags.kmp.passes.data.api.model.EComOrdersApiModel
import com.sixflags.kmp.passes.data.api.model.FolioApiModel
import com.sixflags.kmp.passes.data.api.model.FolioGCRequestApiModel
import com.sixflags.kmp.passes.data.api.model.FolioPreviewApiModel
import com.sixflags.kmp.passes.data.api.model.FolioRequestApiModel
import com.sixflags.kmp.passes.data.api.model.LicensePlatesRequestApiModel
import com.sixflags.kmp.passes.data.api.model.LicensePlatesValidationApiModel
import com.sixflags.kmp.passes.data.api.model.OrderItemsApiModel
import com.sixflags.kmp.passes.data.api.model.OrdersRequestApiModel
import com.sixflags.kmp.passes.data.api.model.PassesApiModel
import io.ktor.client.HttpClient
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal interface FolioApi {

    suspend fun getFolio(
        mediaNumber: String,
        lastName: String?,
    ): ApiResult<FolioPreviewApiModel>

    suspend fun getFolioGateCentral(
        mediaNumber: String,
        lastName: String? = "",
        parkId: String,
    ): ApiResult<FolioPreviewApiModel>

    suspend fun getFolioRedeemables(folioId: String): ApiResult<FolioApiModel>

    suspend fun getFolioRedeemablesGC(parkId: String, mediaNumber: String): ApiResult<FolioApiModel>

    suspend fun getFolioCoupons(folioId: String): ApiResult<CouponsApiModel>

    suspend fun getCoupon(couponCode: String): ApiResult<CouponDetailApiModel>

    suspend fun fetchAllOrders(email: String, phone: String): ApiResult<EComOrdersApiModel>

    suspend fun fetchOrderItems(orderNumber: String): ApiResult<OrderItemsApiModel>

    suspend fun fetchPassesForPark(parkId: Int): ApiResult<PassesApiModel>

    suspend fun getAppleWalletPassData(endpoint: String): ApiResult<ByteArray>

    suspend fun updateLicensePlates(
        redeemableId: String,
        licensePlate: String?,
        licensePlate2: String?,
    ): ApiResult<ErrorApiModel>

    suspend fun getLicensePlatesValidation(redeemableId: String): ApiResult<LicensePlatesValidationApiModel>
}

internal class DefaultFolioApi(
    private val client: HttpClient,
    private val json: Json,
) : FolioApi {

    override suspend fun getFolio(
        mediaNumber: String,
        lastName: String?,
    ): ApiResult<FolioPreviewApiModel> {
        val body = FolioRequestApiModel(mediaNumber, lastName)
        return client.execute {
            post(
                endpoint = FOLIO,
                jsonBody = json.encodeToString(body),
            )
        }
    }

    override suspend fun getFolioGateCentral(
        mediaNumber: String,
        lastName: String?,
        parkId: String,
    ): ApiResult<FolioPreviewApiModel> {
        val body = FolioGCRequestApiModel(mediaNumber, lastName, parkId)
        return client.execute {
            post(
                baseUrl = Endpoints.BASE_URL_GC_NEW_WALLET,
                endpoint = Endpoints.FOLIO_GC_NEW_WALLET,
                jsonBody = json.encodeToString(body),
            )
        }
    }

    override suspend fun getFolioRedeemables(folioId: String): ApiResult<FolioApiModel> {
        return client.execute {
            get(endpoint = folioRedeemables(folioId))
        }
    }

    override suspend fun getFolioRedeemablesGC(
        parkId: String,
        mediaNumber: String,
    ): ApiResult<FolioApiModel> {
        return client.execute {
            get(
                baseUrl = Endpoints.BASE_URL_GC_NEW_WALLET,
                endpoint = Endpoints.FOLIO_REDEEMABLES_GC_NEW_WALLET,
                queryParams = mapOf(
                    STORE_CODE to parkId,
                    BARCODE to mediaNumber,
                ),
            )
        }
    }

    override suspend fun getFolioCoupons(folioId: String): ApiResult<CouponsApiModel> {
        return client.execute {
            get(endpoint = folioCoupons(folioId))
        }
    }

    override suspend fun getCoupon(couponCode: String): ApiResult<CouponDetailApiModel> {
        return client.execute {
            get(endpoint = couponDetail(couponCode))
        }
    }

    override suspend fun updateLicensePlates(
        redeemableId: String,
        licensePlate: String?,
        licensePlate2: String?,
    ): ApiResult<ErrorApiModel> {
        val body = LicensePlatesRequestApiModel(licensePlate.orEmpty(), licensePlate2.orEmpty())
        return client.execute {
            put(
                endpoint = licensePlatesUpdate(redeemableId),
                jsonBody = json.encodeToString(body),
            )
        }
    }

    override suspend fun fetchAllOrders(
        email: String,
        phone: String,
    ): ApiResult<EComOrdersApiModel> {
        val body = OrdersRequestApiModel(email, phone)
        return client.execute {
            post(
                endpoint = ORDERS,
                jsonBody = json.encodeToString(body),
            )
        }
    }

    override suspend fun fetchOrderItems(orderNumber: String): ApiResult<OrderItemsApiModel> {
        return client.execute {
            get(endpoint = orderItems(orderNumber))
        }
    }

    override suspend fun fetchPassesForPark(parkId: Int): ApiResult<PassesApiModel> {
        return client.execute {
            get(endpoint = passesForPark(parkId))
        }
    }

    override suspend fun getAppleWalletPassData(endpoint: String): ApiResult<ByteArray> {
        return client.execute {
            get(endpoint = endpoint)
        }
    }

    override suspend fun getLicensePlatesValidation(redeemableId: String): ApiResult<LicensePlatesValidationApiModel> {
        return client.execute {
            get(endpoint = licensePlatesValidation(redeemableId))
        }
    }
}

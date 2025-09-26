package com.sixflags.kmp.core.domain.pass

import com.sixflags.kmp.core.api.data.api.core.model.ErrorApiModel
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.model.LicensePlateValidation
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.pass.model.Coupon
import com.sixflags.kmp.core.domain.pass.model.CouponPreview
import com.sixflags.kmp.core.domain.pass.model.CouponType
import com.sixflags.kmp.core.domain.pass.model.EComOrder
import com.sixflags.kmp.core.domain.pass.model.OrderDetails
import com.sixflags.kmp.core.domain.pass.model.PassProduct
import kotlinx.coroutines.flow.Flow

interface PassRepository {

    fun observeFolios(
        refreshData: Boolean = false,
        includeExpired: Boolean = false,
    ): Flow<List<Folio>>

    suspend fun getDiningPassCount(): RepositoryResult<Int>

    suspend fun findFolio(mediaNumber: String, lastName: String?, parkId: Park?): RepositoryResult<Folio>

    suspend fun getFolioById(folioId: String): RepositoryResult<Folio>

    suspend fun addFolio(folio: Folio)

    suspend fun addFolios(folios: List<Folio>)

    suspend fun getAllOrders(email: String, phone: String): RepositoryResult<List<EComOrder>>

    suspend fun getOrderItems(orderNumber: String): RepositoryResult<OrderDetails>

    suspend fun getCoupons(folioId: String, mediaNumber: String): RepositoryResult<List<CouponPreview>>

    suspend fun updateSpeedyLicensePlate(redeemableId: String, licensePlate: String?, licensePlate2: String?): RepositoryResult<ErrorApiModel>

    suspend fun validateEditSpeedyLicensePlate(redeemableId: String): RepositoryResult<LicensePlateValidation>

    suspend fun getCouponsByType(
        folioId: String,
        type: CouponType,
        mediaNumber: String,
    ): RepositoryResult<List<CouponPreview>>

    fun clearCoupons()

    suspend fun getCouponByCode(couponCode: String): RepositoryResult<Coupon>

    suspend fun getAvailablePassProducts(park: Park): RepositoryResult<List<PassProduct>>

    suspend fun updateFolioMedia(folioId: String, mediaNumber: String): RepositoryResult<Folio>

    suspend fun updateFolioActivation(isActive: Boolean, folioId: String): RepositoryResult<Folio>
}

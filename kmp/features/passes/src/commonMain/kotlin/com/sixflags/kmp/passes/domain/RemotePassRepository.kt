package com.sixflags.kmp.passes.domain

import com.sixflags.kmp.core.api.data.api.core.model.ErrorApiModel
import com.sixflags.kmp.core.api.data.api.core.model.asRepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.error
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.success
import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.api.domain.flatMapSuspend
import com.sixflags.kmp.core.api.domain.fromException
import com.sixflags.kmp.core.db.dao.FolioDao
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.model.LicensePlateValidation
import com.sixflags.kmp.core.domain.model.PassExistsException
import com.sixflags.kmp.core.domain.model.PassLevel
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.pass.model.Coupon
import com.sixflags.kmp.core.domain.pass.model.CouponPreview
import com.sixflags.kmp.core.domain.pass.model.CouponType
import com.sixflags.kmp.core.domain.pass.model.EComOrder
import com.sixflags.kmp.core.domain.pass.model.OrderDetails
import com.sixflags.kmp.core.domain.pass.model.PassProduct
import com.sixflags.kmp.core.domain.pass.model.ProductBenefit
import com.sixflags.kmp.core.domain.pass.model.ProductPricing
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASSDETAIL_ACCESSBENEFIT_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASSDETAIL_GROUPPASS_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASSDETAIL_PARKINGBENEFIT_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASS_GROUPPASSDESC_TEXT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SCANPASS_ERROR_EXPIREDTICKET
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SCANPASS_ERROR_INVALIDBARCODE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SCANPASS_ERROR_INVALIDHOMEPARK
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SCANPASS_ERROR_PASSALREADYADDED
import com.sixflags.kmp.core.ui.utils.RemoteConfigHelper
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DateTimeUtils.API_DATE_TIME
import com.sixflags.kmp.core.utils.DateTimeUtils.API_DATE_TIME_WITH_MILLIS
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.parseDateTime
import com.sixflags.kmp.passes.data.api.FolioApi
import com.sixflags.kmp.passes.data.api.model.CouponDetailApiModel
import com.sixflags.kmp.passes.data.api.model.CouponsApiModel
import com.sixflags.kmp.passes.data.api.model.EComOrdersApiModel
import com.sixflags.kmp.passes.data.api.model.FolioApiModel
import com.sixflags.kmp.passes.data.api.model.FolioPreviewApiModel
import com.sixflags.kmp.passes.data.api.model.OrderItemsApiModel
import com.sixflags.kmp.passes.data.api.model.PassApiModel
import com.sixflags.kmp.passes.domain.PassConstants.COUPON_CODE_PARKING
import com.sixflags.kmp.passes.presentation.buypass.detail.GROUP_PASS_ID
import com.soywiz.klock.DateFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class RemotePassRepository(
    private val dispatcherProvider: DispatcherProvider,
    private val folioApi: FolioApi,
    private val folioDao: FolioDao,
    private val dateTimeProvider: DateTimeProvider,
    private val stringResolver: StringResolver,
    private val mapper: PassRepositoryMapper,
    private val scope: CoroutineScope,
    private val remoteConfigHelper: RemoteConfigHelper,
    private val parkRepository: ParkRepository,
) : PassRepository {
    private var cachedCouponPreviews: List<CouponPreview>? = null

    override fun observeFolios(
        refreshData: Boolean,
        includeExpired: Boolean,
    ): Flow<List<Folio>> {
        if (refreshData) {
            refreshFolios()
        }
        return folioDao.observeAllFolios().map { folios ->
            folios.map { folio -> folio to folioDao.getFolioRedeemables(folio.id) }
        }.map { folioRedeemablePairs -> mapper.mapFolios(folioRedeemablePairs) }
            .flowOn(dispatcherProvider.io())
    }

    override suspend fun getDiningPassCount(): RepositoryResult<Int> {
        val now = dateTimeProvider.now()
        return getAllFolios().flatMap { folios ->
            folios.count { it.hasActiveDiningPlan(now) }
        }
    }

    override suspend fun getFolioById(folioId: String): RepositoryResult<Folio> {
        return withContext(dispatcherProvider.io()) {
            folioDao.getFolioById(folioId)?.let { folioDbModel ->
                val redeemables = folioDao.getFolioRedeemables(folioId)
                success(
                    mapper.mapFolio(Pair(folioDbModel, redeemables)),
                )
            } ?: error(
                RepositoryError.fromException(
                    e = IllegalStateException("Pass cannot be found"),
                    message = null,
                ),
            )
        }
    }

    override suspend fun findFolio(
        mediaNumber: String,
        lastName: String?,
        park: Park?,
    ): RepositoryResult<Folio> {
        return withContext(dispatcherProvider.io()) {
            fetchFolio(
                mediaNumber,
                lastName,
                park,
            ).flatMapSuspend { folio ->
                fetchFolioRedeemables(
                    folioId = folio.folioId,
                    activeMediaNumber = folio.activeMediaNumber,
                    park = park,
                )
            }.flatMap { folioApiModel ->
                val isPassTypeSeason = folioApiModel.isSeasonPass()
                val isDailyPass = folioApiModel.isDailyPass()
                val isActive = folioApiModel.isActive(dateTimeProvider.now())
//                    val isUsed = isDailyPass && folioApiModel.isUsed(dateTimeProvider.now())
                val existingFolio = folioDao.getFolioById(folioApiModel.id)
                val folioIsNotActive = existingFolio?.isActive == false
                val isHomeParkValid = isHomeParkValid(folioApiModel.homeParkId)
                when {
                    // Removed after taking with Patrick because TREX has 200 uses in daily passes
                        /*isUsed -> throw IllegalStateException(
                            stringResolver.resolve(
                                id = SCANPASS_ERROR_PASSALREADYUSED, // Already used error string
                                args = arrayOf(mediaNumber),
                            ),
                        )*/
                    // The home park is not valid as backend returns 0 because they themselves get drupal park id as null
                    !isHomeParkValid -> throw IllegalStateException(
                        stringResolver.resolve(SCANPASS_ERROR_INVALIDHOMEPARK),
                    )
                    // The folio already exist but is not active (removed) so we are gonna activate it
                    folioIsNotActive -> updateFolioActivation(true, folioApiModel.id).result
                        ?: throw IllegalStateException(
                            stringResolver.resolve(SCANPASS_ERROR_INVALIDBARCODE),
                        )
                    // The folio already exists on the device
                    existingFolio != null -> throw PassExistsException(
                        hasSameMedia = existingFolio.mediaNumber == mediaNumber,
                        reason = stringResolver.resolve(SCANPASS_ERROR_PASSALREADYADDED),
                        folioId = folioApiModel.id,
                    )

                    isPassTypeSeason && !isActive -> throw IllegalStateException(
                        stringResolver.resolve(SCANPASS_ERROR_EXPIREDTICKET),
                    )

                    else -> saveFolio(folioApiModel)
                }
            }
        }
    }

    private fun isHomeParkValid(parkId: Int): Boolean {
        return parkId != 0
    }

    /**
     * Launches a new scope and retrieves all of the folios stored on the device, then fetches
     * each of these from the BE and updates the persisted model with the new data.
     */
    private fun refreshFolios() {
        scope.launch(dispatcherProvider.io()) {
            val folioIds = folioDao.getAllFolios().map { it.id to it.mediaNumber }
            val folios = folioIds.map {
                fetchFolioRedeemables(
                    it.first,
                    it.second,
                    park = parkRepository.getSelectedPark().result,
                )
            }.mapNotNull {
                it.result
            }.map { mapFolio(it) }
            folioDao.addFolios(folios)
        }
    }

    private suspend fun fetchFolio(
        mediaNumber: String,
        lastName: String?,
        park: Park?,
    ): RepositoryResult<FolioPreviewApiModel> {
        return withContext(dispatcherProvider.io()) {
            if (remoteConfigHelper.shouldParkUseNewWalletFeature(park?.id)) {
                folioApi.getFolioGateCentral(
                    mediaNumber = mediaNumber,
                    lastName = lastName,
                    parkId = park?.abbreviation.toString(),
                ).asRepositoryResult()
            } else {
                folioApi.getFolio(mediaNumber, lastName).asRepositoryResult()
            }
        }
    }

    private suspend fun fetchFolioRedeemables(
        folioId: String,
        activeMediaNumber: String,
        park: Park?,
    ): RepositoryResult<FolioApiModel> {
        return withContext(dispatcherProvider.io()) {
            if (remoteConfigHelper.shouldParkUseNewWalletFeature(park?.id)) {
                folioApi.getFolioRedeemablesGC(parkId = park!!.abbreviation, mediaNumber = activeMediaNumber).asRepositoryResult()
            } else {
                folioApi.getFolioRedeemables(folioId).asRepositoryResult()
            }
        }
    }

    override suspend fun updateSpeedyLicensePlate(
        redeemableId: String,
        licensePlate: String?,
        licensePlate2: String?,
    ): RepositoryResult<ErrorApiModel> {
        return withContext(dispatcherProvider.io()) {
            folioApi.updateLicensePlates(redeemableId, licensePlate, licensePlate2)
                .asRepositoryResult()
        }
    }

    override suspend fun validateEditSpeedyLicensePlate(redeemableId: String): RepositoryResult<LicensePlateValidation> {
        return withContext(dispatcherProvider.io()) {
            folioApi.getLicensePlatesValidation(redeemableId).asRepositoryResult().flatMap {
                mapper.mapLicensePlateValidation(it)
            }
        }
    }

    override suspend fun getAllOrders(
        email: String,
        phone: String,
    ): RepositoryResult<List<EComOrder>> {
        return withContext(dispatcherProvider.io()) {
            fetchAllOrders(email, phone).flatMap { apiModel ->
                apiModel.orders.map(mapper::mapOrders).sortedByDescending { item -> item.date }
            }
        }
    }

    override suspend fun addFolio(folio: Folio) {
        withContext(dispatcherProvider.io()) {
            folioDao.addFolio(folio)
        }
    }

    override suspend fun addFolios(folios: List<Folio>) {
        withContext(dispatcherProvider.io()) {
            folioDao.addFolios(folios)
        }
    }

    private suspend fun mapFolio(folioApiModel: FolioApiModel): Folio {
        // A folio can have a parking coupon, but no parking redeemable. Therefore we need to
        // check the coupons when saving a folio to validate if it has a parking coupon.
        val now = dateTimeProvider.now()
        val existingFolio = folioDao.getFolioById(folioApiModel.id)

        // Check if park should use new wallet feature to skip coupon API calls
        val parkId = folioApiModel.homeParkId.takeIf { it != 0 } ?: parkRepository.getSelectedPark().result?.id

        val hasActiveParkingCoupon = if (remoteConfigHelper.shouldParkUseNewWalletFeature(parkId)) {
            // Skip coupon fetching when new wallet feature is enabled
            false
        } else {
            val folioCoupons = fetchAllCoupons(folioId = folioApiModel.id).result?.coupons.orEmpty()
            folioCoupons.any { couponApiModel ->
                // Checking to ensure the expiry date is greater than now, I.E it has not yet expired
                val expiryDate =
                    couponApiModel.validDates.maxOfOrNull { it.endDateTime }?.parseDateTime() ?: now
                couponApiModel.couponCode.contains(COUPON_CODE_PARKING, true) && expiryDate > now
            }
        }

        return mapper.mapFolio(folioApiModel, hasActiveParkingCoupon, existingFolio?.isActive)
    }

    private suspend fun saveFolio(folioApiModel: FolioApiModel): Folio {
        return withContext(dispatcherProvider.io()) {
            val folio = mapFolio(folioApiModel)
            folioDao.addFolio(folio)
            folio
        }
    }

    private suspend fun fetchAllOrders(
        email: String,
        phone: String,
    ): RepositoryResult<EComOrdersApiModel> {
        return withContext(dispatcherProvider.io()) {
            folioApi.fetchAllOrders(email, phone).asRepositoryResult()
        }
    }

    override suspend fun getOrderItems(orderNumber: String): RepositoryResult<OrderDetails> {
        return fetchOrderItems(orderNumber = orderNumber).flatMap { apiModel ->
            val items = apiModel.folios.mapNotNull(mapper::mapFolio)
            val datePattern = if (apiModel.orderDate.length > API_DATE_TIME.length) {
                API_DATE_TIME_WITH_MILLIS
            } else {
                API_DATE_TIME
            }
            OrderDetails(
                orderNumber = apiModel.orderNumber,
                orderDate = apiModel.orderDate.parseDateTime(DateFormat(datePattern)),
                folios = items,
            )
        }
    }

    private suspend fun getAllFolios(includeExpired: Boolean = false): RepositoryResult<List<Folio>> {
        val now = dateTimeProvider.now()
        return withContext(dispatcherProvider.io()) {
            success(
                folioDao.getAllFolios().map { it to folioDao.getFolioRedeemables(it.id) }.map {
                    mapper.mapFolio(it)
                }.filter { folio -> if (!includeExpired) folio.isActive(now) else true },
            )
        }
    }

    private suspend fun fetchOrderItems(orderNumber: String): RepositoryResult<OrderItemsApiModel> {
        return withContext(dispatcherProvider.io()) {
            folioApi.fetchOrderItems(orderNumber).asRepositoryResult()
        }
    }

    override suspend fun getCoupons(
        folioId: String,
        mediaNumber: String,
    ): RepositoryResult<List<CouponPreview>> {
        // Check if park should use new wallet feature to skip coupon API calls
        val folio = folioDao.getFolioById(folioId)
        val parkId = folio?.homeParkId ?: parkRepository.getSelectedPark().result?.id

        return if (remoteConfigHelper.shouldParkUseNewWalletFeature(parkId)) {
            // Return empty coupon list when new wallet feature is enabled
            success(emptyList<CouponPreview>()).also { cachedCouponPreviews = emptyList() }
        } else {
            fetchAllCoupons(folioId).flatMap {
                mapper.mapApiModelsToCoupons(
                    it.coupons,
                    mediaNumber,
                    it.redemptionDate.orEmpty(),
                )
            }.also { cachedCouponPreviews = it.result }
        }
    }

    override suspend fun getCouponsByType(
        folioId: String,
        type: CouponType,
        mediaNumber: String,
    ): RepositoryResult<List<CouponPreview>> {
        // Check if park should use new wallet feature to skip coupon API calls
        val folio = folioDao.getFolioById(folioId)
        val parkId = folio?.homeParkId ?: parkRepository.getSelectedPark().result?.id

        return if (remoteConfigHelper.shouldParkUseNewWalletFeature(parkId)) {
            // Return empty coupon list when new wallet feature is enabled
            success(emptyList())
        } else if (cachedCouponPreviews != null) {
            success(cachedCouponPreviews!!.filter { coupon -> coupon.type == type })
        } else {
            getCoupons(folioId, mediaNumber).flatMap { coupons ->
                coupons.filter { coupon -> coupon.type == type }
            }
        }
    }

    override suspend fun updateFolioMedia(
        folioId: String,
        mediaNumber: String,
    ): RepositoryResult<Folio> {
        return withContext(dispatcherProvider.io()) {
            folioDao.updateFolioMedia(folioId, mediaNumber)
            getFolioById(folioId)
        }
    }

    override suspend fun updateFolioActivation(
        isActive: Boolean,
        folioId: String,
    ): RepositoryResult<Folio> {
        return withContext(dispatcherProvider.io()) {
            folioDao.updateFolioActivation(isActive, folioId)
            getFolioById(folioId)
        }
    }

    override fun clearCoupons() {
        cachedCouponPreviews = null
    }

    override suspend fun getCouponByCode(couponCode: String): RepositoryResult<Coupon> {
        // Check if park should use new wallet feature to skip coupon API calls
        val parkId = parkRepository.getSelectedPark().result?.id

        return if (remoteConfigHelper.shouldParkUseNewWalletFeature(parkId)) {
            // Return error when new wallet feature is enabled for individual coupon fetching
            error(
                RepositoryError.fromException(
                    e = IllegalStateException("Coupon API not available when new wallet feature is enabled"),
                    message = null,
                ),
            )
        } else {
            fetchCoupon(couponCode).flatMap(mapper::mapCouponDetail)
        }
    }

    override suspend fun getAvailablePassProducts(park: Park): RepositoryResult<List<PassProduct>> {
        return fetchAvailablePasses(parkId = park.id).flatMap { apiModels ->
            val passes = mapper.mapPasses(apiModels).toMutableList()
            val groupPass = createGroupPass(park)
            passes.add(groupPass)
            passes
        }
    }

    private fun createGroupPass(park: Park): PassProduct {
        return PassProduct(
            id = GROUP_PASS_ID,
            accessoId = GROUP_PASS_ID,
            title = stringResolver.resolve(BUYPASSDETAIL_GROUPPASS_TITLE),
            description = stringResolver.resolve(BUYPASS_GROUPPASSDESC_TEXT),
            benefits = listOf(
                ProductBenefit(
                    text = stringResolver.resolve(BUYPASSDETAIL_PARKINGBENEFIT_TITLE),
                    isIncluded = true,
                ),
                ProductBenefit(
                    text = stringResolver.resolve(
                        BUYPASSDETAIL_ACCESSBENEFIT_TITLE,
                        arrayOf(park.name),
                    ),
                    isIncluded = true,
                ),
            ),
            pricing = ProductPricing.OneOff(totalPrice = 0.0), // Don't be alarmed! This won't be used or presented to the User
            passLevel = PassLevel.OTHER,
            // .trim() adding as a dirty hack around BE sending some urls with white spaces at beginning and end
            purchaseUrl = park.groupPassPurchaseUrl.trim(),
            isAllParkPassport = false,
        )
    }

    private suspend fun fetchAvailablePasses(parkId: Int): RepositoryResult<List<PassApiModel>> {
        return withContext(dispatcherProvider.io()) {
            folioApi.fetchPassesForPark(parkId).asRepositoryResult().flatMap { it.passes }
        }
    }

    private suspend fun fetchAllCoupons(folioId: String): RepositoryResult<CouponsApiModel> {
        return withContext(dispatcherProvider.io()) {
            // Check if park should use new wallet feature to skip coupon API calls
            val folio = folioDao.getFolioById(folioId)
            val parkId = folio?.homeParkId ?: parkRepository.getSelectedPark().result?.id

            if (remoteConfigHelper.shouldParkUseNewWalletFeature(parkId)) {
                // Return empty coupons when new wallet feature is enabled
                success(CouponsApiModel(coupons = emptyList(), redemptionDate = null))
            } else {
                folioApi.getFolioCoupons(folioId = folioId).asRepositoryResult()
            }
        }
    }

    private suspend fun fetchCoupon(code: String): RepositoryResult<CouponDetailApiModel> {
        return withContext(dispatcherProvider.io()) {
            // Check if park should use new wallet feature to skip coupon API calls
            val parkId = parkRepository.getSelectedPark().result?.id

            if (remoteConfigHelper.shouldParkUseNewWalletFeature(parkId)) {
                // Return error when new wallet feature is enabled for individual coupon fetching
                error(
                    RepositoryError.fromException(
                        e = IllegalStateException("Coupon API not available when new wallet feature is enabled"),
                        message = null,
                    ),
                )
            } else {
                folioApi.getCoupon(code).asRepositoryResult()
            }
        }
    }
}

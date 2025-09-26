package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.api.data.api.core.model.BraintreeTokenApiModel
import com.sixflags.kmp.core.api.data.api.core.model.asRepositoryResult
import com.sixflags.kmp.core.api.data.api.core.model.onError
import com.sixflags.kmp.core.api.data.api.core.model.onSuccess
import com.sixflags.kmp.core.api.data.api.foodordering.FoodOrderingApi
import com.sixflags.kmp.core.api.data.api.foodordering.model.FoodLocationTimeSlotsApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNCompletedOrderApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassesApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNLocationOrderApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNOrderApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNOrderTotalApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNOrderTotalsApiModel
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.error
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.success
import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.api.domain.flatMapSuspend
import com.sixflags.kmp.core.api.domain.fromException
import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.db.BagItemDbModel
import com.sixflags.kmp.core.db.FoodOrderCreditDbModel
import com.sixflags.kmp.core.db.dao.FoodOrderCreditDao
import com.sixflags.kmp.core.db.dao.FoodOrderDao
import com.sixflags.kmp.core.db.dao.TokenDao
import com.sixflags.kmp.core.db.dao.toDbModel
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.model.MenuItemModifier
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.BagTotal
import com.sixflags.kmp.core.domain.restaurant.model.DiningPassCredit
import com.sixflags.kmp.core.domain.restaurant.model.FolioDiningPassCredits
import com.sixflags.kmp.core.domain.restaurant.model.FoodOrderConfirmation
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.model.NonFatalError.DiningCreditsError
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GENERAL_ERROR_NOTIMESLOT
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.centsToDollars
import com.sixflags.kmp.core.utils.parseDateTime
import com.sixflags.kmp.dining.data.BagDao
import com.soywiz.klock.DateTimeSpan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal class LocalBagRepository(
    private val dispatcherProvider: DispatcherProvider,
    private val foodOrderingApi: FoodOrderingApi,
    private val bagDao: BagDao,
    private val tokenDao: TokenDao,
    private val foodOrderDao: FoodOrderDao,
    private val mapper: BagRepositoryMapper,
    private val stringResolver: StringResolver,
    private val dateTimeProvider: DateTimeProvider,
    private val foodOrderCreditDao: FoodOrderCreditDao,
    private val analyticsHandler: AnalyticsHandler,
    private val json: Json,
) : BagRepository {
    // Throughout the dining process we have an instance of a VNOrderApiModel which is sent to
    // the API to calculate totals / calculate discounts / process the order. We keep an internal
    // cache of this during the dining flow so that we can easily send this object off to the API
    // when we are ready to calculate totals and process the order.
    private var orderApiModel: VNOrderApiModel? = null
    private var currentOrderTotals: VNOrderTotalApiModel? = null

    override fun observeBag(): Flow<Bag> {
        return combine(
            flow = bagDao.observeItemsInBag(),
            flow2 = foodOrderCreditDao.observeCredits(),
            transform = { bagItems, credits -> mapper.mapBagItems(bagItems, credits) },
        ).flowOn(dispatcherProvider.io())
    }

    override suspend fun getBag(): RepositoryResult<Bag> {
        return withContext(dispatcherProvider.io()) {
            try {
                val bagItems = withContext(dispatcherProvider.io()) { bagDao.getAllItemsInBag() }
                val credits =
                    withContext(dispatcherProvider.io()) {
                        foodOrderCreditDao.getCredits()
                    }
                success(mapper.mapBagItems(bagItems, credits))
            } catch (e: Exception) {
                error(RepositoryError.fromException(e, null))
            }
        }
    }

    override suspend fun addToBag(
        itemId: String,
        quantity: Int,
        modifiers: List<MenuItemModifier>,
        unitPrice: Double,
    ) {
        withContext(dispatcherProvider.io()) {
            bagDao.insertUpdateInBag(
                id = null,
                itemId = itemId,
                quantity = quantity,
                modifiers = modifiers,
                unitPrice = unitPrice,
            )
        }
    }

    override suspend fun updateItemInBag(
        lineItemId: String,
        itemId: String,
        quantity: Int,
        modifiers: List<MenuItemModifier>,
        unitPrice: Double,
    ) {
        withContext(dispatcherProvider.io()) {
            bagDao.insertUpdateInBag(
                id = lineItemId,
                itemId = itemId,
                quantity = quantity,
                modifiers = modifiers,
                unitPrice = unitPrice,
            )
        }
    }

    override suspend fun clearBag() {
        withContext(dispatcherProvider.io()) {
            bagDao.clearBag()
            foodOrderCreditDao.removeAllCredits()
            orderApiModel = null
            currentOrderTotals = null
        }
    }

    override suspend fun clearCredits() {
        withContext(dispatcherProvider.io()) {
            foodOrderCreditDao.removeAllCredits()
            orderApiModel = null
            currentOrderTotals = null
        }
    }

    override suspend fun increaseItemQty(lineItemId: String) {
        withContext(dispatcherProvider.io()) {
            bagDao.increaseItemQty(lineItemId)
        }
    }

    override suspend fun decreaseItemQty(lineItemId: String) {
        withContext(dispatcherProvider.io()) {
            bagDao.decreaseItemQty(lineItemId)
        }
    }

    override suspend fun removeItem(lineItemId: String) {
        withContext(dispatcherProvider.io()) {
            bagDao.removeItem(lineItemId)
        }
    }

    override suspend fun getCurrentOrderTotals(): RepositoryResult<BagTotal> {
        // If we have a cached order total, map and return it, otherwise fetch a new total from the API
        return withContext(dispatcherProvider.io()) {
            currentOrderTotals?.let(mapper::mapOrderTotals)?.let(::success)
                ?: orderApiModel!!.fetchTotals().flatMap { apiModel ->
                    orderApiModel = apiModel.order
                    mapper.mapOrderTotals(apiModel.total)
                }
        }
    }

    override suspend fun calculateTotal(
        parkId: Int,
        restaurantId: Int,
        folioIds: List<String>,
    ): RepositoryResult<BagTotal> {
        val bagItems = bagDao.getAllItemsInBag()
        val diningCredits = foodOrderCreditDao.getCredits()
        if (bagItems.isEmpty()) {
            return error(
                RepositoryError.fromException(
                    e = IllegalStateException("There are no order items in your bag"),
                    message = null,
                ),
            )
        }
        // If we do not currently have a VenueNext Order, then retrieve one from the API.
        return withContext(dispatcherProvider.io()) {
            if (orderApiModel == null) {
                fetchVenueNextOrder(parkId, restaurantId)
                    // Once we have a new order ensure that we update the access token
                    // with the one that is already stored on the device, if it exists.
                    .flatMap { order -> order.validateToken() }
                    // Ensure to save the bag items to the remote Bag/Order.
                    .flatMap { order -> order.saveOrderItems(bagItems, folioIds, diningCredits) }
                    // Retrieve the bag totals using the updated bag which contains all of the order items
                    .flatMapSuspend { order -> order.fetchTotals() }
                    .flatMap { apiModel ->
                        // Update the cached order with the new order after totals have been calculated
                        orderApiModel = apiModel.order
                        currentOrderTotals = apiModel.total
                        mapper.mapOrderTotals(apiModel.total)
                    }
            } else {
                // If we already have a bag, then we have already validated the token, and we can go ahead
                // and save the order items to the bag/order
                orderApiModel!!.saveOrderItems(bagItems, folioIds, diningCredits)
                    .fetchTotals()
                    .flatMap { apiModel ->
                        // Update the cached order with the new order after totals have been calculated
                        orderApiModel = apiModel.order
                        currentOrderTotals = apiModel.total
                        mapper.mapOrderTotals(apiModel.total)
                    }
            }
        }
    }

    override suspend fun getPaymentToken(
        parkId: Int,
        restaurantId: Int,
    ): RepositoryResult<String> {
        return withContext(dispatcherProvider.io()) {
            fetchNextAvailableTimeslot(parkId, restaurantId)
                .onSuccess { timeSlot -> orderApiModel = orderApiModel!!.copy(timeSlot = timeSlot) }
                .flatMapSuspend { fetchPaymentToken() }
                .flatMap { apiModel -> apiModel.token }
        }
    }

    private suspend fun fetchVenueNextOrder(
        parkId: Int,
        restaurantId: Int,
    ): RepositoryResult<VNOrderApiModel> {
        return withContext(dispatcherProvider.io()) {
            foodOrderingApi.getNewOrder(parkId, restaurantId).asRepositoryResult()
                .flatMap { it.order }
        }
    }

    private suspend fun fetchPaymentToken(): RepositoryResult<BraintreeTokenApiModel> {
        val accessToken = tokenDao.getCurrentToken()
        return withContext(dispatcherProvider.io()) {
            accessToken?.let { token ->
                val apiToken = mapper.mapTokenToApiModel(token)
                foodOrderingApi.getPaymentToken(apiToken).asRepositoryResult()
            } ?: error(IllegalStateException("There is no access token"))
        }
    }

    override suspend fun completeOrder(
        restaurant: Restaurant,
        nonce: String?,
        paymentType: String?,
    ): RepositoryResult<FoodOrderConfirmation> {
        val order =
            orderApiModel!!.copy(
                paymentNonce = nonce,
                paymentType = paymentType,
            ) // Safe as we should never get here without an API model
        return withContext(dispatcherProvider.io()) {
            submitOrder(order)
                .flatMapSuspend { completedOrder -> completeOrder(completedOrder, order) }
                .onSuccess { completedOrder ->
                    saveOrderToDb(completedOrder, restaurant)
                    // We need to make sure we clear the existing order once the complete order
                    // call has succeeded.
                    orderApiModel = null
                }
                .flatMap {
                    FoodOrderConfirmation(
                        orderId = it.orderId,
                        itemCount = it.items.count(),
                        orderTotal = it.orderTotals.totalDue.centsToDollars(),
                        paymentMethod = order.paymentType.orEmpty(),
                    )
                }
        }
    }

    override suspend fun getAvailableDiningPassCredits(): RepositoryResult<List<FolioDiningPassCredits>> {
        return withContext(dispatcherProvider.io()) {
            fetchDiningPassCredits().flatMap { passes ->
                mapper.mapDiningPassCredits(passes)
            }.onError {
                logDiningCreditsError(200, it.cause.message)
            }
        }
    }

    override suspend fun addCreditToBag(
        lineItemId: String,
        credit: DiningPassCredit,
        creditItemId: String,
    ) {
        withContext(dispatcherProvider.io()) {
            foodOrderCreditDao.addCredit(
                id = credit.creditId,
                bagLineId = lineItemId,
                creditType = credit.creditType.name,
                folioId = credit.folioId,
                tenderType = credit.tenderType,
                creditItemId = creditItemId,
            )
        }
    }

    override suspend fun removeCreditFromBag(creditItemId: String) {
        withContext(dispatcherProvider.io()) {
            foodOrderCreditDao.getCredits().firstOrNull { it.creditItemId == creditItemId }?.run {
                foodOrderCreditDao.removeCredit(id)
            }
        }
    }

    private suspend fun fetchDiningPassCredits(): RepositoryResult<VNDiningPassesApiModel> {
        return withContext(dispatcherProvider.io()) {
            // Strange VN requirement, before we can retrieve a users dining pass credits, we need
            // to have selected a time slot. So here we grab the next available timeslot and set
            // it on the order. This is re-fetched again at the time of processing payment.
            val parkId = orderApiModel!!.parkId
            val restaurantId = orderApiModel!!.restaurantId
            fetchNextAvailableTimeslot(parkId, restaurantId).flatMap { timeslot ->
                orderApiModel = orderApiModel!!.copy(timeSlot = timeslot)
            }.flatMapSuspend {
                foodOrderingApi.getDiningPassCredits(
                    order = VNLocationOrderApiModel(orderApiModel!!),
                ).onError { error, responseCode ->
                    logDiningCreditsError(responseCode, error.message)
                }.onSuccess { response ->
                    if (response.diningPasses.all { it.credits.isEmpty() }) {
                        logDiningCreditsError(200, null)
                    }
                }.asRepositoryResult()
            }
        }
    }

    private fun logDiningCreditsError(
        code: Int,
        errorMessage: String?,
    ) {
        analyticsHandler.logNonFatal(
            DiningCreditsError(
                apiRequest = json.encodeToString(orderApiModel!!),
                apiCode = code,
                error = errorMessage,
            ),
        )
    }

    private suspend fun fetchNextAvailableTimeslot(
        parkId: Int,
        restaurantId: Int,
    ): RepositoryResult<String> {
        return withContext(dispatcherProvider.io()) {
            foodOrderingApi.getAvailableTimeslots(parkId).asRepositoryResult()
                .flatMap { locations -> locations.first { it.restaurantId == restaurantId } }
                .flatMap { location -> location.getNextTimeslot() }
        }
    }

    private suspend fun submitOrder(orderApiModel: VNOrderApiModel): RepositoryResult<VNCompletedOrderApiModel> {
        return withContext(dispatcherProvider.io()) {
            foodOrderingApi.submitOrder(VNLocationOrderApiModel(orderApiModel))
                .asRepositoryResult()
        }
    }

    private suspend fun completeOrder(
        completedOrder: VNCompletedOrderApiModel,
        orderApiModel: VNOrderApiModel,
    ): RepositoryResult<VNCompletedOrderApiModel> {
        return withContext(dispatcherProvider.io()) {
            foodOrderingApi.processOrder(VNLocationOrderApiModel(orderApiModel))
                .asRepositoryResult()
                // We aren't interested in the response payload from the API, we just need the [RepositoryResult]
                .flatMap { completedOrder }
        }
    }

    private suspend fun saveOrderToDb(
        order: VNCompletedOrderApiModel,
        restaurant: Restaurant,
    ) {
        return withContext(dispatcherProvider.io()) {
            val location = order.foodLocation!!
            order.toDbModel(
                parkId = location.parkId.toLong(),
                restaurantId = restaurant.id.toLong(),
                restaurantName = restaurant.name,
                restaurantImage = restaurant.imageUrl,
            )?.run {
                foodOrderDao.addOrder(this)
            }
        }
    }

    /**
     * Iterates through the arrivalTimes and finds the closest timeslot that ends in more than
     * 1 minute from now. This is a business decision to ensure that there is enough time for the
     * user to proceed and place the order before the timeslot has ended.
     */
    private fun FoodLocationTimeSlotsApiModel.getNextTimeslot(): String {
        return arrivalTimes.sortedBy { it.startTime }.firstOrNull { nextTimeslot ->
            val timeSlotEnd = nextTimeslot.endTime.parseDateTime()
            val timeSlotEndBuffer = timeSlotEnd.minus(DateTimeSpan(minutes = 1))
            dateTimeProvider.now() < timeSlotEndBuffer
        }?.startTime
            ?: throw IllegalStateException(stringResolver.resolve(GENERAL_ERROR_NOTIMESLOT))
    }

    private suspend fun VNOrderApiModel.fetchTotals(): RepositoryResult<VNOrderTotalsApiModel> {
        return withContext(dispatcherProvider.io()) {
            foodOrderingApi.getOrderTotals(this@fetchTotals).asRepositoryResult()
        }
    }

    private fun VNOrderApiModel.saveOrderItems(
        bagItems: List<BagItemDbModel>,
        folioIds: List<String>,
        credits: List<FoodOrderCreditDbModel>,
    ): VNOrderApiModel {
        return this.copy(
            items = mapper.mapBagItemsToApiModels(bagItems, credits),
            folioIds = folioIds,
        )
    }

    /**
     * Checks if we have an access token already stored on the device, and updates [this] [VNOrderApiModel]
     * with that token, otherwise stores the existing token from [this] [VNOrderApiModel] to
     * the device.
     */
    private suspend fun VNOrderApiModel.validateToken(): VNOrderApiModel =
        withContext(dispatcherProvider.io()) {
            // If we do not currently have a token stored, then save this as the user's anonymous token.
            val currentToken = tokenDao.getCurrentToken()
            if (currentToken == null) {
                tokenDao.setToken(this@validateToken.accessToken)
                this@validateToken
            } else {
                this@validateToken.copy(accessToken = mapper.mapTokenToApiModel(currentToken))
            }
        }
}

package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.api.data.api.core.model.VNAccessTokenApiModel
import com.sixflags.kmp.core.api.data.api.core.model.asRepositoryResult
import com.sixflags.kmp.core.api.data.api.foodordering.FoodOrderingApi
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNCompletedOrderApiModel
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.error
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.success
import com.sixflags.kmp.core.api.domain.flatMapSuspend
import com.sixflags.kmp.core.api.domain.fromException
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.db.dao.FoodOrderDao
import com.sixflags.kmp.core.db.dao.TokenDao
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.restaurant.model.FoodOrderPreview
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.FOODORDERRESULT_ERROR_NOORDER
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.domain.model.FoodOrder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal interface FoodOrderRepository {

    fun observeFoodOrders(parkId: Int): Flow<List<FoodOrder>>

    suspend fun getFoodOrderPreview(id: String): RepositoryResult<FoodOrderPreview>

    fun observeOrderById(id: String): Flow<RepositoryResult<FoodOrder>>

    fun refreshExistingOrders()
}

@Suppress("detekt:LongParameterList")
internal class OfflineFirstFoodOrderRepository(
    private val foodOrderingApi: FoodOrderingApi,
    private val foodOrderDao: FoodOrderDao,
    private val mapper: FoodOrderRepositoryMapper,
    private val dispatcherProvider: DispatcherProvider,
    private val tokenDao: TokenDao,
    private val stringResolver: StringResolver,
    private val coroutineScope: CoroutineScope,
    private val dateTimeProvider: DateTimeProvider,
) : FoodOrderRepository {

    override suspend fun getFoodOrderPreview(id: String): RepositoryResult<FoodOrderPreview> {
        return foodOrderDao.getOrderById(id)?.let { order ->
            success(mapper.mapOrderPreview(order))
        } ?: error(
            RepositoryError.fromException(
                e = NullPointerException(
                    stringResolver.resolve(FOODORDERRESULT_ERROR_NOORDER, arrayOf(id)),
                ),
                message = null,
            ),
        )
    }

    override fun observeFoodOrders(parkId: Int): Flow<List<FoodOrder>> {
        refreshExistingOrders()
        return foodOrderDao.observeOrders(parkId).map { orders ->
            mapper.mapFoodOrders(orders).filter {
                it.orderDate >= dateTimeProvider.nowUtc().startOfDay
            }
        }
    }

    override fun observeOrderById(id: String): Flow<RepositoryResult<FoodOrder>> {
        refreshExistingOrders()
        return foodOrderDao.observeOrderById(id)
            .map { order ->
                if (order != null) {
                    val items = foodOrderDao.getOrderItems(order.id)
                    success(mapper.mapFoodOrder(order, items))
                } else {
                    error(
                        RepositoryError.fromException(
                            IllegalStateException("No order found"),
                            null,
                        ),
                    )
                }
            }
    }

    private suspend fun fetchFoodOrders(): RepositoryResult<List<VNCompletedOrderApiModel>> {
        return withContext(dispatcherProvider.io()) {
            getAccessToken().flatMapSuspend { token ->
                foodOrderingApi.getPastOrders(token).asRepositoryResult()
            }
        }
    }

    override fun refreshExistingOrders() {
        coroutineScope.launch {
            fetchFoodOrders().onSuccess { orders ->
                foodOrderDao.updateOrders(orders)
            }
        }
    }

    private suspend fun getAccessToken(): RepositoryResult<VNAccessTokenApiModel> {
        return withContext(dispatcherProvider.io()) {
            tokenDao.getCurrentToken()?.let { token ->
                success(
                    VNAccessTokenApiModel(
                        userId = token.userId,
                        deviceId = token.deviceId,
                        authToken = token.authToken,
                        authTokenSecret = token.authTokenSecret,
                        secretId = token.secretId,
                    ),
                )
            } ?: error(
                RepositoryError.fromException(IllegalStateException("Invalid access token"), null),
            )
        }
    }
}

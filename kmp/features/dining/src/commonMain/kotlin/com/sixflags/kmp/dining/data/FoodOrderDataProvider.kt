package com.sixflags.kmp.dining.data

import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.dining.domain.FoodOrderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class FoodOrderDataProvider internal constructor(
    private val scope: CoroutineScope,
    private val dispatcherProvider: DispatcherProvider,
    private val foodOrderRepository: FoodOrderRepository,
    private val restaurantRepository: RestaurantRepository,
) {

    fun getFoodOrderData(
        orderId: String,
        onSuccess: (FoodOrderData) -> Unit,
        onFailure: () -> Unit,
    ) {
        scope.launch(dispatcherProvider.io()) {
            foodOrderRepository.observeOrderById(orderId).firstOrNull()?.result?.let {
                val restaurant = restaurantRepository.getRestaurantById(it.restaurantId).result
                onSuccess(
                    FoodOrderData(
                        parkId = it.parkId,
                        restaurantId = it.restaurantId,
                        restaurantName = restaurant?.name,
                        restaurantCuisines = restaurant?.cuisines?.map(Cuisine::name),
                        hasDiningPass = restaurant?.acceptsDiningPass,
                        foodCount = it.items.count().toString(),
                        totalPrice = it.total.totalDue.toString(),
                        orderId = it.orderId,
                        status = it.status.name.lowercase(),
                    ),
                )
            } ?: onFailure()
        }
    }
}

data class FoodOrderData(
    val parkId: Int,
    val restaurantId: Int,
    val restaurantName: String?,
    val restaurantCuisines: List<String>?,
    val hasDiningPass: Boolean?,
    val foodCount: String,
    val totalPrice: String,
    val orderId: String,
    val status: String,
)

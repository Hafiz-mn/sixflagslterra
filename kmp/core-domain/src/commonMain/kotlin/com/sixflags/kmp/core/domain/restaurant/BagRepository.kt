package com.sixflags.kmp.core.domain.restaurant

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.model.MenuItemModifier
import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.BagTotal
import com.sixflags.kmp.core.domain.restaurant.model.DiningPassCredit
import com.sixflags.kmp.core.domain.restaurant.model.FolioDiningPassCredits
import com.sixflags.kmp.core.domain.restaurant.model.FoodOrderConfirmation
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import kotlinx.coroutines.flow.Flow

interface BagRepository {
    /**
     * Returns a [Flow] of a [Bag] object which will emit a new value each time the contents of
     * that bag changes.
     */
    fun observeBag(): Flow<Bag>

    suspend fun getBag(): RepositoryResult<Bag>

    /**
     * Inserts a new line item to the bag
     */
    suspend fun addToBag(
        itemId: String,
        quantity: Int,
        modifiers: List<MenuItemModifier>,
        unitPrice: Double,
    )

    /**
     * Updates an existing line item in the bag.
     * @param lineItemId The UUID of the existing item in the cart.
     */
    suspend fun updateItemInBag(
        lineItemId: String,
        itemId: String,
        quantity: Int,
        modifiers: List<MenuItemModifier>,
        unitPrice: Double,
    )

    suspend fun increaseItemQty(lineItemId: String)

    suspend fun decreaseItemQty(lineItemId: String)

    /**
     * Removes an item from the bag
     */
    suspend fun removeItem(lineItemId: String)

    /**
     * Removes all items currently stored in the bag
     */
    suspend fun clearBag()

    /**
     * Fetches the total of the current [Bag] stored in the database.
     * @param folioIds the IDs of any folios stored on the device, which is used to identify and apply
     * any applicable discounts (calculated by VenueNext)
     */
    suspend fun calculateTotal(
        parkId: Int,
        restaurantId: Int,
        folioIds: List<String> = emptyList(),
    ): RepositoryResult<BagTotal>

    /**
     * Fetches the total of the currently cached order.
     */
    suspend fun getCurrentOrderTotals(): RepositoryResult<BagTotal>

    /**
     * Fetches the next available timeslot and assigns that to the order then retrieves
     * a client token for the Braintree SDK for that order.
     */
    suspend fun getPaymentToken(
        parkId: Int,
        restaurantId: Int,
    ): RepositoryResult<String>

    /**
     * Completes the order process and returns the order ID of the successful order.
     */
    suspend fun completeOrder(
        restaurant: Restaurant,
        nonce: String?,
        paymentType: String?,
    ): RepositoryResult<FoodOrderConfirmation>

    /**
     * Gets and returns the available [DiningPassCredit] for each folio on the device.
     */
    suspend fun getAvailableDiningPassCredits(): RepositoryResult<List<FolioDiningPassCredits>>

    suspend fun addCreditToBag(
        lineItemId: String,
        credit: DiningPassCredit,
        creditItemId: String,
    )

    suspend fun removeCreditFromBag(lineItemId: String)

    /**
     * Removes all credits currently stored in the bag
     */
    suspend fun clearCredits()
}

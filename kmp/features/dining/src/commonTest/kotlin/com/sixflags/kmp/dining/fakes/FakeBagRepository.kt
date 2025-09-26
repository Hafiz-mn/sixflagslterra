package com.sixflags.kmp.dining.fakes

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.model.MenuItemModifier
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.BagDiningCredit
import com.sixflags.kmp.core.domain.restaurant.model.BagLineItem
import com.sixflags.kmp.core.domain.restaurant.model.BagTotal
import com.sixflags.kmp.core.domain.restaurant.model.CreditDetailsModel
import com.sixflags.kmp.core.domain.restaurant.model.CreditStatus
import com.sixflags.kmp.core.domain.restaurant.model.CreditType
import com.sixflags.kmp.core.domain.restaurant.model.DiningPassCredit
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType
import com.sixflags.kmp.core.domain.restaurant.model.EligibleItemsModel
import com.sixflags.kmp.core.domain.restaurant.model.FolioDiningPassCredits
import com.sixflags.kmp.core.domain.restaurant.model.FoodOrderConfirmation
import com.sixflags.kmp.core.domain.restaurant.model.PassHolderDetails
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.test.FakeRepository
import com.sixflags.kmp.core.utils.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeBagRepository(
    override var isError: Boolean,
    private val isZeroTotal: Boolean = false,
) : BagRepository, FakeRepository {

    private val fakeBag = MutableStateFlow(Bag(emptyList(), emptyList()))

    override fun observeBag(): Flow<Bag> {
        return fakeBag
    }

    override suspend fun getBag(): RepositoryResult<Bag> {
        return repositoryResult { fakeBag.value }
    }

    override suspend fun addToBag(
        itemId: String,
        quantity: Int,
        modifiers: List<MenuItemModifier>,
        unitPrice: Double,
    ) {
        val currentItems = fakeBag.value.items.toMutableList()
        currentItems.add(
            BagLineItem(
                UUID.randomUUIDAsString(),
                itemId,
                quantity,
                modifiers.map { it.id },
                unitPrice,
            ),
        )
        fakeBag.emit(Bag(currentItems, emptyList()))
    }

    override suspend fun updateItemInBag(
        lineItemId: String,
        itemId: String,
        quantity: Int,
        modifiers: List<MenuItemModifier>,
        unitPrice: Double,
    ) {
        val currentItems = fakeBag.value.items.toMutableList()
        val itemIndex = currentItems.indexOfFirst { it.lineId == lineItemId }
        currentItems.removeAt(itemIndex)
        currentItems.add(
            itemIndex,
            BagLineItem(
                UUID.randomUUIDAsString(),
                itemId,
                quantity,
                modifiers.map { it.id },
                unitPrice,
            ),
        )
        fakeBag.emit(Bag(currentItems, emptyList()))
    }

    override suspend fun increaseItemQty(lineItemId: String) {
        val currentBag = fakeBag.value
        val itemIndex = currentBag.items.indexOfFirst { it.lineId == lineItemId }
        val currentItem = currentBag.items[itemIndex]
        val updatedList = currentBag.items.toMutableList()
        updatedList.removeAt(itemIndex)
        updatedList.add(itemIndex, currentItem.copy(quantity = currentItem.quantity.inc()))
        fakeBag.emit(Bag(updatedList, emptyList()))
    }

    override suspend fun decreaseItemQty(lineItemId: String) {
        val currentBag = fakeBag.value
        val itemIndex = currentBag.items.indexOfFirst { it.lineId == lineItemId }
        val currentItem = currentBag.items[itemIndex]
        val updatedList = currentBag.items.toMutableList()
        updatedList.removeAt(itemIndex)
        updatedList.add(itemIndex, currentItem.copy(quantity = currentItem.quantity.dec()))
        fakeBag.emit(Bag(updatedList, emptyList()))
    }

    override suspend fun removeItem(lineItemId: String) {
        val bagItems = fakeBag.value.items.toMutableList()
        bagItems.removeAll { it.lineId == lineItemId }
        fakeBag.emit(Bag(bagItems, emptyList()))
    }

    override suspend fun clearBag() {
        fakeBag.emit(Bag(emptyList(), emptyList()))
    }

    override suspend fun getCurrentOrderTotals(): RepositoryResult<BagTotal> = repositoryResult {
        if (isZeroTotal) fakeBagTotal.copy(totalDue = 0.0) else fakeBagTotal
    }

    override suspend fun calculateTotal(
        parkId: Int,
        restaurantId: Int,
        folioIds: List<String>,
    ): RepositoryResult<BagTotal> = repositoryResult {
        if (isZeroTotal) fakeBagTotal.copy(totalDue = 0.0) else fakeBagTotal
    }

    override suspend fun getPaymentToken(parkId: Int, restaurantId: Int): RepositoryResult<String> {
        return repositoryResult { "token" }
    }

    override suspend fun completeOrder(
        restaurant: Restaurant,
        nonce: String?,
        paymentType: String?,
    ): RepositoryResult<FoodOrderConfirmation> {
        return repositoryResult {
            FoodOrderConfirmation(
                orderId = "order-123",
                itemCount = 1,
                orderTotal = 9.99,
                paymentMethod = "visa",
            )
        }
    }

    override suspend fun getAvailableDiningPassCredits(): RepositoryResult<List<FolioDiningPassCredits>> {
        return repositoryResult { fakeDiningPassCredits }
    }

    override suspend fun addCreditToBag(lineItemId: String, credit: DiningPassCredit, creditItemId: String) {
        fakeBag.emit(
            fakeBag.value.copy(
                addedCredits = listOf(
                    BagDiningCredit(
                        creditId = credit.creditId,
                        folioId = "118c58bd-9a08-4370-ba42-7a5d1fdca952",
                        indexedLineItemId = lineItemId,
                        creditType = credit.creditType,
                        creditItemId = creditItemId,
                    ),
                ),
            ),
        )
    }

    override suspend fun removeCreditFromBag(lineItemId: String) {
        val updatedCredits = fakeBag.value.addedCredits.toMutableList()
        updatedCredits.removeAll { it.indexedLineItemId == lineItemId }
        fakeBag.emit(
            fakeBag.value.copy(
                addedCredits = updatedCredits,
            ),
        )
    }

    override suspend fun clearCredits() {
        fakeBag.emit(Bag(emptyList(), emptyList()))
    }

    companion object {

        val fakeBagTotal = BagTotal(
            subTotal = 10.00,
            discount = 0.00,
            tax = 1.00,
            tenders = 0.0,
            surcharge = 2.0,
            totalDue = 11.00,
        )

        val fakeDiningPassCredits = listOf(
            FolioDiningPassCredits(
                folioId = "118c58bd-9a08-4370-ba42-7a5d1fdca952",
                credits = listOf(
                    DiningPassCredit(
                        folioId = "118c58bd-9a08-4370-ba42-7a5d1fdca952",
                        creditId = "credit1",
                        creditType = DiningPlanType.MEAL,
                        value = 700,
                        tenderType = "asdp_meals",
                    ),
                    DiningPassCredit(
                        folioId = "118c58bd-9a08-4370-ba42-7a5d1fdca952",
                        creditId = "credit2",
                        creditType = DiningPlanType.SNACK,
                        value = 400,
                        tenderType = "asdp_snack",
                    ),
                ),
                passHolderDetails = PassHolderDetails(
                    title = "Foo",
                    credits = listOf(
                        CreditDetailsModel(
                            creditId = "Meal1",
                            type = "Meal",
                            status = CreditStatus(CreditType.AVAILABLE, 0),
                            eligibleItems = listOf(
                                EligibleItemsModel(
                                    title = "Burger",
                                    quantity = 1,
                                    price = 10.0,
                                    uuid = "UUIDBurger",
                                    diningPlanType = "Meals",
                                    creditItemId = "UUIDBurger//0",
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        )
    }
}

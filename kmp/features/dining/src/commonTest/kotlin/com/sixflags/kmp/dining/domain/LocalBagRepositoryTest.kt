package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.api.data.api.core.model.VNAccessTokenApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.FoodOrderingApi
import com.sixflags.kmp.core.db.ParkDbModel
import com.sixflags.kmp.core.db.ParkHoursAdapter
import com.sixflags.kmp.core.db.PromotionBannerAdapter
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.db.bagItemAdapter
import com.sixflags.kmp.core.db.dao.FoodOrderCreditDao
import com.sixflags.kmp.core.db.dao.FoodOrderDao
import com.sixflags.kmp.core.db.dao.TokenDao
import com.sixflags.kmp.core.db.folioAdapter
import com.sixflags.kmp.core.db.folioRedeemableAdapter
import com.sixflags.kmp.core.db.gamingReservationAdapter
import com.sixflags.kmp.core.db.orderItemAdapter
import com.sixflags.kmp.core.domain.model.MenuItemModifier
import com.sixflags.kmp.core.domain.model.ModifierType.EXTRA
import com.sixflags.kmp.core.domain.restaurant.model.DiningPassCredit
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeDateTimeProvider
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.test.testDbConnection
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.data.BagDao
import com.sixflags.kmp.dining.fakes.FakeFoodOrderingApi
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.serialization.json.Json
import org.koin.core.component.get
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class LocalBagRepositoryTest : BaseTest<LocalBagRepository>() {

    private val hoursAdapter = ParkHoursAdapter(
        json = Json,
    )
    private val promotionBannerAdapter = PromotionBannerAdapter(
        json = Json,
    )
    private val testDb = SixFlagsDb(
        testDbConnection(),
        bagItemAdapter,
        folioAdapter,
        folioRedeemableAdapter,
        orderItemAdapter,
        gamingReservationAdapter,
        ParkDbModel.Adapter(
            hoursAdapter = hoursAdapter,
            promotionBannerAdapter = promotionBannerAdapter,
        ),
    )
    private val bagDao = BagDao(testDb, dispatcherProvider)
    private val tokenDao = TokenDao(testDb, dispatcherProvider, provideJson())
    private val foodOrderDao = FoodOrderDao(testDb, dispatcherProvider)
    private val foodOrderCreditDao = FoodOrderCreditDao(testDb, dispatcherProvider)
    override lateinit var underTest: LocalBagRepository

    @Test
    fun `given a filled bag items can be fetched successfully`() = startTest {
        // Given
        val fakeApi = FakeFoodOrderingApi(isError = false)
        createRepo(fakeApi)
        underTest.addToBag(
            itemId = "1",
            quantity = 1,
            modifiers = emptyList(),
            unitPrice = 9.99,
        )

        // When
        val bagResult = underTest.getBag()

        // Then
        bagResult.result!!.items.size shouldBe 1
        bagResult.result!!.items.first().itemId shouldBe "1"
        bagResult.error.shouldBeNull()
    }

    @Test
    fun `given an empty bag when an item is added then the bag emits updated value`() = startTest {
        val fakeApi = FakeFoodOrderingApi(isError = false)
        createRepo(fakeApi)
        // Given an empty bag
        val bag = underTest.observeBag()
            .take(1) // restrict flow emissions to just the first
            .toList() // map flow emissions to a list
            .first() // Takes just the first flow emission
        bag.items.shouldBeEmpty()

        // When item gets added to bag
        underTest.addToBag(
            itemId = "1",
            quantity = 1,
            modifiers = emptyList(),
            unitPrice = 9.99,
        )

        // Then bag items should be updated
        val updatedBag = underTest.observeBag()
            .take(1) // restrict flow emissions to just the first
            .toList() // map flow emissions to a list
            .first() // Takes just the first flow emission
        updatedBag.items.count() shouldBe 1
    }

    @Test
    fun `given a bag has items when an item is updated the bag updates the changes`() = startTest {
        val fakeApi = FakeFoodOrderingApi(isError = false)
        createRepo(fakeApi)
        underTest.addToBag(
            itemId = "1",
            quantity = 1,
            modifiers = emptyList(),
            unitPrice = 9.99,
        )
        // Given a bag with items
        val bag = underTest.observeBag()
            .take(1) // restrict flow emissions to just the first
            .toList() // map flow emissions to a list
            .first() // Takes just the first flow emission
        bag.items.first().quantity shouldBe 1

        // When an existing item is updated
        val editedItem = bag.items.first().copy(quantity = 2)
        underTest.updateItemInBag(
            lineItemId = editedItem.lineId,
            itemId = editedItem.itemId,
            quantity = editedItem.quantity,
            modifiers = editedItem.modifierIds.map { MenuItemModifier(EXTRA, it, "") },
            unitPrice = 19.98,
        )

        // Then the bag updates with the changes
        val updatedBag = underTest.observeBag()
            .take(1) // restrict flow emissions to just the first
            .toList() // map flow emissions to a list
            .first() // Takes just the first flow emission
        updatedBag.items.first().quantity shouldBe 2
    }

    @Test
    fun `given items in a bag when clear bag is called then the bag is emptied`() = startTest {
        val fakeApi = FakeFoodOrderingApi(isError = false)
        createRepo(fakeApi)

        bagDao.insertUpdateInBag("1", "1", 1, emptyList(), 9.99)
        // Given items in a bag
        bagDao.observeItemsInBag()
            .take(1)
            .toList()
            .first()
            .shouldNotBeEmpty()

        // When
        underTest.clearBag()

        // Then the bag should be empty
        bagDao.observeItemsInBag()
            .take(1)
            .toList()
            .first()
            .shouldBeEmpty()
    }

    @Test
    fun `given there is no current order when calculate totals is called then an order is generated`() =
        startTest {
            val fakeApi = FakeFoodOrderingApi(isError = false)
            createRepo(fakeApi)

            bagDao.insertUpdateInBag("1", "1", 1, emptyList(), 9.99)

            val repositoryResult = underTest.calculateTotal(1, 1277)
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
            }
        }

    @Test
    fun `given there is a current order when calculate totals is called then the order is updated`() =
        startTest {
            val fakeApi = FakeFoodOrderingApi(isError = false)
            createRepo(fakeApi)

            bagDao.insertUpdateInBag("1", "1", 1, emptyList(), 9.99)

            val firstResult = underTest.calculateTotal(1, 1277)
            with(firstResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
            }

            val secondResult = underTest.calculateTotal(1, 1277)
            with(secondResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
            }
        }

    @Test
    fun `given there is no items in bag when calculate totals is called then error is propagated`() =
        startTest {
            val fakeApi = FakeFoodOrderingApi(isError = false)
            createRepo(fakeApi)

            val repositoryResult = underTest.calculateTotal(1, 1277)
            with(repositoryResult) {
                result.shouldBeNull()
                error.shouldNotBeNull()
            }
        }

    @Test
    fun `given there is no token on the device when an order is created the token is stored`() =
        startTest {
            val fakeApi = FakeFoodOrderingApi(isError = false)
            createRepo(fakeApi)

            // Given items in a bag and no token is currently stored
            bagDao.insertUpdateInBag("1", "1", 1, emptyList(), 9.99)
            tokenDao.getCurrentToken().shouldBeNull()

            // When totals are calculated
            underTest.calculateTotal(1, 1277)

            // Then token should be saved
            tokenDao.getCurrentToken().shouldNotBeNull()
        }

    @Test
    fun `given an item in the bag when increaseItemQty invoked the item qty increases`() =
        startTest {
            val fakeApi = FakeFoodOrderingApi(isError = false)
            createRepo(fakeApi)
            bagDao.insertUpdateInBag("1", "1", 1, emptyList(), 9.99)

            val allBagItems = bagDao.getAllItemsInBag()
            allBagItems.first().quantity shouldBe 1

            underTest.increaseItemQty("1")

            val updatedBagItems = bagDao.getAllItemsInBag()
            updatedBagItems.first().quantity shouldBe 2
        }

    @Test
    fun `given an item in the bag when decreaseItemQty invoked the item qty decreases`() =
        startTest {
            val fakeApi = FakeFoodOrderingApi(isError = false)
            createRepo(fakeApi)
            bagDao.insertUpdateInBag("1", "1", 2, emptyList(), 9.99)

            val allBagItems = bagDao.getAllItemsInBag()
            allBagItems.first().quantity shouldBe 2

            underTest.decreaseItemQty("1")

            val updatedBagItems = bagDao.getAllItemsInBag()
            updatedBagItems.first().quantity shouldBe 1
        }

    @Test
    fun `given an item in the bag when removeItem invoked the item is removed`() = startTest {
        val fakeApi = FakeFoodOrderingApi(isError = false)
        createRepo(fakeApi)
        bagDao.insertUpdateInBag("1", "1", 2, emptyList(), 9.99)

        val allBagItems = bagDao.getAllItemsInBag()
        allBagItems.count() shouldBe 1

        underTest.removeItem("1")

        val updatedBagItems = bagDao.getAllItemsInBag()
        updatedBagItems.shouldBeEmpty()
    }

    @Test
    fun `Given api succeeds when getPaymentToken invoked the token is returned`() = startTest {
        val fakeApi = FakeFoodOrderingApi(isError = false)
        createRepo(fakeApi)
        bagDao.insertUpdateInBag("1", "1", 2, emptyList(), 9.99)
        underTest.calculateTotal(1, 1)

        // When
        val repositoryResult = underTest.getPaymentToken(1, 1)

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    @Test
    fun `Given api fails when getPaymentToken invoked the token is returned`() = startTest {
        val fakeApi = FakeFoodOrderingApi(isError = false)
        createRepo(fakeApi)
        bagDao.insertUpdateInBag("1", "1", 2, emptyList(), 9.99)
        underTest.calculateTotal(1, 1)

        // When
        fakeApi.isError = true
        val repositoryResult = underTest.getPaymentToken(1, 1)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given a restaurant has no timeslots when getPaymentToken invoked the error is returned`() =
        startTest {
            val fakeApi = FakeFoodOrderingApi(isError = false)
            createRepo(fakeApi)
            bagDao.insertUpdateInBag("1", "1", 2, emptyList(), 9.99)
            underTest.calculateTotal(1, 2)

            // When
            fakeApi.isError = true
            val repositoryResult = underTest.getPaymentToken(1, 2)

            // Then
            with(repositoryResult) {
                result.shouldBeNull()
                error.shouldNotBeNull()
            }
        }

    @Test
    fun `given api succeeds when calculateTotal is invoked the order is processed`() = startTest {
        val fakeApi = FakeFoodOrderingApi(isError = false)

        createRepo(fakeApi)
        bagDao.insertUpdateInBag(
            id = "1",
            itemId = "1",
            quantity = 2,
            modifiers = listOf(
                MenuItemModifier(EXTRA, "extra1", ""),
            ),
            unitPrice = 9.99,
        )
        underTest.calculateTotal(1, 1)

        val repositoryResult = underTest.completeOrder(
            restaurant = FakeRestaurantRepository.fakeRestaurants.first(),
            nonce = "fake-nonce",
            paymentType = "fake-visa",
        )

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    @Test
    fun `given no access token when getPaymentToken invoked error is returned`() =
        startTest {
            val fakeApi = FakeFoodOrderingApi(isError = false)
            createRepo(fakeApi)
            tokenDao.setToken(VNAccessTokenApiModel("user", "device", "token", "token", "secret"))
            bagDao.insertUpdateInBag("1", "1", 2, emptyList(), 9.99)
            underTest.calculateTotal(1, 1)
            tokenDao.clearToken()
            val repositoryResult = underTest.getPaymentToken(1, 1)
            with(repositoryResult) {
                result.shouldBeNull()
                error.shouldNotBeNull()
            }
        }

    @Test
    fun `given api succeeds when getting dining pass credits then total is returned`() = startTest {
        val fakeApi = FakeFoodOrderingApi(isError = false)
        createRepo(fakeApi)
        tokenDao.setToken(VNAccessTokenApiModel("user", "device", "token", "token", "secret"))
        bagDao.insertUpdateInBag("1", "1", 2, emptyList(), 9.99)
        underTest.calculateTotal(1, 1)

        val repositoryResult = underTest.getAvailableDiningPassCredits()
        with(repositoryResult) {
            result.shouldNotBeEmpty()
            error.shouldBeNull()
        }
    }

    @Test
    fun `when credit is added to bag then bag is updated`() = startTest {
        val fakeApi = FakeFoodOrderingApi(isError = false)
        createRepo(fakeApi)
        tokenDao.setToken(VNAccessTokenApiModel("user", "device", "token", "token", "secret"))
        bagDao.insertUpdateInBag("1", "1", 2, emptyList(), 9.99)
        underTest.calculateTotal(1, 1)

        val credit = DiningPassCredit(
            folioId = "123",
            creditType = DiningPlanType.MEAL,
            creditId = "1234",
            value = 700,
            tenderType = "asdp_meals",
        )

        underTest.getBag().result!!.addedCredits.shouldBeEmpty()

        underTest.addCreditToBag("123", credit, creditItemId = "1//0")

        underTest.getBag().result!!.addedCredits.count() shouldBe 1
    }

    @Test
    fun `when credit is removed from bag then bag is updated`() = startTest {
        val fakeApi = FakeFoodOrderingApi(isError = false)
        createRepo(fakeApi)
        tokenDao.setToken(VNAccessTokenApiModel("user", "device", "token", "token", "secret"))
        bagDao.insertUpdateInBag("1", "1", 2, emptyList(), 9.99)
        underTest.calculateTotal(1, 1)

        val credit = DiningPassCredit(
            folioId = "123",
            creditType = DiningPlanType.MEAL,
            creditId = "123",
            value = 700,
            tenderType = "asdp_meals",
        )

        underTest.addCreditToBag("123", credit, creditItemId = credit.creditId)
        val bag = underTest.getBag().result!!
        bag.addedCredits.count() shouldBe 1

        underTest.removeCreditFromBag(bag.addedCredits.first().indexedLineItemId)

        val updatedBag = underTest.getBag().result!!
        updatedBag.addedCredits.shouldBeEmpty()
    }

    @Test
    fun `given api success when getCurrentOrderTotals is called successful result returns`() = startTest {
        val fakeApi = FakeFoodOrderingApi(isError = false)
        createRepo(fakeApi)

        bagDao.insertUpdateInBag("1", "1", 1, emptyList(), 9.99)
        underTest.calculateTotal(1, 1)

        val repositoryResult = underTest.getCurrentOrderTotals()
        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    private fun createRepo(
        foodOrderingApi: FoodOrderingApi,
        stringResolver: StringResolver = get(),
    ) {
        underTest = LocalBagRepository(
            bagDao = bagDao,
            dispatcherProvider = dispatcherProvider,
            mapper = BagRepositoryMapper(),
            foodOrderingApi = foodOrderingApi,
            tokenDao = tokenDao,
            dateTimeProvider = FakeDateTimeProvider(),
            stringResolver = stringResolver,
            foodOrderDao = foodOrderDao,
            foodOrderCreditDao = foodOrderCreditDao,
            analyticsHandler = AnalyticsHandler(emptyList()),
            json = provideJson(),
        )
    }
}

fun provideJson() = Json {
    isLenient = true
    ignoreUnknownKeys = true
    prettyPrint = true
}

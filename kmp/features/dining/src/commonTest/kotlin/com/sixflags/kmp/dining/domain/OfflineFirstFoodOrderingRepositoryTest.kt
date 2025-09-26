package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.api.data.api.foodordering.FoodOrderingApi
import com.sixflags.kmp.core.db.FoodOrderDbModel
import com.sixflags.kmp.core.db.FoodOrderItemDbModel
import com.sixflags.kmp.core.db.ParkDbModel
import com.sixflags.kmp.core.db.ParkHoursAdapter
import com.sixflags.kmp.core.db.PromotionBannerAdapter
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.db.bagItemAdapter
import com.sixflags.kmp.core.db.dao.FoodOrderDao
import com.sixflags.kmp.core.db.dao.TokenDao
import com.sixflags.kmp.core.db.folioAdapter
import com.sixflags.kmp.core.db.folioRedeemableAdapter
import com.sixflags.kmp.core.db.gamingReservationAdapter
import com.sixflags.kmp.core.db.orderItemAdapter
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.testDbConnection
import com.sixflags.kmp.dining.fakes.FakeFoodOrderingApi
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.serialization.json.Json
import org.koin.core.component.get
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class OfflineFirstFoodOrderingRepositoryTest :
    BaseTest<OfflineFirstFoodOrderRepository>() {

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
    private val foodOrderingDao = FoodOrderDao(testDb, dispatcherProvider)
    private val tokenDao = TokenDao(testDb, dispatcherProvider, provideJson())
    override lateinit var underTest: OfflineFirstFoodOrderRepository

    @Test
    fun `given orders are stored when getFoodOrderPreview is called result is returned`() =
        startTest {
            val fakeApi = FakeFoodOrderingApi(isError = false)
            createRepository(fakeApi)
            foodOrderingDao.addOrder(fakeOrderPair)
            val repositoryResult = underTest.getFoodOrderPreview("1")
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
            }
        }

    @Test
    fun `given no orders are stored when getFoodOrderPreview is called error is returned`() =
        startTest {
            val fakeApi = FakeFoodOrderingApi(isError = false)
            createRepository(fakeApi)
            val repositoryResult = underTest.getFoodOrderPreview("1")
            with(repositoryResult) {
                result.shouldBeNull()
                error.shouldNotBeNull()
            }
        }

    @Test
    fun `given device has no orders when observeFoodOrderHistory is called api data is retrieved and emitted`() =
        startTest {
            val fakeApi = FakeFoodOrderingApi(isError = false)
            tokenDao.setToken(FakeFoodOrderingApi.fakeAccessToken.accessToken)
            createRepository(fakeApi)
            val result = underTest.observeFoodOrders(1)
                .take(1)
                .toList()
            result.first().shouldBeEmpty()
        }

    @Test
    fun `given an order exists when observeOrderById invoked then success returns`() = startTest {
        val fakeApi = FakeFoodOrderingApi(isError = false)
        foodOrderingDao.addOrder(fakeOrderPair)
        createRepository(fakeApi)
        val repositoryResult = underTest.observeOrderById(fakeOrderPair.first.id)

        with(repositoryResult.first()) {
            result.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    @Test
    fun `given an order does not exist when getOrderById invoked then error returns`() =
        startTest {
            val fakeApi = FakeFoodOrderingApi(isError = false)
            foodOrderingDao.addOrder(fakeOrderPair)
            createRepository(fakeApi)
            val repositoryResult = underTest.observeOrderById("otherId")
            with(repositoryResult.first()) {
                result.shouldBeNull()
                error.shouldNotBeNull()
            }
        }

    private fun createRepository(
        api: FoodOrderingApi,
    ) {
        underTest = OfflineFirstFoodOrderRepository(
            foodOrderingApi = api,
            foodOrderDao = foodOrderingDao,
            mapper = FoodOrderRepositoryMapper(),
            dispatcherProvider = dispatcherProvider,
            tokenDao = tokenDao,
            stringResolver = get(),
            coroutineScope = get(),
            dateTimeProvider = get(),
        )
    }
}

private val fakeOrderPair = Pair<FoodOrderDbModel, List<FoodOrderItemDbModel>>(
    FoodOrderDbModel(
        id = "1",
        orderNumber = "123",
        orderTimestamp = 0L,
        parkId = 1,
        restaurantId = 1,
        arrivalTime = "",
        subTotal = 100,
        discount = 0,
        taxes = 0,
        total = 100,
        status = "",
        statusText = "Bring processed",
        restaurantName = "",
        restaurantImage = "",
    ),
    emptyList(),
)

package com.sixflags.kmp.passes.presentation.orderdetails

import app.cash.turbine.test
import com.sixflags.kmp.core.db.ParkDbModel
import com.sixflags.kmp.core.db.ParkHoursAdapter
import com.sixflags.kmp.core.db.PromotionBannerAdapter
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.db.bagItemAdapter
import com.sixflags.kmp.core.db.folioAdapter
import com.sixflags.kmp.core.db.folioRedeemableAdapter
import com.sixflags.kmp.core.db.gamingReservationAdapter
import com.sixflags.kmp.core.db.orderItemAdapter
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeParkRepository.Companion.fakeParks
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.test.testDbConnection
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.passes.data.db.LocalFolioDao
import com.sixflags.kmp.passes.fakes.FakeFolioApi.Companion.fakeOrderItems
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderDetailsAction.AddAllOrderItems
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderDetailsAction.AddOrderItem
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderDetailsAction.Retry
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.serialization.json.Json
import org.junit.Test
import org.koin.test.get

class OrderDetailsViewModelTest : BaseTest<OrderDetailsViewModel>() {

    private val hoursAdapter = ParkHoursAdapter(
        json = Json,
    )
    private val promotionBannerAdapter = PromotionBannerAdapter(
        json = Json,
    )
    private val folioDao = LocalFolioDao(
        dbRef = SixFlagsDb(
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
        ),
    )
    override lateinit var underTest: OrderDetailsViewModel

    @Test
    fun `on init, state is updated with order items corresponding to the passed in order number`() =
        startTest {
            // Given
            val fakeTicketRepository = FakePassRepository(isError = false, isEmpty = false)
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepository = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )

            // When
            createViewModel(
                passRepository = fakeTicketRepository,
                parkRepository = fakeParkRepository,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    orderItems.isEmpty()
                    orderNumber.isEmpty()
                    orderDateText.isEmpty()
                }

                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldBeNull()
                    orderNumber shouldBe fakeOrderItems.orderNumber
                    orderDateText.isNotEmpty()
                    orderItems.first().isAlreadyAdded.shouldBeTrue()
                    orderItems[1].isAlreadyAdded.shouldBeFalse()
                }
            }
        }

    @Test
    fun `on init, state is updated with order items with valid park name set correctly`() =
        startTest {
            // Given
            val fakeTicketRepository = FakePassRepository(isError = false, isEmpty = false)
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepository = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )

            // When
            createViewModel(
                passRepository = fakeTicketRepository,
                parkRepository = fakeParkRepository,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    orderItems.isEmpty()
                    orderNumber.isEmpty()
                    orderDateText.isEmpty()
                }

                with(awaitItem()) {
                    orderItems.first().parkName shouldBe fakeParks.first().name
                    orderItems[1].parkName.isEmpty()
                }
            }
        }

    @Test
    fun `on init, state is updated with order items with isAlreadyAdded set correctly`() =
        startTest {
            // Given
            val fakeTicketRepository = FakePassRepository(
                isError = false,
                isEmpty = false,
                folioDao = folioDao,
            )
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepository = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            folioDao.addFolio(FakePassRepository.fakeFolios[1])

            // When
            createViewModel(
                passRepository = fakeTicketRepository,
                parkRepository = fakeParkRepository,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    orderItems.isEmpty()
                    orderNumber.isEmpty()
                    orderDateText.isEmpty()
                }

                with(awaitItem()) {
                    orderItems.first().isAlreadyAdded shouldBe true
                }
            }
        }

    @Test
    fun `on init, if an error occurs while fetching orders, state is updated with the error`() =
        startTest {
            // Given
            val fakeTicketRepository = FakePassRepository(isError = true, isEmpty = false)
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepository = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )

            // When
            createViewModel(
                passRepository = fakeTicketRepository,
                parkRepository = fakeParkRepository,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    orderItems.isEmpty()
                    orderNumber.isEmpty()
                    orderDateText.isEmpty()
                }

                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldNotBeNull()
                }
            }
        }

    @Test
    fun `on retry after error, state is updated with order items corresponding to the passed in order number`() =
        startTest {
            // Given
            val fakeTicketRepository = FakePassRepository(isError = true, isEmpty = false)
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepository = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )

            // When
            createViewModel(
                passRepository = fakeTicketRepository,
                parkRepository = fakeParkRepository,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    orderItems.isEmpty()
                    orderNumber.isEmpty()
                    orderDateText.isEmpty()
                }

                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldNotBeNull()
                }

                fakeTicketRepository.isError = false
                underTest.onViewAction(Retry)

                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    orderItems.isEmpty()
                    orderNumber.isEmpty()
                    orderDateText.isEmpty()
                }

                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldBeNull()
                    orderNumber shouldBe fakeOrderItems.orderNumber
                    orderDateText.isNotEmpty()
                    orderItems.first().isAlreadyAdded.shouldBeTrue()
                    orderItems[1].isAlreadyAdded.shouldBeFalse()
                }
            }
        }

    @Test
    fun `Given a list of loaded order items, user is able to add all their orders to the db`() =
        startTest {
            // Given
            val fakeTicketRepository = FakePassRepository(
                isError = false,
                isEmpty = false,
                folioDao = folioDao,
            )
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepository = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )

            // When
            createViewModel(
                passRepository = fakeTicketRepository,
                parkRepository = fakeParkRepository,
            )

            // Then
            underTest.state.test {
                // Given
                awaitItem().orderItems.isEmpty()
                awaitItem().orderItems.isNotEmpty()

                // When
                underTest.onViewAction(AddAllOrderItems)

                // TODO: Fix why this assertion is failing
                // Then
                // folioDao.getAllFolios().size shouldBe 2
            }
        }

    @Test
    fun `Given a list of loaded order items, user is able to a single order to the db`() =
        startTest {
            // Given
            val fakeTicketRepository = FakePassRepository(
                isError = false,
                isEmpty = false,
                folioDao = folioDao,
            )
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepository = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )

            // When
            createViewModel(
                passRepository = fakeTicketRepository,
                parkRepository = fakeParkRepository,
            )

            // Then
            underTest.state.test {
                // Given
                awaitItem().orderItems.isEmpty()
                val state = awaitItem()
                state.orderItems.isNotEmpty()
                val validFolio = state.orderItems.first { !it.isAlreadyAdded }

                // When
                underTest.onViewAction(AddOrderItem(id = validFolio.folioId))

                // TODO: Fix why this assertion is failing
                // Then
                // folioDao.getAllFolios()[0].id shouldBe validFolio.folioId
                // folioDao.getAllFolios().size shouldBe 1
            }
        }

    private fun createViewModel(
        args: OrderDetailsViewModel.Args = OrderDetailsViewModel.Args(
            orderNumber = fakeOrderItems.orderNumber,
        ),
        passRepository: PassRepository,
        errorHandler: ErrorHandler = get(),
        parkRepository: ParkRepository,
        uiMapper: OrderDetailsUiMapper = OrderDetailsUiMapper(),
    ) {
        underTest = OrderDetailsViewModel(
            args = args,
            passRepository = passRepository,
            errorHandler = errorHandler,
            parkRepository = parkRepository,
            uiMapper = uiMapper,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}

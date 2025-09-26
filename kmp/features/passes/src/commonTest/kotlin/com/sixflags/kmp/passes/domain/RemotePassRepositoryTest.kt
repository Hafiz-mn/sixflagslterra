package com.sixflags.kmp.passes.domain

import com.sixflags.kmp.core.db.ParkDbModel
import com.sixflags.kmp.core.db.ParkHoursAdapter
import com.sixflags.kmp.core.db.PromotionBannerAdapter
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.db.bagItemAdapter
import com.sixflags.kmp.core.db.folioAdapter
import com.sixflags.kmp.core.db.folioRedeemableAdapter
import com.sixflags.kmp.core.db.gamingReservationAdapter
import com.sixflags.kmp.core.db.orderItemAdapter
import com.sixflags.kmp.core.domain.model.PassLevel
import com.sixflags.kmp.core.domain.pass.model.CouponType
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.test.testDbConnection
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.data.api.FolioApi
import com.sixflags.kmp.passes.data.db.LocalFolioDao
import com.sixflags.kmp.passes.fakes.FakeFolioApi
import com.sixflags.kmp.passes.fakes.FakeFolioApi.Companion.fakeOrderItems
import com.sixflags.kmp.passes.presentation.buypass.detail.GROUP_PASS_ID
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import org.koin.test.get
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class RemotePassRepositoryTest : BaseTest<RemotePassRepository>() {

    private val hoursAdapter = ParkHoursAdapter(
        json = Json,
    )
    private val promotionBannerAdapter = PromotionBannerAdapter(
        json = Json,
    )
    private val fakeDao = LocalFolioDao(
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
    private lateinit var mapper: PassRepositoryMapper
    override lateinit var underTest: RemotePassRepository

    @Test
    fun `given api succeeds when find ticket then ticket is returned`() = startTest {
        val fakeApi = FakeFolioApi(isError = false, hasExpired = false)
        createRepository(fakeApi, scope = backgroundScope)

        val repositoryResult = underTest.findFolio("abc", "greenfield")

        with(repositoryResult) {
            result.shouldNotBeNull()
            result?.firstName.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api fail when find ticket then ticket is not returned`() = startTest {
        val fakeApi = FakeFolioApi(isError = true, hasExpired = false)
        createRepository(fakeApi, scope = backgroundScope)

        val repositoryResult = underTest.observeFolios()

        with(repositoryResult) {
            this.first()
        }
    }

    @Test
    fun `given api succeeds when find ticket expired then error is returned`() = startTest {
        val fakeApi = FakeFolioApi(isError = false, hasExpired = true, isSeasonPass = true)
        createRepository(fakeApi, scope = backgroundScope)

        val repositoryResult = underTest.findFolio("abc", "greenfield")

        with(repositoryResult) {
            result.shouldBeNull()
            result?.firstName.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api fails when find ticket then error is returned`() = startTest {
        val fakeApi = FakeFolioApi(isError = true, hasExpired = false)
        createRepository(fakeApi, scope = backgroundScope)

        val repositoryResult = underTest.findFolio("abc", "greenfield")

        with(repositoryResult) {
            result.shouldBeNull()
            result?.firstName.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds when fetching all orders orders are returned`() = startTest {
        val fakeApi = FakeFolioApi(isError = false, hasExpired = false)
        createRepository(fakeApi, scope = backgroundScope)

        val repositoryResult = underTest.getAllOrders("email", "phone")

        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api succeeds when fetching expired orders orders are returned`() = startTest {
        val fakeApi = FakeFolioApi(isError = false, hasExpired = true)
        createRepository(fakeApi, scope = backgroundScope)

        val repositoryResult = underTest.getAllOrders("email", "phone")

        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api succeeds when fetching all coupons are returned`() = startTest {
        val fakeApi = FakeFolioApi(isError = false, hasExpired = false)
        createRepository(fakeApi, scope = backgroundScope)

        val repositoryResult = underTest.observeFolios(true, false).first()

        with(repositoryResult) {
            this.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds when fetching order items order details are returned`() = startTest {
        // Given
        val fakeApi = FakeFolioApi(isError = false)
        createRepository(fakeApi, scope = backgroundScope)
        val fakeOrderNumber = fakeOrderItems.orderNumber

        // When
        val repositoryResult = underTest.getOrderItems(orderNumber = fakeOrderNumber)

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
            result!!.orderNumber shouldBe fakeOrderNumber
            result!!.folios.shouldNotBeEmpty()
            result!!.folios.size shouldBe 2 // Since REDEMPTION_TYPE_DINING is also valid now
        }
    }

    @Test
    fun `given api succeeds when fetching order speedy item is returned`() = startTest {
        // Given
        val fakeApi = FakeFolioApi(isError = false)
        createRepository(fakeApi, scope = backgroundScope)
        val fakeOrderNumber = fakeOrderItems.orderNumber

        // When
        val repositoryResult = underTest.getOrderItems(orderNumber = fakeOrderNumber)

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
            result!!.orderNumber shouldBe fakeOrderNumber
            result!!.folios.forEach {
                if (it.id == "7f4b5eb0-7ba2-ed11-8173-445056ae41ad") {
                    it.passLevel shouldBe PassLevel.SPEEDY
                }
            }
        }
    }

    @Test
    fun `given all folios expired when fetching order items then no folios are returned`() =
        startTest {
            // Given
            val fakeApi = FakeFolioApi(isError = false, hasExpired = true)
            createRepository(fakeApi, scope = backgroundScope)
            val fakeOrderNumber = fakeOrderItems.orderNumber

            // When
            val repositoryResult = underTest.getOrderItems(orderNumber = fakeOrderNumber)

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.orderNumber shouldBe fakeOrderNumber
                result!!.folios.shouldBeEmpty()
            }
        }

    @Test
    fun `given licensePlates after update successful response is returned`() = startTest {
        // Given
        val fakeApi = FakeFolioApi(isError = false, hasExpired = true)
        createRepository(fakeApi, scope = backgroundScope)

        // When
        val repositoryResult = underTest.updateSpeedyLicensePlate("75474574", "TEST1", "TEST2")

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
            result!!.message.shouldNotBeNull()
        }
    }

    @Test
    fun `given folio info validate license Plates attempts to update response is returned`() =
        startTest {
            // Given
            val fakeApi = FakeFolioApi(isError = false, hasExpired = true)
            createRepository(fakeApi, scope = backgroundScope)

            // When
            val repositoryResult = underTest.validateEditSpeedyLicensePlate("75474574")

            // Then
            with(repositoryResult) {
                result.shouldNotBeNull()
                error.shouldBeNull()
                result!!.isEditable shouldBe true
            }
        }

    @Test
    fun `given api succeeds and ticket has expired then error is returned`() = startTest {
        val fakeApi = FakeFolioApi(isError = false, hasExpired = true)
        createRepository(fakeApi, scope = backgroundScope)

        val fakeFolio = FakePassRepository.fakeFolios.first()
        fakeDao.addFolio(fakeFolio)

        val repositoryResult = underTest.findFolio("abc", "greenfield")

        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds and ticket has already been added then error is returned`() =
        startTest {
            val fakeApi = FakeFolioApi(isError = false, hasExpired = false)
            createRepository(fakeApi, scope = backgroundScope)

            val fakeFolio = FakePassRepository.fakeFolios.first()
            fakeDao.addFolio(fakeFolio)

            val repositoryResult = underTest.findFolio(fakeFolio.mediaNumber, "Greenfield")

            with(repositoryResult) {
                result.shouldBeNull()
                error.shouldNotBeNull()
            }
        }

    @Test
    fun `given database is not empty when getPasses is called pass list is returned`() = startTest {
        // Given
        val fakeApi = FakeFolioApi(isError = false, hasExpired = false)
        createRepository(fakeApi, scope = backgroundScope)

        val folio = mapper.mapFolio(FakeFolioApi.fakeFolios(false).first())
        fakeDao.addFolio(folio)

        val passes = underTest.observeFolios(refreshData = false).first()
        passes.count() shouldBe 1

        val updatedPasses = underTest.observeFolios(refreshData = true).first()
        updatedPasses.count() shouldBe 1
    }

    @Test
    fun `given a folioId when the folio does not exist error is returned`() = startTest {
        val fakeFolioId = "unknown_id"
        val fakeApi = FakeFolioApi(isError = false, hasExpired = false)
        createRepository(fakeApi, scope = backgroundScope)

        val repositoryResult = underTest.getFolioById(fakeFolioId)

        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given a folioId when the folio is null error is returned`() = startTest {
        val fakeFolioId = ""
        val fakeApi = FakeFolioApi(isError = false, hasExpired = false)
        createRepository(fakeApi, scope = backgroundScope)

        val repositoryResult = underTest.getFolioById(fakeFolioId)

        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given a folioId when the folio does exist result is returned`() = startTest {
        // Given
        val fakeApi = FakeFolioApi(isError = false, hasExpired = false)
        createRepository(fakeApi, scope = backgroundScope)

        val fakeFolio = mapper.mapFolio(FakeFolioApi.fakeFolios(false).first())
        fakeDao.addFolio(fakeFolio)

        // When
        val repositoryResult = underTest.getFolioById(fakeFolio.id)

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api succeeds a filtered list of coupons is returned for a pass`() = startTest {
        // Given
        val fakeApi = FakeFolioApi(isError = false)
        createRepository(fakeApi, scope = backgroundScope)

        val fakeFolio = FakePassRepository.fakeFolios.first()

        // When
        val repositoryResult = underTest.getCouponsByType(
            folioId = fakeFolio.id,
            type = CouponType.RETAIL,
            mediaNumber = "1234567",
        )

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            result!!.forEach { coupon ->
                coupon.type shouldBe CouponType.RETAIL
            }
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api succeeds a filtered list of coupons is returned success`() = startTest {
        // Given
        val fakeApi = FakeFolioApi(isError = false)
        createRepository(fakeApi, scope = backgroundScope)
        val fakeCoupons = FakePassRepository.fakeCoupons
        val fakeFolio = FakePassRepository.fakeFolios.first()

        // When
        underTest.getCoupons("6547457", mediaNumber = "1234567")

        val repositoryResult = underTest.getCouponsByType(
            folioId = fakeFolio.id,
            type = CouponType.RETAIL,
            mediaNumber = "1234567",
        )

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            result!!.forEach { coupon ->
                coupon.type shouldBe CouponType.RETAIL
            }
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api succeeds when getting pass products all are returned`() = startTest {
        // Given
        val fakeApi = FakeFolioApi(isError = false)
        val fakePark = FakeParkRepository.fakeParks.first()
        createRepository(fakeApi, scope = backgroundScope)

        // When
        val repositoryResult = underTest.getAvailablePassProducts(park = fakePark)

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            result!!.last().id shouldBe GROUP_PASS_ID
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api fails when getting pass products error is propagated`() = startTest {
        // Given
        val fakeApi = FakeFolioApi(isError = true)
        val fakePark = FakeParkRepository.fakeParks.first()
        createRepository(fakeApi, scope = backgroundScope)

        // When
        val repositoryResult = underTest.getAvailablePassProducts(park = fakePark)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `when add folio is called the folio is saved`() = startTest {
        val fakeApi = FakeFolioApi(isError = false)
        createRepository(fakeApi, scope = backgroundScope)

        val fakeFolio = FakePassRepository.fakeFolios.first()
        underTest.addFolio(fakeFolio)

        fakeDao.observeAllFolios().first().shouldNotBeEmpty()
    }

    @Test
    fun `when add folios is called all of the folios are saved`() = startTest {
        val fakeApi = FakeFolioApi(isError = false)
        createRepository(fakeApi, scope = backgroundScope)

        val fakeFolios = FakePassRepository.fakeFolios
        underTest.addFolios(fakeFolios)

        fakeDao.observeAllFolios().first().shouldNotBeEmpty()
    }

    @Test
    fun `getCouponByCode returns valid coupon`() = startTest {
        val fakeApi = FakeFolioApi(isError = false)
        createRepository(fakeApi, scope = backgroundScope)

        val repoResult = underTest.getCouponByCode("code123")
        underTest.clearCoupons()

        with(repoResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    @Test
    fun `getDiningPassCount turns correct value`() = startTest {
        val fakeApi = FakeFolioApi(isError = false)
        createRepository(fakeApi, scope = backgroundScope)

        val repoResult = underTest.getDiningPassCount()
        with(repoResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    @Test
    fun `getDiningPassCount turns correct count value`() = startTest {
        val fakeApi = FakeFolioApi(isError = false)
        createRepository(fakeApi, scope = backgroundScope)

        val repoResult = underTest.getDiningPassCount()
        fakeDao.getAllFolios()
        with(repoResult) {
            result.shouldNotBeNull()
            error.shouldBeNull()
        }
    }

    @Test
    fun `when updateFolioMedia invoked then the returned folio is updated`() = startTest {
        val fakeApi = FakeFolioApi(isError = false)
        createRepository(fakeApi, scope = backgroundScope)
        val fakeFolio = FakePassRepository.fakeFolios.first()

        underTest.addFolio(fakeFolio)

        val newMediaNumber = "999"
        val repoResult = underTest.updateFolioMedia(fakeFolio.id, newMediaNumber)
        with(repoResult) {
            result.shouldNotBeNull()
            result?.mediaNumber shouldBe "999"
            error.shouldBeNull()
        }
    }

    private fun createRepository(
        api: FolioApi,
        dispatcherProvider: DispatcherProvider = this.dispatcherProvider,
        folioDao: LocalFolioDao = fakeDao,
        scope: CoroutineScope,
    ) {
        val dateTimeProvider: DateTimeProvider = get()
        val stringResolver: StringResolver = get()
        mapper = PassRepositoryMapper(dateTimeProvider, stringResolver)
        underTest = RemotePassRepository(
            dispatcherProvider = dispatcherProvider,
            folioApi = api,
            folioDao = folioDao,
            dateTimeProvider = dateTimeProvider,
            stringResolver = stringResolver,
            mapper = mapper,
            scope = scope,
        )
    }
}

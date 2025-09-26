package com.sixflags.kmp.passes.presentation.passbenefits

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.sessionManager.FakeQMSessionManager
import com.sixflags.kmp.core.ui.sessionManager.QMSessionManager
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.PassesUiMapper
import com.sixflags.kmp.passes.presentation.mypasses.FakeDeviceWalletService
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitsAction.AddToWallet
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.koin.test.get
import kotlin.test.Test

internal class PassBenefitsViewModelTest : BaseTest<PassBenefitsViewModel>() {

    private val fakeWalletService = FakeDeviceWalletService(isError = false)
    private val fakeLocationHandler = FakeLocationHandler(hasLocationServices = true)
    override lateinit var underTest: PassBenefitsViewModel

    @Test
    fun `Given pass has dining and parking, when screen loads, active benefits are shown`() =
        startTest {
            // Given
            val fakeParkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            fakeParkRepo.setSelectedPark(1)
            val repo = FakePassRepository(isError = false, isEmpty = false)
            val fakeFolio = FakePassRepository.fakeFolios[0]
            createViewModel(
                folioId = fakeFolio.id,
                parkRepository = fakeParkRepo,
                passRepository = repo,
            )

            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    pass.shouldBeNull()
                    coupons.shouldBeEmpty()
                    activeBenefits.shouldBeEmpty()
                    inactiveBenefits.shouldBeEmpty()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldBeNull()
                    pass!!.passName shouldBe fakeFolio.name
                    activeBenefits.count() shouldBe 3
                    inactiveBenefits.count() shouldBe 0
                    coupons.count() shouldBe FakePassRepository.fakeCouponPreviews.count()
                }
            }
        }

    @Test
    fun `Given pass has dining and no parking, when screen loads, active benefits are shown`() =
        startTest {
            // Given
            val fakeParkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            fakeParkRepo.setSelectedPark(1)
            val repo = FakePassRepository(isError = false, isEmpty = false)
            val fakeFolio = FakePassRepository.fakeFolios[1]
            createViewModel(
                folioId = fakeFolio.id,
                parkRepository = fakeParkRepo,
                passRepository = repo,
            )

            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    pass.shouldBeNull()
                    coupons.shouldBeEmpty()
                    activeBenefits.shouldBeEmpty()
                    inactiveBenefits.shouldBeEmpty()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldBeNull()
                    pass!!.passName shouldBe fakeFolio.name
                    activeBenefits.count() shouldBe 1
                    inactiveBenefits.count() shouldBe 2
                    coupons.count() shouldBe FakePassRepository.fakeCouponPreviews.count()
                }
            }
        }

    @Test
    fun `Given pass has parking and no dining, when screen loads, active benefits are shown`() =
        startTest {
            // Given
            val fakeParkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            fakeParkRepo.setSelectedPark(1)
            val repo = FakePassRepository(isError = false, isEmpty = false)
            val fakeFolio = FakePassRepository.fakeFolios[2]
            createViewModel(
                folioId = fakeFolio.id,
                parkRepository = fakeParkRepo,
                passRepository = repo,
            )

            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    pass.shouldBeNull()
                    coupons.shouldBeEmpty()
                    activeBenefits.shouldBeEmpty()
                    inactiveBenefits.shouldBeEmpty()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldBeNull()
                    pass!!.passName shouldBe fakeFolio.name
                    activeBenefits.count() shouldBe 1
                    inactiveBenefits.count() shouldBe 2
                    coupons.count() shouldBe FakePassRepository.fakeCouponPreviews.count()
                }
            }
        }

    @Test
    fun `Given pass has no parking and no dining, when screen loads, inactive benefits are shown`() =
        startTest {
            // Given
            val fakeParkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            fakeParkRepo.setSelectedPark(1)
            val repo = FakePassRepository(isError = false, isEmpty = false)
            val fakeFolio = FakePassRepository.fakeFolios[3]
            createViewModel(
                folioId = fakeFolio.id,
                parkRepository = fakeParkRepo,
                passRepository = repo,
            )

            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    pass.shouldBeNull()
                    coupons.shouldBeEmpty()
                    activeBenefits.shouldBeEmpty()
                    inactiveBenefits.shouldBeEmpty()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldBeNull()
                    pass!!.passName shouldBe fakeFolio.name
                    activeBenefits.shouldBeEmpty()
                    inactiveBenefits.count() shouldBe 3
                    coupons.count() shouldBe FakePassRepository.fakeCouponPreviews.count()
                }
            }
        }

    @Test
    fun `Given pass cannot be found, when screen loads, error is displayed`() = startTest {
        // Given
        val fakeParkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        fakeParkRepo.setSelectedPark(1)
        val repo = FakePassRepository(isError = true, isEmpty = false)
        createViewModel(
            folioId = "unknown_id",
            parkRepository = fakeParkRepo,
            passRepository = repo,
        )

        underTest.state.test {
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                errorMessage.shouldBeNull()
                pass.shouldBeNull()
                coupons.shouldBeEmpty()
                activeBenefits.shouldBeEmpty()
                inactiveBenefits.shouldBeEmpty()
            }
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                errorMessage.shouldNotBeNull()
                pass.shouldBeNull()
                coupons.shouldBeEmpty()
                activeBenefits.shouldBeEmpty()
                inactiveBenefits.shouldBeEmpty()
            }
        }
    }

    @Test
    fun `Given pass is loaded, when add to wallet, state updates`() =
        startTest {
            // Given
            val fakeParkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            fakeParkRepo.setSelectedPark(1)
            val repo = FakePassRepository(isError = false, isEmpty = false)
            val fakeFolio = FakePassRepository.fakeFolios[0]
            createViewModel(
                folioId = fakeFolio.id,
                parkRepository = fakeParkRepo,
                passRepository = repo,
            )

            underTest.state.test {
                awaitItem() // loading state
                awaitItem()
                awaitItem().deviceWalletItem.shouldBeNull() // content state
                underTest.onViewAction(AddToWallet)
                awaitItem().deviceWalletItem.shouldNotBeNull()
                awaitItem().deviceWalletItem.shouldBeNull()
            }
        }

    @Test
    fun `Given pass is loaded and wallet service fails, when add to wallet, error is displayed`() =
        startTest {
            // Given
            val fakeParkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            fakeParkRepo.setSelectedPark(1)
            val repo = FakePassRepository(isError = false, isEmpty = false)
            val fakeFolio = FakePassRepository.fakeFolios[0]
            fakeWalletService.isError = true
            createViewModel(
                folioId = fakeFolio.id,
                parkRepository = fakeParkRepo,
                passRepository = repo,
            )

            underTest.state.test {
                awaitItem() // loading state
                awaitItem()
                awaitItem().deviceWalletItem.shouldBeNull() // content state
                underTest.onViewAction(AddToWallet)
                with(awaitItem()) {
                    deviceWalletItem.shouldBeNull()
                    errorMessage.shouldNotBeNull()
                }
                cancelAndConsumeRemainingEvents()
            }
        }

    private fun createViewModel(
        errorHandler: ErrorHandler = get(),
        stringResolver: StringResolver = get(),
        qmSessionManager: QMSessionManager = FakeQMSessionManager(),
        parkRepository: ParkRepository,
        passRepository: PassRepository,
        folioId: String,
    ) {
        underTest = PassBenefitsViewModel(
            args = PassBenefitsViewModel.Args(folioId),
            passRepository = passRepository,
            parkRepository = parkRepository,
            errorHandler = errorHandler,
            uiMapper = PassesUiMapper(
                stringResolver,
                dateTimeProvider = get(),
                localeProvider = get(),
            ),
            deviceWalletService = fakeWalletService,
            stringResolver = stringResolver,
            analyticsHandler = AnalyticsHandler(emptyList()),
            qmSessionManager = qmSessionManager,
        )
    }
}

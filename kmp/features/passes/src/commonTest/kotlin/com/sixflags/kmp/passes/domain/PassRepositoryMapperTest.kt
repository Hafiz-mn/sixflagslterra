package com.sixflags.kmp.passes.domain

import com.sixflags.kmp.core.db.FolioDbModel
import com.sixflags.kmp.core.db.FolioRedeemableDbModel
import com.sixflags.kmp.core.domain.model.FolioRedeemableType
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.DINING
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.FLASH_PASS
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.GATE_ADMISSION
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.PARKING
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.UNKNOWN
import com.sixflags.kmp.core.domain.model.PassLevel.DIAMOND
import com.sixflags.kmp.core.domain.model.PassLevel.GOLD
import com.sixflags.kmp.core.domain.model.PassLevel.OTHER
import com.sixflags.kmp.core.domain.model.PassLevel.PLATINUM
import com.sixflags.kmp.core.domain.model.PassLevel.SPEEDY
import com.sixflags.kmp.core.domain.model.PassType.DAY
import com.sixflags.kmp.core.domain.model.PassType.SEASON
import com.sixflags.kmp.core.domain.pass.model.CouponType
import com.sixflags.kmp.core.domain.pass.model.ProductPricing.Monthly
import com.sixflags.kmp.core.domain.pass.model.ProductPricing.OneOff
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.domain.PassConstants.ANNUAL_PASS
import com.sixflags.kmp.passes.domain.PassConstants.DAILY_TICKET
import com.sixflags.kmp.passes.domain.PassConstants.DIAMOND_PASS
import com.sixflags.kmp.passes.domain.PassConstants.GOLD_PASS
import com.sixflags.kmp.passes.domain.PassConstants.MEMBERSHIP_PASS
import com.sixflags.kmp.passes.domain.PassConstants.PLATINUM_PASS
import com.sixflags.kmp.passes.domain.PassConstants.SEASON_PASS
import com.sixflags.kmp.passes.domain.PassConstants.SPEEDY_GENERAL
import com.sixflags.kmp.passes.fakes.FakeFolioApi
import com.soywiz.klock.DateTime
import com.soywiz.klock.DateTimeRange
import io.kotest.inspectors.shouldForExactly
import io.kotest.inspectors.shouldForOne
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.types.shouldBeInstanceOf
import org.koin.test.get
import kotlin.test.Test

internal class PassRepositoryMapperTest : BaseTest<PassRepositoryMapper>() {

    private lateinit var dateTimeProvider: DateTimeProvider
    override lateinit var underTest: PassRepositoryMapper

    @Test
    fun `given folios of different types when mapped returns correct pass type`() {
        createMapper()

        val results = listOf(
            ANNUAL_PASS,
            SEASON_PASS,
            MEMBERSHIP_PASS,
            DAILY_TICKET,
        ).map { level ->
            FakeFolioApi.fakeFolios(hasExpired = false).first().copy(passType = level)
        }.map(underTest::mapFolio)

        results.shouldForExactly(3) { pass ->
            pass.passType shouldBe SEASON
        }
        results.shouldForOne { pass ->
            pass.passType shouldBe DAY
        }
    }

    @Test
    fun `given folios of different types when mapped returns null values`() {
        createMapper()

        val results = listOf(
            SEASON_PASS,
        ).map { level ->
            FakeFolioApi.fakeFolios(hasExpired = false)[9].copy(passType = level)
        }.map(underTest::mapFolio)

        results.shouldForExactly(1) { pass ->
            pass.passType shouldBe SEASON
            pass.passLevel shouldBe SPEEDY
            pass.firstName.shouldBeEmpty()
            pass.redeemables.first().licensePlate?.contains("ABC37")
            pass.redeemables.first().licensePlate?.contains("ZYX37")
        }

        val results2 = listOf(
            SEASON_PASS,
        ).map { level ->
            FakeFolioApi.fakeFolios(hasExpired = false)[10].copy(passType = level)
        }.map(underTest::mapFolio)

        results2.shouldForExactly(1) { pass ->
            pass.passType shouldBe SEASON
            pass.passLevel shouldBe SPEEDY
            pass.firstName.shouldBeEmpty()
            pass.redeemables.first().licensePlate?.isEmpty()
            pass.redeemables.first().licensePlate2?.isEmpty()
        }
    }

    @Test
    fun `given folios of different types when mapped correct pass name`() {
        createMapper()

        val unknownPassLevel = "New Pass Level"
        val passLevels = listOf(
            DIAMOND_PASS,
            GOLD_PASS,
            PLATINUM_PASS,
            SPEEDY_GENERAL,
            unknownPassLevel,
            unknownPassLevel,
        )
        val results = passLevels.mapIndexed { index, level ->
            FakeFolioApi.fakeFolios(hasExpired = false)
                .first()
                .copy(
                    passLevel = level,
                    passType = if (index == passLevels.lastIndex) "unknown type" else DAILY_TICKET,
                )
        }.map(underTest::mapFolio)

        results.shouldForOne { pass ->
            pass.passLevel shouldBe GOLD
        }
        results.shouldForOne { pass ->
            pass.passLevel shouldBe DIAMOND
        }
        results.shouldForOne { pass ->
            pass.passLevel shouldBe PLATINUM
        }
        results.shouldForOne { pass ->
            pass.passLevel shouldBe SPEEDY
        }
        results.shouldForExactly(2) { pass ->
            pass.passLevel shouldBe OTHER
        }
    }

    @Test
    fun `given folios retrieved from db when mapped correct model returns`() {
        createMapper()
        val now = dateTimeProvider.now()

        val models = listOf(
            Pair(fakeFolio, listOf(fakeRedeemable.copy(type = GATE_ADMISSION.name))),
            Pair(fakeFolio, listOf(fakeRedeemable, fakeRedeemable.copy(type = PARKING.name))),
            Pair(fakeFolio, listOf(fakeRedeemable, fakeRedeemable.copy(type = DINING.name))),
            Pair(fakeFolio, listOf(fakeRedeemable, fakeRedeemable.copy(type = FLASH_PASS.name))),
            Pair(fakeSpeedyFolio, listOf(fakeRedeemableSpeedy, fakeRedeemableSpeedy.copy(type = FolioRedeemableType.SPEEDY_PASS.name))),
            Pair(fakeFolio, listOf(fakeRedeemable, fakeRedeemable.copy(type = UNKNOWN.name))),
        )
        val result = underTest.mapFolios(models)
        with(result[0]) {
            passType shouldBe SEASON
            passLevel shouldBe GOLD
            id shouldBe fakeFolio.id
            hasActiveParking(now).shouldBeFalse()
            hasActiveDiningPlan(now).shouldBeFalse()
            hasActiveFlashPass(now).shouldBeFalse()
        }
        with(result[1]) {
            hasActiveParking(now).shouldBeTrue()
            hasActiveDiningPlan(now).shouldBeFalse()
            hasActiveFlashPass(now).shouldBeFalse()
        }
        with(result[2]) {
            hasActiveParking(now).shouldBeFalse()
            hasActiveDiningPlan(now).shouldBeTrue()
            hasActiveFlashPass(now).shouldBeFalse()
        }
        with(result[3]) {
            hasActiveParking(now).shouldBeFalse()
            hasActiveDiningPlan(now).shouldBeFalse()
            hasActiveFlashPass(now).shouldBeTrue()
            redeemables.forEach {
                it.licensePlate.isNullOrEmpty()
                it.licensePlate2.isNullOrEmpty()
            }
        }
        with(result[4]) {
            hasActiveParking(now).shouldBeTrue()
            hasActiveDiningPlan(now).shouldBeFalse()
            hasActiveFlashPass(now).shouldBeFalse()
            redeemables.forEach {
                it.licensePlate2 shouldBe "FB9JO87"
                it.licensePlate shouldBe "EB9JO87"
            }
        }
        with(result[5]) {
            hasActiveParking(now).shouldBeFalse()
            hasActiveDiningPlan(now).shouldBeFalse()
            hasActiveFlashPass(now).shouldBeFalse()
        }
    }

    @Test
    fun `list of CouponApiModels when mapped returns a list of coupons`() {
        // Given
        createMapper()
        val fakeCouponApiModels = FakeFolioApi.fakeCoupons.coupons

        // When
        val result = underTest.mapApiModelsToCoupons(
            apiModels = fakeCouponApiModels,
            mediaNumber = "6547457",
            redemptionDate = "2021-01-21T00:00:00",
        )

        // Then
        result.size shouldBe fakeCouponApiModels.count { it.validDates.isNotEmpty() }

        with(result.first()) {
            name shouldBe fakeCouponApiModels.first().name
            type shouldBe CouponType.RETAIL
        }
    }

    @Test
    fun `given different pass types when mapped returns correct pricing model`() {
        // Given
        createMapper()
        val fakeApiModels = FakeFolioApi.fakePasses.passes

        // When
        val result = underTest.mapPasses(fakeApiModels)

        // Then
        result.count() shouldBe fakeApiModels.count()
        result.first().pricing.shouldBeInstanceOf<OneOff>()
        result.last().pricing.shouldBeInstanceOf<Monthly>()
    }

    @Test
    fun `given a coupon when mapped then model is returned`() {
        createMapper()
        val fakeApiModel = FakeFolioApi.fakeCouponDetail
        val result = underTest.mapCouponDetail(fakeApiModel)
        result.name shouldBe fakeApiModel.name

        val fakeApiModel2 = FakeFolioApi.fakeCouponDetailEmpty
        val result2 = underTest.mapCouponDetail(fakeApiModel2)
        result2.displayDate.isEmpty()
    }

    @Test
    fun `given a folio order has no name stored when folio is mapped then the name is returned empty`() {
        // Given
        createMapper()
        val fakeFolio = FakeFolioApi.fakeOrderItems.folios.first().copy(
            firstName = null,
            lastName = null,
        )

        // When
        val result = underTest.mapFolio(fakeFolio)

        result?.firstName?.isEmpty()
        result?.lastName?.isEmpty()
    }

    @Test
    fun `given a folio order has no name stored when folio is mapped then the name is returned empty data`() {
        // Given
        createMapper()
        val fakeFolio = FakeFolioApi.fakeOrderItems.folios[4]

        // When
        val result = underTest.mapFolio(fakeFolio)

        result?.firstName?.isEmpty()
        result?.lastName?.isEmpty()
    }

    private fun createMapper() {
        dateTimeProvider = get()
        val stringResolver: StringResolver = get()

        underTest = PassRepositoryMapper(
            dateTimeProvider = dateTimeProvider,
            stringResolver = stringResolver,
        )
    }
}

private val fakeFolio = FolioDbModel(
    id = "1234",
    passTitle = "My Pass",
    homeParkId = 1,
    firstName = "Legolas",
    lastName = "Greenleaf",
    mediaNumber = "12345",
    passType = SEASON.name,
    passLevel = GOLD.name,
    parkIds = listOf(1, 2, 3),
    hasLoyalty = false,
    colorCode = "",
    rawPassLevel = SEASON.name,
    hasParkingCoupon = false,
    isActive = true,
    redemptionDate = "2021-01-21T00:00:00",
    isAllParkPassport = true,
    passTypeId = 1L,
)

private val fakeSpeedyFolio = FolioDbModel(
    id = "1234",
    passTitle = "My Pass",
    homeParkId = 1,
    firstName = "Legolas",
    lastName = "Greenleaf",
    mediaNumber = "12345",
    passType = DAY.name,
    passLevel = SPEEDY.name,
    parkIds = listOf(1, 2, 3),
    hasLoyalty = false,
    colorCode = "",
    rawPassLevel = DAY.name,
    hasParkingCoupon = false,
    isActive = true,
    redemptionDate = "2021-01-21T00:00:00",
    isAllParkPassport = true,
    passTypeId = 1L,
)

private val fakeRedeemableSpeedy = FolioRedeemableDbModel(
    id = "123",
    folioId = "1234",
    validRange = DateTimeRange(
        from = DateTime(2023, 1, 1),
        to = DateTime(2099, 1, 1),
    ),
    type = PARKING.name,
    name = "",
    licensePlate2 = "FB9JO87",
    licensePlate = "EB9JO87",
    hasSpeedy = true,
    isAllParkPassport = true,
    passTypeId = 1L,
)

private val fakeRedeemable = FolioRedeemableDbModel(
    id = "123",
    folioId = "1234",
    validRange = DateTimeRange(
        from = DateTime(2023, 1, 1),
        to = DateTime(2099, 1, 1),
    ),
    type = GATE_ADMISSION.name,
    name = "",
    licensePlate2 = "",
    licensePlate = "",
    hasSpeedy = true,
    isAllParkPassport = true,
    passTypeId = 1L,
)

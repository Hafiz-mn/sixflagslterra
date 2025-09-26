package com.sixflags.kmp.passes.presentation.buypass

import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASS_MONTHLYPAYMENTS_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASS_ONLINESTARTING_CAPTION
import com.sixflags.kmp.core.ui.model.PassColorUiModel.DIAMOND
import com.sixflags.kmp.core.ui.model.PassColorUiModel.GOLD
import com.sixflags.kmp.core.ui.model.PassColorUiModel.OTHER
import com.sixflags.kmp.core.ui.model.PassColorUiModel.PLATINUM
import io.kotest.inspectors.shouldForOne
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.Test
import org.koin.core.component.get

internal class BuyPassUiMapperTest : BaseTest<BuyPassUiMapper>() {

    override lateinit var underTest: BuyPassUiMapper

    @Test
    fun `given a set of products when mapped correct colors are set`() {
        // Given
        val fakeProducts = FakePassRepository.fakePassProducts
        createMapper()

        // When
        val result = underTest.mapProducts(fakeProducts, "123", "123", true)

        // Then
        with(result) {
            result.size shouldBe fakeProducts.size // Group Pass

            shouldForOne {
                it.passColor shouldBe GOLD
            }
            shouldForOne {
                it.passColor shouldBe PLATINUM
            }
            shouldForOne {
                it.passColor shouldBe DIAMOND
            }
            shouldForOne {
                it.passColor shouldBe OTHER
            }
        }
    }

    @Test
    fun `given a set of products when mapped correct text is displayed`() {
        // Given
        val fakeProducts = FakePassRepository.fakePassProducts
        createMapper()

        // When
        val result = underTest.mapProducts(fakeProducts, "", "", false)

        // Then
        with(result.first { it.passColor == OTHER }) {
            prePriceCaption shouldBe BUYPASS_ONLINESTARTING_CAPTION
            postPriceCaption.shouldBeNull()
            includeMonthSuffix.shouldBeFalse()
        }
        with(result.first { it.passColor == GOLD }) {
            prePriceCaption.shouldBeNull()
            postPriceCaption shouldBe BUYPASS_MONTHLYPAYMENTS_CAPTION
            includeMonthSuffix.shouldBeTrue()
        }
    }

    @Test
    fun `given a park, group pass options are created correctly`() {
        // given
        val fakePark = FakeParkRepository.fakeParks.first()
        createMapper()

        // when
        val options = underTest.createGroupPassOptions(
            groupPassInquiryUrl = fakePark.groupPassInquiryUrl,
            groupPassPurchaseUrl = fakePark.groupPassPurchaseUrl,
            qmSID = "",
            qmUID = "",
        )

        // then
        options.size shouldBe 4
        options.first().url shouldBe fakePark.groupPassPurchaseUrl
        options[1].url shouldBe fakePark.groupPassInquiryUrl
        options[2].url shouldBe fakePark.groupPassInquiryUrl
        options.last().url shouldBe fakePark.groupPassInquiryUrl
    }

    private fun createMapper() {
        underTest = BuyPassUiMapper(
            stringResolver = get(),
        )
    }
}

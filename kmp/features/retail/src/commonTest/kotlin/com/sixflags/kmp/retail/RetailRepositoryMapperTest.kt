package com.sixflags.kmp.retail

import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.retail.domain.RetailRepositoryMapper
import com.sixflags.kmp.retail.fakes.FakeRetailApi
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.test.Test

internal class RetailRepositoryMapperTest : BaseTest<RetailRepositoryMapper>() {

    override lateinit var underTest: RetailRepositoryMapper

    @Test
    fun `shop received from api is mapped correctly to previews`() {
        createMapper()
        val fakeApiModel = FakeRetailApi.fakeShops
        val result = underTest.mapPreviews(fakeApiModel)
        result.first().id shouldBe 20097
        result.first().name shouldBe "Coaster Candy"
        result.first().isFeatured shouldBe true
        result.first().imageUrl shouldNotBe ""
    }

    @Test
    fun `shop received from api is mapped correctly to shops`() {
        createMapper()
        val fakeApiModel = FakeRetailApi.fakeShops.shops
        val result = underTest.mapShopApiModels(fakeApiModel)
        result.first().id shouldBe 20097
        result.first().name shouldBe "Coaster Candy"
        result.first().isFeatured shouldBe true
        result.first().imageUrl shouldNotBe ""
    }

    private fun createMapper() {
        underTest = RetailRepositoryMapper()
    }
}

package com.sixflags.kmp.retail.presentation

import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeRetailRepository
import com.sixflags.kmp.core.utils.StringResolver
import io.kotest.matchers.shouldBe
import org.junit.Test
import org.koin.test.get

internal class RetailUiMapperTest : BaseTest<RetailUiMapper>() {

    override lateinit var underTest: RetailUiMapper

    @Test
    fun `given Shops are mapped correctly to ShopUiModels`() {
        // Given
        createMapper()
        val fakeShops = FakeRetailRepository.fakeShops

        // When
        val result = underTest.mapShops(fakeShops, true)

        // Then
        result.first().name shouldBe fakeShops.first().name
        result.first().location.latitude shouldBe fakeShops.first().location.latitude
    }

    private fun createMapper(
        stringResolver: StringResolver = get(),
    ) {
        underTest = RetailUiMapper(
            stringResolver = stringResolver,
        )
    }
}

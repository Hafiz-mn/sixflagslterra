package com.sixflags.kmp.passes.presentation.orders

import com.sixflags.kmp.core.domain.pass.model.EComOrder
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeDateTimeProvider
import io.kotest.matchers.shouldBe
import org.junit.Test

internal class OrdersUiMapperTest : BaseTest<OrdersUiMapper>() {

    override lateinit var underTest: OrdersUiMapper

    private val dateTimeProvider = FakeDateTimeProvider()

    @Test
    fun `given Order is mapped correctly to a OrderUiModel`() {
        // Given
        createMapper()
        val eComOrder = EComOrder(
            date = dateTimeProvider.now(),
            number = "7856438563",
        )

        // When
        val result = underTest.mapOrder(eComOrder = eComOrder)

        // Then
        result.date shouldBe "January 06, 2023"
    }

    private fun createMapper() {
        underTest = OrdersUiMapper()
    }
}

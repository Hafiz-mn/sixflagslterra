package com.sixflags.kmp.dining.presentation

import com.sixflags.kmp.core.domain.restaurant.model.BagTotal
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.utils.StringResolver
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.koin.core.component.inject
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BagTotalExtTest : BaseTest<BagTotal>() {

    private val stringResolver: StringResolver by inject()
    override lateinit var underTest: BagTotal

    @Test
    fun `when bag total has discount then discount is appended to ui model`() = startTest {
        underTest = BagTotal(
            subTotal = 1.1,
            discount = 1.1,
            tax = 1.0,
            tenders = 0.0,
            surcharge = 0.0,
            totalDue = 1.0,
        )

        val result = underTest.toUiModel(stringResolver)
        result.lines.count() shouldBe 3
    }

    @Test
    fun `when bag total has tenders then tenders is appended to ui model`() = startTest {
        underTest = BagTotal(
            subTotal = 1.1,
            discount = 1.1,
            tax = 1.0,
            tenders = 1.0,
            surcharge = 0.0,
            totalDue = 1.0,
        )

        val result = underTest.toUiModel(stringResolver)
        result.lines.count() shouldBe 4
    }

    @Test
    fun `when bag total has service charge then service charge is appended to ui model`() = startTest {
        underTest = BagTotal(
            subTotal = 1.1,
            discount = 1.1,
            tax = 1.0,
            tenders = 1.0,
            surcharge = 2.0,
            totalDue = 1.0,
        )

        val result = underTest.toUiModel(stringResolver)
        result.lines.count() shouldBe 5
    }
}

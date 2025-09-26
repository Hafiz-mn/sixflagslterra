package com.sixflags.kmp.map.presentation.filters

import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeMapRepository
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.ALL
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.NONE
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.PART
import io.kotest.matchers.shouldBe
import org.junit.Test

internal class FiltersUiMapperTest : BaseTest<FiltersUiMapper>() {

    override lateinit var underTest: FiltersUiMapper

    @Test
    fun `given a list of categories and selected ids, a fully selected filter set can be generated correctly`() {
        // Given
        val fakeCategories = FakeMapRepository.fakeMapCategories
        val fakeSelectedIds = listOf(2)
        createMapper()

        // When
        val result = underTest.mapCategories(fakeCategories, fakeSelectedIds)

        // Then
        result.first().isSelected shouldBe ALL
        result.first().children.forEach { it.isSelected shouldBe ALL }
    }

    @Test
    fun `given a list of categories and selected ids, a partly selected filter set can be generated correctly`() {
        // Given
        val fakeCategories = FakeMapRepository.fakeMapCategories
        val fakeSelectedIds = listOf(4)
        createMapper()

        // When
        val result = underTest.mapCategories(fakeCategories, fakeSelectedIds)

        // Then
        result[1].isSelected shouldBe PART
        result[1].children.first().isSelected shouldBe ALL
        result[1].children.last().isSelected shouldBe NONE
    }

    @Test
    fun `given a list of categories and selected ids, a filter set with no selections can be generated correctly`() {
        // Given
        val fakeCategories = FakeMapRepository.fakeMapCategories
        val fakeSelectedIds = listOf(6)
        createMapper()

        // When
        val result = underTest.mapCategories(fakeCategories, fakeSelectedIds)

        // Then
        result.last().isSelected shouldBe ALL
    }

    private fun createMapper() {
        underTest = FiltersUiMapper()
    }
}

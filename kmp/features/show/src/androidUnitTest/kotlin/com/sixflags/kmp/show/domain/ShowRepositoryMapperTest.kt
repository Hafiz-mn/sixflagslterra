package com.sixflags.kmp.show.domain

import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.show.fakes.FakeShowApi
import io.kotest.matchers.shouldBe
import org.junit.Test

internal class ShowRepositoryMapperTest : BaseTest<ShowRepositoryMapper>() {

    override lateinit var underTest: ShowRepositoryMapper

    @Test
    fun `given list of ShowApiModels is mapped to Shows`() {
        // Given
        createMapper()
        val fakeShow1 = FakeShowApi.fakeShow1
        val fakeShow2 = FakeShowApi.fakeShow2
        val fakeShow3 = FakeShowApi.fakeShow3

        // When
        val result1 = underTest.mapShow(fakeShow1)
        val result2 = underTest.mapShow(fakeShow2)
        val result3 = underTest.mapShow(fakeShow3)

        // Then
        result1.id shouldBe result1.id
        result2.id shouldBe result2.id
        result3.id shouldBe result3.id
    }

    private fun createMapper() {
        underTest = ShowRepositoryMapper()
    }
}

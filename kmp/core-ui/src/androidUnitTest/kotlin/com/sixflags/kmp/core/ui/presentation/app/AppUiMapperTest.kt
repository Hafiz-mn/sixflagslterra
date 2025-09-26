package com.sixflags.kmp.core.ui.presentation.app

import com.sixflags.kmp.core.test.BaseTest
import org.koin.test.get

internal class AppUiMapperTest : BaseTest<AppUiMapper>() {
    override lateinit var underTest: AppUiMapper
    // Todo: Fix these tests in a separate tasks
    /*@Test
    fun `given a list of passes and parks, a list of nav drawer ui models is created`() {
        // Given
        val passes = FakePassRepository.fakePasses
        val parks = FakeParkRepository.fakeParks

        // When
        createMapper()
        val navDrawerModels = underTest.mapPasses(passes, parks)

        // Then
        (navDrawerModels[1].subItems.first() as NavDrawerSubItem.Park).parkId shouldBe parks.first().id
        (navDrawerModels[1].subItems.first() as NavDrawerSubItem.Park).parkName shouldBe parks.first().name
    }

    private fun createMapper(
        stringResolver: StringResolver = get(),
    ) {
        underTest = AppUiMapper(stringResolver)
    }*/
}

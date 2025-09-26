package com.sixflags.kmp.dining.presentation.menuitem

import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.Header
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.MultiSelectOption
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.SingleSelectOption
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.Test
import org.koin.core.component.get

internal class MenuItemUiMapperTest : BaseTest<MenuItemUiMapper>() {

    override lateinit var underTest: MenuItemUiMapper

    @Test
    fun `when mapping a menu with extras and flavours, these are returned with headers`() {
        val fakeMenuItem =
            FakeRestaurantRepository.fakeRichMenu.first().menuItems.first() as RichMenuItem
        createMapper()

        val result = underTest.mapMenuItemOptions(fakeMenuItem, selectedExtraIds = emptyList())

        with(result) {
            // Plus 2 for two headers
            count() shouldBe fakeMenuItem.extras.count() + fakeMenuItem.flavors.count() + 2
            get(0).shouldBeInstanceOf<Header>()
            get(1).shouldBeInstanceOf<MultiSelectOption>()
            get(2).shouldBeInstanceOf<MultiSelectOption>()
            get(3).shouldBeInstanceOf<MultiSelectOption>()
            get(4).shouldBeInstanceOf<Header>()
            get(5).shouldBeInstanceOf<SingleSelectOption>()
            get(6).shouldBeInstanceOf<SingleSelectOption>()
            get(7).shouldBeInstanceOf<SingleSelectOption>()
        }
    }

    @Test
    fun `when mapping a menu with extras and no flavours, then no flavour header is returned`() {
        val fakeMenuItem =
            FakeRestaurantRepository.fakeRichMenu.first().menuItems[1] as RichMenuItem
        createMapper()

        val result = underTest.mapMenuItemOptions(fakeMenuItem, emptyList())

        with(result) {
            // Plus 1 for header
            count() shouldBe fakeMenuItem.extras.count() + 1
            get(0).shouldBeInstanceOf<Header>()
            get(1).shouldBeInstanceOf<MultiSelectOption>()
        }
    }

    @Test
    fun `when mapping a menu item with combos, each header and options are returned`() {
        val fakeMenuItem =
            FakeRestaurantRepository.fakeRichMenu.first().menuItems[2] as RichMenuItem

        createMapper()

        val result = underTest.mapMenuItemOptions(fakeMenuItem, emptyList())

        with(result) {
            // Plus 1 for header
            count() shouldBe fakeMenuItem.combos.first().options.count() + 1
            get(0).shouldBeInstanceOf<Header>()
            get(1).shouldBeInstanceOf<SingleSelectOption>()
            get(2).shouldBeInstanceOf<SingleSelectOption>()
        }
    }

    private fun createMapper(
        stringResolver: StringResolver = get(),
    ) {
        underTest = MenuItemUiMapper(stringResolver)
    }
}

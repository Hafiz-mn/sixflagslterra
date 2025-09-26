package com.sixflags.kmp.show.presentation

import com.sixflags.kmp.core.domain.show.model.ShowType
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.DATE_RANGE_CONTENT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SHOW_TYPE_ALL_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SHOW_TYPE_ENTERTAINMENT_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SHOW_TYPE_SHOWS_LABEL
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.show.presentation.model.ShowTypeUiModel
import com.sixflags.kmp.show.presentation.showlist.model.ShowTypeFilterUiModel
import com.soywiz.klock.DateTime
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.Test
import org.koin.test.get

internal class ShowUiMapperTest : BaseTest<ShowUiMapper>() {
    override lateinit var underTest: ShowUiMapper

    @Test
    fun `show types mapped correctly to show type ui models`() {
        createMapper()

        underTest.mapShowType(ShowType.SHOWS) shouldBe ShowTypeUiModel.SHOWS
        underTest.mapShowType(ShowType.MEET_AND_GREET) shouldBe ShowTypeUiModel.MEET_AND_GREET
        underTest.mapShowType(ShowType.ENTERTAINMENT) shouldBe ShowTypeUiModel.ENTERTAINMENT
        underTest.mapShowType(ShowType.UNKNOWN) shouldBe ShowTypeUiModel.UNKNOWN
    }

    @Test
    fun `show type ui models mapped correctly to show types`() {
        createMapper()

        underTest.mapShowTypeUiModel(ShowTypeUiModel.SHOWS) shouldBe ShowType.SHOWS
        underTest.mapShowTypeUiModel(ShowTypeUiModel.MEET_AND_GREET) shouldBe ShowType.MEET_AND_GREET
        underTest.mapShowTypeUiModel(ShowTypeUiModel.ENTERTAINMENT) shouldBe ShowType.ENTERTAINMENT
        underTest.mapShowTypeUiModel(ShowTypeUiModel.UNKNOWN) shouldBe ShowType.UNKNOWN
    }

    @Test
    fun `given a more than one show type available correct filter options are returned`() {
        // given
        val showTypes = setOf(ShowType.SHOWS, ShowType.ENTERTAINMENT)

        createMapper()

        // when
        val filters = underTest.createShowListFilters(showTypes)

        // then
        filters shouldContainExactly listOf(
            ShowTypeFilterUiModel(
                type = null,
                label = SHOW_TYPE_ALL_LABEL,
                isSelected = true,
            ),
            ShowTypeFilterUiModel(
                type = ShowTypeUiModel.ENTERTAINMENT,
                label = SHOW_TYPE_ENTERTAINMENT_LABEL,
                isSelected = false,
            ),
            ShowTypeFilterUiModel(
                type = ShowTypeUiModel.SHOWS,
                label = SHOW_TYPE_SHOWS_LABEL,
                isSelected = false,
            ),
        )
    }

    @Test
    fun `given a single show type available empty filter options list is returned`() {
        // given
        val showTypes = setOf(ShowType.SHOWS)

        createMapper()

        // when
        val filters = underTest.createShowListFilters(showTypes)

        // then
        filters.shouldBeEmpty()
    }

    @Test
    fun `given matching start and end show dates only day and month are returned on map show date`() {
        // given
        val dates = listOf(
            DateTime(year = 2023, month = 5, day = 4),
            DateTime(year = 2023, month = 5, day = 4),
        )

        createMapper()

        // when
        val date = underTest.mapShowDate(dates)

        // then
        date shouldBe "May 04"
    }

    @Test
    fun `given different start and end show dates date range is returned on map show date`() {
        // given
        val dates = listOf(
            DateTime(year = 2023, month = 5, day = 4),
            DateTime(year = 2023, month = 6, day = 4),
        )

        createMapper()

        // when
        val date = underTest.mapShowDate(dates)

        // then
        date shouldBe DATE_RANGE_CONTENT
    }

    @Test
    fun `given empty dates list null is returned on map show date`() {
        // given
        val dates = emptyList<DateTime>()

        createMapper()

        // when
        val date = underTest.mapShowDate(dates)

        // then
        date shouldBe null
    }

    private fun createMapper(
        stringResolver: StringResolver = get(),
        dateTimeProvider: DateTimeProvider = get(),
        localeProvider: LocaleProvider = get(),
    ) {
        underTest = ShowUiMapper(
            stringResolver = stringResolver,
            dateTimeProvider = dateTimeProvider,
            localeProvider = localeProvider,
        )
    }
}

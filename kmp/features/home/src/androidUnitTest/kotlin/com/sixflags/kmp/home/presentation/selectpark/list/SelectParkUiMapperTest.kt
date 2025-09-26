package com.sixflags.kmp.home.presentation.selectpark.list

import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeLocaleProvider
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.home.presentation.selectpark.SelectParkUiMapper
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.SelectParkUiModel
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.StateHeader
import io.kotest.inspectors.shouldForAll
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.test.get
import kotlin.test.Test

internal class SelectParkUiMapperTest : BaseTest<SelectParkUiMapper>() {

    override lateinit var underTest: SelectParkUiMapper

    @Test
    fun `Given location is provided when parks are mapped, location is displayed and state headers are not`() =
        startTest {
            val fakeLocation = FakeLocationHandler.awayFromParkLocation
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = fakeLocation,
                locationSink = MutableSharedFlow(),
            )

            createMapper(fakeLocationHandler)

            val result = underTest.mapParks(FakeParkRepository.fakeParks, fakeLocation)

            with(result) {
                count() shouldBe 6
                this.shouldForAll {
                    it.shouldBeInstanceOf<SelectParkUiModel>()
                    it.distanceText.shouldNotBeNull()
                }
            }
        }

    @Test
    fun `Given location is not provided when parks are mapped, location is not displayed and state headers are`() =
        startTest {
            val fakeLocation = FakeLocationHandler.awayFromParkLocation
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = false,
                currentLocation = fakeLocation,
                locationSink = MutableSharedFlow(),
            )

            createMapper(fakeLocationHandler)

            val result = underTest.mapParks(FakeParkRepository.fakeParks, null)

            with(result) {
                count() shouldBe 9
                val stateHeader = first()
                stateHeader.shouldBeInstanceOf<StateHeader>()
                val park = last()
                park.shouldBeInstanceOf<SelectParkUiModel>()

                val parks = filterIsInstance<SelectParkUiModel>()
                parks.shouldForAll { it.distanceText.shouldBeNull() }
            }
        }

    @Test
    fun `Given location is provided when parks are mapped, distance to park is localized`() =
        startTest {
            val fakeLocation = FakeLocationHandler.awayFromParkLocation
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = fakeLocation,
                locationSink = MutableSharedFlow(),
            )

            createMapper(
                locationHandler = fakeLocationHandler,
                localeProvider = FakeLocaleProvider(locale = "es"),
            )

            val result = underTest.mapParks(FakeParkRepository.fakeParks, fakeLocation)

            with(result) {
                count() shouldBe 6
                this.shouldForAll {
                    it.shouldBeInstanceOf<SelectParkUiModel>()
                    it.distanceText.shouldNotBeNull()
                }
            }
        }

    private fun createMapper(
        locationHandler: LocationHandler,
        stringResolver: StringResolver = get(),
        localeProvider: LocaleProvider = FakeLocaleProvider(),
    ) {
        underTest = SelectParkUiMapper(
            locationHandler,
            stringResolver,
            localeProvider,
        )
    }
}

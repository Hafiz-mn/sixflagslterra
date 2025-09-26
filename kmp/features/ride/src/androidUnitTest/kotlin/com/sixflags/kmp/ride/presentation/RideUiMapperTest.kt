package com.sixflags.kmp.ride.presentation

import com.sixflags.kmp.core.domain.ride.model.RideAttributes
import com.sixflags.kmp.core.domain.ride.model.RideType
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_STATS_DURATION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_STATS_ELEVATION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_STATS_INTRODUCED
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_STATS_LENGTH
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_STATS_TOPSPEED
import com.sixflags.kmp.core.ui.model.RideTypeUiModel
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideStatType
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideStatValue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.koin.test.get
import kotlin.test.Test

internal class RideUiMapperTest : BaseTest<RideUiMapper>() {

    override lateinit var underTest: RideUiMapper

    @Test
    fun `ride types mapped correctly to ride type ui models`() {
        createMapper()

        underTest.mapRideType(RideType.THRILL) shouldBe RideTypeUiModel.THRILL
        underTest.mapRideType(RideType.FAMILY) shouldBe RideTypeUiModel.FAMILY
        underTest.mapRideType(RideType.KIDS) shouldBe RideTypeUiModel.KIDS
        underTest.mapRideType(RideType.FRIGHT_FEST) shouldBe RideTypeUiModel.FRIGHT_FEST
        underTest.mapRideType(RideType.WATER) shouldBe RideTypeUiModel.WATER
        underTest.mapRideType(RideType.MAZE) shouldBe RideTypeUiModel.MAZE
        underTest.mapRideType(RideType.SCARY) shouldBe RideTypeUiModel.SCARY
        underTest.mapRideType(RideType.HIP) shouldBe RideTypeUiModel.HIP
        underTest.mapRideType(RideType.HOLIDAY_ATTRACTION) shouldBe RideTypeUiModel.HOLIDAY_ATTRACTION
        underTest.mapRideType(RideType.UNKNOWN) shouldBe RideTypeUiModel.UNKNOWN
    }

    @Test
    fun `ride type ui models mapped correctly to ride types`() {
        createMapper()

        underTest.mapRideTypeUiModel(RideTypeUiModel.THRILL) shouldBe RideType.THRILL
        underTest.mapRideTypeUiModel(RideTypeUiModel.FAMILY) shouldBe RideType.FAMILY
        underTest.mapRideTypeUiModel(RideTypeUiModel.KIDS) shouldBe RideType.KIDS
        underTest.mapRideTypeUiModel(RideTypeUiModel.FRIGHT_FEST) shouldBe RideType.FRIGHT_FEST
        underTest.mapRideTypeUiModel(RideTypeUiModel.WATER) shouldBe RideType.WATER
        underTest.mapRideTypeUiModel(RideTypeUiModel.MAZE) shouldBe RideType.MAZE
        underTest.mapRideTypeUiModel(RideTypeUiModel.SCARY) shouldBe RideType.SCARY
        underTest.mapRideTypeUiModel(RideTypeUiModel.HIP) shouldBe RideType.HIP
        underTest.mapRideTypeUiModel(RideTypeUiModel.HOLIDAY_ATTRACTION) shouldBe RideType.HOLIDAY_ATTRACTION
        underTest.mapRideTypeUiModel(RideTypeUiModel.UNKNOWN) shouldBe RideType.UNKNOWN
    }

    @Test
    fun `map ride attributes return stats list when attributes are available`() {
        createMapper()

        underTest.mapRideAttributesToStats(
            RideAttributes(
                duration = "1",
                elevation = "10 ft",
                introduced = "1992",
                manufacturer = "",
                topSpeed = "49 mph",
                trackLength = "130 ft",
            ),
        ).shouldContainExactly(
            RideStatValue(RideStatType.TOP_SPEED, RIDEDETAILS_STATS_TOPSPEED, "49 mph"),
            RideStatValue(RideStatType.ELEVATION, RIDEDETAILS_STATS_ELEVATION, "10 ft"),
            RideStatValue(RideStatType.LENGTH, RIDEDETAILS_STATS_LENGTH, "130 ft"),
            RideStatValue(RideStatType.DURATION, RIDEDETAILS_STATS_DURATION, "1"),
            RideStatValue(RideStatType.INTRODUCED, RIDEDETAILS_STATS_INTRODUCED, "1992"),
        )
    }

    @Test
    fun `map ride attributes return empty stats list when attributes are not available`() {
        createMapper()

        underTest.mapRideAttributesToStats(
            RideAttributes(
                duration = null,
                elevation = null,
                introduced = null,
                manufacturer = null,
                topSpeed = null,
                trackLength = null,
            ),
        ).shouldBeEmpty()
    }

    private fun createMapper() {
        underTest = RideUiMapper(
            stringResolver = get(),
        )
    }
}

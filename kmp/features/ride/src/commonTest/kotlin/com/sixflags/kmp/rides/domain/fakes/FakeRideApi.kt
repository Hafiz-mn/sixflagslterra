package com.sixflags.kmp.rides.domain.fakes

import com.sixflags.kmp.core.api.data.api.core.model.ImageApiModel
import com.sixflags.kmp.core.api.data.api.core.model.LocationApiModel
import com.sixflags.kmp.core.api.data.api.core.model.SeasonApiModel
import com.sixflags.kmp.core.api.data.api.ride.RideApi
import com.sixflags.kmp.core.api.data.api.ride.model.RideApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RideAttributesApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RidePreviewApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RideStatusApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RideThrillLevelApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RideTypeApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RidesApiModel
import com.sixflags.kmp.core.test.FakeApi
import io.ktor.client.utils.EmptyContent.status

@Suppress("ktlint:standard:max-line-length")
internal class FakeRideApi(
    override val isError: Boolean,
) : RideApi, FakeApi {
    override suspend fun fetchRides(parkId: Int) = apiResult {
        RidesApiModel(
            rides = fakeRides,
        )
    }

    override suspend fun fetchRide(rideId: Int) = apiResult { fakeRideDetails }

    companion object {
        const val FRIGHT_FEST_RIDE_ID = 10
        const val HOLIDAY_IN_PARK_RIDE_ID = 7

        val fakeRides = listOf(
            RidePreviewApiModel(
                id = 1,
                rideType = listOf(RideTypeApiModel.THRILL),
                isFeatured = true,
                isFlashPassEligible = false,
                name = "AQUAMAN: Power Wave",
                thumbnailUrl = "",
                waitTime = null,
                location = LocationApiModel(
                    latitude = 0.0,
                    longitude = 0.0,
                ),
                seasonal = emptyList(),
                status = RideStatusApiModel.OPEN,
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                isSensource = false,
            ),
            RidePreviewApiModel(
                id = 2,
                rideType = listOf(RideTypeApiModel.HOLIDAY_ATTRACTION),
                isFeatured = true,
                isFlashPassEligible = true,
                name = "BATMAN: The Ride",
                thumbnailUrl = "",
                waitTime = null,
                location = LocationApiModel(
                    latitude = 32.758076,
                    longitude = -97.066915,
                ),
                seasonal = emptyList(),
                status = RideStatusApiModel.CLOSED,
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                isSensource = false,
            ),
            RidePreviewApiModel(
                id = 3,
                rideType = listOf(RideTypeApiModel.FAMILY),
                isFeatured = true,
                isFlashPassEligible = false,
                name = "BATWING",
                thumbnailUrl = "",
                waitTime = null,
                location = LocationApiModel(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                seasonal = emptyList(),
                status = RideStatusApiModel.TEMPORARILY_CLOSED,
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                isSensource = false,
            ),
            RidePreviewApiModel(
                id = 4,
                rideType = listOf(RideTypeApiModel.FRIGHT_FEST),
                isFeatured = true,
                isFlashPassEligible = false,
                name = "BATWING",
                thumbnailUrl = "",
                waitTime = null,
                location = LocationApiModel(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                seasonal = emptyList(),
                status = RideStatusApiModel.TEMPORARILY_CLOSED_DUE_TO_WEATHER,
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                isSensource = false,
            ),
            RidePreviewApiModel(
                id = 5,
                rideType = listOf(RideTypeApiModel.HIP),
                isFeatured = true,
                isFlashPassEligible = false,
                name = "BATWING",
                thumbnailUrl = "",
                waitTime = null,
                location = LocationApiModel(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                seasonal = emptyList(),
                status = RideStatusApiModel.CLOSED_FOR_SEASON,
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                isSensource = false,
            ),
            RidePreviewApiModel(
                id = 6,
                rideType = listOf(RideTypeApiModel.SCARY),
                isFeatured = true,
                isFlashPassEligible = false,
                name = "BATWING",
                thumbnailUrl = "",
                waitTime = null,
                location = LocationApiModel(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                seasonal = emptyList(),
                status = RideStatusApiModel.TEMPORARILY_CLOSED,
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                isSensource = false,
            ),
            RidePreviewApiModel(
                id = 7,
                rideType = listOf(RideTypeApiModel.WATER),
                isFeatured = true,
                isFlashPassEligible = false,
                name = "BATWING",
                thumbnailUrl = "",
                waitTime = null,
                location = LocationApiModel(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                seasonal = listOf(
                    SeasonApiModel(
                        isFrightFest = false,
                        isHolidayInPark = true,
                    ),
                ),
                status = RideStatusApiModel.TEMPORARILY_CLOSED,
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                isSensource = false,
            ),
            RidePreviewApiModel(
                id = 8,
                rideType = listOf(RideTypeApiModel.MAZE),
                isFeatured = true,
                isFlashPassEligible = false,
                name = "BATWING",
                thumbnailUrl = "",
                waitTime = null,
                location = LocationApiModel(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                seasonal = emptyList(),
                status = RideStatusApiModel.TEMPORARILY_CLOSED,
                isSensource = false,
            ),
            RidePreviewApiModel(
                id = 9,
                rideType = listOf(RideTypeApiModel.KIDS),
                isFeatured = true,
                isFlashPassEligible = false,
                name = "Kids Ride",
                thumbnailUrl = "",
                waitTime = null,
                location = LocationApiModel(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                seasonal = emptyList(),
                status = RideStatusApiModel.COMING_SOON,
                landscapeImageUrl = null,
                squareImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                isSensource = false,
            ),
            RidePreviewApiModel(
                id = 10,
                rideType = listOf(),
                isFeatured = true,
                isFlashPassEligible = false,
                name = "Unknown ride",
                thumbnailUrl = "",
                waitTime = null,
                location = LocationApiModel(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                seasonal = listOf(
                    SeasonApiModel(
                        isFrightFest = true,
                        isHolidayInPark = true,
                    ),
                ),
                status = RideStatusApiModel.TEMPORARILY_CLOSED,
                landscapeImageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                squareImageUrl = null,
                isSensource = false,
            ),
        )

        val fakeRideDetails = RideApiModel(
            id = 1,
            name = "AQUAMAN: Power Wave",
            parkSection = "In front of Le Monstre",
            description = "description",
            rideType = listOf(RideTypeApiModel.THRILL),
            isFeatured = true,
            isNew = false,
            isRegularSeason = true,
            isFeeRequired = false,
            isFlashPassEligible = false,
            flashPassUrl = "",
            thumbnailUrl = "",
            images = listOf(
                ImageApiModel(
                    imageUrl = "",
                    thumbnailUrl = "",
                ),
            ),
            videoUri = null,
            waitTime = null,
            location = LocationApiModel(
                latitude = 0.0,
                longitude = 0.0,
            ),
            tagLine = null,
            adaGuidelinesUri = null,
            rideInfoUri = null,
            minimumHeight = 52.00,
            minimumHeightDisplay = "132.1 cm (52\")",
            thrillLevel = RideThrillLevelApiModel.MILD,
            rideAttributes = RideAttributesApiModel(
                duration = "2:30",
                elevation = "116 ft",
                introduced = "1992",
                manufacturer = null,
                topSpeed = "47 mph",
                trackLength = "935 ft",
            ),
            seasonal = emptyList(),
            status = RideStatusApiModel.OPEN,
            isSensource = true,
        )
    }
}

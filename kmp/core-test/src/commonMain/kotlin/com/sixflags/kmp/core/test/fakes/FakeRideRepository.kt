package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.domain.ride.RideRepository
import com.sixflags.kmp.core.domain.ride.model.Ride
import com.sixflags.kmp.core.domain.ride.model.RideAttributes
import com.sixflags.kmp.core.domain.ride.model.RidePreview
import com.sixflags.kmp.core.domain.ride.model.RideStatus
import com.sixflags.kmp.core.domain.ride.model.RideThrillLevel
import com.sixflags.kmp.core.domain.ride.model.RideType.FAMILY
import com.sixflags.kmp.core.domain.ride.model.RideType.FRIGHT_FEST
import com.sixflags.kmp.core.domain.ride.model.RideType.HIP
import com.sixflags.kmp.core.domain.ride.model.RideType.HOLIDAY_ATTRACTION
import com.sixflags.kmp.core.domain.ride.model.RideType.KIDS
import com.sixflags.kmp.core.domain.ride.model.RideType.MAZE
import com.sixflags.kmp.core.domain.ride.model.RideType.SCARY
import com.sixflags.kmp.core.domain.ride.model.RideType.THRILL
import com.sixflags.kmp.core.domain.ride.model.RideType.UNKNOWN
import com.sixflags.kmp.core.domain.ride.model.RideType.WATER
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.test.FakeRepository

@Suppress("ktlint:standard:max-line-length")
class FakeRideRepository(
    override var isError: Boolean,
) : RideRepository, FakeRepository {

    override suspend fun getRides(
        parkId: Int,
        filterSeasonalRides: Boolean,
    ): RepositoryResult<List<RidePreview>> {
        return repositoryResult {
            fakeRides.filter { ride ->
                !filterSeasonalRides || !ride.isSeasonalRide()
            }
        }
    }

    override suspend fun getFeaturedRides(
        parkId: Int,
        maxLimit: Int,
        filterSeasonalRides: Boolean,
    ): RepositoryResult<List<RidePreview>> {
        return repositoryResult {
            fakeRides.filter { it.isFeatured }
                .filter { ride ->
                    !filterSeasonalRides || !ride.isSeasonalRide()
                }
                .take(maxLimit)
        }
    }

    override suspend fun getRideById(rideId: Int): RepositoryResult<Ride> {
        return repositoryResult { fakeRide }
    }

    companion object {
        const val FRIGHT_FEST_RIDE_ID = 10
        const val HOLIDAY_IN_PARK_RIDE_ID = 7

        val fakeRides = listOf(
            RidePreview(
                id = 1,
                type = THRILL,
                isFeatured = true,
                isFlashPassEligible = false,
                name = "AQUAMAN: Power Wave",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                waitTime = "35-45 min wait",
                location = Location(
                    latitude = 0.0,
                    longitude = 0.0,
                ),
                status = RideStatus.OPEN,
                sponsor = null,
                isSensource = true,
            ),
            RidePreview(
                id = 2,
                type = HOLIDAY_ATTRACTION,
                isFeatured = true,
                isFlashPassEligible = true,
                name = "BATMAN: The Ride",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                waitTime = null,
                location = Location(
                    latitude = 32.758076,
                    longitude = -97.066915,
                ),
                status = RideStatus.CLOSED,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
                isSensource = false,
            ),
            RidePreview(
                id = 3,
                type = FAMILY,
                isFeatured = true,
                isFlashPassEligible = false,
                name = "BATWING",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                waitTime = null,
                location = Location(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                status = RideStatus.TEMPORARILY_CLOSED,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
                isSensource = false,
            ),
            RidePreview(
                id = 4,
                type = FRIGHT_FEST,
                isFeatured = true,
                isFlashPassEligible = false,
                name = "BATWING",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                waitTime = null,
                location = Location(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                status = RideStatus.TEMPORARILY_CLOSED_DUE_TO_WEATHER,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
                isSensource = false,
            ),
            RidePreview(
                id = 5,
                type = HIP,
                isFeatured = true,
                isFlashPassEligible = false,
                name = "BATWING",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                waitTime = null,
                location = Location(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                status = RideStatus.COMING_SOON,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
                isSensource = false,
            ),
            RidePreview(
                id = 6,
                type = SCARY,
                isFeatured = true,
                isFlashPassEligible = false,
                name = "BATWING",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                waitTime = null,
                location = Location(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                status = RideStatus.TEMPORARILY_CLOSED,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
                isSensource = false,
            ),
            RidePreview(
                id = 7,
                type = WATER,
                isFeatured = true,
                isFlashPassEligible = false,
                name = "BATWING",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                waitTime = null,
                location = Location(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                status = RideStatus.TEMPORARILY_CLOSED,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
                isSensource = false,
            ),
            RidePreview(
                id = 8,
                type = MAZE,
                isFeatured = true,
                isFlashPassEligible = false,
                name = "BATWING",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                waitTime = null,
                location = Location(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                status = RideStatus.TEMPORARILY_CLOSED,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
                isSensource = false,
            ),
            RidePreview(
                id = 9,
                type = KIDS,
                isFeatured = true,
                isFlashPassEligible = false,
                name = "Kids Ride",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                waitTime = null,
                location = Location(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                status = RideStatus.TEMPORARILY_CLOSED,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
                isSensource = false,
            ),
            RidePreview(
                id = 10,
                type = UNKNOWN,
                isFeatured = true,
                isFlashPassEligible = false,
                name = "Unknown ride",
                imageUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                thumbnailUrl = "https://staging-static.6flags.com/cdn-cgi/image/full,fit=contain/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
                waitTime = null,
                location = Location(
                    latitude = 32.757500,
                    longitude = -97.067060,
                ),
                status = RideStatus.TEMPORARILY_CLOSED,
                sponsor = Sponsor(
                    logoUrl = "",
                ),
                isSensource = false,
            ),
        )

        val fakeRide = Ride(
            id = 1,
            name = "AQUAMAN: Power Wave",
            parkSection = "In front of Le Monstre",
            description = "description",
            type = THRILL,
            isFeatured = true,
            isNew = false,
            isRegularSeason = true,
            isFeeRequired = false,
            isFlashPassEligible = false,
            flashPassUrl = "",
            thumbnailUrl = "",
            coverImageUrl = "",
            videoUri = "",
            waitTime = "20",
            location = Location(
                latitude = 0.0,
                longitude = 0.0,
            ),
            tagLine = null,
            adaGuidelinesUri = null,
            rideInfoUri = null,
            minimumHeight = 52.00,
            minimumHeightDescription = "132.1 cm (52\")",
            thrillLevel = RideThrillLevel.MILD,
            rideAttributes = RideAttributes(
                duration = "2:30",
                elevation = "116 ft",
                introduced = "1992",
                manufacturer = null,
                topSpeed = "47 mph",
                trackLength = "935 ft",
            ),
            status = RideStatus.OPEN,
            sponsor = Sponsor(
                logoUrl = "",
            ),
            isLive = true,
        )
    }

    private fun RidePreview.isSeasonalRide(): Boolean {
        return id == FRIGHT_FEST_RIDE_ID || id == HOLIDAY_IN_PARK_RIDE_ID
    }
}

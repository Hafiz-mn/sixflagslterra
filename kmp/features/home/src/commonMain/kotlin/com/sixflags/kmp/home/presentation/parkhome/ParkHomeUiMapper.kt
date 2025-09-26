package com.sixflags.kmp.home.presentation.parkhome

import com.sixflags.kmp.core.api.data.api.core.addTrackingParams
import com.sixflags.kmp.core.domain.gaming.model.GamingReservation
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.park.model.ParkMap
import com.sixflags.kmp.core.domain.park.model.ParkMap.Interactive
import com.sixflags.kmp.core.domain.park.model.PromotionBanner
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantPreview
import com.sixflags.kmp.core.domain.retail.model.ShopPreview
import com.sixflags.kmp.core.domain.ride.model.RidePreview
import com.sixflags.kmp.core.domain.show.model.ShowPreview
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_PARKSROWCAPTION_HOURS
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_BLACKFRIDAYPASS_CTA
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_BLACKFRIDAYPASS_DESCRIPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_BLACKFRIDAYPASS_HEADER
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_BLACKFRIDAYPASS_SECOND_DESCRIPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_EVENTSCONTENT_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_EVENTSCONTENT_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_EXPLOREPARKCONTENT_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_EXPLOREPARKCONTENT_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_MAPPOPUP_COMINGSOON
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_MAPPOPUP_EXPERIENCENEWMAP
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_RESTAURANTSCONTENT_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_RESTAURANTSCONTENT_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_RIDESCONTENT_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_RIDESCONTENT_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_RIDES_WAITTIME
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_SALES_BANNER_BUTTON
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_SALES_BANNER_DESCRIPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_SALES_BANNER_HEADER
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_SALES_BANNER_SUBTEXT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_SHOPSCONTENT_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_SHOPSCONTENT_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_SHOWSCONTENT_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_SHOWSCONTENT_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_UPCOMINGRESERVATION_NOW
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.HOME_UPCOMINGRESERVATION_TIMEREMAINING
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MOBILEORDERING_BANNER_SUBTITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MOBILEORDERING_BANNER_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MYPASSES_CONTENT_ADDONSCAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MYPASSES_CONTENT_ADDONSHEADER
import com.sixflags.kmp.core.ui.extensions.labelText
import com.sixflags.kmp.core.ui.extensions.toUiModel
import com.sixflags.kmp.core.ui.model.DeviceLanguageUIModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.ALL_PARKS_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.DINING_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.FLASH_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.PARKING_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.POM_VOM_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.SPEEDY_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnUiModel
import com.sixflags.kmp.core.ui.presentation.event.EventUiMapper
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DeviceLanguage
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.mapTimezoneIdToHours
import com.sixflags.kmp.core.utils.mapTimezoneIdToTimezoneShortName
import com.sixflags.kmp.home.presentation.HomeUiMapper
import com.sixflags.kmp.home.presentation.parkhome.model.GamingReservationUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.MapTypeUiModel.INTERACTIVE
import com.sixflags.kmp.home.presentation.parkhome.model.MapTypeUiModel.STATIC
import com.sixflags.kmp.home.presentation.parkhome.model.MapUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.AddOnsRowComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.CoasterComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.EventsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.ExploreParkComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.FooterComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.GamingReservationComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MapComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MyPassesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.RestaurantsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.RidesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.ShopsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.ShowsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.TicketPassComponent
import com.sixflags.kmp.home.presentation.parkhome.model.RestaurantUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.RideUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.ShopUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.ShowUiModel
import com.soywiz.klock.DateTime
import com.soywiz.klock.hours
import com.soywiz.klock.minutes

@Suppress("ComplexCondition", "MaxLineLength", "TooManyFunctions")
internal class ParkHomeUiMapper(
    private val stringResolver: StringResolver,
    private val dateTimeProvider: DateTimeProvider,
    private val localeProvider: LocaleProvider,
    eventUiMapper: EventUiMapper,
) : HomeUiMapper(eventUiMapper) {

    fun buildComponentBlocks(
        park: Park,
        totalPassCount: Int,
        showMapBanner: Boolean,
        gamingReservations: List<GamingReservation>,
        fetchFeaturedEvents: (componentId: String) -> Unit,
        fetchFeaturedRestaurants: (componentId: String) -> Unit,
        fetchFeaturedRides: (componentId: String) -> Unit,
        fetchFeaturedShops: (componentId: String) -> Unit,
        fetchFeaturedShows: (componentId: String) -> Unit,
        existingComponentList: List<ParkHomeContent>,
    ): List<ParkHomeContent> {
        // Expected order of components for home screen:
        // Map
        // ** WITH PASS **
        // Gaming (* only if user has reservations in next 15 minutes)
        // MyPasses
        // ** -- **
        // ** WITHOUT PASS **
        // TicketPass
        // ** -- **
        // AddOns
        // Events
        // Rides
        // Restaurants
        // Shows
        // Shops
        // Explore Park
        // Coaster
        // Footer
        val upcomingReservations = gamingReservations.filter {
            it.startTime <= dateTimeProvider.now().plus(15.minutes)
        }
        // If we already have components, we just want to replace the dynamic components and not
        // the carousels, as they will already have live active content.
        return buildList {
            val passesComponents = buildPassesComponents(upcomingReservations, totalPassCount)
            val promotionComponent = park.promotionBanner?.let { buildPromotionComponent(it) }
            val mobileFoodOrdering = ParkHomeContent.MobileFoodOrderingComponent(
                title = stringResolver.resolve(MOBILEORDERING_BANNER_TITLE),
                caption = stringResolver.resolve(MOBILEORDERING_BANNER_SUBTITLE),
            )

            // Fix: Confirm from Product/Business if Maxico is still getting this different values
            val blackFridaySales = if (park.id.toString().contentEquals("28") || park.id.toString()
                    .contentEquals("32")
            ) {
                ParkHomeContent.BlackFridaySalesComponent(
                    headerText = stringResolver.resolve(HOME_SALES_BANNER_HEADER),
                    descriptionText = stringResolver.resolve(HOME_SALES_BANNER_DESCRIPTION),
                    secondDescriptionText = stringResolver.resolve(HOME_SALES_BANNER_SUBTEXT),
                    buttonText = stringResolver.resolve(HOME_SALES_BANNER_BUTTON),
                )
            } else {
                ParkHomeContent.BlackFridaySalesComponent(
                    headerText = stringResolver.resolve(HOME_BLACKFRIDAYPASS_HEADER),
                    descriptionText = stringResolver.resolve(HOME_BLACKFRIDAYPASS_DESCRIPTION),
                    secondDescriptionText = stringResolver.resolve(
                        HOME_BLACKFRIDAYPASS_SECOND_DESCRIPTION,
                    ),
                    buttonText = stringResolver.resolve(HOME_BLACKFRIDAYPASS_CTA),
                )
            }
            val picturesComponent = if (!park.pomVomUrl.isNullOrEmpty()) {
                ParkHomeContent.MyPicturesComponent(pomVomUrl = park.pomVomUrl!!)
            } else {
                null
            }

            if (existingComponentList.isNotEmpty()) {
                // Grab the map and the carousels/footers so they are not re-created.
                val map = existingComponentList.first()
                val startIndex = existingComponentList.indexOfFirst { it is AddOnsRowComponent }
                val carousels =
                    existingComponentList.subList(startIndex, existingComponentList.size)
                // Re-construct the list of ui components
                add(map)
                addAll(passesComponents)
                picturesComponent?.let { add(picturesComponent) }
                promotionComponent?.let { add(promotionComponent) }
                add(blackFridaySales)
                add(mobileFoodOrdering)
                addAll(carousels)
            } else {
                add(createMapComponent(park.parkMapPreviewImageUrl, park.parkMap, showMapBanner))
                addAll(passesComponents)
                picturesComponent?.let { add(picturesComponent) }
                promotionComponent?.let { add(promotionComponent) }
                add(blackFridaySales)
                add(mobileFoodOrdering)
                addAll(
                    buildCarouselComponents(
                        park = park,
                        fetchFeaturedEvents = fetchFeaturedEvents,
                        fetchFeaturedRestaurants = fetchFeaturedRestaurants,
                        fetchFeaturedRides = fetchFeaturedRides,
                        fetchFeaturedShops = fetchFeaturedShops,
                        fetchFeaturedShows = fetchFeaturedShows,
                    ),
                )
            }
        }
    }

    private fun buildPromotionComponent(
        promotionBanner: PromotionBanner,
    ): ParkHomeContent.PromotionComponent {
        return ParkHomeContent.PromotionComponent(
            textHeading = promotionBanner.textHeading,
            textSubheading1 = promotionBanner.textSubheading1,
            textSubheading2 = promotionBanner.textSubheading2,
            textButton = promotionBanner.textButton,
            textRibbon = promotionBanner.textRibbon,
            urlButton = promotionBanner.urlButton,
            isPromotionBannerActive = promotionBanner.isPromotionBannerActive,
        )
    }

    private fun buildPassesComponents(
        upcomingReservations: List<GamingReservation>,
        totalPassCount: Int,
    ): List<ParkHomeContent> = buildList {
        if (upcomingReservations.isNotEmpty()) {
            add(
                GamingReservationComponent(
                    isStartBlock = true,
                    errorMessage = null,
                    inProgress = false,
                    gamingReservationList = upcomingReservations.map(::mapGamingReservation),
                ),
            )
        }
        if (totalPassCount == 0) {
            add(
                TicketPassComponent(isStartBlock = true),
            )
        } else {
            add(
                MyPassesComponent(
                    isStartBlock = upcomingReservations.isEmpty(),
                    passCount = totalPassCount,
                ),
            )
        }
    }

    private fun buildCarouselComponents(
        park: Park,
        fetchFeaturedEvents: (componentId: String) -> Unit,
        fetchFeaturedRestaurants: (componentId: String) -> Unit,
        fetchFeaturedRides: (componentId: String) -> Unit,
        fetchFeaturedShops: (componentId: String) -> Unit,
        fetchFeaturedShows: (componentId: String) -> Unit,
    ): List<ParkHomeContent> = listOf(
        AddOnsRowComponent(
            inProgress = false,
            errorMessage = null,
            title = getString(MYPASSES_CONTENT_ADDONSHEADER),
            caption = getString(MYPASSES_CONTENT_ADDONSCAPTION),
            addOns = generateAddOnsList(park = park),
            showSeeAllCta = true,
            storeUrl = park.storeUrl,
        ),
        EventsComponent(
            inProgress = true,
            errorMessage = null,
            title = getString(HOME_EVENTSCONTENT_TITLE),
            subtitle = getString(HOME_EVENTSCONTENT_CAPTION),
            events = emptyList(),
            showSeeAllCta = true,
        ).also { contentBlock -> fetchFeaturedEvents(contentBlock.id) },
        RestaurantsComponent(
            inProgress = true,
            errorMessage = null,
            title = getString(HOME_RESTAURANTSCONTENT_TITLE),
            subtitle = getString(HOME_RESTAURANTSCONTENT_CAPTION),
            restaurants = emptyList(),
            showSeeAllCta = true,
        ).also { contentBlock -> fetchFeaturedRestaurants(contentBlock.id) },
        RidesComponent(
            inProgress = true,
            errorMessage = null,
            title = getString(HOME_RIDESCONTENT_TITLE),
            caption = getString(HOME_RIDESCONTENT_CAPTION),
            rides = emptyList(),
            showSeeAllCta = true,
        ).also { contentBlock -> fetchFeaturedRides(contentBlock.id) },
        ShowsComponent(
            inProgress = true,
            errorMessage = null,
            title = getString(HOME_SHOWSCONTENT_TITLE),
            caption = getString(HOME_SHOWSCONTENT_CAPTION),
            showSeeAllCta = true,
            shows = emptyList(),
        ).also { contentBlock -> fetchFeaturedShows(contentBlock.id) },
        ShopsComponent(
            inProgress = true,
            errorMessage = null,
            title = getString(HOME_SHOPSCONTENT_TITLE),
            caption = getString(HOME_SHOPSCONTENT_CAPTION),
            showSeeAllCta = true,
            shops = emptyList(),
        ).also { contentBlock -> fetchFeaturedShops(contentBlock.id) },
        ExploreParkComponent(
            title = getString(HOME_EXPLOREPARKCONTENT_TITLE),
            subtitle = getString(HOME_EXPLOREPARKCONTENT_CAPTION),
            isEndBlock = true,
        ),
        CoasterComponent(),
        FooterComponent(isStartBlock = true),
    )

    private fun shouldShowSpeedy(parkId: Int): Boolean {
        /*return when (parkId) {
            7, 5, 45 -> false
            else -> true
        }*/
        return true
    }

    private fun generateAddOnsList(park: Park): List<AddOnUiModel> {
        return buildList {
            if (!park.allParkPassportStoreUrl.isNullOrEmpty()) {
                add(
                    AddOnUiModel(
                        type = ALL_PARKS_PASS,
                        url = park.allParkPassportStoreUrl!!,
                    ),
                )
            }
            if (!park.pictureStoreUrl.isNullOrEmpty()) {
                add(
                    AddOnUiModel(
                        type = POM_VOM_PASS,
                        url = park.pictureStoreUrl!!,
                    ),
                )
            }
            if (shouldShowSpeedy(park.id) && !park.speedyDailyStoreUrl.isNullOrBlank() && !park.speedySeasonStoreUrl.isNullOrBlank()) {
                add(
                    AddOnUiModel(
                        type = SPEEDY_PASS,
                        url = park.speedyDailyStoreUrl!!,
                        hasSpeedyMouseAccess = park.hasSpeedyLogoAccess,
                    ),
                )
            }
            // Only add the flash pass component if we have a booking URL as not all parks offer the
            // flash pass and this property could be null or empty.
            if (!park.bookFlashPassUrl.isNullOrBlank()) {
                add(
                    AddOnUiModel(
                        type = FLASH_PASS,
                        url = park.bookFlashPassUrl!!,
                    ),
                )
            }
            add(
                AddOnUiModel(
                    type = DINING_PASS,
                    url = park.diningPurchaseUrl,
                    deviceLanguage = deviceLanguageUIModel(localeProvider.getDeviceLanguage()),
                ),
            )
            if (!shouldShowSpeedy(park.id) ||
                (park.speedyDailyStoreUrl.isNullOrBlank() && park.speedySeasonStoreUrl.isNullOrBlank()) &&
                park.parkingPurchaseUrl.isNotBlank()
            ) {
                add(
                    AddOnUiModel(
                        type = PARKING_PASS,
                        url = park.parkingPurchaseUrl,
                    ),
                )
            }
        }
    }

    private fun createMapComponent(
        parkPreviewImageUrl: String,
        parkMap: ParkMap,
        showMapBanner: Boolean,
    ): MapComponent {
        val uiModel = when (parkMap) {
            is Interactive -> MapUiModel(type = INTERACTIVE, thumbnailUrl = parkPreviewImageUrl)
            else -> MapUiModel(type = STATIC, thumbnailUrl = parkMap.imageUrl)
        }
        val bannerText = when (parkMap) {
            is Interactive -> getString(HOME_MAPPOPUP_EXPERIENCENEWMAP)
            else -> getString(HOME_MAPPOPUP_COMINGSOON)
        }
        return MapComponent(
            isStartBlock = true,
            isEndBlock = true,
            map = uiModel,
            showMapBanner = (showMapBanner && parkMap is Interactive) || parkMap !is Interactive,
            bannerText = bannerText,
        )
    }

    fun generateParkHours(park: Park): String {
        return park.openingHours?.let { hours ->
            val offsetInHours = mapTimezoneIdToHours(hours.timezoneId).hours
            stringResolver.resolve(
                id = AWAYFROMPARK_PARKSROWCAPTION_HOURS,
                args = arrayOf(
                    (hours.openUtc + offsetInHours).format(localeProvider.getDisplayTimeFormat()),
                    (hours.closeUtc + offsetInHours).format(localeProvider.getDisplayTimeFormat()),
                    mapTimezoneIdToTimezoneShortName(hours.timezoneId),
                ),
            )
        }.orEmpty()
    }

    fun isParkOpen(park: Park): Boolean {
        return park.openingHours?.isParkOpen(dateTimeProvider.nowUtc()) ?: false
    }

    fun mapRides(rides: List<RidePreview>, isWayFindingAvailable: Boolean): List<RideUiModel> {
        return rides.map { ride -> mapRide(ride, isWayFindingAvailable) }
    }

    private fun mapRide(ride: RidePreview, isWayFindingAvailable: Boolean): RideUiModel {
        return RideUiModel(
            rideId = ride.id,
            name = ride.name,
            isFlashPassEligible = ride.isFlashPassEligible,
            imageUrl = ride.imageUrl,
            rideTypeText = ride.type.labelText(stringResolver),
            captionText = mapRideWaitTime(ride = ride),
            showDirectionsCta = isWayFindingAvailable,
            location = LocationUiModel(
                latitude = ride.location.latitude,
                longitude = ride.location.longitude,
            ),
            sponsor = ride.sponsor?.toUiModel(stringResolver),
            isLive = ride.isSensource,
        )
    }

    private fun mapRideWaitTime(ride: RidePreview): String? {
        return ride.waitTime?.let { waitTime ->
            stringResolver.resolve(
                id = HOME_RIDES_WAITTIME,
                args = arrayOf(waitTime),
            )
        }
    }

    fun mapRestaurants(restaurants: List<RestaurantPreview>): List<RestaurantUiModel> {
        return restaurants.map(::mapRestaurant)
    }

    private fun mapRestaurant(restaurant: RestaurantPreview): RestaurantUiModel {
        return RestaurantUiModel(
            restaurantId = restaurant.id,
            name = restaurant.name,
            imageUrl = restaurant.thumbnailUrl,
            cuisineTypeText = restaurant.cuisines.joinToString(", ") { it.labelText(stringResolver) },
            hasMobileFoodOrdering = restaurant.hasMobileFoodOrdering,
            sponsor = restaurant.sponsor?.toUiModel(stringResolver),
        )
    }

    fun mapShops(shops: List<ShopPreview>, isWayFindingAvailable: Boolean): List<ShopUiModel> {
        return shops.map { shop -> mapShop(shop, isWayFindingAvailable) }
    }

    private fun mapShop(shop: ShopPreview, isWayFindingAvailable: Boolean): ShopUiModel {
        return ShopUiModel(
            id = shop.id,
            name = shop.name,
            thumbnailUrl = shop.imageUrl,
            showDirectionsCta = isWayFindingAvailable,
            location = LocationUiModel(
                latitude = shop.location.latitude,
                longitude = shop.location.longitude,
            ),
            sponsor = shop.sponsor?.toUiModel(stringResolver),
        )
    }

    fun mapShows(shows: List<ShowPreview>): List<ShowUiModel> {
        return shows.map(::mapShow)
    }

    private fun mapShow(show: ShowPreview): ShowUiModel {
        return ShowUiModel(
            id = show.id,
            name = show.name,
            locationInPark = show.locationInPark,
            thumbnailUrl = show.landscapeImageUrl,
            startTimes = show.startTimes.map(::mapShowStartTime),
            sponsor = show.sponsor?.toUiModel(stringResolver = stringResolver),
        )
    }

    private fun mapShowStartTime(time: DateTime): String {
        return if (dateTimeProvider.now().date == time.date) {
            time.format(localeProvider.getDisplayTimeFormat())
        } else {
            time.format(localeProvider.getDisplayNamedMonthDayAndTimeFormat())
        }
    }

    fun mapGamingReservation(reservation: GamingReservation): GamingReservationUiModel {
        val minutesRemaining = (reservation.startTime - dateTimeProvider.now()).minutes.toInt()
        val captionText = if (minutesRemaining < 1) {
            stringResolver.resolve(
                id = HOME_UPCOMINGRESERVATION_NOW,
                args = arrayOf(
                    reservation.startTime.format(localeProvider.getDisplayTimeFormat()),
                    reservation.endTime.format(localeProvider.getDisplayTimeFormat()),
                ),
            )
        } else {
            stringResolver.resolve(
                id = HOME_UPCOMINGRESERVATION_TIMEREMAINING,
                args = arrayOf(
                    minutesRemaining.toString(),
                    reservation.startTime.format(localeProvider.getDisplayTimeFormat()),
                    reservation.endTime.format(localeProvider.getDisplayTimeFormat()),
                ),
            )
        }
        return GamingReservationUiModel(
            id = reservation.id,
            captionText = captionText,
        )
    }

    fun mapContentAddOns(contentList: List<ParkHomeContent>, qmSID: String, qmUID: String): List<ParkHomeContent> {
        return contentList.map {
            if (it is AddOnsRowComponent) {
                val addOns = it.addOns.map {
                    it.copy(url = addTrackingParams(it.url, qmSID, qmUID))
                }
                it.copy(storeUrl = addTrackingParams(it.storeUrl, qmSID, qmUID), addOns = addOns)
            } else {
                it
            }
        }
    }

    fun deviceLanguageUIModel(deviceLanguage: DeviceLanguage): DeviceLanguageUIModel {
        return when (deviceLanguage) {
            DeviceLanguage.ENGLISH -> DeviceLanguageUIModel.ENGLISH
            DeviceLanguage.FRENCH -> DeviceLanguageUIModel.FRENCH
            DeviceLanguage.SPANISH -> DeviceLanguageUIModel.SPANISH
        }
    }

    private fun getString(id: String): String = stringResolver.resolve(id)
}

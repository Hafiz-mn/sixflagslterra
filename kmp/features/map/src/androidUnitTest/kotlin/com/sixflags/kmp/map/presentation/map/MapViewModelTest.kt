package com.sixflags.kmp.map.presentation.map

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.event.EventRepository
import com.sixflags.kmp.core.domain.map.MapRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.ParkMap.Image
import com.sixflags.kmp.core.domain.park.model.ParkMap.Interactive
import com.sixflags.kmp.core.domain.park.model.ParkMap.Pdf
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.retail.RetailRepository
import com.sixflags.kmp.core.domain.ride.RideRepository
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeWayFindingHandler
import com.sixflags.kmp.core.test.fakes.FakeEventRepository
import com.sixflags.kmp.core.test.fakes.FakeMapRepository
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.test.fakes.FakeRetailRepository
import com.sixflags.kmp.core.test.fakes.FakeRideRepository
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler.Companion.awayFromParkLocation
import com.sixflags.kmp.core.utils.FakeLocationHandler.Companion.closeToParkLocation
import com.sixflags.kmp.core.utils.FakeLocationHandler.Companion.insideParkLocation
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.map.fakes.FakeMapHandler
import com.sixflags.kmp.map.presentation.MapHandler
import com.sixflags.kmp.map.presentation.map.model.MapAction.DeselectMarker
import com.sixflags.kmp.map.presentation.map.model.MapAction.ExitWayFinding
import com.sixflags.kmp.map.presentation.map.model.MapAction.InitiateWayFinding
import com.sixflags.kmp.map.presentation.map.model.MapAction.MarkerTapped
import com.sixflags.kmp.map.presentation.map.model.MapAction.RecenterMap
import com.sixflags.kmp.map.presentation.map.model.MapAction.UrlUpdated
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.EVENT
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.RESTAURANT
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.RIDE
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.SHOP
import com.sixflags.kmp.map.presentation.map.model.MapLocationUiModel.RichMapLocationUiModel
import com.sixflags.kmp.map.presentation.map.model.MapLocationUiModel.SimpleMapLocationUiModel
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotBeEmpty
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.koin.test.get

@Suppress("ktlint:standard:max-line-length")
internal class MapViewModelTest : BaseTest<MapViewModel>() {
    private val fakeLocations = MutableStateFlow<WayFindingLocation?>(null)
    private val fakeWayFindingHandler: WayFindingHandler = FakeWayFindingHandler(fakeLocations)

    private val fakeCategories = MutableStateFlow<List<Int>>(emptyList())
    private val fakeMapHandler = FakeMapHandler(fakeCategories)

    override lateinit var underTest: MapViewModel

    @Test
    fun `given park has image, on init, map is loaded`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        val mapRepo = FakeMapRepository(isError = false)
        val rideRepo = FakeRideRepository(isError = false)
        val restaurantRepository = FakeRestaurantRepository(isError = false)
        val eventRepository = FakeEventRepository(isError = false)
        val retailRepository = FakeRetailRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            rideRepository = rideRepo,
            restaurantRepository = restaurantRepository,
            eventRepository = eventRepository,
            retailRepository = retailRepository,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
        )
        val expectedParkMap = FakeParkRepository.fakeParks.first { it.id == 3 }.parkMap as Image

        // Then
        underTest.state.test {
            with(awaitItem()) {
                mapUrl.shouldBeEmpty()
            }

            parkRepo.setSelectedPark(3)

            with(awaitItem()) {
                mapUrl.shouldBeEmpty()
                mapImageUrl shouldBe expectedParkMap.imageUrl
                shouldUseImageUrl.shouldBeTrue()
                isPdfUrl.shouldBeFalse()
            }
        }
    }

    @Test
    fun `given park has pdf map, on init, map is loaded`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        val mapRepo = FakeMapRepository(isError = false)
        val rideRepo = FakeRideRepository(isError = false)
        val restaurantRepository = FakeRestaurantRepository(isError = false)
        val eventRepository = FakeEventRepository(isError = false)
        val retailRepository = FakeRetailRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            rideRepository = rideRepo,
            restaurantRepository = restaurantRepository,
            eventRepository = eventRepository,
            retailRepository = retailRepository,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
        )
        val expectedParkMap = FakeParkRepository.fakeParks.first { it.id == 2 }.parkMap as Pdf

        // Then
        underTest.state.test {
            with(awaitItem()) {
                mapUrl.shouldBeEmpty()
            }

            parkRepo.setSelectedPark(2)

            with(awaitItem()) {
                mapUrl.shouldNotBeEmpty()
                mapUrl shouldContain expectedParkMap.pdfUrl
                shouldUseImageUrl.shouldBeFalse()
                isPdfUrl.shouldBeTrue()
            }
        }
    }

    @Test
    fun `given that the selected park has an interactive map, user is inside the park and has given location permissions, on init, map is loaded centered at the user's current location`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = insideParkLocation,
            )
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)
            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = false)
            val retailRepository = FakeRetailRepository(isError = false)

            // When
            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )
            val fakePark = FakeParkRepository.fakeParks.first { it.id == 1 }
            val expectedParkMap = fakePark.parkMap as Interactive

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    mapUrl.shouldBeEmpty()
                }

                with(awaitItem()) {
                    mapUrl.shouldNotBeEmpty()
                    mapUrl shouldContain expectedParkMap.mapId.toString()
                    mapUrl shouldContain "${insideParkLocation.latitude},${insideParkLocation.longitude}"
                    isWayFindingMode shouldBe false
                    selectedMapLocation.shouldBeNull()
                    showWayFindingCTA shouldBe true
                }
            }
        }

    @Test
    fun `given that the selected park has an interactive map, user is close to the park's location and has given location permissions, on init, map is loaded centered at the user's current location`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = closeToParkLocation,
            )
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)
            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = false)
            val retailRepository = FakeRetailRepository(isError = false)

            // When
            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )
            val fakePark = FakeParkRepository.fakeParks.first { it.id == 1 }
            val expectedParkMap = fakePark.parkMap as Interactive

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    mapUrl.shouldBeEmpty()
                }

                with(awaitItem()) {
                    mapUrl.shouldNotBeEmpty()
                    mapUrl shouldContain expectedParkMap.mapId.toString()
                    mapUrl shouldContain "${closeToParkLocation.latitude},${closeToParkLocation.longitude}"
                    isWayFindingMode shouldBe false
                    selectedMapLocation.shouldBeNull()
                    showWayFindingCTA shouldBe true
                }
            }
        }

    @Test
    fun `given that the selected park has an interactive map, user is away from the park and has given location permissions, on init, map is loaded centered at the user's current location`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = awayFromParkLocation,
            )
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)
            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = false)
            val retailRepository = FakeRetailRepository(isError = false)

            // When
            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )
            val fakePark = FakeParkRepository.fakeParks.first { it.id == 1 }
            val expectedParkMap = fakePark.parkMap as Interactive

            val fakeMapCenter = FakeMapRepository.fakeMapCenter

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    mapUrl.shouldBeEmpty()
                }

                with(awaitItem()) {
                    mapUrl.shouldNotBeEmpty()
                    mapUrl shouldContain expectedParkMap.mapId.toString()
                    mapUrl shouldContain "${fakeMapCenter.latitude},${fakeMapCenter.longitude}"
                    isWayFindingMode shouldBe false
                    selectedMapLocation.shouldBeNull()
                    showWayFindingCTA shouldBe false
                }
            }
        }

    @Test
    fun `given that the selected park has an interactive map, user is in the park and has not given location permissions, on init, map is loaded centered at the park's center`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = false)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)
            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = false)
            val retailRepository = FakeRetailRepository(isError = false)

            // When
            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )
            val fakePark = FakeParkRepository.fakeParks.first { it.id == 1 }
            val expectedParkMap = fakePark.parkMap as Interactive
            val fakeMapCenter = FakeMapRepository.fakeMapCenter

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    mapUrl.shouldBeEmpty()
                }

                with(awaitItem()) {
                    mapUrl.shouldNotBeEmpty()
                    mapUrl shouldContain expectedParkMap.mapId.toString()
                    mapUrl shouldContain "${fakeMapCenter.latitude},${fakeMapCenter.longitude}"
                    isWayFindingMode shouldBe false
                    selectedMapLocation.shouldBeNull()
                    showWayFindingCTA shouldBe false
                }
            }
        }

    @Test
    fun `given that the selected park has an interactive map, and user has not given location permissions, on init, map is loaded centered at the park's center`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = false)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)
            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = false)
            val retailRepository = FakeRetailRepository(isError = false)

            // When
            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )
            val fakePark = FakeParkRepository.fakeParks.first { it.id == 1 }
            val expectedParkMap = fakePark.parkMap as Interactive
            val fakeMapCenter = FakeMapRepository.fakeMapCenter

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    mapUrl.shouldBeEmpty()
                }

                with(awaitItem()) {
                    mapUrl.shouldNotBeEmpty()
                    mapUrl shouldContain expectedParkMap.mapId.toString()
                    mapUrl shouldContain "${fakeMapCenter.latitude},${fakeMapCenter.longitude}"
                    isWayFindingMode shouldBe false
                    selectedMapLocation.shouldBeNull()
                    showWayFindingCTA shouldBe false
                }
            }
        }

    @Test
    fun `on init, map is loaded with default categories set`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        val mapRepo = FakeMapRepository(isError = false)
        val rideRepo = FakeRideRepository(isError = false)
        val restaurantRepository = FakeRestaurantRepository(isError = false)
        val eventRepository = FakeEventRepository(isError = false)
        val retailRepository = FakeRetailRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            rideRepository = rideRepo,
            restaurantRepository = restaurantRepository,
            eventRepository = eventRepository,
            retailRepository = retailRepository,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                mapUrl.shouldBeEmpty()
            }

            parkRepo.setSelectedPark(1)

            with(awaitItem()) {
                mapUrl.shouldNotBeEmpty()
                mapUrl shouldContain FakeMapRepository.fakeDefaultCategories.joinToString(",")
            }
        }
    }

    @Test
    fun `when a marker is tapped, state is updated with a synchronised url`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)

        val mapRepo = FakeMapRepository(isError = false)
        val rideRepo = FakeRideRepository(isError = false)
        val restaurantRepository = FakeRestaurantRepository(isError = false)
        val eventRepository = FakeEventRepository(isError = false)
        val retailRepository = FakeRetailRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            rideRepository = rideRepo,
            restaurantRepository = restaurantRepository,
            eventRepository = eventRepository,
            retailRepository = retailRepository,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
        )

        underTest.state.test {
            // Init
            awaitItem()

            // Loading
            awaitItem()

            // When
            val fakeUrl = "https://map.concept3d.com/?id=2048#!?ct/67000,69000?m/1"
            underTest.onViewAction(MarkerTapped(fakeUrl))

            // Then
            with(awaitItem()) {
                mapUrl shouldContain "67943"
                mapUrl shouldContain "67925"
                mapUrl shouldContain "67000"
                mapUrl shouldContain "69000"
            }

            with(awaitItem()) {
                selectionInProgress shouldBe true
            }

            with(awaitItem()) {
                selectionInProgress shouldBe false
                selectedMapLocation.shouldNotBeNull()
                selectedMapLocation.shouldBeInstanceOf<RichMapLocationUiModel>()
                with(selectedMapLocation as RichMapLocationUiModel) {
                    type shouldBe RIDE
                }
                displayFiltersPill shouldBe true
            }
        }
    }

    @Test
    fun `when a ride marker is tapped, state is updated with ride data`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)

        val mapRepo = FakeMapRepository(isError = false)
        val rideRepo = FakeRideRepository(isError = false)
        val restaurantRepository = FakeRestaurantRepository(isError = false)
        val eventRepository = FakeEventRepository(isError = false)
        val retailRepository = FakeRetailRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            rideRepository = rideRepo,
            restaurantRepository = restaurantRepository,
            eventRepository = eventRepository,
            retailRepository = retailRepository,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
        )

        underTest.state.test {
            // Init
            awaitItem()

            // Loading
            awaitItem()

            // When
            val url = generateTestMapUrl(1)
            underTest.onViewAction(MarkerTapped(url))

            // Then
            with(awaitItem()) {
                mapUrl shouldBe url
            }

            with(awaitItem()) {
                selectionInProgress shouldBe true
            }

            with(awaitItem()) {
                selectionInProgress shouldBe false
                selectedMapLocation.shouldNotBeNull()
                selectedMapLocation.shouldBeInstanceOf<RichMapLocationUiModel>()
                with(selectedMapLocation as RichMapLocationUiModel) {
                    type shouldBe RIDE
                }
                displayFiltersPill shouldBe true
            }
        }
    }

    @Test
    fun `when an event marker is tapped, state is updated with event data`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)

        val mapRepo = FakeMapRepository(isError = false)
        val rideRepo = FakeRideRepository(isError = false)
        val restaurantRepository = FakeRestaurantRepository(isError = false)
        val eventRepository = FakeEventRepository(isError = false)
        val retailRepository = FakeRetailRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            rideRepository = rideRepo,
            restaurantRepository = restaurantRepository,
            eventRepository = eventRepository,
            retailRepository = retailRepository,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
        )

        underTest.state.test {
            // Init
            awaitItem()

            // Loading
            awaitItem()

            // When
            val url = generateTestMapUrl(2)
            underTest.onViewAction(MarkerTapped(url))

            // Then
            with(awaitItem()) {
                mapUrl shouldBe url
            }

            with(awaitItem()) {
                selectionInProgress shouldBe true
            }

            with(awaitItem()) {
                selectionInProgress shouldBe false
                selectedMapLocation.shouldNotBeNull()
                selectedMapLocation.shouldBeInstanceOf<RichMapLocationUiModel>()
                with(selectedMapLocation as RichMapLocationUiModel) {
                    type shouldBe EVENT
                }
                displayFiltersPill shouldBe true
            }
        }
    }

    @Test
    fun `when an event marker (with null desc) is tapped, state is updated with event data`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)

            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = false)
            val retailRepository = FakeRetailRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )

            underTest.state.test {
                // Init
                awaitItem()

                // Loading
                awaitItem()

                // When
                val url = generateTestMapUrl(7)
                underTest.onViewAction(MarkerTapped(url))

                // Then
                with(awaitItem()) {
                    mapUrl shouldBe url
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe true
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe false
                    selectedMapLocation.shouldNotBeNull()
                    selectedMapLocation.shouldBeInstanceOf<RichMapLocationUiModel>()
                    with(selectedMapLocation as RichMapLocationUiModel) {
                        type shouldBe EVENT
                    }
                    displayFiltersPill shouldBe true
                }
            }
        }

    @Test
    fun `when a restaurant marker is tapped, state is updated with restaurant data`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)

        val mapRepo = FakeMapRepository(isError = false)
        val rideRepo = FakeRideRepository(isError = false)
        val restaurantRepository = FakeRestaurantRepository(isError = false)
        val eventRepository = FakeEventRepository(isError = false)
        val retailRepository = FakeRetailRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            rideRepository = rideRepo,
            restaurantRepository = restaurantRepository,
            eventRepository = eventRepository,
            retailRepository = retailRepository,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
        )

        underTest.state.test {
            // Init
            awaitItem()

            // Loading
            awaitItem()

            // When
            val url = generateTestMapUrl(3)
            underTest.onViewAction(MarkerTapped(url))

            // Then
            with(awaitItem()) {
                mapUrl shouldBe url
            }

            with(awaitItem()) {
                selectionInProgress shouldBe true
            }

            with(awaitItem()) {
                selectionInProgress shouldBe false
                selectedMapLocation.shouldNotBeNull()
                selectedMapLocation.shouldBeInstanceOf<RichMapLocationUiModel>()
                with(selectedMapLocation as RichMapLocationUiModel) {
                    type shouldBe RESTAURANT
                }
                displayFiltersPill shouldBe true
            }
        }
    }

    @Test
    fun `when a shop marker is tapped, state is updated shop data`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)

        val mapRepo = FakeMapRepository(isError = false)
        val rideRepo = FakeRideRepository(isError = false)
        val restaurantRepository = FakeRestaurantRepository(isError = false)
        val eventRepository = FakeEventRepository(isError = false)
        val retailRepository = FakeRetailRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            rideRepository = rideRepo,
            restaurantRepository = restaurantRepository,
            eventRepository = eventRepository,
            retailRepository = retailRepository,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
        )

        underTest.state.test {
            // Init
            awaitItem()

            // Loading
            awaitItem()

            // When
            val url = generateTestMapUrl(4)
            underTest.onViewAction(MarkerTapped(url))

            // Then
            with(awaitItem()) {
                mapUrl shouldBe url
            }

            with(awaitItem()) {
                selectionInProgress shouldBe true
            }

            with(awaitItem()) {
                selectionInProgress shouldBe false
                selectedMapLocation.shouldNotBeNull()
                selectedMapLocation.shouldBeInstanceOf<RichMapLocationUiModel>()
                with(selectedMapLocation as RichMapLocationUiModel) {
                    type shouldBe SHOP
                }
                displayFiltersPill shouldBe true
            }
        }
    }

    @Test
    fun `when a ride marker is tapped and the data for it cannot be fetched, state is updated with error`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)

            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = true)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = false)
            val retailRepository = FakeRetailRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )

            underTest.state.test {
                // Init
                awaitItem()

                // Loading
                awaitItem()

                // When
                val url = generateTestMapUrl(1)
                underTest.onViewAction(MarkerTapped(url))

                // Then
                with(awaitItem()) {
                    mapUrl shouldBe url
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe true
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe false
                    selectedMapLocation.shouldBeNull()
                    errorMessage.shouldNotBeNull()
                }
            }
        }

    @Test
    fun `when an event marker is tapped and the data for it cannot be fetched, state is updated with error`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)

            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = true)
            val retailRepository = FakeRetailRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )

            underTest.state.test {
                // Init
                awaitItem()

                // Loading
                awaitItem()

                // When
                val url = generateTestMapUrl(2)
                underTest.onViewAction(MarkerTapped(url))

                // Then
                with(awaitItem()) {
                    mapUrl shouldBe url
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe true
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe false
                    selectedMapLocation.shouldBeNull()
                    errorMessage.shouldNotBeNull()
                }
            }
        }

    @Test
    fun `when a restaurant marker is tapped and the data for it cannot be fetched, state is updated with error`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)

            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = true)
            val eventRepository = FakeEventRepository(isError = false)
            val retailRepository = FakeRetailRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )

            underTest.state.test {
                // Init
                awaitItem()

                // Loading
                awaitItem()

                // When
                val url = generateTestMapUrl(3)
                underTest.onViewAction(MarkerTapped(url))

                // Then
                with(awaitItem()) {
                    mapUrl shouldBe url
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe true
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe false
                    selectedMapLocation.shouldBeNull()
                    errorMessage.shouldNotBeNull()
                }
            }
        }

    @Test
    fun `given a map marker is tapped with an empty referenceId, state is updated with data`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)

            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = false)
            val retailRepository = FakeRetailRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )

            underTest.state.test {
                // Init
                awaitItem()

                // Loading
                awaitItem()

                // When
                val url = generateTestMapUrl(8)
                underTest.onViewAction(MarkerTapped(url))

                // Then
                with(awaitItem()) {
                    mapUrl shouldBe url
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe true
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe false
                    selectedMapLocation.shouldNotBeNull()
                    selectedMapLocation.shouldBeInstanceOf<SimpleMapLocationUiModel>()
                    with(selectedMapLocation as SimpleMapLocationUiModel) {
                        titleText shouldBe "Restroom"
                    }
                    errorMessage.shouldBeNull()
                }
            }
        }

    @Test
    fun `given a map marker is tapped with an incorrect referenceId, state is updated with error`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)

            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = true)
            val retailRepository = FakeRetailRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )

            underTest.state.test {
                // Init
                awaitItem()

                // Loading
                awaitItem()

                // When
                val url = generateTestMapUrl(6)
                underTest.onViewAction(MarkerTapped(url))

                // Then
                with(awaitItem()) {
                    mapUrl shouldBe url
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe true
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe false
                    selectedMapLocation.shouldBeNull()
                    errorMessage.shouldNotBeNull()
                }
            }
        }

    @Test
    fun `given a map marker is tapped with an unknown referenceId, state is updated with error`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)

            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = true)
            val retailRepository = FakeRetailRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )

            underTest.state.test {
                // Init
                awaitItem()

                // Loading
                awaitItem()

                // When
                val url = generateTestMapUrl(5)
                underTest.onViewAction(MarkerTapped(url))

                // Then
                with(awaitItem()) {
                    mapUrl shouldBe url
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe true
                }

                with(awaitItem()) {
                    selectionInProgress shouldBe false
                    selectedMapLocation.shouldBeNull()
                }
            }
        }

    @Test
    fun `given a ride marker is selected, deselecting it updates the state correctly`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)

            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = false)
            val retailRepository = FakeRetailRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )

            underTest.state.test {
                // Init + Loading
                awaitItem()
                awaitItem()

                // Loading ride marker
                val url = generateTestMapUrl(1)
                underTest.onViewAction(MarkerTapped(url))
                awaitItem()
                awaitItem()
                awaitItem()

                // When
                underTest.onViewAction(DeselectMarker)

                // Then
                with(awaitItem()) {
                    mapUrl shouldNotContain "#!?m/"
                    selectedMapLocation.shouldBeNull()
                }
            }
        }

    @Test
    fun `given park has an interactive map and user has given location permissions, way finding is set up correctly`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)

            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = false)
            val retailRepository = FakeRetailRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )

            val fakeRide = FakeRideRepository.fakeRides.first()
            val fakeLoc = WayFindingLocation(
                name = fakeRide.name,
                latitude = fakeRide.location.latitude,
                longitude = fakeRide.location.longitude,
            )

            // When
            fakeWayFindingHandler.startWayFinding(to = fakeLoc)

            // Then
            underTest.state.test {
                // Init
                awaitItem()

                with(awaitItem()) {
                    isWayFindingMode shouldBe true
                    selectedMapLocation shouldBe null
                    mapUrl shouldContain "?d/type:walking"
                    mapUrl shouldContain "startName"
                    mapUrl shouldContain "endName"
                    mapUrl shouldContain ",0"
                }
            }
        }

    @Test
    fun `given a park has an interactive map and user has not given location permissions, way finding is set up correctly`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = false)

            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)

            val mapRepo = FakeMapRepository(isError = false)
            val rideRepo = FakeRideRepository(isError = false)
            val restaurantRepository = FakeRestaurantRepository(isError = false)
            val eventRepository = FakeEventRepository(isError = false)
            val retailRepository = FakeRetailRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                mapRepository = mapRepo,
                rideRepository = rideRepo,
                restaurantRepository = restaurantRepository,
                eventRepository = eventRepository,
                retailRepository = retailRepository,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
            )

            val fakeRide = FakeRideRepository.fakeRides.first()
            val fakeLoc = WayFindingLocation(
                name = fakeRide.name,
                latitude = fakeRide.location.latitude,
                longitude = fakeRide.location.longitude,
            )

            // When
            fakeWayFindingHandler.startWayFinding(to = fakeLoc)

            // Then
            underTest.state.test {
                // Init
                awaitItem()

                with(awaitItem()) {
                    isWayFindingMode shouldBe true
                    selectedMapLocation shouldBe null
                    mapUrl shouldContain "?d/type:walking"
                    mapUrl shouldNotContain "startName"
                    mapUrl shouldContain "endName"
                    mapUrl shouldContain ",0"
                }
            }
        }

    @Test
    fun `given a selected map location, way finding is initiated successfully`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)

        val mapRepo = FakeMapRepository(isError = false)
        val rideRepo = FakeRideRepository(isError = false)
        val restaurantRepository = FakeRestaurantRepository(isError = false)
        val eventRepository = FakeEventRepository(isError = false)
        val retailRepository = FakeRetailRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            rideRepository = rideRepo,
            restaurantRepository = restaurantRepository,
            eventRepository = eventRepository,
            retailRepository = retailRepository,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
        )

        // Load marker
        val url = generateTestMapUrl(1)
        underTest.onViewAction(MarkerTapped(url))

        val fakeRide = FakeRideRepository.fakeRides.first()

        // When
        underTest.onViewAction(
            InitiateWayFinding(
                locationName = fakeRide.name,
                locationLat = fakeRide.location.latitude,
                locationLong = fakeRide.location.longitude,
            ),
        )

        // Then
        fakeWayFindingHandler.locations().test {
            awaitItem().shouldBeNull() // Initial value

            with(awaitItem()) {
                this!!.name shouldBe fakeRide.name
                latitude shouldBe fakeRide.location.latitude
            }
        }
    }

    @Test
    fun `given map is in way finding mode, way finding mode can be made to exit`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)

        val mapRepo = FakeMapRepository(isError = false)
        val rideRepo = FakeRideRepository(isError = false)
        val restaurantRepository = FakeRestaurantRepository(isError = false)
        val eventRepository = FakeEventRepository(isError = false)
        val retailRepository = FakeRetailRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            rideRepository = rideRepo,
            restaurantRepository = restaurantRepository,
            eventRepository = eventRepository,
            retailRepository = retailRepository,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
        )

        val fakeRide = FakeRideRepository.fakeRides.first()
        val fakeLoc = WayFindingLocation(
            name = fakeRide.name,
            latitude = fakeRide.location.latitude,
            longitude = fakeRide.location.longitude,
        )

        fakeWayFindingHandler.startWayFinding(to = fakeLoc)

        // When
        underTest.onViewAction(ExitWayFinding)

        // Then
        fakeWayFindingHandler.locations().test {
            awaitItem()!!.latitude shouldBe fakeRide.location.latitude // way finding location
            awaitItem() shouldBe null
        }
    }

    @Test
    fun `given a loaded map, map can be recentered to the user's current location`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)

        val mapRepo = FakeMapRepository(isError = false)
        val rideRepo = FakeRideRepository(isError = false)
        val restaurantRepository = FakeRestaurantRepository(isError = false)
        val eventRepository = FakeEventRepository(isError = false)
        val retailRepository = FakeRetailRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            rideRepository = rideRepo,
            restaurantRepository = restaurantRepository,
            eventRepository = eventRepository,
            retailRepository = retailRepository,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
        )

        underTest.state.test {
            awaitItem() // Loaded state

            // Update VM's state with a fake loaded URL
            underTest.onViewAction(UrlUpdated(testBaseUrl))

            // When
            underTest.onViewAction(RecenterMap)

            // Then
            with(awaitItem()) {
                mapUrl shouldContain "?mc/"
            }
        }
    }

    private val testBaseUrl = "https://map.concept3d.com/?id=2048#!?ct/67943,67925"

    private fun generateTestMapUrl(markerId: Int) = "$testBaseUrl#!?m/$markerId"

    private fun createViewModel(
        parkRepository: ParkRepository,
        mapRepository: MapRepository,
        rideRepository: RideRepository,
        restaurantRepository: RestaurantRepository,
        eventRepository: EventRepository,
        retailRepository: RetailRepository,
        errorHandler: ErrorHandler = get(),
        locationHandler: LocationHandler,
        wayFindingHandler: WayFindingHandler,
        uiMapper: MapUiMapper = MapUiMapper(
            stringResolver = get(),
            dateTimeProvider = get(),
            localeProvider = get(),
        ),
        mapHandler: MapHandler = fakeMapHandler,
    ) {
        underTest = MapViewModel(
            parkRepository = parkRepository,
            mapRepository = mapRepository,
            restaurantRepository = restaurantRepository,
            rideRepository = rideRepository,
            eventRepository = eventRepository,
            retailRepository = retailRepository,
            locationHandler = locationHandler,
            wayFindingHandler = wayFindingHandler,
            errorHandler = errorHandler,
            uiMapper = uiMapper,
            mapHandler = mapHandler,
        )
    }
}

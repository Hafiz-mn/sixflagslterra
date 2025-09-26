package com.sixflags.kmp.map.domain

import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.Settings
import com.russhwolf.settings.get
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.data.local.SettingsDao.Companion.KEY_VIEWED_PARK_IDS
import com.sixflags.kmp.core.domain.map.MapRepository
import com.sixflags.kmp.core.domain.park.model.ParkMap.Interactive
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.map.data.api.MapApi
import com.sixflags.kmp.map.fakes.FakeMapApi
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.test.get
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LocalMapRepositoryTest : BaseTest<MapRepository>() {

    override lateinit var underTest: MapRepository

    private val fakeSettings: Settings = MapSettings()

    @Test
    fun `given api succeeds location is returned for a marker ID`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeApi = FakeMapApi(isError = false)
        createRepository(mapApi = fakeApi, locationHandler = fakeLocationHandler)

        // When
        val repositoryResult = underTest.getMapLocation(
            mapId = 2048,
            markerId = 1,
        )

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            result!!.referenceId shouldBe "ride/1"
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api succeeds locations are cached`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeApi = FakeMapApi(isError = false)
        createRepository(mapApi = fakeApi, locationHandler = fakeLocationHandler)

        // When
        underTest.getMapLocation(mapId = 2048, markerId = 1) // should cache locations
        val repositoryResult = underTest.getMapLocation(mapId = 2048, markerId = 1)

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            result!!.referenceId shouldBe "ride/1"
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api succeeds and marker id does not exist then error is raised`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeApi = FakeMapApi(isError = false)
        createRepository(mapApi = fakeApi, locationHandler = fakeLocationHandler)

        // When
        val repositoryResult = underTest.getMapLocation(mapId = 2048, markerId = 21)

        // Then
        with(repositoryResult) {
            result.shouldBeNull()
            error.shouldNotBeNull()
        }
    }

    @Test
    fun `given api succeeds default list of categories are returned for a park`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeApi = FakeMapApi(isError = false)
        createRepository(mapApi = fakeApi, locationHandler = fakeLocationHandler)

        // When
        val repositoryResult = underTest.getDefaultCategories(mapId = 2048)

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            result shouldBe listOf(2, 4)
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api succeeds url is returned successfully for user not at a park`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeApi = FakeMapApi(isError = false)
        createRepository(mapApi = fakeApi, locationHandler = fakeLocationHandler)

        val fakePark = FakeParkRepository.fakeParks.first()
        val parkMap = fakePark.parkMap as Interactive

        // When
        val repositoryResult = underTest.getMapPreviewThumbnailUrl(
            concept3dMapId = parkMap.mapId,
            defaultUrl = parkMap.imageUrl,
        )

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            result shouldContain parkMap.mapId.toString()
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api succeeds url is returned successfully for a user in a park`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeApi = FakeMapApi(isError = false)
        createRepository(mapApi = fakeApi, locationHandler = fakeLocationHandler)

        val fakePark = FakeParkRepository.fakeParks.first()
        val parkMap = fakePark.parkMap as Interactive

        // When
        val repositoryResult = underTest.getMapPreviewThumbnailUrl(
            concept3dMapId = parkMap.mapId,
            target = fakePark.location,
            defaultUrl = parkMap.imageUrl,
        )

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            result shouldContain parkMap.mapId.toString()
            error.shouldBeNull()
        }
    }

    @Test
    fun `if api fails url for a park is returned as the default url`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeApi = FakeMapApi(isError = true)
        createRepository(mapApi = fakeApi, locationHandler = fakeLocationHandler)

        val fakePark = FakeParkRepository.fakeParks.first()
        val parkMap = fakePark.parkMap as Interactive

        // When
        val repositoryResult = underTest.getMapPreviewThumbnailUrl(
            concept3dMapId = parkMap.mapId,
            defaultUrl = parkMap.imageUrl,
        )

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            result shouldBe parkMap.imageUrl
            error.shouldBeNull()
        }
    }

    @Test
    fun `given api succeeds map filters are generated correctly`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeApi = FakeMapApi(isError = false)
        createRepository(mapApi = fakeApi, locationHandler = fakeLocationHandler)

        val fakePark = FakeParkRepository.fakeParks.first()
        val parkMap = fakePark.parkMap as Interactive

        // When
        val repositoryResult = underTest.generateFilters(mapId = parkMap.mapId)

        // Then
        with(repositoryResult) {
            result.shouldNotBeNull()
            result!!.size shouldBe 2
            result!!.first().children.size shouldBe 1
            result!!.first().children.first().children.shouldBeEmpty()
            error.shouldBeNull()
        }
    }

    @Test
    fun `given a parkId map display banner state is set correctly`() {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeApi = FakeMapApi(isError = false)
        createRepository(mapApi = fakeApi, locationHandler = fakeLocationHandler)

        // When
        val fakeParkId = FakeParkRepository.fakeParks.first().id
        underTest.setDisplayedBanner(parkId = fakeParkId)

        // Then
        fakeSettings.getString(KEY_VIEWED_PARK_IDS, "") shouldContain fakeParkId.toString()
    }

    @Test
    fun `given a parkId that is already added to settings map display banner state is set correctly`() {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeApi = FakeMapApi(isError = false)
        createRepository(mapApi = fakeApi, locationHandler = fakeLocationHandler)

        val fakeParkId = FakeParkRepository.fakeParks.first().id
        fakeSettings.putString(KEY_VIEWED_PARK_IDS, "//$fakeParkId")

        // When
        underTest.setDisplayedBanner(parkId = fakeParkId)

        // Then
        val viewedParksIds = fakeSettings.getString(KEY_VIEWED_PARK_IDS, "")
        viewedParksIds shouldContain fakeParkId.toString()
        viewedParksIds.split("//").count { it == fakeParkId.toString() } shouldBe 1
    }

    @Test
    fun `given a parkId map display banner state is retrieved correctly`() {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeApi = FakeMapApi(isError = false)
        createRepository(mapApi = fakeApi, locationHandler = fakeLocationHandler)

        val fakeParkId = FakeParkRepository.fakeParks.first().id

        // When
        val bannerState = underTest.hasDisplayedBanner(parkId = fakeParkId)

        // Then
        bannerState.result shouldBe false
    }

    @Test
    fun `given a parkId that is already added to settings map display banner state is retrieved correctly`() {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeApi = FakeMapApi(isError = false)
        createRepository(mapApi = fakeApi, locationHandler = fakeLocationHandler)

        val fakeParkId = FakeParkRepository.fakeParks.first().id
        fakeSettings.putString(KEY_VIEWED_PARK_IDS, "//$fakeParkId")

        // When
        val bannerState = underTest.hasDisplayedBanner(parkId = fakeParkId)

        // Then
        bannerState.result shouldBe true
    }

    private fun createRepository(
        dispatcherProvider: DispatcherProvider = get(),
        mapApi: MapApi,
        mapper: MapRepositoryMapper = MapRepositoryMapper(),
        locationHandler: LocationHandler,
    ) {
        underTest = LocalMapRepository(
            dispatcherProvider = dispatcherProvider,
            locationHandler = locationHandler,
            mapApi = mapApi,
            mapper = mapper,
            settingsDao = SettingsDao(fakeSettings),
        )
    }
}

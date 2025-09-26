package com.sixflags.kmp.core.domain.park

import com.sixflags.kmp.core.api.data.api.core.model.asRepositoryResult
import com.sixflags.kmp.core.api.data.api.park.ParkApi
import com.sixflags.kmp.core.api.data.api.park.model.ParksApiModel
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.error
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.success
import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.api.domain.fromException
import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.db.dao.ParksDao
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.cache.ParkListCache
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.utils.AnalyticsBridge
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.LocationHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

interface ParkRepository {

    /**
     * A non blocking function that will kick off a thread and update the parks data with a fresh
     * API call. Will also trigger an update to the selected park if one has already been set.
     */
    fun refreshParks()

    fun observeSelectedPark(): Flow<Park?>

    fun getSelectedPark(): RepositoryResult<Park>

    suspend fun setSelectedPark(parkId: Int)

    suspend fun clearSelectedPark()

    fun observeParks(
        skipMemoryCache: Boolean = false,
        skipDbCache: Boolean = false,
        refreshData: Boolean = false,
    ): Flow<RepositoryResult<List<Park>>>

    suspend fun getParkById(id: Int): RepositoryResult<Park>

    suspend fun observeParksByLocation(
        skipMemoryCache: Boolean = false,
        skipDbCache: Boolean = false,
        refreshData: Boolean = false,
        radius: Double = NO_RADIUS,
        maxLimit: Int = NO_LIMIT,
    ): Flow<RepositoryResult<List<Park>>>

    suspend fun getFeaturedParks(): RepositoryResult<List<Park>>

    suspend fun getParksByIds(ids: List<Int>): RepositoryResult<List<Park>>
}

class OfflineFirstParkRepository constructor(
    private val dispatcherProvider: DispatcherProvider,
    private val parkApi: ParkApi,
    private val memoryCache: ParkListCache,
    private val mapper: ParkRepositoryMapper,
    private val locationHandler: LocationHandler,
    private val parksDao: ParksDao,
    private val scope: CoroutineScope,
    private val analyticsBridge: AnalyticsBridge,
) : ParkRepository {

    private val _selectedPark = MutableStateFlow<Park?>(null)

    override fun refreshParks() {
        // Launching a scope so that this is function is non blocking.
        scope.launch {
            fetchAllParks().flatMap { apiResult ->
                parksDao.insertUpdateParks(apiResult.parks)
                val currentSelectedPark = _selectedPark.value
                if (currentSelectedPark != null) {
                    val park = apiResult.parks
                        .first { it.id == currentSelectedPark.id }
                        .let(mapper::mapPark)
                    _selectedPark.emit(park)
                }
            }
        }
    }

    override fun observeSelectedPark(): Flow<Park?> = _selectedPark

    override fun getSelectedPark(): RepositoryResult<Park> {
        return try {
            success(_selectedPark.value!!)
        } catch (e: Exception) {
            error(RepositoryError.fromException(e, null))
        }
    }

    override suspend fun setSelectedPark(parkId: Int) {
        observeParks().last().flatMap { parks ->
            val selectedPark = parks.first { it.id == parkId }
            analyticsBridge.onParkSelected(parkAbbreviation = selectedPark.abbreviation)
            _selectedPark.emit(selectedPark)
        }
    }

    override suspend fun clearSelectedPark() {
        _selectedPark.emit(null)
    }

    override fun observeParks(
        skipMemoryCache: Boolean,
        skipDbCache: Boolean,
        refreshData: Boolean,
    ): Flow<RepositoryResult<List<Park>>> = flow {
        val memoryCachedParks = memoryCache.get()

        val cachedParks = when {
            !skipMemoryCache && !memoryCachedParks.isNullOrEmpty() -> memoryCachedParks
            !skipDbCache -> parksDao.getAllParks().let(mapper::mapParks)
            else -> emptyList()
        }

        // If the forceUpdateParks flag is enabled then we want to proceed and fetch all parks
        // and emit them before emitting any cached data.
        when {
            cachedParks.isEmpty() || refreshData -> {
                if (cachedParks.isNotEmpty()) {
                    emit(success(cachedParks))
                }
                fetchAllParks().onSuccess { apiModel ->
                    parksDao.insertUpdateParks(apiModel.parks)
                    val remoteParks = mapper.mapParks(apiModel)
                    memoryCache.set(remoteParks)
                    emit(success(remoteParks))
                }.onError {
                    // Ignore error if cached data was emitted
                    if (cachedParks.isEmpty()) {
                        emit(error(it))
                    }
                }
            }

            else -> emit(success(cachedParks))
        }
    }

    override suspend fun getParkById(id: Int): RepositoryResult<Park> {
        return observeParks(
            refreshData = memoryCache.get() == null,
        ).last()
            .flatMap { parks -> parks.first { it.id == id } }
    }

    override suspend fun observeParksByLocation(
        skipMemoryCache: Boolean,
        skipDbCache: Boolean,
        refreshData: Boolean,
        radius: Double,
        maxLimit: Int,
    ): Flow<RepositoryResult<List<Park>>> {
        return observeParks(
            skipMemoryCache = skipMemoryCache,
            skipDbCache = skipDbCache,
            refreshData = refreshData,
        ).map { results ->
            results.flatMap { allParks ->
                val parks = if (locationHandler.hasLocationPermission()) {
                    val currentLocation = locationHandler.getLastKnownLocation()
                    filterParksByDistance(
                        parks = allParks,
                        location = currentLocation,
                        radius = radius,
                    )
                } else {
                    allParks
                }
                parks.take(if (maxLimit == NO_LIMIT) parks.count() else maxLimit)
            }
        }
    }

    override suspend fun getFeaturedParks(): RepositoryResult<List<Park>> {
        return observeParks().first().flatMap { parks -> parks.filter { it.id in featuredParkIds } }
    }

    override suspend fun getParksByIds(ids: List<Int>): RepositoryResult<List<Park>> {
        return observeParks().first().flatMap { parks -> parks.filter { it.id in ids } }
    }

    /**
     * Iterates through the [parks] and calculates the distance from that park to the [location]
     * provided. Returns the parks filtered by any object that is within the [radius] provided,
     * in order of closest park first.
     */
    private fun filterParksByDistance(
        parks: List<Park>,
        location: Location,
        radius: Double,
    ): List<Park> {
        val parkList = mutableListOf<Park>()
        val parkMap = parks.groupBy { park ->
            locationHandler.getDistanceBetween(park.location, location)
        }.filter { (distance, _) -> distance <= radius || radius == NO_RADIUS }
        parkMap.keys.sortedBy { distance -> distance }
            .forEach { distance -> parkList.addAll(parkMap[distance] ?: emptyList()) }
        return parkList
    }

    private suspend fun fetchAllParks(): RepositoryResult<ParksApiModel> {
        return withContext(dispatcherProvider.io()) {
            parkApi.getAllParks().asRepositoryResult()
        }
    }
}

private const val NO_RADIUS = 0.0
private const val NO_LIMIT = -1

// TODO: To be defined by the client of what parks should be considered featured
private val featuredParkIds = listOf(1, 2, 3)

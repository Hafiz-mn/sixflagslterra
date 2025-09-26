package com.sixflags.kmp.map.domain

import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.map.domain.MapConstants.Parameters.FRAGMENT_FORCE_LOCATION_SERVICES
import com.sixflags.kmp.map.domain.MapConstants.Parameters.PARAM_HOME_BUTTON_HIDE
import com.sixflags.kmp.map.domain.MapConstants.Parameters.PARAM_MAP_CONTROLS_HIDE
import com.sixflags.kmp.map.domain.MapConstants.Parameters.PARAM_MAP_ID
import com.sixflags.kmp.map.domain.MapConstants.Parameters.PARAM_SIDE_BAR_HIDE
import com.sixflags.kmp.map.domain.MapConstants.Parameters.PARAM_TOP_BAR_HIDE
import io.ktor.http.URLBuilder
import io.ktor.http.path
import kotlin.random.Random

internal object MapConstants {
    const val REF_RIDE = "ride"
    const val REF_DINING = "dining"
    const val REF_EVENT = "event"
    const val REF_SHOP = "shop"

    private const val MAP_VIEW_ZOOM_LEVEL = 18
    private const val STATIC_MAP_ZOOM_LEVEL = 18

    private const val BASE_MAP_URL = "https://map.concept3d.com"

    private object Parameters {
        const val PARAM_MAP_ID = "id"
        const val PARAM_SIDE_BAR_HIDE = "sbh"
        const val PARAM_TOP_BAR_HIDE = "tbh"
        const val PARAM_HOME_BUTTON_HIDE = "hh"
        const val PARAM_MAP_CONTROLS_HIDE = "mch"
        const val FRAGMENT_FORCE_LOCATION_SERVICES = "fls"
    }

    /**
     * NOTE: [hasLocationPermission] must _only_ be set to `true` if a user's device
     * actually has location permissions turned on. This is necessary as setting
     * [hasLocationPermission] as true force-enabled location tracking on the Map.
     */
    fun mapUrl(
        mapId: Int,
        categoriesQuery: String,
        center: Location,
        hasLocationPermission: Boolean,
    ): String {
        val mapCenter = "${center.latitude},${center.longitude}"
        return createBaseMapUrlBuilder(mapId = mapId).apply {
            fragment =
                "!?fh/?ph/?wd/?lh/?lvlh/?z/$MAP_VIEW_ZOOM_LEVEL/?mc/$mapCenter?ct/$categoriesQuery"
            if (hasLocationPermission) {
                fragment += "/?$FRAGMENT_FORCE_LOCATION_SERVICES"
            }
        }.buildString()
    }

    /**
     * NOTE: [hasLocationPermission] must _only_ be set to `true` if a user's device
     * actually has location permissions turned on. This is necessary as setting
     * [hasLocationPermission] as true force-enabled location tracking on the Map.
     */
    fun mapUrlWithoutCenter(
        mapId: Int,
        categoriesQuery: String,
        hasLocationPermission: Boolean,
    ): String {
        return createBaseMapUrlBuilder(mapId = mapId).apply {
            fragment = "!?fh/?ph/?wd/?lh/?lvlh/?z/$MAP_VIEW_ZOOM_LEVEL/?ct/$categoriesQuery"
            if (hasLocationPermission) {
                fragment += "/?$FRAGMENT_FORCE_LOCATION_SERVICES"
            }
        }.buildString()
    }

    fun generateMapCenterParam(center: Location): String {
        val mapCenterString = "${center.latitude},${center.longitude}"
        // We create and append a random bogus parameter to make sure the map soft refreshes with new central coordinates
        val randomParam = generateRandomParam()
        return "/?mc/$mapCenterString/?$randomParam/"
    }

    private fun generateRandomParam(): String {
        val alphabet = "abcdefghijklmnopqrstuvwxyz"
        val random = Random
        return (1..5)
            .map { alphabet[random.nextInt(0, alphabet.length)] }
            .joinToString("")
    }

    /**
     * NOTE: [hasLocationPermission] must _only_ be set to `true` if a user's device
     * actually has location permissions turned on. This is necessary as setting
     * [hasLocationPermission] as true force-enabled location tracking on the Map.
     */
    fun wayFindingUrl(
        mapId: Int,
        from: WayFindingLocation,
        to: WayFindingLocation,
        hasLocationPermission: Boolean,
    ): String {
        val startName = sanitizeWayFindingLocationName(from.name)
        val fromLocStr = "${from.latitude},${from.longitude},0"
        val endName = sanitizeWayFindingLocationName(to.name)
        val toLocStr = "${to.latitude},${to.longitude},0"

        return createBaseMapUrlBuilder(mapId = mapId).apply {
            fragment =
                "!?fh/?ph/?wd/?lh/?lvlh/?z/$MAP_VIEW_ZOOM_LEVEL/?d/type:walking;ada:false;from:$fromLocStr;startName:$startName;to:$toLocStr;endName:$endName;"
            if (hasLocationPermission) {
                fragment += "/?$FRAGMENT_FORCE_LOCATION_SERVICES"
            }
        }.buildString()
    }

    /**
     * NOTE: [hasLocationPermission] must _only_ be set to `true` if a user's device
     * actually has location permissions turned on. This is necessary as setting
     * [hasLocationPermission] as true force-enabled location tracking on the Map.
     */
    fun wayFindingUrl(
        mapId: Int,
        to: WayFindingLocation,
        hasLocationPermission: Boolean,
    ): String {
        val endName = sanitizeWayFindingLocationName(to.name)
        val toLocStr = "${to.latitude},${to.longitude},0"
        return createBaseMapUrlBuilder(mapId = mapId).apply {
            fragment =
                "!?fh/?ph/?wd/?lh/?lvlh/?z/$MAP_VIEW_ZOOM_LEVEL/?d/type:walking;ada:false;to:$toLocStr;endName:$endName;"
            if (hasLocationPermission) {
                fragment += "/?$FRAGMENT_FORCE_LOCATION_SERVICES"
            }
        }.buildString()
    }

    private fun sanitizeWayFindingLocationName(name: String): String {
        return name.replace("‘", "'").replace("’", "'")
    }

    private fun createBaseMapUrlBuilder(mapId: Int): URLBuilder {
        return URLBuilder(BASE_MAP_URL).apply {
            parameters.append(PARAM_MAP_ID, mapId.toString())
            parameters.append(PARAM_SIDE_BAR_HIDE, "")
            parameters.append(PARAM_TOP_BAR_HIDE, "")
            parameters.append(PARAM_HOME_BUTTON_HIDE, "")
            parameters.append(PARAM_MAP_CONTROLS_HIDE, "")
        }
    }

    fun locationIconUrl(iconPath: String, mapId: Int): String {
        val baseUrl = "https://cms.concept3d.com"
        return URLBuilder(baseUrl).apply {
            path("/assets/$mapId/$iconPath")
        }.buildString()
    }

    fun staticMapUrl(mapId: Int, locationId: Int): String {
        val mapScale = 2
        val baseUrl = "https://staticmap.concept3d.com/map/static-map"
        return URLBuilder(baseUrl).apply {
            parameters.append("map", mapId.toString())
            parameters.append("loc", locationId.toString())
            parameters.append("scale", mapScale.toString())
            parameters.append("zoom", STATIC_MAP_ZOOM_LEVEL.toString())
        }.buildString()
    }
}

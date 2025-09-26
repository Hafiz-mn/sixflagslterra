package com.sixflags.android.deeplinks

import android.net.Uri
import com.sixflags.android.deeplinks.DeepLinkRouter.DeepLinkPath.MAP
import com.sixflags.android.deeplinks.DeepLinkRouter.DeepLinkPath.PARK
import com.sixflags.android.deeplinks.DeepLinkRouter.DeepLinkPath.PASS
import com.sixflags.android.deeplinks.DeepLinkRouter.DeepLinkPath.RESTAURANT
import com.sixflags.android.deeplinks.DeepLinkRouter.DeepLinkPath.RIDE
import com.sixflags.android.deeplinks.DeepLinkRouter.DeepLinkPath.SCAN_PASS
import com.sixflags.android.deeplinks.DeepLinkRouter.DeepLinkPath.SHOW
import com.sixflags.android.deeplinks.model.DeepLinkRoute
import com.sixflags.android.features.dining.navigation.DiningDestination
import com.sixflags.android.navigation.BOTTOM_TABS
import com.sixflags.android.navigation.graphs.DiningGraph
import com.sixflags.android.navigation.graphs.MapGraph
import com.sixflags.android.navigation.graphs.ParkHomeGraph
import com.sixflags.android.navigation.graphs.PassesGraph
import com.sixflags.android.navigation.graphs.RideGraph
import com.sixflags.android.passes.navigation.PassesDestination
import com.sixflags.android.ride.navigation.RideDestination
import com.sixflags.android.show.navigation.ShowDestination

@Suppress("MagicNumber", "TooManyFunctions")
object DeepLinkRouter {

    fun createDeepLinkRoute(deepLink: String): DeepLinkRoute {
        val deepLink = Uri.parse(deepLink)
        val segments = deepLink.pathSegments
        return when (segments[0]) {
            PARK -> handleParkLinks(segments)
            SCAN_PASS -> createScanPassRoute()
            else -> createEmptyRoute()
        }
    }

    private fun handleParkLinks(segments: List<String>): DeepLinkRoute {
        val parkId = segments[1].toInt()
        return if (segments.count() == 2) {
            createParkHomeRoute(parkId)
        } else {
            when (segments[2]) {
                PASS -> createBuyPassRoute(parkId)
                MAP -> createMapRoute(parkId)
                RIDE -> createRideDetailRoute(
                    parkId = parkId,
                    rideId = segments[3].toInt(),
                )

                RESTAURANT -> handleRestaurantLink(parkId, segments)

                SHOW -> {
                    createShowDetailRoute(parkId = parkId, showId = segments[3].toInt())
                }

                else -> createEmptyRoute()
            }
        }
    }

    /**
     * park/{{parkId}}/restaurant/{{restaurantId}}
     * park/{{parkId}}/restaurant/{{restaurantId}}/order/{{orderId}}
     * park/{{parkId}}/restaurants/{{restaurantId}}/bag
     */
    private fun handleRestaurantLink(parkId: Int, segments: List<String>): DeepLinkRoute {
        val restaurantId = segments[3].toInt()
        return when (segments.count()) {
            5 -> createBagRoute(
                parkId = parkId,
                restaurantId = restaurantId,
            )

            6 -> createOrderDetailRoute(
                parkId = parkId,
                orderId = segments[5],
            )

            else -> createRestaurantDetailRoute(parkId, restaurantId)
        }
    }

    /**
     * park/{parkId}/pass
     */
    private fun createBuyPassRoute(parkId: Int): DeepLinkRoute {
        return DeepLinkRoute(
            parkId = parkId,
            tab = BOTTOM_TABS.first { it.graph is PassesGraph },
            routes = listOf(
                PassesDestination.BuyPass.createRoute(PassesGraph, parkId),
            ),
        )
    }

    /**
     * park/{parkId}/map
     */
    private fun createMapRoute(parkId: Int): DeepLinkRoute {
        return DeepLinkRoute(
            parkId = parkId,
            tab = BOTTOM_TABS.first { it.graph is MapGraph },
            routes = emptyList(),
        )
    }

    /**
     * park/{parkId}/ride/{rideId}
     */
    private fun createRideDetailRoute(parkId: Int, rideId: Int): DeepLinkRoute {
        return DeepLinkRoute(
            parkId = parkId,
            tab = BOTTOM_TABS.first { it.graph is RideGraph },
            routes = listOf(
                RideDestination.RideDetail.createRoute(RideGraph, rideId),
            ),
        )
    }

    /**
     * park/{parkId}/show/{showId}
     */
    private fun createShowDetailRoute(parkId: Int, showId: Int): DeepLinkRoute {
        return DeepLinkRoute(
            parkId = parkId,
            tab = BOTTOM_TABS.first { it.graph is ParkHomeGraph },
            routes = listOf(
                ShowDestination.ShowList.createRoute(ParkHomeGraph),
                ShowDestination.ShowDetail.createRoute(ParkHomeGraph, showId),
            ),
        )
    }

    /**
     * park/{parkId}/restaurant/{restaurantId}/order/{{orderId}}
     */
    private fun createOrderDetailRoute(
        parkId: Int,
        orderId: String,
    ): DeepLinkRoute {
        return DeepLinkRoute(
            parkId = parkId,
            tab = BOTTOM_TABS.first { it.graph is DiningGraph },
            routes = listOf(
                DiningDestination.FoodOrderDetail.createRoute(DiningGraph, orderId),
            ),
        )
    }

    /**
     * park/{parkId}/restaurant/{restaurantId}/bag
     */
    private fun createBagRoute(parkId: Int, restaurantId: Int): DeepLinkRoute {
        return DeepLinkRoute(
            parkId = parkId,
            tab = BOTTOM_TABS.first { it.graph is DiningGraph },
            routes = listOf(
                DiningDestination.Bag.createRoute(
                    DiningGraph,
                    restaurantId,
                ),
            ),
        )
    }

    /**
     * park/{parkId}/restaurant/{restaurantId}
     */
    private fun createRestaurantDetailRoute(parkId: Int, restaurantId: Int): DeepLinkRoute {
        return DeepLinkRoute(
            parkId = parkId,
            tab = BOTTOM_TABS.first { it.graph is DiningGraph },
            routes = listOf(
                DiningDestination.RestaurantMenu.createRoute(
                    DiningGraph,
                    restaurantId,
                ),
            ),
        )
    }

    /**
     * park/{parkId}
     */
    private fun createParkHomeRoute(parkId: Int): DeepLinkRoute {
        return DeepLinkRoute(
            parkId = parkId,
            tab = BOTTOM_TABS.first { it.graph is ParkHomeGraph },
            routes = listOf(),
        )
    }

    /**
     * /scan-pass
     */
    private fun createScanPassRoute(): DeepLinkRoute {
        return DeepLinkRoute(
            parkId = null,
            tab = BOTTOM_TABS.first { it.graph is PassesGraph },
            routes = listOf(
                PassesDestination.ScanPass.createRoute(PassesGraph),
            ),
        )
    }

    private fun createEmptyRoute(): DeepLinkRoute {
        return DeepLinkRoute(
            parkId = null,
            tab = BOTTOM_TABS.first { it.graph is ParkHomeGraph },
            routes = emptyList(),
        )
    }

    internal object DeepLinkPath {
        const val LINK = "link"
        const val PARK = "park"
        const val PASS = "pass"
        const val MAP = "map"
        const val RIDE = "ride"
        const val RESTAURANT = "restaurant"
        const val SHOW = "show"
        const val SCAN_PASS = "scan-pass"
    }
}

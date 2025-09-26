//
//  AnalyticsManager.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 6/1/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import QMNative
import SixFlagsKMM

protocol AnalyticsEventProtocol {
	var key: String { get }
	var params: [String: String] { get }
	func log()
}

extension AnalyticsEventProtocol {
	func log() {
		FirebaseAnalyticsService.shared.logEvent(event: AnalyticsEventAdapter(self))
	}
}

/// Used to convert non-class type `enum` to class-protocol
private final class AnalyticsEventAdapter: AnalyticsEvent {
	let key: String
	let params: [String: String]

	init(_ event: AnalyticsEventProtocol) {
		key = event.key
		params = event.params
	}
}

enum AnalyticsManager {
	enum Origin: String {
		// Common
		case awayFromPark = "home"
		case sideMenu = "burger"
		// Tickets & Passes
		case parkHome = "park"
		case myPasses = "my_passes"
		case userTapTabBarPasses = "passes_tab"
		// Parks
		case parkList = "list"
		case parkSearch = "search"
		case awayFromParkCarousel = "home_carousel"
		// Map
		case userTapTabBarMap = "map_tab"
		case mapThumbnail = "map_thumbnail"
		// Rides
		case userTapTabBarRides = "rides_tab"
		// Dining
		case userTapTabBarDining = "dining_tab"
	}

	enum Events {
		enum Global: AnalyticsEventProtocol {
			// TODO: (Rob) why not move these to Origin?
			enum Screen: String {
				case awayFromPark = "Away from Park Screen"
				case restaurantMenu = "Restaurant Menu Screen"
			}

			case redirectToLocationSettings(screen: Screen)

			var key: String {
				switch self {
				case .redirectToLocationSettings:
					return "location_settings_redirect"
				}
			}

			var params: [String: String] {
				switch self {
				case .redirectToLocationSettings(let screen):
					return ["screen": screen.rawValue]
				}
			}
		}

		enum Onboarding: AnalyticsEventProtocol {
			case answeredLocationPrompt(permission: String)
			case answeredNotificationPrompt(allowed: Bool)

			var key: String {
				switch self {
				case .answeredLocationPrompt:
					return "location_prompt_answered"
				case .answeredNotificationPrompt:
					return "notification_prompt_answered"
				}
			}

			var params: [String: String] {
				switch self {
				case .answeredLocationPrompt(let permission):
					return ["permission": permission]
				case .answeredNotificationPrompt(let allowed):
					return ["allowed": allowed ? "true" : "false"]
				}
			}
		}

		enum Root: AnalyticsEventProtocol {
			case viewedParkList(origin: AnalyticsManager.Origin)
			case selectedPark(origin: AnalyticsManager.Origin, park: ParkSchema, searchQuery: String?)

			var key: String {
				switch self {
				case .viewedParkList:
					return "select_parks_list_viewed"
				case .selectedPark:
					return "park_selected"
				}
			}

			var params: [String: String] {
				switch self {
				case .viewedParkList(let origin):
					return ["origin": origin.rawValue]
				case .selectedPark(let origin, let park, let searchQuery):
					return [
						"origin": origin.rawValue,
						"search_query": searchQuery,
					]
						.compactMapValues { $0 }
						.merging(park.data)
				}
			}
		}

		enum ParkHome: AnalyticsEventProtocol {
			case accessibilityGuideIntent
			case parkLinkIntent(link: ParkVisitLink)

			var key: String {
				switch self {
				case .accessibilityGuideIntent:
					return "accessibility_guide_view_intent"
				case .parkLinkIntent(let link):
					return link.analyticsEvent.key
				}
			}

			var params: [String: String] {
				switch self {
				case .accessibilityGuideIntent:
					return [:]
				case .parkLinkIntent(let link):
					return link.analyticsEvent.params
				}
			}
		}

		enum Rides: AnalyticsEventProtocol {
			case viewedRides(origin: AnalyticsManager.Origin)
			case selectedRide(ride: RideSchema, filters: [String], searchQuery: String)
			case shareRideIntent(ride: RideSchema)

			var key: String {
				switch self {
				case .viewedRides:
					return "rides_tab_viewed"
				case .selectedRide:
					return "ride_selected"
				case .shareRideIntent:
					return "ride_share_intent"
				}
			}

			var params: [String: String] {
				switch self {
				case .viewedRides:
					return [:]
				case .selectedRide(let ride, let filters, let searchQuery):
					return ride.data
						.merging(
							[
								"filters": filters.joined(separator: ","),
								"search_query": searchQuery,
							]
						)
				case .shareRideIntent(let ride):
					return ride.data
				}
			}
		}

		enum Passes: AnalyticsEventProtocol {
			case buyPassesIntent(origin: AnalyticsManager.Origin, park: ParkSchema?)
			case viewedMyPasses(origin: AnalyticsManager.Origin, park: ParkSchema?, passCount: Int32?)
			case buyAddOnIntent(park: ParkSchema)

			var key: String {
				switch self {
				case .buyPassesIntent:
					return "buy_passes_intent"
				case .viewedMyPasses:
					return "my_passes_viewed"
				case .buyAddOnIntent:
					return "one_day_addons_intent"
				}
			}

			var params: [String: String] {
				switch self {
				case .buyPassesIntent(let origin, let park):
					return ["origin": origin.rawValue]
						.merging(park?.data ?? [:])
				case .viewedMyPasses(let origin, let park, let passCount):
					return [
						"origin": origin.rawValue,
						"pass_count": passCount.map { String($0) },
					]
						.compactMapValues { $0 }
						.merging(park?.data ?? [:])
				case .buyAddOnIntent(let park):
					return park.data
				}
			}
		}

		enum ParkMap: AnalyticsEventProtocol {
			case viewedMap(origin: AnalyticsManager.Origin, park: ParkSchema?)

			var key: String {
				switch self {
				case .viewedMap:
					return "map_tab_viewed"
				}
			}

			var params: [String: String] {
				switch self {
				case .viewedMap(let origin, let park):
					return ["origin": origin.rawValue]
						.merging(park?.data ?? [:])
				}
			}
		}

		enum Dining: AnalyticsEventProtocol {
			case viewedDining(origin: AnalyticsManager.Origin)
			// TODO: Restore this after implementing the flow to open mobile food order push notifications.
			//	case receivedOrderNotification(orderID: OrderID, restaurant: RestaurantSchema, status: String, price: Double, foodCount: Int)
			// TODO: Remove this after implementing the flow to open mobile food order push notifications.
			case receivedOrderNotification(orderID: OrderID)

			var key: String {
				switch self {
				case .viewedDining:
					return "dining_tab_viewed"
				case .receivedOrderNotification:
					return "food_order_notification"
				}
			}

			var params: [String: String] {
				switch self {
				case .viewedDining:
					return [:]
				case .receivedOrderNotification(let orderID):
					return ["order_id": orderID]

					/*	// TODO: Restore this after implementing the flow to open mobile food order push notifications.
					 case .receivedOrderNotification(let orderID, let restaurant, let status, let price, let foodCount):
					 return restaurant.data
					 .merging(
					 ["order_id": orderID,"status": status,"total_price": String(price),"food_count": String(foodCount),]
					 )
					 */
				}
			}
		}
	}
}

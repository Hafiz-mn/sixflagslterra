//
//  DeepLinkDestination.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 5/22/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import FirebaseDynamicLinks
import Foundation

enum DeepLinkDestination {
	case none
	case webURL(url: URL)
	case scanPass
	case park(parkID: ParkID)
	case parkMap(parkID: ParkID)
	case parkPasses(parkID: ParkID)
	case rideDetail(parkID: ParkID, rideID: RideID)
	case showDetail(parkID: ParkID, showID: ShowID)
	case restaurantBag(parkID: ParkID, restaurantID: RestaurantID)
	case restaurantDetail(parkID: ParkID, restaurantID: RestaurantID)
	case orderDetail(parkID: ParkID, restaurantID: RestaurantID, orderID: OrderID)

	var parkID: ParkID? {
		switch self {
		case .park(let parkID),
				.parkMap(let parkID),
				.parkPasses(let parkID),
				.rideDetail(let parkID, _),
				.showDetail(let parkID, _),
				.restaurantBag(let parkID, _),
				.restaurantDetail(let parkID, _),
				.orderDetail(let parkID, _, _):
			return parkID
		case .none, .webURL, .scanPass:
			return nil
		}
	}

	var tab: ParkHomeRootView.Tab? {
		switch self {
		case .park, .showDetail:
			return .park
		case .parkMap:
			return .map
		case .parkPasses:
			return .passes
		case .rideDetail:
			return .rides
		case .restaurantDetail, .restaurantBag, .orderDetail:
			return .dining
		case .none, .webURL, .scanPass:
			return nil
		}
	}

	var isParkHomeRoot: Bool {
		switch self {
		case .park, .parkMap, .parkPasses:
			return true
		case .none,
				.webURL,
				.scanPass,
				.rideDetail,
				.showDetail,
				.restaurantBag,
				.restaurantDetail,
				.orderDetail:
			return false
		}
	}

	static func create(withURL url: URL) -> DeepLinkDestination? {
		switch url.path {
		case let path where Path.scanPass.matches(path):
			return .scanPass
		case let path where Path.park.matches(path):
			if let parkID: ParkID = getID(of: .park, fromURL: url) {
				return .park(parkID: parkID)
			}
		case let path where Path.parkMap.matches(path):
			if let parkID: ParkID = getID(of: .park, fromURL: url) {
				return .parkMap(parkID: parkID)
			}
		case let path where Path.parkPasses.matches(path):
			if let parkID: ParkID = getID(of: .park, fromURL: url) {
				return .parkPasses(parkID: parkID)
			}
		case let path where Path.rideDetail.matches(path):
			if let parkID: ParkID = getID(of: .park, fromURL: url),
			   let rideID: RideID = getID(of: .ride, fromURL: url) {
				return .rideDetail(parkID: parkID, rideID: rideID)
			}
		case let path where Path.showDetail.matches(path):
			if let parkID: ParkID = getID(of: .park, fromURL: url),
			   let showID: ShowID = getID(of: .show, fromURL: url) {
				return .showDetail(parkID: parkID, showID: showID)
			}
		case let path where Path.restaurantBag.matches(path):
			if let parkID: ParkID = getID(of: .park, fromURL: url),
			   let restaurantID: RestaurantID = getID(of: .restaurant, fromURL: url) {
				/// Because of the lifecycle of the Restaurant Bag, which is destroyed whenever a user leaves a Restaurant,
				/// deep linking to an existing bag is not expected to work and can be disregarded.
				///
				/// In the future we may consider local notifications to prompt users to complete their orders.
				return .restaurantBag(parkID: parkID, restaurantID: restaurantID)
			}
		case let path where Path.restaurantDetail.matches(path):
			if let parkID: ParkID = getID(of: .park, fromURL: url),
			   let restaurantID: RestaurantID = getID(of: .restaurant, fromURL: url) {
				return .restaurantDetail(parkID: parkID, restaurantID: restaurantID)
			}
		case let path where Path.orderDetail.matches(path):
			if let parkID: ParkID = getID(of: .park, fromURL: url),
			   let restaurantID: RestaurantID = getID(of: .restaurant, fromURL: url),
			   let orderID: OrderID = getID(of: .order, fromURL: url) {
				return .orderDetail(parkID: parkID, restaurantID: restaurantID, orderID: orderID)
			}
		default:
			/// When we have a URL that is not familiar, check for a "link" `queryParam`.
			/// This can be returned after a short deepLink is expanded
			if let linkQueryItem = URLComponents(url: url, resolvingAgainstBaseURL: true)?
					.queryItems?
					.first(where: { $0.name == "link" }),
			   let linkURL = URL(string: linkQueryItem.value ?? "") {
				return Self.create(withURL: linkURL)
			}

			/// Otherwise remove headers to improve UI, and present a webview
			let sanitizedURL: URL
			if #available(iOS 16.0, *) {
				sanitizedURL = url
					.appending(queryItems: [URLQueryItem(name: "noheaders", value: nil)])
			} else {
				sanitizedURL = URL(string: url.absoluteString + "?noheaders") ?? url
			}
			return .webURL(url: sanitizedURL)
		}
		return nil
	}

	/// The identifier should be right after the keyword. Try creating an integer and fallback to a string.
	/// Parks, rides, shows, and restaurants use Int32; only orders use String.
	private static func getID<T>(of keyword: PathKeyword, fromURL url: URL) -> T? {
		guard let indexOfKeyword = url.pathComponents.firstIndex(of: keyword.rawValue),
			  url.pathComponents.count > indexOfKeyword + 1 else {
			return nil
		}
		if let id = Int32(url.pathComponents[indexOfKeyword + 1]) {
			return id as? T
		}
		return url.pathComponents[indexOfKeyword + 1] as? T
	}

	private enum PathKeyword: String {
		case park
		case ride
		case show
		case restaurant
		case order
	}
}

extension DeepLinkDestination {
	private enum Path: String {
		case scanPass = "/scan-pass"
		case park = "/park/<id>"
		case parkMap = "/park/<id>/map"
		case parkPasses = "/park/<id>/pass"
		case rideDetail = "/park/<id>/ride/<id>"
		case showDetail = "/park/<id>/show/<id>"
		case restaurantBag = "/park/<id>/restaurant/<id>/bag"
		case restaurantDetail = "/park/<id>/restaurant/<id>"
		case orderDetail = "/park/<id>/restaurant/<id>/order/<id>"

		static let start = "^"
		static let ending = "$"
		static let idString = "<id>"
		static let idPattern = "[-0-9A-Za-z]+"

		func matches(_ string: String) -> Bool {
			let pattern = Path.start + rawValue.replacingOccurrences(of: Path.idString, with: Path.idPattern) + Path.ending
			guard let regex = try? NSRegularExpression(pattern: pattern) else {
				return false
			}
			return regex.firstMatch(in: string, range: NSRange(location: 0, length: string.count)) != nil
		}
	}
}

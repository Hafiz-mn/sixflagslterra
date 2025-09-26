//
//  ParkHomeView+Extensions.swift
//  SixFlags
//
//  Created by Ada Jiang on 7/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SixFlagsKMM
import SwiftUI

extension ParkHomeView {
	enum Segue {
		case events
		case shops
		case shows
		case buyPass

		@ViewBuilder
		var destination: some View {
			switch self {
			case .events:
				EventListView()
			case .shops:
				ShopListView()
			case .shows:
				ShowListView()
			case .buyPass:
				BuyPassView(parkID: nil)
			}
		}
	}

	enum Sheet: Identifiable {
		case shop(ShopID)
		case ride(RideID)
		case show(ShowID)
		case event(URL)
		case addOn(URL)
		case upgradePass(URL)
		case accessibilityLink(URL)
		case calendar(URL)
		case chat(URL)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .shop(let shopID):
				ShopDetailView(shopID: shopID, isModal: true)
			case .ride(let rideID):
				RideDetailView(rideID: rideID, isModal: true)
			case .show(let showID):
				ShowDetailView(showID: showID, isModal: true)
			case .event(let url),
					.addOn(let url),
					.upgradePass(let url),
					.accessibilityLink(let url):
				SafariView(url: url)
			case .calendar(let url):
				SafariView(url: url)
			case .chat(let url):
				SafariView(url: url)
			}
		}

		var id: String {
			switch self {
			case .shop(let shopID):
				return String(shopID)
			case .ride(let rideID):
				return String(rideID)
			case .show(let showID):
				return String(showID)
			case .event(let url),
					.addOn(let url),
					.upgradePass(let url),
					.accessibilityLink(let url):
				return url.absoluteString
			case .calendar(let url):
				return url.absoluteString
			case .chat(let url):
				return url.absoluteString
			}
		}
	}

	enum FullScreenCover: Identifiable {
		case restaurant(RestaurantID)
		case gamingHouse(exitFlowAction: (Bool) -> Void)
		case gamingPass(Int64)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .restaurant(let id):
				RestaurantView(restaurantID: id)
			case .gamingHouse(let exitFlowAction):
				GamingSignupView(exitFlowAction: exitFlowAction)
			case .gamingPass(let id):
				GamingPassDetailView(id: id)
			}
		}

		var id: String {
			switch self {
			case .restaurant(let id):
				return String(id)
			case .gamingHouse:
				return "GamingSignupView"
			case .gamingPass(let id):
				return id.string
			}
		}
	}
}

extension ParkHomeContent {
	enum ContentType {
		case map(component: MapComponent)
		case gamingReservation(component: GamingReservationComponent)
		case ticketPass(component: TicketPassComponent)
		case myPasses(component: MyPassesComponent)
		case myPictures(component: MyPicturesComponent)
		case addOnsRow(component: AddOnsRowComponent)
		case events(component: EventsComponent)
		case shops(component: ShopsComponent)
		case rides(component: RidesComponent)
		case shows(component: ShowsComponent)
		case restaurants(component: RestaurantsComponent)
		case mobileFoodOrder(component: MobileFoodOrderingComponent)
		case sale(component: BlackFridaySalesComponent)
		case explorePark(component: ExploreParkComponent)
		case coaster(component: CoasterComponent)
		case footer(component: FooterComponent)
		case banner(component: PromotionComponent)
		case unknown(component: ParkHomeContent?)
		init(_ content: ParkHomeContent) {
			if let component = content as? MapComponent {
				self = .map(component: component)
			} else if let component = content as? GamingReservationComponent {
				self = .gamingReservation(component: component)
			} else if let component = content as? TicketPassComponent {
				self = .ticketPass(component: component)
			} else if let component = content as? MyPassesComponent {
				self = .myPasses(component: component)
			} else if let component = content as? MyPicturesComponent {
				self = .myPictures(component: component)
			} else if let component = content as? AddOnsRowComponent {
				self = .addOnsRow(component: component)
			} else if let component = content as? EventsComponent {
				self = .events(component: component)
			} else if let component = content as? ShopsComponent {
				self = .shops(component: component)
			} else if let component = content as? RidesComponent {
				self = .rides(component: component)
			} else if let component = content as? ShowsComponent {
				self = .shows(component: component)
			} else if let component = content as? RestaurantsComponent {
				self = .restaurants(component: component)
			} else if let component = content as? MobileFoodOrderingComponent {
				self = .mobileFoodOrder(component: component)
			} else if let component = content as? BlackFridaySalesComponent {
				self = .sale(component: component)
			} else if let component = content as? ExploreParkComponent {
				self = .explorePark(component: component)
			} else if let component = content as? CoasterComponent {
				self = .coaster(component: component)
			} else if let component = content as? FooterComponent {
				self = .footer(component: component)
			} else if let component = content as? PromotionComponent {
				self = .banner(component: component)
			} else {
				LogWarning("Unknown HomeContent.ContentType: \(content)")
				self = .unknown(component: content)
			}
		}
	}
}

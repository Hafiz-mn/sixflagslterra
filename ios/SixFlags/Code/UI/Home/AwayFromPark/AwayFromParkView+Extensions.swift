//
//  AwayFromParkView+Extensions.swift
//  SixFlags
//
//  Created by Ada Jiang on 7/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SixFlagsKMM
import SwiftUI

extension AwayFromParkView {
	enum Segue {
		case selectPark(isBuyPassFlow: Bool = false)
		case myPasses(presentUploadPass: Binding<Bool>, ParkID)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .selectPark(let isBuyPassFlow):
				SelectParkListView(isBuyPassFlow: isBuyPassFlow)
			case .myPasses(let presentUploadPass, let parkID):
				PassesView(showSideMenu: nil, presentUploadPass: presentUploadPass, parkID: parkID)
					.hideNavigationBar()
			}
		}
	}

	enum Sheet: Identifiable {
		case event(URL)
		case addOn(URL)
		case upgradePass(URL)
		case accessibilityLink(URL)
		case miniPark(URL)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .event(let url),
					.addOn(let url),
					.upgradePass(let url),
					.miniPark(let url),
					.accessibilityLink(let url):
				SafariView(url: url)
			}
		}

		var id: String {
			switch self {
			case .event(let url),
					.addOn(let url),
					.upgradePass(let url),
					.miniPark(let url),
					.accessibilityLink(let url):
				return url.absoluteString
			}
		}
	}
}

extension AwayFromParkContent {
	enum ContentType {
		case ticketPass(component: TicketPassComponent)
		case selectPark(component: SelectParkComponent)
		case parksRow(component: ParksRowComponent)
		case addOnsRow(component: AddOnsRowComponent)
		case coaster(component: CoasterComponent)
		case myPasses(component: MyPassesComponent)
		case eventsRow(componenet: EventsComponent)
		case footer(component: FooterComponent)
		case unknown(component: AwayFromParkContent?)

		init(_ content: AwayFromParkContent) {
			if let ticketPass = content as? TicketPassComponent {
				self = .ticketPass(component: ticketPass)
			} else if let selectPark = content as? SelectParkComponent {
				self = .selectPark(component: selectPark)
			} else if let parksRow = content as? ParksRowComponent {
				self = .parksRow(component: parksRow)
			} else if let addOnsRow = content as? AddOnsRowComponent {
				self = .addOnsRow(component: addOnsRow)
			} else if let coaster = content as? CoasterComponent {
				self = .coaster(component: coaster)
			} else if let myPasses = content as? MyPassesComponent {
				self = .myPasses(component: myPasses)
			} else if let footer = content as? FooterComponent {
				self = .footer(component: footer)
			} else if let eventsRow = content as? EventsComponent {
				self = .eventsRow(componenet: eventsRow)
			} else {
				LogWarning("Unknown AwayFromParkContent.ContentType: \(content)")
				self = .unknown(component: content)
			}
		}
	}
}

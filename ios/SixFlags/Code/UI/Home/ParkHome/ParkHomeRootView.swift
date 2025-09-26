//
//  ParkHomeRootView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/27/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import SixFlagsKMM
import SwiftUI

struct ParkHomeRootView: View {
	@EnvironmentObject private var appRouter: AppRouter
	@StateObject private var parkHomeRouter = ParkHomeRouter()
	@State private var segue: Segue?
	@State private var chatView: SafariView?
	@State private var updater = true

	private let parkID: ParkID
	@Binding private var showSideMenu: Bool
	@Binding private var presentUploadPass: Bool

	init(
		parkID: ParkID,
		showSideMenu: Binding<Bool>,
		presentUploadPass: Binding<Bool>
	) {
		self.parkID = parkID
		_showSideMenu = showSideMenu
		_presentUploadPass = presentUploadPass
	}

	var body: some View {
		NavigationView {
			TabView(
				selection: Binding(
					get: { parkHomeRouter.selectedParkTab },
					set: { parkHomeRouter.setTab(to: $0, isUserAction: true) }
				)
			) {
				// For iOS 15, **.hideNavigationBar** needs to be added to each tab within the parent's NavigationView for it to be effective
				ParkHomeView(
					showSideMenu: $showSideMenu,
					presentUploadPass: $presentUploadPass
				)
				.tabItem { Tab.park.tabItem }
				.tag(Tab.park)
				.hideNavigationBar()

				RidesView(
					parkID: parkID,
					showSideMenu: $showSideMenu
				)
				.tabItem { Tab.rides.tabItem }
				.tag(Tab.rides)
				.hideNavigationBar()

				PassesView(
					showSideMenu: $showSideMenu,
					presentUploadPass: $presentUploadPass,
					parkID: parkID,
					scrollToTopPublisher: parkHomeRouter.userDidReselectTab
				)

				.tabItem { Tab.passes.tabItem }
				.tag(Tab.passes)
				.hideNavigationBar()

				AttractionMapView()
					.tabItem { Tab.map.tabItem }
					.tag(Tab.map)
					.hideNavigationBar()

				DiningView(
					parkID: parkID,
					showSideMenu: $showSideMenu
				)
				.tabItem { Tab.dining.tabItem }
				.tag(Tab.dining)
				.hideNavigationBar()
			}
			.environmentObject(parkHomeRouter)
			.segue(to: $segue) { $0.destination }
			.sheet(item: $chatView) { $0 }
			.onReceive(parkHomeRouter.presentChatPublisher) { url in
				chatView = SafariView(url: url)
			}
			.onReceive(appRouter.presentSelectParksPublisher) {
				segue = .selectPark(isBuyPassFlow: $0)
			}
			// updater refreshes ParkHomeRootView to dismiss all the existing child views (segues and modals) to prevent them from blocking the deep link destination view
			.id(updater)
			.onReceive(
				appRouter.$deepLinkDestination
			) { destination in
				guard destination.parkID == parkID else {
					return
				}
				updater.toggle()

				if let destinationTab = destination.tab {
					parkHomeRouter.setTab(to: destinationTab)
					if destination.isParkHomeRoot {
						appRouter.resetDeepLink()
					}
				}
			}
		}
	}
}

extension ParkHomeRootView {
	private enum Segue {
		case selectPark(isBuyPassFlow: Bool)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .selectPark(let isBuyPassFlow):
				SelectParkListView(isBuyPassFlow: isBuyPassFlow)
			}
		}
	}
}

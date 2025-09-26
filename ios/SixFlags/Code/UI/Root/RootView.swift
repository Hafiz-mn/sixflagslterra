//
//  RootView.swift
//  SixFlags
//
//  Created by Robert Deans on 2/3/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let sideMenuWidth = UIScreen.main.bounds.width * 0.9
	static let hamburgerTransition = AnyTransition.asymmetric(insertion: .move(edge: .trailing), removal: .opacity)
	static let hamburgerAnimation = Animation.interpolatingSpring(stiffness: 100, damping: 15)
	static let navigationAnimationDelay = DispatchTimeInterval.milliseconds(500)
}

struct RootView: View {
	@ObservedObject private var viewModel = RootViewModel()
	@ObservedObject private var appRouter: AppRouter
	@State private var showSideMenu = false
	@State private var homeViewHasLaunched = false
	@State private var safariView: SafariView?
	@State private var presentUploadPass = false

	init(appRouter: AppRouter) {
		self.appRouter = appRouter
	}

	var body: some View {
		// RootView needs to be wrapped in a NavigationView to prevent flash when opening and closing the side menu
		NavigationView {
			ZStack(alignment: .leading) {
				if showSideMenu {
					sideMenuView
				}

				Group {
					switch viewModel.rootDestination {
					case .splash:
						LaunchScreenView()
					case .onboarding:
						OnboardingView()
					case .awayFromPark:
						AwayFromParkView(
							showSideMenu: $showSideMenu,
							presentUploadPass: $presentUploadPass
						)
						.transition(Layout.hamburgerTransition)
						.onAppear {
							if !homeViewHasLaunched {
								homeViewHasLaunched = true
							}
						}
					case .parkHome(let parkID):
						ParkHomeRootView(
							parkID: parkID,
							showSideMenu: $showSideMenu,
							presentUploadPass: $presentUploadPass
						)
						.id(viewModel.parkHomeRootViewUpdater)
						.transition(Layout.hamburgerTransition)
						.onAppear {
							if !homeViewHasLaunched {
								homeViewHasLaunched = true
							}
						}
					case .none:
						Asset.Colors.navyBlue.color
					case .unknown:
						Asset.Colors.navyBlue.color
					}
				}
				.allowsHitTesting(!showSideMenu)
				.overlay(dismissableOverlay)
				.offset(x: showSideMenu ? Layout.sideMenuWidth : 0)
			}
			.background(
				Asset.Colors.navyBlue.color
					.edgesIgnoringSafeArea(.all)
			)
			.gesture(
				showSideMenu
				? DragGesture()
					.onEnded { value in
						if value.translation.width < 0 {
							showSideMenu = false
						}
					}
				: nil
			)
			.animation(Layout.hamburgerAnimation, value: showSideMenu)
			.animation(homeViewHasLaunched ? .easeInOut : .none, value: viewModel.rootDestination)
			.animation(.easeOut, value: viewModel.parkHomeRootViewUpdater)
			.environmentObject(appRouter)
			.onReceive(appRouter.$deepLinkDestination) {
				navigateToDeepLink(destination: $0)
			}
			.sheet(item: $safariView) { $0 }
			.fullScreenCover(isPresented: $presentUploadPass) {
				UploadPassView()
			}
			.hideNavigationBar()
		}
	}

	private var sideMenuView: some View {
		SideMenuView(
			items: viewModel.drawerItems,
			privacyPolicyURL: viewModel.privacyPolicyURL,
			termsOfUseURL: viewModel.termsOfUseURL,
			feedbackURL: viewModel.feedbackURL,
			showAwayFromParkAction: {
				viewModel.showAwayFromPark()
				showSideMenu = false
			},
			selectParkAction: {
				viewModel.selectPark(parkID: $0)
				showSideMenu = false
			},
			seeAllParksAction: {
				showSideMenu = false
				DispatchQueue.main.asyncAfter(deadline: .now() + Layout.navigationAnimationDelay) {
					viewModel.trackGoToParksList()
					appRouter.presentSelectPark(isBuyPassFlow: false)
				}
			},
			buyPassesAction: {
				showSideMenu = false
				DispatchQueue.main.asyncAfter(deadline: .now() + Layout.navigationAnimationDelay) {
					viewModel.trackBuyPassesIntent()
					appRouter.presentSelectPark(isBuyPassFlow: true)
				}
			}
		)
		.frame(width: Layout.sideMenuWidth)
	}

	@ViewBuilder
	private var dismissableOverlay: some View {
		if showSideMenu {
			Color.clear
				.contentShape(Rectangle())
				.ignoresSafeArea()
				.onTapGesture {
					showSideMenu = false
				}
		}
	}

	private func navigateToDeepLink(destination: DeepLinkDestination) {
		switch destination {
		case .webURL(let URL):
			safariView = SafariView(url: URL)
			appRouter.resetDeepLink()
		case .scanPass:
			presentUploadPass = true
			appRouter.resetDeepLink()
		case .none:
			break
		case .park(let parkID),
				.parkMap(let parkID),
				.parkPasses(let parkID),
				.rideDetail(let parkID, _),
				.showDetail(let parkID, _),
				.restaurantBag(let parkID, _),
				.restaurantDetail(let parkID, _),
				.orderDetail(let parkID, _, _):

			switch viewModel.rootDestination {
			case .parkHome(let rootParkID):
				if rootParkID != parkID {
					viewModel.selectPark(parkID: parkID)
				}
			case .splash, .onboarding, .awayFromPark, .none, .unknown:
				viewModel.selectPark(parkID: parkID)
			}
		}
	}
}

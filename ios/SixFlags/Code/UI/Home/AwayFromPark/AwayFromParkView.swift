//
//  AwayFromParkView.swift
//  SixFlags
//
//  Created by Robert Deans on 2/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let headerCaptionPadding = Constants.UI.Padding.small
	static let headerColor = Asset.Colors.white.color
}

struct AwayFromParkView: View {
	@EnvironmentObject private var appRouter: AppRouter

	@StateObject private var viewModel = ViewModel()
	@State private var segue: Segue?
	@State private var sheet: Sheet?
	@State private var parkHome: ParkID?

	@Binding private var showSideMenu: Bool
	@Binding private var presentUploadPass: Bool

	init(
		showSideMenu: Binding<Bool>,
		presentUploadPass: Binding<Bool>
	) {
		_showSideMenu = showSideMenu
		_presentUploadPass = presentUploadPass
	}

	var body: some View {
		NavigationView {
			AnimatedNavigationHeader(
				headerColor: Layout.headerColor,
				compactHeader: navigationBarView,
				content: { _, _ in
					Group {
						heroHeaderView
						contentView
					}
				},
				errorView: errorView()
			)
			.segue(to: $segue) { $0.destination }
			.sheet(item: $sheet) { $0.destination }
			.onReceive(appRouter.presentSelectParksPublisher) {
				segue = .selectPark(isBuyPassFlow: $0)
			}
		}
		.onReceive(
			NotificationCenter.default.publisher(for: UIApplication.didBecomeActiveNotification)
		) { _ in
			viewModel.refreshLocationPermissions()
		}
	}

	private func navigationBarView(hasScrolled: Bool) -> some View {
		NavigationBarView(
			titleView: {
				Text(Localizable.AwayFromPark.Header.title)
					.textStyle(.buttonXLarge)
					.foregroundColor(hasScrolled ? Asset.Colors.navyBlue.color : .clear)
			},
			leadingView: {
				NavigationMenuButton {
					showSideMenu.toggle()
				}
			},
			backgroundColor: Layout.headerColor,
			displayShadow: hasScrolled
		)
		.animation(.easeInOut, value: hasScrolled)
	}

	private var heroHeaderView: some View {
		HeroHeaderView(
			title: Localizable.AwayFromPark.Header.title,
			caption: Localizable.Home.Header.caption,
			foregroundColor: Asset.Colors.navyBlue.color,
			backgroundColor: Layout.headerColor,
			contentView: {
				if false {
					UploadPassButton {
						presentUploadPass = false
					}
				}
			}
		)
	}

	private var contentView: some View {
		ZStack {
			// add clear color behind content so that when content is not available(e.g. error, loading), rounded corners will show
			Color.clear
				.padding(.bottom, Constants.UI.Padding.extraLarge)
				.homeComponentModifier(isStartBlock: true)

			LazyVStack(spacing: .zero) {
				if viewModel.showEnableLocation {
					locationHeader
						.transition(.opacity)
				}
				ForEach(viewModel.contentItems, id: \.id) { item in
					componentView(for: item)
				}
			}
			.animation(.easeInOut, value: viewModel.showEnableLocation)
		}
	}

	@ViewBuilder
	private func componentView(for content: AwayFromParkContent) -> some View {
		switch AwayFromParkContent.ContentType(content) {
		case .ticketPass(let ticketPass):
			BuyTicketsComponentView(ticketPass: ticketPass) {
				viewModel.trackBuyPassesIntent()
				segue = .selectPark(isBuyPassFlow: true)
			}
		case .selectPark(let selectPark):
			SelectParkComponentView(selectPark: selectPark) {
				viewModel.trackGoToParksList()
				segue = .selectPark()
			}
		case .parksRow(let parksRow):
			ParksRowComponentView(
				parksRow: parksRow,
				seeAllAction: {
					viewModel.trackGoToParksList()
					segue = .selectPark()
				},
				exploreParkAction: { parkID in
					if parkID == viewModel.safariAdventureParkID {
						if let url = URL(string: viewModel.safariAdventureParkUrl) {
							sheet = .miniPark(url)
						}
					} else {
						viewModel.explorePark(parkID: parkID)
					}
				},
				reloadAction: {
					viewModel.reloadContent(componentId: parksRow.id)
				}
			)
		case .myPasses(let myPasses):
			MyPassesComponentView(
				passes: myPasses,
				viewPassesAction: {
					viewModel.trackGoToPasses(withPassCount: myPasses.passCount)
					segue = .myPasses(presentUploadPass: $presentUploadPass, parkHome ?? 1)
				},
				upgradePassesAction: { url in
					sheet = .upgradePass(url)
				},
				buyAnotherPassAction: {
					segue = .selectPark(isBuyPassFlow: true)
				}
			)
		case .addOnsRow(let addOnsRow):
			AddOnsRowComponentView(
				addOnsRow: addOnsRow,
				reloadAction: {
					viewModel.reloadContent(componentId: addOnsRow.id)
				},
				viewAddOnAction: {
					if let url = URL(string: $0) {
						sheet = .addOn(url)
					}
				}
			)
		case .coaster:
			CoasterComponentView()
		case .eventsRow(let eventsRow):
			EventsComponentView(
				events: eventsRow,
				viewEventAction: { event in
					if !event.isGamingHouse, let url = URL(string: event.url ?? "") {
						sheet = .event(url)
					}
				},
				seeAllAction: nil,
				reloadAction: {
					viewModel.reloadContent(componentId: eventsRow.id)
				}
			)
		case .footer(let component):
			if let links = viewModel.accessibilityLinks {
				FooterComponentView(
					component: component,
					accessibilityLinks: links,
					openLinkAction: { url in
						sheet = .accessibilityLink(url)
					}
				)
			}
		case .unknown:
			EmptyView()
		}
	}

	private var locationHeader: some View {
		ToastHeader(
			leadingView: {
				Asset.Images.Common.mapPinFilled.image
			},
			trailingButton: {
				Button(
					action: viewModel.dismissLocationBanner,
					label: { Image(Asset.Images.Common.close.name) }
				)
			},
			textContentView: {
				Group {
					Text(Localizable.AwayFromPark.LocationServiceHeader.partOne)
						.foregroundColor(Asset.Colors.darkBlue.color)
					+ Text(Localizable.AwayFromPark.LocationServiceHeader.partTwo)
						.foregroundColor(Asset.Colors.navyBlue.color)
				}
				.onTapGesture {
					viewModel.trackSettingsRedirect()
					UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
				}
			}
		)
		.homeComponentModifier(isStartBlock: true, isEndBlock: true)
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = viewModel.errorMessage {
			return FullScreenErrorView(caption: error) {
				viewModel.refreshContent()
			}
		} else {
			return nil
		}
	}
}

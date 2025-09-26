//
//  ParkHomeView.swift
//  SixFlags
//
//  Created by Robert Deans on 2/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let circleSize = CGSize(width: 8, height: 8)
	static let openStatusPadding = EdgeInsets(top: 3, leading: 8, bottom: 3, trailing: 8)
	static let calendarButtonSpacing = CGFloat(3)
	static let calendarIconSize = CGSize(width: 18, height: 18)
	static let overlayOpacity: CGFloat = 0.4
	static let topSpaceForMyPic: CGFloat = 20
	
}

struct ParkHomeView: View {
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter
	@EnvironmentObject private var appRouter: AppRouter

	@StateObject private var viewModel = ViewModel()

	@State var segue: Segue?
	@State private var sheet: Sheet?
	@State private var fullScreenCover: FullScreenCover?
	@State var showAlert: DialogStateType? = DialogStateType.none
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
				scrollToTopPublisher: parkHomeRouter.userDidReselectTab,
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
			.fullScreenCover(item: $fullScreenCover) { $0.destination }
			.sheet(isPresented: displaySpeedySheetBinding) {
				speedyPassSelectView
					.onDisappear {
						viewModel.dismissSpeedySheet()
					}
			}
			.overlay {
				Color.black
					.ignoresSafeArea()
					.opacity(displaySpeedySheetBinding.wrappedValue ? Layout.overlayOpacity : 0)
			}
			.onReceive(viewModel.$shouldNavigateToWayFinding.filter { $0 }) { _ in
				parkHomeRouter.setTab(to: .map)
			}
			.onAppear {
				viewModel.refreshParkHours()
			}
			.onReceive(
				appRouter.$deepLinkDestination
					.delay(for: Constants.UI.deepLinkPublisherDelay, scheduler: RunLoop.main)
			) { destination in
				guard
					destination.parkID == viewModel.parkID,
					parkHomeRouter.selectedParkTab == .park,
					fullScreenCover == nil
				else {
					return
				}
				if case let .showDetail(_, showID) = destination {
					sheet = .show(showID)
					appRouter.resetDeepLink()
				}
			}
		}
	}

	private var heroHeaderView: some View {
		HeroHeaderView(
			title: viewModel.parkName,
			caption: Localizable.Home.Header.caption,
			contentView: {
				HStack(spacing: Constants.UI.Padding.small) {
					Label(
						title: {
							Text(viewModel.parkIsOpen ? Localizable.ParkCard.parkOpen : Localizable.ParkCard.parkClosed)
								.textStyle(.smallBodySemiBold)
						},
						icon: {
							Circle()
								.frame(size: Layout.circleSize)
						}
					)
					.foregroundColor(viewModel.parkIsOpen ? Asset.Colors.darkGreen.color : Asset.Colors.tertiaryRed.color)
					.padding(Layout.openStatusPadding)
					.background(viewModel.parkIsOpen ? Asset.Colors.Pastel.green.color : Asset.Colors.Pastel.orange.color)
					.cornerRadius(Constants.UI.Padding.small)

					if !viewModel.parkHours.isEmpty {
						Text(viewModel.parkHours)
							.textStyle(.smallBodySemiBold)
							.foregroundColor(Asset.Colors.tertiaryLight.color)
					}
					Spacer()

					if let parkHoursURL = viewModel.parkHoursURL {
						Button(
							action: {
								sheet = .calendar(parkHoursURL)
							},
							label: {
								HStack(spacing: Layout.calendarButtonSpacing) {
									Asset.Images.Home.calendar.image
										.resizable()
										.frame(size: Layout.calendarIconSize)
									Text(Localizable.Action.calendar)
								}
							}
						)
						.buttonStyle(PrimaryButtonStyle(backgroundColor: Asset.Colors.white.color, foregroundColor: Asset.Colors.navyBlue.color, size: .small, shouldExpand: false))
						.accessibilityIdentifier(UiTags.Home().CALENDAR_CTA)
					}
				}

				if viewModel.showUploadPassCTA {
					UploadPassButton {
						presentUploadPass = true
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
				ForEach(viewModel.contentItems, id: \.id) { item in
					componentView(for: item)
				}
			}
		}
	}

	private func navigationBarView(hasScrolled: Bool) -> some View {
		NavigationBarView(
			titleView: {
				NavigationTwoLineTitleView(
					title: viewModel.parkName,
					subtitle: viewModel.parkIsOpen ? Localizable.ParkCard.parkOpen : Localizable.ParkCard.parkClosed
				)
				.foregroundColor(hasScrolled ? Asset.Colors.white.color : .clear)
				.animation(.easeInOut, value: hasScrolled)
			},
			leadingView: {
				NavigationMenuButton {
					showSideMenu.toggle()
				}
			},
			trailingView: {
				if let chatURL = viewModel.chatURL {
					NavigationChatButton {
						parkHomeRouter.presentChat(url: chatURL)
					}
				}
			}
		)
	}

	private var speedyPassSelectView: some View {
		PassSelectView(
			inProgress: false,
			passItems: viewModel.listFolios.map(PassModel.init(speedyPass:)),
			buySpeedyPassAction: { _ in
				if let urlString = viewModel.speedyDailyStoreURL, let url = URL(string: urlString) {
					sheet = .addOn(url)
				}
			},
			copyPassAction: { folioID in
				viewModel.openSpeedyDialog(mediaNumber: folioID, action: {
					UIPasteboard.general.string = folioID
					if let urlString = viewModel.speedySeasonStoreURL, let url = URL(string: urlString) {
						sheet = .addOn(url)
					}
				})
			},
			uploadPassAction: {
				viewModel.dismissSpeedySheet()
				fullScreenCover = nil
				UIApplication.shared.dismissRoot() {
					presentUploadPass = true
				}
			},
			hasSpeedyLogoAccess: viewModel.hasSpeedyLogoAccess,
			showAlert: alertBinding.or(DialogStateType.none)
		)
		.modifier(PresentationDetentsModifierDefaultHeight())
	}

	@ViewBuilder
	private func componentView(for content: ParkHomeContent) -> some View {
		switch ParkHomeContent.ContentType(content) {
		case .map(let component):
			MapComponentView(map: component) {
				viewModel.trackGoToMap()
				parkHomeRouter.setTab(to: .map)
			}
		case .gamingReservation(let component):
			GamingReservationComponentView(component: component) { id in
				fullScreenCover = .gamingPass(id)
			}
		case .ticketPass(let component):
			BuyTicketsComponentView(
				component: component,
				onTapped: {
					viewModel.trackBuyPassesIntent()
					segue = .buyPass
				}
			)
		case .myPasses(let component):
			MyPassesComponentView(
				passes: component,
				viewPassesAction: {
					viewModel.trackGoToMyPasses(withPassCount: component.passCount)
					parkHomeRouter.setTab(to: .passes)
				},
				upgradePassesAction: { url in
					sheet = .upgradePass(url)
				},
				buyAnotherPassAction: {
					segue = .buyPass
				}
			)
		case .myPictures(let component):
			PomvomMyPicturesView(myPic: component) {
				if let url = URL(string: component.pomVomUrl) {
					sheet = .event(url)
				}
			}
			.padding(.top, -Layout.topSpaceForMyPic)
		case .banner(component: let component):
			if viewModel.showDynamicBanner {
				DynamicBannerComponentView(component: component) {
					if let dynamicUrl = URL(string: component.urlButton) {
						sheet = .addOn(dynamicUrl)
					}
				}
			}
		case .addOnsRow(let component):
			AddOnsRowComponentView(
				addOnsRow: component,
				reloadAction: {
					viewModel.reloadContent(contentID: component.id)
				},
				viewAddOnAction: {
					viewModel.trackBuyAddOnIntent()
					if let url = URL(string: $0) {
						sheet = .addOn(url)
					}
				},
				selectPassAction: {
					viewModel.openSpeedySheet()
				}
			)
		case .events(let component):
			EventsComponentView(
				events: component,
				viewEventAction: { event in
					if event.isGamingHouse {
						fullScreenCover = .gamingHouse(exitFlowAction: exitGamingSignUpFlow)
					} else if let url = URL(string: event.url ?? "") {
						viewModel.trackSelectEvent(event)
						sheet = .event(url)
					}
				},
				seeAllAction: {
					segue = .events
				},
				reloadAction: {
					viewModel.reloadContent(contentID: component.id)
				}
			)
		case .shops(let component):
			ShopsComponentView(
				shops: component,
				viewShopAction: {
					sheet = .shop($0)
				},
				directionsAction: viewModel.initiateWayFinding,
				seeAllAction: {
					segue = .shops
				},
				reloadAction: {
					viewModel.reloadContent(contentID: component.id)
				}
			)
		case .rides(let component):
			RidesComponentView(
				component: component,
				viewRideAction: {
					sheet = .ride($0)
				},
				directionsAction: viewModel.initiateWayFinding,
				reloadAction: {
					viewModel.reloadContent(contentID: component.id)
				}
			)
		case .shows(let component):
			ShowsComponentView(
				shows: component,
				viewShowAction: {
					sheet = .show($0)
				},
				seeAllAction: {
					segue = .shows
				},
				reloadAction: {
					viewModel.reloadContent(contentID: component.id)
				}
			)
		case .restaurants(let component):
			RestaurantListComponentView(
				component: component,
				viewRestaurantTapped: {
					fullScreenCover = .restaurant($0)
				},
				reloadAction: {
					viewModel.reloadContent(contentID: component.id)
				}
			)
		case .mobileFoodOrder(component: let component):
			if viewModel.showMobileFoodOrderingBanner {
				MobileFoodOrderComponentView(component: component) {
					parkHomeRouter.setTab(to: .dining)
					viewModel.selectMobileFoodOrderingFilter()
				}
			}
		case .sale(component: let component):
			if viewModel.showSalesBanner {
				SaleBannerComponentView(component: component) {
					if let saleUrl = viewModel.parkBlackFridayUrl {
						sheet = .addOn(saleUrl)
					}
				}
			}

		case .explorePark(let component):
			ExploreParkComponentView(
				component: component,
				onThrillTapped: {
					parkHomeRouter.setTab(to: .rides)
					viewModel.selectRideType(rideType: .thrill)
				},
				onFamilyTapped: {
					parkHomeRouter.setTab(to: .rides)
					viewModel.selectRideType(rideType: .family)
				},
				onEventsTapped: { segue = .events },
				onMoreFunTapped: { segue = .shows }
			)
		case .coaster:
			CoasterComponentView()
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

	private func exitGamingSignUpFlow(andRestart shouldRestart: Bool) {
		fullScreenCover = nil
		UIApplication.shared.dismissRoot() {
			if shouldRestart {
				fullScreenCover = .gamingHouse(exitFlowAction: exitGamingSignUpFlow)
			}
		}
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = viewModel.errorMessage {
			return FullScreenErrorView(caption: error)
		} else {
			return nil
		}
	}
}

extension ParkHomeView {
	private var displaySpeedySheetBinding: Binding<Bool> {
		Binding(
			get: { self.viewModel.displaySpeedySheet },
			set: { _ in }
		)
	}

	fileprivate var alertBinding: Binding<DialogStateType> {
		Binding(
			get: { self.viewModel.dialogState },
			set: { _ in }
		)
	}
}

extension Binding {
	func or(_ value: Value) -> Binding<Value?> {
		Binding<Value?>(
			get: { self.wrappedValue },
			set: { self.wrappedValue = $0 ?? value }
		)
	}
}

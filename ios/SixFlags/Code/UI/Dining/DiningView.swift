//
//  DiningView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI
import Foundation

struct WebLink: Identifiable, Equatable {
	let id = Foundation.UUID()
	let url: String

	// Optional: Equatable conformance (actually auto-synthesized)
	static func == (lhs: WebLink, rhs: WebLink) -> Bool {
		lhs.url == rhs.url
	}
}


private enum Layout {
	static let navButtonSpacing = CGFloat(11)
	static let ordersBannerHeight = CGFloat(92)
	static let ordersBannerIconSize = CGSize(width: 44, height: 44)
	static let ordersBannerIconEndFraction = CGFloat(0.75)
}

struct DiningView: View {
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter
	@EnvironmentObject private var appRouter: AppRouter

	@StateObject private var viewModel = ViewModel()
	@State private var fullScreenCover: FullScreenCover?
	@State private var pendingOrderIndex: Int = .zero
	@State private var showRefreshPill = true
	@State private var benefitWebView: SafariView?
	private let parkID: ParkID
	@Binding private var showSideMenu: Bool
	@State private var selectedRestaurant: WebLink?
	init(parkID: ParkID, showSideMenu: Binding<Bool>) {
		self.parkID = parkID
		_showSideMenu = showSideMenu
	}

	var body: some View {
		ZStack(alignment: .top) {
			AnimatedNavigationHeader(
				scrollToTopPublisher: parkHomeRouter.userDidReselectTab,
				isRefreshing: viewModel.isRefreshing,
				compactHeader: navigationBarView,
				content: contentView,
				errorView: errorView()
			)

			pullToRefreshPill
			searchOverlayView
		}
		.animation(.easeInOut(duration: Constants.UI.AnimationDuration.default), value: viewModel.isSearching)
		.animation(.easeInOut, value: showRefreshPill)
		.sheet(item: $benefitWebView) { $0 }
		.fullScreenCover(item: $fullScreenCover) { $0.destination }
		.onReceive(viewModel.$shouldNavigateToWayFinding.filter { $0 }) { _ in
			viewModel.resetNavigationState()
			parkHomeRouter.setTab(to: .map)
		}
		.onAppear {
			if !viewModel.inProgress {
				viewModel.refresh()
			}
		}
		.fullScreenCover(item: $selectedRestaurant) { link in
			PrimaryWebView(url: link.url)
		}
		.onReceive(
			appRouter.$deepLinkDestination
				.combineLatest(viewModel.finishedLoading)
		) { destination, finishedLoading in
			// Because RestaurantView and DiningView are coupled due to food ordering API, we need to make sure DiningView has finished loading before showing the modals to prevent crash
			// nil check makes sure it is a fresh instance of DiningView after ParkHomeRootView is refreshed
			guard
				destination.parkID == self.parkID,
				parkHomeRouter.selectedParkTab == .dining,
				fullScreenCover == nil,
				finishedLoading
			else {
				return
			}
			switch destination {
			case .restaurantDetail(_, let restaurantID),
					.restaurantBag(_, let restaurantID):
				if viewModel.errorMessage == nil {
					fullScreenCover = .restaurant(restaurantID)
				}
				appRouter.resetDeepLink()
			case .orderDetail(_, _, let orderID):
				if viewModel.errorMessage == nil {
					fullScreenCover = .orderDetail(orderID)
				}
				appRouter.resetDeepLink()
			default:
				break
			}
		}
	}

	private func navigationBarView(hasScrolled: Bool) -> some View {
		NavigationBarView(
			titleView: {
				if !viewModel.isRefreshing {
					NavigationTwoLineTitleView(
						title: Localizable.BottomNavigation.Dining.label,
						titleID: UiTags.Dining().NAV_TITLE,
						subtitle: viewModel.parkName,
						subtitleID: UiTags.Dining().NAV_SUBTITLE
					)
					.foregroundColor(hasScrolled ? Asset.Colors.white.color : .clear)
					.animation(.easeInOut, value: hasScrolled)
				} else {
					Spacer()
				}
			},
			leadingView: {
				HStack(spacing: Layout.navButtonSpacing) {
					NavigationMenuButton {
						showSideMenu.toggle()
					}
					// if both trailing buttons are showing, need to add additional padding to center titleView
					if viewModel.showOrdersCTA {
						Spacer()
							.frame(size: Constants.UI.NavigationBar.buttonSize)
					}
				}
			},
			trailingView: {
				HStack(spacing: Layout.navButtonSpacing) {
					if viewModel.showOrdersCTA {
						NavigationBarButton(image: Asset.Images.Home.Button.orderHistory.image) {
							fullScreenCover = .ordersList
						}
						.accessibilityIdentifier(UiTags.Navigation().PAST_ORDERS)
					} else {
						Spacer()
							.frame(size: Constants.UI.NavigationBar.buttonSize)
					}
				}
			}
		)
	}

	private var heroHeaderView: some View {
		HeroHeaderView(
			title: Localizable.BottomNavigation.Dining.label,
			caption: viewModel.parkName
		)
	}

	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(spacing: .zero) {
			heroHeaderView

			VStack(spacing: Constants.UI.Padding.extraLarge) {
				if viewModel.inProgress {
					loadingView
				} else if viewModel.errorMessage == nil {
					orderStatusBanners
					searchPlaceholder
					filterView
					restaurantCountLabel
					restaurantList
				}
				// add clear color so that when content is not available(e.g. error, loading), rounded corners will show
				Color.clear
			}
			.padding(.bottom, Constants.UI.Padding.extraLarge)
			.homeComponentModifier(isStartBlock: true)
		}
		.background(Constants.UI.NavigationBar.backgroundColor)
		.onChange(of: didPull) { didPull in
			if didPull {
				showRefreshPill = false
			} else {
				viewModel.refresh()
			}
		}
	}

	private var loadingView: some View {
		LoadingListView(itemCount: Constants.UI.LoadingItemCount.small, contentType: .card(size: .large))
	}

	@ViewBuilder
	private var orderStatusBanners: some View {
		if viewModel.showOrdersCTA && !viewModel.pendingFoodOrders.isEmpty {
			VStack(alignment: .center, spacing: Constants.UI.Padding.small) {
				TabView(selection: $pendingOrderIndex) {
					ForEach(
						Array(viewModel.pendingFoodOrders.enumerated()),
						id: \.element
					) { index, order in
						Button(
							action: {
								fullScreenCover = .orderDetail(order.orderId)
							},
							label: {
								orderStatusBanner(order: order)
							}
						)
						.tag(index)
						.accessibilityElement(children: .ignore)
						.accessibilityIdentifier(UiTags.Orders().ORDER_STATUS_TOAST)
					}
				}
				.tabViewStyle(.page(indexDisplayMode: .never))
				.frame(height: Layout.ordersBannerHeight)

				if viewModel.pendingFoodOrders.count > 1 {
					PageIndexView(
						numberOfPages: viewModel.pendingFoodOrders.count,
						currentIndex: pendingOrderIndex,
						fillColor: Asset.Colors.darkGreen.color,
						strokeColor: Asset.Colors.darkGreen.color.opacity(0.4)
					)
				}
			}
			.padding(.bottom, -Constants.UI.Padding.extraLarge)
		}
	}

	private func orderStatusBanner(order: PendingFoodOrderUiModel) -> some View {
		ToastHeader(
			leadingView: {
				ZStack {
					(order.inProgress ? Asset.Images.Home.Tab.dining.image : Asset.Images.Common.check.image)
						.resizable()
						.frame(size: Constants.UI.buttonIconSize)
						.foregroundColor(Asset.Colors.darkGreen.color)
					SpinningLoaderView(
						color: Asset.Colors.green.color,
						isClearBackground: true,
						endFraction: order.inProgress ? Layout.ordersBannerIconEndFraction : 1,
						size: Layout.ordersBannerIconSize
					)
				}
			},
			backgroundColor: Asset.Colors.Pastel.green.color,
			textContentView: {
				VStack(alignment: .leading, spacing: .zero) {
					Text(order.titleText)
						.textStyle(.buttonXLarge)
					Text(order.captionText)
						.textStyle(.buttonSmall)
						.multilineTextAlignment(.leading)
				}
				.foregroundColor(Asset.Colors.darkGreen.color)
				.frame(maxHeight: .infinity, alignment: .center)
			}
		)
	}

	private var filterView: some View {
		VStack(spacing: .zero) {
			FilterScrollView(
				filterItems: viewModel.cuisineFilters,
				shouldDimUnselected: viewModel.cuisineFilters.contains { $0.isSelected },
				onFilterTapped: { viewModel.filterByCuisine(cuisine: $0.cuisine) }
			)
			ForEach(viewModel.optionFilters, id: \.type) { optionFilter in
				VStack(spacing: .zero) {
					Toggle(
						isOn: .init(
							get: { optionFilter.isEnabled },
							set: { _ in viewModel.toggleOptionFilter(filter: optionFilter) }
						),
						label: {
							HStack(spacing: Constants.UI.Padding.small) {
								optionFilter.image?
									.resizable()
									.frame(size: Constants.UI.buttonIconSize)
								Text(optionFilter.labelText)
									.textStyle(.bodySemiBold)
									.foregroundColor(Asset.Colors.navyBlue.color)
							}
						}
					)
					.toggleStyle(SwitchToggleStyle(tint: Asset.Colors.darkBlue.color))
					.padding(.vertical, Constants.UI.Padding.default)

					Separator()
				}
				.padding(.horizontal, Constants.UI.Padding.default)
			}
		}
		.transition(.move(edge: .top).combined(with: .opacity))
	}

	private var restaurantCountLabel: some View {
		Text(viewModel.restaurantsCountLabel)
			.textStyle(.header5)
			.foregroundColor(Asset.Colors.black.color)
			.accessibilityIdentifier(UiTags.Dining().RESTAURANT_COUNT)
			.frame(maxWidth: .infinity, alignment: .leading)
			.padding(.horizontal, Constants.UI.Padding.default)
	}

	private var restaurantList: some View {
		LazyVStack(spacing: Constants.UI.Padding.default) {
			ForEach(viewModel.restaurants, id: \.self) { restaurant in
				DiningItemView(
					restaurant: restaurant,
					viewMenuAction: {
						if restaurant.hasMobileFoodOrdering {
							self.selectedRestaurant = WebLink(url: "https://sixflags.tunagroup.co/mfo/\(restaurant.restaurantId)/web-view\(!viewModel.userIsCloseToLocation ? "?view_menu=1" : "")")
						} else {
							viewModel.trackSelectRestaurant(withID: restaurant.restaurantId)
							fullScreenCover = .restaurant(restaurant.restaurantId)
						}
					},
					directionAction: {
						viewModel.initiateWayFinding(to: $0)
					}
				)
			}
		}
		.padding(.horizontal, Constants.UI.Padding.default)
		.animation(nil, value: viewModel.isSearching)
	}

	private var searchPlaceholder: some View {
		SearchPlaceholder(placeholder: Localizable.Restaurants.Search.placeholder) {
			viewModel.toggleSearch(shouldClearSearchText: false)
		}
		.padding(.top, Constants.UI.Padding.extraLarge)
	}

	@ViewBuilder
	private var searchOverlayView: some View {
		if viewModel.isSearching {
			SearchOverlayView(
				searchPlaceholder: Localizable.Restaurants.Search.placeholder,
				searchCaptionText: viewModel.searchCaptionText,
				cancelAction: {
					viewModel.toggleSearch(shouldClearSearchText: true)
				},
				onTextChanged: viewModel.updateSearchQuery,
				resultList: {
					restaurantList
				}
			)
		}
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = viewModel.errorMessage {
			return FullScreenErrorView(caption: error, tryAgainAction: viewModel.retry)
		} else {
			return nil
		}
	}

	@ViewBuilder
	private var pullToRefreshPill: some View {
		if showRefreshPill {
			PullToRefreshPill()
				.onAppear {
					DispatchQueue.main.asyncAfter(deadline: .now() + Constants.UI.refreshPillDuration) {
						showRefreshPill = false
					}
				}
		}
	}
}

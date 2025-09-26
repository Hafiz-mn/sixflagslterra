//
//  RidesView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct RidesView: View {
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter
	@EnvironmentObject private var appRouter: AppRouter

	private let parkID: ParkID
	@Binding private var showSideMenu: Bool
	@StateObject private var viewModel = ViewModel()

	@State private var rideDetailsView: RideDetailView?
	@State private var chatSheet: SafariView?
	@State private var showRefreshPill = true

	init(parkID: ParkID, showSideMenu: Binding<Bool>) {
		self.parkID = parkID
		_showSideMenu = showSideMenu
	}

	var body: some View {
		NavigationView {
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
			.segue(to: $rideDetailsView) { $0 }
			.sheet(item: $chatSheet) { $0 }
			.onAppear {
				if !viewModel.inProgress {
					viewModel.refresh()
				}
			}
			.onReceive(
				appRouter.$deepLinkDestination
					.delay(for: Constants.UI.deepLinkPublisherDelay, scheduler: RunLoop.main)
			) { destination in
				guard
					destination.parkID == self.parkID,
					parkHomeRouter.selectedParkTab == .rides,
					rideDetailsView == nil
				else {
					return
				}
				if case let .rideDetail(_, rideID) = destination {
					rideDetailsView = RideDetailView(rideID: rideID)
					appRouter.resetDeepLink()
				}
			}
		}
	}

	private func navigationBarView(hasScrolled: Bool) -> some View {
		NavigationBarView(
			titleView: {
				if !viewModel.isRefreshing {
					NavigationTwoLineTitleView(
						title: Localizable.BottomNavigation.Rides.label,
						subtitle: viewModel.parkName,
						subtitleID: UiTags.Common().HEADER_SUBTITLE
					)
					.foregroundColor(hasScrolled ? Asset.Colors.white.color : .clear)
					.animation(.easeInOut, value: hasScrolled)
				} else {
					Spacer()
				}
			},
			leadingView: {
				NavigationMenuButton {
					showSideMenu.toggle()
				}
			}
		)
	}

	private var heroHeaderView: some View {
		HeroHeaderView(
			title: Localizable.BottomNavigation.Rides.label,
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
					searchPlaceholder
					filterView
					ridesList
				}
				// add clear color so that when content is not available(e.g. error, loading), rounded corners will show
				Color.clear
			}
			.padding(.vertical, Constants.UI.Padding.extraLarge)
			.homeComponentModifier(isStartBlock: true)
		}
		.onChange(of: didPull) { didPull in
			if didPull {
				showRefreshPill = false
			} else {
				viewModel.refresh()
			}
		}
	}

	private var searchPlaceholder: some View {
		SearchPlaceholder(placeholder: Localizable.Rides.Search.placeholder) {
			viewModel.toggleSearch(shouldClearSearchText: false)
		}
	}

	@ViewBuilder
	private var searchOverlayView: some View {
		if viewModel.isSearching {
			SearchOverlayView(
				searchPlaceholder: Localizable.Rides.Search.placeholder,
				searchCaptionText: viewModel.searchCaptionText,
				searchCaptionTag: UiTags.Rides().NO_RESULTS,
				cancelAction: {
					viewModel.toggleSearch(shouldClearSearchText: true)
				},
				onTextChanged: viewModel.searchRides,
				resultList: {
					ridesList
				}
			)
		}
	}

	private var ridesList: some View {
		LazyVStack(spacing: .zero) {
			ForEach(viewModel.rides, id: \.self) { ride in
				Button(
					action: {
						viewModel.trackSelectRide(withID: ride.id)
						rideDetailsView = RideDetailView(rideID: ride.id)
					},
					label: {
						ListItemView(ride: ride)
					}
				)
				.padding(.bottom, Constants.UI.Padding.extraLarge)

				Separator()
					.padding(.bottom, Constants.UI.Padding.large)
			}
		}
		.padding(.horizontal, Constants.UI.Padding.default)
		.animation(nil, value: viewModel.isSearching)
	}

	private var loadingView: some View {
		LoadingListView(itemCount: Constants.UI.LoadingItemCount.large, contentType: .card(size: .small))
	}

	private var filterView: some View {
		FilterScrollView(
			filterItems: viewModel.filters,
			shouldDimUnselected: viewModel.filters.contains { $0.isSelected },
			onFilterTapped: {
				viewModel.toggleRideTypeFilter(type: $0.type)
			},
			isScrollable: false
		)
		.transition(.move(edge: .top).combined(with: .opacity))
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = viewModel.errorMessage {
			return FullScreenErrorView(caption: error) {
				viewModel.retry()
			}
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

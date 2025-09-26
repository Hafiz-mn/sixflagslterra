//
//  DiningViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/21/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension DiningView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel = ViewModelProvider.shared.getRestaurantListViewModel()
		private var state: StateObserver<RestaurantListState, RestaurantListAction>

		@Published private(set) var inProgress = false
		@Published private(set) var restaurants = [RestaurantUiModel]()
		@Published private(set) var errorMessage: String?
		@Published private(set) var isSearching = false
		@Published private(set) var searchCaptionText = ""
		@Published private(set) var parkName = ""
		@Published private(set) var restaurantsCountLabel = ""
		@Published private(set) var cuisineFilters = [CuisineFilterUiModel]()
		@Published private(set) var optionFilters = [RestaurantOptionFilterUiModel]()
		@Published private(set) var showOrdersCTA = false
		@Published private(set) var pendingFoodOrders = [PendingFoodOrderUiModel]()
		@Published private(set) var shouldNavigateToWayFinding = false
		@Published private(set) var isRefreshing = false
		@Published private(set) var chatURL: URL?
		@Published private(set) var userIsCloseToLocation = false
		private(set) lazy var finishedLoading: AnyPublisher<Bool, Never> = {
			Publishers.CombineLatest($isSearching, $inProgress)
				.map { !$0 && !$1 }
				.eraseToAnyPublisher()
		}()

		init() {
			state = StateObserver(viewModel)

			state.$value.sink { [weak self] in
				self?.inProgress = $0.inProgress
				self?.errorMessage = $0.errorMessage
				self?.isSearching = $0.isSearching
				self?.searchCaptionText = $0.searchCaptionText
				self?.parkName = $0.parkName
				self?.restaurantsCountLabel = $0.restaurantsCountLabel
				self?.cuisineFilters = $0.cuisineFilters
				self?.optionFilters = $0.optionFilters
				self?.restaurants = $0.restaurants
				self?.showOrdersCTA = $0.showOrdersCta
				self?.pendingFoodOrders = $0.pendingFoodOrders
				self?.shouldNavigateToWayFinding = $0.shouldNavigateToWayFinding
				self?.isRefreshing = $0.isRefreshing
				self?.chatURL = URL(string: $0.chatUrl)
				self?.userIsCloseToLocation = $0.userIsCloseToLocation
			}
			.store(in: &combineExtensions.cancellables)
		}

		func filterByCuisine(cuisine: CuisineUiModel) {
			viewModel.onViewAction(action: .FilterByCuisine(cuisine: cuisine))
		}

		func toggleOptionFilter(filter: RestaurantOptionFilterUiModel) {
			viewModel.onViewAction(action: .ToggleRestaurantOptionFilter(filter: filter.type))
		}

		func toggleSearch(shouldClearSearchText: Bool) {
			viewModel.onViewAction(action: .ToggleSearch(shouldClearSearchText: shouldClearSearchText))
		}

		func updateSearchQuery(with searchQuery: String) {
			viewModel.onViewAction(action: .SearchRestaurant(searchQuery: searchQuery))
		}

		func retry() {
			viewModel.onViewAction(action: .Retry())
		}

		func initiateWayFinding(to location: WayfindingLocation) {
			viewModel.onViewAction(
				action: .InitiateWayFinding(
					locationName: location.name,
					locationLat: location.latitude,
					locationLong: location.longitude,
					id: location.id
				)
			)
		}

		func resetNavigationState() {
			viewModel.onViewAction(action: .ResetNavigationState())
		}

		func refresh() {
			viewModel.onViewAction(action: .Refresh())
		}

		func trackSelectRestaurant(withID restaurantID: RestaurantID) {
			viewModel.sendRestaurantSelectedAnalyticsEvent(restaurantId: restaurantID)
		}
	}
}

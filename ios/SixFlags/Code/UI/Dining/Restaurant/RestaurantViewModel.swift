//
//  RestaurantViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/4/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension RestaurantView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: RestaurantMenuViewModel
		private var state: StateObserver<RestaurantMenuState, RestaurantMenuAction>

		@Published private(set) var restaurantName = ""
		@Published private(set) var restaurantDescription = ""
		@Published private(set) var showDiningPassPill = false
		@Published private(set) var showFoodOrderingPill = false
		@Published private(set) var heroImageURL: URL?
		@Published private(set) var filters = [CategoryFilterUiModel]()
		@Published private(set) var isSearching = false
		@Published private(set) var searchResultCaption = ""
		@Published private(set) var menuItems = [MenuUiModel]()
		@Published private(set) var inProgress = false
		@Published private(set) var errorMessage: String?
		@Published private(set) var displayBagCTA = false
		@Published private(set) var bagCTAText = ""
		@Published private(set) var dialogState = DialogStateType.none
		@Published private(set) var shouldNavigateBack = false
		@Published private(set) var shareURLString: String?
		@Published private(set) var locationToastMessage: String?
		@Published private(set) var isRefreshing = false
		@Published private(set) var sponsor: SponsorUiModel?

		init(restaurantID: RestaurantID) {
			viewModel = ViewModelProvider.shared.getRestaurantMenuViewModel(restaurantId: restaurantID)
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.restaurantName = $0.restaurantName
					self?.restaurantDescription = $0.restaurantDescription
					self?.showDiningPassPill = $0.showDiningPassPill
					self?.showFoodOrderingPill = $0.showFoodOrderingPill
					self?.heroImageURL = URL(string: $0.heroImageUrl)
					self?.filters = $0.filters
					self?.isSearching = $0.isSearching
					self?.searchResultCaption = $0.searchResultCaption
					self?.menuItems = $0.menuItems
					self?.inProgress = $0.inProgress
					self?.errorMessage = $0.errorMessage
					self?.displayBagCTA = $0.displayBagCta
					self?.bagCTAText = $0.bagCtaText
					self?.dialogState = DialogStateType($0.dialogState)
					self?.shouldNavigateBack = $0.shouldNavigateBack
					self?.shareURLString = $0.shareUrl
					self?.locationToastMessage = $0.locationToastMessage
					self?.isRefreshing = $0.isRefreshing
					self?.sponsor = $0.sponsor
				}
				.store(in: &combineExtensions.cancellables)
		}

		var shareURL: URL? {
			URL(string: shareURLString ?? "")
		}

		func toggleSearch(shouldClearSearchText: Bool) {
			viewModel.onViewAction(action: .ToggleSearch(shouldClearSearchText: shouldClearSearchText))
		}

		func selectCategory(id: String) {
			viewModel.onViewAction(action: .SelectCategory(id: id))
		}

		func searchMenu(with searchQuery: String) {
			viewModel.onViewAction(action: .SearchMenu(searchQuery: searchQuery))
		}

		func navigateBack() {
			viewModel.onViewAction(action: .NavigateBack())
		}

		func retry() {
			viewModel.onViewAction(action: .Retry())
		}

		func dismissLocationNotice() {
			viewModel.onViewAction(action: .DismissLocationNotice())
		}

		func refresh() {
			viewModel.onViewAction(action: .Refresh())
		}

		func trackSelectFood(withID itemID: MenuItemID) {
			viewModel.sendFoodSelectedAnalyticsEvent(menuItemId: itemID)
		}

		func trackSettingsRedirect() {
			AnalyticsManager.Events.Global.redirectToLocationSettings(screen: .restaurantMenu).log()
		}
	}
}

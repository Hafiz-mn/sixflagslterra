//
//  BagViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/20/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension BagView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: BagViewModel
		private var state: StateObserver<BagState, BagAction>

		@Published private(set) var showConfirmRemoveDialog = false
		@Published private(set) var shouldNavigateBack = false
		@Published private(set) var restaurantName = ""
		@Published private(set) var bagItems = [BagItemUiModel]()
		@Published private(set) var orderTotals: OrderTotalUiModel?
		@Published private(set) var enableCTAs = false
		@Published private(set) var displayDiningPassCTA = false
		@Published private(set) var displayCheckoutCTA = false
		@Published private(set) var hasAddedCredits = false

		init(restaurantID: RestaurantID) {
			viewModel = ViewModelProvider.shared.getBagViewModel(restaurantId: restaurantID)
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.showConfirmRemoveDialog = $0.showConfirmRemoveDialog
					self?.shouldNavigateBack = $0.shouldNavigateBack
					self?.restaurantName = $0.restaurantName
					self?.bagItems = $0.bagItems
					self?.enableCTAs = $0.enableCTAs
					self?.orderTotals = $0.orderTotals
					self?.displayDiningPassCTA = $0.enableDiningPassCTA
					self?.displayCheckoutCTA = $0.displayCheckoutCTA
					self?.hasAddedCredits = $0.hasAddedCredits
				}
				.store(in: &combineExtensions.cancellables)
		}

		func increaseItemQuantity(lineId: String) {
			viewModel.onViewAction(action: .IncreaseItemQuantity(lineId: lineId))
		}

		func decreaseItemQuantity(lineId: String) {
			viewModel.onViewAction(action: .DecreaseItemQuantity(lineId: lineId))
		}

		func confirmRemoveItem() {
			viewModel.onViewAction(action: .ConfirmRemoveItem())
		}

		func cancelRemoveItem() {
			viewModel.onViewAction(action: .CancelRemoveItem())
		}

		func reloadTotals() {
			viewModel.onViewAction(action: .ReloadTotals())
		}
	}
}

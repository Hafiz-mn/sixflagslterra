//
//  MenuItemDetailViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/7/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension MenuItemDetailView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: MenuItemViewModel
		private var state: StateObserver<MenuItemState, MenuItemAction>

		@Published private(set) var heroImageURL = ""
		@Published private(set) var inProgress = false
		@Published private(set) var itemName = ""
		@Published private(set) var calorieCaption = ""
		@Published private(set) var description = ""
		@Published private(set) var priceText = ""
		@Published private(set) var itemExtras = [MenuItemOptionUiModel]()
		@Published private(set) var quantityString = ""
		@Published private(set) var showCustomizeCTA = false
		@Published private(set) var bagCTAText = ""
		@Published private(set) var isBagCTAEnable = false
		@Published private(set) var shouldNavigateBack = false
		@Published private(set) var toastState = ToastState.none
		@Published private(set) var dialogState = DialogStateType.none
		@Published private(set) var showFooterActions = false

		init(itemID: MenuItemID, cartItemID: CartItemID?) {
			viewModel = ViewModelProvider.shared.getMenuItemViewModel(itemId: itemID, cartItemId: cartItemID)
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.heroImageURL = $0.heroImageUrl
					self?.inProgress = $0.inProgress
					self?.itemName = $0.itemName
					self?.calorieCaption = $0.calorieCaption
					self?.description = $0.description_
					self?.priceText = $0.priceText
					self?.itemExtras = $0.itemExtras
					self?.quantityString = $0.quantity.string
					self?.showCustomizeCTA = $0.showCustomizeCta
					self?.bagCTAText = $0.bagCtaText
					self?.isBagCTAEnable = $0.isBagCtaEnable
					self?.shouldNavigateBack = $0.shouldNavigateBack
					self?.toastState = ToastState($0.snackState)
					self?.dialogState = DialogStateType($0.dialogState)
					self?.showFooterActions = $0.showFooterActions
				}
				.store(in: &combineExtensions.cancellables)
		}

		func toggleOption(itemID: MenuItemID) {
			viewModel.onViewAction(action: .ToggleOption(itemId: itemID))
		}

		func incrementQuantity() {
			viewModel.onViewAction(action: .IncrementQuantity())
		}

		func decrementQuantity() {
			viewModel.onViewAction(action: .DecrementQuantity())
		}

		func addToBag() {
			viewModel.onViewAction(action: .AddToBag())
		}

		func deleteItem() {
			viewModel.onViewAction(action: .DeleteItem())
		}

		func trackFoodCustomizeIntent() {
			viewModel.sendFoodCustomizeIntentAnalyticsEvent()
		}
	}
}

extension MenuItemDetailView.ViewModel {
	enum ToastState {
		case none
		case alert(message: String)
		case alertWithAction(message: String, action: () -> Void)
		case unknown

		init(_ state: SnackState) {
			if state is SnackState.None {
				self = .none
			} else if let state = state as? SnackState.Alert {
				self = .alert(message: state.message)
			} else if let state = state as? SnackState.AlertWithAction {
				self = .alertWithAction(message: state.message, action: state.action)
			} else {
				LogWarning("Unknown SnackState: \(state)")
				self = .unknown
			}
		}
	}
}

//
//  SelectPassholdersViewModel.swift
//  SixFlags
//
//  Created by Krishnarjun Dutta on 23/03/24.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM
// MARK: - 🧩 SelectPassholdersView ViewModel
extension SelectPassholdersView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		// MARK: - 🚀 Initialization
		private let viewModel: DiningPassViewModel
		private var state: StateObserver<DiningPassState, DiningPassAction>
		@Published private(set) var inProgress = false
		@Published private(set) var isCreditSelected = false
		@Published private(set) var passHolders: [PassDetailsUiModel] = []
		@Published var sections: DiningPassState?
		@Published private(set) var diningPassMeal: [DiningPassMealUiModel] = []

		init() {
			viewModel = ViewModelProvider.shared.getDiningPassViewModel()
			state = StateObserver(viewModel)
				// Connect to actual ViewModelProvider when not in preview
				state.$value.sink { [weak self] in
					self?.inProgress = $0.inProgress
					self?.isCreditSelected = $0.isCreditSelected
					self?.passHolders = $0.passHolders
					self?.diningPassMeal = $0.mealItems
				}
				.store(in: &combineExtensions.cancellables)
		}
		// MARK: - 🚀 Invoked when the apply credit CTA is clicked on a meal item
		func applyCredit(eligibleItems: EligibleItemsUiModel) {
			viewModel.onViewAction(action: .ApplyCredit(eligibleItemsUiModel: eligibleItems))
		}
		// MARK: - 🚀 Invoked when the remove credit CTA is clicked on a meal item
		func removeCredit(eligibleItems: EligibleItemsUiModel) {
			viewModel.onViewAction(action: .RemoveCredit(eligibleItemsUiModel: eligibleItems))
		}
		// MARK: - 🚀 Invoked when the remove credit CTA is clicked on a meal item
		func selectCredit(creditDetails: CreditDetailsUiModel) {
			viewModel.onViewAction(action: .SelectCredit(creditDetailsUiModel: creditDetails))
		}
		// MARK: - 🚀 Invoked when done applying dining pass credits to log analytics event
		func applyDiningPass() {
			viewModel.onViewAction(action: .ApplyDiningPassComplete())
		}
		// MARK: - 🚀 Invoked when done Clears all the credits applied to the eligible items
		func clearCredits() {
			viewModel.onViewAction(action: .ClearCredits())
		}
	}
}

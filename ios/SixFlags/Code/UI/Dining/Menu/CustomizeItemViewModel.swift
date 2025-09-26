//
//  CustomizeItemViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/11/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension CustomizeMealView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: CustomizeItemViewModel
		private var state: StateObserver<CustomizeItemState, CustomizeItemAction>
		@Published var items = [MenuItemOptionUiModel.MultiSelectOption]()

		init(itemID: MenuItemID) {
			viewModel = ViewModelProvider.shared.getCustomizeItemViewModel(itemId: itemID)
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.items = $0.items
				}
				.store(in: &combineExtensions.cancellables)
		}

		func toggleItem(itemID: MenuItemID) {
			viewModel.onViewAction(action: .ToggleItem(id: itemID))
		}

		func update() {
			viewModel.onViewAction(action: .Update())
		}
	}
}

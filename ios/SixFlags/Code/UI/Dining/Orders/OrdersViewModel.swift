//
//  OrdersViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 7/12/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension OrdersView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel = ViewModelProvider.shared.getFoodOrderListViewModel()
		private var state: StateObserver<FoodOrderListState, FoodOrderListAction>

		@Published private(set) var inPogress = false
		@Published private(set) var items = [FoodOrderUiModel]()

		init() {
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.inPogress = $0.inProgress
					self?.items = $0.items
				}
				.store(in: &combineExtensions.cancellables)
		}
	}
}

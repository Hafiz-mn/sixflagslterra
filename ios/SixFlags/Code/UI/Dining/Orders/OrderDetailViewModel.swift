//
//  OrderDetailViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 7/12/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension OrderDetailView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: FoodOrderDetailViewModel
		private var state: StateObserver<FoodOrderDetailState, FoodOrderDetailAction>

		@Published private(set) var inProgress = false
		@Published private(set) var error: String?
		@Published private(set) var statusText = ""
		@Published private(set) var items = [FoodOrderItemUiModel]()
		@Published private(set) var orderTotals: OrderTotalUiModel?
		@Published private(set) var restaurantName = ""
		@Published private(set) var headerText = ""
		@Published private(set) var showDirectionsCta = false

		init(orderID: OrderID) {
			viewModel = ViewModelProvider.shared.getFoodOrderDetailViewModel(orderId: orderID)
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.inProgress = $0.inProgress
					self?.error = $0.error
					self?.statusText = $0.statusText
					self?.items = $0.items
					self?.orderTotals = $0.orderTotals
					self?.restaurantName = $0.restaurantName
					self?.headerText = $0.headerText
					self?.showDirectionsCta = $0.showDirectionsCta
				}
				.store(in: &combineExtensions.cancellables)
		}

		func startWayFinding() {
			viewModel.onViewAction(action: .StartWayFinding())
		}
	}
}

//
//  FoodOrderResultViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 5/15/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension FoodOrderResultView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: FoodOrderResultViewModel
		private var state: StateObserver<FoodOrderResultState, FoodOrderResultAction>

		@Published private(set) var error: String?
		@Published private(set) var restaurantName = ""
		@Published private(set) var headerText = ""
		@Published private(set) var orderNumber = ""
		@Published private(set) var orderTotals = OrderTotalUiModel(inProgress: true, error: nil, lines: [], grandTotalText: "")
		@Published private(set) var showSecondaryCTA = false
		@Published private(set) var secondaryCTAText = ""
		@Published private(set) var primaryCTAText = ""
		@Published private(set) var orderID = ""

		init(restID: RestaurantID, orderID: OrderID?) {
			viewModel = ViewModelProvider.shared.getFoodOrderResultViewModel(restId: restID, orderId: orderID)
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.error = $0.error
					self?.restaurantName = $0.restaurantName
					self?.headerText = $0.headerText
					self?.orderNumber = $0.orderNumber
					self?.orderTotals = $0.orderTotals
					self?.showSecondaryCTA = $0.showSecondaryCTA
					self?.secondaryCTAText = $0.secondaryCTAText
					self?.primaryCTAText = $0.primaryCTAText
					self?.orderID = $0.orderId
				}
				.store(in: &combineExtensions.cancellables)
		}

		func startWayFinding() {
			viewModel.onViewAction(action: .StartWayFinding())
		}
	}
}

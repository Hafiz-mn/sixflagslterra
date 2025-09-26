//
//  BuyPassDetailsView+ViewModel.swift
//  SixFlags
//
//  Created by Robert Deans on 4/7/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension BuyPassDetailsView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: BuyPassDetailViewModel
		private var state: StateObserver<BuyPassDetailState, BuyPassDetailAction>

		@Published private(set) var passes: [PassProductUiModel] = []
		@Published private(set) var groupPassOptions: [GroupPassOptionUiModel] = []
		@Published var pageIndex: Int?

		/// Within the AtPark flow, `parkID` can be nil and is assigned internally by the ParkRepository
		/// When initializing outside of a park, a `parkID` must be provided to fetch park-specific passes
		init(parkID: ParkID?, selectedProductID: String) {
			viewModel = ViewModelProvider.shared.getBuyPassDetailsViewModel(
				selectedProductId: selectedProductID,
				parkId: KotlinInt(optionalInt: parkID)
			)
			state = StateObserver(viewModel)

			state.$value.sink { [weak self] in
				self?.passes = $0.passes
				self?.groupPassOptions = $0.groupPassOptions
				self?.pageIndex = Int($0.initIndex)
			}
			.store(in: &combineExtensions.cancellables)
		}

		func trackBuyPassIntent(withPassID passID: String) {
			viewModel.sendBuyPassAnalyticsEvent(passId: passID)
		}
	}
}

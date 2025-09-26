//
//  BuyPassViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 7/12/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension BuyPassView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: BuyPassViewModel
		private var state: StateObserver<BuyPassState, BuyPassAction>

		@Published private(set) var inProgress = false
		@Published private(set) var parkName = ""
		@Published private(set) var error: String?
		@Published private(set) var passes = [PassProductUiModel]()
		@Published private(set) var memberships = [PassProductUiModel]()

		init(parkID: ParkID?) {
			viewModel = ViewModelProvider.shared.getBuyPassViewModel(parkId: KotlinInt(optionalInt: parkID))
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.inProgress = $0.inProgress
					self?.parkName = $0.parkName
					self?.error = $0.error
					self?.passes = $0.passes
					self?.memberships = $0.memberships
				}
				.store(in: &combineExtensions.cancellables)
		}

		func retry() {
			viewModel.onViewAction(action: .Retry())
		}
	}
}

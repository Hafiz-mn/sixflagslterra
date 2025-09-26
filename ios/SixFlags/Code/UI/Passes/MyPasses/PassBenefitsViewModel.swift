//
//  PassBenefitsViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/12/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import PassKit
import SixFlagsKMM

extension PassBenefitsView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: PassBenefitsViewModel
		private var state: StateObserver<PassBenefitsState, PassBenefitsAction>

		@Published private(set) var pass: PassUiModel_?
		@Published private(set) var activeBenefits = [PassBenefitListItem]()
		@Published private(set) var benefitsHeader = ""
		@Published private(set) var inactiveBenefits = [PassBenefitListItem]()
		@Published private(set) var couponsInProgress = false
		@Published private(set) var inProgress = false
		@Published private(set) var dialogState = DialogStateType.none
		@Published private(set) var shouldNavigateHomeScreen = false
		@Published private(set) var coupons = [CouponCategoryUiModel]()
		@Published private(set) var listParks = [DropDownUiModel]()
		@Published private(set) var couponsPreview = [CouponPreview]()
		@Published private(set) var selectedPark: DropDownUiModel = .init(id: 1, value: "")
		@Published private(set) var dropDownParkSelected: Int32 = 1
		@Published var passViewController: PKAddPassesViewController?

		init(folioID: FolioID) {
			viewModel = ViewModelProvider.shared.getPassBenefitsViewModel(folioId: folioID)
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.pass = $0.pass
					self?.pass = $0.pass
					self?.activeBenefits = $0.activeBenefits
					self?.benefitsHeader = $0.benefitsHeader
					self?.inactiveBenefits = $0.inactiveBenefits
					self?.couponsInProgress = $0.couponsInProgress
					self?.inProgress = $0.inProgress
					self?.dialogState = DialogStateType($0.dialogState)
					self?.shouldNavigateHomeScreen = $0.shouldNavigateHomeScreen
					self?.coupons = $0.coupons
					self?.listParks = $0.listParks
					self?.couponsPreview = $0.couponsPreview
					self?.selectedPark = $0.parkSelected
					self?.dropDownParkSelected = $0.dropDownParkSelected
				}
				.store(in: &combineExtensions.cancellables)

			state.$value
				.compactMap { $0.deviceWalletItem as? IosDeviceWalletItem }
				.sink { [weak self] in
					self?.walletItemReceived(item: $0)
				}
				.store(in: &combineExtensions.cancellables)
		}

		func addToWallet() {
			viewModel.onViewAction(action: .AddToWallet())
		}

		func removePass(folioID: String) {
			viewModel.onViewAction(action: .OnRemovePass(folioId: folioID))
		}

		func displayRemovePass(folioID: String) {
			viewModel.onViewAction(action: .DisplayRemovePassDialog(folioId: folioID))
		}

		func selectPark(parkId: Int32) {
			viewModel.onViewAction(action: .ParkSelected(parkId: parkId))
		}

		private func walletItemReceived(item: IosDeviceWalletItem) {
			Task {
				do {
					let pass = try PKPass(data: item.data)
					DispatchQueue.main.async {
						self.passViewController = PKAddPassesViewController(pass: pass)
					}
				} catch {
					LogDebug("Add to Apple Wallet Error:\(error.localizedDescription)")
				}
			}
		}
	}
}

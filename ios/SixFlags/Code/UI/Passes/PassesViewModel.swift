//
//  PassesViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/20/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import PassKit
import SixFlagsKMM

extension PassesView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: MyPassesViewModel
		private var state: StateObserver<MyPassesState, MyPassesAction>

		@Published private(set) var passes = [PassUiModel_]()
		@Published private(set) var gamingTickets = [TicketUiModel]()
		@Published private(set) var filters = [MyPassesFilterUiModel]()
		@Published private(set) var addOns = [AddOnUiModel]()
		@Published private(set) var isLoading = false
		@Published private(set) var errorMessage: String?
		@Published private(set) var snackState: SnackState = .None()
		@Published private(set) var isRefreshing = false
		@Published private(set) var chatURL: URL?
		@Published private(set) var addOnsStoreUrl: String = ""
		@Published private(set) var formInputs: [FormInput<EditLicensePlateInputId>] = []
		@Published private(set) var inputLicensePlateSelected: EditLicensePlateInputId?
		@Published private(set) var speedyFolioId: String = ""
		@Published private(set) var isSpeedyEditEnable = true
		@Published private(set) var dialogState = DialogStateType.none
		@Published private(set) var speedyCarouselDialogState = DialogStateType.none
		@Published private(set) var speedyEditPlatesUiModel: SpeedyEditPlatesUiModel?
		@Published private(set) var shouldShowSpeedy = false
		@Published private(set) var hasAccessSpeedyLogo = false
		@Published var passViewController: PKAddPassesViewController?
		@Published var licenseSheetState: LicenseSheetState = .hidden
		@Published var licenses: [License] = []

		init(folioId: String? = nil, inputId: EditLicensePlateInputId? = nil) {
			viewModel = ViewModelProvider.shared.getMyPassesViewModel(folioId: folioId, inputId: inputId)
			state = StateObserver(viewModel)

			state.$value.sink { [weak self] in
				self?.passes = $0.passes
				self?.filters = $0.filters
				self?.addOns = $0.addOns
				self?.isLoading = $0.inProgress
				self?.errorMessage = $0.error
				self?.snackState = $0.snackState
				self?.isRefreshing = $0.isRefreshing
				self?.gamingTickets = $0.gamingTickets
				self?.chatURL = URL(string: $0.chatUrl ?? "")
				self?.addOnsStoreUrl = $0.addOnsStoreUrl
				self?.formInputs = $0.detailsForm ?? []
				self?.inputLicensePlateSelected = $0.inputLicensePlateSelected?.id
				self?.speedyFolioId = $0.speedyFolioId
				self?.isSpeedyEditEnable = $0.isSpeedyEditEnable
				self?.dialogState = DialogStateType($0.dialogState)
				self?.speedyCarouselDialogState = DialogStateType($0.speedyCarouselDialogState)
				self?.speedyEditPlatesUiModel = $0.speedyEditPlatesUiModel
				self?.shouldShowSpeedy = $0.shouldShowSpeedy
				self?.hasAccessSpeedyLogo = $0.hasAccessSpeedyLogo
			}
			.store(in: &combineExtensions.cancellables)

			state.$value
				.compactMap { $0.deviceWalletItem as? IosDeviceWalletItem }
				.sink { [weak self] in
					self?.walletItemReceived(item: $0)
				}
				.store(in: &combineExtensions.cancellables)
		}

		func filterPasses(filter: PassFilter) {
			viewModel.onViewAction(action: .FilterPasses(filter: filter))
		}

		func refresh() {
			viewModel.onViewAction(action: .Refresh())
		}

		func addToWallet(folioId: String) {
			viewModel.onViewAction(action: .AddToWallet(folioId: folioId))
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

		func updateLicensePlate(redeemableId: String, licensePlate: String?, licensePlate2: String?) {
			viewModel.onViewAction(action: .UpdateLicensePlate(redeemableId: redeemableId, licensePlate: licensePlate, licensePlate2: licensePlate2))
		}

		func validateSpeedyLicensePlate(folioId: String?) {
			viewModel.onViewAction(action: .ValidateSpeedyLicensePlate(folioId: folioId))
		}

		func updateLicensePlateFormInput(licenseFormInput: FormInput<EditLicensePlateInputId>) {
			viewModel.onViewAction(action: .UpdateLicensePlateFormInput(licenseFormInput: licenseFormInput))
		}

		func openSpeedyDialog(mediaNumber: String, navigateToSeasonUrl: @escaping () -> Void) {
			viewModel.onViewAction(action: .OpenSpeedyDialog(mediaNumber: mediaNumber, navigateToSeasonUrl: navigateToSeasonUrl))
		}

		func onLicensePlateTextChange(editLicensePlateInputId: EditLicensePlateInputId, licensePlate: String) {
			viewModel.onViewAction(action: .OnLicensePlateTextChange(editLicensePlateInputId: editLicensePlateInputId, licensePlate: licensePlate))
		}

		func removePass(folioId: String) {
			viewModel.onViewAction(action: .DisplayRemovePassDialog(folioId: folioId))
		}
	}
}

extension PassesView.ViewModel {
	func startEditingLicense(_ index: Int) {
		self.licenseSheetState = .editing(index)
	}

	func endEditingLicense() {
		self.licenseSheetState = .hidden
	}

	func isPassLicensePlateEditable(pass: PassModel) -> Bool {
		isSpeedyEditEnable || pass.hasSpeedyPassWithDay
	}
}

extension PKAddPassesViewController: Identifiable {}

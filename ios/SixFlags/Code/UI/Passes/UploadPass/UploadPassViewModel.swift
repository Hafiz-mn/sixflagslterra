//
//  UploadPassViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/9/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension UploadPassView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel = ViewModelProvider.shared.getScanPassViewModel()
		private var state: StateObserver<ScanPassState, ScanPassAction>

		@Published var barcodeInput = "" {
			didSet {
				if barcodeInput != oldValue {
					viewModel.onViewAction(action: .SetBarcode(input: barcodeInput))
				}
			}
		}
		@Published private(set) var shouldEnablePassNumberCommit = false
		@Published private(set) var shouldDisplayBarcodeInput = false
		@Published private(set) var isScannerActive = true
		@Published private(set) var bottomSheetState = BottomSheetState.hidden
		@Published private(set) var pillText = ""
		@Published private(set) var shouldNavigateBack = false
		@Published private(set) var shouldDisplayUpdatePassDialog = false
		@Published private(set) var shouldDisplayLookupScreenButton = false

		init() {
			state = StateObserver(viewModel)

			state.$value.sink { [weak self] in
				self?.barcodeInput = $0.barcodeInput
				self?.shouldDisplayBarcodeInput = $0.shouldDisplayBarcodeInput
				self?.shouldEnablePassNumberCommit = $0.enableContinueCta
				self?.pillText = $0.pillText
				self?.bottomSheetState = BottomSheetState($0.scanPassDialogState)
				self?.shouldNavigateBack = $0.shouldNavigateBack
				self?.shouldDisplayUpdatePassDialog = $0.shouldDisplayUpdatePassDialog
				self?.shouldDisplayLookupScreenButton = $0.shouldDisplayLookupScreenButton
			}
			.store(in: &combineExtensions.cancellables)
		}
	}
}

extension UploadPassView.ViewModel {
	func ticketDetected(barcodeValue: String) {
		viewModel.onViewAction(action: .BarcodeDetected(barcodeValue: barcodeValue))
	}

	func toggleBarcodeScanner() {
		viewModel.onViewAction(action: .ToggleBarcodeScanner())
	}

	func setName(to name: String) {
		viewModel.onViewAction(action: .SetName(input: name))
	}

	func confirmPass() {
		viewModel.onViewAction(action: .ConfirmPass())
	}

	func restartScan() {
		viewModel.onViewAction(action: .RestartScan())
	}

	func continueToPark() {
		viewModel.onViewAction(action: .ContinueToPark())
	}

	func confirmUpdatePass() {
		viewModel.onViewAction(action: .ConfirmUpdatePass())
	}

	func cancelUpdatePass() {
		viewModel.onViewAction(action: .CancelUpdatePass())
	}
}

extension UploadPassView.ViewModel {
	enum BottomSheetState: Equatable {
		case hidden
		case nameInput(name: String, inProgress: Bool)
		case addPassFail(reason: String)
		case addPassSuccess(ticketName: TicketName)
		case unknown

		init(_ state: ScanPassDialogState) {
			if state is ScanPassDialogState.Hidden {
				self = .hidden
			} else if let nameInput = state as? ScanPassDialogState.NameInput {
				self = .nameInput(name: nameInput.name ?? "", inProgress: nameInput.inProgress)
			} else if let addPassFail = state as? ScanPassDialogState.AddPassFail {
				self = .addPassFail(reason: addPassFail.reason)
			} else if let addPassSuccess = state as? ScanPassDialogState.AddPassSuccess {
				self = .addPassSuccess(ticketName: addPassSuccess.passName)
			} else {
				LogWarning("Unknown ScanTicketDialogState: \(state)")
				self = .unknown
			}
		}
	}
}

//
//  BookSlotViewModel.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 6/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import FueledUtilsCombine
import SixFlagsKMM

extension BookSlotView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: TimeSlotSelectionViewModel
		private var state: StateObserver<TimeSlotSelectionState, TimeSlotSelectionAction>

		@Published private(set) var inProgress = false
		@Published private(set) var bookingInProgress = false
		@Published private(set) var errorMessage: String?
		@Published private(set) var timeSlots = [TimeSlotUiModel]()
		@Published private(set) var dialogState = DialogStateType.none
		@Published private(set) var bookingID: Int?

		var userSelectedASlot: Bool {
			timeSlots.contains(where: { $0.isSelected })
		}

		init(signUpResult: GamingSignupNavigation.SlotSelection) {
			viewModel = ViewModelProvider.shared.getSlotSelectionViewModel(
				firstName: signUpResult.firstName,
				lastName: signUpResult.lastName,
				age: signUpResult.age,
				email: signUpResult.email,
				phone: signUpResult.phone,
				stationType: signUpResult.stationType
			)

			state = StateObserver(viewModel)

			state.$value.sink { [weak self] in
				self?.inProgress = $0.inProgress
				self?.bookingInProgress = $0.bookingInProgress
				self?.errorMessage = $0.errorMessage
				self?.timeSlots = $0.timeSlots
				self?.dialogState = DialogStateType($0.dialogState)
				self?.bookingID = $0.bookingId?.intValue
			}
			.store(in: &combineExtensions.cancellables)
		}

		func retry() {
			viewModel.onViewAction(action: .Retry())
		}

		func selectTimeSlot(_ timeSlot: TimeSlotUiModel) {
			viewModel.onViewAction(action: .UpdateSelectedTimeSlot(timeSlotId: timeSlot.id))
		}

		func bookSelectedTimeSlot() {
			viewModel.onViewAction(action: .BookSelectedTimeSlot())
		}
	}
}

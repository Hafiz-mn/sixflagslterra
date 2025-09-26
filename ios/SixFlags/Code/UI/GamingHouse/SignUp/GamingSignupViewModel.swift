//
//  GamingSignupViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/12/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension GamingSignupView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel = ViewModelProvider.shared.getGamingSignupViewModel()
		private var state: StateObserver<GamingSignupState, GamingSignupAction>

		@Published private(set) var inProgress = false
		@Published private(set) var registrationInProgress = false
		@Published private(set) var content = [GamingSignupContent]()
		@Published private(set) var dialogState = DialogStateType.none
		@Published private(set) var navigationState: GamingSignupNavigation = .None()
		@Published private(set) var shouldDisableCTAs = false
		@Published private(set) var shouldDisplaySweepstakesError = false
		@Published private(set) var shouldDisplayContinueError = false
		@Published var formInputs = [String]()

		init() {
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.inProgress = $0.inProgress
					self?.registrationInProgress = $0.registrationInProgress
					self?.content = $0.content
					self?.dialogState = DialogStateType($0.dialogState)
					self?.navigationState = $0.navigationState
					self?.shouldDisableCTAs = $0.shouldDisableCTAs
					self?.shouldDisplaySweepstakesError = $0.shouldDisplaySweepstakesError
					self?.shouldDisplayContinueError = $0.shouldDisplayContinueError

					if let playerDetailsComponent = $0.content.first(where: { $0 is GamingSignupContent.PlayerDetailsComponent }) as? GamingSignupContent.PlayerDetailsComponent {
						self?.formInputs = playerDetailsComponent.detailsForm.map { $0.value }
					}
				}
				.store(in: &combineExtensions.cancellables)
		}

		func updateSelectedPass(pass: GamingPassUiModel) {
			viewModel.onViewAction(action: .UpdateSelectedPass(pass: pass))
		}

		func updateSelectedGame(type: GameTypeUiModel) {
			viewModel.onViewAction(action: .UpdateSelectedGame(type: type))
		}

		func toggleAcceptedSweepstakesTerms() {
			viewModel.onViewAction(action: .ToggleAcceptedSweepstakesTerms())
		}

		func enterSweepstakes() {
			viewModel.onViewAction(action: .EnterSweepstakes())
		}

		func continueSignup() {
			viewModel.onViewAction(action: .Continue())
		}

		func resetNavigationState() {
			viewModel.onViewAction(action: .ResetNavigationState())
		}

		func fieldValueChanged(id: GamingSignupInputId, text: String) {
			viewModel.onViewAction(action: .FieldValueChanged(id: id, value: text))
		}
	}
}

extension GamingSignupContent {
	enum ContentType {
		case header(component: HeaderComponent)
		case passSelection(component: PassSelectionComponent)
		case gameSelection(component: GameSelectionComponent)
		case playerDetails(component: PlayerDetailsComponent)
		case sweepstakes(component: SweepstakesComponent)
		case unknown(component: GamingSignupContent?)

		init(_ content: GamingSignupContent) {
			if let content = content as? HeaderComponent {
				self = .header(component: content)
			} else if let content = content as? PassSelectionComponent {
				self = .passSelection(component: content)
			} else if let content = content as? GameSelectionComponent {
				self = .gameSelection(component: content)
			} else if let content = content as? PlayerDetailsComponent {
				self = .playerDetails(component: content)
			} else if let content = content as? SweepstakesComponent {
				self = .sweepstakes(component: content)
			} else {
				LogWarning("Unknown GamingSignupContent.ContentType: \(content)")
				self = .unknown(component: content)
			}
		}
	}
}

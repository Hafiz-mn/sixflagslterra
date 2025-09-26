//
//  RootViewModel.swift
//  SixFlags
//
//  Created by Robert Deans on 2/3/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import FueledUtilsCombine
import SixFlagsKMM

final class RootViewModel: ObservableObject, CombineExtensionsProvider {
	private let viewModel: AppViewModel
	private var state: StateObserver<AppState, AppAction>

	@Published private(set) var rootDestination = Destination.splash
	@Published private(set) var drawerItems = [NavDrawerUiModel]()
	@Published private(set) var privacyPolicyURL: URL?
	@Published private(set) var termsOfUseURL: URL?
	@Published private(set) var feedbackURL: URL?
	@Published private(set) var parkHomeRootViewUpdater = true

	init() {
		let viewModel = ViewModelProvider.shared.getAppViewModel()
		self.viewModel = viewModel
		state = StateObserver(viewModel)
		observeRootDestinationChanges()

		state.$value
			.sink { [weak self] in
				self?.drawerItems = $0.drawerItems
				self?.privacyPolicyURL = URL(string: $0.privacyPolicyUrl)
				self?.termsOfUseURL = URL(string: $0.termsOfUsePolicyUrl)
				self?.feedbackURL = URL(string: $0.feedbackUrl)
			}
			.store(in: &combineExtensions.cancellables)
	}

	func observeRootDestinationChanges() {
		viewModel.rootDestination.collect { [unowned self] (newDest: RootDestination) in
			let newDestination = Destination(newDest)
			rootDestination = newDestination
			if case .parkHome = newDestination {
				parkHomeRootViewUpdater.toggle()
			}
		} onComplete: { _ in
			/* not required as is only called when the collection of these stream is complated. */
		}
	}

	func showAwayFromPark() {
		viewModel.onViewAction(action: .ShowAwayFromPark())
	}

	func selectPark(parkID: ParkID) {
		viewModel.onViewAction(action: .ShowParkHome(parkId: parkID))
	}

	func trackBuyPassesIntent() {
		AnalyticsManager.Events.Passes.buyPassesIntent(origin: .sideMenu, park: nil).log()
	}

	func trackGoToParksList() {
		AnalyticsManager.Events.Root.viewedParkList(origin: .sideMenu).log()
	}
}

extension RootViewModel {
	enum Destination: Equatable {
		case splash
		case onboarding
		case parkHome(parkID: ParkID)
		case awayFromPark
		case none
		case unknown

		init(_ rootDestination: RootDestination) {
			if rootDestination is RootDestination.Onboarding {
				self = .onboarding
			} else if let rootDestination = rootDestination as? RootDestination.ParkHome {
				self = .parkHome(parkID: rootDestination.parkId)
			} else if rootDestination is RootDestination.AwayFromPark {
				self = .awayFromPark
			} else if rootDestination is RootDestination.Splash {
				self = .splash
			} else if rootDestination is RootDestination.None {
				self = .none
			} else {
				LogWarning("Unknown RootDestination: \(rootDestination)")
				self = .unknown
			}
		}
	}
}

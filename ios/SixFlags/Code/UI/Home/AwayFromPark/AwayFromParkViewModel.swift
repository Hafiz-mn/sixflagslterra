//
//  AwayFromParkViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/21/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension AwayFromParkView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel = ViewModelProvider.shared.getAwayFromParkViewModel()
		private var state: StateObserver<AwayFromParkState, AwayFromParkAction>

		@Published private var showMiniPark = false
		@Published private(set) var showUploadPassCTA = false
		@Published private(set) var showViewPassesCTA = false
		@Published private(set) var showEnableLocation = false
		@Published private(set) var safariAdventureParkUrl = ""
		@Published private(set) var contentItems = [AwayFromParkContent]()
		@Published private(set) var errorMessage: String?
		@Published private(set) var accessibilityLinks: AccessibilityLinks?

		let safariAdventureParkID = 49

		init() {
			state = StateObserver(viewModel)

			state.$value.sink { [weak self] in
				self?.showUploadPassCTA = $0.showUploadPassCta
				self?.showViewPassesCTA = $0.showViewPassesCta
				self?.showEnableLocation = $0.showEnableLocation
				self?.safariAdventureParkUrl = $0.safariAdventureUrl
				self?.contentItems = $0.contentItems
				self?.errorMessage = $0.errorMessage
				self?.accessibilityLinks = $0.accessibilityLinks
			}
			.store(in: &combineExtensions.cancellables)
		}

		func explorePark(parkID: ParkID) {
			trackSelectPark(withID: parkID)
			viewModel.onViewAction(action: .ExplorePark(parkId: parkID))
		}

		func dismissLocationBanner() {
			viewModel.onViewAction(action: .DismissLocationBanner())
		}

		func reloadContent(componentId: String) {
			viewModel.onViewAction(action: .ReloadContent(componentId: componentId))
		}

		func refreshContent() {
			viewModel.onViewAction(action: .RefreshContent())
		}

		func refreshLocationPermissions() {
			viewModel.onViewAction(action: .RefreshLocationPermissions())
		}

		func trackBuyPassesIntent() {
			AnalyticsManager.Events.Passes.buyPassesIntent(origin: .awayFromPark, park: nil).log()
		}

		func trackGoToPasses(withPassCount passCount: Int32) {
			AnalyticsManager.Events.Passes.viewedMyPasses(origin: .myPasses, park: nil, passCount: passCount).log()
		}

		func trackSettingsRedirect() {
			AnalyticsManager.Events.Global.redirectToLocationSettings(screen: .awayFromPark).log()
		}

		func trackGoToParksList() {
			AnalyticsManager.Events.Root.viewedParkList(origin: .awayFromPark).log()
		}

		func trackSelectPark(withID parkID: ParkID) {
			let component = contentItems.first(where: { $0 is AwayFromParkContent.ParksRowComponent }) as? AwayFromParkContent.ParksRowComponent
			let parkName = component?.parks.first(where: { $0.parkId == parkID })?.name
			let park = ParkSchema(id: parkID, name: parkName ?? "")
			AnalyticsManager.Events.Root.selectedPark(origin: .awayFromParkCarousel, park: park, searchQuery: nil).log()
		}
	}
}

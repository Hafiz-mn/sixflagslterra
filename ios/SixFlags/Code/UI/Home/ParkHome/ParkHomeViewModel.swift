//
//  ParkHomeViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/20/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension ParkHomeView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel = ViewModelProvider.shared.getParkHomeViewModel()
		private var state: StateObserver<ParkHomeState, ParkHomeAction>

		@Published private(set) var parkID: ParkID?
		@Published private(set) var parkName: String = ""
		@Published private(set) var parkHours: String = ""
		@Published private(set) var parkIsOpen = true
		@Published private(set) var showUploadPassCTA = false
		@Published private(set) var shouldNavigateToWayFinding = false
		@Published private(set) var contentItems = [ParkHomeContent]()
		@Published private(set) var errorMessage: String?
		@Published private(set) var accessibilityLinks: AccessibilityLinks?
		@Published private(set) var parkHoursURL: URL?
		@Published private(set) var chatURL: URL?
		@Published private(set) var showMobileFoodOrderingBanner = false
		@Published private(set) var showSalesBanner = false
		@Published private(set) var showDynamicBanner = false
		@Published private(set) var parkBlackFridayUrl: URL?
		@Published private(set) var listFolios: [SpeedyPassUiModel] = []
		@Published private(set) var speedyDailyStoreURL: String?
		@Published private(set) var speedySeasonStoreURL: String?
		@Published private(set) var displaySpeedySheet = false
		@Published private(set) var hasSpeedyLogoAccess = false
		@Published private(set) var dialogState = DialogStateType.none

		init() {
			state = StateObserver(viewModel)

			state.$value.sink { [weak self] in
				self?.parkID = $0.parkId
				self?.parkName = $0.parkName
				self?.parkHours = $0.parkHoursText
				self?.parkIsOpen = $0.isOpen
				self?.showUploadPassCTA = $0.showUploadPassCta
				self?.shouldNavigateToWayFinding = $0.shouldNavigateToWayFinding
				self?.showMobileFoodOrderingBanner = $0.showMobileFoodOrderingBanner
				self?.showSalesBanner = $0.showBlackFridayBanner
				self?.showDynamicBanner = $0.showPromotionBanner
				self?.contentItems = $0.contentItems
				self?.errorMessage = $0.errorMessage
				self?.accessibilityLinks = $0.accessibilityLinks
				self?.parkHoursURL = URL(string: $0.parkHoursUrl ?? "")
				self?.chatURL = URL(string: $0.chatUrl)
				self?.listFolios = $0.listFolios
				self?.speedyDailyStoreURL = $0.speedyDailyStoreUrl
				self?.speedySeasonStoreURL = $0.speedySeasonStoreUrl
				self?.parkBlackFridayUrl = URL(string: $0.parkBlackFridayUrl ?? "")
				self?.displaySpeedySheet = $0.displaySpeedySheet
				self?.hasSpeedyLogoAccess = $0.hasSpeedyLogoAccess
				self?.dialogState = DialogStateType($0.dialogState)
			}
			.store(in: &combineExtensions.cancellables)

			$shouldNavigateToWayFinding
				.filter { $0 }
				.sink { [weak self] _ in
					self?.viewModel.onViewAction(action: .ResetNavigationState())
				}
				.store(in: &combineExtensions.cancellables)
		}

		private var parkSchema: ParkSchema {
			ParkSchema(id: parkID ?? 999, name: parkName)
		}

		func selectMobileFoodOrderingFilter() {
			viewModel.onViewAction(action: .SelectMobileFoodOrderingFilter())
		}

		func dismissSpeedySheet() {
			viewModel.onViewAction(action: .DismissSpeedySheet())
		}

		func openSpeedySheet() {
			viewModel.onViewAction(action: .OpenSpeedySheet())
		}

		func openSpeedyDialog(mediaNumber: String, action: @escaping () -> Void) {
			viewModel.onViewAction(action: .OpenSpeedyDialog(mediaNumber: mediaNumber, navigateToSeasonUrl: {
				action()
			}))
		}

		func reloadContent(contentID: String) {
			viewModel.onViewAction(action: .ReloadContent(contentId: contentID))
		}

		func initiateWayFinding(to location: WayfindingLocation) {
			viewModel.onViewAction(action: .InitiateWayFinding(locationName: location.name, locationLat: location.latitude, locationLong: location.longitude, rideId: location.id))
		}

		func selectRideType(rideType: RideTypeUiModel) {
			viewModel.onViewAction(action: .SelectRideType(rideType: rideType))
		}

		func refreshParkHours() {
			viewModel.onViewAction(action: .RefreshHours())
		}

		func trackBuyPassesIntent() {
			AnalyticsManager.Events.Passes.buyPassesIntent(origin: .parkHome, park: parkSchema).log()
		}

		func trackGoToMyPasses(withPassCount passCount: Int32) {
			AnalyticsManager.Events.Passes.viewedMyPasses(origin: .myPasses, park: parkSchema, passCount: passCount).log()
		}

		func trackBuyAddOnIntent() {
			AnalyticsManager.Events.Passes.buyAddOnIntent(park: parkSchema).log()
		}

		func trackGoToMap() {
			AnalyticsManager.Events.ParkMap.viewedMap(origin: .mapThumbnail, park: parkSchema).log()
		}

		func trackSelectEvent(_ event: EventUiModel) {
			viewModel.logEventViewedAnalyticsEvent(uiModel: event)
		}
	}
}

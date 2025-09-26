//
//  RideDetailViewModel.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 5/2/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension RideDetailView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: RideDetailViewModel
		private var state: StateObserver<RideDetailState, RideDetailAction>
		private let rideID: RideID

		@Published private(set) var inProgress = false
		@Published private(set) var errorMessage: String?
		@Published private(set) var rideStatus = RideStatusUiModel.open
		@Published private(set) var shouldNavigateToWayFinding = false
		@Published private(set) var isDirectionsEnabled = false
		@Published private(set) var detailsComponents = [RideDetailContent]()
		@Published private(set) var shareURLString: String?
		@Published private(set) var isRefreshing = false

		init(rideID: RideID) {
			self.rideID = rideID
			viewModel = ViewModelProvider.shared.getRideDetailViewModel(rideId: rideID)

			state = StateObserver(viewModel)

			state.$value.sink { [weak self] in
				self?.inProgress = $0.inProgress
				self?.errorMessage = $0.errorMessage
				self?.rideStatus = $0.rideStatus
				self?.shouldNavigateToWayFinding = $0.shouldNavigateToWayFinding
				self?.isDirectionsEnabled = $0.showDirectionsCta
				self?.detailsComponents = $0.detailsComponents
				self?.shareURLString = $0.shareUrl
				self?.isRefreshing = $0.isRefreshing
			}
			.store(in: &combineExtensions.cancellables)

			$shouldNavigateToWayFinding
				.filter { $0 }
				.sink { [weak self] _ in
					self?.viewModel.onViewAction(action: .ResetNavigationState())
				}
				.store(in: &combineExtensions.cancellables)
		}

		var coverImageURL: URL? {
			let component = detailsComponents.first(where: { $0 is RideDetailContent.InfoComponent }) as? RideDetailContent.InfoComponent
			return URL(string: component?.coverImageUrl ?? "")
		}

		var shareURL: URL? {
			URL(string: shareURLString ?? "")
		}

		func retry() {
			viewModel.onViewAction(action: .Retry())
		}

		func initiateWayFinding(to location: WayfindingLocation) {
			viewModel.onViewAction(
				action: .InitiateWayFinding(
					locationName: location.name,
					location: LocationUiModel(
						latitude: location.latitude,
						longitude: location.longitude
					),
					id: location.id
				)
			)
		}

		func resetNavigationState() {
			viewModel.onViewAction(action: .ResetNavigationState())
		}

		func refresh() {
			viewModel.onViewAction(action: .Refresh())
		}

		func trackShareRideIntent() {
			guard let rideInfo = detailsComponents.first(where: { $0 is RideDetailContent.InfoComponent }) as? RideDetailContent.InfoComponent else {
				return
			}
			let rideSchema = RideSchema(
				id: rideID,
				name: rideInfo.name,
				status: rideInfo.rideStatus.name,
				rideType: rideInfo.rideType,
				flashPass: rideInfo.isFlashPassEligible
			)
			AnalyticsManager.Events.Rides.shareRideIntent(ride: rideSchema).log()
		}
	}
}

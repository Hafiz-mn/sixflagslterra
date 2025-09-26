//
//  RidesViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/12/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension RidesView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel = ViewModelProvider.shared.getRideListViewModel()
		private var state: StateObserver<RideListState, RideListAction>

		@Published private(set) var isSearching = false
		@Published private(set) var parkName = ""
		@Published private(set) var errorMessage: String?
		@Published private(set) var inProgress = false
		@Published private(set) var searchText = ""
		@Published private(set) var searchCaptionText = ""
		@Published private(set) var rides = [RideUiModel_]()
		@Published private(set) var filters = [RideTypeFilterUiModel]()
		@Published private(set) var chatURL: URL?
		@Published private(set) var isRefreshing = false

		init() {
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.isSearching = $0.isSearching
					self?.parkName = $0.parkName
					self?.errorMessage = $0.errorMessage
					self?.inProgress = $0.inProgress
					self?.searchText = $0.searchText
					self?.searchCaptionText = $0.searchCaptionText
					self?.rides = $0.rides
					self?.filters = $0.rideTypeFilters
					self?.chatURL = URL(string: $0.chatUrl)
					self?.isRefreshing = $0.isRefreshing
				}
				.store(in: &combineExtensions.cancellables)
		}

		func searchRides(with query: String) {
			viewModel.onViewAction(action: .SearchRides(searchQuery: query))
		}

		func toggleSearch(shouldClearSearchText: Bool) {
			viewModel.onViewAction(action: .ToggleSearch(shouldClearSearchText: shouldClearSearchText))
		}

		func toggleRideTypeFilter(type: RideTypeUiModel) {
			viewModel.onViewAction(action: .ToggleRideTypeFilter(type: type))
		}

		func retry() {
			viewModel.onViewAction(action: .Retry())
		}

		func refresh() {
			viewModel.onViewAction(action: .Refresh())
		}

		func trackSelectRide(withID rideID: RideID) {
			guard let ride = rides.first(where: { $0.id == rideID }) else {
				return
			}
			let rideSchema = RideSchema(
				id: rideID,
				name: ride.name,
				status: ride.status.name,
				rideType: ride.type.name,
				flashPass: ride.isFlashPassEligible
			)
			let selectedFilters = filters.filter({ $0.isSelected }).map({ $0.label })
			AnalyticsManager.Events.Rides.selectedRide(ride: rideSchema, filters: selectedFilters, searchQuery: searchText).log()
		}
	}
}

extension RideUiModel: Identifiable {
	public var id: Int32 {
		rideId
	}
}

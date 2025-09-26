//
//  SelectParkListViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 7/26/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension SelectParkListView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel = ViewModelProvider.shared.getSelectParkListViewModel()
		private var state: StateObserver<SelectParkListState, SelectParkListAction>
		private let safariAdventureParkID = 49
		private let savannahParkID = 50
		@Published private(set) var isSearching = false
		@Published private(set) var safariAdventureUrl = ""
		@Published private(set) var savannahAdventureUrl = ""
		@Published private(set) var searchText = ""
		@Published private(set) var listItems = [SelectParkItem]()
		@Published private(set) var inProgress = false
		@Published private(set) var errorMessage: String?

		init() {
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.isSearching = $0.isSearching
					self?.safariAdventureUrl = $0.safariAdventureUrl
					self?.savannahAdventureUrl = $0.savannahAdventureUrl
					self?.searchText = $0.searchText
					self?.listItems = $0.listItems
					self?.inProgress = $0.inProgress
					self?.errorMessage = $0.errorMessage
					self?.listItems = $0.listItems
					self?.listItems = $0.listItems
				}
				.store(in: &combineExtensions.cancellables)
		}

		func explorePark(parkID: ParkID) {
			viewModel.onViewAction(action: .ExplorePark(parkId: parkID))
		}

		func toggleSearch(shouldClearSearchText: Bool) {
			viewModel.onViewAction(action: .ToggleSearch(shouldClearSearchText: shouldClearSearchText))
		}

		func updateSearchTextFilterParks(searchQuery: String) {
			viewModel.onViewAction(action: .UpdateSearchTextFilterParks(searchQuery: searchQuery))
		}

		func isAdventurePark(parkId: ParkID) -> Bool {
			parkId == safariAdventureParkID
		}

		func isSavannahPark(parkId: ParkID) -> Bool {
			parkId == savannahParkID
		}
	}
}

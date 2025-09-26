//
//  SelectParkMapView+ViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/23/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

extension SelectParkMapView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel = ViewModelProvider.shared.getSelectParkMapViewModel()
		private var state: StateObserver<SelectParkMapState, SelectParkMapAction>

		@Published private(set) var annotations = [ParkAnnotation]()
		/// The `state.value.selectedPark` value emitted by KMM is disregarded, as there
		/// were difficulties using ObservedObject and Bindings in the `SelectParkMapView` to update `MapView`'s Binding.
		/// Instead a local state `selectedParkAnnotation` is observing UI independent from KMM updates
		@Published var selectedParkAnnotation: ParkAnnotation?
		@Published var shouldSetRegionToUserLocation = false

		init() {
			state = StateObserver(viewModel)

			state.$value
				.map(\.parks)
				.map {
					$0.compactMap { $0 as? SelectParkItem.SelectParkUiModel }
						.map { ParkAnnotation(park: $0) }
				}
				.assign(to: \.annotations, withoutRetaining: self)
				.store(in: &combineExtensions.cancellables)
		}

		func clearSelectedPark() {
			selectedParkAnnotation = nil
		}

		func explorePark(selectedPark: SelectParkItem.SelectParkUiModel) {
			viewModel.onViewAction(action: .ExplorePark(selectedPark: selectedPark))
		}
	}
}

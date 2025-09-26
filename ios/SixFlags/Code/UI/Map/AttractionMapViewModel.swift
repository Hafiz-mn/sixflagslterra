//
//  AttractionMapViewModel.swift
//  SixFlags
//
//  Created by Krishnarjun Dutta on 03/09/25.
//  Copyright © 2025 Six Flags. All rights reserved.
//
import FueledUtilsCombine
import FueledUtilsCore
import SixFlagsKMM
import SwiftUI

extension AttractionMapView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel = ViewModelProvider.shared.getAttractionMapViewModel()
		private var state: StateObserver<AttractionMapState, AttractionMapAction>
		@Published private(set) var mapURL: String?
		init() {
			state = StateObserver(viewModel)
			state.$value.sink { [weak self] in
				self?.mapURL = $0.mapUrl
			}
			.store(in: &combineExtensions.cancellables)
		}
	}
}

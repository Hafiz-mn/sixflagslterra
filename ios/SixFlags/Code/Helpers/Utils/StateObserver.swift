//
//  StateObserver.swift
//  SixFlags
//
//  Created by Ciaran Sloan on 19/12/2022.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import SixFlagsKMM

final class StateObserver<VS: ViewState, VA: ViewAction>: ObservableObject {
	@Published var value: VS

	private var viewModel: SalientViewModel<VS, VA>
	private var isInitialized = false

	init(
		_ viewModel: SalientViewModel<VS, VA>
	) {
		self.value = viewModel.currentState
		self.viewModel = viewModel
		collectState()
	}

	private func collectState() {
		viewModel.state.collect(
			onEach: { [weak self] (updatedValue: VS) in
				// A bit of a hacky workaround for `StateFlow` emitting its current value when
				// a new consumer subscribes. This caused a duplicated emission to the consumer
				// of this `StateObserver` to get the initial value twice - Once when the
				// object is initialized (from the init block) and once when this StateFlow
				// is first collected
				if self?.isInitialized == true {
					self?.value = updatedValue
				} else if self?.isInitialized == false {
					self?.isInitialized = true
				}
			},
			onComplete: { error in
				print(error as Any)
			}
		)
	}

	deinit {
		viewModel.onCleared()
	}
}

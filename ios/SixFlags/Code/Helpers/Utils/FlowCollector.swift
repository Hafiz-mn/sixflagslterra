//
//  FlowCollector.swift
//  SixFlags
//
//  Created by Ciaran Sloan on 19/12/2022.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM

	/**
	 An implementation of Kotlin Flows Collector for swift, ensuring that each value that is emitted
	 via `callback` gets dispatched on the main thread.
	 */
private final class SwiftFlowCollector<T>: FlowCollector {
	private let callback: (T) -> Void

	init(_ block: @escaping (T) -> Void) {
		self.callback = block
	}

	func emit(value: Any?) async throws {
		if let parsed = value as? T {
			DispatchQueue.main.async {
				self.callback(parsed)
			}
		}
	}
}

	/**
	 A small utility extension to simplify the collection of `Flow`s implementing a `FlowCollector`
	 */
extension Flow {
	func collect<T>(
		onEach: @escaping (T) -> Void,
		onComplete: @escaping (Error?) -> Void
	) {
		collect(
			collector: SwiftFlowCollector<T> { item in onEach(item) },
			completionHandler: { error in onComplete(error) }
		)
	}
}

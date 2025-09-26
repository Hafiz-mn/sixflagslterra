//
//  WIPButton.swift
//  SixFlags
//
//  Created by Robert Deans on 3/29/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI
import SwiftyUserDefaults

/// Used for instances where development is still active and no action has been provided.
/// This should help us keep track of buttons that do no have an action, but still present the proper
/// UI to QA and client.
/// Whenever possible we should revert back to `Button` so long as an `action` is guaranteed to exist.
/// It's possible that `WIPButton` could exist in perpetuity within reusable components;
/// this is to ensure that those buttons are tracked on the new flows that may not have actions.
struct WIPButton<Content: View>: View {
	@Environment(\.isEnabled) private var isEnabled

	private let action: (() -> Void)?
	private let label: Content

	init(
		action: (() -> Void)? = nil,
		@ViewBuilder label: @escaping () -> Content
	) {
		self.action = action
		self.label = label()
	}

	var body: some View {
		let displayActionlessButtons = action == nil && Defaults[\.displayActionlessButtons]

		Button(
			action: { action?() },
			label: { label }
		)
		.border(displayActionlessButtons ? Color.red : .clear)
	}
}

extension WIPButton {
	init(_ string: String, action: (() -> Void)? = nil) where Content == Text {
		self.init(action: action, label: { Text(string) })
	}
}

extension DefaultsKeys {
	fileprivate var displayActionlessButtons: DefaultsKey<Bool> { .init("displayActionlessButtons", defaultValue: false) }
}

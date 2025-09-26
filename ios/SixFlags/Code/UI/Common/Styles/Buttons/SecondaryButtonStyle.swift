//
//  SecondaryButtonStyle.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SwiftUI

struct SecondaryButtonStyle: ButtonStyle {
	@Environment(\.isEnabled) private var isEnabled

	private let backgroundColor: Color
	private let foregroundColor: Color
	private let size: ButtonViewModifier.Layout.Size
	private let shouldExpand: Bool
	private let isLoading: Bool

	init(
		backgroundColor: Color = Asset.Colors.tertiaryLight.color,
		foregroundColor: Color = Asset.Colors.navyBlue.color,
		size: ButtonViewModifier.Layout.Size = .large,
		shouldExpand: Bool = true,
		isLoading: Bool = false
	) {
		self.backgroundColor = backgroundColor
		self.foregroundColor = foregroundColor
		self.size = size
		self.shouldExpand = shouldExpand
		self.isLoading = isLoading
	}

	func makeBody(configuration: Self.Configuration) -> some View {
		configuration.label
			.modifier(
				ButtonViewModifier(
					backgroundColor: backgroundColor,
					foregroundColor: foregroundColor,
					size: size,
					isLoading: isLoading,
					isPressed: configuration.isPressed,
					shouldExpand: shouldExpand
				)
			)
	}
}

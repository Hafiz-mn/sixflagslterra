//
//  TertiaryButtonStyle.swift
//  SixFlags
//
//  Created by Robert Deans on 2/23/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct TertiaryButtonStyle: ButtonStyle {
	@Environment(\.isEnabled) private var isEnabled

	private let backgroundColor: Color
	private let foregroundColor: Color
	private let strokeColor: Color
	private let size: ButtonViewModifier.Layout.Size
	private let shouldExpand: Bool
	private let isLoading: Bool

	init(
		backgroundColor: Color = .clear,
		foregroundColor: Color = Asset.Colors.white.color,
		strokeColor: Color = Asset.Colors.white.color,
		size: ButtonViewModifier.Layout.Size = .small,
		shouldExpand: Bool = false,
		isLoading: Bool = false
	) {
		self.backgroundColor = backgroundColor
		self.foregroundColor = foregroundColor
		self.strokeColor = strokeColor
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
					strokeColor: strokeColor,
					size: size,
					isLoading: isLoading,
					isPressed: configuration.isPressed,
					shouldExpand: shouldExpand
				)
			)
	}
}

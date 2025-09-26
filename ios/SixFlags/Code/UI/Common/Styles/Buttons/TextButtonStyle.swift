//
//  TextButtonStyle.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/29/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct TextButtonStyle: ButtonStyle {
	@Environment(\.isEnabled) private var isEnabled

	private let foregroundColor: Color
	private let size: ButtonViewModifier.Layout.Size
	private let isLoading: Bool

	init(
		foregroundColor: Color = Asset.Colors.darkBlue.color,
		size: ButtonViewModifier.Layout.Size = .text,
		isLoading: Bool = false
	) {
		self.foregroundColor = foregroundColor
		self.size = size
		self.isLoading = isLoading
	}

	func makeBody(configuration: Self.Configuration) -> some View {
		configuration.label
			.modifier(
				ButtonViewModifier(
					backgroundColor: .clear,
					foregroundColor: foregroundColor,
					size: size,
					isLoading: isLoading,
					isPressed: configuration.isPressed,
					shouldExpand: false
				)
			)
	}
}

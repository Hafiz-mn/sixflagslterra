//
//  SelectorButton.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/5/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let selectorLineWidth = CGFloat(2)
	static let circleFillSize = CGSize(width: 10, height: 10)
	static let circleSize = CGSize(width: 18, height: 18)
	static let checkBoxSize = CGSize(width: 22, height: 22)
	static let selectorCornerRadius = CGFloat(4)
}

struct SelectorButton: View {
	@Environment(\.isEnabled) private var isEnabled

	enum ButtonType {
		case multi
		case single
	}

	let type: ButtonType
	let selectedState: SelectedState
	let action: () -> Void

	var body: some View {
		switch type {
		case .single:
			Button(
				action: action,
				label: {
					Circle()
						.strokeBorder(
							isEnabled ? Asset.Colors.navyBlue.color : Constants.UI.disabledColor,
							lineWidth: Layout.selectorLineWidth
						)
						.overlay(
								Circle()
									.fill(
										isEnabled
										? selectedState.isSelected ? Asset.Colors.darkBlue.color : .clear
										: Constants.UI.disabledColor
									)
									.frame(size: isEnabled ? Layout.circleFillSize : Layout.circleSize)
						)
						.frame(size: Layout.circleSize)
				}
			)
		case .multi:
			Button(
				action: action,
				label: {
					RoundedRectangle(cornerRadius: Layout.selectorCornerRadius)
						.strokeBorder(
							isEnabled
							? selectedState.isSelected ? .clear : Asset.Colors.black.color
							: Constants.UI.disabledColor,
							lineWidth: Layout.selectorLineWidth
						)
						.background(isEnabled ? .clear : Constants.UI.disabledColor)
						.overlay(
							selectedState.image
								.resizable()
								.foregroundColor(Asset.Colors.white.color)
								.background(Asset.Colors.darkBlue.color)
								.cornerRadius(Layout.selectorCornerRadius)
								.opacity(selectedState.isSelected ? 1 : .zero)
						)
						.frame(size: Layout.checkBoxSize)
				}
			)
		}
	}
}

struct SelectorButton_Previews: PreviewProvider {
	static var previews: some View {
		SelectorButton(type: .multi, selectedState: .part, action: {})
	}
}

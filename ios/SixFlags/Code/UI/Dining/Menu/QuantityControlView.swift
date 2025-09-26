//
//  QuantityControlView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct QuantityControlView: View {
	let size: Size
	let quantityText: String
	let onPlusTap: () -> Void
	let onMinusTap: () -> Void

	var body: some View {
		HStack {
			quantityControlButton(
				image: Asset.Images.Common.minus.image,
				onTapped: onMinusTap
			)
			.accessibilityIdentifier(UiTags.Checkout().DECREASE_QUANTITY)

			Text(quantityText)
				.textStyle(size.textStyle)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.frame(minWidth: size.quantityLabelWidth, alignment: .center)
				.accessibilityIdentifier(UiTags.Checkout().ITEM_QUANTITY)

			quantityControlButton(
				image: Asset.Images.Common.plus.image,
				onTapped: onPlusTap
			)
			.accessibilityIdentifier(UiTags.Checkout().INCREASE_QUANTITY)
		}
	}

	private func quantityControlButton(
		image: Image,
		onTapped: @escaping () -> Void
	) -> some View {
		Button(
			action: onTapped,
			label: {
				image
					.resizable()
					.frame(size: size.iconSize)
					.foregroundColor(Asset.Colors.navyBlue.color)
					.frame(size: size.quantityControlSize)
					.background(Asset.Colors.tertiaryLight.color)
					.cornerRadius()
			}
		)
	}
}

struct QuantityControlView_Previews: PreviewProvider {
	static var previews: some View {
		QuantityControlView(size: .small, quantityText: "1", onPlusTap: {}, onMinusTap: {})
	}
}

extension QuantityControlView {
	enum Size {
		case large
		case small

		var iconSize: CGSize {
			switch self {
			case .large:
				return Constants.UI.buttonIconSize
			case .small:
				return CGSize(width: 17, height: 17)
			}
		}

		var quantityControlSize: CGSize {
			switch self {
			case .large:
				return CGSize(width: 40, height: 40)
			case .small:
				return CGSize(width: 28, height: 28)
			}
		}

		var quantityLabelWidth: CGFloat {
			switch self {
			case .large:
				return CGFloat(92)

			case .small:
				return CGFloat(23)
			}
		}

		var textStyle: TextStyle {
			switch self {
			case .large:
				return .header3
			case .small:
				return .buttonLarge
			}
		}
	}
}

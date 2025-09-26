//
//  BagItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/17/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct BagItemView: View {
	@Environment(\.isEnabled) private var isEnabled

	let item: BagItemUiModel
	let onPlusTap: (() -> Void)?
	let onMinusTap: (() -> Void)?
	let onEditTap: (() -> Void)?

	init(
		item: BagItemUiModel,
		onPlusTap: (() -> Void)? = nil,
		onMinusTap: (() -> Void)? = nil,
		onEditTap: (() -> Void)? = nil
	) {
		self.item = item
		self.onPlusTap = onPlusTap
		self.onMinusTap = onMinusTap
		self.onEditTap = onEditTap
	}

	var body: some View {
		VStack(spacing: .zero) {
			VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
				HStack(alignment: .top, spacing: Constants.UI.Padding.small) {
					if let onEditTap {
						Button(
							action: onEditTap,
							label: {
								Text(item.title)
									.textStyle(.bodySemiBold)
									.foregroundColor(Asset.Colors.darkBlue.color)
									.multilineTextAlignment(.leading)
							}
						)
						.opacity(isEnabled ? 1 : 0.5)
					} else {
						Text(item.title)
							.textStyle(.bodySemiBold)
							.foregroundColor(Asset.Colors.black.color)
							.multilineTextAlignment(.leading)
					}

					Spacer()
					Text(item.price)
						.textStyle(.bodySemiBold)
						.foregroundColor(Asset.Colors.black.color)
						.accessibilityIdentifier(UiTags.Checkout().ITEM_SUBTOTAL)
				}

				ForEach(item.captions, id: \.self) { caption in
					Text(caption)
						.textStyle(.smallBody)
						.foregroundColor(Asset.Colors.tertiary.color)
						.accessibilityIdentifier(UiTags.Checkout().ITEM_ADD_ONS)
				}

				if let diningPlanText = item.diningPlanText {
					TagView(
						text: diningPlanText,
						image: Asset.Images.Passes.Coupons.Icons.dining.image,
						foregroundColor: Asset.Colors.darkGreen.color,
						backgroundColor: Asset.Colors.Pastel.green.color
					)
				}
			}
			.frame(maxWidth: .infinity, alignment: .leading)
			.padding(.vertical, Constants.UI.Padding.default)

			if let onPlusTap, let onMinusTap, let onEditTap {
				HStack {
					QuantityControlView(
						size: .small,
						quantityText: item.quantity.string,
						onPlusTap: onPlusTap,
						onMinusTap: onMinusTap
					)
					.opacity(isEnabled ? 1 : 0.5)

					Spacer()

					Button(Localizable.Checkout.Edit.label, action: onEditTap)
						.buttonStyle(SecondaryButtonStyle(size: .small, shouldExpand: false))
						.accessibilityIdentifier(UiTags.Checkout().EDIT_CART)
				}
				.padding(.bottom, Constants.UI.Padding.default)
			}

			Separator()
		}
		.accessibilityElement(children: .contain)
		.accessibilityIdentifier(UiTags.Checkout().CART_ITEM)
	}
}

struct BagItemView_Previews: PreviewProvider {
	static var previews: some View {
		BagItemView(item: .mock, onPlusTap: {}, onMinusTap: {}, onEditTap: {})
	}
}

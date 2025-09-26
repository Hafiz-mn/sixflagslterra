//
//  MenuItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/29/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let height = CGFloat(96)
	static let imageSize = CGSize(width: height, height: height)
}
struct MenuItemView: View {
	let model: MenuUiModel.MenuItemUiModelRichItemUiModel

	var body: some View {
		HStack(alignment: .top, spacing: Constants.UI.Padding.large) {
			KFImage(URL(string: model.thumbnailUrl))
				.placeholder(shouldExpand: true)
				.resizable()
				.scaledToFillContentShape()
				.frame(size: Layout.imageSize)
				.cornerRadius(Constants.UI.cornerRadius)
				.accessibilityIdentifier(UiTags.Dining().MENU_IMAGE)

			VStack(alignment: .leading, spacing: .zero) {
				Text(model.title)
					.textStyle(.smallBodySemiBold)
					.multilineTextAlignment(.leading)
					.foregroundColor(Asset.Colors.black.color)
					.accessibilityIdentifier(UiTags.Dining().MENU_TITLE)

				Text(model.calorieText)
					.textStyle(.smallBody)
					.foregroundColor(Asset.Colors.tertiary.color)
					.accessibilityIdentifier(UiTags.Dining().MENU_CALORIES)

				Spacer()
				HStack {
					Text(model.priceText)
						.textStyle(.subtitle5)
						.foregroundColor(Asset.Colors.black.color)
						.accessibilityIdentifier(UiTags.Dining().MENU_PRICE)

					Spacer()
					if let diningPlanText = model.diningPlanText {
						TagView(
							text: diningPlanText,
							image: Asset.Images.Passes.Coupons.Icons.dining.image,
							foregroundColor: Asset.Colors.darkGreen.color,
							backgroundColor: Asset.Colors.Pastel.green.color
						)
						.accessibilityIdentifier(UiTags.Dining().MENU_DINING_PASS)
					}
				}
			}
		}
		.frame(height: Layout.height)
		.padding(.vertical, Constants.UI.Padding.default)
		.accessibilityElement(children: .contain)
		.accessibilityIdentifier(UiTags.Dining().RESTAURANT_MENU_ITEM)
	}
}

struct MenuItemView_Previews: PreviewProvider {
	static var previews: some View {
		MenuItemView(model: .mock)
			.padding()
	}
}

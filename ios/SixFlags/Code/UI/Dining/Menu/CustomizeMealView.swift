//
//  CustomizeMealView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let itemFont = Font.custom(TextStyle.FontName.regular.rawValue, size: 16)
}

struct CustomizeMealView: View {
	@Environment(\.dismiss) private var dismiss
	@StateObject private var viewModel: ViewModel

	init(itemID: MenuItemID) {
		_viewModel = StateObject(wrappedValue: ViewModel(itemID: itemID))
	}

	var body: some View {
		ScrollView {
			VStack(spacing: Constants.UI.Padding.extraLarge) {
				Text(Localizable.MenuDetail.Action.customize)
					.textStyle(.header5)
					.foregroundColor(Asset.Colors.black.color)
					.padding(.bottom, Constants.UI.Padding.large)
					.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)

				Text(Localizable.MenuDetail.Customize.sectionHeader)
					.textStyle(.bodySemiBold)
					.foregroundColor(Asset.Colors.black.color)
					.frame(maxWidth: .infinity, alignment: .leading)

				itemList

				Button(Localizable.MenuDetail.Customize.actionText) {
					viewModel.update()
					dismiss()
				}
				.buttonStyle(PrimaryButtonStyle())
				.accessibilityIdentifier(UiTags.MenuItem().CUSTOMIZE_MEAL_UPDATE)
				.padding(.bottom, Constants.UI.Padding.default)
			}
			.padding(.horizontal, Constants.UI.Padding.default)
			.padding(.top, Constants.UI.Padding.extraLarge)
		}
	}

	private var itemList: some View {
		ForEach(viewModel.items, id: \.self) { item in
			VStack(spacing: .zero) {
				HStack(spacing: Constants.UI.Padding.small) {
					Text(item.title)
						.font(Layout.itemFont)
						.foregroundColor(Asset.Colors.black.color)
						.accessibilityIdentifier(UiTags.MenuItem().CUSTOMIZE_MEAL_ITEM_TITLE)

					Spacer()

					Text(item.calories)
						.textStyle(.body)
						.foregroundColor(Asset.Colors.black.color.opacity(0.5))
						.accessibilityIdentifier(UiTags.MenuItem().CUSTOMIZE_MEAL_ITEM_CALORIE)

					SelectorButton(
						type: .multi,
						selectedState: item.isSelected.selectedState
					) {
						viewModel.toggleItem(itemID: item.id)
					}
					.accessibilityIdentifier(UiTags.MenuItem().CUSTOMIZE_MEAL_CHECKBOX)
				}
				.accessibilityElement(children: .combine)
				.accessibilityIdentifier(UiTags.MenuItem().CUSTOMIZE_MEAL_ITEM)
				.padding(.vertical, Constants.UI.Padding.large)

				Separator()
			}
		}
	}
}

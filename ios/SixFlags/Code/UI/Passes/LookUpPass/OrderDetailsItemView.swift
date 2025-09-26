//
//  OrderDetailsItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/3/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let spacing = CGFloat(4)
	static let parkNameFont = Font.custom(TextStyle.FontName.regular.rawValue, size: 12)
}

struct OrderDetailsItemView: View {
	let orderItem: OrderItemUiModel
	let addAction: (String) -> Void

	var body: some View {
		HStack(alignment: .center, spacing: Layout.spacing) {
			VStack(alignment: .leading, spacing: Layout.spacing) {
				Text(orderItem.name)
					.textStyle(.bodySemiBold)

				Text(orderItem.parkName)
					.font(Layout.parkNameFont)
			}
			.foregroundColor(Asset.Colors.black.color)
			.frame(maxWidth: .infinity, alignment: .leading)

			Button(
				orderItem.isAlreadyAdded ? Localizable.OrderDetails.Added.label : Localizable.OrderDetails.Add.label,
				action: { addAction(orderItem.folioId) }
			)
			.buttonStyle(
				PrimaryButtonStyle(
					backgroundColor: orderItem.isAlreadyAdded ? Asset.Colors.darkBlue.color : Asset.Colors.navyBlue.color,
					size: .small,
					shouldExpand: false
				)
			)
			.disabled(orderItem.isAlreadyAdded)
		}
		.padding(Constants.UI.Padding.large)
		.background(Asset.Colors.white.color)
		.cornerRadius(Constants.UI.cornerRadius)
		.shadow()
		.accessibilityElement(children: .ignore)
		.accessibilityIdentifier(UiTags.UploadPass().PASS_ITEM)
	}
}

struct OrderDetailsItemView_Previews: PreviewProvider {
	static var previews: some View {
		VStack {
			OrderDetailsItemView(
				orderItem: .init(
					folioId: "",
					name: "One day admission ticket for $29.99",
					homeParkId: 1,
					parkName: "Six Flags Magic Mountain",
					isAlreadyAdded: false
				),
				addAction: { _ in }
			)
			OrderDetailsItemView(
				orderItem: .init(
					folioId: "",
					name: "One day admission ticket for $29.99",
					homeParkId: 2,
					parkName: "Six Flags Magic Mountain",
					isAlreadyAdded: true
				),
				addAction: { _ in }
			)
		}
		.padding(.horizontal, Constants.UI.Padding.default)
	}
}

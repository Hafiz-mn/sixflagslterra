//
//  LookUpPassItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/3/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let iconSize = CGSize(width: 32, height: 32)
	static let circleSize = CGSize(width: 64, height: 64)
	static let circleOpacity = CGFloat(0.1)
	static let spacing = CGFloat(11)
	static let textSpacing = CGFloat(4)
	static let orderNumberFont = Font.custom(TextStyle.FontName.regular.rawValue, size: 12)
}

struct LookUpPassItemView: View {
	let date: String
	let orderNumber: String

	var body: some View {
		HStack(alignment: .center, spacing: Layout.spacing) {
			Circle()
				.fill(Asset.Colors.navyBlue.color)
				.opacity(Layout.circleOpacity)
				.overlay(
					Image(Asset.Images.Home.Tab.passes.name)
						.resizable()
						.frame(size: Layout.iconSize)
						.foregroundColor(Asset.Colors.navyBlue.color)
				)
				.frame(size: Layout.circleSize)

			VStack(alignment: .leading, spacing: Layout.textSpacing) {
				Text(date)
					.textStyle(.bodySemiBold)
					.accessibilityIdentifier(UiTags.UploadPass().PASS_NAME)

				Text(orderNumber)
					.font(Layout.orderNumberFont)
			}
			.foregroundColor(Asset.Colors.black.color)
			.frame(maxWidth: .infinity, alignment: .leading)

			Image(Asset.Images.Common.chevronRight.name)
				.resizable()
				.frame(size: Constants.UI.buttonIconSize)
				.foregroundColor(Asset.Colors.navyBlue.color)
		}
		.padding(Constants.UI.Padding.small)
		.background(Asset.Colors.white.color)
		.cornerRadius(Constants.UI.cornerRadius)
		.shadow()
		.accessibilityElement(children: .ignore)
		.accessibilityIdentifier(UiTags.UploadPass().PASS_ITEM)
	}
}

extension LookUpPassItemView {
	init(order: OrderUiModel) {
		self.init(
			date: order.date,
			orderNumber: order.number
		)
	}
}

struct LookUpPassItemView_Previews: PreviewProvider {
	static var previews: some View {
		VStack {
			LookUpPassItemView(date: "Jan 25, 2021", orderNumber: "123456")
			LookUpPassItemView(date: "Jan 25, 2021", orderNumber: "123456")
		}
		.padding(.horizontal, Constants.UI.Padding.default)
	}
}

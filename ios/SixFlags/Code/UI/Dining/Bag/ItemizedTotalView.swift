//
//  ItemizedTotalView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/20/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let captionFont = Font.custom(TextStyle.FontName.regular.rawValue, size: 14)
}

struct ItemizedTotalView: View {
	private let orderTotals: OrderTotalUiModel
	private let retryAction: (() -> Void)?

	init(orderTotals: OrderTotalUiModel, retryAction: (() -> Void)? = nil) {
		self.orderTotals = orderTotals
		self.retryAction = retryAction
	}

	var body: some View {
		VStack(spacing: Constants.UI.Padding.default) {
			if orderTotals.inProgress {
				SpinningLoaderView()
					.frame(maxWidth: .infinity, alignment: .center)
			} else if let error = orderTotals.error {
				ErrorView(errorMessage: error, tryAgainAction: retryAction)
					.padding(.vertical, Constants.UI.Padding.extraLarge)
			} else {
				VStack(spacing: Constants.UI.Padding.small) {
					ForEach(orderTotals.lines, id: \.self) { line in
						OrderTotalItemView(
							item: line.label,
							price: line.value
						)
						.accessibilityIdentifier(line.valueUiTag)

						ForEach(line.captions, id: \.self) {
							Text($0)
								.font(Layout.captionFont)
								.foregroundColor(Asset.Colors.tertiary.color)
								.frame(maxWidth: .infinity, alignment: .leading)
								.padding(.leading, Constants.UI.Padding.small)
						}
					}
				}
				Separator()
				OrderTotalItemView(
					item: Localizable.Checkout.Total.label,
					price: orderTotals.grandTotalText,
					size: .large
				)
				.accessibilityIdentifier(UiTags.Checkout().GRAND_TOTAL)
			}
		}
		.padding(.vertical, Constants.UI.Padding.extraLarge)
	}
}

struct ItemizedTotalView_Previews: PreviewProvider {
	static var previews: some View {
		ItemizedTotalView(orderTotals: .mock, retryAction: {})
			.padding()
	}
}

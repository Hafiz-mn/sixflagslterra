//
//  ErrorView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/27/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

private enum Layout {
	static let backgroundColor = Color(#colorLiteral(red: 0.9725490196, green: 0.9058823529, blue: 0.9098039216, alpha: 1))
	static let iconSize = CGSize(width: 20, height: 20)
}
struct ErrorView: View {
	let errorMessage: String
	let isToast: Bool
	let tryAgainAction: (() -> Void)?

	init(
		errorMessage: String,
		isToast: Bool = true,
		tryAgainAction: (() -> Void)? = nil
	) {
		self.errorMessage = errorMessage
		self.isToast = isToast
		self.tryAgainAction = tryAgainAction
	}

	var body: some View {
		if isToast {
			HStack(alignment: .center, spacing: Constants.UI.Padding.small) {
				Image(Asset.Images.Common.alert.name)
					.resizable()
					.frame(size: Layout.iconSize)
				Text(errorMessage)
					.textStyle(.buttonLarge)
					.fixedSize(horizontal: false, vertical: true)
				Spacer()

				if let tryAgainAction {
					Button(
						action: tryAgainAction,
						label: {
							Text(Localizable.Error.Loading.action)
								.underline()
								.textStyle(.buttonSmall)
						}
					)
				}
			}
			.foregroundColor(Asset.Colors.tertiaryRed.color)
			.padding(Constants.UI.Padding.default)
			.background(Layout.backgroundColor)
			.cornerRadius(Constants.UI.cornerRadius)
		} else {
			HStack(spacing: Constants.UI.Padding.small) {
				Asset.Images.Common.alertFilled.image
					.resizable()
					.frame(size: Constants.UI.buttonIconSize)
				Text(errorMessage)
					.textStyle(.smallBodySemiBold)
			}
			.foregroundColor(Asset.Colors.tertiaryRed.color)
		}
	}
}

struct ErrorView_Previews: PreviewProvider {
	static var previews: some View {
		ErrorView(errorMessage: "Couldn't load data", tryAgainAction: {})
	}
}

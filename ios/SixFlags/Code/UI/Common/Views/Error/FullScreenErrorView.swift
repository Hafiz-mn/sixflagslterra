//
//  FullScreenErrorView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/28/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct FullScreenErrorView: View {
	private let title: String?
	private let caption: String
	private let showIcon: Bool
	private let tryAgainAction: (() -> Void)?
	private let buttonTitle: String?

	init(
		title: String? = Localizable.General.error,
		caption: String,
		showIcon: Bool = true,
		buttonTitle: String? = nil,
		tryAgainAction: (() -> Void)? = nil
	) {
		self.title = title
		self.caption = caption
		self.showIcon = showIcon
		self.buttonTitle = buttonTitle
		self.tryAgainAction = tryAgainAction
	}

	var body: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			if showIcon {
				Asset.Images.Common.alertTriangle.image
					.frame(size: Constants.UI.buttonIconSize)
					.foregroundColor(Asset.Colors.tertiary.color)
			}
			if let title {
				Text(title)
					.textStyle(.header5)
					.foregroundColor(Asset.Colors.black.color)
			}
			Text(caption)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.tertiary.color)
				.multilineTextAlignment(.center)

			if let tryAgainAction {
				Button(
					buttonTitle ?? Localizable.Error.Loading.action,
					action: tryAgainAction
				)
				.buttonStyle(SecondaryButtonStyle(size: .small, shouldExpand: false))
			}
		}
		.frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
		.padding(.horizontal, Constants.UI.Padding.default)
	}
}

struct FullScreenErrorView_Previews: PreviewProvider {
	static var previews: some View {
		FullScreenErrorView(caption: "Please try again", tryAgainAction: {})
	}
}

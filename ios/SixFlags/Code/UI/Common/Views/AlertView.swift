//
//  AlertView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

private enum Layout {
	static let closeButtonSize = CGSize(width: 32, height: 32)
}

struct AlertView: View {
	private let title: String
	private let isLargeTitle: Bool
	private let message: String?
	private let primaryCTATitle: String
	private let primaryCTAAction: () -> Void
	private let primaryCTATag: String
	private let secondaryCTATitle: String?
	private let secondaryCTAAction: (() -> Void)?
	private let secondaryCTATag: String
	private let closeAction: (() -> Void)?

	init(
		title: String,
		isLargeTitle: Bool = true,
		message: String? = nil,
		primaryCTATitle: String,
		primaryCTAAction: @escaping () -> Void,
		primaryCTATag: String = "",
		secondaryCTATitle: String? = nil,
		secondaryCTAAction: (() -> Void)? = nil,
		secondaryCTATag: String = "",
		closeAction: (() -> Void)? = nil
	) {
		self.title = title
		self.isLargeTitle = isLargeTitle
		self.message = message
		self.primaryCTATitle = primaryCTATitle
		self.primaryCTAAction = primaryCTAAction
		self.primaryCTATag = primaryCTATag
		self.secondaryCTATitle = secondaryCTATitle
		self.secondaryCTAAction = secondaryCTAAction
		self.secondaryCTATag = secondaryCTATag
		self.closeAction = closeAction
	}

	var body: some View {
		VStack {
			Spacer()

			VStack(alignment: .center, spacing: Constants.UI.Padding.small) {
				if let closeAction {
					Button(
						action: closeAction,
						label: {
							Asset.Images.Common.close.image
								.resizable()
								.frame(size: Constants.UI.buttonIconSize)
								.frame(size: Layout.closeButtonSize)
								.background(Asset.Colors.tertiaryLight.color)
								.cornerRadius()
								.padding(.top, -Constants.UI.Padding.small)
								.padding(.trailing, -Constants.UI.Padding.small)
						}
					)
					.frame(maxWidth: .infinity, alignment: .trailing)
				} else {
					Spacer()
						.frame(size: Layout.closeButtonSize)
				}

				VStack(spacing: Constants.UI.Padding.small) {
					Text(title)
						.textStyle(isLargeTitle ? .header5 : .subtitle5)
						.foregroundColor(Asset.Colors.black.color)
						.multilineTextAlignment(.center)

					if let message {
						Text(message)
							.textStyle(.bodySemiBold)
							.multilineTextAlignment(.center)
							.foregroundColor(Asset.Colors.tertiary.color)
					}
				}
				.padding(.bottom, Constants.UI.Padding.default)

				Button(primaryCTATitle, action: primaryCTAAction)
					.buttonStyle(PrimaryButtonStyle())
					.accessibilityIdentifier(primaryCTATag)

				if let secondaryCTATitle, let secondaryCTAAction {
					Button(secondaryCTATitle, action: secondaryCTAAction)
						.buttonStyle(SecondaryButtonStyle())
						.accessibilityIdentifier(secondaryCTATag)
				}
			}
			.padding(Constants.UI.Padding.large)
			.background(Asset.Colors.white.color)
			.cornerRadius(Constants.UI.cornerRadius)
			.padding(.horizontal, Constants.UI.Padding.default)

			Spacer()
		}
		.background(Asset.Colors.black.color.opacity(0.5).ignoresSafeArea(.all))
		.zIndex(1)
		.transition(.opacity)
	}
}

struct AlertView_Previews: PreviewProvider {
	static var previews: some View {
		AlertView(
			title: "Remove Item?",
			message: Localizable.RestaurantMenu.Alert.clearBagMessage,
			primaryCTATitle: "Remove",
			primaryCTAAction: {},
			secondaryCTATitle: "Cancel",
			secondaryCTAAction: {},
			closeAction: {}
		)
	}
}

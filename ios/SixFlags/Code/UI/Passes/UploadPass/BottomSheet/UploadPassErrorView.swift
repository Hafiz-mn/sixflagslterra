//
//  UploadPassErrorView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/2/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let errorImageSize = CGSize(width: 56, height: 56)
	static let textSpacing = CGFloat(6)
}

struct UploadPassErrorView: View {
	let errorText: String
	let purchasePassAction: () -> Void
	let tryAgainAction: () -> Void
	let contactAction: (() -> Void)?

	var body: some View {
		VStack(spacing: .zero) {
			Spacer()

			Image(Asset.Images.Common.error.name)
				.resizable()
				.frame(size: Layout.errorImageSize)
				.padding(.bottom, Constants.UI.Padding.small)
				.accessibilityIdentifier(UiTags.UploadPass().PASS_STATUS_MESSAGE)

			Text(Localizable.General.error)
				.textStyle(.header5)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.padding(.bottom, Layout.textSpacing)

			Text(errorText)
				.textStyle(.smallBody)
				.foregroundColor(Asset.Colors.tertiary.color)
				.multilineTextAlignment(.center)
				.padding(.horizontal, Constants.UI.Padding.default)

			Spacer()

			Button(Localizable.ScanPass.Action.purchasePass, action: purchasePassAction)
				.buttonStyle(SecondaryButtonStyle())
				.padding(.bottom, Constants.UI.Padding.small)

			Button(Localizable.ScanPass.Action.tryAgain, action: tryAgainAction)
				.buttonStyle(PrimaryButtonStyle())
				.padding(.bottom, Constants.UI.Padding.extraLarge)

			if let contactAction {
				TextPromptFooter(
					prompt: Localizable.ScanPass.Content.havingIssues,
					buttonText: Localizable.ScanPass.Content.guestServices,
					action: contactAction
				)
			}
		}
	}
}

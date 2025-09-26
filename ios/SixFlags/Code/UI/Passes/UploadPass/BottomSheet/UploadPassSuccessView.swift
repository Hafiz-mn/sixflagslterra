//
//  UploadPassSuccessView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/2/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let successImageSize = CGSize(width: 136, height: 136)
	static let successImagePadding = CGFloat(32)
	static let textSpacing = CGFloat(6)
}

struct UploadPassSuccessView: View {
	let ticketName: TicketName
	let addPassAction: () -> Void
	let continueToParkAction: () -> Void
	let contactAction: (() -> Void)?

	var body: some View {
		VStack(spacing: .zero) {
			Spacer()

			Image(Asset.Images.Common.confirmation.name)
				.resizable()
				.frame(size: Layout.successImageSize)
				.padding(.bottom, Layout.successImagePadding)

			Text(ticketName)
				.textStyle(.header4)
				.multilineTextAlignment(.center)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.padding(.bottom, Layout.textSpacing)

			Text(Localizable.ScanPass.Content.hasBeenAdded)
				.textStyle(.smallBody)
				.foregroundColor(Asset.Colors.navyBlue.color)

			Spacer()

			Button(Localizable.ScanPass.Action.addPass, action: addPassAction)
				.buttonStyle(SecondaryButtonStyle())
				.padding(.bottom, Constants.UI.Padding.small)

			Button(Localizable.ScanPass.Action.continue, action: continueToParkAction)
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

//
//  UploadPassNameInputView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/2/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let nameInputTopPadding = CGFloat(40)
	static let nameInputTextBottomPadding = CGFloat(32)
	static let textSpacing = CGFloat(6)
	static let disabledOpacity = CGFloat(0.5)
}

struct UploadPassNameInputView: View {
	let inProgress: Bool
	let confirmPassAction: (String) -> Void
	let lookUpPassAction: () -> Void

	@State private var nameInput: String = ""

	var body: some View {
		VStack(spacing: .zero) {
			Spacer()
				.frame(maxHeight: Layout.nameInputTopPadding)

			Text(Localizable.ScanPass.Content.confirmNameText)
				.textStyle(.body)
				.foregroundColor(Asset.Colors.tertiary.color)
				.frame(maxWidth: .infinity, alignment: .leading)
				.layoutPriority(1)

			Spacer()
				.frame(maxHeight: Layout.nameInputTextBottomPadding)

			DefaultTextField(
				text: $nameInput,
				textFieldType: .name,
				headerLabel: Localizable.ScanPass.Input.lastNameHint
			)
			.disabled(inProgress)
			.opacity(inProgress ? Layout.disabledOpacity : 1)
			.layoutPriority(1)

			Spacer()

			Button(Localizable.ScanPass.Action.confirmPass) {
				UIApplication.shared.dismissKeyboard()
				confirmPassAction(nameInput)
			}
			.buttonStyle(PrimaryButtonStyle(isLoading: inProgress))
			.disabled(inProgress)
			.padding(.vertical, Constants.UI.Padding.extraLarge)

			TextPromptFooter(
				prompt: Localizable.ScanPass.Content.cantFindInformation,
				buttonText: Localizable.ScanPass.Content.lookupPass,
				action: lookUpPassAction
			)
		}
	}
}

struct UploadPassNameInputView_Previews: PreviewProvider {
	static var previews: some View {
		UploadPassNameInputView(inProgress: true, confirmPassAction: { _ in }, lookUpPassAction: {})
			.previewLayout(.sizeThatFits)
		UploadPassNameInputView(inProgress: false, confirmPassAction: { _ in }, lookUpPassAction: {})
			.previewLayout(.sizeThatFits)
	}
}

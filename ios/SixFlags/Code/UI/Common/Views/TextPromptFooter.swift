//
//  TextPromptFooter.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/3/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct TextPromptFooter: View {
	let prompt: String
	let foregroundColor: Color
	let buttonText: String
	let action: () -> Void

	init(
		prompt: String,
		foregroundColor: Color = Asset.Colors.black.color,
		buttonText: String,
		action: @escaping () -> Void
	) {
		self.prompt = prompt
		self.foregroundColor = foregroundColor
		self.buttonText = buttonText
		self.action = action
	}

	var body: some View {
		HStack {
			Text(prompt)
				.textStyle(.smallBody)
				.foregroundColor(foregroundColor)
			Button(
				action: action,
				label: {
					Text(buttonText)
						.underline()
						.textStyle(.smallBody)
						.foregroundColor(foregroundColor == Asset.Colors.white.color ? foregroundColor : Asset.Colors.darkBlue.color)
				}
			)
		}
		.padding(.bottom, Constants.UI.Padding.screenBottom)
	}
}

struct TextPromptFooter_Previews: PreviewProvider {
	static var previews: some View {
		TextPromptFooter(
			prompt: Localizable.ScanPass.Content.cantFindBarcode,
			buttonText: Localizable.ScanPass.Content.lookupPass,
			action: {}
		)
	}
}

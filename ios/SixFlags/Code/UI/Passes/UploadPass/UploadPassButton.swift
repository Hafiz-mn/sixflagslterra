//
//  UploadPassButton.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/28/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct UploadPassButton: View {
	let action: () -> Void

	var body: some View {
		Button(
			action: action,
			label: {
				Label(
					title: { Text(Localizable.General.uploadPass) },
					icon: {
						Asset.Images.Common.ticket.image
							.resizable()
							.frame(size: Constants.UI.buttonIconSize)
					}
				)
			}
		)
		.buttonStyle(PrimaryButtonStyle())
		.accessibilityIdentifier(UiTags.Home().UPLOAD_PASS_CTA)
	}
}

struct UploadPassButton_Previews: PreviewProvider {
	static var previews: some View {
		UploadPassButton(action: {})
	}
}

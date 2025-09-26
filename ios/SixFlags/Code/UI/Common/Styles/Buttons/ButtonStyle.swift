//
//  ButtonStyle.swift
//  SixFlags
//
//  Created by Robert Deans on 2/23/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct ButtonStyle_Previews: PreviewProvider {
	static var previews: some View {
		VStack(alignment: .center, spacing: Constants.UI.Padding.large) {
			Button("TextButtonStyle") {}
				.buttonStyle(TextButtonStyle())
			Button("DefaultButtonStyle") {}
				.buttonStyle(DefaultButtonStyle())
			Button("PrimaryButtonStyle") {}
				.buttonStyle(PrimaryButtonStyle())
			Button("") {}
				.buttonStyle(PrimaryButtonStyle(isLoading: true))
			Button("SecondaryButtonStyle") {}
				.buttonStyle(SecondaryButtonStyle())
			Button("") {}
				.buttonStyle(SecondaryButtonStyle(isLoading: true))
			Button("TertiaryButtonStyle") {}
				.buttonStyle(TertiaryButtonStyle())
			Button("") {}
				.buttonStyle(TertiaryButtonStyle(isLoading: true))
		}
		.padding()
		.previewLayout(.sizeThatFits)
		.background(Color.gray)
	}
}

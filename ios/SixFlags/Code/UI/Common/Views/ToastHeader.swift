//
//  ToastHeader.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/13/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct ToastHeader<LeadingView: View, TextContent: View, TrailingButton: View>: View {
	let leadingView: () -> LeadingView
	let backgroundColor: Color
	let trailingButton: () -> TrailingButton
	let textContentView: () -> TextContent

	init(
		@ViewBuilder leadingView: @escaping () -> LeadingView = { EmptyView() },
		backgroundColor: Color = Asset.Colors.tertiaryLight.color,
		@ViewBuilder trailingButton: @escaping () -> TrailingButton = { EmptyView() },
		@ViewBuilder textContentView: @escaping () -> TextContent
	) {
		self.leadingView = leadingView
		self.backgroundColor = backgroundColor
		self.trailingButton = trailingButton
		self.textContentView = textContentView
	}

	var body: some View {
		HStack(alignment: .center, spacing: Constants.UI.Padding.large) {
			leadingView()
			textContentView()
				.font(TextStyle.buttonLarge.font)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.frame(maxWidth: .infinity, alignment: .leading)
			trailingButton()
		}
		.padding(Constants.UI.Padding.large)
		.background(backgroundColor)
		.cornerRadius(Constants.UI.cornerRadius)
	}
}

struct LocationServiceHeader_Previews: PreviewProvider {
	static var previews: some View {
		ToastHeader(
			leadingView: {
				Asset.Images.Common.mapPinFilled.image
			},
			trailingButton: {
				Button(
					action: {},
					label: { Image(Asset.Images.Common.close.name) }
				)
			},
			textContentView: {
				Group {
					Text(Localizable.AwayFromPark.LocationServiceHeader.partOne)
						.foregroundColor(Asset.Colors.darkBlue.color)
					+ Text(Localizable.AwayFromPark.LocationServiceHeader.partTwo)
						.foregroundColor(Asset.Colors.navyBlue.color)
				}
			}
		)
	}
}

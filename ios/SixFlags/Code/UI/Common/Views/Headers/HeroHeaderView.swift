//
//  HeroHeaderView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/7/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct HeroHeaderView<ContentView: View>: View {
	private let title: String
	private let caption: String
	private let foregroundColor: Color
	private let backgroundColor: Color
	private let contentView: ContentView

	init(
		title: String,
		caption: String,
		foregroundColor: Color = Asset.Colors.white.color,
		backgroundColor: Color = Constants.UI.NavigationBar.backgroundColor,
		@ViewBuilder contentView: @escaping () -> ContentView = { EmptyView() }
	) {
		self.title = title
		self.caption = caption
		self.foregroundColor = foregroundColor
		self.backgroundColor = backgroundColor
		self.contentView = contentView()
	}

	var body: some View {
		VStack(spacing: Constants.UI.Padding.extraLarge) {
			VStack(spacing: Constants.UI.Padding.small) {
				Text(caption)
					.textStyle(.header6)
					.frame(maxWidth: .infinity, alignment: .leading)
					.accessibilityIdentifier(UiTags.Common().HEADER_SUBTITLE)
				Text(title)
					.textStyle(.header4)
					.frame(maxWidth: .infinity, alignment: .leading)
			}
			contentView
		}
		.padding(.top, Constants.UI.Padding.small)
		.padding(.bottom, Constants.UI.Padding.extraLarge)
		.padding(.horizontal, Constants.UI.Padding.default)
		.background(backgroundColor)
		.foregroundColor(foregroundColor)
		.homeComponentModifier(isEndBlock: true)
	}
}

struct ScrollableHeaderView_Previews: PreviewProvider {
	static var previews: some View {
		HeroHeaderView(
			title: Localizable.AwayFromPark.Header.title,
			caption: Localizable.Home.Header.caption.uppercased(),
			contentView: { UploadPassButton(action: {}) }
		)
	}
}

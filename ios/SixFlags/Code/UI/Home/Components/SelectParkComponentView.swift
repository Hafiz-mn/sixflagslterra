//
//  SelectParkComponentView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let imageSize = CGSize(width: 78, height: 78)
	static let textSpacing = CGFloat(2)
	static let captionOpacity = CGFloat(0.8)
	static let spacing = Constants.UI.Padding.large
	static let contentPadding = Constants.UI.Padding.default
}

struct SelectParkComponentView: View {
	let selectPark: AwayFromParkContent.SelectParkComponent
	let selectParkAction: () -> Void

	var body: some View {
		VStack(alignment: .leading, spacing: .zero) {
			HomeSectionHeaderView(title: Localizable.AwayFromPark.SelectParkContent.header)
			selectParkButton
		}
		.homeComponentModifier(isStartBlock: selectPark.isStartBlock, isEndBlock: selectPark.isEndBlock)
	}

	private var selectParkButton: some View {
		Button(
			action: selectParkAction,
			label: {
				HStack(alignment: .center, spacing: Layout.spacing) {
					image
					textContent
					Spacer()
					chevronIcon
				}
			}
		)
		.foregroundColor(Asset.Colors.white.color)
		.padding(Layout.contentPadding)
		.background(Asset.Colors.darkBlue.color)
		.cornerRadius(Constants.UI.cornerRadius)
		.padding([.leading, .trailing, .bottom], Constants.UI.Padding.default)
		.accessibilityIdentifier(UiTags.Home().AFP_SELECT_PARK)
	}

	private var image: some View {
		Image(Asset.Images.Home.selectPark.name)
			.frame(size: Layout.imageSize)
			.cornerRadius(Constants.UI.cornerRadius)
			.shadow()
	}

	private var textContent: some View {
		VStack(alignment: .leading, spacing: Layout.textSpacing) {
			Text(Localizable.AwayFromPark.SelectParkContent.title)
				.textStyle(.header5)
				.multilineTextAlignment(.leading)
			Text(Localizable.AwayFromPark.SelectParkContent.caption)
				.textStyle(.bodySemiBold)
				.opacity(Layout.captionOpacity)
				.multilineTextAlignment(.leading)
		}
		.frame(maxWidth: .infinity, alignment: .leading)
	}

	private var chevronIcon: some View {
		Image(Asset.Images.Common.chevronRight.name)
			.resizable()
			.frame(size: Constants.UI.buttonIconSize)
	}
}

struct SelectParkView_Previews: PreviewProvider {
	static var previews: some View {
		SelectParkComponentView(
			selectPark: .init(
				id: "1",
				isStartBlock: true,
				isEndBlock: true
			),
			selectParkAction: {}
		)
	}
}

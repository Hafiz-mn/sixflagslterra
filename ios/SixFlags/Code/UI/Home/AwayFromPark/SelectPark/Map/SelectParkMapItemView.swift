//
//  SelectParkMapItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/22/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let textSpacing = CGFloat(6)
	static let imageSize = CGSize(width: 96, height: 96)
	static let imageCornerRadius = CGFloat(10)
	static let bottomPadding = CGFloat(10)
	static let closeButtonPadding = CGFloat(4)
}

struct SelectParkMapItemView: View {
	let park: SelectParkItem.SelectParkUiModel
	let primaryActionText: String
	let primaryAction: () -> Void
	let closeAction: () -> Void

	var body: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			HStack(alignment: .top, spacing: Constants.UI.Padding.large) {
				KFImage(URL(string: park.parkImageUrl ?? ""))
					.placeholder(shouldExpand: true)
					.resizable()
					.scaledToFillContentShape()
					.frame(size: Layout.imageSize)
					.cornerRadius(radius: Layout.imageCornerRadius)
					.layoutPriority(-1)

				ZStack(alignment: .topTrailing) {
					textInfo

					Button(
						action: closeAction,
						label: {
							Asset.Images.Common.close.image
								.resizable()
								.frame(size: Constants.UI.buttonIconSize)
								.foregroundColor(Asset.Colors.navyBlue.color)
								.padding(Layout.closeButtonPadding)
								.background(Asset.Colors.tertiaryLight.color)
								.cornerRadius()
						}
					)
					.padding(-Constants.UI.Padding.small)
				}
			}

			Button(
				primaryActionText,
				action: primaryAction
			)
			.buttonStyle(PrimaryButtonStyle())
		}
		.padding(Constants.UI.Padding.large)
		.background(Asset.Colors.white.color)
		.cornerRadius(Constants.UI.cornerRadius)
		.shadow()
		.padding(.horizontal, Constants.UI.Padding.default)
		.padding(.bottom, Layout.bottomPadding)
	}

	private var textInfo: some View {
		VStack(alignment: .leading, spacing: Layout.textSpacing) {
			Text(park.distanceText ?? "")
				.textStyle(.smallBodySemiBold)
				.foregroundColor(Asset.Colors.tertiary.color)
			Text(park.name)
				.textStyle(.header5)
				.fixedSize(horizontal: false, vertical: true)
				.foregroundColor(Asset.Colors.navyBlue.color)
			Text(park.locationText)
				.textStyle(.smallBodySemiBold)
				.foregroundColor(Asset.Colors.tertiary.color)
		}
		.frame(maxWidth: .infinity, alignment: .leading)
	}
}

struct SelectParkMapItemView_Previews: PreviewProvider {
	static var previews: some View {
		SelectParkMapItemView(
			park: .mock,
			primaryActionText: Localizable.AwayFromPark.ParksRow.action,
			primaryAction: {},
			closeAction: {}
		)
	}
}

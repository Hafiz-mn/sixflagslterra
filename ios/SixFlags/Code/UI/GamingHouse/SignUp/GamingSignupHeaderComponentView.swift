//
//  GamingSignupHeaderComponentView.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/16/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let iconSize = CGSize(width: 16, height: 16)
	static let largePadding = CGFloat(40)
}

struct GamingSignupHeaderComponentView: View {
	let component: GamingSignupContent.HeaderComponent

	var body: some View {
		VStack(alignment: .leading, spacing: .zero) {
			locationToast

			Text(component.title)
				.textStyle(.header4)
				.accessibilityIdentifier(UiTags.Gaming().EVENT_TITLE)
				.padding(.bottom, Constants.UI.Padding.small)

			Text(component.date)
				.textStyle(.subtitle5)
				.accessibilityIdentifier(UiTags.Gaming().DATE_RANGE)
				.padding(.bottom, Constants.UI.Padding.large)

			HStack {
				Asset.Images.Common.mapPinFilled.image
					.resizable()
					.scaledToFit()
					.frame(height: Layout.iconSize.height)
					.foregroundColor(Asset.Colors.navyBlue.color)

				Text(component.location)
					.textStyle(.smallBodySemiBold)
					.foregroundColor(Asset.Colors.tertiary.color)
					.accessibilityIdentifier(UiTags.Gaming().LOCATION)
			}
			.padding(.bottom, Constants.UI.Padding.extraLarge)

			Separator()
				.padding(.bottom, Constants.UI.Padding.extraLarge)

			VStack(alignment: .leading, spacing: Constants.UI.Padding.extraLarge) {
				Group {
					Text(Localizable.Gaming.HeaderCopy.partOne)
						.textStyle(.body)
					Text(Localizable.Gaming.HeaderCopy.partTwo)
						.textStyle(.bodySemiBold)
					Text(Localizable.Gaming.HeaderCopy.partThree)
						.textStyle(.body)
				}
				.foregroundColor(Asset.Colors.black.color)
				.fixedSize(horizontal: false, vertical: true)
			}
			.frame(maxWidth: .infinity, alignment: .leading)
			.accessibilityIdentifier(UiTags.Gaming().description)
		}
		.padding(.top, Constants.UI.Padding.extraLarge)
		.padding(.bottom, Layout.largePadding)
	}

	@ViewBuilder
	private var locationToast: some View {
		if component.locationStatus != .atThePark {
			ToastHeader(
				leadingView: {
					Asset.Images.Common.mapPinFilled.image
				},
				textContentView: {
					let locationText: AttributedString = {
						if component.locationStatus == .locationDisabled {
							let fullString = Localizable.Gaming.Content.shareLocation
							let highlightedString = Localizable.Gaming.Content.shareLocationHighlight
							return fullString.tappableAttributedString(
								highlightedString: highlightedString,
								url: UIApplication.openSettingsURLString
							)
						} else {
							return AttributedString(Localizable.Gaming.Content.locationAwayFromPark)
						}
					}()
					Text(locationText)
						.tint(Asset.Colors.darkBlue.color)
						.fixedSize(horizontal: false, vertical: true)
				}
			)
			.padding(.bottom, Constants.UI.Padding.extraLarge)
		}
	}
}

struct GamingSignupHeaderComponentView_Previews: PreviewProvider {
	static var previews: some View {
		GamingSignupHeaderComponentView(component: .mock)
	}
}

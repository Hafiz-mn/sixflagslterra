//
//  RideInfoComponentView.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 5/3/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let iconSize = CGSize(width: 12, height: 15)
	static let flashPassIconSize = CGSize(width: 24, height: 40)
}

struct RideInfoComponentView: View {
	let name: String
	let rideType: String
	let rideStatus: RideStatusUiModel
	let isFlashPassEligible: Bool
	let flashPassUrl: String?
	let oneShotFlashPassUrl: String?
	let waitTime: String?
	let parkSection: String?
	let sponsor: SponsorUiModel?
	let location: LocationUiModel
	let isDirectionsEnabled: Bool
	let isLive: Bool
	let id: Int32
	let getDirectionsAction: (WayfindingLocation) -> Void
	let buyOneShotAction: ((URL) -> Void)?
	let getDailyFlashPassAction: (URL) -> Void

	var body: some View {
		VStack {
			sponsorView
			rideSummary
			rideDetails
			if isDirectionsEnabled {
				directionsButton
			}
			if isFlashPassEligible, let flashPassUrl, let url = URL(string: flashPassUrl) {
				flashPassCard(withURL: url)
			}
			Spacer()
		}
		.padding(.bottom, Constants.UI.Padding.extraLarge)
		.background(Color.white)
		.roundedCorners()
		.homeComponentModifier(isStartBlock: false, isEndBlock: true)
	}

	private var rideSummary: some View {
		Group {
			HStack {
				Text(rideType)
					.textStyle(.bodySemiBold)
					.foregroundColor(Asset.Colors.tertiary.color)
					.accessibilityIdentifier(UiTags.Common().HEADER_SUBTITLE)

				Spacer()

				if isFlashPassEligible {
					TagView(
						text: Localizable.RideDetails.TheFlashPass.Trademark.label,
						image: Asset.Images.Common.flashPass.image,
						foregroundColor: Asset.Colors.red.color,
						backgroundColor: Asset.Colors.red.color.opacity(0.1)
					)
					.accessibilityIdentifier(UiTags.Rides().RIDE_FLASH_PASS)
				}
			}
			.padding(.top, Constants.UI.Padding.default)

			Text(name)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	private var rideDetails: some View {
		Group {
			if let waitTime {
				HStack {
					Image(asset: Asset.Images.Rides.waitTime)
						.resizable()
						.scaledToFill()
						.frame(size: Layout.iconSize)
						.foregroundColor(rideStatus.associatedColor)

					Text(waitTime)
						.textStyle(.smallBodySemiBold)
						.foregroundColor(Asset.Colors.tertiary.color)
						.accessibilityIdentifier(UiTags.Rides().RIDE_WAIT_TIME)
					if isLive {
						viewTag
					}
				}
			}

			if let parkSection {
				HStack {
					Image(asset: Asset.Images.Common.mapPinRounded)
						.resizable()
						.scaledToFill()
						.frame(size: Layout.iconSize)
						.foregroundColor(rideStatus.associatedColor)

					Text(parkSection)
						.textStyle(.smallBodySemiBold)
						.foregroundColor(Asset.Colors.tertiary.color)
						.accessibilityIdentifier(UiTags.RideDetail().RIDE_LOCATION)
				}
				.padding(.bottom, Constants.UI.Padding.extraLarge)
			}
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	private var directionsButton: some View {
		Button(
			action: {
				getDirectionsAction((name, location.latitude, location.longitude, id: id))
			},
			label: {
				Label(
					Localizable.Action.getDirections,
					image: Asset.Images.Common.directions.name
				)
			}
		)
		.buttonStyle(SecondaryButtonStyle())
		.disabled(rideStatus != .open)
		.accessibilityIdentifier(UiTags.Orders().DIRECTIONS_CTA)
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	private func flashPassCard(withURL url: URL) -> some View {
		VStack(spacing: Constants.UI.Padding.large) {
			HStack {
				Image(asset: Asset.Images.Rides.flashPassBordered)
					.resizable()
					.scaledToFill()
					.frame(size: Layout.flashPassIconSize)

				VStack(alignment: .leading, spacing: .zero) {
					Text(Localizable.RideDetails.FlashPassCard.theFlashPass)
						.textStyle(.bodySemiBold)
						.foregroundColor(Asset.Colors.tertiaryRed.color)

					Text(Localizable.RideDetails.FlashPassCard.caption)
						.textStyle(.smallBodySemiBold)
						.foregroundColor(Asset.Colors.navyBlue.color)
				}
			}

			if let oneShotURL = URL(string: oneShotFlashPassUrl ?? "") {
				Button(
					action: {
						buyOneShotAction?(oneShotURL)
					},
					label: {
						Text(Localizable.RideDetails.FlashPassCard.OneShot.cta)
					}
				)
				.buttonStyle(PrimaryButtonStyle(backgroundColor: Asset.Colors.red.color))
				.accessibilityIdentifier(UiTags.BuyPass().PASS_BUY_CTA)
				.padding(.horizontal, Constants.UI.Padding.default)
			}

			VStack(spacing: .zero) {
				Text(Localizable.RideDetails.FlashPassCard.title)
					.textStyle(.smallBodySemiBold)
					.foregroundColor(Asset.Colors.navyBlue.color)
					.accessibilityIdentifier(UiTags.RideDetail().RIDE_SKIP_LINES)

				Button(
					action: {
						getDailyFlashPassAction(url)
					},
					label: {
						Text(Localizable.RideDetails.FlashPassCard.buyLabel)
							.underline()
							.textStyle(.smallBodySemiBold)
							.foregroundColor(Asset.Colors.tertiaryRed.color)
					}
				)
				.accessibilityIdentifier(UiTags.RideDetail().RIDE_GET_FLASH_PASS)
			}
		}
		.padding(.vertical, Constants.UI.Padding.default)
		.frame(maxWidth: .infinity)
		.background(Asset.Colors.Pastel.orange.color)
		.roundedCorners()
		.padding(.horizontal, Constants.UI.Padding.default)
		.accessibilityIdentifier(UiTags.Rides().RIDE_FLASH_PASS)
	}
	// MARK: - 🏗️ Construct UI for the TagView
	private var viewTag: some View {
		TagView(
			text: Localizable.Ride.Live.label,
			image: nil,
			foregroundColor: Asset.Colors.white.color,
			backgroundColor: Asset.Colors.red.color,
			isLive: true
		)
	}
	@ViewBuilder
	private var sponsorView: some View {
		if let sponsor {
			SponsorLogoView(
				model: sponsor,
				maxHeight: .large
			)
			.border(edges: [.bottom])
		}
	}
}

extension RideInfoComponentView {
	init(
		component: RideDetailContent.InfoComponent,
		rideStatus: RideStatusUiModel,
		isDirectionsEnabled: Bool,
		getDirectionsAction: @escaping (WayfindingLocation) -> Void,
		buyOneShotAction: ((URL) -> Void)?,
		getDailyFlashPassAction: @escaping (URL) -> Void
	) {
		self.init(
			name: component.name,
			rideType: component.rideType,
			rideStatus: rideStatus,
			isFlashPassEligible: component.isFlashPassEligible,
			flashPassUrl: component.dailyFlashPassUrl,
			oneShotFlashPassUrl: component.oneShotFlashPassUrl,
			waitTime: component.waitTime,
			parkSection: component.parkSection,
			sponsor: component.sponsor,
			location: component.location,
			isDirectionsEnabled: isDirectionsEnabled,
			isLive: component.isLive,
			id: component.id,
			getDirectionsAction: getDirectionsAction,
			buyOneShotAction: buyOneShotAction,
			getDailyFlashPassAction: getDailyFlashPassAction
		)
	}
}

struct RideInfoComponentView_Previews: PreviewProvider {
	static var previews: some View {
		ScrollView {
			RideInfoComponentView(
				name: "Boomerang Coast-to-Coast",
				rideType: "Thrill Ride",
				rideStatus: .open,
				isFlashPassEligible: true,
				flashPassUrl: "https://mm.sfflashpass.com",
				oneShotFlashPassUrl: "https://ot.sfflashpass.com",
				waitTime: "Wait time 68-80 mins",
				parkSection: "Near Odin's Temple of the Tiger",
				sponsor: .mock,
				location: LocationUiModel(latitude: 0.0, longitude: 0.0),
				isDirectionsEnabled: true,
				isLive: false,
				id: 1,
				getDirectionsAction: { _ in },
				buyOneShotAction: nil,
				getDailyFlashPassAction: { _ in }
			)
		}
	}
}

//
//  RideItemView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/1/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let flashPassTagOpacity = CGFloat(0.1)
	static let imageHeightMultiplier = CGFloat(0.4)
	static let tagViewTop = CGFloat(6.0)
}

struct RideItemView: View {
	let id: RideID
	let name: String
	let caption: String?
	let typeText: String
	let isFlashPassEligible: Bool
	let showDirectionsCTA: Bool
	let imageURL: URL?
	let sponsor: SponsorUiModel?
	let viewRideAction: (RideID) -> Void
	let directionsAction: () -> Void
	let isLive: Bool

	var body: some View {
		GeometryReader { proxy in
			VStack(spacing: .zero) {
				ZStack(alignment: .bottom) {
					KFImage(imageURL)
						.placeholder(shouldExpand: false)
						.resizable()
						.scaledToFillContentShape()
						.frame(
							width: proxy.size.width,
							height: proxy.size.height * Layout.imageHeightMultiplier
						)

					sponsor.map {
						SponsorLogoView(
							model: $0,
							verticalPadding: .zero
						)
						.border(edges: [.bottom])
						.roundedCorners(bottom: false)
					}
				}

				VStack(spacing: Constants.UI.Padding.large) {
					titleContentView
						.frame(maxHeight: .infinity)
					actionButtons
				}
				.padding(Constants.UI.Padding.large)
			}
		}
		.frame(maxHeight: .infinity)
		.background(Asset.Colors.white.color)
		.cornerRadius(Constants.UI.cornerRadius)
	}

	private var titleContentView: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			HStack(spacing: .zero) {
				Text(typeText)
					.textStyle(.smallBodySemiBold)
					.accessibilityIdentifier(UiTags.Home().RIDE_TYPE)

				Spacer()

				TagView(
					text: Localizable.Home.RidesFlashPass.label,
					image: Asset.Images.Common.flashPass.image,
					foregroundColor: Asset.Colors.red.color,
					backgroundColor: Asset.Colors.red.color.opacity(Layout.flashPassTagOpacity)
				)
				.opacity(isFlashPassEligible ? 1 : 0)
			}
			Text(name)
				.textStyle(.header5)
				.lineLimit(2)
				.fixedSize(horizontal: false, vertical: true)
				.frame(
					maxWidth: .infinity,
					minHeight: Constants.UI.header5TwoLineTitleHeight,
					maxHeight: .infinity,
					alignment: .topLeading
				)
				.accessibilityIdentifier(UiTags.Home().RIDE_TITLE)
			HStack(spacing: .zero) {
				if let caption {
					if isLive {
						viewTag
					}
					Text(caption)
						.textStyle(.bodySemiBold)
						.foregroundColor(Asset.Colors.tertiary.color)
						.frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottomLeading)
						.accessibilityIdentifier(UiTags.Home().RIDE_WAIT_TIME)
						.padding(.leading, Layout.tagViewTop)
				}
			}
		}
	}

	private var actionButtons: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			Button(Localizable.Home.RidesCTA.viewRide) {
				viewRideAction(id)
			}
			.buttonStyle(PrimaryButtonStyle())
			.accessibilityIdentifier(UiTags.Home().VIEW_RIDE_CTA)

			if showDirectionsCTA {
				Button(
					action: directionsAction,
					label: {
						HStack {
							Asset.Images.Common.directions.image
							Text(Localizable.Home.RidesCTA.getDirections)
						}
					}
				)
				.buttonStyle(SecondaryButtonStyle())
				.accessibilityIdentifier(UiTags.Common().GET_DIRECTIONS_CTA)
			}
		}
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
		.padding(.top, Layout.tagViewTop)
	}
}

extension RideItemView {
	init(rideModelAction ride: CarouselItem.ModelActionNavigatable<RideUiModel>) {
		self.init(
			id: ride.id,
			name: ride.model.name,
			caption: ride.model.captionText,
			typeText: ride.model.rideTypeText,
			isFlashPassEligible: ride.model.isFlashPassEligible,
			showDirectionsCTA: ride.model.showDirectionsCta,
			imageURL: URL(string: ride.model.imageUrl),
			sponsor: ride.model.sponsor,
			viewRideAction: ride.detailsAction,
			directionsAction: ride.directionsAction,
			isLive: ride.model.isLive
		)
	}
}

struct RideItemView_Previews: PreviewProvider {
	static var previews: some View {
		RideItemView(
			rideModelAction: CarouselItem.ModelActionNavigatable(model: .mock, detailsAction: { _ in }, directionsAction: {})
		)
		.frame(height: 480)
		.padding()
		.shadow()
	}
}

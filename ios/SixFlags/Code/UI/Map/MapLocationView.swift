//
//  MapLocationView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/22/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let padding = Constants.UI.Padding.large
	static var buttonPadding = Constants.UI.Padding.small
	static var textPadding: CGFloat {
		buttonPadding / 2
	}
	static let imageSize = CGSize(width: 96, height: 96)
	static let closeButtonSize = CGSize(width: 32, height: 32)
	static let directionsButtonSize = CGSize(width: 54, height: 54)
	static let directionsPadding = CGFloat(15)
}

struct MapLocationView: View {
	let id: Int32
	let title: String
	let subtitle: String?
	let caption: String?
	let buttonText: String?
	let imageURL: URL?
	let showWayFindingCTA: Bool
	let locationType: MapLocationType?

	let onViewTapped: (MapLocationType) -> Void
	let onDirectionsTapped: () -> Void
	let onCloseTapped: () -> Void

	var body: some View {
		VStack(spacing: Layout.padding) {
			HStack(alignment: .top, spacing: Layout.padding) {
				KFImage(imageURL)
					.placeholder(shouldExpand: true)
					.resizable()
					.scaledToFillContentShape()
					.frame(size: Layout.imageSize)
					.roundedCorners()
				VStack(alignment: .leading, spacing: .zero) {
					HStack {
						if let caption {
							Text(caption)
								.textStyle(.smallBodySemiBold)
						}
						Spacer()
						Button(
							action: onCloseTapped,
							label: {
								ZStack {
									Asset.Colors.tertiaryLight.color
									Asset.Images.Common.close.image
								}
								.frame(size: Layout.closeButtonSize)
								.roundedCorners()
							}
						)
						.accessibilityIdentifier(UiTags.Common().CLOSE_BUTTON)
						.offset(x: Layout.buttonPadding, y: -Layout.buttonPadding)
					}
					Text(title)
						.textStyle(.header5)
						.foregroundColor(.black)
					if let subtitle {
						Text(subtitle)
							.textStyle(.smallBodySemiBold)
					}
				}
				.foregroundColor(Asset.Colors.tertiary.color)
				.frame(maxWidth: .infinity)
			}

			HStack(spacing: Layout.buttonPadding) {
				if let buttonText, let locationType {
					Button(buttonText) {
						onViewTapped(locationType)
					}
					.buttonStyle(PrimaryButtonStyle())

					if showWayFindingCTA {
						Button(
							action: onDirectionsTapped,
							label: {
								Asset.Images.Common.directions.image
									.resizable()
									.padding(Layout.directionsPadding)
									.frame(size: Layout.directionsButtonSize)
									.foregroundColor(Asset.Colors.navyBlue.color)
									.background(Asset.Colors.tertiaryLight.color)
									.roundedCorners()
							}
						)
					}
				} else if showWayFindingCTA {
					Button(
						action: onDirectionsTapped,
						label: {
							Label(Localizable.Action.getDirections, image: Asset.Images.Common.directions.name)
						}
					)
					.buttonStyle(SecondaryButtonStyle())
				}
			}
		}
		.padding(Layout.padding)
		.background(Asset.Colors.white.color)
		.roundedCorners()
		.accessibilityElement(children: .contain)
		.accessibilityIdentifier(UiTags.Map().CARD_PREVIEW)
	}
}

extension MapLocationView {
	init(
		_ viewModel: MapLocationViewProtocol,
		showWayFindingCTA: Bool,
		onViewTapped: @escaping (MapLocationType) -> Void,
		onDirectionsTapped: @escaping () -> Void,
		onCloseTapped: @escaping () -> Void
	) {
		self.init(
			id: viewModel.id,
			title: viewModel.title,
			subtitle: viewModel.subtitle,
			caption: viewModel.caption,
			buttonText: viewModel.buttonText,
			imageURL: viewModel.imageURL,
			showWayFindingCTA: showWayFindingCTA,
			locationType: viewModel.locationType,
			onViewTapped: onViewTapped,
			onDirectionsTapped: onDirectionsTapped,
			onCloseTapped: onCloseTapped
		)
	}
}

struct MapLocationView_Previews: PreviewProvider {
	static var previews: some View {
		ZStack {
			Asset.Colors.navyBlue.color
				.ignoresSafeArea()
			MapLocationView(
				id: 1,
				title: "Bubba's Texas Giant Hot Dogs",
				subtitle: "American",
				caption: "4 min walk",
				buttonText: nil,
				imageURL: URL(string: "https://www.sixflags.com/sites/default/files/styles/app_detail_image_750x799/public/sandwich1_0.jpg?itok=GfDHZ0aN")!,
				showWayFindingCTA: true,
				locationType: nil,
				onViewTapped: { _ in },
				onDirectionsTapped: {},
				onCloseTapped: {}
			)
		}
	}
}

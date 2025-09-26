//
//  ShowListItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/27/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let featuredCardHeight = CGFloat(490)
	static let imageHeight = CGFloat(180)
	static let mapIconSize = CGSize(width: 16, height: 16)
}

struct ShowListItemView: View {
	let name: String
	let locationInPark: String?
	let startTimes: [String]
	let thumbnailURL: URL?
	let isUpcoming: Bool
	let sponsor: SponsorUiModel?
	let viewDetailTapped: () -> Void

	var body: some View {
		VStack(spacing: .zero) {
			if isUpcoming {
				upcomingShowView
			} else {
				regularShowView
			}
		}
		.cornerRadius(Constants.UI.cornerRadius)
		.shadow()
		.accessibilityElement(children: .contain)
		.accessibilityIdentifier(UiTags.ShowList().SHOW_CARD)
	}

	private var upcomingShowView: some View {
		Button(
			action: viewDetailTapped,
			label: {
				ZStack(alignment: .bottom) {
					KFImage(thumbnailURL)
						.placeholder(shouldExpand: true)
						.resizable()
						.scaledToFillContentShape()

					LinearGradient(
						colors: [
							.clear,
							Asset.Colors.black.color.opacity(0.9),
						],
						startPoint: .center,
						endPoint: .bottom
					)

					VStack {
						TagView(
							text: Localizable.Shows.UpcomingShow.label,
							image: Asset.Images.Common.star.image,
							foregroundColor: Asset.Colors.white.color,
							backgroundColor: Asset.Colors.darkBlue.color
						)
						.accessibilityIdentifier(UiTags.ShowList().SHOW_FEATURED)
						.padding(Constants.UI.Padding.default)
						.frame(maxWidth: .infinity, alignment: .leading)

						Spacer()

						showTextInfoView
					}
				}
				.frame(maxWidth: .infinity)
				.frame(height: Layout.featuredCardHeight)
			}
		)
	}

	private var regularShowView: some View {
		VStack(spacing: .zero) {
			sponsor.map { SponsorLogoView(model: $0) }

			KFImage(thumbnailURL)
				.placeholder(shouldExpand: false)
				.resizable()
				.scaledToFillContentShape()
				.frame(height: Layout.imageHeight)
				.frame(maxWidth: .infinity)

			showTextInfoView
		}
	}

	private var showTextInfoView: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
			Text(name)
				.textStyle(isUpcoming ? .header4 : .header5)
				.lineLimit(2)
				.multilineTextAlignment(.leading)
				.foregroundColor(isUpcoming ? Asset.Colors.white.color : Asset.Colors.black.color)
				.accessibilityIdentifier(UiTags.ShowList().SHOW_TITLE)

			if let locationInPark {
				HStack(alignment: .center, spacing: Constants.UI.Padding.small) {
					Asset.Images.Common.mapPinRounded.image
						.resizable()
						.frame(size: Layout.mapIconSize)
					Text(locationInPark)
						.textStyle(.smallBodySemiBold)
						.accessibilityIdentifier(UiTags.ShowList().SHOW_LOCATION)
				}
				.foregroundColor(isUpcoming ? Asset.Colors.white.color : Asset.Colors.tertiary.color)
				.padding(.bottom, Constants.UI.Padding.small)
			}

			if !startTimes.isEmpty {
				Text(Localizable.Shows.ShowSchedule.label)
					.textStyle(.smallBodySemiBold)
					.foregroundColor(isUpcoming ? Asset.Colors.white.color : Asset.Colors.tertiary.color)

				ScrollView(.horizontal, showsIndicators: false) {
					HStack(spacing: Constants.UI.Padding.small) {
						ForEach(startTimes, id: \.self) {
							TagView(
								text: $0,
								foregroundColor: Asset.Colors.navyBlue.color,
								backgroundColor: Asset.Colors.tertiaryLight.color
							)
							.accessibilityIdentifier(UiTags.ShowList().SHOW_TIME)
						}
					}
					.padding(.horizontal, Constants.UI.Padding.default)
				}
				.padding(.horizontal, -Constants.UI.Padding.default)
				.padding(.bottom, Constants.UI.Padding.small)
			} else {
				Text(Localizable.Shows.ShowSchedule.noSchedule)
					.textStyle(.smallBodySemiBold)
					.foregroundColor(isUpcoming ? Asset.Colors.white.color : Asset.Colors.tertiary.color)
					.padding(.bottom, Constants.UI.Padding.small)
			}

			if !isUpcoming {
				Button(Localizable.Shows.viewDetails, action: viewDetailTapped)
					.buttonStyle(PrimaryButtonStyle())
					.accessibilityIdentifier(UiTags.ShowList().SHOW_VIEW_DETAIL)
			}
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.padding(Constants.UI.Padding.default)
		.background(isUpcoming ? .clear : Asset.Colors.white.color)
	}
}

extension ShowListItemView {
	init(show: ShowUiModel_, viewDetailTapped: @escaping () -> Void) {
		self.init(
			name: show.name,
			locationInPark: show.locationInPark,
			startTimes: show.startTimes,
			thumbnailURL: URL(string: show.thumbnailUrl),
			isUpcoming: show.isUpcoming,
			sponsor: show.sponsor,
			viewDetailTapped: viewDetailTapped
		)
	}
}

struct ShowCardView_Previews: PreviewProvider {
	static var previews: some View {
		ShowListItemView(show: .mock, viewDetailTapped: {})
			.padding()
	}
}

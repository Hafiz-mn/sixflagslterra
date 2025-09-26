//
//  ShowItemView.swift
//  SixFlags
//
//  Created by Robert Deans on 5/2/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let headerHeight = CGFloat(180)
	static let directionsButtonSize = CGSize(width: 54, height: 54)
	static let directionsPadding = CGFloat(15)
	static let mapIconSize = CGSize(width: 16, height: 16)
}

struct ShowItemView: View {
	let id: ShowID
	let title: String
	let locationInPark: String?
	let startTimes: [String]
	let imageURL: URL?
	let sponsorModel: SponsorUiModel?
	let viewShowAction: (ShowID) -> Void

	var body: some View {
		VStack(spacing: .zero) {
			imageHeaderView
			bottomContentView
		}
		.cornerRadius(Constants.UI.cornerRadius)
		.accessibilityElement(children: .contain)
		.accessibilityIdentifier(UiTags.ShowList().SHOW_CARD)
	}

	private var imageHeaderView: some View {
		ZStack(alignment: .bottom) {
			KFImage(imageURL)
				.placeholder(shouldExpand: false)
				.resizable()
				.scaledToFillContentShape()
				.frame(height: Layout.headerHeight)
				.frame(maxWidth: .infinity)

			sponsorModel.map {
				SponsorLogoView(model: $0)
					.border(edges: [.bottom])
					.roundedCorners(bottom: false)
			}
		}
	}

	private var bottomContentView: some View {
		VStack(spacing: .zero) {
			bottomTextView
			Spacer()
			bottomButtonsView
		}
		.frame(maxHeight: .infinity)
		.padding(Constants.UI.Padding.default)
		.background(Asset.Colors.white.color)
	}

	private var bottomTextView: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			Group {
				Text(title)
					.textStyle(.header5)
					.lineLimit(2)
					.foregroundColor(Asset.Colors.black.color)
					.frame(height: Constants.UI.header5TwoLineTitleHeight, alignment: .top)
					.accessibilityIdentifier(UiTags.ShowList().SHOW_TITLE)

				if let locationInPark {
					HStack(alignment: .center, spacing: Constants.UI.Padding.small) {
						Asset.Images.Common.mapPinRounded.image
							.resizable()
							.frame(size: Layout.mapIconSize)
						Text(locationInPark)
							.textStyle(.smallBodySemiBold)
							.lineLimit(1)
							.foregroundColor(Asset.Colors.tertiary.color)
							.accessibilityIdentifier(UiTags.ShowList().SHOW_LOCATION)
					}
					.padding(.bottom, Constants.UI.Padding.small)
				}

				if !startTimes.isEmpty {
					Text(Localizable.Shows.ShowSchedule.label)
						.textStyle(.smallBodySemiBold)
						.foregroundColor(Asset.Colors.tertiary.color)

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
				} else {
					Text(Localizable.Shows.ShowSchedule.noSchedule)
						.textStyle(.smallBodySemiBold)
						.foregroundColor(Asset.Colors.tertiary.color)
				}
			}
			.frame(maxWidth: .infinity, alignment: .leading)
		}
		.padding(.bottom, Constants.UI.Padding.large)
	}

	private var bottomButtonsView: some View {
		HStack(spacing: Constants.UI.Padding.small) {
			Button(Localizable.Shows.viewDetails) {
				viewShowAction(id)
			}
			.buttonStyle(PrimaryButtonStyle())
			.accessibilityIdentifier(UiTags.ShowList().SHOW_VIEW_DETAIL)
		}
	}
}

extension ShowItemView {
	init(showModelAction show: CarouselItem.ModelAction<ShowUiModel>) {
		self.init(
			id: show.id,
			title: show.model.name,
			locationInPark: show.model.locationInPark,
			startTimes: show.model.startTimes,
			imageURL: URL(string: show.model.thumbnailUrl),
			sponsorModel: show.model.sponsor,
			viewShowAction: show.detailsAction
		)
	}
}

struct ShowItemView_Previews: PreviewProvider {
	static var previews: some View {
		ZStack {
			Asset.Colors.navyBlue.color.ignoresSafeArea()
			ShowItemView(
				showModelAction: CarouselItem.ModelAction(
					model: ShowUiModel.mock,
					detailsAction: { _ in }
				)
			)
			.frame(size: CarouselItem.show(modelAction: nil).layout.itemSize)
			.shadow()
			.padding()
		}
	}
}

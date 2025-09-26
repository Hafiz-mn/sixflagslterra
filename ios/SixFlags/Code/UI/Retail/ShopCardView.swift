//
//  ShopCardView.swift
//  SixFlags
//
//  Created by Robert Deans on 4/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let imageHeight = CGFloat(180)
	static let directionsButtonSize = CGSize(width: 54, height: 54)
	static let directionsPadding = CGFloat(15)
}

struct ShopCardView: View {
	let shop: ShopUiModel_
	let onViewDetailsTapped: (ShopID) -> Void
	let onDirectionsTapped: (WayfindingLocation) -> Void

	var body: some View {
		VStack(spacing: .zero) {
			shop.sponsor.map { SponsorLogoView(model: $0) }
			imageHeader
			textContentView
		}
		.background(Asset.Colors.white.color)
		.roundedCorners()
		.padding(.horizontal, Constants.UI.Padding.default)
		.shadow()
	}

	private var imageHeader: some View {
		ZStack(alignment: .topLeading) {
			KFImage(URL(string: shop.thumbnailUrl))
				.placeholder(shouldExpand: false)
				.resizable()
				.scaledToFillContentShape()

			isFeaturedView
		}
		.frame(height: Layout.imageHeight)
		.frame(maxWidth: .infinity)
		.accessibilityIdentifier(UiTags.Common().CARD_THUMBNAIL_IMAGE)
	}

	@ViewBuilder
	private var isFeaturedView: some View {
		if shop.isFeatured {
			TagView(
				text: Localizable.Retail.Featured.label,
				image: Asset.Images.Common.star.image,
				foregroundColor: Asset.Colors.white.color,
				backgroundColor: Asset.Colors.darkBlue.color
			)
			.padding(Constants.UI.Padding.default)
			.accessibilityIdentifier(UiTags.ShopList().FEATURED_PILL)
		}
	}

	private var textContentView: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
			Text(shop.name)
				.textStyle(.header5)
				.lineLimit(2)
				.fixedSize(horizontal: false, vertical: true)
				.frame(maxWidth: .infinity, alignment: .leading)
				.accessibilityIdentifier(UiTags.ShopList().SHOP_NAME_LABEL)

			HStack(spacing: Constants.UI.Padding.small) {
				Button(Localizable.Retail.ViewDetails.label) {
					onViewDetailsTapped(shop.id)
				}
				.buttonStyle(PrimaryButtonStyle())
				.accessibilityIdentifier(UiTags.ShopList().VIEW_DETAILS_CTA)

				if shop.showWayFindingCTA {
					Button(
						action: {
							onDirectionsTapped(
								(shop.name, shop.location.latitude, shop.location.longitude, shop.id)
							)
						},
						label: {
							Asset.Images.Common.directions.image
								.resizable()
								.foregroundColor(Asset.Colors.navyBlue.color)
								.padding(Layout.directionsPadding)
								.frame(size: Layout.directionsButtonSize)
								.background(Asset.Colors.tertiaryLight.color)
								.roundedCorners()
						}
					)
					.accessibilityIdentifier(UiTags.Common().GET_DIRECTIONS_CTA)
				}
			}
		}
		.padding([.horizontal, .bottom], Constants.UI.Padding.default)
		.padding(.top, Constants.UI.Padding.large)
	}
}

struct ShopCardView_Previews: PreviewProvider {
	static var previews: some View {
		ZStack {
			Asset.Colors.navyBlue.color
				.ignoresSafeArea()
			ShopCardView(
				shop: .mock,
				onViewDetailsTapped: { _ in },
				onDirectionsTapped: { _ in }
			)
		}
	}
}

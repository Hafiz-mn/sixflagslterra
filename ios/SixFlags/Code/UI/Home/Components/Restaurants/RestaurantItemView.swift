//
//  RestaurantItemView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/2/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let imageSize = CGSize(width: 96, height: 96)
	static let mobileFoodOrderingSpacing = CGFloat(5)
	static let textSpacing = CGFloat(5)
	static let horizontalPadding = CGFloat(12)
	static let iconImageSize = CGSize(width: 20, height: 20)
}

struct RestaurantItemView: View {
	let id: RestaurantID
	let title: String
	let cuisineTypeText: String
	let hasMobileFoodOrdering: Bool
	let imageURL: URL?
	let sponsor: SponsorUiModel?
	let viewRestaurantTapped: (RestaurantID) -> Void

	var body: some View {
		Button(
			action: {
				viewRestaurantTapped(id)
			},
			label: {
				VStack(spacing: .zero) {
					HStack(spacing: Layout.horizontalPadding) {
						KFImage(imageURL)
							.placeholder(shouldExpand: false)
							.resizable()
							.scaledToFillContentShape()
							.frame(size: Layout.imageSize)
							.cornerRadius(Constants.UI.cornerRadius)
							.frame(maxHeight: .infinity, alignment: .top)

						VStack(spacing: Layout.textSpacing) {
							sponsor.map {
								SponsorLogoView(model: $0, alignment: .leading, verticalPadding: .zero)
							}

							Text(cuisineTypeText)
								.textStyle(.smallBodySemiBold)
								.frame(maxWidth: .infinity, alignment: .leading)
								.accessibilityIdentifier(UiTags.Home().FEATURED_RESTAURANT_TYPE)
							Text(title)
								.textStyle(.header5)
								.multilineTextAlignment(.leading)
								.frame(maxWidth: .infinity, alignment: .leading)
								.accessibilityIdentifier(UiTags.Home().FEATURED_RESTAURANT_NAME)

							if hasMobileFoodOrdering {
								HStack(spacing: Layout.mobileFoodOrderingSpacing) {
									Asset.Images.Common.mobileFoodOrdering.image
										.resizable()
										.frame(size: Layout.iconImageSize)
									Text(Localizable.Home.RestaurantsMobileOrdering.label)
										.textStyle(.smallBodySemiBold)
										.frame(maxWidth: .infinity, alignment: .leading)
										.foregroundColor(Asset.Colors.darkGreen.color)
								}
								.foregroundColor(Asset.Colors.darkGreen.color)
							}

							Spacer()
						}
						.foregroundColor(Asset.Colors.black.color)
						.padding(.top, Layout.textSpacing)
					}
					.padding(.bottom, Constants.UI.Padding.default)

					Separator()
				}
			}
		)
		.accessibilityElement(children: .contain)
		.accessibilityIdentifier(UiTags.Home().FEATURED_RESTAURANT_ITEM)
		.padding(.horizontal, Constants.UI.Padding.default)
	}
}

extension RestaurantItemView {
	init(restaurant: FeaturedRestaurantUiModel, viewRestaurantTapped: @escaping (RestaurantID) -> Void) {
		self.init(
			id: restaurant.restaurantId,
			title: restaurant.name,
			cuisineTypeText: restaurant.cuisineTypeText,
			hasMobileFoodOrdering: restaurant.hasMobileFoodOrdering,
			imageURL: URL(string: restaurant.imageUrl),
			sponsor: restaurant.sponsor,
			viewRestaurantTapped: viewRestaurantTapped
		)
	}
}

struct RestaurantItemView_Previews: PreviewProvider {
	static var previews: some View {
		RestaurantItemView(restaurant: .mock, viewRestaurantTapped: { _ in })
	}
}

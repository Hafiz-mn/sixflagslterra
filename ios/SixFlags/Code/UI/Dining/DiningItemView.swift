//
//  DiningItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/15/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let imageHeight = CGFloat(149)
	static let directionButtonSize = CGSize(width: 54, height: 54)
	static let mobileIconSize = CGSize(width: 20, height: 20)
	static let mobileSpacing = CGFloat(4)
	static let footerContentPadding = EdgeInsets(top: 20, leading: 16, bottom: 20, trailing: 16)
}

struct DiningItemView: View {
	let restaurant: RestaurantUiModel
	let viewMenuAction: () -> Void
	let directionAction: (WayfindingLocation) -> Void

	var body: some View {
		VStack(spacing: .zero) {
			imageHeader
			footerContent
		}
		.cornerRadius(Constants.UI.cornerRadius)
		.shadow()
		.accessibilityElement(children: .contain)
		.accessibilityIdentifier(UiTags.Dining().RESTAURANT_CARD)
	}

	private var imageHeader: some View {
		VStack(spacing: .zero) {
			restaurant.sponsor.map {
				SponsorLogoView(model: $0)
				// TODO: (Rob) should this be moved down to match updated sponsor designs?
			}

			ZStack(alignment: .bottomLeading) {
				KFImage(URL(string: restaurant.imageUrl))
					.placeholder(shouldExpand: false)
					.resizable()
					.scaledToFillContentShape()

				statusOverlayView
			}
			.frame(height: Layout.imageHeight)
			.frame(maxWidth: .infinity)
		}
	}

	@ViewBuilder
	private var statusOverlayView: some View {
		if !restaurant.isOpen {
			TagView(
				text: Localizable.Restaurants.Closed.label,
				image: Asset.Images.Common.statusClosed.image,
				foregroundColor: Asset.Colors.navyBlue.color,
				backgroundColor: Asset.Colors.Pastel.navy.color
			)
			.accessibilityIdentifier(UiTags.Dining().RESTAURANT_STATUS)
			.padding(Constants.UI.Padding.default)
			.frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottomLeading)
			.background(Asset.Colors.black.color.opacity(0.5))
		} else {
			EmptyView()
		}
	}

	private var footerContent: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
			Text(restaurant.cuisineLabelText)
				.textStyle(.smallBodySemiBold)
				.foregroundColor(Asset.Colors.black.color)
				.accessibilityIdentifier(UiTags.Dining().RESTAURANT_CUISINE)

			Text(restaurant.name)
				.textStyle(.header5)
				.foregroundColor(Asset.Colors.black.color)
				.accessibilityIdentifier(UiTags.Dining().RESTAURANT_TITLE)

			Text(restaurant.description_)
				.textStyle(.smallBodySemiBold)
				.lineLimit(2)
				.foregroundColor(Asset.Colors.tertiary.color)
				.accessibilityIdentifier(UiTags.Dining().RESTAURANT_DESCRIPTION)

			HStack(spacing: Constants.UI.Padding.small) {
				if restaurant.hasMobileFoodOrdering {
					HStack(spacing: Layout.mobileSpacing) {
						Image(Asset.Images.Common.mobileFoodOrdering.name)
							.resizable()
							.frame(size: Layout.mobileIconSize)
						Text(Localizable.Restaurants.MobileOrdering.label)
							.textStyle(.smallBodySemiBold)
							.foregroundColor(Asset.Colors.darkGreen.color)
					}
					.accessibilityElement(children: .ignore)
					.accessibilityIdentifier(UiTags.Dining().RESTAURANT_MOBILE_ORDERING)
				}

				if restaurant.acceptsDiningPass {
					TagView(
						text: Localizable.Restaurants.DiningPass.label,
						image: Asset.Images.Passes.Coupons.Icons.dining.image,
						foregroundColor: Asset.Colors.darkGreen.color,
						backgroundColor: Asset.Colors.Pastel.green.color
					)
					.accessibilityIdentifier(UiTags.Dining().RESTAURANT_DINING_PASS)
				}
			}
			.padding(.bottom, Constants.UI.Padding.small)

			HStack(spacing: Constants.UI.Padding.small) {
				Button(Localizable.Restaurants.ViewMenu.label, action: viewMenuAction)
					.buttonStyle(PrimaryButtonStyle())
					.accessibilityIdentifier(UiTags.Dining().RESTAURANT_VIEW_MENU_CTA)

				if restaurant.showWayFindingCTA {
					Button(
						action: {
							directionAction(
								(restaurant.name, restaurant.location.latitude, restaurant.location.longitude, id: restaurant.restaurantId)
							)
						},
						label: {
							Image(Asset.Images.Common.directions.name)
								.resizable()
								.foregroundColor(Asset.Colors.navyBlue.color)
								.frame(size: Constants.UI.buttonIconSize)
								.frame(size: Layout.directionButtonSize)
								.background(
									Circle()
										.fill(Asset.Colors.tertiaryLight.color)
								)
						}
					)
					.accessibilityIdentifier(UiTags.Dining().RESTAURANT_MAP_CTA)
				}
			}
		}
		.frame(maxWidth: .infinity)
		.padding(Layout.footerContentPadding)
		.background(Asset.Colors.white.color)
	}
}

struct DiningItemView_Previews: PreviewProvider {
	static var previews: some View {
		ScrollView {
			DiningItemView(
				restaurant: .mock,
				viewMenuAction: {},
				directionAction: { _ in }
			)
			.padding(.horizontal, Constants.UI.Padding.default)

			DiningItemView(
				restaurant: .mock,
				viewMenuAction: {},
				directionAction: { _ in }
			)
			.padding(.horizontal, Constants.UI.Padding.default)
		}
	}
}

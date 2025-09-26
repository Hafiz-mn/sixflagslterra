//
//  ShopItemView.swift
//  SixFlags
//
//  Created by Robert Deans on 4/28/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let headerHeight = CGFloat(190)
	static let footerContentPadding = EdgeInsets(top: 16, leading: 20, bottom: 16, trailing: 20)
	static let directionsButtonSize = CGSize(width: 54, height: 54)
	static let directionsPadding = CGFloat(15)
}

struct ShopItemView: View {
	let id: ShopID
	let title: String
	let imageURL: URL?
	let sponsor: SponsorUiModel?
	let showDirectionsCTA: Bool
	let viewShopAction: (ShopID) -> Void
	let directionsAction: () -> Void

	var body: some View {
		VStack(spacing: .zero) {
			imageHeaderView
			bottomTextView
		}
		.cornerRadius(Constants.UI.cornerRadius)
		.accessibilityElement(children: .contain)
		.accessibilityIdentifier(UiTags.ShopList().RETAIL_CARD)
	}

	private var imageHeaderView: some View {
		ZStack(alignment: .bottom) {
			KFImage(imageURL)
				.placeholder(shouldExpand: false)
				.resizable()
				.scaledToFillContentShape()
				.frame(height: Layout.headerHeight)
				.frame(maxWidth: .infinity)

			sponsor.map {
				SponsorLogoView(model: $0)
					.border(edges: [.bottom])
					.roundedCorners(bottom: false)
			}
		}
	}

	private var bottomTextView: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			Group {
				Text(title)
					.textStyle(.header5)
					.lineLimit(2)
					.foregroundColor(Asset.Colors.black.color)
					.frame(height: Constants.UI.header5TwoLineTitleHeight, alignment: .top)
					.accessibilityIdentifier(UiTags.Home().SHOP_TITLE)
				HStack(spacing: Constants.UI.Padding.small) {
					Button(Localizable.Common.ViewShop.label) {
						viewShopAction(id)
					}
					.buttonStyle(PrimaryButtonStyle())
					.accessibilityIdentifier(UiTags.Home().VIEW_SHOP_CTA)

					if showDirectionsCTA {
						Button(
							action: directionsAction,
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
			.frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
		}
		.padding(Layout.footerContentPadding)
		.background(Asset.Colors.white.color)
	}
}

extension ShopItemView {
	init(shopModelAction shop: CarouselItem.ModelActionNavigatable<ShopUiModel>) {
		self.init(
			id: shop.id,
			title: shop.model.name,
			imageURL: URL(string: shop.model.thumbnailUrl),
			sponsor: shop.model.sponsor,
			showDirectionsCTA: shop.model.showDirectionsCta,
			viewShopAction: shop.detailsAction,
			directionsAction: shop.directionsAction
		)
	}
}

struct ShopItemView_Previews: PreviewProvider {
	static var previews: some View {
		ShopItemView(shopModelAction: CarouselItem.ModelActionNavigatable(model: ShopUiModel.mock, detailsAction: { _ in }, directionsAction: {}))
			.frame(size: CarouselItem.shop(modelAction: nil).layout.itemSize)
			.shadow()
			.padding()
	}
}

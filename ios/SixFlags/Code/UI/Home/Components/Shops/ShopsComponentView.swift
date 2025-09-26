//
//  ShopsComponentView.swift
//  SixFlags
//
//  Created by Robert Deans on 4/28/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct ShopsComponentView: View {
	let title: String
	let caption: String
	let shops: [ShopUiModel]
	let isLoading: Bool
	let errorMessage: String?
	let isStartBlock: Bool
	let isEndBlock: Bool
	let showSeeAllCTA: Bool
	let viewShopAction: (ShopID) -> Void
	let directionsAction: (WayfindingLocation) -> Void
	let seeAllAction: () -> Void
	let reloadAction: () -> Void

	var body: some View {
		VStack(spacing: .zero) {
			headerView
			if let errorMessage {
				errorView(errorMessage: errorMessage)
			} else {
				shopCarouselView
			}
		}
		.padding(.bottom, Constants.UI.Padding.default)
		.homeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock)
	}

	private var headerView: some View {
		HomeSectionHeaderView(
			title: title,
			caption: caption,
			showSeeAllCTA: showSeeAllCTA,
			seeAllCTATag: UiTags.Home().SHOP_SEE_ALL,
			seeAllAction: seeAllAction
		)
	}

	private func errorView(errorMessage: String) -> some View {
		ErrorView(
			errorMessage: errorMessage,
			tryAgainAction: reloadAction
		)
		.padding(Constants.UI.Padding.default)
	}

	private var shopCarouselView: some View {
		CarouselScrollView(
			items: shops.map { shop in
				CarouselItem.shop(
					modelAction: CarouselItem.ModelActionNavigatable(
						model: shop,
						detailsAction: viewShopAction,
						directionsAction: {
							directionsAction((name: shop.name, latitude: shop.location.latitude, longitude: shop.location.longitude, id: shop.id))
						}
					)
				)
			},
			blankItem: .shop(modelAction: nil),
			isLoading: isLoading
		)
	}
}

extension ShopsComponentView {
	init(
		shops: ParkHomeContent.ShopsComponent,
		viewShopAction: @escaping (ShopID) -> Void,
		directionsAction: @escaping (WayfindingLocation) -> Void,
		seeAllAction: @escaping () -> Void,
		reloadAction: @escaping () -> Void
	) {
		self.init(
			title: shops.title,
			caption: shops.caption,
			shops: shops.shops,
			isLoading: shops.inProgress,
			errorMessage: shops.errorMessage,
			isStartBlock: shops.isStartBlock,
			isEndBlock: shops.isEndBlock,
			showSeeAllCTA: shops.showSeeAllCta,
			viewShopAction: viewShopAction,
			directionsAction: directionsAction,
			seeAllAction: seeAllAction,
			reloadAction: reloadAction
		)
	}
}

struct ShopsComponentView_Previews: PreviewProvider {
	static var previews: some View {
		ShopsComponentView(
			shops: .mock,
			viewShopAction: { _ in },
			directionsAction: { _ in },
			seeAllAction: {},
			reloadAction: {}
		)
	}
}

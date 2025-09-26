//
//  RestaurantListComponentView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/2/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

extension FeaturedRestaurantUiModel: Identifiable {}

struct RestaurantListComponentView: View {
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter

	let title: String
	let caption: String
	let restaurants: [FeaturedRestaurantUiModel]
	let isLoading: Bool
	let errorMessage: String?
	let isStartBlock: Bool
	let isEndBlock: Bool
	let showSeeAllCTA: Bool
	let viewRestaurantTapped: (RestaurantID) -> Void
	let reloadAction: () -> Void

	var body: some View {
		VStack(spacing: .zero) {
			headerView

			if let errorMessage {
				errorView(errorMessage: errorMessage)
			} else {
				if isLoading {
					loadingView
				} else {
					restaurantList
				}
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
			seeAllCTATag: UiTags.Home().FEATURED_RESTAURANT_SEE_ALL,
			seeAllAction: { parkHomeRouter.setTab(to: .dining) }
		)
	}

	private func errorView(errorMessage: String) -> some View {
		ErrorView(
			errorMessage: errorMessage,
			tryAgainAction: reloadAction
		)
		.padding(Constants.UI.Padding.default)
	}

	private var loadingView: some View {
		LoadingListView(itemCount: Constants.UI.LoadingItemCount.small, contentType: .card(size: .small))
	}

	private var restaurantList: some View {
		LazyVStack(alignment: .leading, spacing: Constants.UI.Padding.default) {
			ForEach(restaurants, id: \.self) {
				RestaurantItemView(
					restaurant: $0,
					viewRestaurantTapped: viewRestaurantTapped
				)
			}
		}
	}
}

extension RestaurantListComponentView {
	init(
		component: ParkHomeContent.RestaurantsComponent,
		viewRestaurantTapped: @escaping (RestaurantID) -> Void,
		reloadAction: @escaping () -> Void
	) {
		self.init(
			title: component.title,
			caption: component.subtitle,
			restaurants: component.restaurants,
			isLoading: component.inProgress,
			errorMessage: component.errorMessage,
			isStartBlock: component.isStartBlock,
			isEndBlock: component.isEndBlock,
			showSeeAllCTA: component.showSeeAllCta,
			viewRestaurantTapped: viewRestaurantTapped,
			reloadAction: reloadAction
		)
	}
}

struct RestaurantListComponentView_Previews: PreviewProvider {
	static var previews: some View {
		ScrollView {
			RestaurantListComponentView(
				component:
						.init(
							id: "",
							isStartBlock: true,
							isEndBlock: true,
							inProgress: false,
							errorMessage: nil,
							title: "Stay Fueled",
							subtitle: "Great food, near you",
							restaurants: [.mock, .mock, .mock],
							showSeeAllCta: true
						),
				viewRestaurantTapped: { _ in },
				reloadAction: {}
			)
		}
	}
}

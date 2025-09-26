//
//  OrdersView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/24/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct OrdersView: View {
	@Environment(\.dismiss) private var dismiss

	@StateObject private var viewModel = ViewModel()
	@State private var orderDetailView: OrderDetailView?

	var body: some View {
		NavigationView {
			ZStack {
				AnimatedNavigationHeader(
					headerColor: .clear,
					compactHeader: navigationBar,
					content: contentView,
					errorView: errorView()
				)
			}
			.segue(to: $orderDetailView) { $0 }
		}
	}

	func navigationBar(scrolled: Bool) -> some View {
		NavigationBarView(
			trailingView: {
				NavigationCloseButton(isDarkBackground: scrolled) {
					dismiss()
				}
			},
			backgroundColor: .clear
		)
	}

	func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(spacing: Constants.UI.Padding.extraLarge) {
			Text(Localizable.FoodOrderList.Header.text)
				.textStyle(.header4)
				.frame(maxWidth: .infinity, alignment: .leading)
				.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
				.padding(.bottom, Constants.UI.Padding.large)

			if viewModel.inPogress {
				LoadingListView(itemCount: Constants.UI.LoadingItemCount.large, contentType: .card(size: .small))
					.padding(.horizontal, -Constants.UI.Padding.default)
			} else {
				ForEach(viewModel.items, id: \.self) { item in
					Button(
						action: {
							orderDetailView = OrderDetailView(orderID: item.id, isModal: false)
						},
						label: {
							ListItemView(
								imageURL: URL(string: item.thumbnailUrl),
								imageTag: UiTags.Common().CARD_THUMBNAIL_IMAGE,
								title: item.restaurantName,
								titleTag: UiTags.Orders().RESTAURANT_NAME,
								caption: item.caption,
								captionTag: UiTags.Orders().TRANSACTION_ID,
								showChevron: true,
								chevronTag: UiTags.Orders().ORDER_VIEW_MORE,
								itemTag: UiTags.Orders().ORDER_CARD
							)
						}
					)

					Separator()
				}
			}
		}
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	private func errorView() -> FullScreenErrorView? {
		if viewModel.items.isEmpty {
			return FullScreenErrorView(
				title: Localizable.FoodOrderList.EmptyState.title,
				caption: Localizable.FoodOrderList.EmptyState.caption,
				showIcon: false
			)
		} else {
			return nil
		}
	}
}

//
//  ReviewOrderView.swift
//  SixFlags
//
//  Created by Ada Jiang on 7/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let headerSpacing = CGFloat(2)
}

struct ReviewOrderView: View {
	@Environment(\.dismiss) private var dismiss
	private let restaurantID: RestaurantID
	@StateObject private var viewModel: ViewModel

	@State private var orderResultView: FoodOrderResultView?

	init(restaurantID: RestaurantID) {
		self.restaurantID = restaurantID
		_viewModel = StateObject(wrappedValue: ViewModel(restaurantID: restaurantID))
	}

	var body: some View {
		ZStack {
			AnimatedNavigationHeader(
				headerColor: .clear,
				compactHeader: navigationBarView,
				content: contentView
			)

			if let dropInController = viewModel.dropInController {
				WrappedViewController {
					dropInController
				}
				.ignoresSafeArea(.all)
			}
		}
		.fullScreenCover(item: $orderResultView) { $0 }
		.onChange(of: viewModel.orderState) { orderState in
			switch orderState {
			case .success(let orderID):
				orderResultView = FoodOrderResultView(
					restID: restaurantID,
					orderID: orderID
				)
			case .failed:
				orderResultView = FoodOrderResultView(
					restID: restaurantID,
					orderID: nil
				)
			default:
				return
			}
		}
	}

	private func navigationBarView(scrolled: Bool) -> some View {
		NavigationBarView(
			leadingView: {
				NavigationBackButton(isDarkBackground: scrolled) {
					dismiss()
				}
			},
			backgroundColor: .clear
		)
	}

	@ViewBuilder
	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(alignment: .leading, spacing: .zero) {
			headerView
			itemList
			collectOrderTextView
			itemizedTotalView
			continueButton
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	private var headerView: some View {
		VStack(alignment: .leading, spacing: Layout.headerSpacing) {
			Text(viewModel.restaurantName)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.tertiary.color)
				.accessibilityIdentifier(UiTags.Common().HEADER_SUBTITLE)

			Text(Localizable.ConfirmFoodOrder.Content.title)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.black.color)
		}
		.padding(.bottom, Constants.UI.Padding.large)
	}

	private var itemList: some View {
		VStack {
			ForEach(viewModel.bagItems, id: \.self) { item in
				BagItemView(item: item)
			}
		}
	}

	private var collectOrderTextView: some View {
		Group {
			HStack(spacing: Constants.UI.Padding.small) {
				Asset.Images.Common.clock.image
					.resizable()
					.frame(size: Constants.UI.buttonIconSize)
				Text(Localizable.Checkout.OrderReady.caption)
					.textStyle(.subtitle5)
					.foregroundColor(Asset.Colors.black.color)
					.fixedSize(horizontal: false, vertical: true)
					.padding(.vertical, Constants.UI.Padding.extraLarge)
					.accessibilityIdentifier(UiTags.Checkout().ORDER_MESSAGE)
			}
			Separator()
		}
	}

	@ViewBuilder
	private var itemizedTotalView: some View {
		if let orderTotals = viewModel.orderTotals {
			ItemizedTotalView(orderTotals: orderTotals)
		}
	}

	private var continueButton: some View {
		Button(Localizable.ConfirmFoodOrder.Action.payment) {
			viewModel.startPayment()
		}
		.buttonStyle(PrimaryButtonStyle(isLoading: viewModel.inProgress))
	}
}

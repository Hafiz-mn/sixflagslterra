//
//  OrderDetailView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/25/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct OrderDetailView: View {
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter

	private let isModal: Bool
	@StateObject private var viewModel: ViewModel

	init(orderID: OrderID, isModal: Bool) {
		_viewModel = StateObject(wrappedValue: ViewModel(orderID: orderID))
		self.isModal = isModal
	}

	var body: some View {
		ZStack {
			AnimatedNavigationHeader(
				headerColor: .clear,
				showSpinningLoader: viewModel.inProgress,
				compactHeader: navigationBar,
				content: contentView,
				errorView: errorView()
			)
			directionsButton
		}
	}

	@ViewBuilder
	private func navigationBar(scrolled: Bool) -> some View {
		DismissibleNavigationHeaderView(isScrolled: scrolled, presentationType: isModal ? .sheet : .segue)
	}

	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.extraLarge) {
			headerView

			if !viewModel.inProgress && viewModel.error == nil {
				ToastHeader(
					leadingView: {
						Asset.Images.Passes.Coupons.Icons.dining.image
					},
					backgroundColor: Asset.Colors.Pastel.green.color,
					textContentView: {
						Text(viewModel.statusText)
							.foregroundColor(Asset.Colors.darkGreen.color)
					}
				)
				.accessibilityElement(children: .ignore)
				.accessibilityIdentifier(UiTags.Orders().ORDER_STATUS_TOAST)

				Text(Localizable.FoodOrderDetail.YourOrder.title)
					.textStyle(.header5)
					.foregroundColor(Asset.Colors.black.color)

				ForEach(viewModel.items, id: \.self) { item in
					itemView(item: item)
				}

				if let orderTotals = viewModel.orderTotals {
					ItemizedTotalView(orderTotals: orderTotals)
						.padding(.vertical, -Constants.UI.Padding.extraLarge)
				}
			}
		}
		.padding(.horizontal, Constants.UI.Padding.default)
		.padding(.top, Constants.UI.Padding.extraLarge)
	}

	private var headerView: some View {
		VStack(alignment: .leading, spacing: .zero) {
			Text(viewModel.restaurantName)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.tertiary.color)
				.accessibilityIdentifier(UiTags.Common().HEADER_SUBTITLE)

			Text(viewModel.headerText)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.black.color)
				.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
		}
		.frame(maxWidth: .infinity, alignment: .leading)
	}

	private func itemView(item: FoodOrderItemUiModel) -> some View {
		Group {
			VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
				HStack {
					Text(item.title)
						.textStyle(.bodySemiBold)
						.accessibilityIdentifier(UiTags.Orders().ITEM_NAME)
					Spacer()
					Text(item.price)
						.textStyle(.bodySemiBold)
						.accessibilityIdentifier(UiTags.Orders().ITEM_PRICE)
				}
				.foregroundColor(Asset.Colors.black.color)

				VStack(spacing: .zero) {
					ForEach(item.captions, id: \.self) { caption in
						Text(caption)
							.textStyle(.smallBody)
							.foregroundColor(Asset.Colors.tertiary.color)
					}
				}
			}
			Separator()
		}
	}

	@ViewBuilder
	private var directionsButton: some View {
		if !viewModel.inProgress && viewModel.error == nil && viewModel.showDirectionsCta {
			Button(
				action: {
					viewModel.startWayFinding()
					UIApplication.shared.dismissRoot()
					parkHomeRouter.setTab(to: .map)
				},
				label: {
					Label(
						Localizable.Action.getDirections,
						image: Asset.Images.Common.directions.name
					)
				}
			)
			.buttonStyle(PrimaryButtonStyle())
			.accessibilityIdentifier(UiTags.Orders().DIRECTIONS_CTA)
			.padding(.horizontal, Constants.UI.Padding.default)
			.frame(maxHeight: .infinity, alignment: .bottom)
			.padding(.bottom, Constants.UI.Padding.screenBottom)
		}
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = viewModel.error {
			return FullScreenErrorView(caption: error)
		} else {
			return nil
		}
	}
}

//
//  YourBagView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let headerSpacing = CGFloat(2)
}

struct BagView: View {
	@Environment(\.dismiss) private var dismiss
	private let restaurantID: RestaurantID
	@StateObject private var viewModel: ViewModel

	@State private var sheet: Sheet?
	@State private var segue: Segue?
	@State private var isPresentingDetailView = false

	init(restaurantID: RestaurantID) {
		self.restaurantID = restaurantID
		_viewModel = StateObject(wrappedValue: ViewModel(restaurantID: restaurantID))
	}

	var body: some View {
		NavigationView {
			ZStack {
				AnimatedNavigationHeader(
					headerColor: .clear,
					compactHeader: navigationBarView,
					content: contentView
				)

				if viewModel.showConfirmRemoveDialog {
					alertView
				}
			}
			.animation(.easeInOut, value: viewModel.showConfirmRemoveDialog)
			.sheet(item: $sheet) { $0.destination }
			.segue(to: $segue) { $0.destination }
			.onChange(of: viewModel.shouldNavigateBack) { shouldNavigateBack in
				// adding segue == nil check to prevent FoodOrderResult from getting dismissed when shouldNavigateBack changes to true after orderState is set to success/failed to dismiss BagView
				if shouldNavigateBack && segue == nil {
					dismiss()
				}
			}
		}
	}

	private func navigationBarView(scrolled: Bool) -> some View {
		NavigationBarView(
			trailingView: {
				NavigationCloseButton(isDarkBackground: scrolled) {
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
			buttonStack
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

			Text(Localizable.Checkout.YourBag.label)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.black.color)
		}
		.padding(.bottom, Constants.UI.Padding.large)
	}

	private var itemList: some View {
		VStack {
			ForEach(viewModel.bagItems, id: \.self) { item in
				BagItemView(
					item: item,
					onPlusTap: {
						viewModel.increaseItemQuantity(lineId: item.lineId)
					},
					onMinusTap: {
						viewModel.decreaseItemQuantity(lineId: item.lineId)
					},
					onEditTap: {
						sheet = .menuItem(itemID: item.itemId, cartItemID: item.lineId)
					}
				)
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
			ItemizedTotalView(orderTotals: orderTotals, retryAction: viewModel.reloadTotals)
		}
	}
// MARK: - Implement apply pass and review order button
	private var buttonStack: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			Button(viewModel.hasAddedCredits ? Localizable.Checkout.ApplyDining.cta: Localizable.DiningPass.ApplyDiningPass.label) {
				self.isPresentingDetailView = true
			}
			.buttonStyle(SecondaryButtonStyle())
			.accessibilityIdentifier(UiTags.Checkout().DINING_PASS_CTA)
			.disabled(!viewModel.displayDiningPassCTA) // Guest who doesn't have dining product 'Apply Dining Pass' disabled else enabled.
			.fullScreenCover(isPresented: $isPresentingDetailView) {
				SelectPassholdersView()
			}

			if viewModel.displayCheckoutCTA {
				Button(Localizable.Checkout.Review.cta) {
					segue = .reviewOder(restaurantID)
				}
				.buttonStyle(PrimaryButtonStyle())
				.accessibilityIdentifier(UiTags.Checkout().PAYMENT_CTA)
				.disabled(!viewModel.enableCTAs)
			}
		}
	}

	private var alertView: some View {
		AlertView(
			title: Localizable.Bag.RemoveAlert.title,
			primaryCTATitle: Localizable.Bag.RemoveAlert.action,
			primaryCTAAction: {
				viewModel.confirmRemoveItem()
			},
			primaryCTATag: UiTags.Checkout().REMOVE_ITEM,
			secondaryCTATitle: Localizable.Action.cancel,
			secondaryCTAAction: {
				viewModel.cancelRemoveItem()
			},
			secondaryCTATag: UiTags.Checkout().CANCEL_REMOVE_ITEM,
			closeAction: {
				viewModel.cancelRemoveItem()
			}
		)
	}
}

extension BagView {
	private enum Segue {
		case selectPassholders
		case reviewOder(RestaurantID)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .selectPassholders:
				SelectPassholdersView()
			case .reviewOder(let restaurantID):
				ReviewOrderView(restaurantID: restaurantID)
			}
		}
	}

	private enum Sheet: Identifiable {
		case menuItem(itemID: MenuItemID, cartItemID: CartItemID)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .menuItem(itemID: let itemID, cartItemID: let cartItemID):
				MenuItemDetailView(itemID: itemID, cartItemID: cartItemID)
			}
		}

		var id: String {
			switch self {
			case .menuItem(itemID: let itemID, cartItemID: let cartItemID):
				return itemID + cartItemID
			}
		}
	}
}

struct BagView_Previews: PreviewProvider {
	static var previews: some View {
		BagView(restaurantID: 42723)
	}
}

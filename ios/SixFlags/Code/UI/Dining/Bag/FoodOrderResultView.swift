//
//  FoodOrderResultView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/11/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let headerSpacing = CGFloat(2)
	static let headerPadding = EdgeInsets(top: 29, leading: 0, bottom: 40, trailing: 0)
	static let checkIconSize = CGSize(width: 52, height: 52)
	static let checkIconStrokeWidith = CGFloat(4)
	static let orderNumberPadding = CGFloat(40)
	static let totalSpacing = CGFloat(33)
	static let errorPadding = CGFloat(12)
}

struct FoodOrderResultView: View {
	let id: String
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter

	@Environment(\.dismiss) private var dismiss

	@StateObject private var viewModel: ViewModel
	@State private var orderDetailView: OrderDetailView?

	init(restID: RestaurantID, orderID: OrderID?) {
		_viewModel = StateObject(wrappedValue: ViewModel(restID: restID, orderID: orderID))
		self.id = restID.string + (orderID ?? "")
	}

	var body: some View {
		NavigationView {
			ZStack(alignment: .top) {
				VStack(alignment: .center, spacing: Constants.UI.Padding.extraLarge) {
					headerView

					if viewModel.error == nil {
						orderNumberView
						Separator()
						itemizedTotalView
					} else {
						Spacer()
						errorView
					}

					Spacer()
					buttonsView
				}
				.padding(.horizontal, Constants.UI.Padding.default)
				.onAppear {
					if viewModel.error == nil {
						SixFlagsReviewController.requestReview()
					}
				}

				navigationBarView
			}
			.hideNavigationBar()
			.segue(to: $orderDetailView) { $0 }
		}
	}

	private var navigationBarView: some View {
		NavigationBarView(
			trailingView: {
				NavigationCloseButton() {
					UIApplication.shared.dismissRoot()
				}
			},
			backgroundColor: .clear
		)
	}

	private var headerView: some View {
		VStack(spacing: Layout.headerSpacing) {
			Text(viewModel.restaurantName)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.tertiary.color)
				.accessibilityIdentifier(UiTags.Common().HEADER_SUBTITLE)
			Text(viewModel.headerText)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
		}
		.padding(Layout.headerPadding)
	}

	private var orderNumberView: some View {
		ZStack(alignment: .top) {
			VStack {
				Text(Localizable.FoodOrderResult.OrderNumber.label)
					.textStyle(.bodySemiBold)
					.foregroundColor(Asset.Colors.tertiary.color)

				Text(viewModel.orderNumber)
					.textStyle(.header5)
					.foregroundColor(Asset.Colors.navyBlue.color)
					.accessibilityIdentifier(UiTags.Checkout().ORDER_NUMBER)
			}
			.padding(.vertical, Layout.orderNumberPadding)
			.frame(maxWidth: .infinity)
			.background(Asset.Colors.tertiaryLight.color)
			.cornerRadius(Constants.UI.Padding.default)

			Image(Asset.Images.Dining.check.name)
				.resizable()
				.foregroundColor(Asset.Colors.white.color)
				.padding(5)
				.frame(size: Layout.checkIconSize)
				.background(Asset.Colors.green.color)
				.cornerRadius(Constants.UI.cornerRadius)
				.overlay(
					RoundedRectangle(cornerRadius: Constants.UI.cornerRadius)
						.stroke(Asset.Colors.white.color, lineWidth: Layout.checkIconStrokeWidith)
				)
				.offset(y: -Layout.checkIconSize.height / 2)
		}
	}

	private var itemizedTotalView: some View {
		ItemizedTotalView(orderTotals: viewModel.orderTotals)
	}

	private var buttonsView: some View {
		VStack {
			if viewModel.error == nil {
				if viewModel.showSecondaryCTA {
					viewOrderButton
						.buttonStyle(SecondaryButtonStyle())
					getDirectionsButton
				} else {
					viewOrderButton
						.buttonStyle(PrimaryButtonStyle())
				}
			} else {
				// TODO: unhide button when action becomes available
//				WIPButton(viewModel.primaryCTAText)
//					.buttonStyle(PrimaryButtonStyle())
			}
		}
	}

	private var viewOrderButton: some View {
		Button(viewModel.secondaryCTAText) {
			orderDetailView = OrderDetailView(orderID: viewModel.orderID, isModal: false)
		}
		.accessibilityIdentifier(UiTags.Checkout().VIEW_ORDER)
	}

	private var getDirectionsButton: some View {
		Button(
			action: {
				viewModel.startWayFinding()
				UIApplication.shared.dismissRoot()
				parkHomeRouter.setTab(to: .map)
			},
			label: {
				Label(viewModel.primaryCTAText, image: Asset.Images.Common.directions.name)
			}
		)
		.buttonStyle(PrimaryButtonStyle())
		.accessibilityIdentifier(UiTags.Checkout().GET_DIRECTIONS)
	}

	private var errorView: some View {
		VStack(alignment: .center, spacing: .zero) {
			Image(Asset.Images.Common.alertTriangle.name)
				.resizable()
				.frame(size: Constants.UI.buttonIconSize)
				.padding(.bottom, Layout.errorPadding)

			Text(Localizable.General.error)
				.textStyle(.header5)
				.foregroundColor(Asset.Colors.black.color)
				.padding(.bottom, Layout.headerSpacing)

			Text(viewModel.error ?? "")
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.tertiary.color)
				.multilineTextAlignment(.center)
		}
	}
}

extension FoodOrderResultView: Identifiable {}

//
//  OrderDetailsListView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/3/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let spacing = Constants.UI.Padding.small
	static let orderNumberOpacity = CGFloat(0.7)
	static let headerBottomPadding = CGFloat(40)
	static let buttonsBackgroundHeight = CGFloat(100)
}

struct OrderDetailsListView: View {
	@Environment(\.dismiss) private var dismiss
	private let viewModel: OrderDetailsViewModel
	@ObservedObject private var state: StateObserver<OrderDetailsState, OrderDetailsAction>
	@State private var lookUpPassSuccessSegue: LookUpPassSuccessView?

	init(
		orderNumber: OrderNumber
	) {
		viewModel = ViewModelProvider.shared.getOrderDetailsViewModel(orderNumber: orderNumber)
		state = StateObserver(viewModel)
	}

	var body: some View {
		ZStack {
			AnimatedNavigationHeader(
				headerColor: .clear,
				backgroundColor: .clear,
				showSpinningLoader: state.value.inProgress,
				compactHeader: navigationBarView,
				content: { _, _ in
					headerView
					listView
				},
				errorView: errorView()
			)

			buttonsView
		}
		.segue(to: $lookUpPassSuccessSegue, destination: { $0 })
	}

	private func navigationBarView(scrolled: Bool) -> some View {
		NavigationBarView(
			leadingView: {
				NavigationBackButton(isDarkBackground: scrolled) {
					dismiss()
				}
			},
			trailingView: {
				NavigationCloseButton(isDarkBackground: scrolled) {
					UIApplication.shared.dismissRoot()
				}
			},
			backgroundColor: .clear
		)
		.animation(.easeInOut, value: scrolled)
	}

	private var headerView: some View {
		VStack(alignment: .leading, spacing: Layout.spacing) {
			Text(state.value.orderDateText)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.black.color)
				.accessibilityIdentifier(UiTags.UploadPass().PASS_DATE)
			Text(state.value.orderNumber)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.opacity(Layout.orderNumberOpacity)
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.padding(.top, Constants.UI.Padding.extraLarge)
		.padding(.bottom, Layout.headerBottomPadding)
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	@ViewBuilder
	private var listView: some View {
		if !state.value.inProgress && state.value.errorMessage == nil {
			VStack(spacing: Layout.spacing) {
				if state.value.orderItems.isEmpty {
					Text(Localizable.OrderDetails.EmptyState.message)
						.textStyle(.bodySemiBold)
						.multilineTextAlignment(.center)
				} else {
					ForEach(state.value.orderItems, id: \.self) { item in
						OrderDetailsItemView(
							orderItem: item,
							addAction: {
								viewModel.onViewAction(action: .AddOrderItem(id: $0))
								lookUpPassSuccessSegue = LookUpPassSuccessView(
									flowType: .singlePass,
									successTitle: item.name,
									homeParkID: item.homeParkId
								)
							}
						)
					}
				}
			}
			.frame(maxWidth: .infinity)
			.padding(.horizontal, Constants.UI.Padding.default)
			.padding(.bottom, Layout.buttonsBackgroundHeight)
		}
	}

	@ViewBuilder
	private var buttonsView: some View {
		if !state.value.inProgress && state.value.errorMessage == nil {
			VStack {
				Spacer()
				VStack(spacing: Constants.UI.Padding.small) {
					Button(Localizable.OrderDetails.AddAll.label) {
						viewModel.onViewAction(action: .AddAllOrderItems())
						guard let parkID = state.value.orderItems.first?.homeParkId else {
							return
						}
						let passCount = state.value.orderItems.count
						let successTitle = passCount == 1 ? Localizable.LookUpSuccess.MultiPass.singularTitle(1) : Localizable.LookUpSuccess.MultiPass.pluralTitle(passCount)
						lookUpPassSuccessSegue = LookUpPassSuccessView(
							flowType: .multiPass,
							successTitle: successTitle,
							homeParkID: parkID
						)
					}
					.disabled(!state.value.shouldEnableAddAllCta)
					.buttonStyle(PrimaryButtonStyle())
				}
				.frame(height: Layout.buttonsBackgroundHeight, alignment: .bottom)
				.padding([.horizontal, .bottom], Constants.UI.Padding.default)
				.background(
					LinearGradient(colors: [.white, .white, .clear], startPoint: .bottom, endPoint: .top)
						.edgesIgnoringSafeArea(.bottom)
				)
			}
		}
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = state.value.errorMessage {
			return FullScreenErrorView(caption: error) {
				viewModel.onViewAction(action: .Retry())
			}
		} else {
			return nil
		}
	}
}

struct OrderDetailsListView_Previews: PreviewProvider {
	static var previews: some View {
		OrderDetailsListView(orderNumber: "")
	}
}

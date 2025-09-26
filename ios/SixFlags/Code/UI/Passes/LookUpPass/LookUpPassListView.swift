//
//  LookUpPassListView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/3/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct LookUpPassListView: View {
	@Environment(\.dismiss) private var dismiss
	@Environment(\.safeAreaInsets) private var safeAreaInsets

	private let tryAgainAction: () -> Void
	private let contactAction: (() -> Void)?

	private let viewModel: OrdersViewModel
	@ObservedObject private var state: StateObserver<OrdersState, OrdersAction>
	@State private var segue: Segue?

	init(
		email: String,
		phone: String,
		tryAgainAction: @escaping () -> Void,
		contactAction: (() -> Void)?
	) {
		viewModel = ViewModelProvider.shared.getOrdersViewModel(email: email, phone: phone)
		state = StateObserver(viewModel)
		self.tryAgainAction = tryAgainAction
		self.contactAction = contactAction
	}

	var body: some View {
		AnimatedNavigationHeader(
			headerColor: .clear,
			backgroundColor: .clear,
			showSpinningLoader: state.value.inProgress,
			compactHeader: navigationBarView,
			content: contentView
		)
		.segue(to: $segue) { $0.destination }
	}

	private func navigationBarView(scrolled: Bool) -> some View {
		NavigationBarView(
			trailingView: {
				NavigationCloseButton(isDarkBackground: scrolled) {
					UIApplication.shared.dismissRoot()
				}
			},
			backgroundColor: .clear
		)
	}

	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(spacing: .zero) {
			LookUpPassHeaderView(isSpacingDynamic: false)

			if let error = state.value.errorMessage {
				UploadPassErrorView(
					errorText: error,
					purchasePassAction: {
						segue = .selectPark
					},
					tryAgainAction: tryAgainAction,
					contactAction: contactAction
				)
				.frame(maxWidth: .infinity, maxHeight: .infinity)
				.padding(.horizontal, Constants.UI.Padding.default)
			} else {
				VStack(spacing: Constants.UI.Padding.small) {
					ForEach(state.value.orders, id: \.self) { order in
						Button(
							action: {
								segue = .orderDetails(order.number)
							},
							label: {
								LookUpPassItemView(order: order)
							}
						)
					}
					Spacer()
				}
				.padding(.horizontal, Constants.UI.Padding.default)
			}
		}
		// set correct minHeight of VStack to make sure Spacers expand properly in ScrollView
		.frame(minHeight: UIScreen.main.bounds.height - Constants.UI.NavigationBar.height - safeAreaInsets.top - safeAreaInsets.bottom)
	}
}

extension LookUpPassListView {
	private enum Segue {
		case orderDetails(String)
		case selectPark

		@ViewBuilder
		var destination: some View {
			switch self {
			case .orderDetails(let orderNumber):
				OrderDetailsListView(orderNumber: orderNumber)
			case .selectPark:
				SelectParkListView(isBuyPassFlow: true)
			}
		}
	}
}

struct LookUpPassListView_Previews: PreviewProvider {
	static var previews: some View {
		LookUpPassListView(
			email: "seasonpass23@notreal.com",
			phone: "5551112023",
			tryAgainAction: {},
			contactAction: {}
		)
	}
}

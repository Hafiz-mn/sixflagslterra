//
//  ReviewOrderViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 7/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import BraintreeDropIn
import Foundation
import FueledUtilsCombine
import PassKit
import SixFlagsKMM

extension ReviewOrderView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel: ConfirmFoodOrderViewModel
		private var state: StateObserver<ConfirmFoodOrderState, ConfirmFoodOrderAction>

		@Published private(set) var inProgress = false
		@Published private(set) var bagItems = [BagItemUiModel]()
		@Published private(set) var orderState = OrderState.none
		@Published private(set) var orderTotals: OrderTotalUiModel?
		@Published private(set) var restaurantName = ""
		@Published private(set) var paymentState = PaymentState.none

		@Published private(set) var dropInController: UIViewController?
		private var brainTreeToken: String?
		private var applePayHandler: ApplePayHandler?

		init(restaurantID: RestaurantID) {
			viewModel = ViewModelProvider.shared.getConfirmFoodOrderViewModel(restaurantId: restaurantID)
			state = StateObserver(viewModel)

			state.$value
				.sink { [weak self] in
					self?.bagItems = $0.bagItems
					self?.inProgress = $0.inProgress
					self?.orderState = OrderState($0.orderState)
					self?.orderTotals = $0.orderTotals
					self?.restaurantName = $0.restaurantName
					self?.paymentState = PaymentState($0.paymentState)
				}
				.store(in: &combineExtensions.cancellables)

			$paymentState
				.sink(receiveValue: handlePaymentState)
				.store(in: &combineExtensions.cancellables)
		}

		func startPayment() {
			viewModel.onViewAction(action: .StartPayment())
		}

		func cancelPayment() {
			viewModel.onViewAction(action: .CancelPayment())
		}

		func completeOrder(paymentNonce: String, paymentType: String) {
			viewModel.onViewAction(action: .CompleteOrder(paymentNonce: paymentNonce, paymentType: paymentType))
		}

		func paymentFailed(cause: String?) {
			viewModel.onViewAction(action: .PaymentFailed(cause: cause))
		}

		private func handlePaymentState(state: PaymentState) {
			switch state {
			case .processPayment(let token, let total):
				brainTreeToken = token
				presentDropIn(token: token, total: total)
			case .none, .unknown:
				dropInController = nil
			}
		}

		private func presentDropIn(token: String, total: Double) {
			let request = BTDropInRequest()
			request.paypalDisabled = true
			request.venmoDisabled = true
			#if DEBUG
			// In order to test Apple Pay in DEBUG, make sure to use SixFlag's BundleID and provisioning Profile
			request.applePayDisabled = false
			#elseif PRODUCTION
			request.applePayDisabled = false
			#else
			request.applePayDisabled = true
			#endif

			let controller = BTDropInController(authorization: token, request: request) { [weak self] controller, result, error in
				if let error {
					self?.paymentFailed(cause: error.userFriendlyDescription)
				} else if result?.isCanceled == true {
					self?.cancelPayment()
				} else if let result {
					self?.handleDropInResult(result: result, controller: controller, token: token, total: total)
				}
				self?.dropInController = nil
			}
			dropInController = controller
		}

		private func handleDropInResult(result: BTDropInResult, controller: BTDropInController, token: String, total: Double) {
			switch result.paymentMethodType {
			case .masterCard, .discover, .visa, .AMEX:
				if let paymentMethod = result.paymentMethod {
					completeOrder(paymentNonce: paymentMethod.nonce, paymentType: paymentMethod.type)
				}
			case .applePay:
				if let brainTreeAPIClient = BTAPIClient(authorization: token) {
					applePayHandler = ApplePayHandler(
						brainTreeAPIClient: brainTreeAPIClient,
						completeOrder: completeOrder(paymentNonce:paymentType:),
						paymentFailed: paymentFailed(cause:),
						cancelPayment: cancelPayment
					)
					applePayHandler!.setupPaymentRequest(total: total)
				} else {
					paymentFailed(cause: "Invalid token")
				}
			default:
				break
			}
		}
	}
}

extension ReviewOrderView.ViewModel {
	enum PaymentState: Equatable {
		case none
		case processPayment(token: String, totalAmount: Double)
		case unknown

		init(_ state: BagPaymentState) {
			if state is BagPaymentState.None {
				self = .none
			} else if let state = state as? BagPaymentState.ProcessPayment {
				self = .processPayment(token: state.token, totalAmount: state.totalAmount)
			} else {
				LogError("unknown BagPaymentState:\(state)")
				self = .unknown
			}
		}
	}
}

//
//  ApplePayHandler.swift
//  SixFlags
//
//  Created by Ada Jiang on 7/12/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import BraintreeDropIn
import Foundation
import PassKit

final class ApplePayHandler: NSObject {
	private let applePayClient: BTApplePayClient
	private let completeOrder: (String, String) -> Void
	private let paymentFailed: (String?) -> Void
	private let cancelPayment: () -> Void
	private var didAuthorizePayment = false

	init(
		brainTreeAPIClient: BTAPIClient,
		completeOrder: @escaping (String, String) -> Void,
		paymentFailed: @escaping (String?) -> Void,
		cancelPayment: @escaping () -> Void
	) {
		self.applePayClient = BTApplePayClient(apiClient: brainTreeAPIClient)
		self.completeOrder = completeOrder
		self.paymentFailed = paymentFailed
		self.cancelPayment = cancelPayment
	}

	func setupPaymentRequest(total: Double) {
		applePayClient.paymentRequest { [weak self] paymentRequest, error in
			if let paymentRequest {
				paymentRequest.merchantIdentifier = Constants.ApplePay.MerchantIdentifier
				// Currently the country is hard-coded to 'US' as ApplePay is not supported
				// in the international parks, and the API only returns a user-readable country string,
				// not an ISO country code.
				paymentRequest.countryCode = Constants.ApplePay.DefaultCountryCode
				paymentRequest.currencyCode = Constants.ApplePay.DefaultCurrencyCode

				// Order is important here! The final summary item will be used as the total
				// value for the payment request
				paymentRequest.paymentSummaryItems = [
					PKPaymentSummaryItem(label: Constants.ApplePay.PaymentSummaryLabel, amount: NSDecimalNumber(string: total.string)),
				]

				paymentRequest.supportedNetworks = [.amex, .visa, .masterCard, .discover]
				paymentRequest.merchantCapabilities = PKMerchantCapability.capability3DS
				let controller = PKPaymentAuthorizationController(paymentRequest: paymentRequest)
				controller.delegate = self
				controller.present() { presented in
					// An invalid paymentRequest(e.g. invalid PKPaymentSummaryItem) would cause
					// failure in presenting PKPaymentAuthorizationController
					if !presented {
						self?.paymentFailed("Invalid payment request")
					}
				}
			} else if let error {
				self?.paymentFailed(error.userFriendlyDescription)
			} else {
				self?.paymentFailed("Failed to create payment request")
			}
		}
	}
}

extension ApplePayHandler: PKPaymentAuthorizationControllerDelegate {
	func paymentAuthorizationController(_ controller: PKPaymentAuthorizationController, didAuthorizePayment payment: PKPayment, handler completion: @escaping (PKPaymentAuthorizationResult) -> Void) {
		didAuthorizePayment = true
		applePayClient.tokenizeApplePay(payment) { [weak self] nonce, error in
			if let nonce {
				self?.completeOrder(nonce.nonce, "Apple Pay")
			} else if let error {
				self?.paymentFailed(error.localizedDescription)
			} else {
				self?.paymentFailed("Failed to authorize payment")
			}
			controller.dismiss()
		}
	}

	// triggered when close button tapped or payment is authorized
	func paymentAuthorizationControllerDidFinish(_ controller: PKPaymentAuthorizationController) {
		// cancelPayment set inProgress to false, which re-enables continue payment cta, we only want to re-enable cta if user taps x button, not after user has authorized payment(completeOrder API/continue payment cta is still in progress)
		if !didAuthorizePayment {
			controller.dismiss()
			cancelPayment()
		}
	}
}

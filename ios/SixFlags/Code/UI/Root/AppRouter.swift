//
//  AppRouter.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/22/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import FirebaseDynamicLinks
import UIKit

final class AppRouter: ObservableObject {
	@Published private(set) var deepLinkDestination = DeepLinkDestination.none

	// Bool indicates if we are presenting buy pass flow
	private let presentSelectParkSubject = PassthroughSubject<Bool, Never>()
	let presentSelectParksPublisher: AnyPublisher<Bool, Never>

	init() {
		presentSelectParksPublisher = presentSelectParkSubject.eraseToAnyPublisher()
	}

	func presentSelectPark(isBuyPassFlow: Bool) {
		presentSelectParkSubject.send(isBuyPassFlow)
	}
}

extension AppRouter {
	/// Because we don't know if the URL is long or short, always set `deepLinkDestination` using this method
	func handleDeepLink(withURL url: URL) {
		DynamicLinks.dynamicLinks().handleUniversalLink(url) { [unowned self] dynamicLink, error in
			if let error {
				LogError("Firebase failed to handle Universal link: \(error.localizedDescription)")
			}

			if let destination = DeepLinkDestination.create(withURL: url) {
				deepLinkDestination = destination
			} else if let dynamicLinkUrl = dynamicLink?.url, let destination = DeepLinkDestination.create(withURL: dynamicLinkUrl) {
				deepLinkDestination = destination
			}
		}
	}

	func resetDeepLink() {
		deepLinkDestination = .none
	}
}

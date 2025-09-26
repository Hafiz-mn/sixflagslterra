//
//  ParkHomeRouter.swift
//  SixFlags
//
//  Created by Ada Jiang on 5/5/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import SixFlagsKMM

final class ParkHomeRouter: ObservableObject {
	private let _userDidReselectTab: PassthroughSubject<Void, Never> = .init()
	let userDidReselectTab: AnyPublisher<Void, Never>

	private let presentChatSubject: PassthroughSubject<URL, Never> = .init()
	let presentChatPublisher: AnyPublisher<URL, Never>

	@Published private(set) var selectedParkTab = ParkHomeRootView.Tab.park {
		didSet {
			if oldValue == selectedParkTab && selectedParkTab != .map {
				_userDidReselectTab.send()
			}
		}
	}

	init() {
		userDidReselectTab = _userDidReselectTab.eraseToAnyPublisher()
		presentChatPublisher = presentChatSubject.eraseToAnyPublisher()
	}

	func setTab(to tab: ParkHomeRootView.Tab, isUserAction: Bool = false) {
		selectedParkTab = tab
		guard isUserAction else {
			return
		}
		switch tab {
		case .park:
			break
		case .rides:
			AnalyticsManager.Events.Rides.viewedRides(origin: .userTapTabBarRides).log()
		case .passes:
			AnalyticsManager.Events.Passes.viewedMyPasses(origin: .userTapTabBarPasses, park: nil, passCount: nil).log()
		case .map:
			AnalyticsManager.Events.ParkMap.viewedMap(origin: .userTapTabBarMap, park: nil).log()
		case .dining:
			AnalyticsManager.Events.Dining.viewedDining(origin: .userTapTabBarDining).log()
		}
	}

	func presentChat(url: URL) {
		presentChatSubject.send(url)
	}
}

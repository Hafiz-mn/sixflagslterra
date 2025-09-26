//
//  QuantumMetricsApplicationService.swift
//  SixFlags
//
//  Created by Krishna Yekkala on 10/9/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import ArkanaKeys
import QMNative
import SixFlagsKMM

final class AnalyticsQuantumMetricsApplicationService: NSObject, ApplicationService, QMSessionManager {
	static let shared = AnalyticsQuantumMetricsApplicationService()
	var sessionId: String?
	var userId: String?

	func application(_ application: UIApplication, willFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
		true
	}

	func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
		setupQuantumMetrics()
		return true
	}

	func setupQuantumMetrics() {
		QMNative.initialize(
			withSubscription: ArkanaKeys.Global().quantumMetricsSubscription,
			uid: ArkanaKeys.Global().quantumMetricsUID
		)

		var browserString = "sixflagsapp.ios.prod"
		#if DEBUG
		browserString = "sixflagsapp.ios.dev"
		#endif

		QMNative.setBrowserString(browserString)
		getQMSession { sessionData in
			LogDebug("Quantum Metric Session \(sessionData)")
		}
	}

	func getQMSession(onSuccess: @escaping (SessionData) -> Void) {
		if let user = userId, let sessionId = sessionId {
			onSuccess(SessionData(sessionId: sessionId, userId: user))
		} else {
			LogDebug("Quantum Metric session not found. Attempting...")
			QMNative.gotSessionCookieCallback { session, user in
				if let sessionCookie = session {
					self.sessionId = session
					LogDebug("Quantum Metric Session Cookie: \(sessionCookie)")
				}
				if let user {
					self.userId = user
					LogDebug("Quantum Metric User: \(user)")
				}
			}
		}
	}

	func startSession() {
	}
}

//
//  QuantumMetricsAnalyticsService.swift
//  SixFlags
//
//  Created by Krishna Yekkala on 10/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import FirebaseCore
import QMNative
import SixFlagsKMM

public final class QuantumMetricsAnalyticsService: QuantumMService {
	public static let shared = QuantumMetricsAnalyticsService()
	public var cookie: String?
	private init() {
		Task {
			QMNative.gotSessionCookieCallback { session, user in
				if let sessionCookie = session {
					LogDebug("Quantum Metric Session Cookie: \(sessionCookie)")
					self.cookie = sessionCookie
				}
				if let user {
					LogDebug("Quantum Metric User: \(user)")
				}
			}
		}
	}

	public func interceptorQuantumMetric(url: String) {
	}

	public func logError(id: Int32, error: String) {
	}

	public func logQuantumMetricEvent(event: AnalyticsEvent) {
		QMNative.sendEvent(withID: 42, value: event.key)
	}

	public func logQuantumMetricEvent(id: Int32, eventType: String) {
	}

	public func resetQuantumMetricSession() {
	}

	public func stopQuantumMetric() {
	}
}

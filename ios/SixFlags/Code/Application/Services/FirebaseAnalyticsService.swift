//
//  FirebaseAnalyticsService.swift
//  SixFlags
//
//  Created by Ciaran Sloan on 25/05/2023.
//  Copyright © 2023 Fueled. All rights reserved.
//

import FirebaseAnalytics
import FirebaseCore
import FirebaseCrashlytics
import FirebaseInstallations
import SixFlagsKMM

public final class FirebaseAnalyticsService: AnalyticsService {
	public static let shared = FirebaseAnalyticsService()
	private var deviceID: String?

	private init() {
		Task {
			let deviceID = try await Installations.installations().installationID()
			AnalyticsProvider.shared.setDeviceId(id: deviceID)
			self.deviceID = deviceID
		}
	}

	public func logEvent(event: AnalyticsEvent) {
		var parameters = event.params
		if parameters["id"] == nil, let deviceID {
			parameters["id"] = deviceID
		}
		Analytics.logEvent(event.key, parameters: parameters)
	}

	public func logNonFatal(error: NonFatalError) {
		Crashlytics.crashlytics().log(error.log ?? "")
		Crashlytics.crashlytics().record(
			error: NSError(
				domain: error.domain,
				code: Int(error.code),
				userInfo: error.properties
			)
		)
	}

	public func setUserProperties(props: [String: String]) {
		props.forEach {
			Analytics.setUserProperty($0.value, forName: $0.key)
		}
	}
}

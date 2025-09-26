//
//  FirebaseApplicationService.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 5/23/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import FirebaseCore
import SixFlagsKMM
import UIKit

final class FirebaseApplicationService: NSObject, ApplicationService {
	func application(_ application: UIApplication, willFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
		/// Firebase documentation advises adding a command-line argument to enable debugging,
		/// however this does not work when shipping Snapshot builds.
		/// Instead we can add the argument manually before Firebase is enabled.
		///
		/// Because this could result in extraneous event API calls, only uncomment when debugging.
		#if DEBUG || SNAPSHOT
		var newArguments = ProcessInfo.processInfo.arguments
		newArguments.append("-FIRDebugEnabled")
		// Uncomment the following line to test analytics events in Firebase debugger
		// ProcessInfo.processInfo.setValue(newArguments, forKey: "arguments")
		#endif
		return true
	}

	func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
		FirebaseApp.configure()

		/// InjectApplicationKt.injectApplication needs to be called as early in the app launch as possible
		/// but _after_ Firebase is configured.
		///
		/// While it makes sense to add to a separate ApplicationService (such as EnvironmentApplicationService)
		/// this placement ensures proper order of operations.
		InjectApplicationKt.injectApplication(
			dynamicLinkGenerator: IOSDynamicLinkGenerator.shared,
			qmSessionManager: AnalyticsQuantumMetricsApplicationService.shared,
			analyticsService: FirebaseAnalyticsService.shared,
			remoteConfigHelper: IOSRemoteConfigHelper.shared,
			appDeclaration: { _ in }
		)
		return true
	}
}

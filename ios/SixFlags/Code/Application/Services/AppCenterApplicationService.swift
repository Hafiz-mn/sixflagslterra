//
//  AppCenterApplicationService.swift
//  SixFlags
//
//  Created by Robert Deans on 3/3/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import AppCenter
import AppCenterCrashes
import ArkanaKeys
import UIKit

final class AppCenterApplicationService: NSObject, ApplicationService {
	private static let maxFileSize = 7 * 1000 * 1000

	func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
		Crashes.delegate = self
		#if !DEBUG
		AppCenter.start(
			withAppSecret: ArkanaKeys.Global().appCenterSecretIOS,
			services: [
				Crashes.self,
			]
		)
		#endif

		return false
	}
}

extension AppCenterApplicationService: CrashesDelegate {
	func attachments(with crashes: Crashes, for errorReport: ErrorReport) -> [ErrorAttachmentLog]? {
		nil
	}
}

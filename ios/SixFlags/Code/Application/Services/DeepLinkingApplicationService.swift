//
//  DeepLinkingApplicationService.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 5/26/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import FirebaseDynamicLinks
import UIKit

final class DeepLinkingApplicationService: NSObject, ApplicationService {
	/// Handle custom URL scheme links (from the installation flow) here.
	func application(_ app: UIApplication, open url: URL, options: [UIApplication.OpenURLOptionsKey: Any] = [:]) -> Bool {
		if
			let url = DynamicLinks.dynamicLinks().dynamicLink(fromCustomSchemeURL: url)?.url,
			let sceneDelegate = app.connectedScenes.first?.delegate as? SceneDelegate
		{
			sceneDelegate.appRouter.handleDeepLink(withURL: url)
			return true
		}
		return false
	}
}

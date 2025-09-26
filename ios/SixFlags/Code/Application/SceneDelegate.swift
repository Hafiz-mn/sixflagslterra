//
//  SceneDelegate.swift
//  SixFlags
//
//  Created by Robert Deans on 2/3/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

final class SceneDelegate: UIResponder, UISceneDelegate {
	@ObservedObject var appRouter = AppRouter()

	var window: UIWindow?

	func scene(_ scene: UIScene, willConnectTo session: UISceneSession, options connectionOptions: UIScene.ConnectionOptions) {
		guard let windowScene = scene as? UIWindowScene else {
			return
		}
		if let url = connectionOptions.userActivities.first?.webpageURL ?? connectionOptions.urlContexts.first?.url {
			// Here we handle an app launch caused by a deep link.
			appRouter.handleDeepLink(withURL: url)
		}
		let window = UIWindow(windowScene: windowScene)
		window.rootViewController = UIHostingController(
			rootView: RootView(appRouter: appRouter)
		)
		self.window = window
		window.makeKeyAndVisible()
	}

	func sceneDidBecomeActive(_ scene: UIScene) {
		UIApplication.shared.applicationIconBadgeNumber = 0
	}

	/// Here we handle Universal links from other apps.
	func scene(_ scene: UIScene, continue userActivity: NSUserActivity) {
		if let url = userActivity.webpageURL {
			appRouter.handleDeepLink(withURL: url)
		}
	}

	/// This method is here if we receive a deep link from an unexpected source.
	func scene(_ scene: UIScene, openURLContexts URLContexts: Set<UIOpenURLContext>) {
		if let url = URLContexts.first?.url {
			appRouter.handleDeepLink(withURL: url)
		}
	}
}

//
//  NotificationApplicationService.swift
//  SixFlags
//
//  Created by Robert Deans on 2/15/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import FirebaseCore
import FirebaseMessaging
import SixFlagsKMM
import UIKit
import UserNotifications

final class NotificationApplicationService: NSObject, ApplicationService {
	static let shared = NotificationApplicationService()
	private let notificationCenter = UNUserNotificationCenter.current()

	override private init() {
		super.init()
	}

	func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
		application.registerForRemoteNotifications()
		notificationCenter.delegate = self
		return true
	}

	func requestAuthorization(_ completion: @escaping () -> Void) {
		notificationCenter.requestAuthorization(options: [.alert, .sound, .badge]) { granted, _ in
			AnalyticsManager.Events.Onboarding.answeredNotificationPrompt(allowed: granted).log()
			completion()
		}
	}

	func application(_ application: UIApplication, didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data) {
		guard ProcessInfo.processInfo.environment["XCODE_RUNNING_FOR_PREVIEWS"] != "1" else {
			return
		}
		/*------VenueNext------*/
		// VenueNext uses APNs to send notifications directly to the device
		let token = deviceToken.map { String(format: "%02.2hhx", $0) }.joined()
		LogDebug("Got device APNS token: \(token)")
		// send APNs token to KMM to associate the token with VN’s anonymous session
		let service = DependencyProvider.shared.getNotificationTokenService()
		service.onNewToken(token: token)

		/*------Firebase------*/
		// Firebase Messaging token is handled in background through Method swizzling; this closure is purely for debugging
		Messaging.messaging().token { fcmToken, error in
			if let error {
				LogError("Error fetching FCM registration token: \(error)")
			} else if let fcmToken {
				LogDebug("FCM registration token: \(fcmToken)")
			}
		}
	}

	func application(_ application: UIApplication, didFailToRegisterForRemoteNotificationsWithError error: Error) {
		LogError("Failed to register for remote notifications: \(error)")
	}

	// TODO: Handle notifications the app receives while in the background or not running.
	private func handlePushNotification(withPayload payload: [String: Any]) {
		payload.search(key: "order_uuid") { foundValue in
			if let orderID = foundValue as? OrderID {
				AnalyticsManager.Events.Dining.receivedOrderNotification(orderID: orderID).log()
			}
		}
		// Todo: (Rob) should this handle deep-link via sceneDelegate?
	}
}

extension NotificationApplicationService: UNUserNotificationCenterDelegate {
	// This delegate method is always called immediately before notification is presented,
	// and is used receive a push notification when the app is in the foreground.
	func userNotificationCenter(_ center: UNUserNotificationCenter, willPresent notification: UNNotification) async -> UNNotificationPresentationOptions {
		let userInfo = notification.request.content.userInfo
		LogDebug("notification willPresent userInfo: \(userInfo)")
		if let payload = userInfo["aps"] as? [String: Any] {
			handlePushNotification(withPayload: payload)
		}
		return [[.banner, .sound, .badge]]
	}

	func userNotificationCenter(_ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse) async {
		let userInfo = response.notification.request.content.userInfo
		LogDebug("notification didReceive userInfo: \(userInfo)")
		guard
			let url = URL(string: userInfo["webpageURL"] as? String ?? ""),
			let sceneDelegate = UIApplication.shared.connectedScenes.first?.delegate as? SceneDelegate
		else {
			return
		}

		sceneDelegate.appRouter.handleDeepLink(withURL: url)
	}
}

//
//  AppearanceApplicationService.swift
//  SixFlags
//
//  Created by Robert Deans on 3/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import UIKit

final class AppearanceApplicationService: NSObject, ApplicationService {
	private static let tabBarFont = UIFont(name: TextStyle.FontName.bold.rawValue, size: 11)!
	private static let selectedTabBarColor = Asset.Colors.darkBlue.uiColor
	private static let unselectedIconColor = Asset.Colors.lightGray.uiColor
	private static let unselectedTextColor = #colorLiteral(red: 0.4117647059, green: 0.4509803922, blue: 0.5098039216, alpha: 1)

	override init() {
		super.init()

		configureUITabBar()
	}

	private func configureUITabBar() {
		let image = UIImage.gradientImageWithBounds(
			bounds: CGRect(
				origin: .zero,
				size: CGSize(width: UIScreen.main.scale, height: 16)
			),
			colors: [
				UIColor.clear.cgColor,
				UIColor.black.withAlphaComponent(0.03).cgColor,
				UIColor.black.withAlphaComponent(0.05).cgColor,
				UIColor.black.withAlphaComponent(0.1).cgColor,
			]
		)

		let appearance = UITabBarAppearance()
		appearance.configureWithOpaqueBackground()
		appearance.backgroundColor = Asset.Colors.white.uiColor
		appearance.shadowImage = image
		appearance.stackedLayoutAppearance.normal.titleTextAttributes = [
			.font: Self.tabBarFont,
			.foregroundColor: Self.unselectedTextColor,
			.paragraphStyle: NSParagraphStyle.default,
		]
		appearance.stackedLayoutAppearance.selected.titleTextAttributes = [
			.font: Self.tabBarFont,
			.foregroundColor: Self.selectedTabBarColor,
			.paragraphStyle: NSParagraphStyle.default,
		]
		appearance.stackedLayoutAppearance.normal.iconColor = Self.unselectedIconColor
		appearance.stackedLayoutAppearance.selected.iconColor = Self.selectedTabBarColor
		UITabBar.appearance().standardAppearance = appearance

		if #available(iOS 15.0, *) {
			UITabBar.appearance().scrollEdgeAppearance = UITabBar.appearance().standardAppearance
		}
	}

	func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
		true
	}
}

//
//  EnvironmentApplicationService.swift
//  SixFlags
//
//  Created by Robert Deans on 2/28/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftyUserDefaults
import UIKit

public final class EnvironmentApplicationService: NSObject, ApplicationService {
	public static let shared = EnvironmentApplicationService()

	private let debugParks: [Int32: Location]
	private var observable: DefaultsDisposable?

	override private init() {
		debugParks = Dictionary(
			DevSettings.shared.parks.map { ($0.id, Location(latitude: $0.latitude, longitude: $0.longitude)) },
			uniquingKeysWith: { $1 }
		)

		super.init()

		registerSettingsBundleValues()
		setHomeParkLocation(for: Defaults[\.overridePark])
		trackDebugParkSelectionChanges()
	}

	public func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
		true
	}

	public func applicationWillTerminate(_ application: UIApplication) {
		setHomeParkLocation(for: Defaults[\.overridePark])
	}

	/// Iterates over all .plist in the settings bundle.
	/// If new bundle is added, provide the name in subdirectory
	private func registerSettingsBundleValues(in subdirectory: String? = nil) {
		let settingsBundleURL = Bundle.main.url(forResource: "Settings", withExtension: "bundle")!
		let settingsBundle = Bundle(url: settingsBundleURL)!

		for url in settingsBundle.urls(forResourcesWithExtension: "plist", subdirectory: subdirectory) ?? [] {
			let plistContent = NSDictionary(contentsOf: url) as! [String: Any]
			let settings = plistContent["PreferenceSpecifiers"] as! [[String: Any]]
			var defaults: [String: Any] = [:]
			for setting in settings {
				if let key = setting["Key"] as? String, let defaultValue = setting["DefaultValue"] {
					defaults[key] = defaultValue
				}
			}
			UserDefaults.standard.register(defaults: defaults)
		}
	}

	private func trackDebugParkSelectionChanges() {
		observable = Defaults.observe(\.overridePark) { [weak self] in
			guard let parkID = $0.newValue else {
				return
			}
			self?.setHomeParkLocation(for: parkID)
		}
	}

	private func setHomeParkLocation(for parkID: Int) {
		guard let newDebugLocation = debugParks[Int32(parkID)] else {
			return
		}
		Defaults[\.overrideLatitude] = newDebugLocation.latitude
		Defaults[\.overrideLongitude] = newDebugLocation.longitude
	}

	deinit {
		observable = nil
	}
}

extension DefaultsKeys {
	fileprivate var overridePark: DefaultsKey<Int> { .init("SixFlags:OverridePark", defaultValue: 0) }
	fileprivate var overrideLatitude: DefaultsKey<Double> { .init(SettingsDao.companion.KEY_USER_LAT, defaultValue: 0.0) }
	fileprivate var overrideLongitude: DefaultsKey<Double> { .init(SettingsDao.companion.KEY_USER_LONG, defaultValue: 0.0) }
}

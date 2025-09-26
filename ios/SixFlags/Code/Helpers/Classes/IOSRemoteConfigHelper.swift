//
//  IOSRemoteConfigHelper.swift
//  SixFlags
//
//  Created by Ratik Sharma on 23/05/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import FirebaseRemoteConfig
import SixFlagsKMM

public final class IOSRemoteConfigHelper: RemoteConfigHelper {
	public static let shared = IOSRemoteConfigHelper()
	private let remoteConfig = RemoteConfig.remoteConfig()

	public func shouldParkUseNewWalletFeature(currentParkId: KotlinInt?) -> Bool {
		guard let currentParkId = currentParkId?.intValue else {
			return false
		}
		let newWalletKey = RemoteConfigHelperCompanion().NEW_WALLET
		let newWalletJson = remoteConfig.configValue(forKey: newWalletKey).stringValue
		guard let jsonString = newWalletJson,
			  let data = jsonString.data(using: .utf8) else {
			return false
		}
		do {
			if let jsonObject = try JSONSerialization.jsonObject(with: data, options: []) as? [String: Any],
			   let migratedParkArray = jsonObject[RemoteConfigHelperCompanion().KEY_FIREBASE_MIGRATED_PARK] as? [Int] {
				return migratedParkArray.contains(currentParkId)
			}
			return false
		} catch {
			return false
		}
	}
	private init() {
		let settings = RemoteConfigSettings()
#if PRODUCTION
		settings.minimumFetchInterval = 3600
#else
		settings.minimumFetchInterval = 10
#endif

		remoteConfig.configSettings = settings
		remoteConfig.fetchAndActivate()
	}

	public func isAppUpdateRequired() -> Bool {
#if PRODUCTION
		if let buildVersion = Int(Bundle.main.buildVersion ?? "") {
			let minVersionKey = RemoteConfigHelperCompanion().KEY_MIN_VERSION_IOS
			let requiredVersion = remoteConfig.configValue(forKey: minVersionKey).numberValue.intValue
			LogDebug("current build version:\(buildVersion), required version:\(requiredVersion)")
			return Int(buildVersion) < requiredVersion
		} else {
			return false
		}
#else
		return false
#endif
	}
}

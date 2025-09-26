//
//  LocationService.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/13/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import CoreLocation
import Foundation

final class LocationService: NSObject, ObservableObject {
	static let shared = LocationService()
	private let locationManager = CLLocationManager()
	private var requestLocationAcessCallback: ((CLAuthorizationStatus) -> Void)?

	override private init() {
		super.init()
		locationManager.delegate = self
	}

	func requestLocationAccess(callback: ((CLAuthorizationStatus) -> Void)?) {
		requestLocationAcessCallback = callback
		locationManager.requestAlwaysAuthorization()
	}
}

extension LocationService: CLLocationManagerDelegate {
	func locationManager(_ manager: CLLocationManager, didChangeAuthorization status: CLAuthorizationStatus) {
		// Skip .notDetermined status, which signifies the user evaded an actual response
		if status != .notDetermined {
			AnalyticsManager.Events.Onboarding.answeredLocationPrompt(permission: status.name).log()
			requestLocationAcessCallback?(status)
		}
	}
}

extension CLAuthorizationStatus {
	var name: String {
		switch self {
		case .notDetermined:
			return "notDetermined"
		case .restricted:
			return "restricted"
		case .denied:
			return "denied"
		case .authorizedAlways:
			return "authorizedAlways"
		case .authorizedWhenInUse:
			return "authorizedWhenInUse"
		case .authorized:
			return "authorized"
		@unknown default:
			return "unknown"
		}
	}
}

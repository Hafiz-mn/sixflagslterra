//
//  AnalyticsSchemas.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 6/28/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation

struct ParkSchema {
	let id: ParkID
	let name: String

	var data: [String: String] {
		[
			"park_id": String(id),
			"park_name": name,
		]
	}
}

struct EventSchema {
	let id: Int
	let name: String

	var data: [String: String] {
		[
			"event_id": String(id),
			"event_name": name,
		]
	}
}

struct RideSchema {
	let id: RideID
	let name: String
	let status: String
	let rideType: String
	let flashPass: Bool

	var data: [String: String] {
		[
			"ride_id": String(id),
			"ride_name": name,
			"ride_status": status,
			"ride_rideType": rideType,
			"ride_flashPass": flashPass ? "true" : "false",
		]
	}
}

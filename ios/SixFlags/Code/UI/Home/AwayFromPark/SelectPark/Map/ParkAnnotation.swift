//
//  ParkAnnotation.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/23/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import MapKit
import SixFlagsKMM

final class ParkAnnotation: NSObject, MKAnnotation {
	let park: SelectParkItem.SelectParkUiModel
	let imageName: String
	let color: UIColor
	let coordinate: CLLocationCoordinate2D

	init(park: SelectParkItem.SelectParkUiModel) {
		self.park = park
		self.imageName = park.isWaterPark ? Asset.Images.SelectPark.waterPark.name : Asset.Images.SelectPark.steelPark.name
		self.color = park.isWaterPark ? Asset.Colors.darkBlue.uiColor : Asset.Colors.navyBlue.uiColor
		self.coordinate = CLLocationCoordinate2D(
			latitude: park.latitude,
			longitude: park.longitude
		)
	}
}

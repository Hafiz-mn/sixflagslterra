//
//  MapLocationViewProtocol.swift
//  SixFlags
//
//  Created by Robert Deans on 4/21/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM

protocol MapLocationViewProtocol {
	var id: Int32 { get }
	var title: String { get }
	var subtitle: String? { get }
	var caption: String? { get }
	var buttonText: String? { get }
	var imageURL: URL? { get }
	var location: LocationUiModel { get }
	var locationType: MapLocationType? { get }
}

extension MapLocationViewProtocol {
	var subtitle: String? {
		nil
	}

	var caption: String? {
		nil
	}

	var buttonText: String? {
		nil
	}

	var wayfindingLocation: WayfindingLocation {
		(title, location.latitude, location.longitude, id)
	}
}

extension MapLocationUiModel.SimpleMapLocationUiModel: MapLocationViewProtocol {
	var title: String {
		titleText
	}

	var imageURL: URL? {
		URL(string: imageUrl)
	}

	var location: LocationUiModel {
		entrance
	}

	var locationType: MapLocationType? {
		nil
	}
}

extension MapLocationUiModel.RichMapLocationUiModel: MapLocationViewProtocol {
	var title: String {
		titleText
	}

	var subtitle: String? {
		subtitleText
	}

	var caption: String? {
		captionText
	}

	var buttonText: String? {
		switch locationType {
		case .event:
			return Localizable.Common.ViewEvent.label
		case .ride:
			return Localizable.Common.ViewRide.label
		case .restaurant:
			return Localizable.Common.ViewMenu.label
		case .shop:
			return Localizable.Common.ViewShop.label
		case .unknown, .none:
			return nil
		}
	}

	var imageURL: URL? {
		URL(string: imageUrl)
	}

	var location: LocationUiModel {
		entrance
	}

	var locationType: MapLocationType? {
		if case .event = type {
			if let url = URL(string: url ?? "") {
				return MapLocationType(type: type, id: id, url: url)
			}
			return nil
		}
		return MapLocationType(type: type, id: id, url: URL(string: url ?? ""))
	}
}

enum MapLocationType {
	case ride(id: Int32)
	case restaurant(id: Int32)
	case event(id: Int32, url: URL?)
	case shop(id: Int32)
	case unknown(type: MapLocationTypeUiModel)

	init(type: MapLocationTypeUiModel, id: Int32, url: URL?) {
		switch type {
		case .ride:
			self = .ride(id: id)
		case .restaurant:
			self = .restaurant(id: id)
		case .shop:
			self = .shop(id: id)
		case .event:
			self = .event(id: id, url: url)
		default:
			LogError("Unknown Map Location type")
			self = .unknown(type: type)
		}
	}
}

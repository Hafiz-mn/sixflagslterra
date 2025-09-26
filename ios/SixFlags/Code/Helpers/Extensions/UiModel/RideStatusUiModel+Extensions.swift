//
//  RideStatusUiModel+Extensions.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 6/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

extension RideStatusUiModel {
	var title: String {
		switch self {
		case .comingSoon:
			return Localizable.Rides.StatusComingSoon.label
		case .temporarilyClosedDueToWeather:
			return Localizable.Rides.StatusClosedDueToWeather.label
		case .closed:
			return Localizable.Rides.StatusClosed.label
		case .closedForSeason:
			return Localizable.Rides.StatusClosedForSeason.label
		case .temporarilyClosed:
			return Localizable.Rides.StatusTemporarilyClosed.label
		default:
			return ""
		}
	}

	var image: Image {
		switch self {
		case .comingSoon:
			return Asset.Images.Rides.statusComing.image
		case .temporarilyClosedDueToWeather:
			return Asset.Images.Rides.statusWeather.image
		case .closed, .closedForSeason, .temporarilyClosed:
			return Asset.Images.Rides.statusClosed.image
		default:
			return Asset.Images.Rides.statusClosed.image
		}
	}

	var foregroundColor: Color {
		switch self {
		case .comingSoon:
			return Asset.Colors.darkGreen.color
		case .closed, .closedForSeason, .temporarilyClosed, .temporarilyClosedDueToWeather:
			return Asset.Colors.navyBlue.color
		default:
			return Asset.Colors.navyBlue.color
		}
	}

	var backgroundColor: Color {
		switch self {
		case .comingSoon:
			return Asset.Colors.Pastel.green.color
		case .closed, .closedForSeason, .temporarilyClosed, .temporarilyClosedDueToWeather:
			return Asset.Colors.Pastel.navy.color
		default:
			return Asset.Colors.Pastel.navy.color
		}
	}

	var associatedColor: Color {
		switch self {
		case .open, .comingSoon:
			return Asset.Colors.navyBlue.color
		case .closed, .closedForSeason, .temporarilyClosed, .temporarilyClosedDueToWeather:
			return Asset.Colors.tertiary.color
		default:
			return Asset.Colors.navyBlue.color
		}
	}

	func tagView() -> TagView {
		TagView(
			text: title,
			image: image,
			foregroundColor: foregroundColor,
			backgroundColor: backgroundColor
		)
	}
}

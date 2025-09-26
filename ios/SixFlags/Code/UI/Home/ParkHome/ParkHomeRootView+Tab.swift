//
//  ParkHomeRootView+Tab.swift
//  SixFlags
//
//  Created by Robert Deans on 3/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

extension ParkHomeRootView {
	enum Tab {
		case park
		case rides
		case passes
		case map
		case dining
	}
}

extension ParkHomeRootView.Tab {
	var tabItem: some View {
		switch self {
		case .park:
			return Label(
				Localizable.BottomNavigation.Park.label,
				image: Asset.Images.Home.Tab.park.name
			)
			.accessibilityIdentifier(UiTags.BottomNavigation().PARK)
		case .rides:
			return Label(
				Localizable.BottomNavigation.Rides.label,
				image: Asset.Images.Home.Tab.rides.name
			)
			.accessibilityIdentifier(UiTags.BottomNavigation().RIDES)
		case .passes:
			return Label(
				Localizable.BottomNavigation.Passes.label,
				image: Asset.Images.Home.Tab.passes.name
			)
			.accessibilityIdentifier(UiTags.BottomNavigation().PASSES)
		case .map:
			return Label(
				Localizable.BottomNavigation.Map.label,
				image: Asset.Images.Home.Tab.map.name
			)
			.accessibilityIdentifier(UiTags.BottomNavigation().MAP)
		case .dining:
			return Label(
				Localizable.BottomNavigation.Dining.label,
				image: Asset.Images.Home.Tab.dining.name
			)
			.accessibilityIdentifier(UiTags.BottomNavigation().DINING)
		}
	}
}

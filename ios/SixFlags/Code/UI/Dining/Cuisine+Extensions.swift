//
//  Cuisine+Extensions.swift
//  SixFlags
//
//  Created by Robert Deans on 3/24/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

extension CuisineUiModel {
	var lottieFileName: String {
		switch self {
		case .american:
			return Files.LottieAnimations.DiningFilters.americanJson.name
		case .asian:
			return Files.LottieAnimations.DiningFilters.asianJson.name
		case .bar:
			return Files.LottieAnimations.DiningFilters.barJson.name
		case .cafe:
			return Files.LottieAnimations.DiningFilters.coffeeJson.name
		case .classic:
			return Files.LottieAnimations.DiningFilters.classicJson.name
		case .healthy:
			return Files.LottieAnimations.DiningFilters.healthyJson.name
		case .italian:
			return Files.LottieAnimations.DiningFilters.italianJson.name
		case .mexican:
			return Files.LottieAnimations.DiningFilters.mexicanJson.name
		case .seafood:
			return Files.LottieAnimations.DiningFilters.seafoodJson.name
		case .snacks:
			return Files.LottieAnimations.DiningFilters.snacksJson.name
		case .sweets:
			return Files.LottieAnimations.DiningFilters.sweetsJson.name
		case .unknown:
			return Files.LottieAnimations.DiningFilters.unknownJson.name
		default:
			return Files.LottieAnimations.DiningFilters.unknownJson.name
		}
	}
}

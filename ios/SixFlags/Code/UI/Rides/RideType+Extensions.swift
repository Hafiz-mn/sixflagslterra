//
//  RideType+Extensions.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/12/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SixFlagsKMM
import SwiftUI

extension RideTypeUiModel {
	var lottieFileName: String? {
		switch self {
		case .family:
			return Files.LottieAnimations.RideFilters.familyJson.name
		case .kids:
			return Files.LottieAnimations.RideFilters.kidsJson.name
		case .thrill:
			return Files.LottieAnimations.RideFilters.thrillJson.name
		default:
			return nil
		}
	}
}

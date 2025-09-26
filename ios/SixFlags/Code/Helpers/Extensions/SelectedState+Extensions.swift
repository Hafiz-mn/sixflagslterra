//
//  File.swift
//  SixFlags
//
//  Created by Robert Deans on 4/13/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

extension SelectedState {
	var isSelected: Bool {
		switch self {
		case .all, .part:
			return true
		case .none:
			return false
		default:
			return false
		}
	}

	var image: Image {
		switch self {
		case .part:
			return Asset.Images.Common.minus.image
		case .none, .all:
			// Can return an image for `none` as this is handled by opacity
			return Asset.Images.Common.check.image
		default:
			return Asset.Images.Common.check.image
		}
	}
}

extension Bool {
	var selectedState: SelectedState {
		switch self {
		case true:
			return .all
		case false:
			return .none
		}
	}
}

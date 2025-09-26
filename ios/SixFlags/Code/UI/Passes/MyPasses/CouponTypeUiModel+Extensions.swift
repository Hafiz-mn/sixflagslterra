//
//  CouponTypeUiModel+Extensions.swift
//  SixFlags
//
//  Created by Robert Deans on 3/21/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

extension CouponTypeUiModel {
	var backgroundColor: Color {
		switch self {
		case .admissions:
			return Asset.Colors.Pastel.navy.color
		case .attractions:
			return Asset.Colors.Pastel.purple.color
		case .dining:
			return Asset.Colors.Pastel.green.color
		case .games:
			return Asset.Colors.Pastel.orange.color
		case .retail:
			return Asset.Colors.Pastel.blue.color
		case .other:
			return Asset.Colors.Pastel.navy.color
		default:
			LogError("Unknown CouponTypeUiModel: \(self)")
			return Asset.Colors.Pastel.navy.color
		}
	}

	var foregroundColor: Color {
		switch self {
		case .admissions:
			return Asset.Colors.navyBlue.color
		case .attractions:
			return Asset.Colors.purple.color
		case .dining:
			return Asset.Colors.darkGreen.color
		case .games:
			return Asset.Colors.darkOrange.color
		case .retail:
			return Asset.Colors.darkBlue.color
		case .other:
			return Asset.Colors.navyBlue.color
		default:
			LogError("Unknown CouponTypeUiModel: \(self)")
			return Asset.Colors.navyBlue.color
		}
	}

	var smallIcon: Image? {
		switch self {
		case .admissions:
			return Asset.Images.Passes.Coupons.Icons.admissions.image
		case .attractions:
			return Asset.Images.Passes.Coupons.Icons.attractions.image
		case .dining:
			return Asset.Images.Passes.Coupons.Icons.dining.image
		case .games:
			return Asset.Images.Passes.Coupons.Icons.games.image
		case .retail:
			return Asset.Images.Passes.Coupons.Icons.retail.image
		case .other:
			return Asset.Images.Passes.Coupons.Icons.other.image
		default:
			return nil
		}
	}

	var roundedIcon: Image? {
		switch self {
		case .admissions:
			return Asset.Images.Passes.Benefits.admissions.image
		case .attractions:
			return Asset.Images.Passes.Benefits.attractions.image
		case .dining:
			return Asset.Images.Passes.Benefits.dining.image
		case .games:
			return Asset.Images.Passes.Benefits.games.image
		case .retail:
			return Asset.Images.Passes.Benefits.retail.image
		case .other:
			return Asset.Images.Passes.Benefits.other.image
		default:
			LogError("Unknown CouponTypeUiModel: \(self)")
			return nil
		}
	}

	var heroImage: Image? {
		switch self {
		case .admissions:
			return Asset.Images.Passes.Coupons.Heroes.admission.image
		case .attractions:
			return Asset.Images.Passes.Coupons.Heroes.attractions.image
		case .dining:
			return Asset.Images.Passes.Coupons.Heroes.dining.image
		case .games:
			return Asset.Images.Passes.Coupons.Heroes.gaming.image
		case .retail:
			return Asset.Images.Passes.Coupons.Heroes.retail.image
		case .other:
			return Asset.Images.Passes.Coupons.Heroes.other.image
		default:
			LogError("Unknown CouponTypeUiModel: \(self)")
			return nil
		}
	}

	var headerImage: Image? {
		switch self {
		case .admissions:
			return Asset.Images.Passes.Headers.admissions.image
		case .attractions:
			return Asset.Images.Passes.Headers.attractions.image
		case .dining:
			return Asset.Images.Passes.Headers.dining.image
		case .games:
			return Asset.Images.Passes.Headers.games.image
		case .retail:
			return Asset.Images.Passes.Headers.retail.image
		case .other:
			return Asset.Images.Passes.Headers.other.image
		default:
			LogError("Unknown CouponTypeUiModel: \(self)")
			return nil
		}
	}

	var headerImageOffset: CGSize {
		switch self {
		case .admissions:
			return CGSize(width: -10, height: 0)
		case .attractions:
			return .zero
		case .dining:
			return CGSize(width: -30, height: -20)
		case .games:
			return CGSize(width: 0, height: -20)
		case .retail:
			return .zero
		case .other:
			return CGSize(width: -30, height: 0)
		default:
			LogError("Unknown CouponTypeUiModel: \(self)")
			return .zero
		}
	}
}

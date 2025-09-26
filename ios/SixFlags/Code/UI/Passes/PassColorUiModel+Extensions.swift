//
//  PassColorUiModel+Extensions.swift
//  SixFlags
//
//  Created by Robert Deans on 3/29/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

extension PassColorUiModel {
	fileprivate var colors: (fill: Color, gradient: Color) {
		switch self {
		case .gold:
			return (Asset.Colors.Pass.gold.color, Asset.Colors.Pass.goldGradient.color)
		case .platinum, .silver:
			return (Asset.Colors.Pass.platinum.color, Asset.Colors.Pass.platinumGradient.color)
		case .diamond, .prestige:
			return (Asset.Colors.Pass.diamond.color, Asset.Colors.Pass.diamondGradient.color)
		case .red:
			return (Asset.Colors.Pass.brightRed.color, Asset.Colors.Pass.brightRed.color)
		case .group:
			return (Asset.Colors.Pass.group.color, Asset.Colors.Pass.group.color)
		case .other, .legacy:
			return (Asset.Colors.Pass.other.color, Asset.Colors.Pass.otherGradient.color)
		case .speedy:
			return (Asset.Colors.Pass.orangeGradient.color, Asset.Colors.Pass.orangeGradient.color)
		case .dining:
			return (Asset.Colors.Pass.green.color, Asset.Colors.Pass.green.color)
		case .frightFest:
			return (Asset.Colors.Pass.fright.color, Asset.Colors.Pass.frightGradient.color)
		default:
			return (Asset.Colors.Pass.gold.color, Asset.Colors.Pass.goldGradient.color)
		}
	}
}

extension RadialGradient {
	static func passesGradient(height: CGFloat, passColor passColorUiModel: PassColorUiModel?) -> RadialGradient {
			let fillColor = passColorUiModel?.colors.fill ?? Asset.Colors.navyBlue.color
			let gradientColor = passColorUiModel?.colors.gradient ?? Asset.Colors.navyBlue.color

			return RadialGradient(
				colors: [gradientColor, fillColor],
				center: .topTrailing,
				startRadius: 0,
				endRadius: height * 0.8
			)
		}
}

extension PassColorUiModel {
	var headerImage: String {
		switch self {
		case .gold:
			Asset.Images.Passes.goldBg.name
		case .platinum, .silver:
			Asset.Images.Passes.silverBg.name
		case .diamond, .prestige:
			Asset.Images.Passes.prestigeBg.name
		case .red:
			Asset.Images.Passes.redBg.name
		case .group:
			Asset.Images.Passes.blueBg.name
		case .other, .legacy:
			Asset.Images.Passes.legacyBg.name
		case .speedy:
			Asset.Images.Passes.redBg.name
		case .dining:
			Asset.Images.Passes.greenBg.name
		case .frightFest:
			Asset.Images.Passes.blackBg.name
		default:
			Asset.Images.BuyPasses.legacy.name
		}
	}
}

extension RadialGradient {
	static func newPassesGradient(height: CGFloat, passColor passColorUiModel: PassColorUiModel?) -> RadialGradient {
			let fillColor = passColorUiModel?.newColors.fill ?? Asset.Colors.navyBlue.color
			let gradientColor = passColorUiModel?.newColors.gradient ?? Asset.Colors.navyBlue.color

			return RadialGradient(
				colors: [gradientColor, fillColor],
				center: .topTrailing,
				startRadius: 0,
				endRadius: height * 0.8
			)
		}
}

extension PassColorUiModel {
	fileprivate var newColors: (fill: Color, gradient: Color) {
		switch self {
		case .speedy:
			return (Asset.Colors.Pass.orangeGradient.color, Asset.Colors.Pass.orangeGradient.color)
		case .red:
			return (Asset.Colors.Pass.brightRed.color, Asset.Colors.Pass.brightRed.color)
		default:
			return (Asset.Colors.white.color, Asset.Colors.white.color)
		}
	}
}

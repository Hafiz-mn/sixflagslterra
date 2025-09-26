//
//  HomeComponentModifier.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SwiftUI

private struct HomeComponentModifier: ViewModifier {
	let isStartBlock: Bool
	let isEndBlock: Bool
	let cornerColor: Color

	func body(content: Content) -> some View {
		content
			.background(Asset.Colors.white.color)
			.roundedCorners(top: isStartBlock, bottom: isEndBlock)
			.padding(.top, isStartBlock ? 1 : 0)
			.background(cornerColor)
	}
}

private struct RoundedCornersModifier: ViewModifier {
	let roundTopCorners: Bool
	let roundBottomCorners: Bool

	func body(content: Content) -> some View {
		content
			.cornerRadius(radius: roundTopCorners ? Constants.UI.cornerRadius : 0, corners: [.topLeft, .topRight])
			.cornerRadius(radius: roundBottomCorners ? Constants.UI.cornerRadius : 0, corners: [.bottomLeft, .bottomRight])
	}
}

extension View {
	/// Applies `white` background, rounds corners of view to `Constants.UI.cornerRadius`, and fills remaining corners with `cornerColor` whose default is `navyBlue`.
	/// If `isStartBlock`, also adds a thin separator line
	func homeComponentModifier(
		isStartBlock: Bool = false,
		isEndBlock: Bool = false,
		cornerColor: Color = Asset.Colors.navyBlue.color
	) -> some View {
		modifier(HomeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock, cornerColor: cornerColor))
	}

	/// Rounds specified corners of view to `Constants.UI.cornerRadius`
	func roundedCorners(top: Bool = true, bottom: Bool = true) -> some View {
		modifier(RoundedCornersModifier(roundTopCorners: top, roundBottomCorners: bottom))
	}
}

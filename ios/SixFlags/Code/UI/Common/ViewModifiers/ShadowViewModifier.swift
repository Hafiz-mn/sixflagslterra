//
//  ShadowViewModifier.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SwiftUI

struct ShadowViewModifier: ViewModifier {
	func body(content: Content) -> some View {
		content
			.shadow(
				color: Constants.UI.Shadow.color,
				radius: Constants.UI.Shadow.radius,
				x: Constants.UI.Shadow.x,
				y: Constants.UI.Shadow.y
			)
	}
}

extension View {
	func shadow() -> some View {
		modifier(ShadowViewModifier())
	}
}

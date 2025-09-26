//
//  GradientBackgroundView.swift
//  SixFlags
//
//  Created by Krishna Yekkala on 8/16/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct GradientBackgroundView: View {
	var body: some View {
		Rectangle()
			.fill(
				LinearGradient(
					gradient: Gradient(
						stops: [
							.init(color: Color(red: 0x11 / 255, green: 0x11 / 255, blue: 0x13 / 255), location: 0.0155),
							.init(color: Color(red: 0x1B / 255, green: 0x1E / 255, blue: 0x27 / 255), location: 0.3943),
							.init(color: Color(red: 0x2D / 255, green: 0x2F / 255, blue: 0x3B / 255), location: 1.0257),
						]
					),
					startPoint: UnitPoint(x: 0.5, y: 0),
					endPoint: UnitPoint(x: 0.5, y: 1)
				)
			)
	}
}

struct GradientBackgroundView_Previews: PreviewProvider {
	static var previews: some View {
		GradientBackgroundView()
	}
}

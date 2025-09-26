//
//  RoundedCorner.swift
//  SixFlags
//
//  Created by Krishnarjun Dutta on 19/03/24.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI
// MARK: - 🛠️ Rounded Corners Shape
	//
	// This shape provides rounded corners for SwiftUI views. You can customize the radius of each corner
	// by adjusting the `topLeft`, `topRight`, `bottomLeft`, and `bottomRight` properties.
	//
	// Example Usage:
	//
	// ```
	// struct ContentView: View {
	//     var body: some View {
	//         Rectangle()
	//             .fill(Color.blue)
	//             .frame(width: 200, height: 200)
	//             .clipShape(
	//                 RoundedCorners(
	//                     topLeft: 20,
	//                     topRight: 20,
	//                     bottomLeft: 0,
	//                     bottomRight: 0
	//                 )
	//             )
	//     }
	// }
	// ```
	struct RoundedCorners: Shape {
		var topLeft: CGFloat = 0.0
		var topRight: CGFloat = 0.0
		var bottomLeft: CGFloat = 0.0
		var bottomRight: CGFloat = 0.0
		func path(in rect: CGRect) -> Path {
			var path = Path()
			let width = rect.width
			let height = rect.height
			path.move(to: CGPoint(x: 0, y: topLeft))
			path.addQuadCurve(to: CGPoint(x: topLeft, y: 0), control: CGPoint.zero)
			path.addLine(to: CGPoint(x: width - topRight, y: 0))
			path.addQuadCurve(to: CGPoint(x: width, y: topRight), control: CGPoint(x: width, y: 0))
			path.addLine(to: CGPoint(x: width, y: height - bottomRight))
			path.addQuadCurve(to: CGPoint(x: width - bottomRight, y: height), control: CGPoint(x: width, y: height))
			path.addLine(to: CGPoint(x: bottomLeft, y: height))
			path.addQuadCurve(to: CGPoint(x: 0, y: height - bottomLeft), control: CGPoint(x: 0, y: height))
			path.closeSubpath()
			return path
		}
	}

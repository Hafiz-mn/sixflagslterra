//
//  PassItemShape.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/9/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

// swiftlint:disable identifier_name

import SixFlagsKMM
import SwiftUI

struct PassItemShape: View {
	let passColor: PassColorUiModel
	var showBottomTab = false
	var style: PassItemLayoutStyle = .legacy

	enum PassItemLayoutStyle {
		case legacy
		case latest
	}

	var body: some View {
		GeometryReader { geometry in
			switch style {
			case .legacy:
				shapeView(geometry: geometry)
			case .latest:
				latestShapeView(geometry: geometry)
			}
		}
	}

	private func shapeView(geometry: GeometryProxy) -> some View {
		let w = geometry.size.width
		let h = geometry.size.height
		let h2 = geometry.size.height / 3.8
		// corner radius
		let r = CGFloat(20)
		// perforated line's semi circle radius
		let pR = CGFloat(8)
		// perforated line's Y location
		let pY = h * 0.787
		let pY2 = h2 * 0.787
		let offset = h2 * 3.3

		return ZStack {
			// add bottom tab first
			if showBottomTab {
				Path { path in
					path.move(to: CGPoint(x: r, y: 0))
					path.addLine(to: CGPoint(x: w - r, y: 0))
					path.addArc(center: CGPoint(x: w - r, y: r), radius: r, startAngle: Angle(degrees: -90), endAngle: Angle(degrees: 0), clockwise: false)
					path.addLine(to: CGPoint(x: w, y: pY2 - pR))
					path.addLine(to: CGPoint(x: w, y: h2 - r))
					path.addArc(center: CGPoint(x: w - r, y: h2 - r), radius: r, startAngle: Angle(degrees: 0), endAngle: Angle(degrees: 90), clockwise: false)
					path.addLine(to: CGPoint(x: r, y: h2))
					path.addArc(center: CGPoint(x: r, y: h2 - r), radius: r, startAngle: Angle(degrees: 90), endAngle: Angle(degrees: 180), clockwise: false)
					path.addLine(to: CGPoint(x: 0, y: pY2 + pR))
					path.addLine(to: CGPoint(x: 0, y: r))
					path.closeSubpath()
				}
				.fill(RadialGradient.passesGradient(height: h, passColor: .speedy))
				.offset(y: offset)
			}

			// outline path of the card
			Path { path in
				path.move(to: CGPoint(x: r, y: 0))
				path.addLine(to: CGPoint(x: w - r, y: 0))
				path.addArc(center: CGPoint(x: w - r, y: r), radius: r, startAngle: Angle(degrees: -90), endAngle: Angle(degrees: 0), clockwise: false)
				path.addLine(to: CGPoint(x: w, y: pY - pR))
				path.addQuadCurve(
					to: CGPoint(x: w, y: pY + pR),
					control: CGPoint(x: w - 1.5 * pR, y: pY)
				)
				path.addLine(to: CGPoint(x: w, y: h - r))
				path.addArc(center: CGPoint(x: w - r, y: h - r), radius: r, startAngle: Angle(degrees: 0), endAngle: Angle(degrees: 90), clockwise: false)
				path.addLine(to: CGPoint(x: r, y: h))
				path.addArc(center: CGPoint(x: r, y: h - r), radius: r, startAngle: Angle(degrees: 90), endAngle: Angle(degrees: 180), clockwise: false)
				path.addLine(to: CGPoint(x: 0, y: pY + pR))
				path.addQuadCurve(
					to: CGPoint(x: 0, y: pY - pR),
					control: CGPoint(x: 0 + 1.5 * pR, y: pY)
				)
				path.addLine(to: CGPoint(x: 0, y: r))
				path.addArc(center: CGPoint(x: r, y: r), radius: r, startAngle: Angle(degrees: 180), endAngle: Angle(degrees: -90), clockwise: false)
				path.closeSubpath()
			}
			.fill(RadialGradient.passesGradient(height: h, passColor: passColor))

			// stroke path of the perforated line
			Path { path in
				path.move(to: CGPoint(x: pR, y: pY))
				path.addLine(to: CGPoint(x: w - pR, y: pY))
			}
			.strokedPath(.init(lineWidth: 4, lineCap: .round, dash: [0.1, 9], dashPhase: 0))
			.blendMode(.destinationOut)
		}
		.compositingGroup()
	}
}

struct PassItemShape_Previews: PreviewProvider {
	static var previews: some View {
		Group {
			PassItemShape(passColor: .gold)
			PassItemShape(passColor: .platinum)
			PassItemShape(passColor: .diamond)
			PassItemShape(passColor: .other)
		}
		.frame(height: 513)
		.frame(maxWidth: .infinity)
		.padding(.horizontal, Constants.UI.Padding.default)
	}
}

extension PassItemShape {
	private func latestShapeView(geometry: GeometryProxy) -> some View {
		let w = geometry.size.width
		let h = geometry.size.height * 0.95
		let h2 = geometry.size.height / 3.8
		// corner radius
		let r = CGFloat(20)
		// perforated line's semi circle radius
		let pR = CGFloat(8)
		// perforated line's Y location
		let pY = h * 0.787
		let pY2 = h2 * 0.787
		let offset = h2 * 3.4

		return ZStack {
			// add bottom tab first
			if showBottomTab {
				Path { path in
					path.move(to: CGPoint(x: r, y: 0))
					path.addLine(to: CGPoint(x: w - r, y: 0))
					path.addArc(center: CGPoint(x: w - r, y: r), radius: r, startAngle: Angle(degrees: -90), endAngle: Angle(degrees: 0), clockwise: false)
					path.addLine(to: CGPoint(x: w, y: pY2 - pR))
					path.addLine(to: CGPoint(x: w, y: h2 - r))
					path.addArc(center: CGPoint(x: w - r, y: h2 - r), radius: r, startAngle: Angle(degrees: 0), endAngle: Angle(degrees: 90), clockwise: false)
					path.addLine(to: CGPoint(x: r, y: h2))
					path.addArc(center: CGPoint(x: r, y: h2 - r), radius: r, startAngle: Angle(degrees: 90), endAngle: Angle(degrees: 180), clockwise: false)
					path.addLine(to: CGPoint(x: 0, y: pY2 + pR))
					path.addLine(to: CGPoint(x: 0, y: r))
					path.closeSubpath()
				}
				.fill(RadialGradient.passesGradient(height: h, passColor: .speedy))
				.offset(y: offset)
			}

			// outline path of the card
			Path { path in
				path.move(to: CGPoint(x: 0, y: 0))
				path.addLine(to: CGPoint(x: w, y: 0))
				path.addLine(to: CGPoint(x: w, y: pY - pR))
				path.addQuadCurve(
					to: CGPoint(x: w, y: pY + pR),
					control: CGPoint(x: w - 1.5 * pR, y: pY)
				)
				path.addLine(to: CGPoint(x: w, y: h - r))
				path.addArc(center: CGPoint(x: w - r, y: h - r), radius: r, startAngle: Angle(degrees: 0), endAngle: Angle(degrees: 90), clockwise: false)
				path.addLine(to: CGPoint(x: r, y: h))
				path.addArc(center: CGPoint(x: r, y: h - r), radius: r, startAngle: Angle(degrees: 90), endAngle: Angle(degrees: 180), clockwise: false)
				path.addLine(to: CGPoint(x: 0, y: pY + pR))
				path.addQuadCurve(
					to: CGPoint(x: 0, y: pY - pR),
					control: CGPoint(x: 0 + 1.5 * pR, y: pY)
				)
				path.addLine(to: CGPoint(x: 0, y: 0))
				path.closeSubpath()
			}
			.fill(RadialGradient.newPassesGradient(height: h, passColor: passColor))

			// stroke path of the perforated line
			Path { path in
				path.move(to: CGPoint(x: pR, y: pY))
				path.addLine(to: CGPoint(x: w - pR, y: pY))
			}
			.strokedPath(.init(lineWidth: 4, lineCap: .round, dash: [0.1, 9], dashPhase: 0))
			.blendMode(.destinationOut)
		}
		.compositingGroup()
	}
}

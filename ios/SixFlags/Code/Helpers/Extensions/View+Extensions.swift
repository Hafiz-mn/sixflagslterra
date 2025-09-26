//
//  View+Extensions.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/13/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SwiftUI

// MARK: - Corner Radius & Frame methods
extension View {
	func cornerRadius(radius: CGFloat = .infinity, corners: UIRectCorner = .allCorners) -> some View {
		clipShape(RoundedCorner(radius: radius, corners: corners))
	}
}

private struct RoundedCorner: Shape {
	let radius: CGFloat
	let corners: UIRectCorner

	func path(in rect: CGRect) -> Path {
		let path = UIBezierPath(roundedRect: rect, byRoundingCorners: corners, cornerRadii: CGSize(width: radius, height: radius))
		return Path(path.cgPath)
	}
}

extension View {
	func frame(size: CGSize) -> some View {
		frame(width: size.width, height: size.height)
	}
}

// MARK: - Background gradients
extension View {
	func backgroundGradient(_ gradient: RadialGradient) -> some View {
		background(
			Rectangle()
				.fill(gradient)
		)
	}
}

// MARK: - EdgeBorder methods
private struct EdgeBorder: Shape {
	let width: CGFloat
	let edges: [Edge]

	func path(in rect: CGRect) -> Path {
		edges.map { edge -> Path in
			switch edge {
			case .top:
				return Path(CGRect(x: rect.minX, y: rect.minY, width: rect.width, height: width))
			case .bottom:
				return Path(CGRect(x: rect.minX, y: rect.maxY - width, width: rect.width, height: width))
			case .leading:
				return Path(CGRect(x: rect.minX, y: rect.minY, width: width, height: rect.height))
			case .trailing:
				return Path(CGRect(x: rect.maxX - width, y: rect.minY, width: width, height: rect.height))
			}
		}
		.reduce(into: Path()) { $0.addPath($1) }
	}
}

extension View {
	func border(
		edges: [Edge],
		width: CGFloat = Constants.UI.Separator.height,
		color: Color = Asset.Colors.separator.color
	) -> some View {
		overlay(EdgeBorder(width: width, edges: edges).foregroundColor(color))
	}
}

// MARK: - Debugger modifiers
extension View {
	@ViewBuilder func `ifDebug`<Content: View>(transform: (Self) -> Content) -> some View {
#if PRODUCTION
		self
#else
		transform(self)
#endif
	}
}

// MARK: - Conditional modifier
extension View {
	@ViewBuilder func `if`<Content: View>(_ condition: Bool, transform: (Self) -> Content) -> some View {
		if condition {
			transform(self)
		} else {
			self
		}
	}
}

//
//  ScaledToFillModifier.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/30/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import Kingfisher
import SwiftUI

private struct ScaledToFillModifier: ViewModifier {
	/// **scaledToFill** has to be used in conjunction with the exact width and height of container frame in order for the image with any URL to scale correctly without breaking layout
	/// when using **scaledToFill** on image, the clipped part of the image would prevent UI interactions on the views behind it, adding clipped, contentShape fixes it
	func body(content: Content) -> some View {
		GeometryReader { proxy in
			content
				.scaledToFill()
				.frame(size: proxy.size)
				.clipped()
				.contentShape(Rectangle())
		}
	}
}

extension KFImage {
	func placeholder(shouldExpand: Bool) -> KFImage {
		self
			.placeholder {
				PlaceholderImageView(shouldExpand: shouldExpand)
			}
	}

	func scaledToFillContentShape() -> some View {
		modifier(ScaledToFillModifier())
	}
}

//
//  TagView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/29/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

private enum Layout {
	static let textPadding = EdgeInsets(top: 3, leading: 10, bottom: 3, trailing: 10)
	static let cornerRadius = CGFloat(60)
	static let spacing = CGFloat(6)
	static let iconSize = CGSize(width: 16, height: 16)
	static let liveTextFont = Font.custom(TextStyle.FontName.semiBold.rawValue, size: 10)
	static let textFont = Font.custom(TextStyle.FontName.semiBold.rawValue, size: 14)
	static let liveTextPadding = EdgeInsets(top: 3, leading: 5, bottom: 3, trailing: 5)
}

struct TagView: View {
	let text: String
	let image: Image?
	let foregroundColor: Color
	let backgroundColor: Color
	let isLive: Bool
	init(text: String, image: Image? = nil, foregroundColor: Color, backgroundColor: Color, isLive: Bool = false) {
		self.text = text
		self.image = image
		self.foregroundColor = foregroundColor
		self.backgroundColor = backgroundColor
		self.isLive = isLive
	}
	var body: some View {
		HStack(alignment: .center, spacing: Layout.spacing) {
			if let image {
				image
					.resizable()
					.scaledToFit()
					.frame(size: Layout.iconSize)
			}
			Text(text)
				.font(isLive ? Layout.liveTextFont : Layout.textFont)
		}
		.foregroundColor(foregroundColor)
		.padding(isLive ? Layout.liveTextPadding : Layout.textPadding)
		.background(backgroundColor)
		.cornerRadius(Layout.cornerRadius)
		.accessibilityElement(children: .ignore)
	}
}
struct TagView_Previews: PreviewProvider {
	static var previews: some View {
		TagView(text: "Accepts DiningPass", image: Asset.Images.Passes.Coupons.Icons.dining.image, foregroundColor: Asset.Colors.darkGreen.color, backgroundColor: Asset.Colors.Pastel.green.color)
	}
}

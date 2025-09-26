//
//  PlaceholderImageView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/25/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

private enum Layout {
	static let backgroundColor = Color(#colorLiteral(red: 0.9490196078, green: 0.9529411765, blue: 0.9607843137, alpha: 1))
	static let padding = CGFloat(10)
	static let size = CGSize(width: 80, height: 80)
}
struct PlaceholderImageView: View {
	let shouldExpand: Bool

	var body: some View {
		if shouldExpand {
			Asset.Images.Common.placeholder.image
				.resizable()
				.scaledToFit()
				.padding(Layout.padding)
				.background(Layout.backgroundColor)
				.frame(maxWidth: .infinity, maxHeight: .infinity)
				.cornerRadius(Constants.UI.cornerRadius)
		} else {
			Asset.Images.Common.placeholder.image
				.resizable()
				.frame(size: Layout.size)
				.frame(maxWidth: .infinity, maxHeight: .infinity)
				.background(Layout.backgroundColor)
		}
	}
}

struct PlaceholderImageView_Previews: PreviewProvider {
	static var previews: some View {
		PlaceholderImageView(shouldExpand: true)
			.frame(size: CGSize(width: 100, height: 100))
		PlaceholderImageView(shouldExpand: false)
			.frame(size: CGSize(width: 350, height: 180))
	}
}

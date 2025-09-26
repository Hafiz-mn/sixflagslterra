//
//  LoadingListView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct LoadingListView: View {
	let itemCount: Int
	let contentType: ContentType

	init(itemCount: Int, contentType: ContentType) {
		self.itemCount = itemCount
		self.contentType = contentType
	}

	var body: some View {
		VStack(spacing: Constants.UI.Padding.default) {
			ForEach(0..<itemCount, id: \.self) { _ in
				switch contentType {
				case .image(let height):
					LoadingImageView(height: height)
						.shadow()
				case .card(let size):
					switch size {
					case .small:
						LoadingCardView(size: .small)
					case .large:
						LoadingCardView(size: .large)
							.shadow()
					}
				}
			}
		}
		.padding(Constants.UI.Padding.default)
	}
}

extension LoadingListView {
	enum ContentType {
		case image(height: CGFloat)
		case card(size: Size)

		enum Size {
			case small
			case large
		}
	}
}

struct LoadingListView_Previews: PreviewProvider {
	static var previews: some View {
		LoadingListView(itemCount: Constants.UI.LoadingItemCount.small, contentType: .card(size: .small))
	}
}

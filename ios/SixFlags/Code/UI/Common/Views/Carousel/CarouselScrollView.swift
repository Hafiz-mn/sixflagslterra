//
//  CarouselScrollView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/1/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

private enum Layout {
	static let bottomPadding = CGFloat(25)
	static let shadowRadius = CGFloat(8)
}

struct CarouselScrollView: View {
	private let items: [CarouselItem]
	private let blankItem: CarouselItem
	private let isLoading: Bool
	private let layout: CarouselItem.Layout

	init(
		items: [CarouselItem],
		blankItem: CarouselItem,
		isLoading: Bool
	) {
		self.items = items
		self.blankItem = blankItem
		self.isLoading = isLoading
		self.layout = items.first?.layout ?? blankItem.layout
	}

	var body: some View {
		VStack(alignment: .center, spacing: .zero) {
			ScrollView(.horizontal, showsIndicators: false) {
				LazyHStack(spacing: layout.itemSpacing) {
					if isLoading {
						ForEach(0..<Constants.UI.LoadingItemCount.small, id: \.self) { _ in
							blankItem.view
								.frame(size: layout.itemSize)
						}
					} else {
						ForEach(items, id: \.id) { item in
							item.view
								.frame(size: layout.itemSize)
						}
					}
				}
				.padding(.horizontal, layout.horizontalPadding)
			}
			.frame(height: layout.itemHeight)
			.padding(.bottom, Layout.bottomPadding)
			// use a bigger bottom padding and a smaller shadow radius to avoid sharp edge of shadow getting cut off before the next component
			.shadow(
				color: Constants.UI.Shadow.color,
				radius: Layout.shadowRadius,
				x: Constants.UI.Shadow.x,
				y: Constants.UI.Shadow.y
			)
		}
	}
}

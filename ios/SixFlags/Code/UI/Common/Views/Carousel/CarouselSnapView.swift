//
//  CarouselSnapView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI
private enum Layout {
	static let pageIndexViewTopSpacing: CGFloat = 12
}
struct CarouselSnapView: View {
	private let items: [CarouselItem]
	private let isLoading: Bool
	private let blankItem: CarouselItem
	private let layout: CarouselItem.Layout
	private let useLazyLoading: Bool
	private let useLatestDesign: Bool
	@State private var currentIndex: Int = 0
	@GestureState private var translation: CGFloat = 0

	init(
		items: [CarouselItem],
		blankItem: CarouselItem,
		isLoading: Bool,
		useLazyLoading: Bool = true,
		useLatestDesign: Bool = false
	) {
		self.items = items
		self.blankItem = blankItem
		self.isLoading = isLoading
		self.layout = items.first?.layout ?? blankItem.layout
		self.useLazyLoading = useLazyLoading
		self.useLatestDesign = useLatestDesign
	}

	var body: some View {
		VStack(spacing: .zero) {
			GeometryReader { _ in
				DynamicHStack(useLazyStack: useLazyLoading, spacing: layout.itemSpacing) {
					if isLoading {
						ForEach(0..<Constants.UI.LoadingItemCount.small, id: \.self) { _ in
							blankItem.view
								.frame(size: layout.itemSize)
						}
					} else {
						ForEach(items) { item in
							item.view
								.frame(size: layout.itemSize)
								.padding(.top, Constants.UI.Padding.small)
						}
					}
				}
				.offset(x: getXOffset())
				.animation(.easeInOut, value: translation)
				.highPriorityGesture(
					isLoading
					? nil
					: DragGesture()
						.updating($translation) { value, state, _ in
							let predictedIndex = currentIndex + (value.translation.width < 0 ? 1 : -1)
							if predictedIndex < 0 || predictedIndex >= items.count {
								state = value.translation.width * 0.03
							} else {
								state = value.translation.width
							}
						}
						.onEnded { value in
							let newIndex = value.translation.width < 0 ? currentIndex + 1 : currentIndex - 1
							currentIndex = max(min(Int(newIndex), items.count - 1), 0)
						}
				)
				.padding(.horizontal, layout.horizontalPadding)
			}
			.frame(height: layout.itemHeight)
			.padding(.bottom, Constants.UI.Padding.large)
			.if(!useLatestDesign) { view in
				view.shadow()
			}

			if !isLoading && items.count > 1 {
				PageIndexView(
					numberOfPages: items.count,
					currentIndex: currentIndex,
					strokeColor: Asset.Colors.navyBlue.color.opacity(0.4)
				)
				.padding(.top, -Layout.pageIndexViewTopSpacing)
			}
		}
		.background(useLatestDesign ? Asset.Colors.secondaryGray.color : Color.clear)
	}

	private func getXOffset() -> CGFloat {
		if items.count == 1 {
			return 0
		} else {
			return -CGFloat(currentIndex) * (UIScreen.main.bounds.size.width - layout.horizontalPadding * 2 + layout.itemSpacing) + translation
		}
	}
}

struct DynamicHStack<Content: View>: View {
	let useLazyStack: Bool
	let spacing: CGFloat
	let content: Content

	init(useLazyStack: Bool, spacing: CGFloat, @ViewBuilder content: () -> Content) {
		self.useLazyStack = useLazyStack
		self.spacing = spacing
		self.content = content()
	}

	var body: some View {
		Group {
			if useLazyStack {
				LazyHStack(spacing: spacing) {
					content
				}
			} else {
				HStack(spacing: spacing) {
					content
				}
			}
		}
	}
}

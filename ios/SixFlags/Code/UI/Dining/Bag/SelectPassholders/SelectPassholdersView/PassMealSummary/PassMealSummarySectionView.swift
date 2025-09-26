//
//  PassMealSummarySectionView.swift
//  SixFlags
//
//  Created by Krishnarjun Dutta on 29/02/24.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI
// MARK: - 📐Layout
private enum Layout {
	static let borderTopSpace: CGFloat = 10
	static let borderHeight: CGFloat = 1
	static let sectionTitleFont = Font.custom(TextStyle.FontName.regular.rawValue, size: 16)
	static let dropdownImageFrame = CGSize(width: 13, height: 7)
}
// MARK: - 🎨 View Definition
struct PassMealSummarySectionView<Content: View>: View {
	// MARK: - 🔄 Variables
	let title: String
	let isExpanded: Bool
	let onTapHeader: () -> Void
	let content: () -> Content
// MARK: - 🎨 Body View
	var body: some View {
		VStack(alignment: .leading) {
			VStack {
				HStack {
					Text(title)
						.font(Layout.sectionTitleFont)
					Spacer()
					Image(isExpanded ? Asset.Images.Dining.closed.name : Asset.Images.Dining.expanded.name)
						.resizable()
						.aspectRatio(contentMode: .fit)
						.frame(size: Layout.dropdownImageFrame)
						.clipped()
				}
				Rectangle()
					.frame(height: Layout.borderHeight)
					.foregroundColor(Asset.Colors.lightBlack.color)
					.frame(maxWidth: .infinity)
					.padding(.top, Layout.borderTopSpace)
			}
			.onTapGesture {
				self.onTapHeader()
			}
			if isExpanded {
				content()
			}
		}
	}
}
// MARK: - 🔍 Preview
struct PassMealSummarySectionView_Previews: PreviewProvider {
	static var previews: some View {
		PassMealSummarySectionView(
			title: "Karon Mozie (3 Meal / 1 Snack)",
			isExpanded: true,
			onTapHeader: {},
			content: {
				VStack {
					Text("Content 1")
					Text("Content 2")
				}
			}
		)
	}
}

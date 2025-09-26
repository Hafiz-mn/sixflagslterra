//
//  DismissibleNavigationHeaderView.swift
//  SixFlags
//
//  Created by Robert Deans on 5/5/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct DismissibleNavigationHeaderView<TitleView: View>: View {
	enum PresentationType {
		case segue
		case sheet
		case sheetWithShare
		case fullScreenCover
	}

	@Environment(\.dismiss) private var dismiss
	private let titleView: TitleView
	private let isScrolled: Bool
	private let backgroundColor: Color
	private let presentationType: PresentationType

	init(
		@ViewBuilder titleView: @escaping () -> TitleView = { Spacer() },
		isScrolled: Bool = false,
		backgroundColor: Color = .clear,
		presentationType: PresentationType = .segue
	) {
		self.titleView = titleView()
		self.isScrolled = isScrolled
		self.backgroundColor = backgroundColor
		self.presentationType = presentationType
	}

	var body: some View {
		NavigationBarView(
			titleView: {
				titleView
			},
			leadingView: leadingView,
			trailingView: trailingView,
			backgroundColor: backgroundColor,
			roundCorners: false
		)
		.padding(.top, presentationType == .segue || presentationType == .fullScreenCover ? .zero : Constants.UI.Padding.default)
	}

	@ViewBuilder
	private func leadingView() -> some View {
		switch presentationType {
		case .segue:
			NavigationBackButton(isDarkBackground: isScrolled) {
				dismiss()
			}
		case .sheetWithShare:
			NavigationCloseButton(isDownArrow: true, isDarkBackground: isScrolled) {
				dismiss()
			}
		default:
			EmptyView()
		}
	}

	@ViewBuilder
	private func trailingView() -> some View {
		switch presentationType {
		case .fullScreenCover, .sheet:
			NavigationCloseButton(isDarkBackground: isScrolled) {
				dismiss()
			}
		default:
			EmptyView()
		}
	}
}

//
//  NavigationBarView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/15/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct NavigationBarView<TitleView: View, LeadingView: View, TrailingView: View>: View {
	private let titleView: TitleView
	private let leadingView: LeadingView
	private let trailingView: TrailingView
	private let backgroundColor: Color
	private let roundCorners: Bool
	private let displayShadow: Bool

	init(
		@ViewBuilder titleView: @escaping () -> TitleView = { Spacer() },
		@ViewBuilder leadingView: @escaping () -> LeadingView = { Spacer() },
		@ViewBuilder trailingView: @escaping () -> TrailingView = { Spacer() },
		backgroundColor: Color = Constants.UI.NavigationBar.backgroundColor,
		roundCorners: Bool = true,
		displayShadow: Bool = false
	) {
		self.titleView = titleView()
		self.leadingView = leadingView()
		self.trailingView = trailingView()
		self.backgroundColor = backgroundColor
		self.roundCorners = roundCorners
		self.displayShadow = displayShadow
	}

	var body: some View {
		HStack {
			leadingView
				.frame(maxWidth: .infinity, alignment: .leading)
			titleView
				.layoutPriority(1)
				.lineLimit(1)
			trailingView
				.frame(maxWidth: .infinity, alignment: .trailing)
		}
		.foregroundColor(Asset.Colors.white.color)
		.padding(.horizontal, Constants.UI.Padding.default)
		.padding(.bottom, Constants.UI.Padding.large)
		.frame(height: Constants.UI.NavigationBar.height)
		.background(
			backgroundColor
				.cornerRadius(radius: roundCorners ? Constants.UI.cornerRadius : 0, corners: [.bottomLeft, .bottomRight])
				.edgesIgnoringSafeArea([.top])
				.shadow(
					color: Constants.UI.Shadow.color.opacity(displayShadow ? 1 : 0),
					radius: Constants.UI.Shadow.radius,
					x: Constants.UI.Shadow.x,
					y: Constants.UI.Shadow.y
				)
		)
	}
}

struct NavigationBarView_Previews: PreviewProvider {
	static var previews: some View {
		NavigationBarView(
			leadingView: {
				Asset.Images.Common.back.image
					.renderingMode(.template)
					.foregroundColor(Asset.Colors.navyBlue.color)
			},
			trailingView: {
				NavigationChatButton(onTapped: {})
			},
			backgroundColor: .white
		)
		.previewLayout(.sizeThatFits)
	}
}

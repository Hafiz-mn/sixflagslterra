//
//  PullToRefreshPill.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/1/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

private enum Layout {
	static let font = Font.custom(TextStyle.FontName.semiBold.rawValue, size: 9)
	static let textTracking = CGFloat(1.8)
	static let arrowSize = CGSize(width: 8, height: 8)
	static let spacing = CGFloat(4)
	static let cornerRadius = CGFloat(60)
}

struct PullToRefreshPill: View {
	var body: some View {
		HStack(alignment: .center, spacing: Layout.spacing) {
			Image(Asset.Images.Common.downArrow.name)
				.resizable()
				.frame(size: Layout.arrowSize)
			Text(Localizable.General.pullRefresh)
				.font(Layout.font)
				.tracking(Layout.textTracking)
			Image(Asset.Images.Common.downArrow.name)
				.resizable()
				.frame(size: Layout.arrowSize)
		}
		.foregroundColor(Asset.Colors.navyBlue.color)
		.padding(.horizontal, Constants.UI.Padding.small)
		.padding(.vertical, Layout.spacing)
		.background(Asset.Colors.tertiaryLight.color)
		.cornerRadius(Layout.cornerRadius)
		.zIndex(2)
		.transition(.opacity)
	}
}

struct PullToRefreshPill_Previews: PreviewProvider {
	static var previews: some View {
		PullToRefreshPill()
	}
}

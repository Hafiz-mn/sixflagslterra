//
//  NavigationTwoLineTitleView.swift
//  SixFlags
//
//  Created by Robert Deans on 2/24/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

private enum Layout {
	static let titleSpacing = CGFloat(5)
}

struct NavigationTwoLineTitleView: View {
	let title: String
	let titleID: String
	let subtitle: String
	let subtitleID: String

	init(title: String, titleID: String = "", subtitle: String, subtitleID: String = "") {
		self.title = title
		self.titleID = titleID
		self.subtitle = subtitle
		self.subtitleID = subtitleID
	}

	var body: some View {
		VStack(spacing: Layout.titleSpacing) {
			Text(title)
				.textStyle(.buttonXLarge)
				.lineLimit(1)
				.accessibilityIdentifier(titleID)
			Text(subtitle)
				.textStyle(.header6)
				.accessibilityIdentifier(subtitleID)
		}
	}
}

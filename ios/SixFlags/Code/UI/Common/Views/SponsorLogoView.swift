//
//  SponsorLogoView.swift
//  SixFlags
//
//  Created by Robert Deans on 7/7/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let logoMaxWidth = CGFloat(56)
}

struct SponsorLogoView: View {
	let title: String
	let logoURL: URL?
	let textStyle: TextStyle
	let alignment: Alignment
	let verticalPadding: CGFloat
	let maxHeight: HeaderHeight

	var body: some View {
		HStack(spacing: .zero) {
			Text(title)
				.textStyle(textStyle)
				.foregroundColor(Asset.Colors.tertiary.color)
				.lineLimit(1)
			KFImage(logoURL)
				.resizable()
				.scaledToFit()
				.frame(maxWidth: Layout.logoMaxWidth)
				.padding(.vertical, verticalPadding)
		}
		.frame(
			maxWidth: .infinity,
			maxHeight: CGFloat(maxHeight.rawValue),
			alignment: alignment
		)
		.background(Asset.Colors.white.color)
	}
}

extension SponsorLogoView {
	init(
		model: SponsorUiModel,
		textStyle: TextStyle = .body,
		alignment: Alignment = .center,
		verticalPadding: CGFloat = Constants.UI.Padding.small,
		maxHeight: HeaderHeight = .small
	) {
		self.init(
			title: model.caption,
			logoURL: URL(string: model.logoUrl),
			textStyle: textStyle,
			alignment: alignment,
			verticalPadding: verticalPadding,
			maxHeight: maxHeight
		)
	}

	enum HeaderHeight: Int {
		case small = 48
		case large = 56
	}
}

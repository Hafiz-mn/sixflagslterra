//
//  HomeSectionHeaderView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

private enum Layout {
	static let contentPadding = EdgeInsets(top: 20, leading: 20, bottom: 16, trailing: 20)
}

struct HomeSectionHeaderView: View {
	private let title: String
	private let caption: String?
	private let showSeeAllCTA: Bool
	private let seeAllCTATag: String?
	private let seeAllAction: (() -> Void)?

	init(
		title: String,
		caption: String? = nil,
		showSeeAllCTA: Bool = false,
		seeAllCTATag: String? = nil,
		seeAllAction: (() -> Void)? = nil
	) {
		self.title = title
		self.caption = caption
		self.showSeeAllCTA = showSeeAllCTA
		self.seeAllCTATag = seeAllCTATag
		self.seeAllAction = seeAllAction
	}

	var body: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Separator.height) {
			Text(title)
				.textStyle(.header5)
				.foregroundColor(Asset.Colors.black.color)
			HStack {
				if let caption {
					Text(caption)
						.textStyle(.bodySemiBold)
						.foregroundColor(Asset.Colors.tertiary.color)
						.frame(maxWidth: .infinity, alignment: .leading)
				}
				if showSeeAllCTA {
					Spacer()

					WIPButton(
						action: seeAllAction,
						label: {
							HStack(spacing: .zero) {
								Text(Localizable.Action.seeAll)
									.textStyle(.buttonLarge)
								Asset.Images.Common.chevronRight.image
							}
						}
					)
					.buttonStyle(TextButtonStyle())
					.imageScale(.small)
					.accessibilityIdentifier(seeAllCTATag ?? "")
				}
			}
		}
		.padding(Layout.contentPadding)
	}
}

struct HomeSectionHeaderView_Previews: PreviewProvider {
	static var previews: some View {
		HomeSectionHeaderView(
			title: "Section Title",
			caption: "Section Caption",
			showSeeAllCTA: true,
			seeAllAction: nil
		)
	}
}

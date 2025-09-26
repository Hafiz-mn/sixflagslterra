//
//  LookUpPassHeaderView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

private enum Layout {
	static let headerSpacing = Constants.UI.Padding.small
	static let headerBottomPadding = CGFloat(40)
	static let captionOpacity = CGFloat(0.7)
}

struct LookUpPassHeaderView: View {
	// determines if Spacer can shrink when keyboard is active
	let isSpacingDynamic: Bool

	var body: some View {
		VStack(alignment: .leading, spacing: .zero) {
			if isSpacingDynamic {
				Spacer()
					.frame(maxHeight: Constants.UI.NavigationBar.height + Constants.UI.Padding.extraLarge)
			} else {
				Spacer()
					.frame(height: Constants.UI.Padding.extraLarge)
			}

			Text(Localizable.ScanPass.NavHeader.caption)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.opacity(Layout.captionOpacity)
				.padding(.bottom, Layout.headerSpacing)
				.frame(maxWidth: .infinity, alignment: .leading)

			Text(Localizable.ScanPass.Content.lookupPass)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.frame(maxWidth: .infinity, alignment: .leading)

			if isSpacingDynamic {
				Spacer()
					.frame(maxHeight: Layout.headerBottomPadding)
			} else {
				Spacer()
					.frame(height: Layout.headerBottomPadding)
			}
		}
		.padding(.horizontal, Constants.UI.Padding.default)
	}
}

struct LookUpPassHeaderView_Previews: PreviewProvider {
	static var previews: some View {
		LookUpPassHeaderView(isSpacingDynamic: true)
	}
}

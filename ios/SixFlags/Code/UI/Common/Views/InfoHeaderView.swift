//
//  InfoHeaderView.swift
//  SixFlags
//
//  Created by Krishna Yekkala on 10/23/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct InfoHeaderView: View {
	let captionText: String
	var headerText: String?
	var defaultHeight: CGFloat? = 121
	var body: some View {
		ZStack {
			Rectangle()
				.fill(Color.green.opacity(0.3))
			VStack(alignment: .leading, spacing: 5) {
				Image(systemName: "info.circle")
				if let headerText {
					Text(headerText)
						.textStyle(.bodySemiBold)
						.foregroundColor(Asset.Colors.navyBlue.color)
				}
				Text(captionText)
					.textStyle(.smallBody)
					.foregroundColor(.secondary)
			}
			.padding(Constants.UI.Padding.small)
			.frame(maxWidth: .infinity)
		}
		.frame(height: defaultHeight)
		.cornerRadius(Constants.UI.cornerRadius)
	}
}

struct InfoHeaderView_Previews: PreviewProvider {
	static var previews: some View {
		InfoHeaderView(captionText: "")
	}
}

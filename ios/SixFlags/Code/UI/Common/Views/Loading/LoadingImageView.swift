//
//  LoadingImageView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/25/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct LoadingImageView: View {
	let height: CGFloat?

	init(height: CGFloat? = nil) {
		self.height = height
	}

	var body: some View {
		Asset.Colors.loading.color
			.frame(height: height)
			.cornerRadius(Constants.UI.cornerRadius)
			.shimmering()
	}
}

struct LoadingImageView_Previews: PreviewProvider {
	static var previews: some View {
		LoadingImageView()
			.frame(height: 178)
	}
}

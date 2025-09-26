//
//  CoasterComponentView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/1/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

private enum Layout {
	static let componentHeight = CGFloat(260)
	static let yOffset = CGFloat(-10)
}

struct CoasterComponentView: View {
	var body: some View {
		Asset.Images.Home.coaster.image
			.resizable()
			.scaledToFill()
			.frame(height: Layout.componentHeight, alignment: .top)
			.offset(y: Layout.yOffset)
			.clipped()
			.contentShape(Rectangle())
			.background(Asset.Colors.navyBlue.color)
	}
}

struct CoasterComponentView_Previews: PreviewProvider {
	static var previews: some View {
		CoasterComponentView()
	}
}

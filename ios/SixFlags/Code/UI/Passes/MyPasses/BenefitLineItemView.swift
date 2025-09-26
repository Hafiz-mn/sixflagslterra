//
//  BenefitLineItemView.swift
//  SixFlags
//
//  Created by Krishna Yekkala on 2/12/24.
//  Copyright © 2024 Fueled. All rights reserved.
//

import SwiftUI

private enum Layout {
	static let imageSize = CGSize(width: 30, height: 30)
	static let imagePadding = CGFloat(12)
}

struct BenefitLineItemView: View {
	let title: String
	let image: Image?

	@ViewBuilder
	var body: some View {
		HStack {
			if let image {
				image
					.resizable()
					.frame(size: Layout.imageSize)
					.padding(.trailing, Layout.imagePadding)
			}
			Text(title)
				.textStyle(.bodySemiBold)
		}
	}
}

struct BenefitLineItemView_Previews: PreviewProvider {
    static var previews: some View {
		BenefitLineItemView(title: "", image: nil)
    }
}

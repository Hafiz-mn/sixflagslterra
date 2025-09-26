//
//  RideTextComponentView.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 5/4/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let verticalPadding = Constants.UI.Padding.extraLarge * 4 // 80
	static let horizontalPadding = Constants.UI.Padding.extraLarge * 1.5 // 30
}

struct RideTextComponentView: View {
	let rideFact: String

	var body: some View {
		Text(rideFact)
			.textStyle(.header4)
			.foregroundColor(.white)
			.multilineTextAlignment(.center)
			.fixedSize(horizontal: false, vertical: true)
			.frame(maxWidth: .infinity)
			.padding(.vertical, Layout.verticalPadding)
			.padding(.horizontal, Layout.horizontalPadding)
			.background(Asset.Colors.navyBlue.color)
			.accessibilityIdentifier(UiTags.RideDetail().RIDE_FACT)
	}
}

extension RideTextComponentView {
	init(component: RideDetailContent.TextComponent) {
		self.init(rideFact: component.body)
	}
}

struct RideTextComponentView_Previews: PreviewProvider {
	static var previews: some View {
		RideTextComponentView(rideFact: "The space rockets will fly side to side, up and down, and front to back to get you to Marvin’s home planet, Mars.")
	}
}

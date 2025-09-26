//
//  GamingSignupGameSelectionComponentView.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/16/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let itemSize = CGSize(width: 230, height: 288)
}

struct GamingSignupGameSelectionComponentView: View {
	let component: GamingSignupContent.GameSelectionComponent
	let shouldDisableCTAs: Bool
	let selectAction: (GameTypeUiModel) -> Void

	var body: some View {
		Group {
			Text(component.title)
				.textStyle(.subtitle5)

			if component.isError {
				ErrorView(errorMessage: Localizable.Gaming.Error.selectGame, isToast: false)
			}

			VStack(alignment: .center, spacing: .zero) {
				ScrollView(.horizontal, showsIndicators: false) {
					HStack(spacing: Constants.UI.Padding.small) {
						ForEach(component.games, id: \.id) { game in
							GameItemView(modelAction: .init(model: game, detailsAction: selectAction))
								.frame(size: Layout.itemSize)
								.disabled(shouldDisableCTAs)
						}
					}
					.padding(.horizontal, Constants.UI.Padding.default)
				}
				.padding(.bottom, Constants.UI.Padding.extraLarge)
			}
			.padding(.horizontal, -Constants.UI.Padding.default)
			.padding(.top, Constants.UI.Padding.large)
		}
	}
}

struct GamingSignupGameSelectionComponentView_Previews: PreviewProvider {
	static var previews: some View {
		GamingSignupGameSelectionComponentView(component: .mock, shouldDisableCTAs: false, selectAction: { _ in })
	}
}

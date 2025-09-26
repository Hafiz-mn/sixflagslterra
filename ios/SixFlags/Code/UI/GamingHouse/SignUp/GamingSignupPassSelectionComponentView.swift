//
//  GamingSignupPassSelectionComponentView.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/16/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let playerPadding = CGFloat(14)
}

struct GamingSignupPassSelectionComponentView: View {
	let component: GamingSignupContent.PassSelectionComponent
	let selectAction: (GamingPassUiModel) -> Void

	var body: some View {
		VStack(alignment: .leading, spacing: .zero) {
			Text(component.title)
				.textStyle(.subtitle5)
				.padding(.bottom, Constants.UI.Padding.large)

			Text(Localizable.Gaming.Title.selectPlayer)
				.textStyle(.smallBody)
				.padding(.bottom, Constants.UI.Padding.small)

			ForEach(component.passes, id: \.self) {
				selectPassRow(pass: $0)
			}
		}
		.padding(.bottom, Constants.UI.Padding.extraLarge)
	}

	private func selectPassRow(pass: GamingPassUiModel) -> some View {
		VStack(spacing: .zero) {
			HStack(spacing: Constants.UI.Padding.small) {
				SelectorButton(
					type: .single,
					selectedState: pass.isSelected ? .all : .none,
					action: {
						selectAction(pass)
					}
				)

				Text("\(pass.firstName) \(pass.lastName)")
					.textStyle(.bodySemiBold)
					.foregroundColor(Asset.Colors.black.color)

				Text(pass.mediaNumber)
					.textStyle(.body)
					.foregroundColor(Asset.Colors.tertiary.color)
					.frame(maxWidth: .infinity, alignment: .leading)
			}
			.padding(.vertical, Layout.playerPadding)
			.onTapGesture {
				selectAction(pass)
			}

			Separator()
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.accessibilityIdentifier(UiTags.Gaming().PLAYER)
		.accessibilityElement(children: .ignore)
	}
}

struct GamingSignupPassSelectionComponentView_Previews: PreviewProvider {
	static var previews: some View {
		GamingSignupPassSelectionComponentView(component: .mock, selectAction: { _ in })
	}
}

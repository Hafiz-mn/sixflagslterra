//
//  PassItemConciseView.swift
//  SixFlags
//
//  Created by Krishna Kumar on 9/7/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let textSpacing = CGFloat(4)
	static let height = CGFloat(180)
}

struct PassItemConciseView: View {
	private let pass: PassModel
	private let buttonAction: ((String) -> Void)?
	init(
		pass: PassModel,
		buttonAction: ((String) -> Void)? = nil
	) {
		self.pass = pass
		self.buttonAction = buttonAction
	}
	var body: some View {
		VStack {
			content
		}
		.frame(height: Layout.height)
		.backgroundGradient(.passesGradient(height: Layout.height, passColor: pass.passColor))
		.cornerRadius(Constants.UI.cornerRadius)
	}

	private var content: some View {
		ZStack(alignment: .top) {
			VStack(alignment: .leading, spacing: 3) {
				Text(pass.ownerName)
					.textStyle(.header6)
					.padding(.bottom, Layout.textSpacing)
					.accessibilityIdentifier(UiTags.Gaming().PASS_OWNER)

				Text(pass.passName)
						.textStyle(.header4)
						.lineLimit(2)
						.accessibilityIdentifier(UiTags.Gaming().PASS_TITLE)

				Text(Localizable.SpeedyPass.BottomSheet.content(pass.mediaNumber ?? ""))
					.textStyle(.body)
					.lineLimit(2)
					.accessibilityIdentifier(UiTags.Gaming().PASS_TITLE)

				Button {
					if let buttonAction {
						buttonAction(pass.mediaNumber ?? "")
					}
				} label: {
					HStack {
						Text(Localizable.SpeedyPass.BottomSheet.cta)
						Asset.Images.Common.chevronRight.image
					}
				}
				.padding(.top, Constants.UI.Padding.default)
				.buttonStyle(TertiaryButtonStyle())
			}
			.padding(.leading, Constants.UI.Padding.default)
			.padding(.top, Constants.UI.Padding.default)
			.padding(.bottom, Constants.UI.Padding.default)
			.foregroundColor(Asset.Colors.white.color)
			.frame(maxWidth: .infinity, alignment: .leading)
		}
	}

	@ViewBuilder
	private var backgroundGradient: some View {
		PassItemShape(passColor: pass.passColor)
	}
}

extension PassItemConciseView {
	init(
		passModelAction pass: CarouselItem.ModelAction<PassModel>
	) {
		self.init(
			pass: pass.model,
			buttonAction: pass.detailsAction
		)
	}
}

struct PassItemConciseView_Previews: PreviewProvider {
	static var previews: some View {
		PassItemConciseView(
			pass: PassModel(
					id: "",
					ownerName: "Name",
					passName: "Diamond Pass",
					passColor: .gold
				),
			buttonAction: nil
		)
		.frame(height: 113)
		.padding(.horizontal, Constants.UI.Padding.default)
	}
}

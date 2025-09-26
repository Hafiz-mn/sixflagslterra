//
//  GamingSignupSweepstakesComponentView.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/16/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let largePadding = CGFloat(40)
	static let iconSize = CGSize(width: 16, height: 16)
}

struct GamingSignupSweepstakesComponentView: View {
	let component: GamingSignupContent.SweepstakesComponent
	let registrationInProgress: Bool
	let shouldDisplaySweepstakesError: Bool
	let toggleAction: () -> Void
	let enterSweepstakesAction: () -> Void

	var body: some View {
		VStack(alignment: .leading, spacing: .zero) {
			HStack(alignment: .center, spacing: Constants.UI.Padding.small) {
				Asset.Images.Common.alert.image
					.resizable()
					.frame(size: Layout.iconSize)

				Text(Localizable.Gaming.Sweepstakes.toast)
					.textStyle(.bodySemiBold)
					.fixedSize(horizontal: false, vertical: true)
			}
			.padding(Constants.UI.Padding.small)
			.background(Asset.Colors.Pastel.green.color)
			.cornerRadius(Constants.UI.cornerRadius)
			.accessibilityIdentifier(UiTags.Gaming().SWEEPSTAKES_INFO)
			.accessibilityElement(children: .ignore)
			.padding(.bottom, Layout.largePadding)

			Group {
				Text(component.title)
					.textStyle(.subtitle5)
					.padding(.bottom, Constants.UI.Padding.small)

				Text(Localizable.Gaming.Sweepstakes.content)
					.textStyle(.body)
					.padding(.bottom, Constants.UI.Padding.large)
					.accessibilityIdentifier(UiTags.Gaming().SWEEPSTAKES_DESCRIPTION)

				Text(Localizable.Gaming.Sweepstakes.grandPrizeTitle)
					.textStyle(.bodySemiBold)

				formattedPrizeContent(Localizable.Gaming.Sweepstakes.grandPrizeContent)

				Text(Localizable.Gaming.Sweepstakes.secondPrizeTitle)
					.textStyle(.bodySemiBold)

				formattedPrizeContent(Localizable.Gaming.Sweepstakes.secondPrizeContent)
			}
			.multilineTextAlignment(.leading)
			.fixedSize(horizontal: false, vertical: true)
			.foregroundColor(Asset.Colors.black.color)

			rulesAndTermsView

			if shouldDisplaySweepstakesError {
				ErrorView(errorMessage: Localizable.Gaming.Continue.error)
					.padding(.top, Constants.UI.Padding.small)
			}

			Button(component.hasEnteredSweepstakes ? Localizable.Gaming.Cta.registerComplete : Localizable.Gaming.Cta.enterSweepstakes) {
				enterSweepstakesAction()
			}
			.buttonStyle(
				component.hasEnteredSweepstakes
				? PrimaryButtonStyle(
					backgroundColor: Asset.Colors.Pastel.green.color,
					foregroundColor: Asset.Colors.darkGreen.color,
					isLoading: registrationInProgress
				)
				: PrimaryButtonStyle(isLoading: registrationInProgress)
			)
			.disabled(!component.acceptedSweepstakesTerms || component.hasEnteredSweepstakes)
			.accessibilityIdentifier(component.hasEnteredSweepstakes ? UiTags.Gaming().SWEEPSTAKES_CTA_SUCCESS : UiTags.Gaming().SWEEPSTAKES_CTA)
			.padding(.vertical, Constants.UI.Padding.default)

			Text(Localizable.Gaming.Sweepstakes.caption)
				.textStyle(.smallBody)
				.multilineTextAlignment(.leading)
				.fixedSize(horizontal: false, vertical: true)

			if let error = component.error {
				ErrorView(errorMessage: error)
					.padding(.top, Constants.UI.Padding.small)
			}
		}
		.padding(.bottom, Layout.largePadding)
	}

	private func formattedPrizeContent(_ string: String) -> some View {
		VStack(alignment: .leading, spacing: .zero) {
			ForEach(string.components(separatedBy: "\n"), id: \.self) { prize in
				HStack(alignment: .top) {
					Text(Localizable.General.dotSeparator)
						.textStyle(.body)
					Text(prize)
						.textStyle(.body)
				}
			}
		}
		.padding(.bottom, Constants.UI.Padding.extraLarge)
	}

	private var rulesAndTermsView: some View {
		HStack(alignment: .top, spacing: Constants.UI.Padding.small) {
			SelectorButton(
				type: .multi,
				selectedState: component.acceptedSweepstakesTerms ? .all : .none,
				action: toggleAction
			)
			.accessibilityIdentifier(UiTags.Gaming().AGREE_RULES_CHECKBOX)

			let fullString = Localizable.Gaming.Sweepstakes.terms
			let highlightedString = Localizable.Gaming.Sweepstakes.termsClickText
			let termsText = fullString.tappableAttributedString(
				highlightedString: highlightedString,
				url: GamingSignupViewModel.companion.GAMING_RULES_URL
			)
			Text(termsText)
				.textStyle(.smallBody)
				.tint(Asset.Colors.darkBlue.color)
				.multilineTextAlignment(.leading)
				.fixedSize(horizontal: false, vertical: true)
				.foregroundColor(Asset.Colors.black.color)
		}
	}
}

struct GamingSignupSweepstakesComponentView_Previews: PreviewProvider {
	static var previews: some View {
		GamingSignupSweepstakesComponentView(component: .mock, registrationInProgress: false, shouldDisplaySweepstakesError: false, toggleAction: {}, enterSweepstakesAction: {})
	}
}

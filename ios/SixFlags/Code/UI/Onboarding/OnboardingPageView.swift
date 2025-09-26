//
//  OnboardingPageView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/23/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let imageSize = CGSize(width: 320, height: 320)
	static let imageNormalScale = CGFloat(1)
	static let imageSmallScale = CGFloat(0.5)
	static let imageBottomPadding = CGFloat(53)
	static let captionBottomPadding = CGFloat(17)
	static let titleBottomPadding = CGFloat(30)
	static let descriptionBottomPadding = CGFloat(59)
	static let descriptionHeight = CGFloat(70)
}

struct OnboardingPageView: View {
	let step: ValuePropStep
	@State var scale = Layout.imageNormalScale

	var body: some View {
		VStack(alignment: .center) {
			LottieView(fileName: step.lottieFileName, loopMode: .playOnce)
				.frame(size: Layout.imageSize)
			Spacer()
				.frame(maxHeight: Layout.imageBottomPadding)
			Group {
				Text(step.caption)
					.textStyle(.header6)
				Spacer()
					.frame(height: Layout.captionBottomPadding)
				Text(step.title)
					.textStyle(.header4)
					.accessibilityIdentifier(UiTags.Onboarding().ONBOARDING_TITLE)
				Spacer()
					.frame(height: Layout.titleBottomPadding)
				Text(step.description_)
					.textStyle(.bodySemiBold)
					.frame(height: Layout.descriptionHeight, alignment: .top)
				Spacer()
					.frame(maxHeight: Layout.descriptionBottomPadding)
			}
			.multilineTextAlignment(.center)
			.fixedSize(horizontal: false, vertical: true)
			.foregroundColor(Asset.Colors.black.color)
			.frame(maxWidth: .infinity)
		}
		.padding(.horizontal, Constants.UI.Padding.default)
	}
}

extension ValuePropStep {
	fileprivate var lottieFileName: String {
		switch type {
		case .navigation:
			return Files.LottieAnimations.Onboarding.navigationJson.name
		case .awareness:
			return Files.LottieAnimations.Onboarding.awarenessJson.name
		case .personalization:
			return Files.LottieAnimations.Onboarding.personalizationJson.name
		default:
			return Files.LottieAnimations.Onboarding.navigationJson.name
		}
	}
}

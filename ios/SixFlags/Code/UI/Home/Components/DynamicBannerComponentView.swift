//
//  DynamicBannerComponentView.swift
//  SixFlags
//
//  Created by Krishnarjun Dutta on 09/02/24.
//  Copyright © 2024 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let spacing: CGFloat = 4
	static let height: CGFloat = 206
	static let textSpacing = Constants.UI.Padding.small
	static let bannerSpacing: CGFloat = 45
	static let titleTextSize: CGFloat = 24
	static let bannerRibbonOffset: CGFloat = 10
	static let bannerRibbonTopOffset: CGFloat = 14
	static let currencySpacing: CGFloat = 4
	static let imageProperties = ImageProperties(width: 350, height: 200, offsetY: 10)
	static let bannerRibbonProperties = RibbonProperties(width: 100, height: 100)
	static let maxWidth: CGFloat = 175
	static let middleSpacerWidth: CGFloat = 230
	static let leadingPadding: CGFloat = 10
	static let baseScale: CGFloat = 5 / 844
	static let dynamicMultiplier: CGFloat = 0.00016

	struct ImageProperties {
		let width: CGFloat
		let height: CGFloat
		let offsetY: CGFloat
	}

	struct RibbonProperties {
		let width: CGFloat
		let height: CGFloat
	}
}
struct DynamicBannerComponentView: View {
	let header: String
	let subtitle: String
	let secondDescription: String
	let buttonText: String
	let buttonUrl: String
	let ribbonText: String
	let isStartBlock: Bool
	let isEndBlock: Bool
	let onTapped: () -> Void
	var body: some View {
		VStack {
			contentView
		}
	}

	private var contentView: some View {
		Button(action: onTapped) {
			buttonContent
		}
		.accessibilityElement(children: .ignore)
		.accessibilityIdentifier(UiTags.Home().ADD_ON_ITEM)
		.cornerRadius(Constants.UI.cornerRadius)
		.padding([.leading, .trailing], Constants.UI.Padding.default)
		.homeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock)
	}

	private var buttonContent: some View {
		VStack(alignment: .leading, spacing: .zero) {
			headerView
			subtitleView
			Spacer()
				.frame(height: Layout.bannerSpacing)
			descriptionView
			actionButtonView
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.padding(.horizontal, Constants.UI.Padding.default)
		.frame(height: Layout.height)
		.background(bannerImage)
		.cornerRadius(Constants.UI.cornerRadius)
	}

	private var headerView: some View {
		Text(header)
			.textStyle(.header4)
			.foregroundColor(Asset.Colors.white.color)
			.padding(.top, Constants.UI.Padding.default)
			.lineLimit(2)
			.multilineTextAlignment(.leading)
	}

	private var subtitleView: some View {
		Text(subtitle)
			.textStyle(.smallBody)
			.foregroundColor(Asset.Colors.white.color)
			.padding(.bottom, Layout.spacing)
			.lineLimit(2)
			.multilineTextAlignment(.leading)
			.padding(.trailing, Layout.bannerRibbonProperties.width)
	}

	private var descriptionView: some View {
		Text(secondDescription)
			.textStyle(.body)
			.foregroundColor(Asset.Colors.white.color)
			.padding([.bottom, .top], Constants.UI.Padding.small)
			.lineLimit(2)
			.multilineTextAlignment(.leading)
	}

	private var actionButtonView: some View {
		Button(action: onTapped) {
			HStack {
				Text(buttonText)
					.lineLimit(1)
					.minimumScaleFactor(0.6)
					.foregroundColor(Asset.Colors.white.color)
				Image(Asset.Images.Common.chevronRight.name)
					.resizable()
					.frame(size: Constants.UI.buttonIconSize)
					.foregroundColor(Asset.Colors.white.color)
			}
		}
		.frame(maxWidth: .infinity)
		.buttonStyle(PrimaryButtonStyle())
		.padding(.bottom, Constants.UI.Padding.default)
	}

	private var bannerImage: some View {
		ZStack {
			backgroundImage
			ribbonOverlay
		}
	}

	private var backgroundImage: some View {
		Image(Asset.Images.Home.salesBannerBG.name)
			.resizable()
			.scaledToFill()
			.offset(y: Layout.imageProperties.offsetY)
	}

	private var ribbonOverlayExpanded: some View {
		VStack {
			bannerRibbon
			.frame(maxWidth: .infinity, alignment: .trailing)
			.padding(.trailing, Constants.UI.Padding.small / 2)
			.padding(.top, Constants.UI.Padding.large * 2)
		}
		.frame(maxHeight: .infinity, alignment: .top)
	}

	private var ribbonOverlay: some View {
		VStack {
			Spacer()
				.frame(height: ribbonHeight)

			HStack {
				Spacer().frame(width: Layout.middleSpacerWidth)
				bannerRibbon
			}

			Spacer()
		}
	}

	private var ribbonHeight: CGFloat {
		let scalingFactor = Layout.baseScale + (Layout.dynamicMultiplier * (UIScreen.main.bounds.height - 844))
		let scaledHeight = UIScreen.main.bounds.height * max(scalingFactor, 0)
		return min(scaledHeight, Constants.UI.Padding.large)
	}

	private var bannerRibbon: some View {
		ZStack {
			Image(Asset.Images.Common.starYellow.name)
				.resizable()
				.frame(width: Layout.bannerRibbonProperties.width, height: Layout.bannerRibbonProperties.height)
				.padding(.top, Constants.UI.Padding.large)
			ribbonContent
				.rotationEffect(.degrees(20))
		}
	}

	private var ribbonContent: some View {
		HStack {
			Text(ribbonText)
				.textStyle(.header5)
				.foregroundColor(.black)
				.lineLimit(1)
				.minimumScaleFactor(0.8)
				.padding(.top, Layout.bannerRibbonTopOffset)
				.padding(.leading, -Layout.spacing)
		}
		.padding(.leading, Layout.leadingPadding)
	}
}
extension DynamicBannerComponentView {
	init(component: ParkHomeContent.PromotionComponent, onTapped: @escaping () -> Void) {
		self.init(
			header: component.textHeading,
			subtitle: component.textSubheading1,
			secondDescription: component.textSubheading2,
			buttonText: component.textButton,
			buttonUrl: component.urlButton,
			ribbonText: component.textRibbon,
			isStartBlock: component.isStartBlock,
			isEndBlock: component.isEndBlock,
			onTapped: onTapped
		)
	}
}

struct DynamicBannerComponentView_Previews: PreviewProvider {
	static var previews: some View {
		DynamicBannerComponentView(
			header: "The best gift",
			subtitle: "From 15 to the 31 of December 2023",
			secondDescription: "Now only $600.00 for the Platinum Pass 2024!",
			buttonText: "Click This Really Long Button",
			buttonUrl: "https://www.sixflags.com/",
			ribbonText: "$600.00",
			isStartBlock: false,
			isEndBlock: false,
			onTapped: {}
		)
	}
}

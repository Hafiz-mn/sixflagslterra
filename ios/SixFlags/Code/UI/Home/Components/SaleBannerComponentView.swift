//
//  SaleBannerComponentView.swift
//  SixFlags
//
//  Created by Krishna Kumar on 11/17/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let spacing: CGFloat = 4
	static let height: CGFloat = 206
	static let textSpacing = Constants.UI.Padding.small
	static let bannerSpacing: CGFloat = 45
	static let titleTextSize: CGFloat = 24
	static let saleBadgeOffset: CGFloat = 10
	static let currencySpacing: CGFloat = 4
	static let imageProperties = ImageProperties(width: 350, height: 200, offsetY: 10)
	static let saleBadgeProperties = BadgeProperties(width: 100, height: 100)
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

	struct BadgeProperties {
		let width: CGFloat
		let height: CGFloat
	}
}

struct SaleBannerComponentView: View {
	let header: String
	let subtitle: String
	let secondDescription: String
	let buttonText: String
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
		.frame(width: Layout.maxWidth)
		.buttonStyle(PrimaryButtonStyle())
		.padding(.bottom, Constants.UI.Padding.default)
	}

	private var bannerImage: some View {
		ZStack {
			backgroundImage
			badgeOverlay
		}
	}

	private var backgroundImage: some View {
		Image(Asset.Images.Home.salesBannerBG.name)
			.resizable()
			.scaledToFill()
			.offset(y: Layout.imageProperties.offsetY)
	}

	private var badgeOverlayExpanded: some View {
		VStack {
			saleBadge
			.frame(maxWidth: .infinity, alignment: .trailing)
			.padding(.trailing, Constants.UI.Padding.small / 2)
			.padding(.top, Constants.UI.Padding.large * 2)
		}
		.frame(maxHeight: .infinity, alignment: .top)
	}

	private var badgeOverlay: some View {
		VStack {
			Spacer()
				.frame(height: badgeHeight)

			HStack {
				Spacer().frame(width: Layout.middleSpacerWidth)
				saleBadge
			}

			Spacer()
		}
	}

	private var badgeHeight: CGFloat {
		let scalingFactor = Layout.baseScale + (Layout.dynamicMultiplier * (UIScreen.main.bounds.height - 844))
		let scaledHeight = UIScreen.main.bounds.height * max(scalingFactor, 0)
		return min(scaledHeight, Constants.UI.Padding.large)
	}

	private var saleBadge: some View {
		ZStack {
			Image(Asset.Images.Common.starYellow.name)
				.resizable()
				.frame(width: Layout.saleBadgeProperties.width, height: Layout.saleBadgeProperties.height)
				.padding(.top, Constants.UI.Padding.large)
			badgeContent
				.rotationEffect(.degrees(20))
		}
	}

	private var badgeContent: some View {
		HStack(alignment: .center, spacing: 0) {
			Text(Localizable.Home.Sales.Banner.Badge.text)
				.textStyle(.header5)
				.foregroundColor(.black)
				.lineLimit(1)
				.minimumScaleFactor(0.8)
				.padding([.leading], Layout.currencySpacing * 1.6)
			Text(Localizable.Home.Sales.Banner.Badge.subtext)
				.textStyle(.smallBody)
				.foregroundColor(.black)
				.minimumScaleFactor(0.5)
				.padding(.trailing, Layout.spacing * 3)
				.padding(.leading, Layout.spacing * 0.9)
		}
		.padding(.leading, Layout.leadingPadding)
	}
}

extension SaleBannerComponentView {
	init(component: ParkHomeContent.BlackFridaySalesComponent, onTapped: @escaping () -> Void) {
		self.init(
			header: component.headerText,
			subtitle: component.descriptionText,
			secondDescription: component.secondDescriptionText,
			buttonText: component.buttonText,
			isStartBlock: component.isStartBlock,
			isEndBlock: component.isEndBlock,
			onTapped: onTapped
		)
	}
}

struct SaleBannerComponentView_Previews: PreviewProvider {
	static var previews: some View {
		SaleBannerComponentView(
			header: "El mejor regalo",
			subtitle: "Del 15 al 31 de Diciembre de 2023",
			secondDescription: "¡Ahorra $600.00 en Platinum Pass 2024!",
			buttonText: "Comprar",
			isStartBlock: false,
			isEndBlock: false,
			onTapped: {}
		)
	}
}

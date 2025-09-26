//
//  MobileFoodOrderComponentView.swift
//  SixFlags
//
//  Created by Krishna Yekkala on 8/16/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let spacing = CGFloat(4)
	static let topSpacingBadgeType = CGFloat(20)
	static let topSpacingPercentage = CGFloat(-7)
	static let topSpacingPercentageType = CGFloat(-10)
	static let topSpacingSale = CGFloat(-5)
	static let height = CGFloat(206)
	static let textSpacing = Constants.UI.Padding.small
	static let titleTextSize = CGFloat(24)
	static let imageProperties = (
		width: CGFloat(435), height: CGFloat(372),
		offsetX: CGFloat(120), offsetY: CGFloat(35)
	)
	static let saleBadgeProperties = (
		offsetX: CGFloat(105),
		offsetY: CGFloat(-35)
	)
	static let buttonOffset = (x: CGFloat(-70), y: CGFloat(55))
	static let maxWidth = CGFloat(175)
	static let rotationAngle = CGFloat(20)
}
struct MobileFoodOrderComponentView: View {
	let title: String
	let caption: String
	let isStartBlock: Bool
	let isEndBlock: Bool
	let onTapped: () -> Void
	let percentage: String
	let percentageType: String
	let discount: Int

	var body: some View {
		VStack {
			headerView
			contentView
		}
	}

	private var headerView: some View {
		HomeSectionHeaderView(
			title: title,
			caption: caption,
			showSeeAllCTA: false,
			seeAllAction: nil
		)
	}

	private var contentView: some View {
		Button(action: onTapped) {
			buttonContent
		}
		.accessibilityElement(children: .ignore)
		.accessibilityIdentifier(UiTags.Home().FEATURED_RESTAURANT_SEE_ALL)
		.cornerRadius(Constants.UI.cornerRadius)
		.padding([.leading, .trailing], Constants.UI.Padding.default)
		.homeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock)
	}

	private var buttonContent: some View {
		VStack(alignment: .leading, spacing: .zero) {
			Text(Localizable.Restaurants.MobileOrdering.Banner.header)
				.textStyle(.smallBodySemiBold)
				.foregroundColor(Asset.Colors.yellow.color)
				.padding(.top, Constants.UI.Padding.extraLarge)
				.padding(.bottom, Constants.UI.Padding.small)

			Text(Localizable.Restaurants.MobileOrdering.Banner.content)
				.textStyle(.header5)
				.foregroundColor(Asset.Colors.white.color)
				.padding(.bottom, Layout.spacing)
				.lineLimit(2)
				.multilineTextAlignment(.leading)

			Spacer()

			HStack(spacing: Layout.spacing) {
				Text(Localizable.Restaurants.MobileOrdering.Banner.cta)
					.textStyle(.buttonLarge)
					.foregroundColor(Asset.Colors.white.color)

				Image(Asset.Images.Common.chevronRight.name)
					.resizable()
					.frame(size: Constants.UI.buttonIconSize)
					.foregroundColor(Asset.Colors.white.color)
			}
			.padding(.bottom, Constants.UI.Padding.large)
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.padding(.horizontal, Constants.UI.Padding.default)
		.frame(height: Layout.height)
		.background(image)
		.cornerRadius(Constants.UI.cornerRadius)
	}

	private var image: some View {
		ZStack {
			Image(Asset.Images.Home.burger.name)
				.resizable()
				.frame(width: Layout.imageProperties.width, height: Layout.imageProperties.height)
				.aspectRatio(contentMode: .fit)
				.offset(x: Layout.imageProperties.offsetX, y: Layout.imageProperties.offsetY)
				.background(GradientBackgroundView())
			salesbadgeView
		}
	}
	private var salesbadgeView: some View {
		ZStack {
			Asset.Images.Home.blankBadge.image
				.frame(alignment: .trailing)
			VStack(spacing: .zero) {
				Text(bonusTypeValue)
					.textStyle(.header7)
					.padding(.top, paddingValue)
					.opacity(bonusOpacityValue)
				Text(percentageValue)
					.textStyle(.header3)
					.padding(.top, Layout.topSpacingPercentage)
				Text(percentageType)
					.textStyle(.header3)
					.padding(.top, Layout.topSpacingPercentageType)
				Text(bonusTypeValue)
					.textStyle(.header7)
					.padding(.top, Layout.topSpacingSale)
					.opacity(saleOpacityValue)
			}
			.rotationEffect(Angle(degrees: Layout.rotationAngle))
			.foregroundColor(Asset.Colors.navyBlue.color)
		}
		.offset(x: Layout.saleBadgeProperties.offsetX, y: Layout.saleBadgeProperties.offsetY)
		.opacity(badgeOpacityValue)
	}
	private var paddingValue: CGFloat {
		discount <= 10 && discount > 0 ? Layout.topSpacingBadgeType : Layout.topSpacingPercentageType
	}
	private var bonusOpacityValue: Double {
		discount <= 10 && discount > 0 ? 1.0 : 0.0
	}
	private var saleOpacityValue: Double {
		discount > 10 ? 1.0 : 0.0
	}
	private var badgeOpacityValue: Double {
		discount > 0 ? 1.0 : 0.0
	}
	private var percentageValue: String {
		"\(discount)%"
	}
	private var bonusTypeValue: String {
		discount <= 10 && discount > 0 ? "BONUS" : "Sale"
	}
}

extension MobileFoodOrderComponentView {
	init(component: ParkHomeContent.MobileFoodOrderingComponent, onTapped: @escaping () -> Void) {
		self.init(
			title: component.title,
			caption: component.caption,
			isStartBlock: component.isStartBlock,
			isEndBlock: component.isEndBlock,
			onTapped: onTapped,
			percentage: "10%",
			percentageType: "OFF",
			discount: 0
		)
	}
}

struct MobileFoodOrderComponentView_Previews: PreviewProvider {
	static var previews: some View {
		MobileFoodOrderComponentView(
			title: "Title",
			caption: "Caption",
			isStartBlock: false,
			isEndBlock: false,
			onTapped: {},
			percentage: "10%",
			percentageType: "OFF",
			discount: 0
		)
	}
}

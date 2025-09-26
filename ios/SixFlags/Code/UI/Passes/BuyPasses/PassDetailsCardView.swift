//
//  PassDetailsCardView.swift
//  SixFlags
//
//  Created by Robert Deans on 4/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let priceFont = Font.custom(TextStyle.FontName.semiBold.rawValue, size: 34)
	static let descriptionFont = Font.custom(TextStyle.FontName.regular.rawValue, size: 14)
	static let captionBottomPadding = CGFloat(10)
	static let groupTextCornerRadius = CGFloat(40)
	static let allParkSize = CGSize(width: 85.0, height: 85.0)
	static let topGradientHeight = CGFloat(50)
	static let bottomGradientHeight = CGFloat(100)
	static let allPassIconTop = 85.0
	static let allPassIconTralling = 20.0
}

struct PassDetailsCardView: View {
	let id: String
	let title: String
	let priceText: String
	let includeMonthSuffix: Bool
	let isAllParksPassport: Bool
	let postPriceCaption: String?
	let passColor: PassColorUiModel
	let benefits: [ProductBenefitUiModel]
	var isGroupPass: Bool
	let groupPassOptions: [GroupPassOptionUiModel]

	let onBuyPassTapped: () -> Void
	let onGroupPassTapped: (GroupPassOptionUiModel) -> Void

	var body: some View {
		ZStack(alignment: .bottom) {
			Color.clear
				.backgroundGradient(.passesGradient(height: UIScreen.main.bounds.height, passColor: passColor))
				.ignoresSafeArea()
			VStack(spacing: .zero) {
				headerView
				benefitsScrollView
				footerView
			}
		}
		.foregroundColor(Asset.Colors.white.color)
	}

	private var headerView: some View {
		VStack(spacing: .zero) {
			Spacer()
				.frame(height: Constants.UI.NavigationBar.height)
			Text(Localizable.BuyPassDetail.Header.caption)
				.textStyle(.header6)
				.frame(maxWidth: .infinity, alignment: .leading)
			Text(title)
				.textStyle(.header4)
				.frame(maxWidth: .infinity, alignment: .leading)
				.padding(.bottom, Constants.UI.Padding.default)
				.accessibilityIdentifier(UiTags.BuyPass().PASS_NAME)
		}
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	private var benefitsScrollView: some View {
		ScrollView(showsIndicators: false) {
			VStack(spacing: Constants.UI.Padding.large) {
				Spacer()
					.frame(height: Layout.topGradientHeight)
				ForEach(benefits) { benefit in
					HStack(spacing: Constants.UI.Padding.small) {
						(
							benefit.isIncluded
							? Asset.Images.Passes.included.image
							: Asset.Images.Passes.excluded.image
						)
						.frame(size: Constants.UI.buttonIconSize)
						.accessibilityIdentifier(benefit.tag)

						Text(benefit.text)
							.strikethrough(!benefit.isIncluded)
							.textStyle(.smallBody)
							.opacity(benefit.isIncluded ? 1 : 0.5)
							.accessibilityIdentifier(UiTags.BuyPass().PASS_BENEFIT)
					}
					.frame(maxWidth: .infinity, alignment: .leading)
				}

				Spacer()

				ForEach(groupPassOptions, id: \.self) { option in
					Button(option.title) {
						onGroupPassTapped(option)
					}
					.buttonStyle(TertiaryButtonStyle(size: .large, shouldExpand: true))
				}
			}
			.padding(.horizontal, Constants.UI.Padding.default)
			Spacer()
				.frame(minHeight: Layout.bottomGradientHeight)
		}
		.mask(
			VStack(spacing: .zero) {
				// TODO: monitor scroll offset to gradually introduce gradient?
				LinearGradient(colors: [.clear, .black], startPoint: .top, endPoint: .bottom)
					.frame(height: Layout.topGradientHeight)
				Color.black
				LinearGradient(colors: [.clear, .black], startPoint: .bottom, endPoint: .top)
					.frame(height: Layout.bottomGradientHeight)
			}
		)
	}

	private var footerView: some View {
		ZStack() {
			VStack(spacing: .zero) {
				Text(priceText + (includeMonthSuffix ? Localizable.BuyPassDetail.PerMonth.caption : ""))
					.font(Layout.priceFont)
					.frame(maxWidth: .infinity, alignment: .leading)
					.padding(.top, Constants.UI.Padding.default * 2)
					.padding(.bottom, Constants.UI.Padding.small)
					.accessibilityIdentifier(UiTags.BuyPass().PASS_START_PRICE)
				if let postPriceCaption {
					Text(postPriceCaption)
						.font(Layout.descriptionFont)
						.frame(maxWidth: .infinity, alignment: .leading)
						.padding(.bottom, Layout.captionBottomPadding)
				}
				if !isGroupPass {
					Button(Localizable.BuyPassDetail.Action.text) {
						onBuyPassTapped()
					}
					.buttonStyle(SecondaryButtonStyle())
					.padding(.top, Constants.UI.Padding.default)
					.padding(.bottom, Constants.UI.Padding.default * 2)
					.accessibilityIdentifier(UiTags.BuyPass().PASS_BUY_CTA)
				}
			}
			.padding(.horizontal, Constants.UI.Padding.default)
			allParkIconView
		}
	}
	// MARK: - Construct UI For All Park Icon View
	private var allParkIconView: some View {
		Group {
			if isAllParksPassport {
				VStack {
					HStack {
						Spacer()
						allParkIcon
					}
				}
				.padding(.top, -Layout.allPassIconTop)
				.padding(.trailing, Layout.allPassIconTralling)
			} else {
				EmptyView()
			}
		}
	}
	// MARK: - Construct UI For All Park Icon Image
	private var allParkIcon: some View {
		Image(Asset.Images.BuyPasses.allPark.name)
			.resizable()
			.scaledToFit()
			.frame(size: Layout.allParkSize)
	}
}
extension ProductBenefitUiModel: Identifiable {
	fileprivate var tag: String {
		isIncluded ? UiTags.BuyPass().PASS_BENEFIT_INC : UiTags.BuyPass().PASS_BENEFIT_EXC
	}
}
extension PassDetailsCardView {
	init(
		pass model: PassProductUiModel,
		groupPassOptions: [GroupPassOptionUiModel],
		onBuyPassTapped: @escaping () -> Void,
		onGroupPassTapped: @escaping (GroupPassOptionUiModel) -> Void
	) {
		self.init(
			id: model.id,
			title: model.title,
			priceText: model.priceText,
			includeMonthSuffix: model.includeMonthSuffix,
			isAllParksPassport: model.isAllParksPassport,
			postPriceCaption: model.postPriceCaption,
			passColor: model.passColor,
			benefits: model.benefits,
			isGroupPass: model.isGroupPass(),
			groupPassOptions: groupPassOptions,
			onBuyPassTapped: onBuyPassTapped,
			onGroupPassTapped: onGroupPassTapped
		)
	}
}

struct PassDetailsCardView_Previews: PreviewProvider {
	static var previews: some View {
		PassDetailsCardView(pass: .mock, groupPassOptions: []) { } onGroupPassTapped: { _ in }
	}
}

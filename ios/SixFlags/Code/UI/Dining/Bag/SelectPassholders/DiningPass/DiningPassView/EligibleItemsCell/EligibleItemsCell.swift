//
//  EligibleItemsCell.swift
//  SixFlags
//
//  Created by Krishnarjun Dutta on 27/03/24.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI
// MARK: - 📐Layout
private enum Layout {
	static let borderTopSpace: CGFloat = 10
	static let borderHeight: CGFloat = 1
	static let adjustablePadding: CGFloat = 20
	static let adjustableTop: CGFloat = 20
	static let diningIconWidth: CGFloat = 16
	static let mealTypeCorner: CGFloat = 12
	static let mealTypeHeight: CGFloat = 24
	static let butttonHeight: CGFloat = 36
	static let butttonWidth: CGFloat = 155
	static let butttonCorner: CGFloat = 18
	static let itemTitleFont = Font.custom(TextStyle.FontName.semiBold.rawValue, size: 16)
	static let typeTitleFont = Font.custom(TextStyle.FontName.semiBold.rawValue, size: 14)
	static let dropdownImageFrame = CGSize(width: 13, height: 7)
}
// MARK: - 🎨 View Definition
struct EligibleItemsCell: View {
	// MARK: - 🔄 Variables
	var diningPassItem: DiningPassMealUiModel
	let onTapHeader: () -> Void
// MARK: - 🎨 Body View
	var body: some View {
		VStack(alignment: .leading) {
			VStack(alignment: .leading) {
				HStack {
					titleLabel()
					Spacer()
					priceLabel()
				}
				HStack {
					diningTypeView
					Spacer()
					removecreditButtonView
				}
				.padding(.top, -Layout.adjustableTop)
				borderView
			}
		}
		.padding([.leading, .trailing], Layout.adjustablePadding)
	}
	// MARK: - 🏗️ Construct UI For bag list title lable view
	private func titleLabel() -> some View {
		Text(diningPassItem.name)
			.font(Layout.itemTitleFont)
			.foregroundColor(Asset.Colors.black.color)
	}
	// MARK: - 🏗️ Construct UI For price label
	private func priceLabel() -> some View {
		Text(diningPassItem.priceText)
			.font(Layout.itemTitleFont)
			.foregroundColor(Asset.Colors.black.color)
			.padding(.trailing, Layout.adjustablePadding)
	}
	// MARK: - 🏗️ Construct UI For Dining Icon View
	var diningIconView: some View {
		Image(Asset.Images.Dining.dining.name)
			.resizable()
			.aspectRatio(contentMode: .fit)
			.frame(width: Layout.diningIconWidth, height: Layout.diningIconWidth)
			.foregroundColor(Asset.Colors.Dining.green.color)
	}
	// MARK: - 🏗️ Construct UI For Dining Icon View
	var diningTypeView: some View {
		HStack {
			diningIconView
			Text(diningPassItem.diningPlanLabel)
				.font(Layout.typeTitleFont)
				.foregroundColor(Asset.Colors.Dining.green.color)
		}
		.padding()
		.background(Asset.Colors.Pastel.green.color)
		.frame(height: Layout.mealTypeHeight)
		.cornerRadius(Layout.mealTypeCorner)
	}
	// MARK: - 🏗️ Construct UI For Bottom Border View
	var borderView: some View {
		Rectangle()
			.frame(height: Layout.borderHeight)
			.foregroundColor(Asset.Colors.lightBlack.color)
			.frame(maxWidth: .infinity)
			.padding(.top, Layout.borderTopSpace)
	}
	// MARK: - 🏗️ Construct UI For Bottom Border View
	var removecreditButtonView: some View {
		Button(action: {
			onTapHeader()
		}, label: {
			Text((Localizable.DiningPass.RemoveCredit.cta))
				.font(Layout.itemTitleFont)
		})
		.buttonStyle(PrimaryButtonStyle())
		.accessibilityIdentifier(UiTags.Checkout().PAYMENT_CTA)
		.frame(width: Layout.butttonWidth, height: Layout.butttonHeight)
		.clipped()
		.cornerRadius(Layout.butttonCorner)
		.padding(.top, Layout.mealTypeHeight)
	}
}
// MARK: - 🔍 Preview
struct EligibleItemsCell_Previews: PreviewProvider {
	static var previews: some View {
		let dummyDiningPassMeal = DiningPassMealUiModel(
			indexedLineItemId: "dummy_uuid",
			itemId: "dummy_uuid",
			name: "dummy_uuid",
			priceText: "dummy_uuid",
			hasCreditApplied: false,
			diningPlanLabel: "dummy_uuid",
			enableApplyCTA: false,
			creditItemId: "dummy_creditItemId"
		)
		return EligibleItemsCell(
			diningPassItem: dummyDiningPassMeal,
			onTapHeader: {}
		)
	}
}

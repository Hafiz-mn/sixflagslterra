//
//  DiningPassView.swift
//  SixFlags
//
//  Created by Krishnarjun Dutta on 27/03/24.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI
// MARK: - 📐 Layout
private enum Layout {
	static let headerTopSpacing: CGFloat = 16
	static let leadingSpacing: CGFloat = 20
	static let internalSpacing: CGFloat = 20
	static let listTopSpacing: CGFloat = 20
	static let itemTitleFont = Font.custom(TextStyle.FontName.semiBold.rawValue, size: 16)
}
// MARK: - 🎨 View Definition
struct DiningPassView: View {
	// MARK: - 🌐 Environment Properties
	@Environment(\.dismiss) private var dismiss
	@Environment(\.presentationMode) var presentationMode
	// MARK: - 🔄 Variables
	var eligableItems: [DiningPassMealUiModel]
	let navHeader: String
	let onDismiss: () -> Void
	// MARK: - 🎨 View Body
	var body: some View {
		NavigationView {
			VStack {
				AnimatedNavigationHeader(
					headerColor: .clear,
					compactHeader: navigationBarView,
					content: contentView
				)
				.padding(.top, Layout.headerTopSpacing)
				bottomButtonStack
					.padding([.leading, .trailing], Layout.leadingSpacing)
			}
		}
		.navigationBarHidden(true)
	}
	// MARK: - ⚙️ Setup Navigation View
	private func navigationBarView(hasScrolled: Bool) -> some View {
		NavigationBarView(
			leadingView: {
				NavigationBackButton(isDarkBackground: hasScrolled) {
					dismiss()
				}
			},
			backgroundColor: .clear
		)
	}
	// MARK: - 🎨 Content View
	@ViewBuilder
	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.large) {
			header
			subHeader
			passholderListView
		}
		.padding(.bottom, Layout.internalSpacing)
	}
	// MARK: - 🏗️ Construct UI for the header title just below the navigation bar header
	private var header: some View {
		Text(Localizable.AddOn.DiningPass.title)
			.textStyle(.header4)
			.frame(maxWidth: .infinity, alignment: .leading)
			.padding(.horizontal, Constants.UI.Padding.default)
	}
	// MARK: - 🏗️ Construct UI for the header title just below the navigation bar sub header
	private var subHeader: some View {
		Text(Localizable.DiningPass.EligibleItems.label)
			.font(Layout.itemTitleFont)
			.frame(maxWidth: .infinity, alignment: .leading)
			.padding(.horizontal, Constants.UI.Padding.default)
			.foregroundColor(Asset.Colors.Dining.graniteGray.color)
			.padding([.top, .bottom], Layout.headerTopSpacing)
	}
	// MARK: - 🏗️ Construct UI With Action For Make Changes and Done Buttons
	private var bottomButtonStack: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			Button(Localizable.Checkout.MakeChanges.cta) {
				dismiss()
			}
			.buttonStyle(SecondaryButtonStyle())
			.accessibilityIdentifier(UiTags.Checkout().DINING_PASS_CTA)
			Button(Localizable.Action.done) {
				onDismiss()
			}
			.buttonStyle(PrimaryButtonStyle())
			.accessibilityIdentifier(UiTags.Checkout().PAYMENT_CTA)
		}
	}
	// MARK: - 🏗️ Construct UI For EligableItems ListView
	var passholderListView: some View {
		VStack(spacing: Layout.internalSpacing) {
			ForEach(eligableItems, id: \.itemId) { option in
				EligibleItemsCell(
					diningPassItem: option,
					onTapHeader: {
						withAnimation {
							dismiss()
						}
					}
				)
			}
		}
	}
}
// MARK: - 🔍 Preview
struct DiningPassView_Previews: PreviewProvider {
	static let onDismiss: () -> Void = {
	}
	static var previews: some View {
		DiningPassView(
			eligableItems: [
				buildDiningPassMealUIModel(title: "Cheese Burger", price: 12.59, quantity: 2, uuid: "dfdfdf", diningPlanType: "Meal", enableCTA: true, isSelected: true, creditItemId: "2"),
				buildDiningPassMealUIModel(title: "Cheese Burger", price: 12.59, quantity: 2, uuid: "dfdfdf", diningPlanType: "Meal", enableCTA: true, isSelected: true, creditItemId: "1"),
			],
			navHeader: Localizable.AddOn.DiningPass.title,
			onDismiss: onDismiss
		)
	}
}
// MARK: - 🛠️ Build for bag details model
private func buildDiningPassMealUIModel(title: String, price: Double, quantity: Int, uuid: String, diningPlanType: String, enableCTA: Bool, isSelected: Bool, creditItemId: String) -> DiningPassMealUiModel {
	let mealUiModel = DiningPassMealUiModel(
		indexedLineItemId: uuid,
		itemId: uuid,
		name: title,
		priceText: String(format: "$%.2f", price),
		hasCreditApplied: false,
		diningPlanLabel: diningPlanType,
		enableApplyCTA: enableCTA,
		creditItemId: creditItemId
	)
	return mealUiModel
}
extension DiningPassView {
	// MARK: - 🛠️ Initializers
	init(navHeader: String = "", eligibleItem: [DiningPassMealUiModel] = [], subNavHeader: String = "", onDismiss: @escaping () -> Void) {
		self.navHeader = navHeader
		self.eligableItems = eligibleItem
		self.onDismiss = onDismiss
	}
}

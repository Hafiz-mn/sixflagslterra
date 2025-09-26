//
//  CreditDetailCellView.swift
//  SixFlags
//
//  Created by Krishnarjun Dutta on 29/02/24.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI
// MARK: - 📐Layout
private enum Layout {
	static let cornerRadius: CGFloat = 20
	static let diningIconWidth: CGFloat = 24
	static let radioIconWidth: CGFloat = 32
	static let adjustablePadding: CGFloat = 20
	static let adjustableTralling: CGFloat = 2
	static let adjustableTop: CGFloat = 10
	static let enabledOpacity: CGFloat = 1.0
	static let disabledOpacity: CGFloat = 0.2
	static let coolingTimeFont = Font.custom(TextStyle.FontName.regular.rawValue, size: 12)
}
// MARK: - 🧩 Credit Detail
enum CreditDetail {
	case available
	case cooling
	case redeemed
}
// MARK: - 🎨 View Definition
struct CreditDetailCellView: View {
	// MARK: - 🔄 Variables
	let title: String
	let coolingTime: String
	let isSelected: Bool
	let onTap: () -> Void
	var status: CreditDetail = .available
	var bagDetails: [EligibleItemsUiModel]
	var buttonAction: (EligibleItemsUiModel) -> Void

// MARK: - 📦 Properties
	// MARK: - 🎨 Body View
	var body: some View {
		VStack(alignment: .leading) {
			HStack {
				VStack(alignment: .leading) {
					HStack {
						diningIconView
						Text(title)
							.textStyle(.smallBodySemiBold)
							.foregroundColor(diningIconColor())
						redeemedLabel
					}
					coolingLabel
				}
				Spacer()
				radioButtonView
			}
			.padding()
			.background(backColor())
			.clipShape(setupCorners())
			if isSelected {
				itemListView
					.padding(.top, -Layout.adjustablePadding)
			}
		}
	}
	// MARK: - 🏗️ Construct UI For redeemed Label View
	@ViewBuilder
	var redeemedLabel: some View {
		if status == .redeemed {
			Text(Localizable.Coupons.Redeemed.label)
				.textStyle(.smallBodySemiBold)
				.foregroundColor(Asset.Colors.Dining.brown.color)
		} else {
			EmptyView()
		}
	}
	// MARK: - 🏗️ Construct UI For cooling Label View
	@ViewBuilder
	var coolingLabel: some View {
		if status == .cooling {
			Text(coolingTime)
				.font(Layout.coolingTimeFont)
				.foregroundColor(diningIconColor())
		} else {
			EmptyView()
		}
	}
	// MARK: - 🏗️ Construct UI For Dining Icon View
	var diningIconView: some View {
		Image(Asset.Images.Dining.dining.name)
			.resizable()
			.aspectRatio(contentMode: .fit)
			.frame(width: Layout.diningIconWidth, height: Layout.diningIconWidth)
			.foregroundColor(diningIconColor())
	}
	// MARK: - 🏗️ Construct UI For radio button View
	var radioButtonView: some View {
		Button(action: {
			// Perform your action here
			radioButtonTap()
		}, label: {
			Image(isSelected ? Asset.Images.Dining.selectedRadioButton.name : Asset.Images.Dining.unSelectedRadioButton.name)
				.resizable()
				.aspectRatio(contentMode: .fit)
				.frame(width: Layout.radioIconWidth, height: Layout.radioIconWidth)
				.opacity(radioButtonOpacity())
		})
	}
	// MARK: - 🎨 Check Radio Button On Tap Action
	private func radioButtonTap() {
		switch status {
		case .available:
			self.onTap()
		case .cooling, .redeemed:
			break
		}
	}

	// MARK: - 🎨 setup for dining icon colour
	private func diningIconColor() -> Color {
		switch status {
		case .available, .redeemed:
			return Asset.Colors.Dining.green.color
		case .cooling:
			return Asset.Colors.white.color
		}
	}
	// MARK: - 🎨 setup for background icon colour
	private func backColor() -> Color {
		switch status {
		case .available:
			return Asset.Colors.Pastel.green.color
		case .cooling:
			return Asset.Colors.lightGray.color
		case .redeemed:
			return Asset.Colors.Dining.lightPink.color
		}
	}
	// MARK: - ⚙️ Setup logic for radio button show hide
	private func radioButtonOpacity() -> Double {
		switch status {
		case .available:
			return 1.0
		case .cooling, .redeemed:
			return 0.0
		}
	}
	// MARK: - ⚙️ Setup checks for corners
	private func setupCorners() -> some Shape {
		switch status {
		case .available:
				if isSelected {
					return RoundedCorners(topLeft: Layout.cornerRadius, topRight: Layout.cornerRadius, bottomLeft: 0, bottomRight: 0)
				} else {
					return RoundedCorners(topLeft: Layout.cornerRadius, topRight: Layout.cornerRadius, bottomLeft: Layout.cornerRadius, bottomRight: Layout.cornerRadius)
				}
		case .cooling, .redeemed:
				return RoundedCorners(topLeft: Layout.cornerRadius, topRight: Layout.cornerRadius, bottomLeft: Layout.cornerRadius, bottomRight: Layout.cornerRadius)
		}
	}
	// MARK: - 🎨 List View
	@ViewBuilder
	var itemListView: some View {
		if status == .available {
			ScrollView {
				VStack(alignment: .leading, spacing: Layout.adjustablePadding) {
					ForEach(bagDetails, id: \.id) { option in
						createCell(for: option)
					}
				}
				.padding(.top, Layout.adjustablePadding)
				.padding(.bottom, Layout.adjustablePadding)
			}
			.background(Asset.Colors.Pastel.green.color)
			.padding(.top, -Layout.adjustableTop)
			.clipShape(RoundedCorners(topLeft: 0, topRight: 0, bottomLeft: Layout.cornerRadius, bottomRight: Layout.cornerRadius))
		} else {
			EmptyView()
		}
	}
	// MARK: - ⚙️ Create Bag Details Cell
	private func createCell(for eligibleItem: EligibleItemsUiModel) -> some View {
		VStack(alignment: .leading) {
			Button(action: {
				buttonAction(eligibleItem)
			}, label: {
				HStack {
					titleLabel(forValue: eligibleItem)
					Spacer()
					priceLabel(forValue: eligibleItem)
					checkBoxImage(forValue: eligibleItem)
				}
			})
			.padding([.leading, .trailing], Layout.adjustablePadding)
			.disabled(!eligibleItem.enableCTA)
		}
	}
	// MARK: - 🏗️ Construct UI For bag list title lable view
	private func titleLabel(forValue details: EligibleItemsUiModel) -> some View {
		Text(details.title)
			.textStyle(.smallBodySemiBold)
			.foregroundColor(details.enableCTA ? Asset.Colors.black.color : Asset.Colors.lightGray.color)
	}
	// MARK: - 🏗️ Construct UI For checkbox image
	private func checkBoxImage(forValue detail: EligibleItemsUiModel) -> some View {
		Image(detail.isSelected ? Asset.Images.Dining.selectedCheckBox.name : Asset.Images.Dining.unSelectedCheckBox.name)
			.resizable()
			.aspectRatio(contentMode: .fit)
			.frame(width: Layout.radioIconWidth, height: Layout.radioIconWidth)
			.foregroundColor(.red)
			.padding(.trailing, -Layout.adjustableTralling)
			.opacity(detail.enableCTA ? Layout.enabledOpacity : Layout.disabledOpacity)
	}
	// MARK: - 🏗️ Construct UI For price label
	private func priceLabel(forValue details: EligibleItemsUiModel) -> some View {
		Text(details.price)
			.textStyle(.smallBodySemiBold)
			.foregroundColor(details.enableCTA ? Asset.Colors.black.color : Asset.Colors.lightGray.color)
			.padding(.trailing, Layout.adjustablePadding)
	}
}
// MARK: - 🔍 Preview
struct CreditDetailCellView_Previews: PreviewProvider {
	static var previews: some View {
		CreditDetailCellView(
			title: "Option Title",
			coolingTime: "(20 minutes after the above meal is redeemed)",
			isSelected: false,
			onTap: {},
			bagDetails: [], 
			buttonAction: { _ in }
		)
	}
}

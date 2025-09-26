//
//  BenefitItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let captionFont = Font.custom(TextStyle.FontName.regular.rawValue, size: 12)
	static let textSpacing = CGFloat(5)
	static let padding = EdgeInsets(top: 18, leading: 16, bottom: 18, trailing: 8)
	static let imageSize = CGSize(width: 60, height: 60)
	static let imagePadding = CGFloat(12)
}

struct BenefitItemView: View {
	let title: String
	let caption: String?
	let image: Image?
	let backgroundColor: Color
	let captionTextColor: Color
	let minHeight: CGFloat
	let hasShadow: Bool
	let onItemTap: (() -> Void)?
	let expirationDayWarning: Bool
	let remainingText: String?
	let showUpgradeButton: Bool
	let decorations: [BenefitDecoration]?

	init(
		title: String,
		caption: String? = nil,
		image: Image? = nil,
		backgroundColor: Color = Asset.Colors.white.color,
		captionTextColor: Color = Asset.Colors.black.color,
		minHeight: CGFloat = CGFloat(80),
		hasShadow: Bool = true,
		decorations: [BenefitDecoration]? = nil,
		showUpgradeButton: Bool = false,
		remainingText: String? = nil,
		expirationDayWarning: Bool = false,
		onItemTap: (() -> Void)? = nil
	) {
		self.title = title
		self.caption = caption
		self.image = image
		self.backgroundColor = backgroundColor
		self.captionTextColor = captionTextColor
		self.minHeight = minHeight
		self.hasShadow = hasShadow
		self.decorations = decorations
		self.expirationDayWarning = expirationDayWarning
		self.remainingText = remainingText
		self.onItemTap = onItemTap
		self.showUpgradeButton = showUpgradeButton
	}

	var body: some View {
		Button(
			action: { onItemTap?() },
			label: {
				HStack(alignment: .center, spacing: .zero) {
					if let image {
						image
							.resizable()
							.frame(size: Layout.imageSize)
							.padding(.trailing, Layout.imagePadding)
					}
					VStack(alignment: .leading, spacing: Layout.textSpacing) {
						if decorations?.contains(.redeemed) == true {
							HStack(spacing: Layout.textSpacing) {
								BenefitDecoration.redeemed.image
								Text(BenefitDecoration.redeemed.caption)
									.font(Layout.captionFont)
									.foregroundColor(.green)
							}
						}
						Text(title)
							.textStyle(.bodySemiBold)
						HStack {
							if let remainingText, !remainingText.isEmpty {
								Text(remainingText)
									.font(Layout.captionFont)
								Image(systemName: "circle.fill")
									.resizable()
									.frame(width: 5, height: 5)
							}
							if expirationDayWarning {
								Image(systemName: "info.circle")
							}
							if let caption {
								Text(caption)
									.foregroundColor(expirationDayWarning ? .red : captionTextColor)
									.font(Layout.captionFont)
							}
						}
					}
					.foregroundColor(Asset.Colors.black.color)
					.multilineTextAlignment(.leading)
					.frame(maxWidth: .infinity, alignment: .leading)

					if onItemTap != nil {
						if showUpgradeButton {
							Button(action: {
								onItemTap?()
							}, label: {
								Text(Localizable.PassBenefits.Content.Upgrade.button)
									.textStyle(.buttonSmall)
									.minimumScaleFactor(0.1)
							})
							.buttonStyle(PrimaryButtonStyle(shouldExpand: false))
						} else {
							chevronImage
						}
					}
				}
			}
		)
		.disabled(onItemTap == nil)
		.padding(Layout.padding)
		.frame(minHeight: minHeight)
		.background(backgroundColor)
		.cornerRadius(Constants.UI.cornerRadius)
		.shadow(
			color: hasShadow ? Constants.UI.Shadow.color : .clear,
			radius: Constants.UI.Shadow.radius,
			x: Constants.UI.Shadow.x,
			y: Constants.UI.Shadow.y
		)
	}

	private var chevronImage: some View {
		Image(Asset.Images.Common.chevronRight.name)
			.resizable()
			.frame(size: Constants.UI.buttonIconSize)
			.foregroundColor(Asset.Colors.black.color)
	}
}

struct BenefitItemView_Previews: PreviewProvider {
	static var previews: some View {
		Group {
			BenefitLineItemView(
				title: "Test",
				image: Asset.Images.Passes.Benefits.parking.image
			)

			BenefitItemView(
				title: "Passholder Parking",
				caption: "General parking active"
			)

			BenefitItemView(
				title: "Passholder Parking",
				caption: "Valid thru 2024 season",
				decorations: [.redeemed],
				remainingText: "2 of 28 remaining",
				expirationDayWarning: false
			)
		}
	}
}

struct BenefitDecoration: Equatable {
	let image: Image
	let caption: String
	static let redeemed = BenefitDecoration(
		image: Image(systemName: "checkmark"),
		caption: Localizable.Coupons.Redeemed.label
	)
}

extension BenefitItemView {
	init(coupon: CouponUiModel, minHeight: CGFloat, onItemTap: @escaping () -> Void) {
		self.init(
			title: coupon.name,
			caption: coupon.validityText,
			minHeight: minHeight,
			decorations: coupon.isRedeemed ? [.redeemed] : [],
			remainingText: coupon.remainingText,
			expirationDayWarning: coupon.expirationDayWarning,
			onItemTap: onItemTap
		)
	}
}

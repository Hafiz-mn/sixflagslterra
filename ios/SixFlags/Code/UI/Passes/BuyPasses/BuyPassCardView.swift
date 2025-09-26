//
//  BuyPassCardView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/29/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI
private enum Layout {
	static let cardImageHeight = CGFloat(240)
	static let passTitleFont = Font.custom(TextStyle.FontName.bold.rawValue, size: 16)
	static let allParkTitleFont = Font.custom(TextStyle.FontName.semiBold.rawValue, size: 14)
	static let benifitsFont = Font.custom(TextStyle.FontName.bold.rawValue, size: 18)
	static let passLeading = 28.0
	static let passTileTop = 50.0
	static let allPassIconTop = 90.0
	static let allPassIconTralling = 20.0
	static let bottomViewCorner = 20.0
	static let opacityFirstLayer = 0.8
	static let opacitySeconedLayer = 0.6
	static let shadowRadius = 1.0
	static let allParkTitleViewTop = 18.0
	static let allParkTitleViewPading = 30.0
	static let bottomViewPadding = 22.0
	static let bottomViewBottom = 12.0
	static let rightArrowLeading = 10.0
	static let sfLogoSize = CGSize(width: 200.0, height: 100.0)
	static let allParkSize = CGSize(width: 60.0, height: 60.0)
}
enum PassYear {
	case year2024
	case year2025
}
struct TopCutShape: Shape {
	var cornerRadius: CGFloat

	func path(in rect: CGRect) -> Path {
		var path = Path()
		path.addRect(rect)
		path.addRoundedRect(in: CGRect(x: 0, y: 0, width: rect.width, height: rect.height), cornerSize: CGSize(width: cornerRadius, height: cornerRadius))
		return path
	}
}

struct BuyPassCardView: View {
	static let cardHeight = Layout.cardImageHeight
	static var onApperHeight = 333.0

	let passID: PassID
	let parkID: Int32
	let title: String
	let passCaptionTexts: [PassCaptionText]
	let passDescription: String
	let prePriceCaption: String?
	let priceText: String
	let includeMonthSuffix: Bool
	let postPriceCaption: String?
	let passColor: PassColorUiModel
	let isGroupPass: Bool
	let isAllParksPassport: Bool
	let footerTexts: String?
	let onCTATapped: (PassID) -> Void
	let onBuyNowTapped: (PassID) -> Void
	let passYear: PassYear
	var body: some View {
		newPassViewSetup
	}
	// MARK: - Construct UI For Setup New Pass
	private var newPassViewSetup: some View {
			ZStack {
				VStack(spacing: .zero) {
					ZStack {
						passBackGroundImage
						passBackgroundViewSetup
						allParkIconView
					}
					newPassBottomView
				}
			}
		.frame(maxWidth: .infinity, alignment: .center) // Ensures centering
		.background(Asset.Colors.tertiaryLight.color)
		.cornerRadius(Layout.bottomViewCorner)
	}
	// MARK: - Construct UI For New Pass Background Setup
	private var passBackgroundViewSetup: some View {
		VStack(spacing: .zero) {
			sfLogoIcon
			passTitleView
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.padding(.leading, Layout.passLeading)
	}
	// MARK: - Construct UI For New Pass Background Image
	private var sfLogoIcon: some View {
		HStack {
			Image(Asset.Images.BuyPasses.newSfLogo.name)
				.resizable()
				.scaledToFit()
				.frame(size: Layout.sfLogoSize)
			Spacer()
		}
	}
	// MARK: - Construct UI For New Pass Title View which include Pass Name
	private var passTitleView: some View {
		HStack {
			Text(title)
				.font(Layout.passTitleFont)
				.accessibilityIdentifier(UiTags.BuyPass().PASS_NAME)
				.foregroundColor(.white)
				.textCase(.uppercase)
				.shadow(color: Asset.Colors.lightBlack.color.opacity(Layout.opacityFirstLayer), radius: Layout.shadowRadius, x: 2, y: 2)
				.shadow(color: Asset.Colors.black.color.opacity(Layout.opacitySeconedLayer), radius: Layout.shadowRadius, x: 4, y: 4)
				.multilineTextAlignment(.leading)
				.frame(maxWidth: .infinity, alignment: .leading)
		}
		.padding(.top, Layout.passTileTop)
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
	// MARK: - Construct UI For Bottom view With Contain Tile and Benifits and Buy now Button
	private var newPassBottomView: some View {
		VStack(spacing: .zero) {
			allParkTitleView
			buttonView
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.background(Asset.Colors.tertiaryLight.color)
		.cornerRadius(Layout.bottomViewCorner)
	}
	// MARK: - Construct UI For New Pass Title View which include Pass Name
	private var allParkTitleView: some View {
		Group {
			if footerTexts != nil {
				footerTitleView(text: footerTexts ?? "")
			} else {
				footerTitleView(text: "")
			}
		}
	}
	// MARK: - Construct UI For Button View
	func footerTitleView(text: String) -> some View {
		HStack {
			Spacer()
			Text(text)
				.font(Layout.allParkTitleFont)
				.accessibilityIdentifier(UiTags.BuyPass().PASS_NAME)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.padding([.leading, .trailing], Layout.allParkTitleViewPading)
				.multilineTextAlignment(.center)
			Spacer()
		}
		.padding(.top, Layout.allParkTitleViewTop)
		.frame(maxWidth: .infinity)
	}
	// MARK: - Construct UI For Button View
	var buttonView: some View {
		HStack {
			benefitsButtonView
			Spacer()
			buyNowButtonView
		}
		.padding([.leading, .trailing], Layout.bottomViewPadding)
		.padding(.top, Layout.bottomViewPadding)
		.padding(.bottom, Layout.bottomViewBottom)
	}
	// MARK: - Construct UI For Benefits Button View
	var benefitsButtonView: some View {
		Button(action: {
			onCTATapped(passID)
		}, label: {
			HStack {
				Text(Localizable.BuyPass.PassCard.actionText)
					.font(Layout.benifitsFont)
					.foregroundColor(Asset.Colors.navyBlue.color)
				Image(Asset.Images.Common.chevronRight.name)
					.foregroundColor(Asset.Colors.navyBlue.color)
					.padding(.leading, -Layout.rightArrowLeading)
			}
			.padding()
		})
	}
	// MARK: - Construct UI For Buy Now Button View
	var buyNowButtonView: some View {
		Button(Localizable.Home.BlackFridayPass.cta) {
			onBuyNowTapped(passID)
		}
		.buttonStyle(PrimaryButtonStyle(isLoading: false))
	}
	// MARK: - Construct UI For New Pass Background Image
	private var passBackGroundImage: some View {
		Group {
			switch passYear {
			case .year2025:
				if self.parkID == Constants.larondeParkID {
					setupOldPass
				} else {
					setupNewPass
				}
			case .year2024:
				setupOldPass
			}
		}
	}
	// MARK: - Construct UI For New Pass Background Image
	private var setupOldPass: some View {
		VStack(spacing: .zero) {
		}
		.foregroundColor(Asset.Colors.white.color)
		.frame(maxWidth: .infinity, alignment: .leading)
		.padding(Constants.UI.Padding.default)
		.frame(height: Layout.cardImageHeight - Layout.allParkTitleViewPading)
		.backgroundGradient(.passesGradient(height: Layout.cardImageHeight - Layout.allParkTitleViewPading, passColor: passColor))
		.roundedCorners()
	}
	private var setupNewPass: some View {
		Image(BuyPassCardView.passImage(for: passColor))
		.resizable()
		.scaledToFit()
		.cornerRadius(Layout.bottomViewCorner)
	}
	// MARK: - This function checks the pass type; if it is in the new card category, it returns the new pass background image.
	static func passImage(for image: PassColorUiModel) -> String {
		switch image {
		case .gold:
			return Asset.Images.BuyPasses.gold.name
		case .silver:
			return Asset.Images.BuyPasses.silver.name
		case .prestige:
			return Asset.Images.BuyPasses.prestige.name
		case .legacy:
			return Asset.Images.BuyPasses.legacy.name
		default:
			return ""
		}
	}
}

extension BuyPassCardView {
	init(
		_ model: PassProductUiModel,
		onCTATapped: @escaping (PassID) -> Void,
		onBuyNowTapped: @escaping (PassID) -> Void
	) {
		// Calculate passYear before calling the main initializer
		let passYear = BuyPassCardView.checkForYear(for: model.passColor)
		self.init(
			passID: model.id,
			parkID: model.parkId,
			title: model.title,
			passCaptionTexts: model.priceCaptionTexts,
			passDescription: model.description_,
			prePriceCaption: model.prePriceCaption,
			priceText: model.priceText,
			includeMonthSuffix: model.includeMonthSuffix,
			postPriceCaption: model.postPriceCaption,
			passColor: model.passColor,
			isGroupPass: model.isGroupPass(),
			isAllParksPassport: model.isAllParksPassport,
			footerTexts: model.footerText,
			onCTATapped: onCTATapped,
			onBuyNowTapped: onBuyNowTapped,
			passYear: passYear
		)
	}
	// The function you want to call before body
	static func checkForYear(for pass: PassColorUiModel) -> PassYear {
		switch pass {
		case .gold, .legacy, .prestige, .silver:
			return .year2025
		default:
			return .year2024
		}
	}
}

struct BuyPassCardView_Previews: PreviewProvider {
	static var previews: some View {
		let xOffset = CGFloat(9)
		return BuyPassCardView(
			.mock,
			onCTATapped: { _ in },
			onBuyNowTapped: { _ in }
		)
		.frame(width: UIScreen.main.bounds.width - xOffset)
	}
}
extension PassCaptionText: Identifiable {
	fileprivate var font: Font {
		switch style {
		case .bold:
			return Font.custom(TextStyle.FontName.bold.rawValue, size: 12)
		case .normal:
			return Font.custom(TextStyle.FontName.regular.rawValue, size: 12)
		default:
			return Font.custom(TextStyle.FontName.regular.rawValue, size: 12)
		}
	}

	fileprivate var tag: String {
		switch style {
		case .bold:
			return UiTags.BuyPass().PASS_START_PRICE
		default:
			return ""
		}
	}
}

//
//  PassItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/8/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import PassKit
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let padding = EdgeInsets(top: 20, leading: 20, bottom: 24, trailing: 20)
	static let passNameHeight = CGFloat(63)
	static let textSpacing = CGFloat(4)
	static let qrCodeSize = CGSize(width: 200, height: 200)
	static let infoButtonSize = CGSize(width: 32, height: 32)
	static let textOpacity = CGFloat(0.7)
	static let mediaNumberFont = Font.custom(TextStyle.FontName.regular.rawValue, size: 16)
	static let barcodeNumberFont = Font.custom(TextStyle.FontName.regular.rawValue, size: 14)
	static let appleWalletButtonHeight = CGFloat(60)
	static let appleWalletCornerRadius = CGFloat(16)
	static let speedyButtonTrailing = CGFloat(20)
	static let speedyButtonDimension = CGFloat(77)
	static let speedyButtonOffset = CGFloat(-15)
	static let passHeaderHeight = CGFloat(220)
	static let footerHeight = CGFloat(70)
	static let speedyTabHeight = CGFloat(80)

	enum Gaming {
		static let codeSizeSmall = CGSize(width: 180, height: 180)
		static let codeSizeLarge = CGSize(width: 280, height: 280)
		static let presentedByPadding = CGFloat(5)
		static let cocaColaSizeSmall = CGSize(width: 73, height: 24)
		static let cocaColaSizeLarge = CGSize(width: 92, height: 30)
	}
}

struct PassItemView: View {
	@Environment(\.safeAreaInsets) private var safeAreaInsets

	private let pass: PassModel
	private let buttonAction: ((String) -> Void)?
	private let addToWalletAction: (() -> Void)?
	private let speedyPassEditAction: (() -> Void)?
	private let hasAccessSpeedyLogo: Bool?
	private let deleteAction: ((FolioID) -> Void)?
	@State private var passImage: Image?
	private let style: PassItemViewStyle

	enum PassItemViewStyle {
		case legacy
		case latest
	}

	/// If a `buttonAction` is passed, it is presumed that a "Benefits" button in the footer will be displayed.
	/// Otherwise `PassItemView` is considered a Header and no such button will show
	init(
		pass: PassModel,
		buttonAction: ((String) -> Void)?,
		addToWalletAction: (() -> Void)? = nil,
		speedyPassEditAction: (() -> Void)? = nil,
		deleteAction: ((FolioID) -> Void)? = nil,
		hasAccessSpeedyLogo: Bool? = nil,
		style: PassItemViewStyle = .latest
	) {
		self.pass = pass
		self.style = pass.passColor == .red ? .legacy : style
		self.buttonAction = buttonAction
		self.addToWalletAction = addToWalletAction
		self.speedyPassEditAction = speedyPassEditAction
		self.hasAccessSpeedyLogo = hasAccessSpeedyLogo
		self.deleteAction = deleteAction
	}

	var isHeader: Bool {
		buttonAction == nil
	}

	private var shouldShowSpeedyPassEdit: Bool {
		pass.hasSpeedyPassWithSeason && speedyPassEditAction != nil
	}

	private var shouldShowEditLicensePlateButton: Bool {
		(pass.hasSpeedyPassWithDay || (pass.passType == PassType.day.name && pass.hasSpeedyAssociated)) && speedyPassEditAction != nil
	}

	var body: some View {
		switch style {
		case .legacy:
			contentLegacy
		case .latest:
			content
		}
	}

	var contentLegacy: some View {
		VStack {
			VStack(spacing: Constants.UI.Padding.extraLarge) {
				headerView

				if pass.isGamingHouse {
					gamingHouseCode
				} else {
					barCode
					passNumber
				}
				if isHeader {
					appleWalletButton
						.padding(.top, Constants.UI.Padding.small)
				}
				Spacer()
				if let buttonAction {
					footerView(buttonAction: buttonAction)
				}
			}
			.padding(.top, isHeader ? Constants.UI.NavigationBar.height + safeAreaInsets.top : .zero)
			.padding(Layout.padding)
			.background(backgroundGradient())

			if !isHeader {
				speedyButton
				appleWalletButton
			}
		}
	}

	var content: some View {
		VStack(spacing: .zero) {
			passHeaderView  // new header
			VStack(spacing: Constants.UI.Padding.large) {
				if pass.isGamingHouse {
					gamingHouseCode
				} else {
					VStack(spacing: Constants.UI.Padding.small) {
						PassOwner2025View(pass: pass)
						barCodeLatest
						passNumber
					}
				}
				if isHeader {
					appleWalletButton
						.padding(.top, Constants.UI.Padding.small)
					Spacer()
				}
				VStack {
					if let buttonAction {
						footerView(buttonAction: buttonAction)
					}
				}
				.frame(height: Layout.footerHeight)
			}
			.padding(.top, isHeader ? Constants.UI.NavigationBar.height + safeAreaInsets.top : .zero)
			.padding(Layout.padding)
			.background(backgroundGradientLatest())
			.compositingGroup()
			.shadow()

			if !isHeader {
				speedyButton
				appleWalletButton
			}
		}
	}

	private var headerView: some View {
		ZStack(alignment: .top) {
			HStack(spacing: .zero) {
				PassOwnerView(pass: pass)
				if pass.passType == PassType.day.name {
					DeleteActionButton(pass: pass, deleteAction: deleteAction)
				}
			}

			if pass.showUpdatedPill {
				updatedPillTagView
			}
		}
	}

	private var updatedPillTagView: some View {
		TagView(
			text: Localizable.MyPasses.Pill.updated,
			foregroundColor: Asset.Colors.black.color,
			backgroundColor: Asset.Colors.yellow.color
		)
		.frame(maxWidth: .infinity, alignment: .trailing)
	}

	@ViewBuilder
	private func backgroundGradient(showBottomTab: Bool = false) -> some View {
		if !isHeader {
			PassItemShape(
				passColor: pass.passColor,
				showBottomTab: showBottomTab || shouldShowSpeedyPassEdit,
				style: .legacy
			)
		}
	}

	@ViewBuilder
	private func backgroundGradientLatest(showBottomTab: Bool = false) -> some View {
		if !isHeader {
			PassItemShape(
				passColor: pass.passColor,
				showBottomTab: showBottomTab || shouldShowSpeedyPassEdit,
				style: .latest
			)
		}
	}

	private var qrCode: some View {
		ZStack {
			passImage?
				.interpolation(.none)
				.resizable()
		}
		.padding(Constants.UI.Padding.large)
		.frame(size: Layout.qrCodeSize)
		.background(Asset.Colors.white.color)
		.cornerRadius(Constants.UI.cornerRadius)
		.onAppear {
			if let mediaNumber = pass.mediaNumber {
				passImage = passImage(from: mediaNumber, isQRCode: true)
			}
		}
	}

	private var barCode: some View {
		VStack(alignment: .center, spacing: -Constants.UI.Padding.large) {
			passImage?
				.interpolation(.none)
				.resizable()

			Text(pass.mediaNumber ?? "")
				.font(Layout.barcodeNumberFont)
				.tracking(3)
				.padding(.bottom, Constants.UI.Padding.large)
		}
		.padding(.vertical, Constants.UI.Padding.large)
		.frame(height: Layout.qrCodeSize.height, alignment: .center)
		.background(Asset.Colors.white.color)
		.cornerRadius(Constants.UI.cornerRadius)
		.onAppear {
			if let mediaNumber = pass.mediaNumber {
				passImage = passImage(from: mediaNumber, isQRCode: false)
			}
		}
	}

	private var gamingHouseCode: some View {
		VStack(spacing: .zero) {
			Asset.Images.Passes.gamingHousePass.image
				.resizable()
				.frame(size: isHeader ? Layout.Gaming.codeSizeLarge : Layout.Gaming.codeSizeSmall)
				.padding(.bottom, Constants.UI.Padding.default)

			Text(Localizable.MyPasses.TicketContent.presentedBy)
				.textStyle(.smallBodySemiBold)
				.padding(.bottom, Layout.Gaming.presentedByPadding)
				.accessibilityIdentifier(UiTags.Gaming().SPONSOR_NAME)

			Asset.Images.Gaming.cocaCola.image
				.resizable()
				.frame(size: isHeader ? Layout.Gaming.cocaColaSizeLarge : Layout.Gaming.cocaColaSizeSmall)
				.accessibilityIdentifier(UiTags.Gaming().SPONSOR_LOGO)
		}
		.frame(maxWidth: .infinity, alignment: .center)
		.foregroundColor(Asset.Colors.white.color)
	}

	private var passNumber: some View {
		HStack {
			Text(pass.mediaNumber ?? "")
				.font(Layout.mediaNumberFont)
				.foregroundColor((style == .latest && !shouldShowEditLicensePlateButton) ? Asset.Colors.black.color : Asset.Colors.white.color)

			Button(
				action: {
					UIPasteboard.general.string = pass.mediaNumber
				},
				label: {
					Image(systemName: "doc.on.doc")
						.resizable()
						.frame(size: Constants.UI.buttonIconSize)
						.foregroundColor((style == .latest && !shouldShowEditLicensePlateButton) ? Asset.Colors.black.color : Asset.Colors.white.color)
				}
			)
		}
	}

	private func footerView(buttonAction: @escaping (FolioID) -> Void) -> some View {
		HStack(alignment: .center, spacing: Constants.UI.Padding.small) {
			if pass.hasBenefitsToShow || pass.passType == PassType.membership.name || pass.passType == PassType.season.name || pass.isGamingHouse {
				benefitsValidRowView
				showBenefitsButton
			} else if shouldShowEditLicensePlateButton {
				editLicensePlateButton
			} else {
				EmptyView()
			}
		}
		.padding(.top, Constants.UI.Padding.small)
	}

	private var showBenefitsButton: some View {
		Button(pass.isGamingHouse ? Localizable.MyPasses.TicketContent.action : Localizable.MyPasses.PassContent.action) {
			if let buttonAction {
				buttonAction(pass.id)
			}
		}
		.buttonStyle(
			PrimaryButtonStyle(
				backgroundColor: Asset.Colors.Pastel.blue.color,
				foregroundColor: Asset.Colors.navyBlue.color,
				shouldExpand: false
			)
		)
		.accessibilityIdentifier(UiTags.Gaming().DETAILS_CTA)
		.padding(.bottom, Constants.UI.Padding.small)
	}

	private var infoIconView: some View {
		Image(Asset.Images.Common.info.name)
			.resizable()
			.frame(size: Layout.infoButtonSize)
	}

	private var benefitsValidRowView: some View {
		let validUntilText = Localizable.MyPasses.PassContent.validUntil(pass.expiryDate ?? "")
		let timeStationText = Localizable.MyPasses.TicketContent.details(pass.time ?? "", pass.station ?? "")

		return Text(pass.isGamingHouse ? timeStationText : validUntilText)
			.textStyle(.smallBodySemiBold)
			.foregroundColor(style == .latest ? Asset.Colors.black.color : Asset.Colors.white.color)
			.opacity(pass.isGamingHouse ? 1 : Layout.textOpacity)
			.frame(maxWidth: .infinity, alignment: .leading)
			.accessibilityIdentifier(pass.isGamingHouse ? UiTags.Gaming().TIME_SLOT : "")
	}

	@ViewBuilder
	var speedyButton: some View {
		if shouldShowSpeedyPassEdit {
			ZStack(alignment: .top) {
				Button {
					speedyPassEditAction?()
				} label: {
					speedyButtonText
				}

				speedyLogoView
			}
			.foregroundColor(Asset.Colors.white.color)
			.padding(.bottom, Constants.UI.Padding.small)
			.padding(.leading, Constants.UI.Padding.small)
		} else {
			VStack {
				Rectangle()
					.foregroundColor(.clear)
					.frame(height: Layout.speedyTabHeight)
			}
		}
	}

	@ViewBuilder
	private var speedyLogoView: some View {
		HStack {
			Spacer()
			if hasAccessSpeedyLogo ?? false {
				Asset.Images.Passes.Benefits.speedy.image
					.resizable()
					.frame(width: Layout.speedyButtonDimension, height: Layout.speedyButtonDimension)
					.padding(.trailing, Layout.speedyButtonTrailing)
			} else {
				EmptyView()
			}
		}
		.offset(y: -15)
	}

	@ViewBuilder
	private var speedyButtonText: some View {
		VStack(alignment: .leading) {
			HStack {
				Text(Localizable.AddOn.SpeedyPass.header)
					.textStyle(.buttonLarge)
				Spacer()
			}
			HStack {
				Text(Localizable.AddOn.SpeedyPass.Edit.cta)
					.underline()
					.textStyle(.buttonLarge)
				Asset.Images.Common.chevronRight.image
				Spacer()
			}
		}
	}

	@ViewBuilder
	private var appleWalletButton: some View {
		if let addToWalletAction {
			Button(
				action: addToWalletAction,
				label: {
					WrappedView {
						PKAddPassButton(addPassButtonStyle: .black)
					}
				}
			)
			.disabled(pass.isGamingHouse)
			.opacity(pass.isGamingHouse ? 0.5 : 1)
			.frame(height: Layout.appleWalletButtonHeight)
			.cornerRadius(Layout.appleWalletCornerRadius)
			.padding(.top, Constants.UI.Padding.small)
		}
	}

	private func passImage(from mediaNumber: String, isQRCode: Bool) -> Image? {
		let data = mediaNumber.data(using: String.Encoding.ascii)
		if let filter = CIFilter(name: isQRCode ? "CIQRCodeGenerator" : "CICode128BarcodeGenerator") {
			filter.setValue(data, forKey: "inputMessage")
			if
				let output = filter.outputImage,
				let cgImage = CIContext().createCGImage(output, from: output.extent)
			{
				let uiImage = UIImage(cgImage: cgImage)
				return Image(uiImage: uiImage)
			}
		}
		return nil
	}
}

extension PassItemView {
	private struct PassOwnerView: View {
		let pass: PassModel

		var body: some View {
			VStack(alignment: .leading, spacing: .zero) {
				Text(pass.ownerName)
					.textStyle(.header6)
					.padding(.bottom, Layout.textSpacing)
					.accessibilityIdentifier(UiTags.Gaming().PASS_OWNER)

				Text(pass.passName)
					.textStyle(.header4)
					.lineLimit(2)
					.accessibilityIdentifier(UiTags.Gaming().PASS_TITLE)
					.frame(height: Layout.passNameHeight, alignment: .top)
			}
			.foregroundColor(Asset.Colors.white.color)
			.frame(maxWidth: .infinity, alignment: .leading)
		}
	}

	private struct DeleteActionButton: View {
		let pass: PassModel
		let deleteAction: ((String) -> Void)?

		var body: some View {
			if let deleteAction {
				Button {
					deleteAction(pass.folioID ?? "")
				} label: {
					Image(systemName: "trash")
						.padding()
						.foregroundColor(.black)
						.background(Asset.Colors.white.color)
				}
				.cornerRadius()
			}
		}
	}
}

extension PassItemView {
	init(
		passModelAction pass: CarouselItem.ModelAction<PassModel>,
		addToWalletAction: (() -> Void)?,
		speedyPassEditAction: (() -> Void)?,
		deleteAction: ((FolioID) -> Void)?,
		hasAccessSpeedyLogo: Bool?
	) {
		self.init(
			pass: pass.model,
			buttonAction: pass.detailsAction,
			addToWalletAction: addToWalletAction,
			speedyPassEditAction: speedyPassEditAction,
			deleteAction: deleteAction,
			hasAccessSpeedyLogo: hasAccessSpeedyLogo
		)
	}
}

struct PassItemView_Previews: PreviewProvider {
	static var previews: some View {
		PassItemView(
			pass: .mock,
			buttonAction: { _ in },
			speedyPassEditAction: {}
		)
		.frame(height: 513)
		.padding(.horizontal, Constants.UI.Padding.default)
	}
}

extension PassUiModel_: Identifiable {
	public var id: String {
		folioId
	}
}

extension PassItemView {
	struct PassOwner2025View: View {
	let pass: PassModel

	var body: some View {
		VStack(alignment: .leading, spacing: .zero) {
			Text(pass.ownerName.isEmpty ? " " : pass.ownerName)
				.textStyle(.header5)
				.accessibilityIdentifier(UiTags.Gaming().PASS_OWNER)
		}
		.foregroundColor(Asset.Colors.black.color)
		.frame(maxWidth: .infinity, alignment: .center)
		}
	}
}

extension PassItemView {
	private var passHeaderView: some View {
		GeometryReader { geometry in
			ZStack {
				Image(pass.passColor.headerImage)
					.resizable()
					.aspectRatio(contentMode: .fill)
					.frame(width: geometry.size.width, height: Layout.passHeaderHeight)
					.clipped()
					.overlay {
						VStack {
							Image(Asset.Images.BuyPasses.newSfLogo.name)
							Text(pass.passName)
								.textStyle(.header4)
								.foregroundColor(Asset.Colors.white.color)
								.shadow(color: Color.black, radius: 0, x: 1.5, y: 1.5)
						}
					}
					.cornerRadius(radius: Constants.UI.cornerRadius, corners: [.topLeft, .topRight])

				if pass.passType == PassType.day.name {
					deleteButton
				}
			}
		}
		.frame(height: Layout.passHeaderHeight)
	}
}

extension PassItemView {
	private var barCodeLatest: some View {
		VStack(alignment: .center, spacing: -Constants.UI.Padding.large) {
			passImage?
				.interpolation(.none)
				.resizable()
		}
		.frame(height: Layout.qrCodeSize.height, alignment: .center)
		.background(Asset.Colors.white.color)
		.cornerRadius(Constants.UI.cornerRadius)
		.onAppear {
			if let mediaNumber = pass.mediaNumber {
				passImage = passImage(from: mediaNumber, isQRCode: false)
			}
		}
	}
}

extension PassItemView {
	private var deleteButton: some View {
		VStack {
			HStack {
				Spacer()
				DeleteActionButton(pass: pass, deleteAction: deleteAction)
			}
			Spacer()
		}
		.padding(Constants.UI.Padding.default)
	}
}

extension PassItemView {
	private var editLicensePlateButton: some View {
		VStack {
			Button(Localizable.AddOn.SpeedyPass.Edit.cta) {
				if let speedyPassEditAction {
					speedyPassEditAction()
				}
			}
			.buttonStyle(
				PrimaryButtonStyle(
					backgroundColor: Asset.Colors.white.color,
					foregroundColor: Asset.Colors.navyBlue.color,
					shouldExpand: true
				)
			)
			.padding(.bottom, Constants.UI.Padding.small)
		}
	}
}

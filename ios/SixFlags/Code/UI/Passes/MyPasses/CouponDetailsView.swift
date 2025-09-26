//
//  CouponDetailsView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/15/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let barcodeNumberFont = Font.custom(TextStyle.FontName.regular.rawValue, size: 14)
	static let barcodeHeight: CGFloat = 340
	static let barcodeWidth: CGFloat = 300
	static let scrollThreshold: CGFloat = -175
}

struct CouponDetailsView: View {
	@Environment(\.dismiss) private var dismiss

	private let couponType: CouponTypeUiModel
	private let mediaNumber: String
	private let excludeBarcode: Bool
	private let isRedeemed: Bool
	private let viewModel: CouponDetailsViewModel
	@ObservedObject private var state: StateObserver<CouponDetailState, CouponDetailAction>
	private let _scrollToBottom: PassthroughSubject<Void, Never> = .init()
	let scrollToBottom: AnyPublisher<Void, Never>
	@State var scrollPosition: CGFloat = 0.0

	init(_ coupon: CouponUiModel, type: CouponTypeUiModel?, mediaNumber: String, excludeBarcode: Bool) {
		let type = type ?? .other
		viewModel = ViewModelProvider.shared.getCouponDetailViweModel(couponCode: coupon.code, couponType: type, mediaNumber: mediaNumber)
		state = StateObserver(self.viewModel)
		couponType = type
		isRedeemed = coupon.isRedeemed
		self.mediaNumber = mediaNumber
		self.excludeBarcode = excludeBarcode
		scrollToBottom = _scrollToBottom.eraseToAnyPublisher()
	}

	var body: some View {
		ZStack {
			HeroViewNavigationHeader(
				scrollToBottomPublisher: scrollToBottom,
				bindingScrollPosition: $scrollPosition,
				heroView: heroView,
				showSpinningLoader: state.value.inProgress,
				compactHeader: navigationBarView,
				content: contentView,
				errorView: errorView()
			)
			if !excludeBarcode && !isRedeemed && !state.value.inProgress {
				VStack {
					Spacer()
					redeeemButton
				}
			}
		}
	}

	private func heroView() -> some View {
		couponType.heroImage?
			.resizable()
			.aspectRatio(contentMode: .fill)
			.accessibilityIdentifier(UiTags.Coupons().COUPON_IMAGE)
	}

	private func navigationBarView(scrolled: Bool) -> some View {
		NavigationBarView(
			leadingView: {
				NavigationBackButton(isDarkBackground: scrolled) {
					dismiss()
				}
			},
			backgroundColor: .clear
		)
	}

	@ViewBuilder
	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		if !state.value.inProgress {
			VStack(alignment: .leading, spacing: Constants.UI.Padding.large) {
				pillTextView

				Text(state.value.headerText)
					.textStyle(.header4)
					.accessibilityIdentifier(UiTags.Coupons().COUPON_TITLE)
				Text(state.value.captionText)
					.textStyle(.smallBody)
					.foregroundColor(Asset.Colors.tertiary.color)
					.accessibilityIdentifier(UiTags.Coupons().COUPON_SUBTITLE)
				Text(state.value.titleText)
					.textStyle(.bodySemiBold)
					.accessibilityIdentifier(UiTags.Coupons().COUPON_CODE)
				HTMLTextView(html: state.value.bodyText)
					.accessibilityIdentifier(UiTags.Coupons().COUPON_DETAILS)
				if !excludeBarcode && !isRedeemed {
					infoHeaderWithPass
				}
				Spacer()
			}
			.frame(maxWidth: .infinity, alignment: .leading)
			.padding([.top, .trailing, .leading], Constants.UI.Padding.small)
		}
	}

	private var pillTextView: some View {
		TagView(
			text: state.value.pillText,
			image: couponType.smallIcon,
			foregroundColor: couponType.foregroundColor,
			backgroundColor: couponType.backgroundColor
		)
		.accessibilityIdentifier(UiTags.Coupons().COUPON_CATEGORY)
	}

	private func errorView() -> FullScreenErrorView? {
		// TODO: add FullScreenErrorView with retry action
		return nil
	}

	var infoHeaderWithPass: some View {
		ZStack {
			Rectangle()
				.fill(Color.green.opacity(0.3))
			VStack(alignment: .leading, spacing: 5) {
				Image(systemName: "info.circle")
					Text(Localizable.Coupons.Explanation.Banner.header)
						.textStyle(.bodySemiBold)
						.foregroundColor(Asset.Colors.navyBlue.color)
					Text(Localizable.Coupons.Explanation.Banner.content)
						.textStyle(.smallBody)
						.lineLimit(2)
						.multilineTextAlignment(.leading)
						.foregroundColor(.secondary)
						.padding(.bottom, Constants.UI.Padding.small)
				if let image = passImage(from: mediaNumber, isQRCode: false) {
					VStack {
						image
							.interpolation(.none)
							.resizable()
							.frame(maxWidth: .infinity)
							.padding(.top, Constants.UI.Padding.extraLarge)
						Text(mediaNumber)
							.font(Layout.barcodeNumberFont)
							.tracking(3)
							.padding(.bottom, Constants.UI.Padding.default)
					}
					.background(Asset.Colors.white.color)
					.cornerRadius(Constants.UI.cornerRadius)
				}
			}
			.padding(Constants.UI.Padding.default)
			.frame(maxWidth: .infinity)
		}
		.frame(height: Layout.barcodeHeight)
		.cornerRadius(Constants.UI.cornerRadius)
	}

	private func passImage(from mediaNumber: String, isQRCode: Bool) -> Image? {
		let data = mediaNumber.data(using: .ascii)
		if let filter = CIFilter(name: isQRCode ? "CIQRCodeGenerator" : "CICode128BarcodeGenerator") {
			filter.setValue(data, forKey: "inputMessage")

			guard let output = filter.outputImage else {
				return nil
			}

			// scale image
			let scale = UIScreen.main.scale
			let transform = CGAffineTransform(scaleX: scale, y: scale)
			let scaledImage = output.transformed(by: transform)
			let cropRect = scaledImage.extent.insetBy(dx: 0, dy: scaledImage.extent.size.height * 0.2)
			let croppedImage = scaledImage.cropped(to: cropRect)
			if let cgImage = CIContext().createCGImage(croppedImage, from: croppedImage.extent) {
				let uiImage = UIImage(cgImage: cgImage)
				return Image(uiImage: uiImage)
			}
		}
		return nil
	}

	private var redeeemButton: some View {
		Button {
			_scrollToBottom.send()
		} label: {
			Text(Localizable.Coupons.Redeem.label)
				.textStyle(.bodySemiBold)
				.padding(EdgeInsets(top: Constants.UI.Padding.small, leading: Constants.UI.Padding.small, bottom: Constants.UI.Padding.small, trailing: Constants.UI.Padding.small))
				.foregroundColor(Asset.Colors.white.color)
				.background(Asset.Colors.navyBlue.color)
		}
		.cornerRadius(Constants.UI.cornerRadius)
		.opacity(scrollPosition < Layout.scrollThreshold ? 0.0 : 1.0)
	}
}

struct CouponDetailsView_Previews: PreviewProvider {
	static var previews: some View {
		CouponDetailsView(.mock, type: .other, mediaNumber: "12345678901234", excludeBarcode: false)
	}
}

//
//  CouponsListView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let heroBottomPadding = CGFloat(30)
	static let rowHeight = CGFloat(88)
	static let rowSpacing = CGFloat(10)
}

struct CouponsListView: View {
	@Environment(\.dismiss) private var dismiss
	private let viewModel: CouponsViewModel
	@ObservedObject private var state: StateObserver<CouponsState, CouponsAction>
	private let mediaNumber: String
	@State private var destination: CouponDetailsView?
	@State private var parkID: ParkID?

	init(
		folioID: FolioID,
		couponType: CouponTypeUiModel,
		mediaNumber: String,
		parkID: ParkID
	) {
		self.viewModel = ViewModelProvider.shared.getCouponsViewModel(
			folioId: folioID,
			couponType: couponType,
			mediaNumber: mediaNumber,
			parkId: parkID
		)
		state = StateObserver(self.viewModel)
		self.mediaNumber = mediaNumber
	}

	var body: some View {
		HeroViewNavigationHeader(
			heroView: heroView,
			shouldOverlapHero: false,
			showSpinningLoader: state.value.inProgress,
			compactHeader: navigationBarView,
			content: contentView
		)
		.segue(to: $destination) { $0 }
	}

	private func heroView() -> some View {
		ZStack(alignment: .bottomTrailing) {
			state.value.couponType?.backgroundColor
			state.value.couponType?.headerImage
				.offset(state.value.couponType?.headerImageOffset ?? .zero)
			VStack(alignment: .leading, spacing: .zero) {
				Text(Localizable.Coupons.SpecialOffers.label)
					.textStyle(.bodySemiBold)
				Text(state.value.titleText)
					.textStyle(.header4)
			}
			.foregroundColor(Asset.Colors.navyBlue.color)
			.frame(maxWidth: .infinity, alignment: .leading)
			.padding(.horizontal, Constants.UI.Padding.default)
			.padding(.bottom, Layout.heroBottomPadding)
		}
		.homeComponentModifier(isEndBlock: true)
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
		if !state.value.inProgress && state.value.errorMessage == nil {
			couponsList
				.layoutPriority(1)
		} else if state.value.errorMessage != nil {
			errorView()
		}
	}

	private var couponsList: some View {
		VStack(spacing: Layout.rowSpacing) {
			if let couponsObject = state.value.coupons as? [CouponUiModel?] {
				if couponsObject.isEmpty {
					emptyStateView
				} else {
					InfoHeaderView(
						captionText: Localizable.Coupons.Explanation.Banner.content,
						headerText: Localizable.Coupons.Explanation.Banner.header
					)
					ForEach(couponsObject.indices, id: \.self) { index in
						if let coupon = couponsObject[index] {
							BenefitItemView(
								coupon: coupon,
								minHeight: Layout.rowHeight,
								onItemTap: {
									destination = CouponDetailsView(coupon, type: state.value.couponType, mediaNumber: mediaNumber, excludeBarcode: coupon.excludeBarcode)
								}
							)
						}
					}
				}
			}
			Spacer()
		}
		.padding(Constants.UI.Padding.default)
		.padding(.bottom, Constants.UI.Padding.default)
	}

	private var emptyStateView: some View {
		FullScreenErrorView(
			title: Localizable.PassBenefits.Offers.Empty.State.header,
			caption: Localizable.PassBenefits.Offers.Empty.State.content,
			showIcon: false,
			buttonTitle: Localizable.General.refresh
		) {
			viewModel.onViewAction(action: .Refresh())
		}
	}

	@ViewBuilder
	private func errorView() -> some View {
		Group {
			if let error = state.value.errorMessage {
				VStack(spacing: Layout.rowSpacing) {
					InfoHeaderView(
						captionText: Localizable.Coupons.Explanation.Banner.content,
						headerText: Localizable.Coupons.Explanation.Banner.header
					)
					ErrorView(errorMessage: error) {
						viewModel.onViewAction(action: .Refresh())
					}
				}
			} else {
				EmptyView()
			}
		}
	}
}

extension CouponUiModel: Identifiable {}

struct CouponsListView_Previews: PreviewProvider {
	static var previews: some View {
		CouponsListView(
			folioID: FolioID(""),
			couponType: CouponTypeUiModel.admissions,
			mediaNumber: "12345678901234",
			parkID: 1
		)
	}
}

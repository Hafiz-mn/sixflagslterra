//
//  ShopDetailView.swift
//  SixFlags
//
//  Created by Robert Deans on 4/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

struct ShopDetailView: View {
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter

	@Environment(\.dismiss) private var dismiss

	private let isModal: Bool
	private let viewModel: ShopDetailViewModel
	@ObservedObject private var state: StateObserver<ShopDetailState, ShopDetailAction>

	init(shopID: ShopID, isModal: Bool = false) {
		viewModel = ViewModelProvider.shared.getShopDetailViewModel(shopId: shopID)
		state = StateObserver(viewModel)
		self.isModal = isModal
	}

	var body: some View {
		ZStack(alignment: .bottom) {
			HeroViewNavigationHeader(
				heroView: heroView,
				heroHeaderHeight: Constants.UI.NavigationBar.HeroHeaderHeight.large,
				showSpinningLoader: state.value.inProgress,
				isSheet: isModal,
				compactHeader: navigationBarView,
				content: contentView,
				errorView: errorView()
			)

			directionsButton
		}
		.onChange(of: state.value.shouldNavigateToWayFinding) {
			if $0 {
				viewModel.onViewAction(action: .ResetNavigationState())
				parkHomeRouter.setTab(to: .map)
			}
		}
	}

	private func heroView() -> some View {
		KFImage(URL(string: state.value.shop?.thumbnailUrl ?? ""))
			.placeholder(shouldExpand: false)
			.resizable()
			.aspectRatio(contentMode: .fill)
			.accessibilityIdentifier(UiTags.Common().CARD_THUMBNAIL_IMAGE)
	}

	private func navigationBarView(scrolled: Bool) -> some View {
		DismissibleNavigationHeaderView(isScrolled: scrolled, presentationType: isModal ? .sheet : .segue)
	}

	@ViewBuilder
	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		if !state.value.inProgress && state.value.errorMessage == nil {
			VStack(spacing: .zero) {
				state.value.shop?.sponsor.map {
					SponsorLogoView(
						model: $0,
						maxHeight: .large
					)
					.border(edges: [.bottom])
				}

				VStack(alignment: .leading, spacing: Constants.UI.Padding.large) {
					Text(state.value.shop?.name ?? "")
						.textStyle(.header4)
						.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
					Separator()
					Text(state.value.shop?.description_ ?? "")
						.textStyle(.smallBody)
						.accessibilityIdentifier(UiTags.ShopDetail().SHOP_DESCRIPTION)
					Spacer()
				}
				.frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
				.padding(Constants.UI.Padding.default)
			}
		}
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = state.value.errorMessage {
			return FullScreenErrorView(caption: error) {
				viewModel.onViewAction(action: .Retry())
			}
		} else {
			return nil
		}
	}

	@ViewBuilder
	private var directionsButton: some View {
		if
			!state.value.inProgress,
			state.value.errorMessage == nil,
			state.value.showWayFindingCTA,
			let shopName = state.value.shop?.name,
			let location = state.value.shop?.location,
			let shopID = state.value.shop?.id
		{
			Button(
				action: {
					if isModal {
						dismiss()
					}
					viewModel.onViewAction(action: .InitiateWayFinding(locationName: shopName, locationLat: location.latitude, locationLong: location.longitude, id: shopID))
				},
				label: {
					Label(
						Localizable.Action.getDirections,
						image: Asset.Images.Common.directions.name
					)
				}
			)
			.buttonStyle(SecondaryButtonStyle())
			.padding(Constants.UI.Padding.default)
			.accessibilityIdentifier(UiTags.Common().GET_DIRECTIONS_CTA)
		}
	}
}

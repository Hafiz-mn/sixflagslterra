//
//  ShopListView.swift
//  SixFlags
//
//  Created by Robert Deans on 4/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let headerHeight = CGFloat(85)
	static let shopButtonSpacerHeight = CGFloat(44)
}

struct ShopListView: View {
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter

	@Environment(\.dismiss) private var dismiss

	private let viewModel = ViewModelProvider.shared.getShopListViewModel()
	@ObservedObject private var state: StateObserver<ShopListState, ShopListAction>

	@State private var shopDetailView: ShopDetailView?
	@State private var merchStoreView: SafariView?

	init() {
		state = StateObserver(viewModel)
	}

	var body: some View {
		AnimatedNavigationHeader(
			headerColor: .clear,
			compactHeader: navigationBarView,
			content: { _, _ in
				VStack(spacing: .zero) {
					titleHeader
					contentView
				}
				// Used to allow "Shop" button appear within navigation bar but scroll with content
				.offset(y: -Constants.UI.NavigationBar.height)
			},
			errorView: errorView()
		)
		.segue(to: $shopDetailView) { $0 }
		.sheet(item: $merchStoreView) { $0 }
		.onChange(of: state.value.shouldNavigateToWayFinding) {
			if $0 {
				viewModel.onViewAction(action: .ResetNavigationState())
				parkHomeRouter.setTab(to: .map)
			}
		}
	}

	private func navigationBarView(isScrolled: Bool) -> some View {
		HStack {
			NavigationBackButton(isDarkBackground: isScrolled) {
				dismiss()
			}
			.frame(maxWidth: .infinity, alignment: .leading)

			Spacer()
		}
		.foregroundColor(Asset.Colors.white.color)
		.padding([.horizontal, .bottom], Constants.UI.Padding.default)
		.frame(height: Constants.UI.NavigationBar.height)
	}

	private var titleHeader: some View {
		VStack(spacing: Constants.UI.Padding.default) {
			if let url = URL(string: state.value.merchStoreUrl) {
				Button(
					action: {
						merchStoreView = SafariView(url: url)
					},
					label: {
						HStack(spacing: Constants.UI.Padding.small) {
							Text(Localizable.Retail.Shop.label)
							Asset.Images.Common.diagonalArrow.image
						}
					}
				)
				.buttonStyle(PrimaryButtonStyle(size: .small, shouldExpand: false))
				.frame(maxWidth: .infinity, alignment: .trailing)
				.accessibilityIdentifier(UiTags.ShopList().SHOP_BUTTON)
			} else {
				Spacer()
					.frame(height: Layout.shopButtonSpacerHeight)
			}

			Text(state.value.titleText)
				.textStyle(.header4)
				.frame(maxWidth: .infinity, alignment: .leading)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
		}
		.padding([.horizontal, .bottom], Constants.UI.Padding.default)
	}

	@ViewBuilder
	private var contentView: some View {
		if state.value.inProgress {
			LoadingListView(itemCount: Constants.UI.LoadingItemCount.large, contentType: .card(size: .large))
		} else if state.value.errorMessage == nil {
			shopsListView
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

	private var shopsListView: some View {
		ScrollView {
			LazyVStack(spacing: Constants.UI.Padding.default) {
				ForEach(state.value.shops, id: \.self) {
					ShopCardView(
						shop: $0,
						onViewDetailsTapped: {
							shopDetailView = ShopDetailView(shopID: $0)
						},
						onDirectionsTapped: {
							viewModel.onViewAction(action: .InitiateWayFinding(locationName: $0.name, locationLat: $0.latitude, locationLong: $0.longitude, id: $0.id))
						}
					)
					.accessibilityElement(children: .contain)
					.accessibilityIdentifier(UiTags.ShopList().RETAIL_CARD)
				}
			}
			.padding(.bottom, Constants.UI.Padding.default * 2)
		}
	}
}

extension ShopUiModel: Identifiable {}

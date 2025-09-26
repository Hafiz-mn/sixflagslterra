//
//  ShowDetailView.swift
//  SixFlags
//
//  Created by Ada Jiang on 5/2/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let tagBackgroundColor = Color(#colorLiteral(red: 0.8588235294, green: 0.8784313725, blue: 0.8901960784, alpha: 1))
	static let mapIconSize = CGSize(width: 16, height: 16)
	static let bottomPadding = CGFloat(60)
}

struct ShowDetailView: View {
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter

	@Environment(\.safeAreaInsets) private var safeAreaInsets

	private let isModal: Bool
	private let viewModel: ShowDetailViewModel
	@ObservedObject private var state: StateObserver<ShowDetailState, ShowDetailAction>

	@State private var shareView: ShareView?

	init(
		showID: ShowID,
		isModal: Bool = false
	) {
		viewModel = ViewModelProvider.shared.getShowDetailViewModel(showId: showID)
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
				compactHeader: navigationBar,
				content: contentView,
				errorView: errorView()
			)

			directionsButton
		}
		.sheet(item: $shareView) { $0 }
		.onChange(of: state.value.shouldNavigateToWayFinding) {
			if $0 {
				viewModel.onViewAction(action: .ResetNavigationState())
				parkHomeRouter.setTab(to: .map)
			}
		}
	}

	private func heroView() -> some View {
		ZStack(alignment: .top) {
			KFImage(URL(string: state.value.showDetailContent?.imageUrl ?? ""))
				.placeholder(shouldExpand: false)
				.resizable()
				.scaledToFillContentShape()

			if let url = URL(string: state.value.shareUrl) {
				NavigationBarView(
					trailingView: {
						ShareButton() {
							shareView = ShareView(url: url)
						}
					},
					backgroundColor: .clear
				)
				.padding(.top, isModal ? Constants.UI.Padding.default : safeAreaInsets.top)
			}
		}
	}

	private func navigationBar(scrolled: Bool) -> some View {
		DismissibleNavigationHeaderView(
			isScrolled: scrolled,
			presentationType: isModal ? (URL(string: state.value.shareUrl) != nil ? .sheetWithShare : .sheet) : .segue
		)
	}

	@ViewBuilder
	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		if !state.value.inProgress && state.value.errorMessage == nil {
			VStack(spacing: .zero) {
				sponsorView
				VStack(alignment: .leading, spacing: Constants.UI.Padding.extraLarge) {
					headerView
					Separator()
					Text(state.value.showDetailContent?.description_ ?? "")
						.textStyle(.body)
						.foregroundColor(Asset.Colors.black.color)
						.accessibilityIdentifier(UiTags.ShowDetail().SHOW_DESCRIPTION)
				}
				.padding(.bottom, Layout.bottomPadding)
				.padding(Constants.UI.Padding.default)
			}
		}
	}

	@ViewBuilder
	private var sponsorView: some View {
		if let sponsor = state.value.showDetailContent?.sponsor {
			SponsorLogoView(
				model: sponsor,
				maxHeight: .large
			)
			.border(edges: [.bottom])
		}
	}

	@ViewBuilder
	private var headerView: some View {
		if let content = state.value.showDetailContent {
			VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
				TagView(
					text: content.type,
					foregroundColor: Asset.Colors.navyBlue.color,
					backgroundColor: Layout.tagBackgroundColor
				)
				.accessibilityIdentifier(UiTags.ShowDetail().SHOW_TYPE)

				Text(content.name)
					.textStyle(.header4)
					.fixedSize(horizontal: false, vertical: true)
					.foregroundColor(Asset.Colors.black.color)
					.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)

				if let date = content.date {
					Text(date)
						.textStyle(.subtitle5)
						.foregroundColor(Asset.Colors.black.color)
						.accessibilityIdentifier(UiTags.ShowDetail().SHOW_DATE_RANGE)
				}

				if let locationInPark = state.value.showDetailContent?.locationInPark {
					HStack(alignment: .center, spacing: Constants.UI.Padding.small) {
						Asset.Images.Common.mapPinRounded.image
							.resizable()
							.frame(size: Layout.mapIconSize)
						Text(locationInPark)
							.textStyle(.smallBodySemiBold)
							.lineLimit(1)
							.foregroundColor(Asset.Colors.tertiary.color)
							.accessibilityIdentifier(UiTags.ShowList().SHOW_LOCATION)
					}
				}
			}
		}
	}

	@ViewBuilder
	private var directionsButton: some View {
		if
			state.value.isDirectionsEnabled,
			let locationName = state.value.showDetailContent?.name,
			let location = state.value.showDetailContent?.location,
			let locationID = state.value.showDetailContent?.id
		{
			Button(
				action: {
					viewModel.onViewAction(action: .InitiateWayFinding(locationName: locationName, location: location, id: locationID))
				},
				label: {
					Label(
						Localizable.Action.getDirections,
						image: Asset.Images.Common.directions.name
					)
				}
			)
			.buttonStyle(SecondaryButtonStyle())
			.accessibilityIdentifier(UiTags.Common().GET_DIRECTIONS_CTA)
			.padding(.horizontal, Constants.UI.Padding.default)
			.padding(.bottom, Constants.UI.Padding.screenBottom)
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
}

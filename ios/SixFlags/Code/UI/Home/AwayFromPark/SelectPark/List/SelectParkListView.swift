//
//  SelectParkListView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/15/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let bottomPadding = CGFloat(54)
	static let stateTextOpacity = CGFloat(0.8)
	static let stateTextFont = Font.custom(TextStyle.FontName.semiBold.rawValue, size: 14)
	static let itemPadding = EdgeInsets(
		top: 18,
		leading: Constants.UI.Padding.default,
		bottom: 24,
		trailing: Constants.UI.Padding.default
	)
}

struct SelectParkListView: View {
	@Environment(\.dismiss) private var dismiss

	@StateObject private var viewModel = ViewModel()

	@State private var shouldPresentMap = false
	@State private var buyPassDestination: BuyPassView?
	@State private var sheet: Sheet?

	private let isBuyPassFlow: Bool

	init(isBuyPassFlow: Bool = false) {
		self.isBuyPassFlow = isBuyPassFlow
	}

	var body: some View {
		ZStack {
			AnimatedNavigationHeader(
				headerColor: .clear,
				compactHeader: navigationBar,
				content: contentView,
				errorView: errorView()
			)

			parksMapButton
			searchOverlayView
		}
		.animation(.easeInOut(duration: Constants.UI.AnimationDuration.default), value: viewModel.isSearching)
		.fullScreenCover(isPresented: $shouldPresentMap) {
			SelectParkMapView(buyPassesAction: isBuyPassFlow ? setParkForBuyPasses : nil)
		}
		.segue(to: $buyPassDestination) { $0 }
		.sheet(item: $sheet) { $0.destination }
	}

	private func setParkForBuyPasses(parkID: ParkID) {
		buyPassDestination = BuyPassView(parkID: parkID)
	}

	private func onParkSelected(parkID: ParkID, parkName: String) {
		if viewModel.isAdventurePark(parkId: parkID) {
			if let url = URL(string: viewModel.safariAdventureUrl) {
				sheet = .miniPark(url)
			}
		} else if viewModel.isSavannahPark(parkId: parkID) {
			if let url = URL(string: viewModel.savannahAdventureUrl) {
				sheet = .miniPark(url)
			}
		} else {
			if isBuyPassFlow {
				setParkForBuyPasses(parkID: parkID)
			} else {
				AnalyticsManager.Events.Root.selectedPark(
					origin: viewModel.isSearching ? .parkSearch : .parkList,
					park: ParkSchema(id: parkID, name: parkName),
					searchQuery: viewModel.searchText
				)
				.log()
				viewModel.explorePark(parkID: parkID)
			}
		}
	}
}

// MARK: - UI Components
extension SelectParkListView {
	private func navigationBar(scrolled: Bool) -> some View {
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
	private var parksMapButton: some View {
		if !viewModel.listItems.isEmpty {
			Button(
				action: {
					shouldPresentMap = true
				},
				label: {
					Label(
						Localizable.SelectPark.Action.showOnMap,
						image: Asset.Images.Common.mapPinFilled.name
					)
				}
			)
			.buttonStyle(SecondaryButtonStyle(size: .small, shouldExpand: false))
			.shadow()
			.padding()
			.frame(maxHeight: .infinity, alignment: .bottom)
			.ignoresSafeArea(.keyboard)
		}
	}

	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.large) {
			title

			if viewModel.inProgress {
				// TODO: (Ada) remove loading state once park list is cached
				LoadingListView(itemCount: Constants.UI.LoadingItemCount.large, contentType: .card(size: .small))
			} else if viewModel.errorMessage == nil {
				searchPlaceholder
				parkList
			}
		}
		.padding(.bottom, Layout.bottomPadding)
	}

	private var title: some View {
		Text(Localizable.AwayFromPark.SelectParkContent.title)
			.textStyle(.header4)
			.frame(maxWidth: .infinity, alignment: .leading)
			.padding(.horizontal, Constants.UI.Padding.default)
	}

	private var parkList: some View {
		LazyVStack(spacing: .zero) {
			ForEach(Array(viewModel.listItems.enumerated()), id: \.element) { index, item in
				if let header = item as? SelectParkItem.StateHeader {
					stateHeaderView(header.stateText, showSeparator: index != .zero)
				} else if let park = item as? SelectParkItem.SelectParkUiModel {
					parkListItemView(park)
				}
			}
		}
		.animation(nil, value: viewModel.isSearching)
	}

	private func stateHeaderView(_ text: String, showSeparator: Bool) -> some View {
		VStack(spacing: .zero) {
			if showSeparator {
				Separator()
					.padding(.bottom, Constants.UI.Padding.large)
					.offset(y: -1)
			}
			Text(text)
				.textCase(.uppercase)
				.font(Layout.stateTextFont)
				.foregroundColor(Asset.Colors.black.color)
				.opacity(Layout.stateTextOpacity)
				.frame(maxWidth: .infinity, alignment: .leading)
				.padding(.horizontal, Constants.UI.Padding.default)
				.accessibilityIdentifier(UiTags.ParkList().PARKS_BY_REGION)
		}
	}

	private func parkListItemView(_ park: SelectParkItem.SelectParkUiModel) -> some View {
		LazyVStack(spacing: .zero) {
			Button(
				action: {
					UIApplication.shared.dismissKeyboard()
					onParkSelected(parkID: park.parkId, parkName: park.name)
				},
				label: {
					if viewModel.isSavannahPark(parkId: park.parkId) {
						ListItemView(park: park, assetName: Asset.Images.SelectPark.savannahPark.name)
							.padding(Layout.itemPadding)
					} else {
						ListItemView(park: park)
							.padding(Layout.itemPadding)
					}
				}
			)
			Separator()
				.padding(.horizontal, Constants.UI.Padding.default)
		}
	}

	private var searchPlaceholder: some View {
		SearchPlaceholder(placeholder: Localizable.SelectPark.Search.placeholder) {
			viewModel.toggleSearch(shouldClearSearchText: false)
		}
	}

	@ViewBuilder
	private var searchOverlayView: some View {
		if viewModel.isSearching {
			SearchOverlayView(
				searchPlaceholder: Localizable.SelectPark.Search.placeholder,
				searchCaptionText: viewModel.listItems.isEmpty ? Localizable.General.noResultsFound(viewModel.searchText) : "",
				searchCaptionTag: UiTags.ParkList().NO_RESULTS,
				cancelAction: {
					viewModel.toggleSearch(shouldClearSearchText: true)
				},
				onTextChanged: {
					viewModel.updateSearchTextFilterParks(searchQuery: $0)
				},
				resultList: {
					parkList
				}
			)
		}
	}

	private func errorView() -> FullScreenErrorView? {
		// TODO: (Ada) remove error state once park list is cached
		if let error = viewModel.errorMessage {
			return FullScreenErrorView(caption: error)
		} else {
			return nil
		}
	}
}

extension SelectParkListView {
	enum Sheet: Identifiable {
		case miniPark(URL)

		var id: String {
			switch self {
			case .miniPark(let url):
				return url.absoluteString
			}
		}

		@ViewBuilder
		var destination: some View {
			switch self {
			case .miniPark(let url):
				SafariView(url: url)
			}
		}
	}
}

struct SelectParkListView_Previews: PreviewProvider {
	static var previews: some View {
		SelectParkListView()
	}
}

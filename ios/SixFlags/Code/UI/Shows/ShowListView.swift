//
//  ShowListView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/25/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct ShowListView: View {
	@Environment(\.dismiss) private var dismiss

	private let viewModel = ViewModelProvider.shared.getShowListViewModel()
	@ObservedObject private var state: StateObserver<ShowListState, ShowListAction>
	@State private var showDetailView: ShowDetailView?

	init() {
		state = StateObserver(viewModel)
	}

	var body: some View {
		AnimatedNavigationHeader(
			headerColor: .clear,
			compactHeader: navigationBar,
			content: contentView,
			errorView: errorView()
		)
		.segue(to: $showDetailView) { $0 }
	}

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

	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.extraLarge) {
			Text(state.value.titleText)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.black.color)
				.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
				.fixedSize(horizontal: false, vertical: true)
				.frame(maxWidth: .infinity, alignment: .leading)

			if state.value.inProgress {
				LoadingListView(itemCount: Constants.UI.LoadingItemCount.small, contentType: .card(size: .large))
					.padding(.horizontal, -Constants.UI.Padding.default)
			} else if state.value.errorMessage == nil {
				if !state.value.showTypeFilters.isEmpty {
					FilterScrollView(
						filterItems: state.value.showTypeFilters,
						shouldDimUnselected: false,
						onFilterTapped: { filter in
							viewModel.onViewAction(action: .SelectShowTypeFilter(type: filter.type))
						}
					)
					.zIndex(1)
					.padding(.horizontal, -Constants.UI.Padding.default)
				}

				ForEach(state.value.shows, id: \.self) { show in
					ShowListItemView(show: show) {
						showDetailView = ShowDetailView(showID: show.id)
					}
				}
			}
		}
		.frame(maxWidth: .infinity)
		.padding(.horizontal, Constants.UI.Padding.default)
		.padding(.bottom, Constants.UI.Padding.default)
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = state.value.errorMessage {
			return FullScreenErrorView(caption: error, showIcon: false) {
				viewModel.onViewAction(action: .Retry())
			}
		} else if !state.value.inProgress && state.value.shows.isEmpty {
			return FullScreenErrorView(
				title: Localizable.Shows.EmptyState.title,
				caption: Localizable.Shows.EmptyState.caption,
				showIcon: false
			)
		} else {
			return nil
		}
	}
}

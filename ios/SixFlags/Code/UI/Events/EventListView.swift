//
//  EventListView.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 4/26/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct EventListView: View {
	@Environment(\.dismiss) private var dismiss

	private let viewModel = ViewModelProvider.shared.getEventListViewModel()
	@ObservedObject private var state: StateObserver<EventListState, EventListAction>

	@State private var eventDetailsView: SafariView?
	@State private var gamingSignupView: GamingSignupView?

	init() {
		state = StateObserver(viewModel)
	}

	var body: some View {
		AnimatedNavigationHeader(
			headerColor: .clear,
			compactHeader: navigationBar,
			content: { _, _ in
				titleHeader
				contentView
			},
			errorView: errorView()
		)
		.sheet(item: $eventDetailsView) { $0 }
		.fullScreenCover(item: $gamingSignupView) { $0 }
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

	private var titleHeader: some View {
		VStack(spacing: Constants.UI.Padding.default) {
			Text(state.value.titleText)
				.textStyle(.header4)
				.frame(maxWidth: .infinity, alignment: .leading)
				.foregroundColor(Asset.Colors.black.color)
				.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
		}
		.padding([.horizontal, .bottom], Constants.UI.Padding.default)
	}

	@ViewBuilder
	private var contentView: some View {
		if state.value.inProgress {
			LoadingListView(
				itemCount: Constants.UI.LoadingItemCount.large,
				contentType: .image(height: EventItemView.cardHeight)
			)
		} else if state.value.errorMessage == nil {
			eventsListView
		}
	}

	private var eventsListView: some View {
		ScrollView {
			LazyVStack(spacing: Constants.UI.Padding.default) {
				ForEach(state.value.events) { event in
					EventItemView(
						event: event,
						onViewDetailsTapped: { event in
							if event.isGamingHouse {
								gamingSignupView = GamingSignupView(exitFlowAction: exitGamingHouseFlow)
							} else if let url = URL(string: event.url ?? "") {
								viewModel.logEventViewAnalyticsEvent(uiModel: event)
								eventDetailsView = SafariView(url: url)
							}
						}
					)
					.padding(.horizontal, Constants.UI.Padding.default)
					.accessibilityElement(children: .contain)
					.accessibilityIdentifier(UiTags.EventList().EVENT_CARD)
				}
			}
			.padding(.bottom, Constants.UI.Padding.default * 2)
		}
	}

	private func exitGamingHouseFlow(andRestart shouldRestart: Bool) {
		UIApplication.shared.dismissRoot() {
			if shouldRestart {
				gamingSignupView = GamingSignupView(exitFlowAction: exitGamingHouseFlow)
			}
		}
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = state.value.errorMessage {
			return FullScreenErrorView(caption: error) {
				viewModel.onViewAction(action: .Retry())
			}
		} else if !state.value.inProgress && state.value.events.isEmpty {
			return FullScreenErrorView(title: nil, caption: Localizable.Events.EmptyState.caption)
		} else {
			return nil
		}
	}
}

struct EventListView_Previews: PreviewProvider {
	static var previews: some View {
		EventListView()
	}
}

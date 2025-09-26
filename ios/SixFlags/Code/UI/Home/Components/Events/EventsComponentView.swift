//
//  EventsComponentView.swift
//  SixFlags
//
//  Created by Robert Deans on 2/22/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct EventsComponentView: View {
	let title: String
	let caption: String
	let events: [EventUiModel]
	let isLoading: Bool
	let errorMessage: String?
	let isStartBlock: Bool
	let isEndBlock: Bool
	let showSeeAllCTA: Bool
	let isAwayFromPark: Bool
	let viewEventAction: (EventUiModel) -> Void
	let seeAllAction: (() -> Void)?
	let reloadAction: () -> Void

	var body: some View {
		VStack(spacing: .zero) {
			headerView
			if let errorMessage {
				errorView(errorMessage: errorMessage)
			} else {
				eventCarouselView
			}
		}
		.padding(.bottom, Constants.UI.Padding.default)
		.homeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock)
	}

	private var headerView: some View {
		HomeSectionHeaderView(
			title: title,
			caption: caption,
			showSeeAllCTA: showSeeAllCTA,
			seeAllCTATag: UiTags.Home().SPECIAL_EVENTS_SEE_ALL,
			seeAllAction: seeAllAction
		)
	}

	private func errorView(errorMessage: String) -> some View {
		ErrorView(
			errorMessage: errorMessage,
			tryAgainAction: reloadAction
		)
		.padding(Constants.UI.Padding.default)
	}

	private var eventCarouselView: some View {
		CarouselSnapView(
			items: events.map { event in
				CarouselItem.event(
					model: event,
					isAwayFromPark: isAwayFromPark,
					action: viewEventAction
				)
			},
			blankItem: .event(model: nil, isAwayFromPark: isAwayFromPark, action: { _ in }),
			isLoading: isLoading
		)
	}
}

extension EventsComponentView {
	init(
		events: ParkHomeContent.EventsComponent,
		viewEventAction: @escaping (EventUiModel) -> Void,
		seeAllAction: (() -> Void)?,
		reloadAction: @escaping () -> Void
	) {
		self.init(
			title: events.title,
			caption: events.subtitle,
			events: events.events,
			isLoading: events.inProgress,
			errorMessage: events.errorMessage,
			isStartBlock: events.isStartBlock,
			isEndBlock: events.isEndBlock,
			showSeeAllCTA: events.showSeeAllCta,
			isAwayFromPark: false,
			viewEventAction: viewEventAction,
			seeAllAction: seeAllAction,
			reloadAction: reloadAction
		)
	}

	init(
		events: AwayFromParkContent.EventsComponent,
		viewEventAction: @escaping (EventUiModel) -> Void,
		seeAllAction: (() -> Void)?,
		reloadAction: @escaping () -> Void
	) {
		self.init(
			title: events.title,
			caption: events.subtitle,
			events: events.events,
			isLoading: events.inProgress,
			errorMessage: events.errorMessage,
			isStartBlock: events.isStartBlock,
			isEndBlock: events.isEndBlock,
			showSeeAllCTA: events.showSeeAllCta,
			isAwayFromPark: true,
			viewEventAction: viewEventAction,
			seeAllAction: seeAllAction,
			reloadAction: reloadAction
		)
	}
}

struct EventsComponentView_Previews: PreviewProvider {
	static var previews: some View {
		EventsComponentView(
			events: .mock,
			viewEventAction: { _ in },
			seeAllAction: {},
			reloadAction: {}
		)
	}
}

extension EventUiModel: Identifiable {}

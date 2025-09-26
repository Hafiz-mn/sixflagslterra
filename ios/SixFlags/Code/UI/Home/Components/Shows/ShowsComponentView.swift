//
//  ShowsComponentView.swift
//  SixFlags
//
//  Created by Robert Deans on 5/2/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct ShowsComponentView: View {
	let title: String
	let caption: String
	let shows: [ShowUiModel]
	let isLoading: Bool
	let errorMessage: String?
	let isStartBlock: Bool
	let isEndBlock: Bool
	let showSeeAllCTA: Bool
	let viewShowAction: (ShowID) -> Void
	let seeAllAction: () -> Void
	let reloadAction: () -> Void

	var body: some View {
		VStack(spacing: .zero) {
			headerView
			if let errorMessage {
				errorView(errorMessage: errorMessage)
			} else {
				showCarouselView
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
			seeAllCTATag: UiTags.Home().SHOW_SEE_ALL,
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

	private var showCarouselView: some View {
		CarouselSnapView(
			items: shows.map { show in
				CarouselItem.show(
					modelAction: CarouselItem.ModelAction(
						model: show,
						detailsAction: viewShowAction
					)
				)
			},
			blankItem: .show(modelAction: nil),
			isLoading: isLoading
		)
	}
}

extension ShowsComponentView {
	init(
		shows: ParkHomeContent.ShowsComponent,
		viewShowAction: @escaping (ShowID) -> Void,
		seeAllAction: @escaping () -> Void,
		reloadAction: @escaping () -> Void
	) {
		self.init(
			title: shows.title,
			caption: shows.caption,
			shows: shows.shows,
			isLoading: shows.inProgress,
			errorMessage: shows.errorMessage,
			isStartBlock: shows.isStartBlock,
			isEndBlock: shows.isEndBlock,
			showSeeAllCTA: shows.showSeeAllCta,
			viewShowAction: viewShowAction,
			seeAllAction: seeAllAction,
			reloadAction: reloadAction
		)
	}
}

struct ShowsComponentView_Previews: PreviewProvider {
	static var previews: some View {
		ZStack {
			Asset.Colors.navyBlue.color.ignoresSafeArea()
			ShowsComponentView(
				shows: .mock,
				viewShowAction: { _ in },
				seeAllAction: {},
				reloadAction: {}
			)
		}
	}
}

extension ShowUiModel: Identifiable {}

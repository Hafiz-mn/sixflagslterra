//
//  ParksRowComponentView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct ParksRowComponentView: View {
	let parksRow: AwayFromParkContent.ParksRowComponent
	let seeAllAction: () -> Void
	let exploreParkAction: (ParkID) -> Void
	let reloadAction: () -> Void

	var body: some View {
		VStack(spacing: .zero) {
			headerView

			if let errorMessage = parksRow.errorMessage {
				errorView(errorMessage: errorMessage)
			} else {
				parkCarouselView
			}
		}
		.padding(.bottom, Constants.UI.Padding.default)
		.homeComponentModifier(isStartBlock: parksRow.isStartBlock, isEndBlock: parksRow.isEndBlock)
	}

	private var headerView: some View {
		HomeSectionHeaderView(
			title: parksRow.title,
			caption: parksRow.caption,
			showSeeAllCTA: parksRow.showSeeAllCta,
			seeAllCTATag: UiTags.Home().CAROUSEL_SEE_ALL,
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

	private var parkCarouselView: some View {
		CarouselSnapView(
			items: parksRow.parks.map { park in
				CarouselItem.park(
					modelAction: CarouselItem.ModelAction(model: park, detailsAction: exploreParkAction)
				)
			},
			blankItem: .park(modelAction: nil),
			isLoading: parksRow.inProgress
		)
	}
}

struct ParksRowView_Previews: PreviewProvider {
	static var previews: some View {
		ParksRowComponentView(
			parksRow: .init(
				id: "1",
				isStartBlock: true,
				isEndBlock: true,
				inProgress: false,
				errorMessage: nil,
				title: Localizable.AwayFromPark.ParksRowMayLike.header,
				caption: Localizable.AwayFromPark.ParksRowContent.exploreCaption,
				parks: [.mock, .mock],
				showSeeAllCta: true
			),
			seeAllAction: {},
			exploreParkAction: { _ in },
			reloadAction: {}
		)
	}
}

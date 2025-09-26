//
//  AddOnsRowComponentView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct AddOnsRowComponentView: View {
	let title: String
	let caption: String
	let addOns: [AddOnUiModel]
	let isLoading: Bool
	let isStartBlock: Bool
	let isEndBlock: Bool
	let errorMessage: String?
	let reloadAction: (() -> Void)?
	let viewAddOnAction: (AddOnID) -> Void
	let selectPassAction: (() -> Void)?

	var body: some View {
		VStack(spacing: .zero) {
			headerView

			if let errorMessage {
				errorView(errorMessage: errorMessage)
			} else {
				addOnsCarouselView
			}
		}
		.padding(.bottom, Constants.UI.Padding.default)
		.homeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock)
	}

	private var headerView: some View {
		HomeSectionHeaderView(
			title: title,
			caption: caption,
			showSeeAllCTA: false,
			seeAllAction: nil
		)
	}

	private func errorView(errorMessage: String) -> some View {
		ErrorView(
			errorMessage: errorMessage,
			tryAgainAction: {
				reloadAction?()
			}
		)
		.padding(Constants.UI.Padding.default)
	}

	private var addOnsCarouselView: some View {
		CarouselSnapView(
			items: addOns.map { addOn in
				CarouselItem.addOn(
					modelAction: CarouselItem.ModelAction(
						model: addOn,
						detailsAction: { _ in
							if addOn.type == AddOnTypeUiModel.speedyPass {
								if let selectPassAction {
									selectPassAction()
								}
							} else {
								viewAddOnAction(addOn.id)
							}
						}
					)
				)
			},
			blankItem: .addOn(modelAction: nil),
			isLoading: isLoading
		)
	}
}

extension AddOnsRowComponentView {
	init(
		addOnsRow: AwayFromParkContent.AddOnsRowComponent,
		reloadAction: @escaping () -> Void,
		viewAddOnAction: @escaping (AddOnID) -> Void,
		selectPassAction: (() -> Void)? = nil
	) {
		self.init(
			title: addOnsRow.title,
			caption: addOnsRow.caption,
			addOns: addOnsRow.addOns,
			isLoading: addOnsRow.inProgress,
			isStartBlock: addOnsRow.isStartBlock,
			isEndBlock: addOnsRow.isEndBlock,
			errorMessage: addOnsRow.errorMessage,
			reloadAction: reloadAction,
			viewAddOnAction: viewAddOnAction,
			selectPassAction: selectPassAction
		)
	}

	init(
		addOnsRow: ParkHomeContent.AddOnsRowComponent,
		reloadAction: @escaping () -> Void,
		viewAddOnAction: @escaping (AddOnID) -> Void,
		selectPassAction: (() -> Void)? = nil
	) {
		self.init(
			title: addOnsRow.title,
			caption: addOnsRow.caption,
			addOns: addOnsRow.addOns,
			isLoading: addOnsRow.inProgress,
			isStartBlock: addOnsRow.isStartBlock,
			isEndBlock: addOnsRow.isEndBlock,
			errorMessage: addOnsRow.errorMessage,
			reloadAction: reloadAction,
			viewAddOnAction: viewAddOnAction,
			selectPassAction: selectPassAction
		)
	}
}

struct AddOnsRowView_Previews: PreviewProvider {
	static var previews: some View {
		AddOnsRowComponentView(
			addOnsRow: .mock,
			reloadAction: {},
			viewAddOnAction: { _ in },
			selectPassAction: nil
		)
	}
}

extension AddOnUiModel: Identifiable {
	public var id: String { url }
}

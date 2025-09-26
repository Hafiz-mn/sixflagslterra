//
//  GameItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/13/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let headerHeight = CGFloat(170)
	static let strokeLineWidth = CGFloat(3)
	static let strokeOpacity = CGFloat(0.2)
}

struct GameItemView: View {
	let name: String
	let type: GameTypeUiModel
	let station: String
	let isSelected: Bool
	let selectAction: (GameTypeUiModel) -> Void

	var body: some View {
		Button(
			action: {
				selectAction(type)
			},
			label: {
				VStack(spacing: .zero) {
					imageHeaderView
					bottomContentView
				}
				.overlay(
					RoundedRectangle(cornerRadius: Constants.UI.cornerRadius)
						.stroke(Asset.Colors.tertiary.color.opacity(Layout.strokeOpacity), lineWidth: Layout.strokeLineWidth)
				)
				.cornerRadius(Constants.UI.cornerRadius)
				.accessibilityIdentifier(UiTags.Gaming().GAME_CARD)
				.accessibilityElement(children: .contain)
			}
		)
	}

	private var imageHeaderView: some View {
		type.image
			.resizable()
			.frame(height: Layout.headerHeight)
			.frame(maxWidth: .infinity)
	}

	private var bottomContentView: some View {
		VStack(alignment: .center, spacing: .zero) {
			SelectorButton(
				type: .single,
				selectedState: isSelected ? .all : .none,
				action: {
					selectAction(type)
				}
			)
			.accessibilityIdentifier(UiTags.Gaming().SELECT_GAME_BUTTON)
			.padding(.bottom, Constants.UI.Padding.small)

			Text(name)
				.textStyle(.body)
				.foregroundColor(Asset.Colors.black.color)
				.accessibilityIdentifier(UiTags.Gaming().GAME_TITLE)
				.padding(.bottom, Constants.UI.Padding.small / 2)

			Text(station)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.black.color)
		}
		.frame(maxWidth: .infinity, maxHeight: .infinity)
		.padding(Constants.UI.Padding.default)
		.background(Asset.Colors.white.color)
	}
}

struct GameItemView_Previews: PreviewProvider {
	static var previews: some View {
		GameItemView(modelAction: CarouselItem.ModelAction(model: .mock, detailsAction: { _ in }))
	}
}

extension GameItemView {
	init(modelAction game: CarouselItem.ModelAction<GameUiModel>) {
		self.init(
			name: game.model.name,
			type: game.model.type,
			station: game.model.station,
			isSelected: game.model.isSelected,
			selectAction: game.detailsAction
		)
	}
}

extension GameUiModel: Identifiable {
	public var id: GameTypeUiModel { type }
}

extension GameTypeUiModel {
	fileprivate var image: Image {
		switch self {
		case .fifa:
			return Asset.Images.Gaming.fifa.image
		case .fortnite:
			return Asset.Images.Gaming.fortnite.image
		case .leagueOfLegends:
			return Asset.Images.Gaming.leagueOfLegends.image
		default:
			return Asset.Images.Gaming.fifa.image
		}
	}
}

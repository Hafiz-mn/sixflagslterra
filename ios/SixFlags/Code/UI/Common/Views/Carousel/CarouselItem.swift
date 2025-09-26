//
//  CarouselItem.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/15/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

enum CarouselItem: Identifiable {
	case addOn(modelAction: ModelAction<AddOnUiModel>?)
	case event(model: EventUiModel?, isAwayFromPark: Bool, action: (EventUiModel) -> Void)
	case shop(modelAction: ModelActionNavigatable<ShopUiModel>?)
	case ride(modelAction: ModelActionNavigatable<RideUiModel>?)
	case show(modelAction: ModelAction<ShowUiModel>?)
	case pass(
		modelAction: ModelAction<PassModel>?,
		addToWalletAction: (() -> Void)?,
		speedyPassAction: (() -> Void)?,
		hasAccessSpeedyLogo: Bool?,
		deleteAction: ((FolioID) -> Void)?
	)
	case park(modelAction: ModelAction<ParkUiModel>?)
	case game(modelAction: ModelAction<GameUiModel>?)
	case passSelector(modelAction: ModelAction<PassModel>?)

	var id: AnyHashable {
		switch self {
		case let .addOn(.some(modelAction)):
			return modelAction.model.url
		case let .event(.some(event), _, _):
			return event.id
		case let .park(.some(modelAction)):
			return modelAction.id
		case let .shop(.some(modelAction)):
			return modelAction.id
		case let .show(.some(modelAction)):
			return modelAction.id
		case let .ride(.some(modelAction)):
			return modelAction.id
		case let .pass(.some(modelAction), _, _, _, _), let .passSelector(.some(modelAction)):
			return modelAction.id
		case let .game(.some(modelAction)):
			return modelAction.id
		case .addOn, .park, .event, .shop, .ride, .show, .pass, .game, .passSelector:
			// These cases only pertain to loading states when no model is provided
			return ""
		}
	}

	var layout: Layout {
		switch self {
		case .park:
			return Layout()
		case .event:
			return Layout(itemHeight: EventItemView.cardHeight)
		case .shop:
			return Layout(itemHeight: 333, itemPaddingMultiplier: 6)
		case .show:
			return Layout(itemHeight: 439)
		case .addOn:
			return Layout(itemHeight: 200)
		case let .ride(.some(modelAction)):
			return Layout(itemHeight: modelAction.model.showDirectionsCta ? 463 : 399, itemPaddingMultiplier: 6)
		case .ride:
			return Layout(itemHeight: 399, itemPaddingMultiplier: 6)
		case .pass:
			return Layout(itemHeight: 770)
		case .passSelector:
			return Layout(itemHeight: 220, itemPaddingMultiplier: 3.5, itemSpacing: 16)
		case .game:
			return Layout(itemHeight: 288, itemPaddingMultiplier: 7)
		}
	}

	@ViewBuilder
	var view: some View {
		switch self {
		case let .addOn(.some(modelAction)):
			AddOnItemView(addOnModelAction: modelAction)
		case let .event(.some(event), isAwayFromPark, action):
			EventItemView(event: event, isAwayFromPark: isAwayFromPark, onViewDetailsTapped: action)
		case let .park(.some(modelAction)):
			ParkItemView(parkModelAction: modelAction)
		case let .shop(.some(modelAction)):
			ShopItemView(shopModelAction: modelAction)
		case let .ride(.some(modelAction)):
			RideItemView(rideModelAction: modelAction)
		case let .show(.some(modelAction)):
			ShowItemView(showModelAction: modelAction)
		case let .pass(.some(modelAction), addToWalletAction, speedyPassEditAction, hasAccessSpeedyLogo, deleteAction):
			PassItemView(
				passModelAction: modelAction,
				addToWalletAction: addToWalletAction,
				speedyPassEditAction: speedyPassEditAction,
				deleteAction: deleteAction,
				hasAccessSpeedyLogo: hasAccessSpeedyLogo
			)
		case let .passSelector(.some(modelAction)):
			PassItemConciseView(passModelAction: modelAction)
		case let .game(.some(modelAction)):
			GameItemView(modelAction: modelAction)
		case .addOn, .pass, .passSelector:
			LoadingImageView()
		case .park, .ride, .show:
			LoadingCardView(size: .large)
		case .shop, .game:
			LoadingCardView(size: .medium)
		case .event:
			LoadingImageView()
		}
	}
}

extension CarouselItem {
	struct ModelActionNavigatable<Model: Identifiable> {
		let model: Model
		let detailsAction: ((Model.ID) -> Void)
		let directionsAction: () -> Void

		var id: Model.ID {
			model.id
		}
	}

	struct ModelAction<Model: Identifiable> {
		let model: Model
		let detailsAction: ((Model.ID) -> Void)

		var id: Model.ID {
			model.id
		}
	}
}

extension CarouselItem {
	struct Layout {
		let itemHeight: CGFloat
		let itemWidth: CGFloat
		let itemSpacing: CGFloat
		let horizontalPadding: CGFloat
		var itemSize: CGSize {
			CGSize(width: itemWidth, height: itemHeight)
		}

		/// Description
		/// - Parameters:
		///   - itemHeight: Height for CarouselItem, and subsequently the CarouselView
		///   - itemPaddingMultiplier: determines width of Item; 2 will fill the screen evenly
		///   - itemSpacing: space between CarouselItems
		///   - horizontalPadding: padding at edges of Carousel (usually the `default` constant)
		init(
			itemHeight: CGFloat = 381,
			itemPaddingMultiplier: Double = 2,
			itemSpacing: CGFloat = Constants.UI.Padding.small,
			horizontalPadding: CGFloat = Constants.UI.Padding.default
		) {
			self.itemHeight = itemHeight
			self.itemWidth = UIScreen.main.bounds.width - horizontalPadding * itemPaddingMultiplier
			self.itemSpacing = itemSpacing
			self.horizontalPadding = horizontalPadding
		}
	}
}

extension CarouselItem: Hashable {
	static func == (lhs: CarouselItem, rhs: CarouselItem) -> Bool {
		lhs.id == rhs.id
	}

	func hash(into hasher: inout Hasher) {
		hasher.combine(id)
	}
}

//
//  RidesComponentView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/1/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct RidesComponentView: View {
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter

	let title: String
	let caption: String
	let rides: [RideUiModel]
	let isLoading: Bool
	let errorMessage: String?
	let isStartBlock: Bool
	let isEndBlock: Bool
	let showSeeAllCTA: Bool
	let viewRideAction: (RideID) -> Void
	let directionsAction: (WayfindingLocation) -> Void
	let reloadAction: () -> Void

	var body: some View {
		VStack(spacing: .zero) {
			headerView

			if let errorMessage {
				errorView(errorMessage: errorMessage)
			} else {
				rideCarouselView
			}
		}
		.homeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock)
	}

	private var headerView: some View {
		HomeSectionHeaderView(
			title: title,
			caption: caption,
			showSeeAllCTA: showSeeAllCTA,
			seeAllCTATag: UiTags.Home().RIDE_SEE_ALL,
			seeAllAction: { parkHomeRouter.setTab(to: .rides) }
		)
	}

	private func errorView(errorMessage: String) -> some View {
		ErrorView(
			errorMessage: errorMessage,
			tryAgainAction: reloadAction
		)
		.padding(Constants.UI.Padding.default)
	}

	private var rideCarouselView: some View {
		CarouselScrollView(
			items: rides.map { ride in
				CarouselItem.ride(
					modelAction: CarouselItem.ModelActionNavigatable(
						model: ride,
						detailsAction: viewRideAction,
						directionsAction: {
							directionsAction((name: ride.name, latitude: ride.location.latitude, longitude: ride.location.longitude, id: ride.id))
						}
					)
				)
			},
			blankItem: .ride(modelAction: nil),
			isLoading: isLoading
		)
	}
}

extension RidesComponentView {
	init(
		component: ParkHomeContent.RidesComponent,
		viewRideAction: @escaping (RideID) -> Void,
		directionsAction: @escaping (WayfindingLocation) -> Void,
		reloadAction: @escaping () -> Void
	) {
		self.init(
			title: component.title,
			caption: component.caption,
			rides: component.rides,
			isLoading: component.inProgress,
			errorMessage: component.errorMessage,
			isStartBlock: component.isStartBlock,
			isEndBlock: component.isEndBlock,
			showSeeAllCTA: component.showSeeAllCta,
			viewRideAction: viewRideAction,
			directionsAction: directionsAction,
			reloadAction: reloadAction
		)
	}
}

struct RidesComponentView_Previews: PreviewProvider {
	static var previews: some View {
		RidesComponentView(
			component: .init(
				id: "",
				isStartBlock: true,
				isEndBlock: true,
				inProgress: true,
				errorMessage: "",
				title: "From Mild to Wild",
				caption: "Rides for everyone",
				showSeeAllCta: true,
				rides: [.mock, .mock]
			),
			viewRideAction: { _ in },
			directionsAction: { _ in },
			reloadAction: {}
		)
	}
}

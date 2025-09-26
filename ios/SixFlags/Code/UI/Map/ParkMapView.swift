//
//  ParkMapView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let recenterButtonSize = CGSize(width: 56, height: 56)
	static let loaderHeight = CGFloat(205)
	static let exitWayFindingViewTopPadding = CGFloat(80)
	static let closeButtonTop = CGFloat(144)
	static let closeButtonTrailing = CGFloat(6)
}

struct ParkMapView: View {
	@StateObject private var viewModel = ViewModel()
	@State private var sheet: Sheet?
	@State private var fullScreenCover: FullScreenCover?

	var body: some View {
		ZStack(alignment: .bottom) {
			ZStack(alignment: .top) {
				WrappedView {
					viewModel.parkMapWebViewContainer.webView
				}
				if viewModel.displayFiltersPill {
					filtersButton
				}
				if viewModel.isWayFindingMode {
					exitWayFindingView
				}
				if viewModel.showRecenterCTA {
					recenterMapView
				}
			}
			if viewModel.inProgress && viewModel.selectedMapLocation == nil {
				loadingView
			} else if let selectedMapLocation = viewModel.selectedMapLocation {
				mapLocationView(for: selectedMapLocation)
					.padding(Constants.UI.Padding.default)
			} else if let errorMessage = viewModel.errorMessage {
				ErrorView(errorMessage: errorMessage)
					.padding(Constants.UI.Padding.default)
			}
		}
		.background(Asset.Colors.white.color)
		.hideNavigationBar()
		.fullScreenCover(item: $fullScreenCover) { $0.destination }
		.sheet(item: $sheet) { $0.destination }
		.onAppear {
			if viewModel.isPdfUrl {
				viewModel.parkMapWebViewContainer.webView.reload()
			}
		}
	}

	private var loadingView: some View {
		ZStack {
			Asset.Colors.white.color
			SpinningLoaderView()
		}
		.frame(height: Layout.loaderHeight)
		.frame(maxWidth: .infinity)
		.roundedCorners()
		.padding(Constants.UI.Padding.default)
	}

	private var filtersButton: some View {
		Button(
			action: {
				viewModel.onCloseLocationViewTapped()
				fullScreenCover = .mapFilter
			}, label: {
				HStack {
					Text(viewModel.filtersPillText)
					Asset.Images.Common.chevronRight.image
				}
			}
		)
		.buttonStyle(SecondaryButtonStyle(size: .small, shouldExpand: false))
		.padding(.vertical, Constants.UI.Padding.small)
		.shadow()
		.accessibilityIdentifier(UiTags.Map().FILTERS_PILL)
	}
	private var exitWayFindingView: some View {
		HStack {
			Spacer()
			NavigationCloseButton(isDarkBackground: true) {
				viewModel.exitWayFindingMode()
			}
			.padding(.top, Layout.closeButtonTop)
			.padding(.trailing, Layout.closeButtonTrailing)
		}
	}
	private var recenterMapView: some View {
		VStack {
			Spacer()
			HStack {
				Spacer()
				Button(
					action: viewModel.onRecenterTapped,
					label: {
						Asset.Images.Common.mapRecenter.image
							.resizable()
							.frame(size: Layout.recenterButtonSize)
					}
				)
				.shadow()
			}
		}
		.padding(Constants.UI.Padding.default)
	}

	@ViewBuilder
	private func mapLocationView(for selectedMapLocation: MapLocationUiModel) -> some View {
		if let selectedMapLocation = selectedMapLocation as? MapLocationViewProtocol {
			MapLocationView(
				selectedMapLocation,
				showWayFindingCTA: viewModel.showWayFindingCTA,
				onViewTapped: {
					switch $0 {
					case .ride(let id):
						sheet = .ride(id: id)
					case .shop(let id):
						sheet = .shop(id: id)
					case .event(let id, let url):
						if let url {
							sheet = .event(id: id, url: url)
						}
					case .restaurant(let id):
						fullScreenCover = .restaurant(id)
					case .unknown:
						break
					}
				},
				onDirectionsTapped: {
					let wayfindingLocation = (
						name: selectedMapLocation.title,
						latitude: selectedMapLocation.location.latitude,
						longitude: selectedMapLocation.location.longitude,
						id: selectedMapLocation.id
					)
//					viewModel.initiateWayfinding(to: wayfindingLocation)
				},
				onCloseTapped: viewModel.onCloseLocationViewTapped
			)
		}
	}
}

extension ParkMapView {
	private enum Sheet: Identifiable {
		case ride(id: RideID)
		case shop(id: ShopID)
		case event(id: EventID, url: URL)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .ride(id: let id):
				RideDetailView(rideID: id, isModal: true)
			case .shop(id: let id):
				ShopDetailView(shopID: id, isModal: true)
			case .event(_, let url):
				SafariView(url: url)
			}
		}

		var id: Int32 {
			switch self {
			case .ride(id: let id):
				return id
			case .shop(id: let id):
				return id
			case .event(let id, _):
				return id
			}
		}
	}

	private enum FullScreenCover: Identifiable {
		case restaurant(RestaurantID)
		case mapFilter

		@ViewBuilder
		var destination: some View {
			switch self {
			case .restaurant(let id):
				RestaurantView(restaurantID: id)
			case .mapFilter:
				ParkMapFiltersView()
			}
		}

		var id: String {
			switch self {
			case .restaurant(let id):
				return id.string
			case .mapFilter:
				return "ParkMapFiltersView"
			}
		}
	}
}

//
//  SelectParkMapView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/21/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let recenterButtonSize = CGSize(width: 56, height: 56)
	static let recenterButtonPadding = EdgeInsets(top: 0, leading: 20, bottom: 40, trailing: 0)
}

struct SelectParkMapView: View {
	@Environment(\.dismiss) private var dismiss
	@StateObject private var viewModel = ViewModel()

	private let buyPassesAction: ((ParkID) -> Void)?
	private var isBuyPassFlow: Bool {
		buyPassesAction != nil
	}

	private var primaryActionText: String {
		isBuyPassFlow
		? Localizable.SelectPark.Action.buyPasses
		: Localizable.AwayFromPark.ParksRow.action
	}

	/// If `onParkSelected` is provided, it is assumed the map selection is being used to select a park
	/// for the Buy Passes flow.
	/// Should other flows be introduced, the UI state (ie CTA labels) will need to be updated.
	/// `onParkSelected` passes the ParkID to the parent view, which will handle navigation logic
	init(buyPassesAction: ((ParkID) -> Void)?) {
		self.buyPassesAction = buyPassesAction
	}

	var body: some View {
		ZStack {
			MapView(
				annotations: viewModel.annotations,
				selectedAnnotation: $viewModel.selectedParkAnnotation,
				shouldSetRegionToUserLocation: $viewModel.shouldSetRegionToUserLocation
			)
			.edgesIgnoringSafeArea(.all)

			overlayView
		}
	}

	private var overlayView: some View {
		VStack(alignment: .leading) {
			NavigationBarView(
				trailingView: {
					NavigationCloseButton() {
						dismiss()
					}
				},
				backgroundColor: .clear
			)
			Spacer()
			if let selectedPark = viewModel.selectedParkAnnotation?.park {
				SelectParkMapItemView(
					park: selectedPark,
					primaryActionText: primaryActionText,
					primaryAction: {
						if let buyPassesAction {
							buyPassesAction(selectedPark.parkId)
						} else {
							viewModel.explorePark(selectedPark: selectedPark)
						}
						dismiss()
					},
					closeAction: {
						withAnimation {
							viewModel.clearSelectedPark()
						}
					}
				)
				.zIndex(1)
				.transition(.opacity.combined(with: .move(edge: .bottom)))
			} else {
				recenterButton
			}
		}
	}

	private var recenterButton: some View {
		Button(
			action: {
				viewModel.shouldSetRegionToUserLocation = true
			},
			label: {
				Image(Asset.Images.Common.mapRecenter.name)
					.resizable()
					.frame(size: Layout.recenterButtonSize)
			}
		)
		.padding(Layout.recenterButtonPadding)
	}
}

struct SelectParkMapView_Previews: PreviewProvider {
	static var previews: some View {
		SelectParkMapView { _ in }
	}
}

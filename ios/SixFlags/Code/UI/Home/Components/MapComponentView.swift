//
//  MapComponentView.swift
//  SixFlags
//
//  Created by Robert Deans on 2/23/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let componentHeight = CGFloat(260)
	static let buttonPadding = Constants.UI.Padding.large
	static let arrowIconSize = CGSize(width: 16, height: 16)
}

struct MapComponentView: View {
	let imageURL: URL?
	let bannerText: String
	let displayOverlay: Bool
	let showMapBanner: Bool
	let isStartBlock: Bool
	let isEndBlock: Bool
	let openMapAction: () -> Void

	@State private var hasDismissedBanner = false

	var body: some View {
		ZStack {
			KFImage(imageURL)
				.placeholder(shouldExpand: false)
				.resizable()
				.scaledToFillContentShape()
				.overlay(displayOverlay ? Asset.Colors.darkBlue.color.opacity(0.70) : .clear)

			VStack {
				if showMapBanner && !hasDismissedBanner {
					mapToastView
				}
				Spacer()
				openMapButton
			}
		}
		.frame(height: Layout.componentHeight)
		.frame(maxWidth: .infinity)
		.homeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock)
	}

	private var mapToastView: some View {
		ToastHeader(
			leadingView: {
				displayOverlay
				? Asset.Images.Home.calendar.image
				: Asset.Images.Home.sparkles.image
			},
			trailingButton: {
				Button(
					action: {
						withAnimation {
							hasDismissedBanner = true
						}
					},
					label: { Image(Asset.Images.Common.close.name) }
				)
			},
			textContentView: { Text(bannerText) }
		)
		.zIndex(1)
		.transition(.opacity)
	}

	private var openMapButton: some View {
		Button(
			action: openMapAction,
			label: {
				HStack {
					Text(Localizable.Action.openMap.uppercased())
						.textStyle(.buttonSmall)
					Asset.Images.Common.forwardArrow.image
						.resizable()
						.frame(size: Layout.arrowIconSize)
				}
			}
		)
		.buttonStyle(
			SecondaryButtonStyle(
				backgroundColor: Asset.Colors.white.color,
				foregroundColor: Asset.Colors.black.color,
				size: .small,
				shouldExpand: false
			)
		)
		.frame(maxWidth: .infinity, alignment: .trailing)
		.padding(Constants.UI.Padding.large)
	}
}

extension MapComponentView {
	init(map mapComponent: ParkHomeContent.MapComponent, openMapAction: @escaping () -> Void) {
		self.init(
			imageURL: URL(string: mapComponent.map.thumbnailUrl),
			bannerText: mapComponent.bannerText,
			displayOverlay: mapComponent.map.type == MapTypeUiModel.static_,
			showMapBanner: mapComponent.showMapBanner,
			isStartBlock: mapComponent.isStartBlock,
			isEndBlock: mapComponent.isEndBlock,
			openMapAction: openMapAction
		)
	}
}

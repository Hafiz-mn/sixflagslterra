//
//  GamingReservationComponentView.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 6/26/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let bannerHeight = CGFloat(92)
	static let iconSize = CGSize(width: 44, height: 44)
}

struct GamingReservationComponentView: View {
	let component: ParkHomeContent.GamingReservationComponent
	let onTap: (Int64) -> Void

	@State private var reservationIndex: Int = .zero

	var body: some View {
		VStack(alignment: .center, spacing: Constants.UI.Padding.small) {
			TabView(selection: $reservationIndex) {
				ForEach(
					Array(component.gamingReservationList.enumerated()),
					id: \.element
				) { index, reservation in
					banner(forReservation: reservation)
						.tag(index)
				}
			}
			.tabViewStyle(.page(indexDisplayMode: .never))
			.frame(height: Layout.bannerHeight)

			if component.gamingReservationList.count > 1 {
				PageIndexView(
					numberOfPages: component.gamingReservationList.count,
					currentIndex: reservationIndex
				)
			}
		}
		.homeComponentModifier(isStartBlock: component.isStartBlock, isEndBlock: component.isEndBlock)
	}

	private func banner(forReservation reservation: GamingReservationUiModel) -> some View {
		ToastHeader(
			leadingView: {
				Asset.Images.Gaming.controller.image
					.resizable()
					.frame(size: Layout.iconSize)
			},
			backgroundColor: Asset.Colors.red.color,
			trailingButton: {
				Button(
					action: {
						onTap(reservation.id)
					},
					label: {
						Text(Localizable.Gaming.TimeSlot.Banner.View.label)
							.textStyle(.header6)
							.foregroundColor(Asset.Colors.white.color)
					}
				)
			},
			textContentView: {
				VStack(alignment: .leading, spacing: .zero) {
					Text(Localizable.Gaming.TimeSlot.Booking.Header.banner)
						.textStyle(.buttonXLarge)

					Text(reservation.captionText)
						.textStyle(.buttonSmall)
						.multilineTextAlignment(.leading)
				}
				.foregroundColor(Asset.Colors.white.color)
				.frame(maxHeight: .infinity, alignment: .center)
			}
		)
	}
}

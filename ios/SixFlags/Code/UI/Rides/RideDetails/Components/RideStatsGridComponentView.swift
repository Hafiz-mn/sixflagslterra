//
//  RideStatsGridComponentView.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 5/5/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let statIconSize = CGSize(width: 24, height: 24)
	static let cardHeight = CGFloat(160)
	static let horizontalSpacing = CGFloat(1)
}

struct RideStatsGridComponentView: View {
	let span: Int
	let stats: [RideStatValue]
	let rideStatus: RideStatusUiModel

	var body: some View {
		statsGrid
			.background(Asset.Colors.navyBlue.color)
	}

	var statsGrid: some View {
		let chunks = stats.chunked(into: span)
		return VStack(spacing: .zero) {
			ForEach(chunks, id: \.hashValue) { rowStats in
				HStack(spacing: Layout.horizontalSpacing) {
					ForEach(rowStats) { rowStat in
						statCard(withStat: rowStat)
					}
				}
			}
		}
	}

	func statCard(withStat stat: RideStatValue) -> some View {
		statCardContent(withStat: stat)
			.homeComponentModifier(isStartBlock: true, isEndBlock: true)
			.accessibilityElement(children: .contain)
			.accessibilityIdentifier(stat.type.accessibilityIdentifier)
	}

	func statCardContent(withStat stat: RideStatValue) -> some View {
		HStack {
			VStack(alignment: .leading) {
				Image(asset: stat.type.icon)
					.resizable()
					.scaledToFit()
					.frame(size: Layout.statIconSize)
					.foregroundColor(rideStatus.associatedColor)

				Spacer()

				Text(stat.label)
					.textStyle(.header6)

				Text(stat.value)
					.textStyle(.buttonXLarge)
					.foregroundColor(rideStatus == .open
									 ? Asset.Colors.darkBlue.color
									 : Asset.Colors.tertiary.color)
			}

			Spacer()
		}
		.padding([.vertical, .horizontal], Constants.UI.Padding.extraLarge)
		.frame(maxWidth: .infinity, alignment: .leading)
		.frame(height: Layout.cardHeight)
	}
}

extension RideStatsGridComponentView {
	init(component: RideDetailContent.StatsGridComponent, rideStatus: RideStatusUiModel) {
		self.init(
			span: Int(component.span),
			stats: component.stats,
			rideStatus: rideStatus
		)
	}
}

struct RideStatsGridComponentView_Previews: PreviewProvider {
	static var previews: some View {
		RideStatsGridComponentView(
			span: 3,
			stats: [
				RideStatValue(type: .elevation, label: "Elevation", value: "116 ft"),
				RideStatValue(type: .topSpeed, label: "Top speed", value: "47 mph"),
				RideStatValue(type: .duration, label: "Duration", value: "1m 48s"),
				RideStatValue(type: .length, label: "Length", value: "935 ft"),
				RideStatValue(type: .introduced, label: "Introduced", value: "1965"),
			],
			rideStatus: .open
		)
	}
}

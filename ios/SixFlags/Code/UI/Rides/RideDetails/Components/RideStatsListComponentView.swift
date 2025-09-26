//
//  RideStatsListComponentView.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 5/4/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let statIconSize = CGSize(width: 24, height: 24)
}

struct RideStatsListComponentView: View {
	let stats: [RideStatValue]
	let rideStatus: RideStatusUiModel

	var body: some View {
		statsList
			.background(Asset.Colors.navyBlue.color)
			.homeComponentModifier(isStartBlock: true, isEndBlock: true)
	}

	var statsList: some View {
		VStack(spacing: 0) {
			ForEach(stats) { stat in
				statCard(withStat: stat)
					.accessibilityElement(children: .contain)
					.accessibilityIdentifier(stat.type.accessibilityIdentifier)

				if stat != stats.last {
					Separator()
						.padding(.horizontal, Constants.UI.Padding.default)
				}
			}
		}
		.background(Color.white)
	}

	func statCard(withStat stat: RideStatValue) -> some View {
		HStack {
			Image(asset: stat.type.icon)
				.resizable()
				.scaledToFit()
				.frame(size: Layout.statIconSize)
				.foregroundColor(rideStatus.associatedColor)

			VStack(alignment: .leading) {
				Text(stat.label)
					.textStyle(.header6)

				Text(stat.value)
					.textStyle(.buttonXLarge)
					.foregroundColor(rideStatus == .open
									 ? Asset.Colors.darkBlue.color
									 : Asset.Colors.tertiary.color)
			}
		}
		.padding([.vertical, .horizontal], Constants.UI.Padding.extraLarge)
		.frame(maxWidth: .infinity, alignment: .leading)
	}
}

extension RideStatsListComponentView {
	init(component: RideDetailContent.StatsListComponent, rideStatus: RideStatusUiModel) {
		self.init(stats: component.stats, rideStatus: rideStatus)
	}
}

extension RideStatValue: Identifiable {}

struct RideStatsListComponentView_Previews: PreviewProvider {
	static var previews: some View {
		RideStatsListComponentView(
			stats: [
				RideStatValue(type: .thrillLevel, label: "Thrill Level", value: "Max"),
				RideStatValue(type: .elevation, label: "Elevation", value: "116 ft"),
				RideStatValue(type: .duration, label: "Duration", value: "1m 48s"),
				RideStatValue(type: .length, label: "Length", value: "935 ft"),
			],
			rideStatus: .open
		)
	}
}

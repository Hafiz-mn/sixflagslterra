//
//  BuyTicketsComponentView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let height = CGFloat(277)
	static let subtitleOpacity = CGFloat(0.8)
	static let textSpacing = Constants.UI.Padding.small
	static let titleTextSize = CGFloat(24)
	static let bannerTitleTextSize = CGFloat(20)
}

struct BuyTicketsComponentView: View {
	let isStartBlock: Bool
	let isEndBlock: Bool
	let onTapped: () -> Void

	var body: some View {
		Button(
			action: {
				onTapped()
			},
			label: {
				VStack(alignment: .leading, spacing: Layout.textSpacing) {
					Text(Localizable.AwayFromPark.TicketBlockContent.title)
						.font(.custom(TextStyle.FontName.semiBold.rawValue, size: Layout.bannerTitleTextSize))
						.foregroundColor(Asset.Colors.white.color)
						.multilineTextAlignment(.leading)
						.padding(.top, Constants.UI.Padding.default)
					HStack(spacing: .zero) {
						Text(Localizable.AwayFromPark.TicketBlockContent.caption)
							.textStyle(.buttonLarge)
							.opacity(Layout.subtitleOpacity)
						Image(Asset.Images.Common.chevronRight.name)
					}
					.foregroundColor(Asset.Colors.white.color)
					Spacer()
				}
				.padding(Constants.UI.Padding.default)
				.frame(maxWidth: .infinity, alignment: .topLeading)
				.frame(height: Layout.height)
				.background(
					Image(Asset.Images.Home.buyTickets.name)
						.resizable()
						.aspectRatio(contentMode: .fit)
						.cornerRadius(Constants.UI.cornerRadius)
				)
				.cornerRadius(Constants.UI.cornerRadius)
			}
		)
		.accessibilityElement(children: .ignore)
		.accessibilityIdentifier(UiTags.Home().ALL_TICKETS_PASSES)
		.padding([.leading, .trailing], Constants.UI.Padding.default)
		.homeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock)
	}
}

extension BuyTicketsComponentView {
	init(ticketPass: AwayFromParkContent.TicketPassComponent, onTapped: @escaping () -> Void) {
		self.init(
			isStartBlock: ticketPass.isStartBlock,
			isEndBlock: ticketPass.isEndBlock,
			onTapped: onTapped
		)
	}

	init(component: ParkHomeContent.TicketPassComponent, onTapped: @escaping () -> Void) {
		self.init(
			isStartBlock: component.isStartBlock,
			isEndBlock: component.isEndBlock,
			onTapped: onTapped
		)
	}
}

struct BuyTicketsView_Previews: PreviewProvider {
	static var previews: some View {
		BuyTicketsComponentView(
			ticketPass: .init(
				id: "1",
				isStartBlock: true,
				isEndBlock: true
			),
			onTapped: {}
		)
	}
}

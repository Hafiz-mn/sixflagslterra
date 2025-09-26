//
//  MyPassesComponentView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let textSpacing = CGFloat(6)
	static let titleSpacing = CGFloat(10)
	static let passCountIconSize = CGSize(width: 26, height: 26)
	static let captionOpacity = CGFloat(0.6)
	static let ticketIconSize = CGSize(width: 40, height: 40)
	static let sparklesIconSize = CGSize(width: 22, height: 22)
	static let contentPadding = EdgeInsets(top: 16, leading: 20, bottom: 16, trailing: 20)
}

struct MyPassesComponentView: View {
	let passCount: Int32
	let isStartBlock: Bool
	let isEndBlock: Bool
	let upgradePassURL: String
	let viewPassesAction: () -> Void
	let upgradePassesAction: (URL) -> Void
	let buyAnotherPassAction: () -> Void

	var body: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			myPassesButton
			// TODO: Uncomment once the upgrade passes feature is ready to deploy
//			upgradePassesCard
//			buyAnotherPassButton
//				.padding(.top, Constants.UI.Padding.small)
		}
		.foregroundColor(Asset.Colors.white.color)
		.padding(Constants.UI.Padding.default)
		.homeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock)
	}

	private var myPassesButton: some View {
		Button(
			action: viewPassesAction,
			label: {
				HStack(alignment: .center, spacing: Constants.UI.Padding.large) {
					Image(Asset.Images.Common.ticket.name)
						.resizable()
						.frame(size: Layout.ticketIconSize)

					VStack(alignment: .leading, spacing: Layout.textSpacing) {
						HStack(alignment: .center, spacing: Layout.titleSpacing) {
							Text(Localizable.AwayFromPark.MyPassesContent.title)
								.textStyle(.header5)

							ZStack(alignment: .center) {
								Circle()
									.fill(Asset.Colors.darkBlue.color)

								Text("\(passCount)")
									.textStyle(.buttonXLarge)
									.foregroundColor(Asset.Colors.white.color)
							}
							.frame(size: Layout.passCountIconSize)
						}

						Text(Localizable.AwayFromPark.MyPassesContent.caption)
							.textStyle(.bodySemiBold)
							.opacity(Layout.captionOpacity)
					}

					Spacer()

					Image(Asset.Images.Common.chevronRight.name)
						.resizable()
						.frame(size: Constants.UI.buttonIconSize)
				}
			}
		)
		.padding(Layout.contentPadding)
		.background(Asset.Colors.navyBlue.color)
		.cornerRadius(Constants.UI.cornerRadius)
		.accessibilityElement(children: .ignore)
		.accessibilityIdentifier(UiTags.Home().MY_PASSES)
	}

	private var upgradePassesCard: some View {
		VStack(spacing: Constants.UI.Padding.large) {
			Image(Asset.Images.Passes.upgradeIcons.name)
				.padding(-Constants.UI.Padding.small)

			VStack(spacing: Constants.UI.Padding.small) {
				Text(Localizable.Home.UpgradePass.title)
					.textStyle(.subtitle5)

				Text(Localizable.Home.UpgradePass.caption)
					.textStyle(.smallBody)
					.multilineTextAlignment(.center)
					.padding(.horizontal, Constants.UI.Padding.large)
			}

			Button(
				action: {
					if let url = URL(string: upgradePassURL) {
						upgradePassesAction(url)
					}
				},
				label: {
					HStack {
						Image(Asset.Images.Home.sparkles.name)
							.resizable()
							.frame(size: Layout.sparklesIconSize)

						Text(Localizable.Home.UpgradePass.cta)
					}
				}
			)
			.buttonStyle(TertiaryButtonStyle(size: .large, shouldExpand: true))
		}
		.padding(Constants.UI.Padding.default)
		.background(Asset.Colors.purple.color)
		.cornerRadius(Constants.UI.cornerRadius)
	}

	private var buyAnotherPassButton: some View {
		Button(
			action: buyAnotherPassAction,
			label: {
				HStack {
					Image(Asset.Images.Common.ticket.name)
						.resizable()
						.frame(size: Constants.UI.buttonIconSize)

					Text(Localizable.Home.BuyAnotherPass.cta)
						.textStyle(.buttonXLarge)
				}
			}
		)
		.buttonStyle(PrimaryButtonStyle())
	}
}

extension MyPassesComponentView {
	init(
		passes: AwayFromParkContent.MyPassesComponent,
		viewPassesAction: @escaping () -> Void,
		upgradePassesAction: @escaping (URL) -> Void,
		buyAnotherPassAction: @escaping () -> Void
	) {
		self.init(
			passCount: passes.passCount,
			isStartBlock: passes.isStartBlock,
			isEndBlock: passes.isEndBlock,
			upgradePassURL: passes.upgradePassUrl,
			viewPassesAction: viewPassesAction,
			upgradePassesAction: upgradePassesAction,
			buyAnotherPassAction: buyAnotherPassAction
		)
	}

	init(
		passes: ParkHomeContent.MyPassesComponent,
		viewPassesAction: @escaping () -> Void,
		upgradePassesAction: @escaping (URL) -> Void,
		buyAnotherPassAction: @escaping () -> Void
	) {
		self.init(
			passCount: passes.passCount,
			isStartBlock: passes.isStartBlock,
			isEndBlock: passes.isEndBlock,
			upgradePassURL: passes.upgradePassUrl,
			viewPassesAction: viewPassesAction,
			upgradePassesAction: upgradePassesAction,
			buyAnotherPassAction: buyAnotherPassAction
		)
	}
}

struct MyPassesView_Previews: PreviewProvider {
	static var previews: some View {
		MyPassesComponentView(
			passCount: 6,
			isStartBlock: false,
			isEndBlock: true,
			upgradePassURL: "",
			viewPassesAction: {},
			upgradePassesAction: { _ in },
			buyAnotherPassAction: {}
		)
	}
}

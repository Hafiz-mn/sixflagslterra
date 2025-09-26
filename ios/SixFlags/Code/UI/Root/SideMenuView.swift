//
//  SideMenuView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/22/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let separatorOpacity = CGFloat(0.2)
	static let sideMenuPadding = EdgeInsets(
		top: Constants.UI.Padding.large,
		leading: Constants.UI.Padding.default,
		bottom: Constants.UI.Padding.small,
		trailing: 30
	)
	static let sideMenuFooterSpacing = CGFloat(32)
}

struct SideMenuView: View {
	let items: [NavDrawerUiModel]
	let privacyPolicyURL: URL?
	let termsOfUseURL: URL?
	let feedbackURL: URL?
	let showAwayFromParkAction: () -> Void
	let selectParkAction: (ParkID) -> Void
	let seeAllParksAction: () -> Void
	let buyPassesAction: () -> Void
	@State private var safariView: SafariView?

	var body: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.extraLarge) {
			ForEach(Array(items.enumerated()), id: \.element) { index, item in
				itemView(item: item)
				if index < items.count - 1 {
					separator
				}
			}

			Text(Bundle.main.releaseVersionNumberPretty ?? "")
				.textStyle(.buttonSmall)
				.foregroundColor(Asset.Colors.white.color)

			Spacer()

			footerView
		}
		.padding(Layout.sideMenuPadding)
		.background(Asset.Colors.navyBlue.color)
		.accessibilityElement(children: .contain)
		.accessibilityIdentifier(UiTags.HamburgerMenu().MENU)
		.sheet(item: $safariView) { $0 }
	}

	@ViewBuilder
	private func itemView(item: NavDrawerUiModel) -> some View {
		switch item.destination {
		case .awayFromPark:
			Button(
				action: showAwayFromParkAction,
				label: {
					titleView(item: item)
				}
			)
			.accessibilityIdentifier(UiTags.Common().BACK_BUTTON)
		case .selectPark:
			Button(
				action: seeAllParksAction,
				label: {
					titleView(item: item)
				}
			)
			.accessibilityIdentifier(UiTags.HamburgerMenu().SEE_ALL_PARKS)
		case .none:
			titleView(item: item)

			ForEach(item.subItems, id: \.self) { subItem in
				myParksItemView(subItem: subItem)
			}
		default:
			EmptyView()
		}
	}

	@ViewBuilder
	private func myParksItemView(subItem: NavDrawerSubItem) -> some View {
		Group {
			switch subItem.type {
			case .empty(let text):
				Text(text)
					.textStyle(.buttonSmall)
					.foregroundColor(Asset.Colors.white.color)
				separator
			case .park(let parkID, let parkName, let captionText):
				VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
					Button(
						action: {
							selectParkAction(parkID)
						},
						label: {
							VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
								Text(parkName)
									.textStyle(.buttonXLarge)
									.foregroundColor(Asset.Colors.white.color)
									.accessibilityIdentifier(UiTags.HamburgerMenu().PARK_NAME)
								Label(captionText, image: Asset.Images.Home.Tab.passes.name)
									.textStyle(.smallBody)
									.foregroundColor(Asset.Colors.lightBlue.color)
							}
						}
					)

					separator
				}
			case .action(let text):
				Button(
					text,
					action: buyPassesAction
				)
				.buttonStyle(SecondaryButtonStyle())
				.accessibilityIdentifier(UiTags.HamburgerMenu().BUY_PASSES)
			case .unknown:
				EmptyView()
			}
		}
		.padding(.leading, Constants.UI.buttonIconSize.width + Constants.UI.Padding.large)
	}

	private func titleView(item: NavDrawerUiModel) -> some View {
		HStack(spacing: Constants.UI.Padding.large) {
			item.icon.image
				.resizable()
				.frame(size: Constants.UI.buttonIconSize)
				.foregroundColor(Asset.Colors.lightBlue.color)
			Text(item.title)
				.textStyle(.header5)
				.foregroundColor(Asset.Colors.white.color)
			Spacer()
		}
	}

	private var separator: some View {
		Separator()
			.opacity(Layout.separatorOpacity)
	}

	private var footerView: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.extraLarge) {
			if let feedbackURL {
				Button(Localizable.NavDrawer.GiveFeedback.label) {
					safariView = SafariView(url: feedbackURL)
				}
				.buttonStyle(SecondaryButtonStyle(size: .small, shouldExpand: false))
			}

			HStack(spacing: Layout.sideMenuFooterSpacing) {
				if let privacyPolicyURL {
					Button(
						action: {
							safariView = SafariView(url: privacyPolicyURL)
						},
						label: {
							Text(Localizable.NavDrawer.PrivacyPolicy.label)
								.textStyle(.buttonSmall)
						}
					)
				}

				if let termsOfUseURL {
					Button(
						action: {
							safariView = SafariView(url: termsOfUseURL)
						},
						label: {
							Text(Localizable.NavDrawer.TermsOfUse.label)
								.textStyle(.buttonSmall)
						}
					)
				}
			}
			.foregroundColor(Asset.Colors.white.color)
		}
	}
}

extension NavDrawerItemIcon {
	fileprivate var image: Image {
		switch self {
		case .backIcon:
			return Asset.Images.Common.back.image
		case .ticket:
			return Asset.Images.Home.Tab.passes.image
		case .location:
			return Asset.Images.Common.mapPinRounded.image
		case .exclamation:
			return Asset.Images.Home.Button.exclamation.image
		default:
			return Asset.Images.Common.back.image
		}
	}
}

extension NavDrawerSubItem {
	fileprivate var type: SubItemType {
		if let empty = self as? NavDrawerSubItem.Empty {
			return .empty(text: empty.text)
		} else if let park = self as? NavDrawerSubItem.Park {
			return .park(parkID: park.parkId, parkName: park.parkName, captionText: park.captionText)
		} else if let action = self as? NavDrawerSubItem.Action {
			return .action(text: action.text)
		} else {
			LogWarning("Unknown NavDrawerSubItem: \(self)")
			return .unknown(type: self)
		}
	}

	fileprivate enum SubItemType {
		case empty(text: String)
		case park(parkID: ParkID, parkName: String, captionText: String)
		case action(text: String)
		case unknown(type: NavDrawerSubItem)
	}
}

struct SideMenuView_Previews: PreviewProvider {
	static var previews: some View {
		SideMenuView(
			items: [
				.init(
					title: "Six Flags Home",
					icon: .backIcon,
					destination: .awayFromPark,
					subItems: []
				),
				.init(
					title: "My Parks",
					icon: .ticket,
					destination: .none,
					subItems: [
						.Park(parkId: 1, parkName: "Six Flags America", captionText: "2 Passes"),
						.Park(parkId: 2, parkName: "Six Flags Over Texas", captionText: "2 Passes"),
						.Action(text: "Buy More Passes"),
					]
				),
				.init(
					title: "See All Parks",
					icon: .location,
					destination: .none,
					subItems: []
				),
			],
			privacyPolicyURL: nil,
			termsOfUseURL: nil,
			feedbackURL: nil,
			showAwayFromParkAction: {},
			selectParkAction: { _ in },
			seeAllParksAction: {},
			buyPassesAction: {}
		)
	}
}

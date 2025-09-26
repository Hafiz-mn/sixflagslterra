//
//  FooterComponentView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let verticalSpacing = Constants.UI.Padding.large
	static let textSpacing = CGFloat(2.5)
	static let iconSize = CGSize(width: 40, height: 40)
	static let iconImagePadding = CGFloat(15)
	static let iconVerticalPadding = CGFloat(18)
	static let buttonSpacing = CGFloat(14)
	static let bottomPadding = CGFloat(40)
}

struct FooterComponentView: View {
	let isStartBlock: Bool
	let isEndBlock: Bool
	let accessibilityLinks: AccessibilityLinks
	let openLinkAction: (URL) -> Void

	var body: some View {
		VStack(spacing: .zero) {
			if let url = URL(string: accessibilityLinks.accessibilityGuideUrl ?? "") {
				accessibilityView(withGuideURL: url)
					.accessibilityElement(children: .contain)
					.accessibilityIdentifier(UiTags.Accessibility().ACCESSIBILITY_CARD)
			}
			planYourVisitComponentView(withLinks: accessibilityLinks.parkVisitLinks)
		}
		.homeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock)
	}
}

// MARK: - AccessibilityView
extension FooterComponentView {
	private func accessibilityView(withGuideURL url: URL) -> some View {
		VStack(alignment: .leading, spacing: Layout.verticalSpacing) {
			titleView
			iconsRow
			viewGuideButton(withURL: url)
		}
		.padding(Constants.UI.Padding.default)
		.background(Asset.Colors.tertiaryLight.color)
		.cornerRadius(Constants.UI.cornerRadius)
		.padding(Constants.UI.Padding.default)
		.background(Asset.Colors.white.color)
	}

	private var titleView: some View {
		VStack(alignment: .leading, spacing: Layout.textSpacing) {
			Text(Localizable.AwayFromPark.AccessibilityContent.title)
				.textStyle(.header5)

			Text(Localizable.AwayFromPark.AccessibilityContent.caption)
				.textStyle(.bodySemiBold)
		}
		.foregroundColor(Asset.Colors.black.color)
	}

	private var iconsRow: some View {
		HStack(alignment: .center, spacing: .zero) {
			iconView(
				imageName: Asset.Images.Home.reading.name,
				paddingEdge: .top
			)
			iconView(
				imageName: Asset.Images.Home.accessibility.name,
				paddingEdge: .bottom
			)
			iconView(
				imageName: Asset.Images.Home.vision.name,
				paddingEdge: .top
			)
			iconView(
				imageName: Asset.Images.Home.hearing.name,
				paddingEdge: .bottom
			)
		}
	}

	private func iconView(imageName: String, paddingEdge: Edge.Set) -> some View {
		Image(imageName)
			.resizable()
			.frame(size: Layout.iconSize)
			.padding(Layout.iconImagePadding)
			.background(Asset.Colors.white.color)
			.cornerRadius(Constants.UI.cornerRadius)
			.padding(paddingEdge, Layout.iconVerticalPadding)
			.frame(maxWidth: .infinity)
	}

	private func viewGuideButton(withURL url: URL) -> some View {
		Button(
			action: {
				AnalyticsManager.Events.ParkHome.accessibilityGuideIntent.log()
				openLinkAction(url)
			}, label: {
				Text(Localizable.AwayFromPark.Accessibility.action)
			}
		)
		.buttonStyle(PrimaryButtonStyle())
		.accessibilityIdentifier(UiTags.Accessibility().VIEW_ACCESSIBILITY_GUIDE)
	}
}

// MARK: - PlanYourVisitView
extension FooterComponentView {
	private func planYourVisitComponentView(withLinks links: [ParkVisitLink]) -> some View {
		VStack {
			HomeSectionHeaderView(
				title: Localizable.AwayFromPark.PlanVisitContent.header,
				caption: Localizable.AwayFromPark.PlanVisitContent.caption
			)
			VStack(spacing: Layout.buttonSpacing) {
				ForEach(links) { link in
					if let url = URL(string: link.url) {
						Button(
							action: {
								AnalyticsManager.Events.ParkHome.parkLinkIntent(link: link).log()
								openLinkAction(url)
							},
							label: {
								Text(link.labelText)
							}
						)
						.buttonStyle(SecondaryButtonStyle())
						.accessibilityIdentifier(link.tag)
					}
				}
			}
			.padding(.horizontal, Constants.UI.Padding.default)
		}
		.padding(.bottom, Layout.bottomPadding)
		.background(Asset.Colors.white.color)
	}
}

extension FooterComponentView {
	init(
		component: ParkHomeContent.FooterComponent,
		accessibilityLinks: AccessibilityLinks,
		openLinkAction: @escaping (URL) -> Void
	) {
		self.init(
			isStartBlock: component.isStartBlock,
			isEndBlock: component.isEndBlock,
			accessibilityLinks: accessibilityLinks,
			openLinkAction: openLinkAction
		)
	}

	init(
		component: AwayFromParkContent.FooterComponent,
		accessibilityLinks: AccessibilityLinks,
		openLinkAction: @escaping (URL) -> Void
	) {
		self.init(
			isStartBlock: component.isStartBlock,
			isEndBlock: component.isEndBlock,
			accessibilityLinks: accessibilityLinks,
			openLinkAction: openLinkAction
		)
	}
}

struct FooterComponentView_Previews: PreviewProvider {
	static var previews: some View {
		FooterComponentView(
			isStartBlock: true,
			isEndBlock: true,
			accessibilityLinks: .mock,
			openLinkAction: { _ in }
		)
	}
}

extension ParkVisitLink: Identifiable {}

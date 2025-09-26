//
//  ExploreParkComponentView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/1/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let categoryCardHeight = CGFloat(196)
	static let categoryTitleSpacing = CGFloat(5)
	static let opacity = CGFloat(0.25)
	static let iconSize = CGSize(width: 70, height: 70)
	static let itemSize = CGSize(width: 100, height: 100)
}

struct ExploreParkComponentView: View {
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter

	let onThrillTapped: () -> Void
	let onFamilyTapped: () -> Void
	let onEventsTapped: () -> Void
	let onMoreFunTapped: () -> Void

	let isStartBlock: Bool
	let isEndBlock: Bool

	var body: some View {
		VStack(spacing: .zero) {
			HomeSectionHeaderView(
				title: Localizable.Home.ExploreParkContent.title,
				caption: Localizable.Home.ExploreParkContent.caption
			)
			verticalCategoriesView
			horizontalItemsView
		}
		.padding(.bottom, Constants.UI.Padding.default)
		.homeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock)
	}

	private var verticalCategoriesView: some View {
		let allCategories = [
			RideCategory(onThrillTapped: onThrillTapped),
			RideCategory(onFamilyTapped: onFamilyTapped),
		]
		return VStack(spacing: Constants.UI.Padding.default) {
			ForEach(allCategories) {
				categoryView(for: $0)
			}
		}
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	private func categoryView(for category: RideCategory) -> some View {
		Button(
			action: category.onTapped,
			label: {
				VStack(spacing: Constants.UI.Padding.default) {
					ZStack(alignment: .topLeading) {
						category.backgroundColor.opacity(Layout.opacity)
						category.image
							.resizable()
						VStack(spacing: Layout.categoryTitleSpacing) {
							HStack(spacing: .zero) {
								Text(category.title)
									.textStyle(.header5)
									.multilineTextAlignment(.leading)
								Image(Asset.Images.Common.chevronRight.name)
							}
							.frame(maxWidth: .infinity, alignment: .leading)
							Text(category.caption)
								.textStyle(.bodySemiBold)
								.multilineTextAlignment(.leading)
								.frame(maxWidth: .infinity, alignment: .leading)
						}
						.foregroundColor(category.foregroundColor)
						.padding([.leading, .top], Constants.UI.Padding.default)
					}
					.cornerRadius(Constants.UI.cornerRadius)
				}
				.frame(height: Layout.categoryCardHeight)
			}
		)
		.accessibilityIdentifier(category.tag)
	}

	private var horizontalItemsView: some View {
		let allItems = [
			Item(onEventsTapped: onEventsTapped),
			Item(onDiningTapped: { parkHomeRouter.setTab(to: .dining) }),
			Item(onMoreFunTapped: onMoreFunTapped),
		]
		return HStack(spacing: Constants.UI.Padding.default) {
			ForEach(allItems) {
				itemView(for: $0)
			}
		}
		.padding(Constants.UI.Padding.default)
	}

	private func itemView(for item: Item) -> some View {
		Button(
			action: item.onTapped,
			label: {
				VStack(spacing: Constants.UI.Padding.default) {
					item.image
						.resizable()
						.scaledToFit()
						.frame(size: Layout.iconSize)
						.frame(size: Layout.itemSize)
						.background(item.color.opacity(Layout.opacity))
						.cornerRadius(Constants.UI.cornerRadius)
					Text(item.title)
						.textStyle(.subtitle5)
						.foregroundColor(Asset.Colors.black.color)
				}
			}
		)
	}
}

extension ExploreParkComponentView {
	init(
		component: ParkHomeContent.ExploreParkComponent,
		onThrillTapped: @escaping (() -> Void),
		onFamilyTapped: @escaping (() -> Void),
		onEventsTapped: @escaping (() -> Void),
		onMoreFunTapped: @escaping (() -> Void)
	) {
		self.init(
			onThrillTapped: onThrillTapped,
			onFamilyTapped: onFamilyTapped,
			onEventsTapped: onEventsTapped,
			onMoreFunTapped: onMoreFunTapped,
			isStartBlock: component.isStartBlock,
			isEndBlock: component.isEndBlock
		)
	}
}

extension ExploreParkComponentView {
	fileprivate struct Item: Identifiable {
		let title: String
		let image: Image
		let color: Color
		let onTapped:() -> Void

		var id: String {
			title
		}
	}
}

extension ExploreParkComponentView.Item {
	init(onEventsTapped: @escaping () -> Void) {
		self.init(
			title: Localizable.Home.ExploreParkEvents.title,
			image: Asset.Images.Home.events.image,
			color: Asset.Colors.blue.color,
			onTapped: onEventsTapped
		)
	}

	init(onDiningTapped: @escaping () -> Void) {
		self.init(
			title: Localizable.Home.ExploreParkDining.title,
			image: Asset.Images.Home.dining.image,
			color: Asset.Colors.green.color,
			onTapped: onDiningTapped
		)
	}

	init(onMoreFunTapped: @escaping () -> Void) {
		self.init(
			title: Localizable.Home.ExploreParkShows.title,
			image: Asset.Images.Home.shows.image,
			color: Asset.Colors.purple.color,
			onTapped: onMoreFunTapped
		)
	}
}

extension ExploreParkComponentView {
	fileprivate struct RideCategory: Identifiable {
		let title: String
		let caption: String
		let image: Image
		let backgroundColor: Color
		let foregroundColor: Color
		let tag: String
		let onTapped: () -> Void
		var id: String {
			self.title
		}
	}
}

extension ExploreParkComponentView.RideCategory {
	init(onThrillTapped: @escaping () -> Void) {
		self.init(
			title: Localizable.Home.ExploreParkThrillRides.title,
			caption: Localizable.Home.ExploreParkThrillRides.caption,
			image: Asset.Images.Home.thrillRides.image,
			backgroundColor: Asset.Colors.blue.color,
			foregroundColor: Asset.Colors.navyBlue.color,
			tag: UiTags.Home().THRILL_RIDES,
			onTapped: onThrillTapped
		)
	}

	init(onFamilyTapped: @escaping () -> Void) {
		self.init(
			title: Localizable.Home.ExploreParkFamilyRides.title,
			caption: Localizable.Home.ExploreParkFamilyRides.caption,
			image: Asset.Images.Home.familyRides.image,
			backgroundColor: Asset.Colors.orange.color,
			foregroundColor: Asset.Colors.brown.color,
			tag: UiTags.Home().FAMILY_RIDES,
			onTapped: onFamilyTapped
		)
	}
}

struct ExploreParkComponentView_Previews: PreviewProvider {
	static var previews: some View {
		ZStack {
			Asset.Colors.navyBlue.color.ignoresSafeArea()
			ExploreParkComponentView(
				component: .mock,
				onThrillTapped: {},
				onFamilyTapped: {},
				onEventsTapped: {},
				onMoreFunTapped: {}
			)
		}
	}
}

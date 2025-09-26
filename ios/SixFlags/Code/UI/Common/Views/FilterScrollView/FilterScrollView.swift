//
//  FilterScrollView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/8/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct FilterScrollView<FilterItem: Identifiable & FilterItemProtocol>: View {
	let filterItems: [FilterItem]
	let shouldDimUnselected: Bool
	let onFilterTapped: (FilterItem) -> Void
	let isScrollable: Bool

	init(
		filterItems: [FilterItem],
		shouldDimUnselected: Bool,
		onFilterTapped: @escaping (FilterItem) -> Void,
		isScrollable: Bool = true
	) {
		self.filterItems = filterItems
		self.shouldDimUnselected = shouldDimUnselected
		self.onFilterTapped = onFilterTapped
		self.isScrollable = isScrollable
	}

	var body: some View {
		if isScrollable {
			ScrollView(.horizontal, showsIndicators: false) {
				filterItemsView
			}
		} else {
			filterItemsView
		}
	}

	private var filterItemsView: some View {
		HStack(spacing: filterItems.first?.spacing ?? Constants.UI.Padding.small) {
			ForEach(filterItems) {
				filterItemView(filter: $0)
					.opacity(shouldDimUnselected ? ($0.isSelected ? 1 : 0.5) : 1)
			}
		}
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	private func filterItemView(filter: FilterItem) -> some View {
		Button(
			action: {
				onFilterTapped(filter)
			},
			label: {
				filter.itemView
			}
		)
	}
}

struct FilterScrollView_Previews: PreviewProvider {
	static var previews: some View {
		FilterScrollView(
			filterItems: [
				MyPassesFilterUiModel(id: .all, text: "All", isSelected: true),
				.init(id: .all, text: "All", isSelected: true),
				.init(id: .season, text: "Season", isSelected: false),
				.init(id: .day, text: "Day", isSelected: false),
			],
			shouldDimUnselected: false,
			onFilterTapped: { _ in }
		)

		FilterScrollView(
			filterItems: [
				RideTypeFilterUiModel(type: .family, label: "Family", isSelected: false),
				.init(type: .thrill, label: "Thrill", isSelected: false),
				.init(type: .kids, label: "Kids", isSelected: false),
			],
			shouldDimUnselected: true,
			onFilterTapped: { _ in }
		)
	}
}

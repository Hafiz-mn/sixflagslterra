//
//  ParkMapFiltersView.swift
//  SixFlags
//
//  Created by Robert Deans on 4/13/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let filterRowHeight = CGFloat(64)
	static let filterHeaderSpacing = CGFloat(12)
	static let filterChildLeadPadding = CGFloat(30)
}

struct ParkMapFiltersView: View {
	@Environment(\.dismiss) private var dismiss

	private let viewModel = ViewModelProvider.shared.getFiltersViewModel()
	@ObservedObject private var state: StateObserver<FiltersState, FiltersAction>

	init() {
		state = StateObserver(viewModel)
	}

	var body: some View {
		VStack(spacing: .zero) {
			HStack {
				Text(Localizable.Filters.ShowMe.label)
					.textStyle(.header5)
					.foregroundColor(Asset.Colors.navyBlue.color)
					.padding(.bottom, Constants.UI.Padding.default)
				Spacer()
				Button(
					Localizable.Action.cancel,
					action: { dismiss() }
				)
				.buttonStyle(TextButtonStyle())
				.accessibilityIdentifier(UiTags.Filters().FILTER_CANCEL)
			}
			.padding([.top, .horizontal], Constants.UI.Padding.default)

			ScrollView {
				VStack(spacing: .zero) {
					ForEach(state.value.filters) { filter in
						ParkMapFilterSectionView(filter: filter) { filterID in
							viewModel.onViewAction(action: .ToggleFilter(filterId: filterID))
						}
					}
				}
				.padding(.horizontal, Constants.UI.Padding.default)
			}
			Button(
				Localizable.Filters.ApplyButton.label,
				action: {
					viewModel.onViewAction(action: .ApplyFilters())
					dismiss()
				}
			)
			.buttonStyle(PrimaryButtonStyle())
			.padding(.top, Constants.UI.Padding.default)
			.padding(Constants.UI.Padding.default)
			.accessibilityIdentifier(UiTags.Filters().FILTER_APPLY)
		}
	}
}

extension ParkMapFiltersView {
	private struct ParkMapFilterSectionView: View {
		let filter: FilterUiModel
		let onFilterTapped: (FilterID) -> Void

		@State private var isExpanded = true
		@State private var childViewHeight = CGFloat(0)

		var body: some View {
			VStack(spacing: .zero) {
				filterItemView(for: filter, isChild: false)
				VStack(spacing: .zero) {
					ForEach(filter.children) {
						filterItemView(for: $0, isChild: true)
							.padding(.leading, Layout.filterChildLeadPadding)
					}
				}
				.background(
					GeometryReader { proxy in
						Color.clear.preference(
							key: FramePreferenceKey.self,
							value: proxy.frame(in: .global)
						)
					}
				)
				.onPreferenceChange(FramePreferenceKey.self) {
					childViewHeight = $0.height
				}
				.frame(height: isExpanded ? childViewHeight : 0, alignment: .top)
				.clipped()
				.transition(.move(edge: .bottom))
			}
		}

		private func filterItemView(for filter: FilterUiModel, isChild: Bool) -> some View {
			VStack(spacing: .zero) {
				HStack(spacing: Layout.filterHeaderSpacing) {
					SelectorButton(type: .multi, selectedState: filter.isSelected) {
						onFilterTapped(filter.id)
					}
					.accessibilityIdentifier(UiTags.Filters().FILTER_CHECK_BOX)

					Text(filter.name)
						.textStyle(isChild ? .bodySemiBold : .subtitle5)
						.accessibilityIdentifier(UiTags.Filters().FILTER_NAME)

					Spacer()

					if !filter.children.isEmpty {
						Button(
							action: {
								withAnimation {
									isExpanded.toggle()
								}
							},
							label: {
								Asset.Images.Common.chevronDown.image
									.resizable()
									.frame(size: Constants.UI.buttonIconSize)
									.rotationEffect(isExpanded ? .degrees(-180) : .degrees(0))
							}
						)
					}
				}
				.frame(height: Layout.filterRowHeight)
				Separator()
					.padding(.horizontal, -Constants.UI.Padding.default)
			}
		}
	}
}

extension FilterUiModel: Identifiable {}

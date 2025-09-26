//
//  FilterItemProtocol.swift
//  SixFlags
//
//  Created by Robert Deans on 3/9/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

typealias FilterViewColors = (background: Color, foreground: Color)

protocol FilterItemProtocol {
	var isSelected: Bool { get }
	var selectedColors: FilterViewColors { get }
	var unselectedColors: FilterViewColors { get }
	var spacing: CGFloat { get }
	var itemView: AnyView { get }
}

extension FilterItemProtocol {
	var backgroundColor: Color {
		isSelected ? selectedColors.background : unselectedColors.background
	}

	var foregroundColor: Color {
		isSelected ? selectedColors.foreground : unselectedColors.foreground
	}
}

extension MyPassesFilterUiModel: FilterItemProtocol, Identifiable {
	var itemView: AnyView {
		AnyView(
			Text(text)
				.textStyle(.body)
				.padding(.vertical, Constants.UI.Padding.small)
				.padding(.horizontal, Constants.UI.Padding.large)
				.foregroundColor(foregroundColor)
				.background(backgroundColor)
				.cornerRadius()
				.accessibilityIdentifier(isSelected ? UiTags.Common().FILTER_SELECTED : UiTags.Common().FILTER)
		)
	}

	var selectedColors: FilterViewColors {
		(Asset.Colors.navyBlue.color, Asset.Colors.white.color)
	}

	var unselectedColors: FilterViewColors {
		(Asset.Colors.tertiaryLight.color, Asset.Colors.navyBlue.color)
	}

	var spacing: CGFloat {
		Constants.UI.Padding.small
	}
}

extension CuisineFilterUiModel: FilterItemProtocol, Identifiable {
	var itemView: AnyView {
		AnyView(
			VStack(spacing: Constants.UI.Padding.small) {
				ZStack {
					Circle()
						.strokeBorder(Asset.Colors.black.color, lineWidth: isSelected ? 3 : 0)

					Circle()
						.fill(Asset.Colors.tertiaryLight.color)
						.scaleEffect(isSelected ? 0.8 : 1)

					LottieView(fileName: cuisine.lottieFileName, autoPlay: isSelected)
						.frame(size: CGSize(width: 88, height: 88))
						.padding(Constants.UI.Padding.small)
				}

				Text(text)
					.textStyle(.smallBody)
					.foregroundColor(Asset.Colors.black.color)
			}
			.accessibilityElement(children: .ignore)
			.accessibilityIdentifier(isSelected ? UiTags.Dining().CUISINE_FILTER_SELECTED : UiTags.Dining().CUISINE_FILTER)
		)
	}

	var selectedColors: FilterViewColors {
		(Asset.Colors.tertiaryLight.color, Asset.Colors.navyBlue.color)
	}

	var unselectedColors: FilterViewColors {
		(Asset.Colors.tertiaryLight.color, Asset.Colors.navyBlue.color)
	}

	var spacing: CGFloat {
		Constants.UI.Padding.extraLarge
	}
}

extension CategoryFilterUiModel: FilterItemProtocol, Identifiable {
	var itemView: AnyView {
		AnyView(
			Text(title)
				.textStyle(.body)
				.padding(.vertical, Constants.UI.Padding.small)
				.padding(.horizontal, Constants.UI.Padding.large)
				.foregroundColor(foregroundColor)
				.background(backgroundColor)
				.cornerRadius()
				.accessibilityIdentifier(isSelected ? UiTags.Common().FILTER_SELECTED : UiTags.Common().FILTER)
		)
	}

	var selectedColors: FilterViewColors {
		(Asset.Colors.navyBlue.color, Asset.Colors.white.color)
	}

	var unselectedColors: FilterViewColors {
		(Asset.Colors.tertiaryLight.color, Asset.Colors.navyBlue.color)
	}

	var spacing: CGFloat {
		Constants.UI.Padding.small
	}
}

extension RideTypeFilterUiModel: FilterItemProtocol, Identifiable {
	var itemView: AnyView {
		AnyView(filterItemView)
	}

	@ViewBuilder
	var filterItemView: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			ZStack {
				Circle()
					.strokeBorder(Asset.Colors.black.color, lineWidth: isSelected ? 3 : 0)

				Circle()
					.fill(Asset.Colors.tertiaryLight.color)
					.scaleEffect(isSelected ? 0.8 : 1)

				if let fileName = type.lottieFileName {
					LottieView(fileName: fileName, autoPlay: isSelected)
						.frame(size: CGSize(width: 88, height: 88))
				}
			}

			Text(label)
				.textStyle(.smallBody)
				.foregroundColor(Asset.Colors.black.color)
		}
		.accessibilityElement(children: .ignore)
		.accessibilityIdentifier(isSelected ? UiTags.Common().FILTER_SELECTED : UiTags.Common().FILTER)
	}

	var selectedColors: FilterViewColors {
		(Asset.Colors.tertiaryLight.color, Asset.Colors.navyBlue.color)
	}

	var unselectedColors: FilterViewColors {
		(Asset.Colors.tertiaryLight.color, Asset.Colors.navyBlue.color)
	}

	var spacing: CGFloat {
		Constants.UI.Padding.extraLarge
	}
}

extension ShowTypeFilterUiModel: FilterItemProtocol, Identifiable {
	var itemView: AnyView {
		AnyView(
			Text(label)
				.textStyle(.body)
				.padding(.vertical, Constants.UI.Padding.small)
				.padding(.horizontal, Constants.UI.Padding.large)
				.foregroundColor(foregroundColor)
				.background(backgroundColor)
				.cornerRadius()
				.accessibilityIdentifier(isSelected ? UiTags.Common().FILTER_SELECTED : UiTags.Common().FILTER)
		)
	}

	var selectedColors: FilterViewColors {
		(Asset.Colors.navyBlue.color, Asset.Colors.white.color)
	}

	var unselectedColors: FilterViewColors {
		(Asset.Colors.tertiaryLight.color, Asset.Colors.navyBlue.color)
	}

	var spacing: CGFloat {
		Constants.UI.Padding.small
	}
}

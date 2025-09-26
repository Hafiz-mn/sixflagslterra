//
//  LoadingCardView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/23/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

private enum Layout {
	static let headerHeight = CGFloat(180)
	static let spacing = CGFloat(14)
	static let cornerRadius = CGFloat(90)
	static let smallLabelSize = CGSize(width: 159, height: 16)
	static let mediumLabelSize = CGSize(width: 210, height: 16)
	static let largeLabelHeight = CGFloat(24)
	static let xlargeLabelHeight = CGFloat(50)
	static let smallImageSize = CGSize(width: 100, height: 100)
}

struct LoadingCardView: View {
	enum Size {
		case large
		case medium
		case small

		var backgroundColor: Color {
			switch self {
			case .large, .medium:
				return Asset.Colors.white.color
			case .small:
				return .clear
			}
		}
	}

	let size: Size

	var body: some View {
		Group {
			switch size {
			case .large:
				largeSizeContent
			case .medium:
				mediumSizeContent
			case .small:
				smallSizeContent
			}
		}
		.background(size.backgroundColor)
		.cornerRadius(Constants.UI.cornerRadius)
		.shimmering()
	}

	private var largeSizeContent: some View {
		VStack(spacing: .zero) {
			Asset.Colors.loading.color
				.frame(minHeight: Layout.headerHeight)

			VStack(alignment: .leading, spacing: Layout.spacing) {
				loadingLabelMedium
				loadingLabelLarge
				loadingLabelMedium
				loadingLabelXLarge
			}
			.frame(maxWidth: .infinity)
			.padding(Constants.UI.Padding.default)
		}
	}

	private var mediumSizeContent: some View {
		VStack(spacing: .zero) {
			Asset.Colors.loading.color
				.frame(minHeight: Layout.headerHeight)

			VStack(alignment: .leading, spacing: Layout.spacing) {
				loadingLabelLarge
				loadingLabelMedium
				loadingLabelXLarge
			}
			.frame(maxWidth: .infinity)
			.padding(Constants.UI.Padding.default)
		}
	}

	private var smallSizeContent: some View {
		HStack(alignment: .top, spacing: Layout.spacing) {
			Asset.Colors.loading.color
				.frame(size: Layout.smallImageSize)
				.cornerRadius(Constants.UI.cornerRadius)
			VStack(alignment: .leading, spacing: Layout.spacing) {
				loadingLabelSmall
				loadingLabelLarge
				loadingLabelSmall
			}
		}
		.frame(maxWidth: .infinity)
	}

	private var loadingLabelSmall: some View {
		RoundedRectangle(cornerRadius: Layout.cornerRadius)
			.fill(Asset.Colors.loading.color)
			.frame(size: Layout.smallLabelSize)
	}

	private var loadingLabelMedium: some View {
		RoundedRectangle(cornerRadius: Layout.cornerRadius)
			.fill(Asset.Colors.loading.color)
			.frame(size: Layout.mediumLabelSize)
	}

	private var loadingLabelLarge: some View {
		RoundedRectangle(cornerRadius: Layout.cornerRadius)
			.fill(Asset.Colors.loading.color)
			.frame(height: Layout.largeLabelHeight)
	}

	private var loadingLabelXLarge: some View {
		RoundedRectangle(cornerRadius: Layout.cornerRadius)
			.fill(Asset.Colors.loading.color)
			.frame(height: Layout.xlargeLabelHeight)
	}
}

struct LoadingCardView_Previews: PreviewProvider {
	static var previews: some View {
		LoadingCardView(size: .large)
			.padding()
			.shadow()
			.frame(height: 398)

		LoadingCardView(size: .small)
			.padding()
			.shadow()
			.frame(height: 140)
	}
}

//
//  ListItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/24/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let spacing = Constants.UI.Padding.large
	static let textSpacing = CGFloat(6)
	static let imageSize = CGSize(width: 100, height: 100)
	static let imageCornerRadius = CGFloat(16)
}

enum ImageSource {
	case url(URL)
	case asset(String)
}

struct ListItemView: View {
	let imageSource: ImageSource
	let imageTag: String
	let headerView: (() -> AnyView)?
	let title: String
	let titleTag: String
	let caption: String?
	let captionTag: String
	let showChevron: Bool
	let chevronTag: String
	let itemTag: String
	let footerView: (() -> AnyView)?
	let isGrayscale: Bool
	let isLive: Bool

	init(
		imageURL: URL?,
		imageTag: String = "",
		headerView: (() -> AnyView)? = nil,
		title: String,
		titleTag: String = "",
		caption: String?,
		captionTag: String = "",
		showChevron: Bool = false,
		chevronTag: String = "",
		itemTag: String = "",
		footerView: (() -> AnyView)? = nil,
		isGrayscale: Bool = false,
		isLive: Bool = false
	) {
		self.imageSource = imageURL.map { .url($0) } ?? .asset(Asset.Images.Common.placeholder.name)
		self.imageTag    = imageTag
		self.headerView  = headerView
		self.title       = title
		self.titleTag    = titleTag
		self.caption     = caption
		self.captionTag  = captionTag
		self.showChevron = showChevron
		self.chevronTag  = chevronTag
		self.itemTag     = itemTag
		self.footerView  = footerView
		self.isGrayscale = isGrayscale
		self.isLive      = isLive
	}

	init(
		imageSource: ImageSource,
		imageTag: String = "",
		headerView: (() -> AnyView)? = nil,
		title: String,
		titleTag: String = "",
		caption: String?,
		captionTag: String = "",
		showChevron: Bool = false,
		chevronTag: String = "",
		itemTag: String = "",
		footerView: (() -> AnyView)? = nil,
		isGrayscale: Bool = false,
		isLive: Bool = false
	) {
		self.imageSource = imageSource
		self.imageTag    = imageTag
		self.headerView  = headerView
		self.title       = title
		self.titleTag    = titleTag
		self.caption     = caption
		self.captionTag  = captionTag
		self.showChevron = showChevron
		self.chevronTag  = chevronTag
		self.itemTag     = itemTag
		self.footerView  = footerView
		self.isGrayscale = isGrayscale
		self.isLive      = isLive
	}

	var body: some View {
		HStack(alignment: .top, spacing: Layout.spacing) {
			switch imageSource {
			case .url(let url):
				KFImage(url)
					.placeholder(shouldExpand: true)
					.resizable()
					.scaledToFillContentShape()
					.frame(size: Layout.imageSize)
					.grayscale(isGrayscale ? 1.0 : 0.0)
					.cornerRadius(Layout.imageCornerRadius)
					.accessibilityIdentifier(imageTag)
			case .asset(let assetName):
				Image(assetName)
					.resizable()
					.scaledToFill()
					.frame(size: Layout.imageSize)
					.cornerRadius(Layout.imageCornerRadius)
					.accessibilityIdentifier(imageTag)
			}

			HStack(alignment: .center, spacing: Layout.spacing) {
				VStack(alignment: .leading, spacing: Layout.textSpacing) {
					headerView?()
					Text(title)
						.textStyle(.subtitle5)
						.foregroundColor(isGrayscale
										 ? Asset.Colors.tertiary.color
										 : Asset.Colors.navyBlue.color)
						.multilineTextAlignment(.leading)
						.accessibilityIdentifier(titleTag)
					waitingTime
					footerView?()
				}
				.fixedSize(horizontal: false, vertical: true)
				.frame(
					maxWidth: .infinity,
					minHeight: Layout.imageSize.height,
					alignment: .topLeading
				)

				if showChevron {
					Image(Asset.Images.Common.chevronRight.name)
						.resizable()
						.frame(size: Constants.UI.buttonIconSize)
						.foregroundColor(Asset.Colors.navyBlue.color)
						.frame(minHeight: Layout.imageSize.height, alignment: .center)
						.accessibilityIdentifier(chevronTag)
				}
			}
		}
		.accessibilityElement(children: .contain)
		.accessibilityIdentifier(itemTag)
	}
	// MARK: - 🏗️ Construct UI for the waiting Time
	private var waitingTime: some View {
		HStack(alignment: .center) {
			if let caption {
				if isLive {
					viewTag
				}
				Text(caption)
					.foregroundColor(Asset.Colors.tertiary.color)
					.textStyle(.smallBodySemiBold)
					.lineLimit(1)
					.accessibilityIdentifier(captionTag)
			}
		}
	}
	// MARK: - 🏗️ Construct UI for the TagView
	private var viewTag: some View {
		TagView(
			text: Localizable.Ride.Live.label,
			image: nil,
			foregroundColor: Asset.Colors.white.color,
			backgroundColor: Asset.Colors.red.color,
			isLive: true
		)
	}
}

extension ListItemView {
	init(ride: RideUiModel_) {
		let headerView = {
			AnyView(
				VStack(alignment: .leading, spacing: Layout.textSpacing) {
					if let sponsor = ride.sponsor {
						SponsorLogoView(model: sponsor, alignment: .leading)
					}
					if ride.status != .open {
						ride.status.tagView()
					}
				}
			)
		}
		let footerView = {
			ride.isFlashPassEligible && ride.status == .open
			? AnyView(
				TagView(
					text: Localizable.Home.RidesFlashPass.label,
					image: Asset.Images.Common.flashPass.image,
					foregroundColor: Asset.Colors.red.color,
					backgroundColor: Asset.Colors.red.color.opacity(0.1)
				)
			)
			: AnyView(EmptyView())
		}
		self.init(
			imageURL: URL(string: ride.thumbnailUrl),
			imageTag: UiTags.Common().CARD_THUMBNAIL_IMAGE,
			headerView: headerView,
			title: ride.name,
			titleTag: UiTags.Rides().RIDE_NAME,
			caption: ride.waitTime,
			captionTag: UiTags.Rides().RIDE_WAIT_TIME,
			showChevron: true,
			chevronTag: UiTags.Rides().RIDE_FLASH_PASS,
			itemTag: UiTags.Rides().RIDE_ITEM,
			footerView: footerView,
			isGrayscale: ride.status != .open && ride.status != .comingSoon,
			isLive: ride.isLive
		)
	}

	init(park: SelectParkItem.SelectParkUiModel, assetName: String? = nil) {
		let imageSource: ImageSource
		if let assetName = assetName {
			imageSource = .asset(assetName)
		} else if let parkImageUrl = park.parkImageUrl, let url = URL(string: parkImageUrl) {
			imageSource = .url(url)
		} else {
			imageSource = .asset(Asset.Images.Common.placeholder.name)
		}

		self.init(
			imageSource: imageSource,
			headerView: {
				park.distanceText != nil
				? AnyView(
					Text(park.distanceText!)
						.foregroundColor(Asset.Colors.tertiary.color)
						.textStyle(.smallBodySemiBold)
						.lineLimit(1)
				)
				: AnyView(EmptyView())
			},
			title: park.name,
			titleTag: UiTags.ParkList().PARK_NAME,
			caption: park.locationText,
			captionTag: UiTags.ParkList().PARK_REGION,
			itemTag: UiTags.ParkList().PARK_CARD
		)
	}
}

struct ListItemView_Previews: PreviewProvider {
	static var previews: some View {
		ListItemView(ride: .mock)
		ListItemView(park: .mock)
	}
}

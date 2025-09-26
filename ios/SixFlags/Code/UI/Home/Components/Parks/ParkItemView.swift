//
//  ParkItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let headerHeight = CGFloat(180)
	static let circleSize = CGSize(width: 8, height: 8)
	static let footerContentPadding = EdgeInsets(top: 16, leading: 20, bottom: 16, trailing: 20)
	static let passButtonSize = CGSize(width: 40, height: 40)
}

struct ParkItemView: View {
	let id: ParkID
	let name: String
	let state: String
	let locationText: String
	let isOpen: Bool
	let openTimeText: String
	let imageURL: URL?
	let isPassAvailable: Bool
	let buttonAction: (ParkID) -> Void

	var body: some View {
		VStack(spacing: .zero) {
			imageHeader
			footerContent
		}
		.cornerRadius(Constants.UI.cornerRadius)
		.accessibilityElement(children: .contain)
		.accessibilityIdentifier(UiTags.Home().PARK_CARD)
	}

	private var imageHeader: some View {
		ZStack(alignment: .top) {
			KFImage(imageURL)
				.placeholder(shouldExpand: false)
				.resizable()
				.scaledToFillContentShape()

			HStack(alignment: .top) {
				locationTag
				Spacer()
				if isPassAvailable {
					passIcon
				}
			}
			.padding(Constants.UI.Padding.default)
		}
		.frame(height: Layout.headerHeight)
		.frame(maxWidth: .infinity)
	}

	private var locationTag: some View {
		TagView(
			text: state,
			foregroundColor: Asset.Colors.white.color,
			backgroundColor: Asset.Colors.navyBlue.color
		)
	}

	private var passIcon: some View {
		Image(Asset.Images.Common.ticket.name)
			.resizable()
			.frame(size: Constants.UI.buttonIconSize)
			.frame(size: Layout.passButtonSize)
			.background(
				Circle()
					.fill(Asset.Colors.navyBlue.color)
			)
	}

	private var footerContent: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			Group {
				Text(name)
					.textStyle(.header5)
					.lineLimit(2)
					.foregroundColor(Asset.Colors.black.color)
					.frame(height: Constants.UI.header5TwoLineTitleHeight, alignment: .top)
				Text(locationText)
					.textStyle(.smallBodySemiBold)
					.lineLimit(1)
					.foregroundColor(Asset.Colors.tertiary.color)
				HStack(spacing: Constants.UI.Padding.small) {
					Group {
						Circle()
							.frame(size: Layout.circleSize)
						Text(isOpen ? Localizable.ParkCard.parkOpen : Localizable.ParkCard.parkClosed)
							.textStyle(.smallBodySemiBold)
					}
					.foregroundColor(isOpen ? Asset.Colors.green.color : Asset.Colors.tertiaryRed.color)
					Text(openTimeText)
						.textStyle(.smallBodySemiBold)
						.lineLimit(1)
						.foregroundColor(Asset.Colors.tertiary.color)
				}
				Button(Localizable.AwayFromPark.ParksRow.action) {
					buttonAction(id)
				}
				.buttonStyle(PrimaryButtonStyle())
				.accessibilityIdentifier(UiTags.Home().PARK_CARD_CTA)
			}
			.frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
		}
		.padding(Layout.footerContentPadding)
		.background(Asset.Colors.white.color)
	}
}

extension ParkItemView {
	init(parkModelAction park: CarouselItem.ModelAction<ParkUiModel>) {
		self.init(
			id: park.model.parkId,
			name: park.model.name,
			state: park.model.state,
			locationText: park.model.locationText,
			isOpen: park.model.isOpen,
			openTimeText: park.model.openTimeText ?? "",
			imageURL: URL(string: park.model.parkImageUrl),
			isPassAvailable: park.model.isPassAvailable,
			buttonAction: park.detailsAction
		)
	}
}

struct ParkItemView_Previews: PreviewProvider {
	static var previews: some View {
		ParkItemView(
			parkModelAction: CarouselItem.ModelAction(model: .mock, detailsAction: { _ in })
		)
		.frame(size: CarouselItem.park(modelAction: nil).layout.itemSize)
		.padding(.horizontal, Constants.UI.Padding.default)
		.shadow()
	}
}

extension ParkUiModel: Identifiable {
	public var id: Int32 {
		parkId
	}
}

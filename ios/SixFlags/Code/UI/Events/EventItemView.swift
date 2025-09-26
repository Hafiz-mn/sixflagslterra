//
//  EventItemView.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 4/26/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let gradientHeight = CGFloat(223.35)
	static let gradientBlack = Color.black.opacity(0.9)
	static let bottomUIHeight = CGFloat(55)
}

struct EventItemView: View {
	static let cardHeight = CGFloat(490)

	let id: EventID
	let title: String
	let dateText: String
	let imageURL: URL?
	let eventURL: URL?
	let sponsor: SponsorUiModel?
	let isGamingHouse: Bool
	let isAwayFromPark: Bool
	let viewEventAction: () -> Void

	var body: some View {
		ZStack {
			backgroundImage
			eventInformation
		}
		.frame(height: Self.cardHeight)
		.roundedCorners()
		.shadow()
	}

	private var backgroundImage: some View {
		ZStack(alignment: .bottom) {
			KFImage(imageURL)
				.placeholder(shouldExpand: false)
				.resizable()
				.scaledToFillContentShape()
				.frame(maxWidth: .infinity, maxHeight: .infinity)
				.accessibilityIdentifier(UiTags.Common().CARD_THUMBNAIL_IMAGE)

			sponsor.map {
				SponsorLogoView(model: $0)
					.frame(maxHeight: .infinity, alignment: .top)
			}

			LinearGradient(
				gradient: Gradient(colors: [.clear, Layout.gradientBlack]),
				startPoint: .top,
				endPoint: .bottom
			)
			.frame(height: Layout.gradientHeight)
		}
	}

	private var eventInformation: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			Spacer()
			textContentView
			viewDetailsButton
		}
		.padding(Constants.UI.Padding.default)
	}

	private var textContentView: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
			if !isAwayFromPark {
				Text(dateText)
					.textStyle(.smallBodySemiBold)
					.accessibilityIdentifier(UiTags.EventList().EVENT_DATE)
			}

			Text(title)
				.textStyle(.header4)
				.lineLimit(3)
				.accessibilityIdentifier(UiTags.EventList().EVENT_TITLE)
		}
		.foregroundColor(Asset.Colors.white.color)
		.frame(maxWidth: .infinity, alignment: .leading)
	}

	@ViewBuilder
	private var viewDetailsButton: some View {
		VStack {
			if isGamingHouse {
				if !isAwayFromPark {
					Button(Localizable.Home.EventsCTA.bookSlot) {
						viewEventAction()
					}
					.buttonStyle(TertiaryButtonStyle(size: .large, shouldExpand: true))
					.accessibilityIdentifier(UiTags.EventList().VIEW_DETAILS_CTA)
				} else {
					Spacer()
				}
			} else {
				if eventURL != nil {
					Button(Localizable.Events.viewEvent) {
						viewEventAction()
					}
					.buttonStyle(TertiaryButtonStyle(size: .large, shouldExpand: true))
					.accessibilityIdentifier(UiTags.EventList().VIEW_DETAILS_CTA)
				} else {
					Text(Localizable.Events.comingSoon)
						.textStyle(.smallBodySemiBold)
						.foregroundColor(Asset.Colors.white.color)
						.frame(maxWidth: .infinity, alignment: .leading)
				}
			}
		}
		.frame(height: Layout.bottomUIHeight, alignment: .top)
	}
}

extension EventItemView {
	init(event: EventUiModel, isAwayFromPark: Bool = false, onViewDetailsTapped: @escaping (EventUiModel) -> Void) {
		self.init(
			id: event.id,
			title: event.name,
			dateText: event.date,
			imageURL: URL(string: event.thumbnailUrl),
			eventURL: URL(string: event.url ?? ""),
			sponsor: event.sponsor,
			isGamingHouse: event.isGamingHouse,
			isAwayFromPark: isAwayFromPark,
			viewEventAction: {
				onViewDetailsTapped(event)
			}
		)
	}
}

struct EventItemView_Previews: PreviewProvider {
	static var previews: some View {
		ZStack {
			Asset.Colors.white.color
				.ignoresSafeArea()
			EventItemView(event: .mock, isAwayFromPark: false, onViewDetailsTapped: { _ in })
		}
	}
}

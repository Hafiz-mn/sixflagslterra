//
//  GamingConfirmationView.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 6/20/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let headerOffset = CGFloat(34)
	static let headerTopPadding = CGFloat(46)
	static let disclaimerBottomPadding = CGFloat(60)
}

struct GamingConfirmationView: View {
	private let bookingID: Int
	private let exitGamingSignUpFlowAction: (_ andRestart: Bool) -> Void // The bool parameter indicates whether we should start again after exiting.

	private let viewModel: GamingConfirmationViewModel
	@ObservedObject private var state: StateObserver<GamingConfirmationState, GamingConfirmationAction>
	@State private var gamingPassDetailView: GamingPassDetailView?

	init(bookingID: Int, exitFlowAction: @escaping (Bool) -> Void) {
		viewModel = ViewModelProvider.shared.getGamingConfirmationViewModel(bookingId: Int64(bookingID))
		state = StateObserver(viewModel)
		self.bookingID = bookingID
		exitGamingSignUpFlowAction = exitFlowAction
	}

	var body: some View {
		if state.value.inProgress {
			SpinningLoaderView()
				.frame(maxWidth: .infinity, alignment: .center)
		} else {
			ScrollView(showsIndicators: false) {
				VStack(spacing: .zero) {
					ZStack(alignment: .topTrailing) {
						header
					}

					details

					disclaimer

					buttons
				}
			}
			.padding(.horizontal, Constants.UI.Padding.default)
			.foregroundColor(Asset.Colors.navyBlue.color)
			.hideNavigationBar()
			.segue(to: $gamingPassDetailView) { $0 }
		}
	}

	private var header: some View {
		VStack {
			ZStack(alignment: .top) {
				VStack {
					Text(Localizable.GamingConfirmation.Header.caption)
						.textStyle(.bodySemiBold)
						.accessibilityIdentifier(UiTags.Common().HEADER_SUBTITLE)

					Text(Localizable.GamingConfirmation.Header.title)
						.textStyle(.subtitle4)
						.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
				}
				.frame(maxWidth: .infinity)
				.padding(.top, Layout.headerTopPadding)
				.padding(.bottom, Constants.UI.Padding.extraLarge)
				.background(
					Asset.Colors.Pastel.green.color
						.roundedCorners()
				)
				.padding(.top, Layout.headerOffset)

				Asset.Images.Gaming.confirmationCheck.image
			}

			HStack {
				Asset.Images.Gaming.info.image

				Text(Localizable.GamingConfirmation.Header.info)
					.textStyle(.bodySemiBold)
			}
			.frame(maxWidth: .infinity)
			.padding(.vertical, Constants.UI.Padding.small)
			.background(
				Asset.Colors.Pastel.green.color
					.roundedCorners()
			)
			.accessibilityIdentifier(UiTags.Gaming().CONFIRMATION_TICKET_INFO)
		}
	}

	private var details: some View {
		VStack {
			ForEach(state.value.reservationInfo, id: \.self) { detail in
				detailRow(withName: detail.label, withDetail: detail.value)
					.accessibilityIdentifier(detail.valueUiTag)

				if detail != state.value.reservationInfo.last {
					Separator()
				}
			}
		}
		.padding(.top, Constants.UI.Padding.small)
	}

	private func detailRow(withName name: String, withDetail detail: String) -> some View {
		HStack(alignment: .top) {
			Text(name)
				.textStyle(.buttonXLarge)

			Spacer()

			Text(detail)
				.textStyle(.subtitle5)
				.multilineTextAlignment(.trailing)
		}
		.padding(.vertical, Constants.UI.Padding.large)
	}

	private var disclaimer: some View {
		Text(Localizable.GamingConfirmation.Body.arrivalDetails)
			.textStyle(.bodySemiBold)
			.frame(maxWidth: .infinity, alignment: .leading)
			.padding(.top, Constants.UI.Padding.extraLarge)
			.padding(.bottom, Layout.disclaimerBottomPadding)
			.accessibilityIdentifier(UiTags.Gaming().DESCRIPTION)
	}

	private var buttons: some View {
		VStack(spacing: Constants.UI.Padding.large) {
			Button(
				Localizable.GamingConfirmation.Cta.viewTicket,
				action: {
					gamingPassDetailView = GamingPassDetailView(
						id: Int64(bookingID),
						exitFlowAction: {
							exitGamingSignUpFlowAction(false)
						}
					)
				}
			)
			.buttonStyle(PrimaryButtonStyle())
			.accessibilityIdentifier(UiTags.Gaming().CONFIRMATION_VIEW_TICKET_CTA)

			Button(
				Localizable.GamingConfirmation.Cta.bookMore,
				action: {
					exitGamingSignUpFlowAction(true)
				}
			)
			.buttonStyle(SecondaryButtonStyle())
			.accessibilityIdentifier(UiTags.Gaming().CONFIRMATION_BOOK_MORE_CTA)
		}
		.padding(.bottom, Constants.UI.Padding.default * 2)
	}
}

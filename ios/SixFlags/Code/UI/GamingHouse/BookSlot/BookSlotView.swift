//
//  BookSlotView.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 6/13/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let gridSpan = 2
	static let smallTextSpacing = CGFloat(2)
	static let largeTitleSpacing = CGFloat(38)
	static let gridHorizontalSpacing = CGFloat(10)
	static let unavailableSlotOpacity = CGFloat(0.5)
	static let footerHeight = CGFloat(100)
}

struct BookSlotView: View {
	@Environment(\.dismiss) private var dismiss
	@StateObject private var viewModel: ViewModel
	@State private var confirmationView: GamingConfirmationView?
	private let exitGamingSignUpFlowAction: (Bool) -> Void

	init(signUpResult: GamingSignupNavigation.SlotSelection, exitFlowAction: @escaping (Bool) -> Void) {
		_viewModel = StateObject(wrappedValue: ViewModel(signUpResult: signUpResult))
		exitGamingSignUpFlowAction = exitFlowAction
	}

	var body: some View {
		ZStack {
			AnimatedNavigationHeader(
				headerColor: .clear,
				showSpinningLoader: viewModel.inProgress,
				compactHeader: navigationBar,
				content: contentView,
				errorView: errorView()
			)
			bookSlotButton
			alertView
		}
		.onReceive(viewModel.$bookingID) { bookingID in
			if let bookingID {
				confirmationView = GamingConfirmationView(bookingID: bookingID, exitFlowAction: exitGamingSignUpFlowAction)
			}
		}
		.segue(to: $confirmationView) { $0 }
	}

	private func navigationBar(scrolled: Bool) -> some View {
		NavigationBarView(
			leadingView: {
				NavigationBackButton(isDarkBackground: scrolled) {
					dismiss()
				}
			},
			backgroundColor: .clear
		)
	}

	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(spacing: Constants.UI.Padding.extraLarge) {
			header
			timeSlotsGrid
		}
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	private var header: some View {
		VStack(alignment: .leading, spacing: Layout.smallTextSpacing) {
			Text(Localizable.Gaming.BookSlotHeader.title)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.tertiary.color)

			Text(Localizable.Gaming.BookSlotHeader.subtitle)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.navyBlue.color)

			if viewModel.errorMessage == nil {
				Text(Localizable.Gaming.BookSlotHeader.chooseTime)
					.textStyle(.subtitle5)
					.padding(.top, Layout.largeTitleSpacing)
			}
		}
		.frame(maxWidth: .infinity, alignment: .leading)
	}

	private var timeSlotsGrid: some View {
		LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: Layout.gridSpan)) {
			ForEach(viewModel.timeSlots, id: \.id) { timeSlot in
				timeSlotCell(withTimeSlot: timeSlot)
			}
		}
		.padding(.bottom, Layout.footerHeight)
	}

	private func timeSlotCell(withTimeSlot timeSlot: TimeSlotUiModel) -> some View {
		var accessibilityIdentifier = UiTags.Gaming().TIME_SLOT_AVAILABLE
		if timeSlot.isSelected {
			accessibilityIdentifier = UiTags.Gaming().TIME_SLOT_SELECTED
		}
		if !timeSlot.hasSlots {
			accessibilityIdentifier = UiTags.Gaming().TIME_SLOT_FULL
		}
		return Button(
			action: {
				viewModel.selectTimeSlot(timeSlot)
			},
			label: {
				VStack(spacing: Layout.smallTextSpacing) {
					Text(timeSlot.title)
						.textStyle(.bodySemiBold)
						.foregroundColor(timeSlot.isSelected ? Asset.Colors.white.color : Asset.Colors.navyBlue.color)
						.accessibilityIdentifier(UiTags.Gaming().TIME_SLOT_TIME)

					Text(timeSlot.subtitle)
						.textStyle(.bodySemiBold)
						.foregroundColor(timeSlot.isSelected ? Asset.Colors.white.color : Asset.Colors.tertiary.color)
						.accessibilityIdentifier(UiTags.Gaming().TIME_SLOT_REMAINING)
				}
				.padding(.vertical, Constants.UI.Padding.default)
				.frame(maxWidth: .infinity)
				.background(
					timeSlot.isSelected
					? Asset.Colors.navyBlue.color.roundedCorners()
					: Asset.Colors.tertiaryLight.color.roundedCorners()
				)
				.opacity(timeSlot.hasSlots ? 1.0 : Layout.unavailableSlotOpacity)
			}
		)
		.disabled(!timeSlot.hasSlots)
		.accessibilityIdentifier(accessibilityIdentifier)
	}

	@ViewBuilder
	private var bookSlotButton: some View {
		if viewModel.errorMessage == nil {
			Button(
				Localizable.Gaming.BookSlot.cta,
				action: viewModel.bookSelectedTimeSlot
			)
			.buttonStyle(PrimaryButtonStyle(isLoading: viewModel.bookingInProgress))
			.disabled(!viewModel.userSelectedASlot)
			.padding(Constants.UI.Padding.default)
			.background(Asset.Colors.white.color)
			.frame(maxHeight: .infinity, alignment: .bottom)
			.accessibilityIdentifier(UiTags.Gaming().BOOK_TIME_SLOT_CTA)
		}
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = viewModel.errorMessage {
			return FullScreenErrorView(caption: error) {
				viewModel.retry()
			}
		} else {
			return nil
		}
	}

	@ViewBuilder
	private var alertView: some View {
		switch viewModel.dialogState {
		case .messageWithActions(let title, let message, let primaryAction, _):
			AlertView(
				title: title,
				message: message,
				primaryCTATitle: Localizable.Action.ok,
				primaryCTAAction: primaryAction,
				primaryCTATag: UiTags.Gaming().TIME_SLOT_POPUP_OK
			)
			.accessibilityIdentifier(UiTags.Gaming().TIME_SLOT_POPUP_UNAVAILABLE)
		default:
			EmptyView()
		}
	}
}

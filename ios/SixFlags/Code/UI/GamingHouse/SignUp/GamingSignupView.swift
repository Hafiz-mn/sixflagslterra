//
//  GamingSignupView.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/12/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Introspect
import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let sponsorColor = #colorLiteral(red: 0.9019607843, green: 0.1137254902, blue: 0.1647058824, alpha: 1)
	static let sponsorBannerHeight = CGFloat(56)
	static let sponsorLogoSize = CGSize(width: 100, height: 32)
	static let largePadding = CGFloat(40)
	static let iconSize = CGSize(width: 16, height: 16)
}

struct GamingSignupView: View {
	let id = "GamingSignupView"
	@Environment(\.dismiss) private var dismiss
	@Environment(\.safeAreaInsets) private var safeAreaInsets
	@StateObject private var viewModel = ViewModel()
	@State private var bookSlotView: BookSlotView?
	private let exitGamingSignUpFlowAction: (Bool) -> Void

	init(exitFlowAction: @escaping (Bool) -> Void) {
		exitGamingSignUpFlowAction = exitFlowAction
	}

	var body: some View {
		NavigationView {
			ZStack {
				HeroViewNavigationHeader(
					heroView: heroView,
					compactHeader: navigationBarView,
					content: contentView
				)

				alertView
			}
			.segue(to: $bookSlotView) { $0 }
			.onReceive(viewModel.$navigationState) { navigationState in
				if let signUpResult = navigationState as? GamingSignupNavigation.SlotSelection {
					viewModel.resetNavigationState()
					bookSlotView = BookSlotView(signUpResult: signUpResult, exitFlowAction: exitGamingSignUpFlowAction)
				}
			}
			.introspectScrollView { scrollView in
				scrollView.keyboardDismissMode = .onDrag
			}
		}
	}

	private func heroView() -> some View {
		ZStack(alignment: .top) {
			Asset.Images.Gaming.hero.image
				.resizable()
				.scaledToFill()
				.accessibilityIdentifier(UiTags.Navigation().HEADER_IMAGE)
		}
	}

	private func navigationBarView(scrolled: Bool) -> some View {
		NavigationBarView(
			trailingView: {
				NavigationCloseButton(isDarkBackground: scrolled) {
					dismiss()
				}
			},
			backgroundColor: .clear
		)
		.animation(.linear(duration: Constants.UI.AnimationDuration.fast), value: scrolled)
	}

	private func contentView(scrollViewProxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(alignment: .leading, spacing: .zero) {
			HStack {
				Text(Localizable.Gaming.Sponsor.title)
					.textStyle(.body)
				Image(Asset.Images.Gaming.cocaCola.name)
					.resizable()
					.frame(size: Layout.sponsorLogoSize)
					.accessibilityIdentifier(UiTags.Gaming().SPONSOR_LOGO)
			}
			.foregroundColor(Asset.Colors.white.color)
			.frame(maxWidth: .infinity, alignment: .center)
			.frame(height: Layout.sponsorBannerHeight)
			.background(Color(Layout.sponsorColor))

			Group {
				ForEach(viewModel.content, id: \.id) { content in
					switch GamingSignupContent.ContentType(content) {
					case .header(let component):
						GamingSignupHeaderComponentView(component: component)
					case .passSelection(let component):
						GamingSignupPassSelectionComponentView(
							component: component,
							selectAction: viewModel.updateSelectedPass
						)
						.disabled(viewModel.shouldDisableCTAs)
					case .playerDetails(let component):
						GamingSignupPlayerDetailsComponentView(
							component: component,
							formInputs: $viewModel.formInputs,
							fieldValueChanged: viewModel.fieldValueChanged
						)
						.disabled(viewModel.shouldDisableCTAs)
					case .sweepstakes(let component):
						GamingSignupSweepstakesComponentView(
							component: component,
							registrationInProgress: viewModel.registrationInProgress,
							shouldDisplaySweepstakesError: viewModel.shouldDisplaySweepstakesError,
							toggleAction: viewModel.toggleAcceptedSweepstakesTerms,
							enterSweepstakesAction: viewModel.enterSweepstakes
						)
						.disabled(viewModel.shouldDisableCTAs)
					case .gameSelection(let component):
						GamingSignupGameSelectionComponentView(
							component: component,
							shouldDisableCTAs: viewModel.shouldDisableCTAs,
							selectAction: viewModel.updateSelectedGame
						)
					case .unknown:
						EmptyView()
					}
				}

				if viewModel.shouldDisplayContinueError {
					ErrorView(errorMessage: Localizable.Gaming.Continue.error)
						.padding(.bottom, Constants.UI.Padding.large)
				}

				Button(
					Localizable.Action.continue,
					action: viewModel.continueSignup
				)
				.disabled(viewModel.shouldDisableCTAs)
				.buttonStyle(PrimaryButtonStyle())
			}
			.padding(.horizontal, Constants.UI.Padding.default)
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
				primaryCTATag: UiTags.Gaming().AGE_POPUP_OK
			)
			.accessibilityIdentifier(UiTags.Gaming().ALREADY_BOOKED_POPUP)
			.accessibilityElement(children: .contain)
		default:
			// case .message will be deprecated
			EmptyView()
		}
	}
}

struct GamingSignupView_Previews: PreviewProvider {
	static var previews: some View {
		GamingSignupView(exitFlowAction: { _ in })
	}
}

extension GamingSignupView: Identifiable {}

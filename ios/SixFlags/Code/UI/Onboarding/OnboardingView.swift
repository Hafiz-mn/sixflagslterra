//
//  OnboardingView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/9/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let pageIndexBottomPadding = CGFloat(35)
	static let buttonHorizontalPadding = CGFloat(40)
	static let buttonBottomPadding = CGFloat(10)
}

struct OnboardingView: View {
	private let viewModel = ViewModelProvider.shared.getOnboardingViewModel()
	@ObservedObject private var state: StateObserver<OnboardingState, OnboardingAction>

	private let launchScreen = StoryboardScene.LaunchScreen.initialScene.instantiate()

	private var pageIndex: Binding<Int> {
		Binding(
			get: { Int(state.value.currentValuePropIndex) },
			set: { _ in }
		)
	}

	init() {
		state = StateObserver(viewModel)
	}

	var body: some View {
		if !state.value.valuePropSteps.isEmpty {
			VStack {
				TabView(selection: pageIndex) {
					ForEach(
						Array(state.value.valuePropSteps.enumerated()),
						id: \.element
					) { index, step in
						OnboardingPageView(step: step)
							.tag(index)
					}
				}
				.tabViewStyle(.page(indexDisplayMode: .never))
				.animation(.easeInOut(duration: Constants.UI.AnimationDuration.default), value: pageIndex.wrappedValue)
				.disabled(true)

				PageIndexView(numberOfPages: state.value.valuePropSteps.count, currentIndex: pageIndex.wrappedValue)

				Spacer()
					.frame(maxHeight: Layout.pageIndexBottomPadding)

				Button(Localizable.Action.continue) {
					viewModel.onViewAction(action: .Continue())
				}
				.accessibilityIdentifier(UiTags.Onboarding().CONTINUE_CTA)
				.buttonStyle(PrimaryButtonStyle())
				.padding(.horizontal, Layout.buttonHorizontalPadding)
				.padding(.bottom, Layout.buttonBottomPadding)
			}
			.background(Asset.Colors.white.color.ignoresSafeArea(.all))
			.onChange(of: state.value.shouldRequestLocationPerms) { shouldRequest in
				if shouldRequest {
					LocationService.shared.requestLocationAccess { _ in
						viewModel.onViewAction(action: .LocationPermComplete())
					}
				}
			}
			.onChange(of: state.value.shouldRequestNotificationPerms) { shouldRequest in
				if shouldRequest {
					NotificationApplicationService.shared.requestAuthorization {
						viewModel.onViewAction(action: .NotificationPermComplete())
					}
				}
			}
		} else {
			WrappedView {
				launchScreen.view
			}
			.ignoresSafeArea(.all)
		}
	}
}

struct OnboardingView_Previews: PreviewProvider {
	static var previews: some View {
		OnboardingView()
	}
}

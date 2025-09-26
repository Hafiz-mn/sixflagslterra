//
//  LookUpPassView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/1/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let descriptionPadding = CGFloat(25)
	static let buttonBottomPadding = CGFloat(23)
}

struct LookUpPassView: View {
	@Environment(\.dismiss) private var dismiss

	private let viewModel = ViewModelProvider.shared.getLookUpPassViewModel()
	@ObservedObject private var state: StateObserver<LookUpPassState, LookUpPassAction>

	@State private var lookUpPassListSegue: LookUpPassListView?
	@State private var shouldDisableButtonForKeyboardAnimation = false
	@FocusState private var focusedField: FocusedField?

	private var shouldNavigateToOrders: Binding<Bool> {
		Binding(
			get: { state.value.shouldNavigateToOrders },
			set: { _ in }
		)
	}

	init() {
		state = StateObserver(viewModel)
	}

	var body: some View {
		NavigationView {
			ZStack(alignment: .top) {
				contentView
				navigationBarView
			}
			.hideNavigationBar()
			.segue(to: $lookUpPassListSegue) { $0 }
			.onChange(of: state.value.shouldNavigateToOrders) { shouldNavigateToOrders in
				if shouldNavigateToOrders {
					lookUpPassListSegue = LookUpPassListView(
						email: state.value.emailInput,
						phone: state.value.phoneNumberInput,
						tryAgainAction: {
							viewModel.onViewAction(action: .ResetNavigationState())
							lookUpPassListSegue = nil
						},
						contactAction: nil
					)
				}
			}
			.gesture(
				DragGesture()
					.onEnded { _ in
						focusedField = nil
					}
			)
		}
	}

	private var navigationBarView: some View {
		GeometryReader { _ in
			NavigationBarView(
				trailingView: {
					NavigationCloseButton() {
						UIApplication.shared.dismissRoot()
					}
				},
				backgroundColor: .clear
			)
		}
		.ignoresSafeArea(.keyboard)
	}

	private var contentView: some View {
		GeometryReader { _ in
			VStack(spacing: .zero) {
				LookUpPassHeaderView(isSpacingDynamic: true)
				textInputsView
			}
		}
	}

	private var textInputsView: some View {
		Group {
			Text(Localizable.LookUpPass.EnterEmailAndPhone.content)
				.textStyle(.body)
				.foregroundColor(Asset.Colors.tertiary.color)
				.padding(.bottom, Layout.descriptionPadding)
				.fixedSize(horizontal: false, vertical: true)
				.frame(maxWidth: .infinity, alignment: .leading)

			VStack(spacing: Constants.UI.Padding.extraLarge) {
				DefaultTextField(
					text: Binding(
						get: {
							state.value.emailInput
						},
						set: {
							viewModel.onViewAction(action: .SetEmail(email: $0))
						}
					),
					textFieldType: .email,
					submitLabel: .next,
					error: state.value.emailValidationError
				)
				.focused($focusedField, equals: .email)
				.submitLabel(.next)
				.onSubmit {
					focusedField = .phone
				}

				DefaultTextField(
					text: Binding(
						get: {
							state.value.phoneNumberInput
						},
						set: {
							viewModel.onViewAction(action: .SetPhoneNumber(phoneNumber: $0))
						}
					),
					textFieldType: .phone,
					shouldAutoFocus: false,
					error: state.value.phoneNumberValidationError
				)
				.focused($focusedField, equals: .phone)
			}

			Spacer()

			Button(Localizable.ScanPass.LookupPass.cta) {
				// to prevent multiple tapping while keyboard is being dismissed
				guard !shouldDisableButtonForKeyboardAnimation else {
					return
				}
				shouldDisableButtonForKeyboardAnimation = true
				UIApplication.shared.dismissKeyboard()
				DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
					viewModel.onViewAction(action: .LookUpPass())
					shouldDisableButtonForKeyboardAnimation = false
				}
			}
			.buttonStyle(PrimaryButtonStyle())
			.disabled(!state.value.shouldEnableLookUpButton)
			.padding(.bottom, Layout.buttonBottomPadding)

			TextPromptFooter(
				prompt: Localizable.LookUpPass.HaveABarcode.content,
				buttonText: Localizable.ScanPass.Action.scanPass,
				action: {
					dismiss()
				}
			)
		}
		.padding(.horizontal, Constants.UI.Padding.default)
	}
}

struct LookUpPassView_Previews: PreviewProvider {
	static var previews: some View {
		LookUpPassView()
	}
}

extension LookUpPassView {
	fileprivate enum FocusedField {
		case email, phone
	}
}

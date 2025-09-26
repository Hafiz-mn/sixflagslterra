//
//  GamingPassDetailView.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/26/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let passItemHeight = CGFloat(590)
	static let componentVerticalPadding = CGFloat(40)
	static let cancelButtonPadding = CGFloat(57)
}

struct GamingPassDetailView: View {
	@Environment(\.dismiss) private var dismiss
	let id: GamingPassID
	private let exitGamingSignUpFlowAction: (() -> Void)?

	private let viewModel: GamingPassDetailViewModel
	@ObservedObject private var state: StateObserver<GamingPassDetailState, GamingPassDetailAction>
	@State private var showCancelAlert = false

	init(id: GamingPassID, exitFlowAction: (() -> Void)? = nil) {
		self.id = id
		exitGamingSignUpFlowAction = exitFlowAction
		viewModel = ViewModelProvider.shared.getGamingPassDetailViewModel(id: id)
		state = StateObserver(viewModel)
	}

	var body: some View {
		ZStack(alignment: .top) {
			contentView
			navigationBarView
			alertView
		}
		.hideNavigationBar()
		.onChange(of: state.value.shouldNavigateBack) { shouldNavigateBack in
			if shouldNavigateBack {
				dismissView()
			}
		}
	}

	private var navigationBarView: some View {
		NavigationBarView(
			trailingView: {
				NavigationBarButton(
					foregroundColor: Asset.Colors.navyBlue.color,
					backgroundColor: Asset.Colors.white.color,
					image: Asset.Images.Common.close.image,
					action: {
						dismissView()
					}
				)
			},
			backgroundColor: .clear
		)
	}

	private var contentView: some View {
		ScrollView {
			VStack(spacing: .zero) {
				PassItemView(
					pass: PassModel(
						id: id.string,
						ownerName: state.value.passHolderName,
						passName: Localizable.MyPasses.TicketContent.name,
						passColor: .red
					),
					buttonAction: nil,
					addToWalletAction: nil,
					style: .legacy
				)
				.frame(height: Layout.passItemHeight)

				VStack(spacing: .zero) {
					Text(Localizable.Gaming.TicketDetails.title)
						.textStyle(.header6)
						.frame(maxWidth: .infinity)
						.padding(.bottom, Constants.UI.Padding.large)

					ForEach(Array(state.value.reservationInfo.enumerated()), id: \.offset) { index, info in
						HStack(alignment: .top) {
							Text(info.label)
								.textStyle(.bodySemiBold)
							Spacer()
							Text(info.value)
								.textStyle(.buttonXLarge)
								.multilineTextAlignment(.trailing)
								.accessibilityIdentifier(info.valueUiTag)
						}
						.padding(.vertical, Constants.UI.Padding.large)

						if index < state.value.reservationInfo.count - 1 {
							Separator()
						}
					}

					Text(Localizable.Gaming.TicketDetails.instruction)
						.textStyle(.bodySemiBold)
						.fixedSize(horizontal: false, vertical: true)
						.accessibilityIdentifier(UiTags.Gaming().description)
						.padding(.top, Constants.UI.Padding.extraLarge)
				}
				.foregroundColor(Asset.Colors.navyBlue.color)
				.padding(.horizontal, Constants.UI.Padding.default)
				.padding(.vertical, Layout.componentVerticalPadding)
				.homeComponentModifier(isStartBlock: true, isEndBlock: true, cornerColor: .clear)

				Button(
					action: {
						showCancelAlert = true
					},
					label: {
						HStack() {
							Asset.Images.Common.trash.image
								.resizable()
								.frame(size: Constants.UI.buttonIconSize)
							Text(Localizable.Gaming.TicketDetails.cancelSlot)
								.textStyle(.buttonXLarge)
						}
						.foregroundColor(Asset.Colors.tertiaryRed.color)
					}
				)
				.padding(.vertical, Layout.cancelButtonPadding)
				.frame(maxWidth: .infinity, alignment: .center)
				.homeComponentModifier(isStartBlock: true, isEndBlock: true, cornerColor: .clear)
			}
		}
		.backgroundGradient(
			.passesGradient(
				height: Layout.passItemHeight,
				passColor: .red
			)
		)
		.edgesIgnoringSafeArea(.vertical)
	}

	@ViewBuilder
	private var alertView: some View {
		if showCancelAlert {
			AlertView(
				title: Localizable.Gaming.CancelSlot.message,
				primaryCTATitle: Localizable.Gaming.CancelSlot.confirm,
				primaryCTAAction: {
					viewModel.onViewAction(action: .CancelPass())
				},
				secondaryCTATitle: Localizable.Gaming.CancelSlot.keepSlot,
				secondaryCTAAction: {
					showCancelAlert = false
				}
			)
		}
	}

	private func dismissView() {
		if let exitGamingSignUpFlowAction {
			exitGamingSignUpFlowAction()
		} else {
			dismiss()
		}
	}
}

struct GamingPassDetailView_Previews: PreviewProvider {
	static var previews: some View {
		GamingPassDetailView(id: 1, exitFlowAction: {})
	}
}

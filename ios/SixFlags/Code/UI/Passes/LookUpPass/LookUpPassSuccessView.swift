//
//  LookUpPassSuccessView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/7/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let imageSize = CGSize(width: 136, height: 136)
	static let imageBottomPadding = CGFloat(32)
	static let textSpacing = CGFloat(6)
}

struct LookUpPassSuccessView: View {
	@Environment(\.dismiss) private var dismiss

	private let viewModel: LookUpSuccessViewModel
	@ObservedObject private var state: StateObserver<LookUpSuccessState, LookUpSuccessAction>

	init(
		flowType: SuccessFlowType,
		successTitle: String,
		homeParkID: ParkID
	) {
		viewModel = ViewModelProvider.shared.getLookUpSuccessViewModel(
			flowType: flowType,
			successTitle: successTitle,
			homeParkId: homeParkID
		)
		state = StateObserver(viewModel)
	}

	var body: some View {
		VStack(spacing: .zero) {
			navigationBarView
			contentView
		}
		.hideNavigationBar()
	}

	private var navigationBarView: some View {
		NavigationBarView(
			trailingView: {
				NavigationCloseButton() {
					UIApplication.shared.dismissRoot()
				}
			},
			backgroundColor: .clear
		)
	}

	private var contentView: some View {
		VStack(spacing: .zero) {
			LookUpPassHeaderView(isSpacingDynamic: false)

			VStack(spacing: .zero) {
				Spacer()
				Image(Asset.Images.Common.confirmation.name)
					.resizable()
					.frame(size: Layout.imageSize)
					.padding(.bottom, Layout.imageBottomPadding)

				Group {
					Text(state.value.titleText)
						.textStyle(.header4)
						.accessibilityIdentifier(UiTags.UploadPass().PASS_STATUS_MESSAGE)
						.padding(.bottom, Layout.textSpacing)

					Text(state.value.subtitleText)
						.textStyle(.bodySemiBold)
				}
				.foregroundColor(Asset.Colors.navyBlue.color)

				Spacer()

				Button(Localizable.ScanPass.Action.addPass) {
					dismiss()
				}
				.buttonStyle(SecondaryButtonStyle())
				.padding(.bottom, Constants.UI.Padding.small)

				Button(Localizable.ScanPass.Action.continue) {
					viewModel.onViewAction(action: .ContinueToPark())
					UIApplication.shared.dismissRoot()
				}
				.buttonStyle(PrimaryButtonStyle())
				.padding(.bottom, Constants.UI.Padding.extraLarge)
			}
			.padding(.horizontal, Constants.UI.Padding.default)
		}
	}
}

struct LookUpPassSuccessView_Previews: PreviewProvider {
	static var previews: some View {
		LookUpPassSuccessView(
			flowType: SuccessFlowType.singlePass,
			successTitle: "2023 Gold Pass",
			homeParkID: 1
		)
	}
}

//
//  PassSelectView.swift
//  SixFlags
//
//  Created by Krishna Kumar on 9/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let verticalSpacing: CGFloat = 5
	static let emptyStateWidth: CGFloat = 350
	static let emptyStateHeight: CGFloat = 180
	static let dividerSpacing: CGFloat = 30
}

struct PassSelectView: View {
	@Environment(\.dismiss) private var dismiss

	let inProgress: Bool
	let passItems: [PassModel]
	let buySpeedyPassAction: (String) -> Void
	let copyPassAction: (String) -> Void
	let uploadPassAction: () -> Void
	let hasSpeedyLogoAccess: Bool
	@Binding var showAlert: DialogStateType?

	var body: some View {
		ZStack {
			VStack(spacing: .zero) {
				icon
				title
				parkingDescription
				selectSeasonPassTitle
				passesCarouselView
				divider
				buyButton
			}
			alertView
		}
	}

	@ViewBuilder
	private var icon: some View {
		if hasSpeedyLogoAccess {
			Asset.Images.Passes.Benefits.speedy.image
				.padding(.top, Constants.UI.Padding.extraLarge)
				.frame(alignment: .center)
		} else {
			EmptyView()
		}
	}

	private var title: some View {
		Text(Localizable.SpeedyPass.BottomSheet.cta)
			.textStyle(.header4)
			.foregroundColor(Asset.Colors.navyBlue.color)
			.frame(maxWidth: .infinity, alignment: .center)
			.padding(.top, Constants.UI.Padding.large)
	}

	private var parkingDescription: some View {
		Text(Localizable.SpeedyPass.BottomSheet.text)
			.textStyle(.body)
			.fixedSize(horizontal: false, vertical: true)
			.foregroundColor(Asset.Colors.tertiary.color)
			.frame(maxWidth: .infinity, alignment: .center)
			.layoutPriority(1)
			.padding(Constants.UI.Padding.small)
	}

	private var selectSeasonPassTitle: some View {
		Text(Localizable.SpeedyPass.BottomSheet.Select.text)
			.textStyle(.body)
			.foregroundColor(Asset.Colors.navyBlue.color)
			.frame(maxWidth: .infinity, alignment: .center)
			.padding(.bottom, Constants.UI.Padding.default)
	}

	private var buyButton: some View {
		Button(Localizable.SpeedyPass.BottomSheet.Daily.cta) {
			buySpeedyPassAction("")
		}
		.buttonStyle(PrimaryButtonStyle(isLoading: inProgress))
		.disabled(inProgress)
		.padding(Constants.UI.Padding.default)
	}

	@ViewBuilder
	private var passesCarouselView: some View {
		if passItems.isEmpty {
			emptyState
		} else {
			CarouselScrollView(
				items: passItems.map { pass in
					CarouselItem.passSelector(
						modelAction: CarouselItem.ModelAction(
							model: pass,
							detailsAction: { _ in
								copyPassAction(pass.mediaNumber ?? "")
							}
						)
					)
				},
				blankItem: .pass(
					modelAction: nil,
					addToWalletAction: nil,
					speedyPassAction: nil,
					hasAccessSpeedyLogo: false,
					deleteAction: nil
				),
				isLoading: false
			)
		}
	}

	private var divider: some View {
		ZStack {
			Rectangle()
				.frame(height: 1)
				.foregroundColor(.gray)
				.frame(maxWidth: .infinity)
			Text(Localizable.Common.Or.label)
				.textStyle(.smallBody)
				.padding(.leading, Layout.dividerSpacing)
				.padding(.trailing, Layout.dividerSpacing)
				.background(.white)
		}
		.padding(.leading, Constants.UI.Padding.default)
		.padding(.trailing, Constants.UI.Padding.default)
		.padding(.top, Constants.UI.Padding.default)
	}

	private var emptyState: some View {
		ZStack {
			Rectangle()
				.fill(.green).opacity(0.3)
			VStack(alignment: .leading, spacing: Layout.verticalSpacing) {
				Image(systemName: "info.circle")
				Text(Localizable.SpeedyPass.BottomSheet.Alert.title)
					.textStyle(.body)
				Text(Localizable.SpeedyPass.BottomSheet.Alert.content)
					.textStyle(.smallBody)
					.foregroundColor(.secondary)
				Button(Localizable.SpeedyPass.BottomSheet.Upload.cta) {
					uploadPassAction()
				}
				.buttonStyle(PrimaryButtonStyle())
				.frame(alignment: .center)
				.frame(maxWidth: .infinity)
			}
			.padding(Constants.UI.Padding.small)
			.frame(maxWidth: .infinity)
		}
		.frame(width: Layout.emptyStateWidth, height: Layout.emptyStateHeight)
		.cornerRadius(Constants.UI.cornerRadius)
	}
}

extension PassSelectView {
	@ViewBuilder
	private var alertView: some View {
		switch showAlert {
		case .messageWithActions(let title, let message, let primaryAction, let secondaryAction):
			AlertView(
				title: title,
				message: message,
				primaryCTATitle: Localizable.Action.continue,
				primaryCTAAction: primaryAction,
				secondaryCTATitle: Localizable.Action.cancel,
				secondaryCTAAction: secondaryAction
			)

		default:
			EmptyView()
		}
	}
}

struct PassSelectView_Previews: PreviewProvider {
	static var previews: some View {
		VStack {}
			.bottomSheet(isShown: .constant(true)) {
				PassSelectView(
					inProgress: false,
					passItems: [],
					buySpeedyPassAction: { _ in },
					copyPassAction: { _ in },
					uploadPassAction: {},
					hasSpeedyLogoAccess: true,
					showAlert: .init(projectedValue: .constant(DialogStateType.none))
				)
				.previewLayout(.sizeThatFits)
			}
			.border(.black)
	}
}

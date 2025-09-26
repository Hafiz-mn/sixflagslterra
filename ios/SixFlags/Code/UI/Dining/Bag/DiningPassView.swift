//
//  DiningPassView.swift
//  SixFlags
//
//  Created by Ada Jiang on 5/15/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let buttonYOffset = CGFloat(12)
}

struct DiningPassView: View {
	@Environment(\.dismiss) private var dismiss
	@Environment(\.safeAreaInsets) private var safeAreaInsets

	private let viewModel = ViewModelProvider.shared.getDiningPassViewModel()
	@ObservedObject private var state: StateObserver<DiningPassState, DiningPassAction>
	@State private var uploadPassView: UploadPassView?

	private var displayPassHolderSheet: Binding<Bool> {
		Binding(
			get: { state.value.displayPassHolderSheet },
			set: { _ in
				viewModel.onViewAction(action: .DismissPassHolderSheet())
			}
		)
	}

	init() {
		state = StateObserver(viewModel)
	}

	var body: some View {
		AnimatedNavigationHeader(
			headerColor: .clear,
			showSpinningLoader: state.value.inProgress,
			compactHeader: navigationBar,
			content: contentView
		)
		.sheet(isPresented: displayPassHolderSheet) {
			SelectPassHoldersView()
		}
		.fullScreenCover(item: $uploadPassView) { $0 }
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

	@ViewBuilder
	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		if !state.value.inProgress {
			VStack(alignment: .leading, spacing: Constants.UI.Padding.extraLarge) {
				headerView
				itemsList
				Spacer()
				buttons
			}
			.padding(.horizontal, Constants.UI.Padding.default)
			.frame(minHeight: UIScreen.main.bounds.height - Constants.UI.NavigationBar.height - safeAreaInsets.top - safeAreaInsets.bottom)
		}
	}

	private var headerView: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
			Text(Localizable.Restaurants.DiningPass.label)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.black.color)

			Text(Localizable.DiningPass.AvailableCredit.label)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.tertiary.color)

			creditTag(text: Localizable.DiningPass.AvailableMealCredits.text("\(state.value.mealCreditCount)"))
			creditTag(text: Localizable.DiningPass.AvailableSnackCredits.text("\(state.value.snackCreditCount)"))
		}
	}

	private var itemsList: some View {
		VStack(alignment: .leading, spacing: .zero) {
			Text(Localizable.DiningPass.EligibleItems.label)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.tertiary.color)

			ForEach(state.value.mealItems, id: \.self) { item in
				itemView(item: item)
			}
		}
	}

	private func creditTag(text: String) -> some View {
		HStack(spacing: Constants.UI.Padding.small) {
			Asset.Images.Passes.Coupons.Icons.dining.image
			Text(text)
				.textStyle(.buttonLarge)
				.frame(maxWidth: .infinity, alignment: .leading)
		}
		.padding(Constants.UI.Padding.large)
		.foregroundColor(Asset.Colors.darkGreen.color)
		.background(Asset.Colors.Pastel.green.color)
		.cornerRadius(Constants.UI.cornerRadius)
		.accessibilityElement(children: .ignore)
		.accessibilityIdentifier(UiTags.DiningPass().DINING_CREDIT_BANNER)
	}

	private func itemView(item: DiningPassMealUiModel) -> some View {
		VStack(spacing: Constants.UI.Padding.small) {
			HStack {
				Text(item.name)
					.textStyle(.bodySemiBold)
					.foregroundColor(Asset.Colors.black.color)
				Spacer()
				Text(item.priceText)
					.textStyle(.bodySemiBold)
					.foregroundColor(Asset.Colors.black.color)
					.accessibilityIdentifier(UiTags.DiningPass().ITEM_PRICE)
			}
			.padding(.top, Constants.UI.Padding.extraLarge)

			HStack(alignment: .top) {
				TagView(
					text: item.diningPlanLabel,
					image: Asset.Images.Passes.Coupons.Icons.dining.image,
					foregroundColor: Asset.Colors.darkGreen.color,
					backgroundColor: Asset.Colors.Pastel.green.color
				)
				.accessibilityIdentifier(UiTags.DiningPass().ITEM_PASS_TYPE)

				Spacer()

				Group {
					if item.hasCreditApplied {
						Button(Localizable.DiningPass.RemoveCredit.cta) {
							dismiss()
						}
						.buttonStyle(PrimaryButtonStyle(size: .small, shouldExpand: false))
						.accessibilityIdentifier(UiTags.DiningPass().REMOVE_CREDIT_CTA)
					}
				}
				.offset(y: Layout.buttonYOffset)
			}
			.padding(.bottom, Constants.UI.Padding.extraLarge)

			Separator()
		}
		.accessibilityElement(children: .contain)
		.accessibilityIdentifier(UiTags.DiningPass().ITEM)
	}

	@ViewBuilder
	private var buttons: some View {
		VStack(alignment: .center, spacing: Constants.UI.Padding.small) {
			// TODO: uncomment caption and CTA once Upload Pass flow is hooked up correctly with Applying Dining Pass flow
//			Text(Localizable.DiningPass.PassHolderScanned.caption)
//				.textStyle(.smallBody)
//				.foregroundColor(Asset.Colors.tertiary.color)
//
//			Button(Localizable.DiningPass.ScanNewPass.cta) {
//				uploadPassView = UploadPassView()
//			}
//			.buttonStyle(SecondaryButtonStyle())
//			.accessibilityIdentifier(UiTags.DiningPass().SCAN_PASS_CTA)

			Button("Make Changes") { //TODO: localize
				dismiss()
			}
			.buttonStyle(PrimaryButtonStyle())
			.accessibilityIdentifier(UiTags.Common().DONE) // TODO: accessibility

			Button(Localizable.Action.done) {
				dismiss()
			}
			.buttonStyle(PrimaryButtonStyle())
			.accessibilityIdentifier(UiTags.Common().DONE)
		}
	}
}

struct DiningPassView_Previews: PreviewProvider {
	static var previews: some View {
		DiningPassView()
	}
}

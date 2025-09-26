//
//  MenuItemDetailView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/4/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let imageSize = CGSize(width: 64, height: 64)
	static let shadowRadius = CGFloat(40)
	static let shadowY = CGFloat(-20)
}

struct MenuItemDetailView: View {
	@Environment(\.dismiss) private var dismiss

	@StateObject private var viewModel: ViewModel

	@State private var buttonsViewHeight: CGFloat = .zero
	@State private var shouldPresentCustomizeMeal = false
	private let itemID: MenuItemID
	private let isUpdatingItem: Bool

	init(itemID: MenuItemID, cartItemID: CartItemID?) {
		self.itemID = itemID
		_viewModel = StateObject(wrappedValue: ViewModel(itemID: itemID, cartItemID: cartItemID))
		isUpdatingItem = cartItemID != nil
	}

	var body: some View {
		ZStack {
			HeroViewNavigationHeader(
				heroView: heroView,
				showSpinningLoader: viewModel.inProgress,
				isSheet: true,
				compactHeader: navigationBarView,
				content: contentView
			)
			buttonsView
			toastView
			alertView
		}
		.sheet(isPresented: $shouldPresentCustomizeMeal) {
			CustomizeMealView(itemID: itemID)
		}
		.animation(.easeInOut, value: shouldPresentCustomizeMeal)
		.onChange(of: viewModel.shouldNavigateBack) { shouldNavigateBack in
			if shouldNavigateBack {
				dismiss()
			}
		}
	}

	private func heroView() -> some View {
		KFImage(URL(string: viewModel.heroImageURL))
			.placeholder(shouldExpand: false)
			.resizable()
			.scaledToFillContentShape()
			.accessibilityIdentifier(UiTags.MenuItem().HEADER_IMAGE)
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
		.padding(.top)
		.animation(.linear(duration: Constants.UI.AnimationDuration.fast), value: scrolled)
	}

	@ViewBuilder
	private func contentView(scrollViewProxy: ScrollViewProxy, didPull: Bool) -> some View {
		if !viewModel.inProgress {
			VStack(spacing: .zero) {
				headerView
				menuItemsList
				nutritionView
				quantityControl
			}
			.padding(.vertical, Constants.UI.Padding.extraLarge)
			.padding(.horizontal, Constants.UI.Padding.default)
			.padding(.bottom, buttonsViewHeight)
		}
	}

	private var headerView: some View {
		VStack(alignment: .leading, spacing: .zero) {
			Text(viewModel.itemName)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.black.color)
				.fixedSize(horizontal: false, vertical: true)
				.padding(.bottom, Constants.UI.Padding.small)
				.accessibilityIdentifier(UiTags.MenuItem().ITEM_NAME)

			Text(viewModel.calorieCaption)
				.textStyle(.body)
				.foregroundColor(Asset.Colors.tertiary.color)
				.padding(.bottom, Constants.UI.Padding.extraLarge)
				.accessibilityIdentifier(UiTags.Common().HEADER_SUBTITLE)

			if !viewModel.description.isEmpty {
				Text(viewModel.description)
					.textStyle(.body)
					.foregroundColor(Asset.Colors.black.color)
					.fixedSize(horizontal: false, vertical: true)
					.padding(.bottom, Constants.UI.Padding.extraLarge)
					.accessibilityIdentifier(UiTags.MenuItem().ITEM_DESCRIPTION)
			}

			Text(viewModel.priceText)
				.textStyle(.header5)
				.foregroundColor(Asset.Colors.black.color)
				.padding(.bottom, Constants.UI.Padding.small)
				.accessibilityIdentifier(UiTags.Dining().MENU_PRICE)

			Separator()
		}
		.frame(maxWidth: .infinity, alignment: .leading)
	}

	private var menuItemsList: some View {
		VStack(spacing: .zero) {
			ForEach(viewModel.itemExtras, id: \.self) { item in
				if let header = item as? MenuItemOptionUiModel.Header {
					itemHeader(header: header)
				} else if let item = item as? MenuItemOptionUiModel.SingleSelectOption {
					singleSelectOptionView(item: item)
				} else if let item = item as? MenuItemOptionUiModel.MultiSelectOption {
					multiSelectOptionView(item: item)
				}
			}
		}
	}

	private func itemHeader(header: MenuItemOptionUiModel.Header) -> some View {
		HStack {
			Text(header.title)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.black.color)

			Spacer()

			if header.showRequiredPill {
				TagView(
					text: Localizable.MenuDetail.Content.required,
					foregroundColor: Asset.Colors.black.color,
					backgroundColor: Asset.Colors.tertiaryLight.color
				)
				.accessibilityIdentifier(UiTags.MenuItem().PILL_LABEL)
			}
		}
		.padding(.top, Constants.UI.Padding.extraLarge)
		.padding(.bottom, Constants.UI.Padding.small)
	}

	private func singleSelectOptionView(item: MenuItemOptionUiModel.SingleSelectOption) -> some View {
		VStack(spacing: .zero) {
			HStack(alignment: .center, spacing: Constants.UI.Padding.large) {
				KFImage(URL(string: item.imageUrl))
					.placeholder {
						Asset.Images.Dining.menuItemPlaceholder.image
							.resizable()
					}
					.resizable()
					.scaledToFillContentShape()
					.frame(size: Layout.imageSize)
					.cornerRadius(Constants.UI.cornerRadius)

				VStack(alignment: .leading, spacing: .zero) {
					Text(item.title)
						.textStyle(.smallBodySemiBold)
						.foregroundColor(Asset.Colors.black.color)
						.fixedSize(horizontal: false, vertical: true)
						.accessibilityIdentifier(UiTags.MenuItem().MENU_OPTION_TITLE)

					Text(item.calories)
						.textStyle(.smallBody)
						.foregroundColor(Asset.Colors.tertiary.color)
						.accessibilityIdentifier(UiTags.MenuItem().MENU_OPTION_CALORIE)

					Text(item.price)
						.textStyle(.smallBody)
						.foregroundColor(Asset.Colors.black.color)
				}
				.frame(maxWidth: .infinity, alignment: .leading)

				Spacer()

				SelectorButton(
					type: .single,
					selectedState: item.isSelected.selectedState,
					action: {
						viewModel.toggleOption(itemID: item.id)
					}
				)
				.accessibilityIdentifier(UiTags.MenuItem().MENU_OPTION_SELECTOR)
			}
			.padding(.vertical, Constants.UI.Padding.default)
			.accessibilityElement(children: .contain)
			.accessibilityIdentifier(UiTags.MenuItem().MENU_OPTION_ITEM)
			Separator()
		}
	}

	private func multiSelectOptionView(item: MenuItemOptionUiModel.MultiSelectOption) -> some View {
		VStack(spacing: .zero) {
			HStack(alignment: .center, spacing: Constants.UI.Padding.small) {
				Text(item.title)
					.textStyle(.smallBodySemiBold)
					.foregroundColor(Asset.Colors.black.color)
					.fixedSize(horizontal: false, vertical: true)
					.accessibilityIdentifier(UiTags.MenuItem().MENU_EXTRA_TITLE)

				Spacer()

				Text(item.calories)
					.textStyle(.smallBody)
					.foregroundColor(Asset.Colors.tertiary.color)
					.accessibilityIdentifier(UiTags.MenuItem().MENU_EXTRA_CALORIE)

				Text(item.price)
					.textStyle(.smallBody)
					.foregroundColor(Asset.Colors.black.color)
					.accessibilityIdentifier(UiTags.MenuItem().MENU_EXTRA_PRICE)

				SelectorButton(
					type: .multi,
					selectedState: item.isSelected.selectedState,
					action: {
						viewModel.toggleOption(itemID: item.id)
					}
				)
				.accessibilityIdentifier(UiTags.MenuItem().MENU_EXTRA_CHECKBOX)
			}
			.padding(.vertical, Constants.UI.Padding.default)
			.accessibilityElement(children: .contain)
			.accessibilityIdentifier(UiTags.MenuItem().MENU_EXTRA_ITEM)

			Separator()
		}
	}

	private var nutritionView: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
			Text(Localizable.MenuDetail.Nutrition.title)
				.textStyle(.body)
				.foregroundColor(Asset.Colors.black.color)

			Text(Localizable.MenuDetail.Allergens.caption)
				.textStyle(.body)
				.foregroundColor(Asset.Colors.black.color.opacity(0.7))
				.accessibilityIdentifier(UiTags.MenuItem().ITEM_DESCRIPTION)
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.padding(.top, Constants.UI.Padding.extraLarge)
		.padding(.bottom, Constants.UI.Padding.default)
	}

	private var quantityControl: some View {
		VStack(spacing: Constants.UI.Padding.extraLarge) {
			QuantityControlView(
				size: .large,
				quantityText: viewModel.quantityString,
				onPlusTap: {
					viewModel.incrementQuantity()
				},
				onMinusTap: {
					viewModel.decrementQuantity()
				}
			)
			.frame(maxWidth: .infinity, alignment: .center)

			Separator()
		}
		.padding(.vertical, Constants.UI.Padding.default)
	}

	@ViewBuilder
	private var buttonsView: some View {
		if !viewModel.inProgress && viewModel.showFooterActions {
			VStack {
				Spacer()

				VStack(spacing: Constants.UI.Padding.small) {
					if viewModel.showCustomizeCTA {
						Button(Localizable.MenuDetail.Action.customize) {
							viewModel.trackFoodCustomizeIntent()
							shouldPresentCustomizeMeal = true
						}
						.buttonStyle(SecondaryButtonStyle())
						.accessibilityIdentifier(UiTags.MenuItem().CUSTOMIZE_MEAL)
					}

					Button(viewModel.bagCTAText) {
						viewModel.addToBag()
					}
					.buttonStyle(PrimaryButtonStyle())
					.disabled(!viewModel.isBagCTAEnable)
					.accessibilityIdentifier(isUpdatingItem ? UiTags.MenuItem().UPDATE_ITEM : UiTags.MenuItem().ADD_TO_BAG)
				}
				.padding(.top, Constants.UI.Padding.extraLarge)
				.padding(.bottom, Constants.UI.Padding.small)
				.padding(.horizontal, Constants.UI.Padding.default)
				.background(
					GeometryReader { geometry in
						Asset.Colors.white.color
							.ignoresSafeArea()
							.shadow(
								color: Asset.Colors.black.color.opacity(0.2),
								radius: Layout.shadowRadius,
								x: .zero,
								y: Layout.shadowY
							)
							.preference(
								key: FramePreferenceKey.self,
								value: geometry.frame(in: .global)
							)
							.onPreferenceChange(FramePreferenceKey.self) { frame in
								buttonsViewHeight = frame.height
							}
					}
				)
			}
		}
	}

	@ViewBuilder
	private var toastView: some View {
		VStack {
			switch viewModel.toastState {
			case .alert(let message):
				ToastHeader(
					leadingView: {
						Asset.Images.Home.sparkles.image
					},
					textContentView: {
						Text(message)
					}
				)
			case .alertWithAction(let message, let action):
				ToastHeader(
					leadingView: {
						Asset.Images.Home.sparkles.image
					},
					trailingButton: {
						Button(
							action: {
								withAnimation {
									action()
								}
							},
							label: { Image(Asset.Images.Common.close.name) }
						)
					},
					textContentView: {
						Text(message)
					}
				)
			case .unknown, .none:
				EmptyView()
			}
			Spacer()
		}
		.padding(.horizontal, Constants.UI.Padding.default)
		.padding(.top)
	}

	@ViewBuilder
	private var alertView: some View {
		switch viewModel.dialogState {
		case .messageWithActions(let title, _, let primaryAction, let secondaryAction):
			AlertView(
				title: title,
				primaryCTATitle: Localizable.Bag.RemoveAlert.action,
				primaryCTAAction: primaryAction,
				primaryCTATag: UiTags.Checkout().REMOVE_ITEM,
				secondaryCTATitle: Localizable.Action.cancel,
				secondaryCTAAction: secondaryAction,
				secondaryCTATag: UiTags.Checkout().CANCEL_REMOVE_ITEM,
				closeAction: secondaryAction
			)
		default:
			EmptyView()
		}
	}
}

//
//  RestaurantView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/29/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let mobileSpacing = CGFloat(4)
	static let mobileIconSize = CGSize(width: 20, height: 20)
	static let headerBottomPadding = CGFloat(40)
	static let filterViewHeight = CGFloat(60)
	static let shadowPadding = CGFloat(-30)
	static let searchTopPadding = CGFloat(4)
	static let bottomButtonPadding = CGFloat(70)
}

struct RestaurantView: View {
	@Environment(\.dismiss) private var dismiss
	@Environment(\.safeAreaInsets) private var safeAreaInsets

	@StateObject private var viewModel: ViewModel
	@State private var filterFrameCenter: CGPoint = .zero
	@State private var hasFilterReachedTop = false
	@State private var sheet: Sheet?
	@State private var fullScreenCover: FullScreenCover?

	private let restaurantID: RestaurantID

	@State private var showRefreshPill = true

	init(restaurantID: RestaurantID) {
		self.restaurantID = restaurantID
		_viewModel = StateObject(wrappedValue: ViewModel(restaurantID: restaurantID))
	}

	var body: some View {
		ZStack(alignment: .top) {
			HeroViewNavigationHeader(
				heroView: heroView,
				isRefreshing: viewModel.isRefreshing,
				compactHeader: navigationBarView,
				content: contentView,
				errorView: errorView()
			)
			filterScrollView
			viewBagButton
			searchOverlayView
			alertView
			pullToRefreshPill
		}
		.animation(.easeInOut(duration: Constants.UI.AnimationDuration.default), value: viewModel.isSearching)
		.animation(.easeInOut, value: showRefreshPill)
		.sheet(item: $sheet) { $0.destination }
		.fullScreenCover(item: $fullScreenCover) { $0.destination }
		.onChange(of: viewModel.shouldNavigateBack) { shouldNavigateBack in
			if shouldNavigateBack {
				dismiss()
			}
		}
	}

	private func heroView() -> some View {
		ZStack(alignment: .top) {
			KFImage(viewModel.heroImageURL)
				.placeholder(shouldExpand: false)
				.resizable()
				.scaledToFillContentShape()
				.accessibilityIdentifier(UiTags.Navigation().HEADER_IMAGE)

			if let url = viewModel.shareURL {
				NavigationBarView(
					trailingView: {
						ShareButton() {
							sheet = .share(url)
						}
					},
					backgroundColor: .clear
				)
				.padding(.top, safeAreaInsets.top)
			}
		}
	}

	private func navigationBarView(scrolled: Bool) -> some View {
		NavigationBarView(
			titleView: {
				if !viewModel.isRefreshing {
					Text(viewModel.restaurantName)
						.textStyle(.bodySemiBold)
						.foregroundColor(scrolled ? Asset.Colors.navyBlue.color : .clear)
						.animation(.easeInOut, value: scrolled)
				} else {
					Spacer()
				}
			},
			leadingView: {
				if viewModel.shareURL != nil {
					NavigationCloseButton() {
						viewModel.navigateBack()
					}
				} else {
					Spacer()
				}
			},
			trailingView: {
				if viewModel.shareURL == nil {
					NavigationCloseButton() {
						viewModel.navigateBack()
					}
				} else {
					Spacer()
				}
			},
			backgroundColor: scrolled ? Asset.Colors.white.color : .clear,
			roundCorners: false
		)
		.animation(.linear(duration: Constants.UI.AnimationDuration.fast), value: scrolled)
	}

	@ViewBuilder
	private var sponsorView: some View {
		if let sponsor = viewModel.sponsor {
			SponsorLogoView(
				model: sponsor,
				maxHeight: .large
			)
			.border(edges: [.bottom])
		}
	}

	private func contentView(scrollViewProxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(alignment: .leading, spacing: .zero) {
			if viewModel.inProgress {
				LoadingListView(itemCount: Constants.UI.LoadingItemCount.large, contentType: .card(size: .small))
			} else if viewModel.errorMessage == nil {
				sponsorView
				contentHeaderView
				filterSpacer
				searchPlaceholder
				itemList
			}
		}
		.padding(.bottom, Layout.bottomButtonPadding + Constants.UI.Padding.extraLarge)
		.background(Asset.Colors.white.color)
		.roundedCorners(top: true)
		.onChange(of: viewModel.filters.first(where: { $0.isSelected })) { selectedFilter in
			withAnimation {
				if let selectedFilter {
					scrollViewProxy.scrollTo(
						selectedFilter.categoryId,
						anchor: UnitPoint(x: 0, y: (safeAreaInsets.top + Constants.UI.NavigationBar.height + Layout.filterViewHeight + Constants.UI.Padding.default) / UIScreen.main.bounds.height)
					)
				}
			}
		}
		.onChange(of: didPull) { didPull in
			if didPull {
				showRefreshPill = false
			} else {
				viewModel.refresh()
			}
		}
	}

	@ViewBuilder
	private var locationToast: some View {
		if let locationToastMessage = viewModel.locationToastMessage, viewModel.showFoodOrderingPill {
			ToastHeader(
				leadingView: {
					Asset.Images.Common.mapPinFilled.image
				},
				trailingButton: {
					Button(
						action: viewModel.dismissLocationNotice,
						label: { Image(Asset.Images.Common.close.name) }
					)
				},
				textContentView: {
					locationToastText(
						fullString: locationToastMessage,
						highlighted: Localizable.RestaurantMenu.LocationToast.buttonText
					)
					.fixedSize(horizontal: false, vertical: true)
					.onTapGesture {
						viewModel.trackSettingsRedirect()
						UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
					}
				}
			)
		}
	}

	private func locationToastText(fullString: String, highlighted: String) -> Text {
		guard !fullString.isEmpty && !highlighted.isEmpty else {
			return Text(fullString)
		}
		let parts = fullString.components(separatedBy: highlighted)
		guard parts.count == 2, let beginning = parts.first, let ending = parts.last else {
			return Text(fullString)
		}
		let highlight = Text(highlighted).foregroundColor(Asset.Colors.darkBlue.color)
		return Text(beginning) + highlight + Text(ending)
	}

	private var contentHeaderView: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
			locationToast
				.frame(maxHeight: .infinity)
				.padding(.bottom, Constants.UI.Padding.large)

			if viewModel.showDiningPassPill {
				TagView(
					text: Localizable.RestaurantMenu.AcceptsDiningPass.label,
					image: Asset.Images.Passes.Coupons.Icons.dining.image,
					foregroundColor: Asset.Colors.darkGreen.color,
					backgroundColor: Asset.Colors.Pastel.green.color
				)
				.accessibilityIdentifier(UiTags.Dining().RESTAURANT_DINING_PASS)
			}

			Text(viewModel.restaurantName)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.black.color)
				.accessibilityIdentifier(UiTags.Dining().RESTAURANT_TITLE)

			if viewModel.showFoodOrderingPill {
				HStack(spacing: Layout.mobileSpacing) {
					Image(Asset.Images.Common.mobileFoodOrdering.name)
						.resizable()
						.frame(size: Layout.mobileIconSize)
					Text(Localizable.Home.RestaurantsMobileOrdering.label)
						.textStyle(.smallBodySemiBold)
						.foregroundColor(Asset.Colors.darkGreen.color)
				}
				.accessibilityElement(children: .ignore)
				.accessibilityIdentifier(UiTags.Dining().RESTAURANT_MOBILE_ORDERING)
			}

			if !viewModel.restaurantDescription.isEmpty {
				Text(viewModel.restaurantDescription)
					.textStyle(.smallBodySemiBold)
					.foregroundColor(Asset.Colors.tertiary.color)
					.accessibilityIdentifier(UiTags.Dining().RESTAURANT_DESCRIPTION)
			}
		}
		.padding(.top, Constants.UI.Padding.extraLarge)
		.padding(.bottom, Layout.headerBottomPadding)
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	private var filterSpacer: some View {
		Rectangle()
			.fill(Asset.Colors.white.color)
			.frame(height: Layout.filterViewHeight)
			.background(
				GeometryReader { geometry in
					Color.clear
						.preference(
							key: FramePreferenceKey.self,
							value: geometry.frame(in: .global)
						)
				}
			)
			.onPreferenceChange(FramePreferenceKey.self) { filterFrame in
				let maxYNavBar = safeAreaInsets.top + Constants.UI.NavigationBar.height
				let filterY = max(filterFrame.minY, maxYNavBar)
				filterFrameCenter = CGPoint(
					x: filterFrame.midX,
					y: filterY + Layout.filterViewHeight / 2
				)
				hasFilterReachedTop = filterY <= maxYNavBar
			}
	}

	@ViewBuilder
	private var filterScrollView: some View {
		if !viewModel.inProgress && viewModel.errorMessage == nil {
			FilterScrollView(
				filterItems: viewModel.filters,
				shouldDimUnselected: false,
				onFilterTapped: { filter in
					// prevent user from deselecting, should this be handled by KMP ?
					if filter.categoryId != viewModel.filters.first(where: { $0.isSelected })?.categoryId {
						viewModel.selectCategory(id: filter.categoryId)
					}
				}
			)
			.frame(height: Layout.filterViewHeight, alignment: .top)
			.background(
				Asset.Colors.white.color
					.shadow()
					.mask(
						Rectangle()
							.padding(.bottom, hasFilterReachedTop ? Layout.shadowPadding : 0)
					)
			)
			.position(filterFrameCenter)
			.ignoresSafeArea(.all)
		}
	}

	private var searchPlaceholder: some View {
		SearchPlaceholder(placeholder: Localizable.RestaurantMenu.Search.placeholder) {
			viewModel.toggleSearch(shouldClearSearchText: false)
		}
	}

	@ViewBuilder
	private var viewBagButton: some View {
		if !viewModel.inProgress && viewModel.errorMessage == nil && viewModel.displayBagCTA {
			Button(viewModel.bagCTAText) {
				fullScreenCover = .bag(restaurantID)
			}
			.buttonStyle(PrimaryButtonStyle())
			.frame(maxHeight: .infinity, alignment: .bottom)
			.padding(.horizontal, Constants.UI.Padding.default)
			.padding(.bottom, Constants.UI.Padding.small)
		}
	}

	@ViewBuilder
	private var searchOverlayView: some View {
		if !viewModel.inProgress && viewModel.errorMessage == nil && viewModel.isSearching {
			SearchOverlayView(
				searchPlaceholder: Localizable.RestaurantMenu.Search.placeholder,
				searchCaptionText: viewModel.searchResultCaption,
				cancelAction: {
					viewModel.toggleSearch(shouldClearSearchText: true)
				},
				onTextChanged: viewModel.searchMenu,
				resultList: {
					itemList
				}
			)
		}
	}

	private var itemList: some View {
		LazyVStack(alignment: .leading, spacing: .zero) {
			ForEach(viewModel.menuItems, id: \.self) { item in
				itemView(item: item)
			}
		}
		.padding(.horizontal, Constants.UI.Padding.default)
		.animation(nil, value: viewModel.isSearching)
	}

	@ViewBuilder
	private func itemView(item: MenuUiModel) -> some View {
		if let model = item as? MenuUiModel.HeaderUiModel {
			Text(model.title)
				.textStyle(.header5)
				.foregroundColor(Asset.Colors.black.color)
				.padding(.top, Constants.UI.Padding.default)
				.id(model.categoryId)
		} else if let model = item as? MenuUiModel.MenuItemUiModelSimpleItemUiModel {
			VStack(alignment: .leading, spacing: .zero) {
				Text(model.title)
					.textStyle(.smallBodySemiBold)
					.foregroundColor(Asset.Colors.black.color)
					.padding(.vertical, Constants.UI.Padding.default)
					.accessibilityIdentifier(UiTags.Dining().MENU_TITLE)
				Separator()
			}
		} else if let model = item as? MenuUiModel.MenuItemUiModelRichItemUiModel {
			Button(
				action: {
					viewModel.trackSelectFood(withID: model.id)
					sheet = .menuItem(model.id)
				},
				label: {
					MenuItemView(model: model)
				}
			)
			Separator()
		}
	}

	@ViewBuilder
	private var alertView: some View {
		switch viewModel.dialogState {
		case .messageWithActions(let title, let message, let primaryAction, let secondaryAction):
			AlertView(
				title: title,
				message: message,
				primaryCTATitle: Localizable.Action.continue,
				primaryCTAAction: primaryAction,
				secondaryCTATitle: Localizable.Action.cancel,
				secondaryCTAAction: secondaryAction,
				closeAction: secondaryAction
			)
		default:
			EmptyView()
		}
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = viewModel.errorMessage {
			return FullScreenErrorView(caption: error, tryAgainAction: viewModel.retry)
		} else {
			return nil
		}
	}

	@ViewBuilder
	private var pullToRefreshPill: some View {
		if showRefreshPill {
			PullToRefreshPill()
				.onAppear {
					DispatchQueue.main.asyncAfter(deadline: .now() + Constants.UI.refreshPillDuration) {
						showRefreshPill = false
					}
				}
		}
	}
}

extension RestaurantView {
	private enum Sheet: Identifiable {
		case menuItem(MenuItemID)
		case share(URL)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .menuItem(let itemID):
				MenuItemDetailView(itemID: itemID, cartItemID: nil)
			case .share(let url):
				ShareView(url: url)
			}
		}

		var id: String {
			switch self {
			case .menuItem(let itemID):
				return itemID
			case .share(let url):
				return url.absoluteString
			}
		}
	}

	private enum FullScreenCover: Identifiable {
		case bag(RestaurantID)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .bag(let id):
				BagView(restaurantID: id)
			}
		}

		var id: String {
			switch self {
			case .bag:
				return "BagView"
			}
		}
	}
}

struct RestaurantView_Previews: PreviewProvider {
	static var previews: some View {
		RestaurantView(restaurantID: 1)
	}
}

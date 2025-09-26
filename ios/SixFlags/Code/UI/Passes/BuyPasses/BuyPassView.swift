//
//  BuyPassView.swift
//  SixFlags
//
//  Created by Robert Deans on 3/29/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let titleSpacing = CGFloat(10)
	static let headerHeight = CGFloat(85)
	static let membershipTop = CGFloat(25)
	static let contentID = "contentID"
	static let scrollAnchor = UnitPoint(x: 0.5, y: 0.1)
	static let passTitleFont = Font.custom(TextStyle.FontName.bold.rawValue, size: 16)
}

struct BuyPassView: View {
	@Environment(\.dismiss) private var dismiss
	@StateObject private var viewModel: ViewModel
	@State private var passDetailsView: BuyPassDetailsView?
	@State private var expandPasses = false
	@State private var expandPas = false
	@State private var safariView: SafariView?
	private var passesSpacing: CGFloat {
		expandPasses
		? Constants.UI.Padding.default
		: -(BuyPassCardView.onApperHeight / 1.6)
	}

	private var parkID: ParkID?

	/// Within the AtPark flow, `parkID` can be nil and is assigned internally by the ParkRepository
	/// When initializing outside of a park, a `parkID` must be provided to fetch park-specific passes
	init(parkID: ParkID?) {
		self.parkID = parkID
		_viewModel = StateObject(wrappedValue: ViewModel(parkID: parkID))
	}

	var body: some View {
		AnimatedNavigationHeader(
			headerColor: .clear,
			showSpinningLoader: viewModel.inProgress,
			compactHeader: navigationBar,
			content: content,
			errorView: errorView()
		)
		.fullScreenCover(item: $passDetailsView) { $0 }
		.sheet(item: $safariView) { $0 }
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

	private var titleHeader: some View {
		VStack(spacing: Layout.titleSpacing) {
			Text(viewModel.parkName)
				.textStyle(.header6)
				.frame(maxWidth: .infinity, alignment: .leading)
				.accessibilityIdentifier(UiTags.Common().HEADER_SUBTITLE)
			Text(Localizable.BuyPass.Header.text)
				.textStyle(.header4)
				.frame(maxWidth: .infinity, alignment: .leading)
				.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
		}
		.foregroundColor(Asset.Colors.navyBlue.color)
		.padding(.bottom, Constants.UI.Padding.default)
		.frame(height: Layout.headerHeight)
	}

	private func content(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(spacing: .zero) {
			titleHeader
			if !viewModel.inProgress && viewModel.error == nil {
				VStack {
					passTitleView
					passesCardList(passes: viewModel.passes)
					membershipsTitleView
					passesCardList(passes: viewModel.memberships)
				}
			}
		}
		.padding([.horizontal, .bottom], Constants.UI.Padding.default)
		.id(Layout.contentID)
	}

	// MARK: - Construct UI For Pass header View
	private var passTitleView: some View {
		Group {
			if !viewModel.passes.isEmpty {
				Text(Localizable.BottomNavigation.Passes.label)
					.font(Layout.passTitleFont)
					.textCase(.uppercase)
					.frame(maxWidth: .infinity, alignment: .leading)
					.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
			} else {
				EmptyView()
			}
		}
	}
	// MARK: - Construct UI For Memberships header View
	private var membershipsTitleView: some View {
		Group {
			if !viewModel.memberships.isEmpty {
				Text(Localizable.BuyPass.Memberships.title)
					.font(Layout.passTitleFont)
					.textCase(.uppercase)
					.frame(maxWidth: .infinity, alignment: .leading)
					.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
					.padding([.vertical], Layout.membershipTop)
			} else {
				EmptyView()
			}
		}
	}

	private func passesCardList(passes: [PassProductUiModel]) -> some View {
		ScrollViewReader { proxy in
			VStack(spacing: passesSpacing) {
				ForEach(passes) { pass in
					BuyPassCardView(
						pass,
						onCTATapped: { passID in
							passDetailsView = BuyPassDetailsView(parkID: self.parkID, selectedProductID: passID)
						},
						onBuyNowTapped: { _ in
							if let buyPassURL = URL(string: pass.purchaseUrl) {
								safariView = SafariView(url: buyPassURL)
							}
						}
					)
					.id(pass.id)
					.accessibilityElement(children: .contain)
					.accessibilityIdentifier(UiTags.BuyPass().PASS_CARD)
					.onTapGesture {
						// Toggle the expansion state with animation
						withAnimation(.easeInOut) {
							expandPasses.toggle()
						}
						// Scroll to the relevant item with a slight delay
						DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
							if expandPasses {
								withAnimation(.easeInOut) {
									proxy.scrollTo(
										pass.id,
										anchor: Layout.scrollAnchor
									)
								}
							} else {
								withAnimation(.easeInOut) {
									proxy.scrollTo(Layout.contentID, anchor: .top)
								}
							}
						}
					}
				}
			}
		}
	}
	private func errorView() -> FullScreenErrorView? {
		if let error = viewModel.error {
			return FullScreenErrorView(caption: error) {
				viewModel.retry()
			}
		} else {
			return nil
		}
	}
}
extension PassProductUiModel: Identifiable {}

struct BuyPassView_Previews: PreviewProvider {
	static var previews: some View {
		BuyPassView(parkID: 1)
	}
}

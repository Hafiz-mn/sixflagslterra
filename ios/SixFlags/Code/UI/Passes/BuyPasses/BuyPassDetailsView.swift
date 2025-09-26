//
//  BuyPassDetailsView.swift
//  SixFlags
//
//  Created by Robert Deans on 4/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Introspect
import SixFlagsKMM
import SwiftUI

struct BuyPassDetailsView: View {
	let id: String

	@Environment(\.dismiss) private var dismiss
	@ObservedObject private var viewModel: ViewModel
	@State private var safariView: SafariView?

	/// Within the AtPark flow, `parkID` can be nil and is assigned internally by the ParkRepository
	/// When initializing outside of a park, a `parkID` must be provided to fetch park-specific passes
	init(parkID: ParkID?, selectedProductID: String) {
		id = selectedProductID
		viewModel = ViewModel(
			parkID: parkID,
			selectedProductID: selectedProductID
		)
	}

	var body: some View {
		ZStack(alignment: .top) {
			TabView(selection: Binding($viewModel.pageIndex)) {
				ForEach(Array(viewModel.passes.enumerated()), id: \.element) { index, pass in
					PassDetailsCardView(
						pass: pass,
						groupPassOptions: pass.isGroupPass() ? viewModel.groupPassOptions : [],
						onBuyPassTapped: {
							viewModel.trackBuyPassIntent(withPassID: pass.id)
							if let buyPassURL = URL(string: pass.purchaseUrl) {
								safariView = SafariView(url: buyPassURL)
							}
						},
						onGroupPassTapped: { options in
							viewModel.trackBuyPassIntent(withPassID: pass.id)
							if let groupPassURL = URL(string: options.url) {
								safariView = SafariView(url: groupPassURL)
							}
						}
					)
					.tag(index)
				}
			}
			.tabViewStyle(.page(indexDisplayMode: .never))
			.ignoresSafeArea()
			.introspectPagedTabView { _, scrollView in
				scrollView.bounces = false
			}

			VStack {
				Spacer()
				if viewModel.passes.count > 1 {
					PageIndexView(
						numberOfPages: viewModel.passes.count,
						currentIndex: viewModel.pageIndex,
						fillColor: Asset.Colors.white.color
					)
					.padding(.bottom, Constants.UI.Padding.screenBottom)
					.accessibilityElement(children: .ignore)
					.accessibilityIdentifier(UiTags.BuyPass().PASS_SCROLL)
				}
			}

			NavigationBarButton(
				backgroundColor: Asset.Colors.black.color.opacity(0.1),
				image: Asset.Images.Common.close.image,
				action: {
					dismiss()
				}
			)
			.frame(maxWidth: .infinity, alignment: .trailing)
			.padding(Constants.UI.Padding.default)
			.accessibilityIdentifier(UiTags.Common().CLOSE_BUTTON)
		}
		.sheet(item: $safariView) { $0 }
	}
}

extension BuyPassDetailsView: Identifiable {}

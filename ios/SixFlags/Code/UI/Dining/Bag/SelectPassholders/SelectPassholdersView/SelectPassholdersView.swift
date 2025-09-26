//
//  SelectPassholdersView.swift
//  SixFlags
//
//  Created by Krishnarjun Dutta on 29/02/24.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI
// MARK: - 📐 Layout
private enum Layout {
	static let headerTopSpacing: CGFloat = 16
	static let leadingSpacing: CGFloat = 20
	static let internalSpacing: CGFloat = 20
	static let listTopSpacing: CGFloat = 20
	static let navigationTopSpacing: CGFloat = 40
	static let subHeaderFont = Font.custom(TextStyle.FontName.regular.rawValue, size: 12)
}
// MARK: - 🎨 View Definition
struct SelectPassholdersView: View {
	// MARK: - 🌐 Environment Properties
	@Environment(\.dismiss) private var dismiss
	// MARK: - 📦 Properties
	@State private var expandedSections: Set<Int> = []
	@State private var expandedCells: CreditDetailsUiModel?
	@State private var isPresentingDetailView = false
	@StateObject var viewModel: ViewModel
	// MARK: - 🔄 Variables
	let navHeader: String
	let subNavHeader: String

	// MARK: - 🛠️ Initializers
	init(navHeader: String = "", section: [PassDetailsUiModel] = [PassDetailsUiModel](), subNavHeader: String = "") {
		self.navHeader = navHeader
		self.subNavHeader = subNavHeader
		_viewModel = StateObject(wrappedValue: ViewModel())
	}
	// MARK: - 🎨 View Body
	var body: some View {
		NavigationView {
			VStack {
				AnimatedNavigationHeader(
					headerColor: .clear,
					compactHeader: navigationBarView,
					content: contentView
				)
				.padding(.top, Layout.headerTopSpacing)
				bottomButtonStack
					.padding([.leading, .trailing], Layout.leadingSpacing)
			}
		}
		.navigationBarHidden(true)
	}
	// MARK: - ⚙️ Setup Navigation View
	private func navigationBarView(hasScrolled: Bool) -> some View {
		EmptyView()
	}
	// MARK: - 🎨 Content View
	@ViewBuilder
	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		if viewModel.inProgress {
			loadingView
		} else {
			VStack {
				header
				subHeader
			}
			.padding(.top, -Layout.navigationTopSpacing)
			VStack(alignment: .leading) {
				passholderListView
			}
			.padding([.leading, .trailing], Layout.leadingSpacing)
			.padding(.top, Layout.listTopSpacing)
		}
	}
	private var loadingView: some View {
		LoadingListView(itemCount: Constants.UI.LoadingItemCount.small, contentType: .card(size: .small))
	}
	// MARK: - 🏗️ Construct UI With Action For Cancel and Done Buttons
	private var bottomButtonStack: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			Button(Localizable.DiningPass.RemoveCredit.cta) {
				viewModel.clearCredits()
				dismiss()
			}
			.buttonStyle(SecondaryButtonStyle())
			.accessibilityIdentifier(UiTags.Checkout().DINING_PASS_CTA)
			.disabled(!viewModel.isCreditSelected)
			Button(Localizable.General.Action.proceed) {
				if viewModel.isCreditSelected {
					self.isPresentingDetailView = true
				} else {
					dismiss()
				}
			}
			.buttonStyle(PrimaryButtonStyle())
			.accessibilityIdentifier(UiTags.Checkout().PAYMENT_CTA)
			.fullScreenCover(isPresented: $isPresentingDetailView) {
				DiningPassView(
					eligableItems: viewModel.diningPassMeal,
					navHeader: "",
					onDismiss: { dismiss() }
				)
			}
		}
	}
	// MARK: - 🏗️ Construct UI For Expandable Passholder Meal Summary (Expandable Section Part of a ListView)
	var passholderListView: some View {
		VStack(spacing: Layout.internalSpacing) {
			ForEach(viewModel.passHolders.indices, id: \.self) { sectionIndex in
				PassMealSummarySectionView(
					title: viewModel.passHolders[sectionIndex].title,
					isExpanded: self.expandedSections.contains(sectionIndex),
					onTapHeader: {
						withAnimation {
							self.toggleSection(sectionIndex)
						}
					},
					content: {
						creditDetailView(for: viewModel.passHolders[sectionIndex].credits)
					}
				)
			}
		}
		.padding(.top, Layout.internalSpacing)
	}
	// MARK: - 🏗️ Construct UI For Expandable Credit Detail (Cell part of a ListView)
	private func creditDetailView(for options: [CreditDetailsUiModel]) -> some View {
		ForEach(options, id: \.creditId) { option in
			CreditDetailCellView(
				title: option.title,
				coolingTime: option.status.subtitle,
				isSelected: option.isSelected,
				onTap: {
					self.expandedCells = option
					viewModel.selectCredit(creditDetails: option)
				},
				status: creditStatus(for: option.status),
				bagDetails: option.eligibleItems,
				buttonAction: { eligibleItemsModel in
					if eligibleItemsModel.isSelected {
						viewModel.removeCredit(eligibleItems: eligibleItemsModel)
					} else {
						viewModel.applyCredit(eligibleItems: eligibleItemsModel)
					}
				}
			)
		}
	}
	// MARK: - 🏗️ Construct UI for the header title just below the navigation bar header
	private var header: some View {
		Text(Localizable.Bag.Action.seasonDining)
			.textStyle(.header4)
			.foregroundColor(Asset.Colors.navyBlue.color)
			.padding(.top, -Layout.headerTopSpacing)
	}
	// MARK: - 🏗️ Construct UI for the header title just below the navigation bar sub header
	private var subHeader: some View {
		Text(Localizable.DiningPass.SelectPassholder.label)
			.font(Layout.subHeaderFont)
			.foregroundColor(Asset.Colors.navyBlue.color)
	}

	// MARK: - 🛑 Credit status checks
	private func creditStatus(for status: UiCreditStatus) -> CreditDetail {
		switch status.type {
		case .available:
			return .available
		case .coolingOff:
			return .cooling
		case .redeemed:
			return .redeemed
		case .unavailable:
			return .cooling
		default:
			return .redeemed
		}
	}
	// MARK: - 🔄 Toggle section expansion when clicked
	func toggleSection(_ sectionIndex: Int) {
		if self.expandedSections.contains(sectionIndex) {
			self.expandedSections.remove(sectionIndex)
		} else {
			self.expandedSections.insert(sectionIndex)
		}
	}
}
// MARK: - 🔍 Preview
struct SelectPassholdersView_Previews: PreviewProvider {
	static var previews: some View {
		SelectPassholdersView.mock
	}
}

//
//  TicketsPassesComponentView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/8/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import PassKit
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let height = CGFloat(297)
	static let walletButtonSize = CGSize(width: UIScreen.main.bounds.width - Constants.UI.Padding.default * 2, height: 60)
	static let walletButtonCornerRadius = Constants.UI.Padding.large
}

struct TicketsPassesComponentView: View {
	let passes: [PassUiModel_]
	let gamingTickets: [TicketUiModel]
	let filters: [MyPassesFilterUiModel]
	let addOns: [AddOnUiModel]
	let isLoading: Bool
	let onFilterTapped: (MyPassesFilterUiModel.ID) -> Void
	let onBuyPassesTapped: () -> Void
	let addToWalletAction: (String) -> Void
	let onEditLicenceTapped: (PassModel) -> Void
	let deleteAction: (FolioID) -> Void
	let dailyPassUrl: String?
	let seasonPassUrl: String?
	let shouldShowSpeedy: Bool
	let hasAccessSpeedyLogo: Bool
	var parkID: ParkID?
	@State var showSpeedyPassSelector = false
	@State var localDialogState: DialogStateType = .none
	@State private var presentUploadPass = false
	@State private var filterId: MyPassesFilterUiModel.ID = .all
	@State private var addOnView: SafariView?
	@State private var speedyAddOnView: SafariView?
	@State private var fullScreenCover: FullScreenCover?

	var body: some View {
		ZStack {
			VStack(alignment: .leading, spacing: .zero) {
				HomeSectionHeaderView(title: Localizable.MyPasses.Content.passesHeader)
				if passes.isEmpty, gamingTickets.isEmpty {
					emptyStateView
				} else {
					FilterScrollView(
						filterItems: filters,
						shouldDimUnselected: false,
						onFilterTapped: { filter in
							filterId = filter.id
							onFilterTapped(filter.id)
						}
					)
					.padding(.bottom, Constants.UI.Padding.small)

					let passItems = passes.map(PassModel.init)
					let gamingItems = gamingTickets.map(PassModel.init)
					let items = passItems + gamingItems
					CarouselSnapView(
						items: items.map(createCarouselItem),
						blankItem: .pass(modelAction: nil, addToWalletAction: nil, speedyPassAction: nil, hasAccessSpeedyLogo: true, deleteAction: nil),
						isLoading: isLoading,
						useLazyLoading: false,
						useLatestDesign: true
					)
					.id(filterId)
					.id(gamingTickets.count)
					.homeComponentModifier(isEndBlock: !addOns.isEmpty)

					if !addOns.isEmpty {
						addOnsRow
					}
				}
			}
			.background(Asset.Colors.secondaryGray.color)
		}
		.fullScreenCover(item: $fullScreenCover) { $0.destination }
		.sheet(item: $addOnView) { $0 }
		.sheet(isPresented: $showSpeedyPassSelector) {
			speedyPassSelectView
				.sheet(item: $speedyAddOnView) { $0 }
		}
		.background(Asset.Colors.secondaryGray.color)
	}

	private var emptyStateView: some View {
		VStack {
			Text(Localizable.MyPasses.EmptyState.header)
				.textStyle(.header5)
				.foregroundColor(Asset.Colors.black.color)
				.frame(maxWidth: .infinity, alignment: .leading)

			Text(Localizable.MyPasses.EmptyState.caption)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.tertiary.color)
				.frame(maxWidth: .infinity, alignment: .leading)

			Spacer()

			Button(
				Localizable.MyPasses.EmptyState.action,
				action: onBuyPassesTapped
			)
			.buttonStyle(PrimaryButtonStyle())
		}
		.padding(Constants.UI.Padding.default)
		.frame(height: Layout.height)
		.background(
			Image(Asset.Images.Home.buyTicketsEmptyState.name)
				.resizable()
				.aspectRatio(contentMode: .fill)
		)
		.cornerRadius(Constants.UI.cornerRadius)
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	private var walletButton: some View {
		WrappedView {
			let button = PKAddPassButton(addPassButtonStyle: .black)
			button.frame = CGRect(origin: .zero, size: Layout.walletButtonSize)
			return button
		}
		.frame(size: Layout.walletButtonSize)
		.cornerRadius(Layout.walletButtonCornerRadius)
		.padding(.horizontal, Constants.UI.Padding.default)
	}

	func createCarouselItem(_ item: PassModel) -> CarouselItem {
		CarouselItem.pass(
			modelAction: CarouselItem.ModelAction(
				model: item,
				detailsAction: { selectedID in
					if !item.isGamingHouse {
						fullScreenCover = .passBenefits(selectedID, parkID ?? 1)
					} else {
						if let id = Int64(selectedID) {
							fullScreenCover = .gamingPassDetail(id)
						}
					}
				}
			),
			addToWalletAction: {
				if let folioID = item.folioID {
					addToWalletAction(folioID)
				}
			},
			speedyPassAction: shouldShowSpeedy ? { onEditLicenceTapped(item) } : nil,
			hasAccessSpeedyLogo: hasAccessSpeedyLogo,
			deleteAction: { folioID in
				deleteAction(folioID)
			}
		)
	}

	private var addOnsRow: some View {
		AddOnsRowComponentView(
			title: Localizable.MyPasses.Content.addOnsHeader,
			caption: Localizable.MyPasses.Content.addOnsCaption,
			addOns: addOns,
			isLoading: isLoading,
			isStartBlock: true,
			isEndBlock: false,
			errorMessage: nil,
			reloadAction: nil,
			viewAddOnAction: {
				if let url = URL(string: $0) {
					addOnView = SafariView(url: url)
				}
			},
			selectPassAction: {
				showSpeedyPassSelector = true
			}
		)
	}
}

struct TicketsPassesComponentView_Previews: PreviewProvider {
	static var previews: some View {
		VStack {
			TicketsPassesComponentView(
				passes: [.mock, .mock],
				gamingTickets: [.mock],
				filters: [],
				addOns: [],
				isLoading: false,
				onFilterTapped: { _ in },
				onBuyPassesTapped: {},
				addToWalletAction: { _ in },
				onEditLicenceTapped: { _ in },
				deleteAction: { _ in },
				dailyPassUrl: nil,
				seasonPassUrl: nil,
				shouldShowSpeedy: false,
				hasAccessSpeedyLogo: false
			)
		}
		.frame(maxHeight: .infinity)
		.background(Color.black)
	}
}

extension TicketsPassesComponentView {
	private enum FullScreenCover: Identifiable {
		case passBenefits(FolioID, ParkID)
		case gamingPassDetail(GamingPassID)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .passBenefits(let id, let parkID):
				PassBenefitsView(folioID: id, parkID: parkID)

			case .gamingPassDetail(let id):
				GamingPassDetailView(id: id, exitFlowAction: nil)
			}
		}

		var id: String {
			switch self {
			case .passBenefits(let id, let parkId):
				return id
			case .gamingPassDetail(let id):
				return id.string
			}
		}
	}
}

extension TicketsPassesComponentView {
	private var speedyPassSelectView: some View {
		PassSelectView(
			inProgress: false,
			passItems: passes.map(PassModel.init(pass:)).filter({ $0.passType == "SEASON"
			}),
			buySpeedyPassAction: { _ in // daily pass
				if let dailyUrl = dailyPassUrl, let url = URL(string: dailyUrl) {
					speedyAddOnView = SafariView(url: url)
				}
			},
			copyPassAction: { folioID in // Season pass
				localDialogState = .messageWithActions(title: Localizable.SpeedyPass.Alert.title, message: Localizable.SpeedyPass.Alert.content(folioID), primaryAction: {
					if let seasonPassUrl = seasonPassUrl, let url = URL(string: seasonPassUrl) {
						UIPasteboard.general.string = folioID
						localDialogState = .none
						speedyAddOnView = SafariView(url: url)
					}
				}, secondaryAction: {
					localDialogState = .none
				})
			},
			uploadPassAction: {
				presentUploadPass = true
			},
			hasSpeedyLogoAccess: hasAccessSpeedyLogo,
			showAlert: alertBinding.or(DialogStateType.none)
		)
		.modifier(PresentationDetentsModifierDefaultHeight())
	}
}

extension TicketsPassesComponentView {
	var alertBinding: Binding<DialogStateType> {
		Binding(
			get: { localDialogState },
			set: { _ in }
		)
	}
}

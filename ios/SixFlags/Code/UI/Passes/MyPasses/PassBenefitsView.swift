//
//  PassBenefitsView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let passItemHeight = CGFloat(590)
	static let componentVerticalPadding = CGFloat(40)
	static let subHeaderFont = Font.custom(TextStyle.FontName.bold.rawValue, size: 18)
	static let spaceBetweenText = CGFloat(0.02)
}

struct PassBenefitsView: View {
	@Environment(\.dismiss) private var dismiss
	@StateObject private var viewModel: ViewModel
	private let folioID: FolioID

	@State private var segue: Segue?
	@State private var benefitWebView: SafariView?
	private var parkID: ParkID?

	init(folioID: FolioID, parkID: ParkID? = nil) {
		self.folioID = folioID
		_viewModel = StateObject(wrappedValue: ViewModel(folioID: folioID))
		self.parkID = parkID
	}

	var body: some View {
		NavigationView {
			ZStack(alignment: .top) {
				contentView
				navigationBarView
				alertView
			}
			.segue(to: $segue) {
				$0.destination
			}
			.hideNavigationBar()
			.sheet(item: $benefitWebView) { $0 }
			.fullScreenCover(item: $viewModel.passViewController) { controller in
				WrappedViewController {
					controller
				}
			}
		}
	}

	private var navigationBarView: some View {
		NavigationBarView(
			trailingView: {
				NavigationBarButton(
					backgroundColor: Asset.Colors.black.color.opacity(0.5),
					image: Asset.Images.Common.close.image,
					action: {
						dismiss()
					}
				)
			},
			backgroundColor: .clear
		)
	}

	@ViewBuilder
	private var contentView: some View {
		if viewModel.inProgress {
			SpinningLoaderView()
				.frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
		} else {
			ScrollView {
				ZStack {
					VStack(spacing: .zero) {
						if let pass = viewModel.pass {
							PassItemView(
								pass: PassModel(pass: pass),
								buttonAction: nil,
								addToWalletAction: viewModel.addToWallet,
								style: .legacy
							)
							.frame(height: Layout.passItemHeight)
						}
						if !viewModel.activeBenefits.isEmpty {
							VStack(spacing: Layout.componentVerticalPadding) {
								passBenefitsView
							}
						.padding(.horizontal, Constants.UI.Padding.default)
						.padding(.vertical, Layout.componentVerticalPadding)
						.homeComponentModifier(isStartBlock: true, isEndBlock: true, cornerColor: .clear)
						}
						VStack(spacing: Layout.componentVerticalPadding) {
							upgradeOptionsView
						}
						.padding(.horizontal, Constants.UI.Padding.default)
						.padding(.vertical, Layout.componentVerticalPadding)
						.homeComponentModifier(isStartBlock: true, isEndBlock: true, cornerColor: .clear)

						if viewModel.couponsInProgress {
							Group {
								SpinningLoaderView()
									.frame(maxWidth: .infinity)
							}
							.padding(.horizontal, Constants.UI.Padding.default)
							.padding(.vertical, Layout.componentVerticalPadding)
							.homeComponentModifier(isStartBlock: true, isEndBlock: true, cornerColor: .clear)
						} else {
							if !viewModel.coupons.isEmpty {
								// MARK: Setup Special Offer Section Header
								VStack(spacing: Constants.UI.Padding.small) {
									if #available(iOS 16, *) {
										Text(Localizable.PassBenefits.Offers.title)
											.font(Layout.subHeaderFont)
											.frame(maxWidth: .infinity, alignment: .leading)
											.foregroundColor(Asset.Colors.black.color)
											.padding(.bottom, Constants.UI.Padding.large)
											.tracking(Layout.spaceBetweenText)
									}
									InfoHeaderView(
										captionText: Localizable.Coupons.Explanation.Banner.content,
										headerText: Localizable.Coupons.Explanation.Banner.header
									)
									parkSelection
									ForEach(viewModel.coupons, id: \.self) { coupon in
										BenefitItemView(
											title: coupon.title,
											caption: coupon.caption,
											image: coupon.type.roundedIcon,
											backgroundColor: Asset.Colors.white.color
										) {
											segue = .coupons(folioID: folioID, couponType: coupon.type, mediaNumber: viewModel.pass?.mediaNumber ?? "", parkID: viewModel.dropDownParkSelected)
										}
									}
								}
								.padding(.horizontal, Constants.UI.Padding.default)
								.padding(.vertical, Layout.componentVerticalPadding)
								.homeComponentModifier(isStartBlock: true, isEndBlock: true, cornerColor: .clear)
								.onAppear {
									if viewModel.dropDownParkSelected == 0 {
										if let id = parkID {
											viewModel.selectPark(parkId: id)
										}
									}
								}
							}
						}

						Button {
							viewModel.displayRemovePass(folioID: folioID)
						} label: {
							HStack() {
								Asset.Images.Common.trash.image
									.resizable()
									.frame(size: Constants.UI.buttonIconSize)
								Text(Localizable.PassBenefits.removePass(viewModel.pass?.passName ?? ""))
									.textStyle(.header5)
							}
							.foregroundColor(Asset.Colors.tertiaryRed.color)
						}
						.frame(maxWidth: .infinity)
						.padding(.horizontal, Constants.UI.Padding.default)
						.padding(.vertical, Layout.componentVerticalPadding)
						.homeComponentModifier(isStartBlock: true, isEndBlock: true, cornerColor: .clear)
					}
				}
			}
			.backgroundGradient(
				.passesGradient(
					height: Layout.passItemHeight,
					passColor: viewModel.pass?.passColor
				)
			)
			.edgesIgnoringSafeArea(.vertical)
		}
	}

	@ViewBuilder
	private var passBenefitsView: some View {
			VStack(alignment: .center, spacing: Constants.UI.Padding.small) {
				Text(viewModel.pass?.hasBenefitsToShow ?? false ? Localizable.MyPasses.PassContent.action : Localizable.PassBenefits.Content.passBenefitsTitle)
					.textStyle(.header6)
					.foregroundColor(Asset.Colors.black.color)
					.frame(maxWidth: .infinity)
					.padding(.bottom, Constants.UI.Padding.extraLarge)
				ForEach(viewModel.activeBenefits, id: \.self) { benefit in
					BenefitItemView(
						title: benefit.title,
						caption: benefit.caption,
						image: benefit.icon?.image,
						backgroundColor: Asset.Colors.tertiaryLight.color,
						captionTextColor: Asset.Colors.darkGreen.color,
						hasShadow: false
					)
				}
			}
		}
	private var upgradeOptionsView: some View {
		VStack(alignment: .center, spacing: Constants.UI.Padding.small) {
			Text(Localizable.PassBenefits.Content.upgradeTitle)
				.textStyle(.header6)
				.foregroundColor(Asset.Colors.black.color)
				.frame(maxWidth: .infinity)
				.padding(.bottom, Constants.UI.Padding.extraLarge)

			ForEach(viewModel.inactiveBenefits, id: \.self) { benefit in
				BenefitItemView(
					title: benefit.title,
					image: benefit.icon?.image,
					backgroundColor: Asset.Colors.white.color,
					showUpgradeButton: true
				) {
					if let urlString = benefit.url, let url = URL(string: urlString) {
						benefitWebView = SafariView(url: url)
					}
				}
			}
		}
	}

	@ViewBuilder
	private var parkSelection: some View {
		HStack {
			if let park = viewModel.listParks.first(where: { model in
				model.id == viewModel.dropDownParkSelected
			}) {
				Text("\(park.value)")
					.textStyle(.bodySemiBold)
					.padding()
			}

			Spacer()
			Menu {
				ForEach(viewModel.listParks, id: \.self) { park in
					Button {
						viewModel.selectPark(parkId: park.id)
					} label: {
						Text(park.value)
							.textStyle(.body)
					}
				}
			} label: {
				Asset.Images.Common.chevronDown.image
					.padding()
			}
		}
		.background(Color.blue.opacity(0.3))
		.cornerRadius()
	}

	@ViewBuilder
	private var alertView: some View {
		switch viewModel.dialogState {
		case .messageWithActions(let title, let message, let primaryAction, let secondaryAction):
			AlertView(
				title: title,
				message: message,
				primaryCTATitle: Localizable.Action.ok,
				primaryCTAAction: primaryAction,
				primaryCTATag: UiTags.Checkout().REMOVE_ITEM,
				secondaryCTATitle: Localizable.Action.cancel,
				secondaryCTAAction: secondaryAction,
				secondaryCTATag: UiTags.Checkout().CANCEL_REMOVE_ITEM
			)

		case .message(let message):
			AlertView(title: message, primaryCTATitle: Localizable.Action.ok) {
				dismiss()
			}

		default:
			EmptyView()
		}
	}
}

extension PassBenefitsView {
	private enum Segue {
		case coupons(folioID: FolioID, couponType: CouponTypeUiModel, mediaNumber: String, parkID: ParkID)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .coupons(let folioID, let couponType, let mediaNumber, let parkID):
				CouponsListView(folioID: folioID, couponType: couponType, mediaNumber: mediaNumber, parkID: parkID)
			}
		}
	}
}

struct PassBenefitsView_Previews: PreviewProvider {
	static var previews: some View {
		PassBenefitsView(folioID: "")
	}
}

extension PassBenefitIcon {
	var image: Image? {
		switch self {
		case .flashPass:
			return Asset.Images.Passes.Benefits.flashPass.image
		case .diningPass:
			return Asset.Images.Passes.Benefits.diningPass.image
		case .parking:
			return Asset.Images.Passes.Benefits.parking.image
		case .admissions:
			return Asset.Images.Passes.Benefits.admissions.image
		case .attractions:
			return Asset.Images.Passes.Benefits.attractions.image
		case .games:
			return Asset.Images.Passes.Benefits.games.image
		case .retail:
			return Asset.Images.Passes.Benefits.retail.image
		case .frightFest:
			return Asset.Images.Passes.Benefits.frightPass.image
		case .discountedFriend:
			return Asset.Images.Passes.Benefits.bringAFriend.image
		case .goKarts:
			return Asset.Images.Passes.Benefits.goKarts.image
		case .gateAdmission:
			return Asset.Images.Passes.Benefits.gateAdmissions.image
		case .allParkPassport:
			return Asset.Images.BuyPasses.allPark.image
		default:
			return nil
		}
	}
}

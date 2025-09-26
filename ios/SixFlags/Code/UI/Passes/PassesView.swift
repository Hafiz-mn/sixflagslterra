//
//  PassesView.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/7/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import SixFlagsKMM
import SwiftUI

struct PassesView: View {
	@Environment(\.dismiss) private var dismiss
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter

	@StateObject private var viewModel = ViewModel()
	@State private var segue: Segue?
	@State private var showRefreshPill = true

	private var showSideMenu: Binding<Bool>?
	@Binding private var presentUploadPass: Bool
	private let scrollToTopPublisher: AnyPublisher<Void, Never>
	@State private var selectedPassForEditLicence: PassModel?
	@State private var showLicenceList = false
	var parkID: ParkID?

	/// If `showSideMenu` is provided, we expect PassesView to be the root view within ParkHome tab bar
	/// Otherwise a back navigation button should dismiss back to the original flow
	init(
		showSideMenu: Binding<Bool>?,
		presentUploadPass: Binding<Bool>,
		parkID: ParkID?,
		scrollToTopPublisher: AnyPublisher<Void, Never> = Empty().eraseToAnyPublisher()
	) {
		self.showSideMenu = showSideMenu
		_presentUploadPass = presentUploadPass
		self.scrollToTopPublisher = scrollToTopPublisher
		self.parkID = parkID
	}

	var body: some View {
		NavigationView {
			ZStack(alignment: .top) {
				AnimatedNavigationHeader(
					scrollToTopPublisher: scrollToTopPublisher,
					isRefreshing: viewModel.isRefreshing,
					compactHeader: navigationBarView,
					content: contentView,
					errorView: errorView()
				)

				pullToRefreshPill
				toastHeader
				alertView
			}
			.animation(.easeInOut, value: viewModel.snackState)
			.animation(.easeInOut, value: showRefreshPill)
			.segue(to: $segue) { $0.destination }
			.fullScreenCover(item: $viewModel.passViewController) { controller in
				WrappedViewController {
					controller
				}
			}
			.onAppear {
				viewModel.refresh()
			}
			.sheet(isPresented: $showLicenceList) {
				licenceListView
			}
		}
	}

	private func navigationBarView(hasScrolled: Bool) -> some View {
		NavigationBarView(
			titleView: {
				if !viewModel.isRefreshing {
					Text(Localizable.MyPasses.Header.title)
						.textStyle(.buttonLarge)
						.foregroundColor(hasScrolled ? Asset.Colors.white.color : .clear)
						.animation(.easeInOut, value: hasScrolled)
				} else {
					Spacer()
				}
			},
			leadingView: {
				if let showSideMenu {
					NavigationMenuButton {
						showSideMenu.wrappedValue.toggle()
					}
				} else {
					NavigationBackButton(isDarkBackground: true) {
						dismiss()
					}
				}
			}
		)
	}

	private var heroHeaderView: some View {
		HeroHeaderView(
			title: Localizable.MyPasses.Header.title,
			caption: Localizable.MyPasses.Header.caption.uppercased(),
			contentView: {
				UploadPassButton {
					presentUploadPass = true
				}
			}
		)
	}

	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(spacing: .zero) {
			heroHeaderView

			ZStack {
				// add clear color behind content so that when content is not available(e.g. error, loading), rounded corners will show
				Color.clear
					.padding(.bottom, Constants.UI.Padding.extraLarge)

				if viewModel.errorMessage == nil {
					TicketsPassesComponentView(
						passes: viewModel.passes,
						gamingTickets: viewModel.gamingTickets,
						filters: viewModel.filters,
						addOns: viewModel.addOns,
						isLoading: viewModel.isLoading,
						onFilterTapped: viewModel.filterPasses,
						onBuyPassesTapped: {
							segue = .buyPasses
						},
						addToWalletAction: viewModel.addToWallet,
						onEditLicenceTapped: { pass in
							selectedPassForEditLicence = pass
							showLicenceList = true
						},
						deleteAction: { folioID in
							viewModel.removePass(folioId: folioID)
						},
						dailyPassUrl: viewModel.speedyEditPlatesUiModel?.parkDailyUrl,
						seasonPassUrl: viewModel.speedyEditPlatesUiModel?.parkSeasonUrl,
						shouldShowSpeedy: viewModel.shouldShowSpeedy,
						hasAccessSpeedyLogo: viewModel.hasAccessSpeedyLogo,
						parkID: parkID
					)
				}
			}
			.homeComponentModifier(isStartBlock: true)
		}
		.background(Constants.UI.NavigationBar.backgroundColor)
		.onChange(of: didPull) { didPull in
			if didPull {
				showRefreshPill = false
			} else {
				viewModel.refresh()
			}
		}
	}

	@ViewBuilder
	private var licenceListView: some View {
		if let selectedPass = selectedPassForEditLicence {
			LicenseListView(
				pass: selectedPass,
				isModal: true,
				onEditTapped: { _ in
					viewModel.isSpeedyEditEnable
				},
				onSaveTapped: { _, _ in // TODO: remove unused closure param
				},
				fieldValueChanged: { x, y in
					viewModel.onLicensePlateTextChange(editLicensePlateInputId: x == 0 ? EditLicensePlateInputId.licensePlateOne : EditLicensePlateInputId.licensePlateTwo, licensePlate: y)
				},
				updateLicensePlateData: { folioID in
					viewModel.validateSpeedyLicensePlate(folioId: folioID)
					viewModel.refresh()
				},
				updateLicensePlateFormInput: { _ in
				},
				onDismiss: {
					dismiss()
				},
				isLoading: viewModel.isLoading
			)
			.modifier(PresentationDetentsModifierMediumHeight())
		}
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = viewModel.errorMessage {
			return FullScreenErrorView(caption: error, tryAgainAction: viewModel.refresh)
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

	@ViewBuilder
	private var toastHeader: some View {
		if let snackState = viewModel.snackState as? SnackState.Alert {
			ToastHeader {
				Text(snackState.message)
			}
			.padding(.horizontal, Constants.UI.Padding.default)
			.zIndex(1)
			.transition(.opacity)
		}
	}
}

extension PassesView {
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

struct PassesView_Previews: PreviewProvider {
	static var previews: some View {
		PassesView(showSideMenu: .constant(false), presentUploadPass: .constant(false), parkID: nil)
			.environmentObject(ParkHomeRouter())
	}
}

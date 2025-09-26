//
//  UploadPassView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/27/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let headerCaptionOpacity = CGFloat(0.7)
	static let headerTopPadding = CGFloat(79)
	static let navigationBarBackgroundColor = Asset.Colors.white.color.opacity(0.1)
	static let textFieldHeight = CGFloat(60)
	static let scanSectionHeight = CGFloat(170)
	static let scanSectionOpacity = CGFloat(0.5)
	static let rotationAngle = Angle(degrees: 180)
	static let rotationAxis = (x: CGFloat(1), y: CGFloat(0), z: CGFloat(0))
	static let enterButtonSize = CGSize(width: 40, height: 40)
	static let enterButtonPadding = CGFloat(11)
	static let disabledOpacity = CGFloat(0.3)
}

struct UploadPassView: View {
	let id = "UploadPassView"

	@FocusState private var barCodeInputIsFocused: Bool
	@Environment(\.dismiss) private var dismiss

	// use a @StateObject to make sure ScanTicketViewModel doesn't get re-initialized when parent view's state changes
	@StateObject private var viewModel = ViewModel()
	@State private var scannerBounds: CGRect = .zero
	@State private var shouldPresentLookUpPass = false
	@State private var selectParkSegue: SelectParkListView?

	private var isScannerActive: Binding<Bool> {
		Binding(
			get: {
				!viewModel.shouldDisplayBarcodeInput
				&& viewModel.bottomSheetState == .hidden
				&& !shouldPresentLookUpPass
			},
			set: { _ in }
		)
	}

	var body: some View {
		NavigationView {
			ZStack {
				barcodeScannerView
				contentView

				if viewModel.bottomSheetState != .hidden {
					bottomSheetView
				}
				if viewModel.shouldDisplayUpdatePassDialog {
					alertView
				}
			}
			.animation(.easeInOut, value: viewModel.bottomSheetState == .hidden)
			.fullScreenCover(isPresented: $shouldPresentLookUpPass) {
				LookUpPassView()
			}
			.hideNavigationBar()
			.segue(to: $selectParkSegue) { $0 }
			.onReceive(viewModel.$shouldNavigateBack.filter { $0 }) { _ in
				dismiss()
			}
		}
	}

	private var barcodeScannerView: some View {
#if targetEnvironment(simulator)
		EmptyView()
#else
		BarcodeScannerView(
			isScannerActive: isScannerActive,
			scannerBounds: $scannerBounds,
			shouldPauseSession: $shouldPresentLookUpPass,
			barcodeDetected: barcodeDetected
		)
		.edgesIgnoringSafeArea(.all)
#endif
	}

	private var contentView: some View {
		ZStack(alignment: .top) {
			navigationBarView

			// use a GeometryReader for keyboard avoidance
			GeometryReader { _ in
				VStack(spacing: Constants.UI.Padding.extraLarge) {
					Spacer()
						.frame(maxHeight: Layout.headerTopPadding)

					headerView

					barcodeInputView

					buttons
				}
				.padding(.horizontal, Constants.UI.Padding.default)
			}
			.ignoresSafeArea(viewModel.bottomSheetState == .hidden ? [] : .keyboard)
		}
		.frame(maxWidth: .infinity, maxHeight: .infinity)
		.background(
			BackgroundBlurView()
				.edgesIgnoringSafeArea(.vertical)
		)
		.compositingGroup()
	}

	private var navigationBarView: some View {
		NavigationBarView(
			trailingView: {
				NavigationBarButton(
					backgroundColor: Layout.navigationBarBackgroundColor,
					image: Asset.Images.Common.close.image,
					action: {
						dismiss()
					}
				)
			},
			backgroundColor: .clear
		)
	}

	private var headerView: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
			Text(Localizable.ScanPass.NavHeader.caption)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.white.color)
				.opacity(Layout.headerCaptionOpacity)

			Text(Localizable.ScanPass.NavHeader.title)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.white.color)
		}
		.fixedSize(horizontal: false, vertical: true)
		.frame(maxWidth: .infinity, alignment: .leading)
	}

	private var barcodeInputView: some View {
		ZStack {
			if !viewModel.shouldDisplayBarcodeInput {
				Rectangle()
					.blendMode(.destinationOut)
					.accessibilityIdentifier(UiTags.UploadPass().CAMERA_SCAN_AREA)
			} else {
				barcodeTextField
			}
		}
		.frame(height: Layout.scanSectionHeight)
		.frame(maxWidth: .infinity)
		.cornerRadius(Constants.UI.cornerRadius)
		.rotation3DEffect(viewModel.shouldDisplayBarcodeInput ? .zero : Layout.rotationAngle, axis: Layout.rotationAxis)
		.animation(.easeInOut, value: viewModel.shouldDisplayBarcodeInput)
		.background(
			GeometryReader { geometry in
				Color.clear
					.preference(
						key: FramePreferenceKey.self,
						value: geometry.frame(in: .global)
					)
			}
		)
		.onPreferenceChange(FramePreferenceKey.self) { frame in
			scannerBounds = frame
		}
	}

	private var barcodeTextField: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
			Text(Localizable.ScanPass.Input.passNumberHint)
				.textStyle(.smallBody)
				.foregroundColor(Asset.Colors.white.color)

			HStack(alignment: .center) {
				TextField("", text: $viewModel.barcodeInput)
					.textStyle(.bodySemiBold)
					.focused($barCodeInputIsFocused)
					.keyboardType(.asciiCapable)
					.foregroundColor(Asset.Colors.black.color)
					.frame(maxWidth: .infinity)
					.padding(Constants.UI.Padding.large)
					.onAppear {
						DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
							barCodeInputIsFocused = true
						}
					}

				Button(
					action: {
						barCodeInputIsFocused = false
						viewModel.ticketDetected(barcodeValue: viewModel.barcodeInput)
					},
					label: {
						Image(Asset.Images.Common.enter.name)
							.resizable()
							.frame(size: Layout.enterButtonSize)
					}
				)
				.opacity(viewModel.shouldEnablePassNumberCommit ? 1 : Layout.disabledOpacity)
				.disabled(!viewModel.shouldEnablePassNumberCommit)
				.accessibilityIdentifier(UiTags.UploadPass().PROCEED_BUTTON)
				.padding(.trailing, Layout.enterButtonPadding)
			}
			.frame(height: Layout.textFieldHeight)
			.background(Asset.Colors.white.color)
			.cornerRadius(Constants.UI.cornerRadius)
			.accessibilityElement(children: .contain)
		}
		.padding(.horizontal, Constants.UI.Padding.large)
		.frame(maxHeight: .infinity)
		.background(Asset.Colors.black.color.opacity(Layout.scanSectionOpacity))
	}

	private var buttons: some View {
		VStack(spacing: Constants.UI.Padding.large) {
			if viewModel.shouldDisplayLookupScreenButton {
				Button(
					Localizable.ScanPass.LookupPass.cta,
					action: {
						shouldPresentLookUpPass = true
					}
				)
				.buttonStyle(SecondaryButtonStyle(size: .small, shouldExpand: false))
			} else {
				EmptyView()
			}
			Button(
				viewModel.pillText,
				action: {
					withAnimation {
						viewModel.toggleBarcodeScanner()
					}
				}
			)
			.buttonStyle(TertiaryButtonStyle())
		}
		.padding(.bottom, Constants.UI.Padding.large)
	}

	private var bottomSheetView: some View {
		BottomSheet {
			Group {
				switch viewModel.bottomSheetState {
				case .nameInput(_, let inProgress):
					UploadPassNameInputView(
						inProgress: inProgress,
						confirmPassAction: { name in
							viewModel.setName(to: name)
							viewModel.confirmPass()
						},
						lookUpPassAction: {
							shouldPresentLookUpPass = true
						}
					)
				case .addPassFail(let reason):
					UploadPassErrorView(
						errorText: reason,
						purchasePassAction: {
							selectParkSegue = SelectParkListView(isBuyPassFlow: true)
						},
						tryAgainAction: viewModel.restartScan,
						contactAction: nil
					)
				case .addPassSuccess(let ticketName):
					UploadPassSuccessView(
						ticketName: ticketName,
						addPassAction: viewModel.restartScan,
						continueToParkAction: {
							viewModel.continueToPark()
							dismiss()
						},
						contactAction: nil
					)
				case .unknown,
						.hidden:
					EmptyView()
				}
			}
		}
	}

	private var alertView: some View {
		AlertView(
			title: Localizable.ScanPass.Alert.updatePass,
			isLargeTitle: false,
			primaryCTATitle: Localizable.General.Action.proceed,
			primaryCTAAction: viewModel.confirmUpdatePass,
			primaryCTATag: UiTags.UploadPass().PROCEED_BUTTON,
			secondaryCTATitle: Localizable.Action.cancel,
			secondaryCTAAction: viewModel.cancelUpdatePass,
			secondaryCTATag: UiTags.Common().CANCEL,
			closeAction: nil
		)
	}

	private func barcodeDetected(_ barcodeValue: String) {
		let generator = UINotificationFeedbackGenerator()
		generator.notificationOccurred(.success)
		viewModel.ticketDetected(barcodeValue: barcodeValue)
	}
}

struct UploadPassView_Previews: PreviewProvider {
	static var previews: some View {
		UploadPassView()
	}
}

extension UploadPassView: Identifiable {}

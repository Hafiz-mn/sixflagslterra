//
//  LicenceEditView.swift
//  SixFlags
//
//  Created by Krishna Kumar on 8/31/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct LicenseListView: View {
	@Environment(\.dismiss) private var dismiss
	var isLoading: Bool
	private let isModal: Bool
	let onEditTapped: (Int) -> Bool
	let onSaveTapped: (Int, String) -> Void
	let fieldValueChanged: (Int, String) -> Void
	let validateLicensePlateData: (String?) -> Void
	let updateLicensePlateFormInput: (FormInput<EditLicensePlateInputId>) -> Void
	let onDismiss: () -> Void
	@StateObject private var viewModel: PassesView.ViewModel
	@State private var pass: PassModel
	@State private var showAlert: DialogStateType?
	init(
		pass: PassModel,
		isModal: Bool,
		onEditTapped: @escaping (Int) -> Bool,
		onSaveTapped: @escaping (Int, String) -> Void,
		fieldValueChanged: @escaping (Int, String) -> Void,
		updateLicensePlateData: @escaping (String?) -> Void,
		updateLicensePlateFormInput: @escaping (FormInput<EditLicensePlateInputId>) -> Void,
		onDismiss: @escaping () -> Void,
		isLoading: Bool
	) {
		self.isModal = isModal
		_pass = State(wrappedValue: pass)
		_viewModel = StateObject(wrappedValue: PassesView.ViewModel(folioId: pass.folioID))
		self.onEditTapped = onEditTapped
		self.onSaveTapped = onSaveTapped
		self.fieldValueChanged = fieldValueChanged
		self.validateLicensePlateData = updateLicensePlateData
		self.updateLicensePlateFormInput = updateLicensePlateFormInput
		self.isLoading = isLoading
		self.onDismiss = onDismiss
	}

	var body: some View {
		ZStack {
			contentView
		}
	}

	private var contentView: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.default) {
			headerView
			emptyState
			licensePlates
			spacer
		}
		.padding(.top, Constants.UI.Padding.extraLarge)
		.padding([.leading, .trailing], Constants.UI.Padding.default)
		.onAppear {
			if let folioID = pass.speedyReedemableId {
				viewModel.validateSpeedyLicensePlate(folioId: folioID)
			}
			viewModel.refresh()
		}
		.sheet(isPresented: isLicenceEdiSheettPresented) {
			licenseEditingView
		}
		.onChange(of: viewModel.dialogState) { newValue in
			showAlert = newValue
		}
	}

	@ViewBuilder
	private func navigationBar(scrolled: Bool) -> some View {
		DismissibleNavigationHeaderView(isScrolled: scrolled, presentationType: isModal ? .sheet : .segue)
	}

	private var isLicenceEdiSheettPresented: Binding<Bool> {
		Binding(get: {
			switch viewModel.licenseSheetState {
			case .hidden:
				return false
			case .editing:
				return true
			}
		}, set: { newState in
			if !newState {
				viewModel.endEditingLicense()
			}
		})
	}

	private var dataForms: [FormInput<EditLicensePlateInputId>] {
		pass.dataForms
	}

	private var licensePlates: some View {
		ForEach(dataForms.indices, id: \.self) { index in
			if dataForms.indices.contains(index) {
				licencePlateRow(index: index)
			}
		}
	}

	private func licencePlateRow(index: Int) -> some View {
		return ZStack(alignment: .top) {
			editButton(index: index)
				.offset(y: -5)
			VStack(alignment: .leading, spacing: 3) {
				Text("License \(index + 1)")
					.textStyle(.smallBody)
					.foregroundColor(.gray)
					.accessibilityIdentifier(UiTags.Gaming().PASS_OWNER)
				Text(dataForms[index].value)
					.textStyle(.buttonXLarge)
					.foregroundColor(Asset.Colors.navyBlue.color)
					.lineLimit(2)
					.accessibilityIdentifier(UiTags.Gaming().PASS_TITLE)
			}
			.padding(.leading, Constants.UI.Padding.default)
			.padding(.top, Constants.UI.Padding.default)
			.padding(.bottom, Constants.UI.Padding.default)
			.frame(maxWidth: .infinity, alignment: .leading)
			.overlay(
				RoundedRectangle(cornerRadius: 20)
					.stroke(Asset.Colors.lightGray.color, lineWidth: 1)
			)
		}
	}

	@ViewBuilder
	var licenseEditingView: some View {
		switch viewModel.licenseSheetState {
		case .hidden:
			EmptyView()

		case .editing(let indexToEdit):
			EmptyView()
			if indexToEdit < dataForms.count {
				let formInput = dataForms[indexToEdit]
				let initialLicense = License(
					id: indexToEdit,
					licensePlate: formInput.value
				)

				LicenseEditingView(
					license: initialLicense,
					fieldValueChanged: { index, text in
						viewModel.onLicensePlateTextChange(editLicensePlateInputId: index == 0 ? EditLicensePlateInputId.licensePlateOne : EditLicensePlateInputId.licensePlateTwo, licensePlate: text)
					},
					onSave: { license in
						guard !(pass.speedyReedemableId?.isEmpty ?? true) else {
							return
						}
						onSaveTapped(license.id, license.licensePlate)
						let filteredDataForms = dataForms.filter { $0.value != license.licensePlate }
						let licensePlate1 = license.id == EditLicensePlateInputId.licensePlateOne.ordinal ? license.licensePlate : filteredDataForms.first(where: { $0.id == EditLicensePlateInputId.licensePlateOne })?.value
						let licensePlate2 = license.id == EditLicensePlateInputId.licensePlateTwo.ordinal ? license.licensePlate : filteredDataForms.first(where: { $0.id == EditLicensePlateInputId.licensePlateTwo })?.value
						viewModel.updateLicensePlate(
							redeemableId: pass.speedyReedemableId ?? "",
							licensePlate: licensePlate1,
							licensePlate2: licensePlate2
						)
					},
					onDismiss: {
						dismiss()
						showAlert = nil
					},
					showAlert: showAlert
				)
			}
		}
	}

	private func createFormInput(from input: FormInput<EditLicensePlateInputId>, withValue value: String) -> FormInput<EditLicensePlateInputId> {
		FormInput(
			id: input.id,
			inputType: input.inputType,
			label: input.label,
			value: value,
			error: input.validator(value),
			validationEnabled: true,
			validator: input.validator
		)
	}

	private var headerView: some View {
		VStack(alignment: .leading, spacing: .zero) {
			Text(Localizable.AddOn.SpeedyPass.BottomSheet.header)
				.textStyle(.header6)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.accessibilityIdentifier(UiTags.Common().HEADER_SUBTITLE)

			Text(Localizable.AddOn.SpeedyPass.Edit.cta)
				.textStyle(.header4)
				.foregroundColor(Asset.Colors.navyBlue.color)
				.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)

			Text(Localizable.AddOn.SpeedyPass.BottomSheet.subtext)
				.textStyle(.smallBody)
				.foregroundColor(.gray)
				.accessibilityIdentifier(UiTags.Common().HEADER_TITLE)
				.padding(.top, 20)
		}
		.frame(maxWidth: .infinity, alignment: .leading)
	}

	private func editButton(index: Int) -> some View {
		VStack(alignment: .leading) {
			HStack {
				Spacer()
				Button(action: {
					if viewModel.isSpeedyEditEnable || pass.hasSpeedyPassWithDay {
						viewModel.startEditingLicense(index)
					}
				}, label: {
					HStack {
						Text(Localizable.Checkout.Edit.label)
							.textStyle(.bodySemiBold)
							.foregroundColor(viewModel.isSpeedyEditEnable || pass.hasSpeedyPassWithDay ? .gray : Asset.Colors.lightGray.color)
							.padding()
							.padding([.trailing, .leading], 5)
					}
				})
				.background(.blue.opacity(0.15))
				.cornerRadius(Constants.UI.cornerRadius * 1.5)
				.padding(Constants.UI.Padding.default)
			}
		}
	}

	@ViewBuilder
	private var emptyState: some View {
		if pass.hasSpeedyPassWithSeason {
			InfoHeaderView(captionText: Localizable.Speedy.Edit.Times.text)
		}
	}

	@ViewBuilder
	private var spacer: some View {
		if pass.hasSpeedyPassWithDay {
			Spacer()
		} else {
			EmptyView()
		}
	}
}

struct LicenseListView_Previews: PreviewProvider {
	static var previews: some View {
		LicenseListView(
			pass: PassModel(
				pass: PassUiModel_.mock
			),
			isModal: true,
			onEditTapped: { _ in false },
			onSaveTapped: { _, _ in },
			fieldValueChanged: { _, _ in },
			updateLicensePlateData: { _ in },
			updateLicensePlateFormInput: { _ in },
			onDismiss: {},
			isLoading: false
		)
	}
}

//
//  LicenseEditingView.swift
//  SixFlags
//
//  Created by Krishna Kumar on 9/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct LicenseEditingView: View {
	@Environment(\.dismiss) private var dismiss

	@State var license: License
	@State var licenseText: String = ""
	@State var errorMessage: String?
	@FocusState private var isFocused: Bool

	let fieldValueChanged: (Int, String) -> Void
	var onSave: (License) -> Void
	var onDismiss: () -> Void
	var showAlert: DialogStateType?

	init(
		license: License,
		fieldValueChanged: @escaping (Int, String) -> Void,
		onSave: @escaping (License) -> Void,
		onDismiss: @escaping () -> Void,
		showAlert: DialogStateType?
	) {
		self._license = State(initialValue: license)
		self._licenseText = State(initialValue: license.licensePlate)
		self.fieldValueChanged = fieldValueChanged
		self.onSave = onSave
		self.onDismiss = onDismiss
		self.showAlert = showAlert
	}

	var body: some View {
		ZStack {
			NavigationView {
				VStack(alignment: .leading, spacing: Constants.UI.Padding.default) {
					headerView
					textField
					Spacer()
					saveButton
				}
			}
			alertView
		}
	}

	private var textField: some View {
		DefaultTextField(
			text: $licenseText,
			textFieldType: .text,
			headerLabel: header,
			error: errorMessage,
			onCommit: {},
			onTextChanged: { text in
				fieldValueChanged(license.id, text)
				errorMessage = nil
			}
		)
		.onChange(of: isFocused) { _ in
			errorMessage = nil
		}
		.padding(Constants.UI.Padding.default)
		.accessibilityElement(children: .ignore)
	}

	private var saveButton: some View {
		Button(
			action: {
				if $licenseText.wrappedValue.contains(" ") || $licenseText.wrappedValue.contains("-") {
					errorMessage = Localizable.Error.Default.licensePlate
				} else {
					onSave(License(id: license.id, licensePlate: licenseText))
				}
			},
			label: {
				Text(Localizable.AddOn.LicensePlate.EditForm.Save.cta)
			}
		)
		.buttonStyle(PrimaryButtonStyle())
		.accessibilityIdentifier(UiTags.Orders().DIRECTIONS_CTA)
		.padding(.horizontal, Constants.UI.Padding.default)
		.frame(maxHeight: .infinity, alignment: .bottom)
		.padding(.bottom, Constants.UI.Padding.screenBottom)
	}

	private var header: String {
		license.id == 0 ? Localizable.AddOn.LicensePlate.EditForm.one : Localizable.AddOn.LicensePlate.EditForm.two
	}

	private var headerView: some View {
		VStack(alignment: .leading, spacing: .zero) {
			Text(Localizable.AddOn.SpeedyPass.content)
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
		.padding(Constants.UI.Padding.default)
	}

	@ViewBuilder
	private var alertView: some View {
		switch showAlert {
		case .messageWithActions(let title, let message, _, _):
			AlertView(title: title, message: message, primaryCTATitle: Localizable.Cta.continue) {
				dismiss()
				onDismiss()
			}
		default:
			EmptyView()
		}
	}
}

struct LicenseEditingView_Previews: PreviewProvider {
	static var previews: some View {
		LicenseEditingView(
			license: License(
				id: 0,
				licensePlate: "NMG1892"
			),
			fieldValueChanged: { _, _ in },
			onSave: { _ in },
			onDismiss: {},
			showAlert: DialogStateType.none
		)
	}
}

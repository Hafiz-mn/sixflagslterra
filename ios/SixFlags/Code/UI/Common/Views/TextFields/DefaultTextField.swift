//
//  DefaultTextField.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/3/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let textFieldHeight = CGFloat(53)
	static let strokeWidth = CGFloat(1)
	static let errorIconSize = CGSize(width: 14, height: 14)
	static let activeStrokeColor = #colorLiteral(red: 0.784393847, green: 0.7843937278, blue: 0.7843937278, alpha: 1)
	static let inactiveStrokeColor = #colorLiteral(red: 0.8784313725, green: 0.8784313725, blue: 0.8431372549, alpha: 1)
}

struct DefaultTextField: View {
	@Environment(\.isEnabled) private var isEnabled

	@FocusState private var isFocused: Bool
	@Binding private var text: String

	private let textFieldType: TextFieldType
	private let headerLabel: String?
	private let submitLabel: SubmitLabel
	private let shouldAutoFocus: Bool
	private let error: String?
	private let onCommit: (() -> Void)?
	private let onTextChanged: ((String) -> Void)?

	init(
		text: Binding<String>,
		textFieldType: TextFieldType,
		headerLabel: String? = nil,
		submitLabel: SubmitLabel = .return,
		shouldAutoFocus: Bool = true,
		error: String? = nil,
		onCommit: (() -> Void)? = nil,
		onTextChanged: ((String) -> Void)? = nil
	) {
		_text = text
		self.textFieldType = textFieldType
		self.headerLabel = headerLabel ?? textFieldType.header ?? ""
		self.submitLabel = submitLabel
		self.shouldAutoFocus = shouldAutoFocus
		self.error = error
		self.onCommit = onCommit
		self.onTextChanged = onTextChanged
	}

	var body: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.small) {
			if let headerLabel {
				Text(headerLabel)
					.textStyle(.smallBody)
					.foregroundColor(Asset.Colors.black.color)
			}

			TextField(
				"",
				text: $text,
				onCommit: {
					onCommit?()
				}
			)
			.textStyle(.bodySemiBold)
			.focused($isFocused)
			.keyboardType(textFieldType.keyboardType)
			.textContentType(textFieldType.textContentType)
			.submitLabel(submitLabel)
			.autocorrectionDisabled()
			.foregroundColor(Asset.Colors.black.color)
			.frame(maxWidth: .infinity)
			.padding(Constants.UI.Padding.large)
			.frame(height: Layout.textFieldHeight)
			.background(backgroundView)
			.accessibilityElement(children: .contain)
			.accessibilityIdentifier(textFieldType.tag)
			.onAppear {
				DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
					isFocused = shouldAutoFocus
				}
			}
			.onChange(of: text) { [text] newText in
				if
					case let .number(limit) = textFieldType,
					text.count <= limit,
					newText.count > limit
				{
					self.text = text
					onTextChanged?(text)
				} else {
					onTextChanged?(newText)
				}
			}

			if let error {
				ErrorView(errorMessage: error, isToast: false)
			}
		}
	}

	private var backgroundView: some View {
		ZStack {
			RoundedRectangle(cornerRadius: Constants.UI.cornerRadius)
				.fill(isEnabled ? Asset.Colors.white.color : Constants.UI.disabledColor)
			RoundedRectangle(cornerRadius: Constants.UI.cornerRadius)
				.stroke(
					Color(
						text.isEmpty
						? Layout.inactiveStrokeColor
						: (error == nil ? Layout.activeStrokeColor : Asset.Colors.tertiaryRed.uiColor )
					),
					lineWidth: Layout.strokeWidth
				)
		}
	}
}

struct DefaultTextField_Previews: PreviewProvider {
	static var previews: some View {
		DefaultTextField(text: .constant(""), textFieldType: .email)
	}
}

enum TextFieldType {
	case email, phone, name, number(characterLimit: Int), text
}

extension TextFieldType {
	var keyboardType: UIKeyboardType {
		switch self {
		case .email:
			return .emailAddress
		case .phone:
			return .phonePad
		case .name:
			return .alphabet
		case .number:
			return .numberPad
		case .text:
			return .default
		}
	}

	var textContentType: UITextContentType {
		switch self {
		case .email:
			return .emailAddress
		case .phone:
			return .telephoneNumber
		case .name:
			return .name
		case .number:
			return .init(rawValue: "")
		case .text:
			return .init(rawValue: "")
		}
	}

	var header: String? {
		switch self {
		case .email:
			return Localizable.LookUpPass.Email.placeholder
		case .phone:
			return Localizable.LookUpPass.PhoneNumber.placeholder
		default:
			return nil
		}
	}

	var tag: String {
		switch self {
		case .email:
			return UiTags.UploadPass().EMAIL_TEXT_FIELD
		case .number:
			return UiTags.UploadPass().PHONE_TEXT_FIELD
		default:
			return ""
		}
	}
}

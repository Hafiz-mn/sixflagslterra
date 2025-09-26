//
//  SearchTextField.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/17/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let textFieldPadding = EdgeInsets(top: 12, leading: 16, bottom: 12, trailing: 16)
	static let textFieldStrokeWidth = CGFloat(1)
	static let cornerRadius = CGFloat(68)
}

struct SearchTextField: View {
	@FocusState private var isFocused: Bool

	private let placeholder: String
	@State private var text: String = ""
	private let shouldAutoFocus: Bool
	private let onCommit: (() -> Void)?
	private let cancelAction: (() -> Void)?
	private let onTextChanged: ((String) -> Void)?

	init(
		placeholder: String,
		shouldAutoFocus: Bool = false,
		onCommit: (() -> Void)? = nil,
		cancelAction: (() -> Void)? = nil,
		onTextChanged: ((String) -> Void)? = nil
	) {
		self.placeholder = placeholder
		self.shouldAutoFocus = shouldAutoFocus
		self.onCommit = onCommit
		self.cancelAction = cancelAction
		self.onTextChanged = onTextChanged
	}

	var body: some View {
		HStack(alignment: .center, spacing: Constants.UI.Padding.small) {
			HStack(alignment: .center, spacing: Constants.UI.Padding.small) {
				Asset.Images.Common.search.image
					.resizable()
					.frame(size: Constants.UI.buttonIconSize)
					.foregroundColor(Asset.Colors.tertiary.color)
				TextField(
					placeholder,
					text: $text,
					onCommit: {
						onCommit?()
					}
				)
				.textStyle(.bodySemiBold)
				.foregroundColor(Asset.Colors.black.color)
				.textFieldStyle(.plain)
				.focused($isFocused)
				.onAppear {
					DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
						isFocused = shouldAutoFocus
					}
				}
				.onChange(of: text) {
					onTextChanged?($0)
				}
			}
			.frame(maxWidth: .infinity)
			.padding(Layout.textFieldPadding)
			.background(Asset.Colors.textField.color)
			.cornerRadius(Layout.cornerRadius)
			.overlay(
				RoundedRectangle(cornerRadius: Layout.cornerRadius)
					.stroke(isFocused ? Color.gray : Color.clear, lineWidth: Layout.textFieldStrokeWidth)
			)

			if let cancelAction {
				Button(Localizable.Action.cancel) {
					isFocused = false
					cancelAction()
				}
				.buttonStyle(TextButtonStyle())
				.accessibilityIdentifier(UiTags.Common().SEARCH_CANCEL)
				.padding(.horizontal, Constants.UI.Padding.small)
			}
		}
		.accessibilityElement(children: .ignore)
		.accessibilityIdentifier(UiTags.Common().SEARCH_FIELD)
	}
}

struct SearchTextField_Previews: PreviewProvider {
	static var previews: some View {
		SearchTextField(
			placeholder: "",
			onCommit: {},
			cancelAction: {}
		)
	}
}

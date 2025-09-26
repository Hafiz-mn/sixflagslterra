//
//  GamingSignupPlayerDetailsComponentView.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/16/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let largePadding = CGFloat(40)
}

struct GamingSignupPlayerDetailsComponentView: View {
	let component: GamingSignupContent.PlayerDetailsComponent
	@Binding var formInputs: [String]
	let fieldValueChanged: (GamingSignupInputId, String) -> Void

	@FocusState private var focusedField: GamingSignupInputId?
	private var currentFocusedIndex: Int? {
		component.detailsForm.firstIndex(where: { $0.id == focusedField })
	}

	var body: some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.large) {
			Text(component.title)
				.textStyle(.subtitle5)

			ForEach(Array(component.detailsForm.enumerated()), id: \.offset) { index, form in
				DefaultTextField(
					text: $formInputs[index],
					textFieldType: form.inputType.textFieldType,
					headerLabel: form.label,
					submitLabel: index == component.detailsForm.count - 1 ? .done : .next,
					shouldAutoFocus: false,
					error: form.error,
					onCommit: onCommit,
					onTextChanged: { text in
						if let id = form.id {
							fieldValueChanged(id, text)
						}
					}
				)
				.focused($focusedField, equals: form.id)
				.accessibilityElement(children: .ignore)
				.accessibilityIdentifier(form.tag)
			}
		}
		.toolbar {
			ToolbarItemGroup(placement: .keyboard) {
				Spacer()
				Button(currentFocusedIndex == component.detailsForm.count - 1 ? Localizable.Action.done : Localizable.Action.next) {
					onCommit()
				}
			}
		}
		.ifDebug { view in
			view
				.gesture(
					DragGesture(minimumDistance: 20, coordinateSpace: .global)
						.onEnded { value in
							if value.translation.width < 0 {
								autoFillTextFields()
							}
						}
				)
		}
		.padding(.bottom, Layout.largePadding)
	}

	private func onCommit() {
		switch focusedField {
		case .none:
			break
		case .some:
			guard let currentFocusedIndex, currentFocusedIndex != component.detailsForm.count - 1 else {
				focusedField = nil
				return
			}
			focusedField = component.detailsForm[currentFocusedIndex + 1].id
		}
	}

	private func autoFillTextFields() {
		for form in component.detailsForm {
			if let id = form.id {
				let text: String = {
					switch id {
					case .firstName:
						return "FirstName"
					case .lastName:
						return "LastName"
					case .age:
						return "18"
					case .email:
						return "email@email.com"
					case .phone:
						return "0000000000"
					case .parentEmail:
						return "email@email.com"
					case .parentPhone:
						return "0000000000"
					case .parentLastName:
						return "ParentLastName"
					case .parentFirstName:
						return "ParentFirstName"
					default:
						return ""
					}
				}()
				fieldValueChanged(id, text)
			}
		}
	}
}

struct GamingSignupPlayerDetailsComponentView_Previews: PreviewProvider {
	static var previews: some View {
		GamingSignupPlayerDetailsComponentView(component: .mock, formInputs: .constant([]), fieldValueChanged: { _, _ in })
	}
}

extension InputType {
	fileprivate var textFieldType: TextFieldType {
		switch self {
		case .email:
			return .email
		case .name:
			return .name
		case .number:
			return .number(characterLimit: 2)
		case .phone:
			return .phone
		case .text:
			return .text
		default:
			return .text
		}
	}
}

extension FormInput<GamingSignupInputId> {
	var tag: String {
		guard let id = self.id else {
			return ""
		}
		switch id {
		case .firstName:
			return UiTags.Gaming().FIRST_NAME_INPUT
		case .lastName:
			return UiTags.Gaming().LAST_NAME_INPUT
		case .age:
			return UiTags.Gaming().AGE_INPUT
		case .email:
			return UiTags.Gaming().EMAIL_INPUT
		case .phone:
			return UiTags.Gaming().PHONE_INPUT
		case .parentEmail:
			return UiTags.Gaming().PARENT_EMAIL_INPUT
		case .parentPhone:
			return UiTags.Gaming().PARENT_PHONE_INPUT
		case .parentFirstName:
			return UiTags.Gaming().PARENT_FIRST_NAME_INPUT
		case .parentLastName:
			return UiTags.Gaming().PARENT_LAST_NAME_INPUT
		default:
			return ""
		}
	}
}

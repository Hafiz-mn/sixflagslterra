//
//  SelectPassHoldersView.swift
//  SixFlags
//
//  Created by Ada Jiang on 5/15/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let font = Font.custom(TextStyle.FontName.regular.rawValue, size: 16)
}

struct SelectPassHoldersView: View {
	let id = "SelectPassHoldersView"
	@Environment(\.dismiss) private var dismiss

	private let viewModel: ApplyCreditViewModel
	@ObservedObject private var state: StateObserver<ApplyCreditState, ApplyCreditAction>

	init() {
		viewModel = ViewModelProvider.shared.getApplyCreditViewModel()
		state = StateObserver(viewModel)
	}

	var body: some View {
		ZStack(alignment: .bottom) {
			ScrollView {
				VStack(spacing: Constants.UI.Padding.default) {
					Text(Localizable.DiningPass.SelectPassHolder.header)
						.textStyle(.header5)
						.foregroundColor(Asset.Colors.black.color)

					ForEach(state.value.passHolders, id: \.self) { passHolder in
						HStack {
							Text(passHolder.label)
								.font(Layout.font)
								.foregroundColor(Asset.Colors.black.color)
							Spacer()
							SelectorButton(type: .single, selectedState: passHolder.isSelected ? .all : .none) {
								viewModel.onViewAction(action: .ToggleCredit(itemId: passHolder.id))
							}
						}
						.accessibilityElement(children: .ignore)
						.accessibilityIdentifier(UiTags.DiningPass().PASS_HOLDER)

						Separator()
					}
					Spacer()
				}
				.padding(.top, Constants.UI.Padding.extraLarge)
				.padding(.horizontal, Constants.UI.Padding.default)
			}

			VStack(spacing: Constants.UI.Padding.small) {
				Button(Localizable.Action.cancel) {
					dismiss()
				}
				.buttonStyle(SecondaryButtonStyle())
				.accessibilityIdentifier(UiTags.Common().CANCEL)

				Button(Localizable.Action.done) {
					viewModel.onViewAction(action: .ConfirmSelection())
				}
				.buttonStyle(PrimaryButtonStyle())
				.disabled(!state.value.enableDoneCTA)
				.accessibilityIdentifier(UiTags.Common().DONE)
			}
			.padding(.bottom, Constants.UI.Padding.screenBottom)
			.padding(.horizontal, Constants.UI.Padding.default)
		}
	}
}

extension SelectPassHoldersView: Identifiable {}

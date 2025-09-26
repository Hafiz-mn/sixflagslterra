//
//  SearchOverlayView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Introspect
import SwiftUI

struct SearchOverlayView<Content: View>: View {
	let searchPlaceholder: String
	let searchCaptionText: String
	let searchCaptionTag: String
	let cancelAction: () -> Void
	let onTextChanged: (String) -> Void
	let resultList: () -> Content

	init(
		searchPlaceholder: String,
		searchCaptionText: String,
		searchCaptionTag: String = "",
		cancelAction: @escaping () -> Void,
		onTextChanged: @escaping (String) -> Void,
		resultList: @escaping () -> Content
	) {
		self.searchPlaceholder = searchPlaceholder
		self.searchCaptionText = searchCaptionText
		self.searchCaptionTag = searchCaptionTag
		self.cancelAction = cancelAction
		self.onTextChanged = onTextChanged
		self.resultList = resultList
	}

	var body: some View {
		VStack(spacing: .zero) {
			searchTextField
			ScrollView {
				Text(searchCaptionText)
					.textStyle(.body)
					.multilineTextAlignment(.center)
					.foregroundColor(Asset.Colors.black.color)
					.padding(.vertical, searchCaptionText.isEmpty ? .zero : Constants.UI.Padding.extraLarge)
					.padding(.horizontal, Constants.UI.Padding.default)
					.accessibilityIdentifier(searchCaptionTag)

				resultList()
			}
			.introspectScrollView { scrollView in
				scrollView.keyboardDismissMode = .onDrag
			}
		}
		.frame(maxWidth: .infinity, maxHeight: .infinity)
		.background(
			Asset.Colors.white.color
				.ignoresSafeArea()
		)
		.zIndex(1)
		.transition(
			.offset(x: 0, y: UIScreen.main.bounds.height / 2)
			.combined(with: .opacity)
		)
	}

	private var searchTextField: some View {
		SearchTextField(
			placeholder: searchPlaceholder,
			shouldAutoFocus: true,
			cancelAction: cancelAction,
			onTextChanged: onTextChanged
		)
		.padding(.horizontal, Constants.UI.Padding.default)
		.padding(.bottom, Constants.UI.Padding.extraLarge)
		.background(
			Asset.Colors.white.color
				.ignoresSafeArea()
				.shadow()
		)
		.zIndex(2)
	}
}

struct SearchOverlayView_Previews: PreviewProvider {
	static var previews: some View {
		SearchOverlayView(
			searchPlaceholder: Localizable.RestaurantMenu.Search.placeholder,
			searchCaptionText: "0 result found",
			cancelAction: {},
			onTextChanged: { _ in },
			resultList: {
				EmptyView()
			}
		)
	}
}

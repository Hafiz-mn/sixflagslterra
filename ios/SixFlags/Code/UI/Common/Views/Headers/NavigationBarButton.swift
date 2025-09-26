//
//  NavigationBarButton.swift
//  SixFlags
//
//  Created by Robert Deans on 2/20/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct NavigationBarButton: View {
	private let foregroundColor: Color
	private let backgroundColor: Color
	private let image: Image
	private let action: () -> Void
	private let isTemplate: Bool

	init(
		foregroundColor: Color = Asset.Colors.white.color,
		backgroundColor: Color = Asset.Colors.navyBlue.color,
		image: Image,
		action: @escaping () -> Void,
		isTemplate: Bool = true
	) {
		self.foregroundColor = foregroundColor
		self.backgroundColor = backgroundColor
		self.image = image
		self.action = action
		self.isTemplate = isTemplate
	}

	var body: some View {
		Button(
			action: action,
			label: {
				ZStack {
					backgroundColor
						.cornerRadius()
					if isTemplate {
						image
							.renderingMode(.template)
							.foregroundColor(foregroundColor)
					} else {
						image
					}
				}
				.frame(size: Constants.UI.NavigationBar.buttonSize)
			}
		)
	}
}

struct NavigationBackButton: View {
	private let isDarkBackground: Bool
	private let onBackTapped: () -> Void

	init(isDarkBackground: Bool = false, onBackTapped: @escaping () -> Void) {
		self.isDarkBackground = isDarkBackground
		self.onBackTapped = onBackTapped
	}

	var body: some View {
		NavigationBarButton(
			foregroundColor: isDarkBackground ? Asset.Colors.white.color : Asset.Colors.navyBlue.color,
			backgroundColor: isDarkBackground ? Asset.Colors.navyBlue.color : Asset.Colors.white.color,
			image: Asset.Images.Common.back.image,
			action: onBackTapped
		)
		.accessibilityIdentifier(UiTags.Common().BACK_BUTTON)
		.animation(.easeInOut, value: isDarkBackground)
	}
}

struct NavigationCloseButton: View {
	private let isDownArrow: Bool
	private let isDarkBackground: Bool
	private let onCloseTapped: () -> Void

	init(isDownArrow: Bool = false, isDarkBackground: Bool = false, onCloseTapped: @escaping () -> Void) {
		self.isDownArrow = isDownArrow
		self.isDarkBackground = isDarkBackground
		self.onCloseTapped = onCloseTapped
	}

	var body: some View {
		NavigationBarButton(
			foregroundColor: isDarkBackground ? Asset.Colors.white.color : Asset.Colors.navyBlue.color,
			backgroundColor: isDarkBackground ? Asset.Colors.navyBlue.color : Asset.Colors.white.color,
			image: isDownArrow ? Asset.Images.Common.downArrow.image : Asset.Images.Common.close.image,
			action: onCloseTapped
		)
		.accessibilityIdentifier(UiTags.Common().CLOSE_BUTTON)
		.animation(.easeInOut, value: isDarkBackground)
	}
}

struct NavigationMenuButton: View {
	let onTapped: () -> Void

	var body: some View {
		NavigationBarButton(
			image: Asset.Images.Home.Button.menu.image,
			action: onTapped
		)
		.accessibilityIdentifier(UiTags.Navigation().HAMBURGER_MENU)
	}
}

struct NavigationChatButton: View {
	let onTapped: () -> Void

	var body: some View {
		NavigationBarButton(
			backgroundColor: .white,
			image: Asset.Images.Home.Button.chat.image,
			action: onTapped,
			isTemplate: false
		)
	}
}

struct ShareButton: View {
	let onTapped: () -> Void

	var body: some View {
		NavigationBarButton(
			foregroundColor: Asset.Colors.navyBlue.color,
			backgroundColor: Asset.Colors.white.color,
			image: Asset.Images.Common.share.image,
			action: onTapped
		)
	}
}

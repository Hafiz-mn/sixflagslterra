//
//  BottomSheet.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/28/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct BottomSheet<Content: View>: View {
	private let topSpaceHeightFraction: CGFloat
	private let content: () -> Content

	init(topSpaceHeightFraction: CGFloat = 0.3, @ViewBuilder content: @escaping () -> Content) {
		self.topSpaceHeightFraction = topSpaceHeightFraction
		self.content = content
	}

	var body: some View {
		GeometryReader { _ in
			VStack {
				Spacer()
					.frame(height: UIScreen.main.bounds.height * topSpaceHeightFraction)

				content()
					.padding(.horizontal, Constants.UI.Padding.default)
					.frame(maxHeight: .infinity)
					.background(
						Asset.Colors.white.color
							.cornerRadius(radius: Constants.UI.cornerRadius, corners: [.topLeft, .topRight])
							.edgesIgnoringSafeArea(.bottom)
					)
			}
		}
		.frame(maxWidth: .infinity, maxHeight: .infinity)
		.edgesIgnoringSafeArea(.top)
		.background(Color.clear)
		.transition(.move(edge: .bottom))
	}
}

struct BottomSheet_Previews: PreviewProvider {
	static var previews: some View {
		VStack {
			BottomSheet {
				Text("Bottom Sheet")
			}
		}
		.background(Color.black.edgesIgnoringSafeArea(.all))
	}
}

struct BottomSheetModifier: ViewModifier {
	@Binding private var isShown: Bool
	private let topSpaceHeightFraction: CGFloat
	private let bottomSheetContent: AnyView

	init<BottomSheetContent: View>(isShown: Binding<Bool>, topSpaceHeightFraction: CGFloat = 0.3, @ViewBuilder content: () -> BottomSheetContent) {
		_isShown = isShown
		self.topSpaceHeightFraction = topSpaceHeightFraction
		self.bottomSheetContent = AnyView(content())
	}

	func body(content: Content) -> some View {
		ZStack {
			content
				.overlay(isShown ? Color.black.opacity(0.5) : Color.black.opacity(0.0))
			if isShown {
				BottomSheet(topSpaceHeightFraction: topSpaceHeightFraction) { bottomSheetContent }
			}
		}
	}
}

extension View {
	func bottomSheet<SheetContent: View>(isShown: Binding<Bool>, topSpaceHeightFraction: CGFloat = 0.3, @ViewBuilder sheetContent: @escaping () -> SheetContent) -> some View {
		self.modifier(BottomSheetModifier(isShown: isShown, topSpaceHeightFraction: topSpaceHeightFraction, content: sheetContent))
	}
}

// ios 16 only

struct PresentationDetentsModifierDefaultHeight: ViewModifier {
	func body(content: Content) -> some View {
		if #available(iOS 16.0, *) {
			content
				.presentationDetents([PresentationDetent.height(615)])
				.presentationDragIndicator(.visible)
		} else {
			content
		}
	}
}

struct PresentationDetentsModifierMediumHeight: ViewModifier {
	func body(content: Content) -> some View {
		if #available(iOS 16.0, *) {
			content
				.presentationDetents([PresentationDetent.height(555)])
				.presentationDragIndicator(.visible)
		} else {
			content
		}
	}
}

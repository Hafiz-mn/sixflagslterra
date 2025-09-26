//
//  HideNavigationBarModifier.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/28/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SwiftUI

private struct HideNavigationBarModifier: ViewModifier {
	func body(content: Content) -> some View {
		if #available(iOS 16.0, *) {
			content
				.navigationTitle("")
				.navigationBarTitleDisplayMode(.inline)
				.toolbar(.hidden)
		} else {
			content
				.navigationBarTitle("")
				.navigationBarHidden(true)
		}
	}
}

extension View {
	/// Hides navigationBar across all OS versions including <15
	func hideNavigationBar() -> some View {
		modifier(HideNavigationBarModifier())
	}
}

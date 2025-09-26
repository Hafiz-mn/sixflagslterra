//
//  EnvironmentValues+Extensions.swift
//  SixFlags
//
//  Created by Robert Deans on 2/21/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

extension EnvironmentValues {
	var safeAreaInsets: EdgeInsets {
		self[SafeAreaInsetsKey.self]
	}
}

private struct SafeAreaInsetsKey: EnvironmentKey {
	static var defaultValue: EdgeInsets {
		let insets = UIApplication.shared.keyWindow?.safeAreaInsets ?? .zero
		return EdgeInsets(top: insets.top, leading: insets.left, bottom: insets.bottom, trailing: insets.right)
	}
}

//
//  PreferenceKeys.swift
//  SixFlags
//
//  Created by Robert Deans on 2/20/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct FramePreferenceKey: PreferenceKey {
	static var defaultValue: CGRect = .zero
	static func reduce(value: inout CGRect, nextValue: () -> CGRect) {}
}

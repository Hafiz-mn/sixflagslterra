//
//  BackgroundBlurView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/27/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SwiftUI

struct BackgroundBlurView: UIViewRepresentable {
	func makeUIView(context: Context) -> UIView {
		let view = UIVisualEffectView(effect: UIBlurEffect(style: .dark))
		view.backgroundColor = .clear
		return view
	}

	func updateUIView(_ uiView: UIView, context: Context) {}
}

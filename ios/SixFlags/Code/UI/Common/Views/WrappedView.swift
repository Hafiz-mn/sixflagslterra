//
//  WrappedView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/9/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SwiftUI

struct WrappedView<T: UIView>: UIViewRepresentable {
	let factory: () -> T

	init(_ factory: @escaping () -> T) {
		self.factory = factory
	}

	func makeUIView(context: Context) -> T {
		factory()
	}

	func updateUIView(_ uiView: T, context: Context) {
	}
}

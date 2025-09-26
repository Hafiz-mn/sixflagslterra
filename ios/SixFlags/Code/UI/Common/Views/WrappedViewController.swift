//
//  WrappedViewController.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/21/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SwiftUI

struct WrappedViewController<T: UIViewController>: UIViewControllerRepresentable {
	let factory: () -> T

	init(_ factory: @escaping () -> T) {
		self.factory = factory
	}

	func makeUIViewController(context: Context) -> T {
		factory()
	}

	func updateUIViewController(_ uiViewController: T, context: Context) {
	}
}

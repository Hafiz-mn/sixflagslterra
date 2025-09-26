//
//  SafariView.swift
//  SixFlags
//
//  Created by Robert Deans on 4/7/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SafariServices
import SwiftUI

struct SafariView: UIViewControllerRepresentable, Identifiable {
	let id: String
	let url: URL

	init(url: URL) {
		self.url = url
		id = url.absoluteString
	}

	func makeUIViewController(context: UIViewControllerRepresentableContext<SafariView>) -> SFSafariViewController {
		let configuration = SFSafariViewController.Configuration()
		configuration.barCollapsingEnabled = false
		return SFSafariViewController(url: url, configuration: configuration)
	}

	func updateUIViewController(_ uiViewController: SFSafariViewController, context: UIViewControllerRepresentableContext<SafariView>) {}
}

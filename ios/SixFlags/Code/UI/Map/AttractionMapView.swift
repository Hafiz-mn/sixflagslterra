//
//  AttractionMapView.swift
//  SixFlags
//
//  Created by Krishnarjun Dutta on 03/09/25.
//  Copyright © 2025 Six Flags. All rights reserved.
//

import SixFlagsKMM
import SwiftUI
import WebKit
let webView = WKWebView(frame: .zero)
struct WKWebViewContainer: UIViewRepresentable {
	let webView: WKWebView
	let request: URLRequest?
	func makeUIView(context: Context) -> WKWebView {
		webView
	}
	func updateUIView(_ uiView: WKWebView, context: Context) {
		if let request = request, uiView.url != request.url {
			uiView.load(request)
		}
	}
}
struct AttractionMapView: View {
	@StateObject private var viewModel = ViewModel()
	var body: some View {
		ZStack(alignment: .bottom) {
			WKWebViewContainer(
				webView: webView,
				request: viewModel.mapURL.flatMap { URL(string: $0) }.map { URLRequest(url: $0) }
			)
		}
		.background(Asset.Colors.white.color)
		.hideNavigationBar()
	}
}

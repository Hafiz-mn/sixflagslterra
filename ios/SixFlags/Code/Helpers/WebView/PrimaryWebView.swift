//
//  PrimaryWebView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/15/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI
import WebKit

private enum Layout {
	static let bottomPadding = CGFloat(54)
	static let stateTextOpacity = CGFloat(0.8)
	static let stateTextFont = Font.custom(TextStyle.FontName.semiBold.rawValue, size: 14)
	static let itemPadding = EdgeInsets(
		top: 18,
		leading: Constants.UI.Padding.default,
		bottom: 24,
		trailing: Constants.UI.Padding.default
	)
}

struct PrimaryWebView: View {
	@Environment(\.dismiss) private var dismiss
	@State private var shouldPresentMap = false
	private var urlString = ""
	init(url: String = "") {
		self.urlString = url
	}
	var body: some View {
		ZStack {
			AnimatedNavigationHeader(
				headerColor: Asset.Colors.darkBlue.color,
				compactHeader: navigationBar,
				content: contentView
			)
		}
	}
}

// MARK: - UI Components
extension PrimaryWebView {
	private func navigationBar(scrolled: Bool) -> some View {
		NavigationBarView(
			leadingView: {
				NavigationBackButton(isDarkBackground: scrolled) {
					dismiss()
				}
			},
			backgroundColor: Asset.Colors.darkBlue.color
		)
	}
	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(alignment: .leading, spacing: Constants.UI.Padding.large) {
			if let url = URL(string: urlString) {
				WebView(url: url)
					.edgesIgnoringSafeArea(.all) // Optional
					.frame(width: UIScreen.main.bounds.width, height: UIScreen.main.bounds.height - (Constants.UI.NavigationBar.height + 80)) //
			} else {
				Text("Invalid URL")
			}
		}
		.padding(.bottom, Layout.bottomPadding)
	}
	private var title: some View {
		Text(Localizable.AwayFromPark.SelectParkContent.title)
			.textStyle(.header4)
			.frame(maxWidth: .infinity, alignment: .leading)
			.padding(.horizontal, Constants.UI.Padding.default)
	}
}
struct PrimaryWebView_Previews: PreviewProvider {
	static var previews: some View {
		PrimaryWebView()
	}
}
struct WebView: UIViewRepresentable {
	let url: URL

	func makeUIView(context: Context) -> WKWebView {
		return WKWebView()
	}

	func updateUIView(_ webView: WKWebView, context: Context) {
		let request = URLRequest(url: url)
		webView.load(request)
	}
}

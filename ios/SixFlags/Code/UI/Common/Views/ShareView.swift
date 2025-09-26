//
//  ShareView.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 5/16/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct ShareView: View, Identifiable {
	let id: String
	let url: URL

	init(url: URL) {
		self.url = url
		id = url.absoluteString
	}

	var body: some View {
		if #available(iOS 16.0, *) {
			WrappedViewController {
				UIActivityViewController(activityItems: [url], applicationActivities: nil)
			}
			.presentationDetents([.medium])
		} else {
			WrappedViewController {
				UIActivityViewController(activityItems: [url], applicationActivities: nil)
			}
		}
	}
}

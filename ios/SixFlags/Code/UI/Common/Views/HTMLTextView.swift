//
//  HTMLTextView.swift
//  SixFlags
//
//  Created by Krishna Kumar on 4/23/24.
//  Copyright © 2024 Fueled. All rights reserved.
//

import SwiftUI

struct HTMLTextView: View {
	let html: String
	var body: some View {
		if let attributedString = html.htmlAttributedString() {
			Text(attributedString)
		} else {
			Text(html)
		}
	}
}

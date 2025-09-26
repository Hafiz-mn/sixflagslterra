//
//  String+Extensions.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/23/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation

extension String {
	func tappableAttributedString(highlightedString: String, url: String) -> AttributedString {
		if self.contains(highlightedString) {
			let splitString = self.components(separatedBy: highlightedString)
			if let first = splitString.first, let last = splitString.last {
				let markdown = "\(first)[\(highlightedString)](\(url))\(last)"
				if let attributedString = try? AttributedString(markdown: markdown) {
					return attributedString
				}
			}
		}

		return AttributedString(self)
	}
}

extension String {
	func htmlAttributedString() -> AttributedString? {
		guard let data = self.data(using: .unicode) else {
			return nil
		}

		guard let attributedString = try? NSAttributedString(data: data, options: [.documentType: NSAttributedString.DocumentType.html], documentAttributes: nil) else {
			return nil
		}

		return AttributedString(attributedString)
	}
}

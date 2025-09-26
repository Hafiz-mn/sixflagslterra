//
//  String+Localization.swift
//  SixFlags
//
//  Created by Ada Jiang on 02/01/2023.
//  Copyright © 2023 Fueled. All rights reserved.
//

import UIKit

extension String {
	func localized(table: String? = nil, withComment comment: String = "") -> String {
		LocalizableKey(self).localized(table: table)
	}

	func localizedFormat(table: String? = nil, withComment comment: String = "", _ args: CVarArg...) -> String {
		LocalizableKey(self).localizedFormat(table: table, args)
	}

	func localizedFormat(table: String? = nil, withComment comment: String = "", _ args: [CVarArg]) -> String {
		LocalizableKey(self).localizedFormat(table: table, args)
	}

	var isValidEmail: Bool {
		let emailRegex = "[A-Z0-9a-z._%+-]+@[A-Za-z0-9-]+\\.[A-Za-z]{2,64}"
		return NSPredicate(format: "SELF MATCHES %@", emailRegex).evaluate(with: self)
	}
}

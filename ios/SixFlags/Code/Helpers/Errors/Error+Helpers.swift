//
//  Error+Helpers.swift
//  SixFlags
//
//  Created by Ada Jiang on 02/01/2023.
//  Copyright © 2023 Fueled. All rights reserved.
//
import Foundation

extension Error {
	var verboseDescription: String {
		"<[\(self)]: Title=\(displayableError.title ?? "(default)") Description=\(displayableError.message ?? "(default)") ButtonTitle=\(displayableError.buttonTitle ?? "(default)")>"
	}

	var userFriendlyTitle: String? {
		LogError("Error \(self): \(verboseDescription)")
		return displayableError.title
	}

	var userFriendlyMessage: String? {
		LogError("Error \(self): \(verboseDescription)")
		return displayableError.message
	}

	var userFriendlyDescription: String {
		LogError("Error \(self): \(verboseDescription)")
		return displayableError.message ?? displayableError.title ?? localizedDescription
	}
}

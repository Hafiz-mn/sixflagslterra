//
//  DisplayableError.swift
//  SixFlags
//
//  Created by Ada Jiang on 02/01/2023.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation

protocol DisplayableError: Error {
	var title: String? { get }
	var message: String? { get }
	var buttonTitle: String? { get }
}

protocol DisplayableSwiftError: DisplayableError, SwiftError {
}

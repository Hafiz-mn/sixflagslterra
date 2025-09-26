//
//  ApplicationError+DisplayableError.swift
//  SixFlags
//
//  Created by Ada Jiang on 02/01/2023.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation

extension ApplicationError: DisplayableSwiftError {
	private var info: (title: String?, message: String?, buttonTitle: String?) {
		switch self {
		case .notImplementedYet:
			return ("Not Implemented Yet", nil, nil)
		}
	}

	var title: String? {
		info.title
	}

	var message: String? {
		info.message
	}

	var buttonTitle: String? {
		info.buttonTitle
	}
}

//
//  UIViewController+Error.swift
//  SixFlags
//
//  Created by Ada Jiang on 02/01/2023.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import UIKit

private struct BasicError: Error {
	let title: String?
	let message: String?
	let buttonTitle: String?
}

extension BasicError: DisplayableError {
}

extension UIViewController {
	func present(errorWithTitle title: String? = nil, description: String? = nil, buttonTitle: String? = nil, animated: Bool = true, completion: (() -> Void)? = nil) {
		present(error: BasicError(title: title, message: description, buttonTitle: buttonTitle), animated: animated, completion: completion)
	}

	func present(error: Error, animated: Bool = true, completion: (() -> Void)? = nil) {
//		LogError("Presenting error: \(error.verboseDescription)")
		present(UIAlertController(error: error, completion: completion), animated: animated, completion: nil)
	}
}

extension Publisher where Output: Error {
	func presentError(from viewController: UIViewController, animated: Bool = true) {
		performDuringLifetimeOf(viewController) {
			$0.present(error: $1, animated: animated)
		}
	}
}

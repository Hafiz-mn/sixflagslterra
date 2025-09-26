//
//  UIAlertController+Error.swift
//  SixFlags
//
//  Created by Ada Jiang on 02/01/2023.
//  Copyright © 2023 Fueled. All rights reserved.
//

import UIKit

extension UIAlertController {
	convenience init(error: Error, completion: (() -> Void)? = nil) {
		let error = error.displayableError
		self.init(
			title: error.title ?? "Error",
			message: error.message ?? "An unknown error happened.",
			preferredStyle: .alert
		)
		addAction(
			UIAlertAction(
				title: error.buttonTitle ?? "OK",
				style: .cancel
			) { _ in
				completion?()
			}
		)
	}
}

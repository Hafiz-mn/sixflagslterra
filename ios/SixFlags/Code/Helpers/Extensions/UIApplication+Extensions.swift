//
//  UIApplication+Extensions.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/17/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import UIKit

extension UIApplication {
	var keyWindow: UIWindow? {
		connectedScenes
			.first { $0 is UIWindowScene }
			.flatMap { $0 as? UIWindowScene }?.windows
			.first { $0.isKeyWindow }
	}

	func dismissKeyboard() {
		sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
	}

	func dismissRoot(withCompletion completion: (() -> Void)? = nil) {
		keyWindow?.rootViewController?.dismiss(animated: true, completion: completion)
	}
}

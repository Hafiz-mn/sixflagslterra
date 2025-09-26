//
//  ApplicationService.swift
//  SixFlags
//
//  Created by Robert Deans on 2/3/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import UIKit

protocol ApplicationService: UIApplicationDelegate {
}

extension ApplicationService {
	var window: UIWindow? {
		UIApplication.shared.delegate?.window.flatMap { $0 }
	}
}

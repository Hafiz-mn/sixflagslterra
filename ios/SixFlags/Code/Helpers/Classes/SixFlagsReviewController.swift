//
//  SixFlagsReviewController.swift
//  SixFlags
//
//  Created by Krishna Yekkala on 8/10/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import StoreKit

enum SixFlagsReviewController {
	static func requestReview() {
		DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
			if let scene = UIApplication.shared.connectedScenes.first(
			where: { $0.activationState == .foregroundActive }
			) as? UIWindowScene {
				SKStoreReviewController.requestReview(in: scene)
			}
		}
	}
}

//
//  UIImage+Extensions.swift
//  SixFlags
//
//  Created by Robert Deans on 3/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import UIKit

extension UIImage {
	static func gradientImageWithBounds(
		bounds: CGRect,
		colors: [CGColor]
	) -> UIImage {
		let gradientLayer = CAGradientLayer()
		gradientLayer.frame = bounds
		gradientLayer.colors = colors

		UIGraphicsBeginImageContext(gradientLayer.bounds.size)
		gradientLayer.render(in: UIGraphicsGetCurrentContext()!)
		let image = UIGraphicsGetImageFromCurrentImageContext()
		UIGraphicsEndImageContext()
		return image!
	}
}

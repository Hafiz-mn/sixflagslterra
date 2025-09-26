//
//  Array+Extensions.swift
//  SixFlags
//
//  Created by Robert Deans on 6/16/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation

extension Array {
	func chunked(into size: Int) -> [[Element]] {
		stride(from: 0, to: count, by: size).map {
			Array(self[$0 ..< Swift.min($0 + size, count)])
		}
	}
}

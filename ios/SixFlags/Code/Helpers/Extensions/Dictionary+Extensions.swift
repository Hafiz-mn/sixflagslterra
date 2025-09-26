//
//  Dictionary+Extensions.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 7/7/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation

extension Dictionary where Key == String, Value == Any {
	func search(key: String, completion: ((Any?) -> Void)) {
		if let foundValue = self[key] {
			return completion(foundValue)
		}
		values.forEach {
			if let innerDict = $0 as? [String: Any] {
				innerDict.search(key: key, completion: completion)
			}
		}
	}
}

extension Dictionary {
	enum MergePriority {
		case current
		case new
	}

	func merging(_ other: [Key: Value], priority: MergePriority = .new) -> [Key: Value] {
		self.merging(other, uniquingKeysWith: { current, new in priority == .current ? current : new })
	}
}

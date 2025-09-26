//
//  KotlinInt+Extensions.swift
//  SixFlags
//
//  Created by Robert Deans on 4/12/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM

extension KotlinInt {
	convenience init?(optionalInt: Int32?) {
		if let int = optionalInt {
			self.init(int: int)
		} else {
			return nil
		}
	}
}

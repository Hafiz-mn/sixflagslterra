//
//  OrderState.swift
//  SixFlags
//
//  Created by Ada Jiang on 7/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SixFlagsKMM

enum OrderState: Equatable {
	case none
	case success(orderID: String)
	case failed
	case unknown

	init(_ state: OrderCompleteState) {
		if state is OrderCompleteState.None {
			self = .none
		} else if let state = state as? OrderCompleteState.Success {
			self = .success(orderID: state.orderId)
		} else if state is OrderCompleteState.Failed {
			self = .failed
		} else {
			LogError("unknown OrderCompleteState:\(state)")
			self = .unknown
		}
	}
}

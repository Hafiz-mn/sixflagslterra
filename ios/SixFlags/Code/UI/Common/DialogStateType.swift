//
//  DialogStateType.swift
//  SixFlags
//
//  Created by Ada Jiang on 5/2/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SixFlagsKMM

enum DialogStateType {
	case none
	case message(message: String)
	case messageWithActions(title: String, message: String, primaryAction: () -> Void, secondaryAction: () -> Void)
	case unknown

	init(_ state: DialogState) {
		if state is DialogState.None {
			self = .none
		} else if let state = state as? DialogState.Message {
			self = .message(message: state.message)
		} else if let state = state as? DialogState.MessageWithActions {
			self = .messageWithActions(
				title: state.title,
				message: state.message,
				primaryAction: state.primaryAction,
				secondaryAction: state.secondaryAction
			)
		} else {
			LogWarning("Unknown DialogState: \(state)")
			self = .unknown
		}
	}
}

extension DialogStateType: Equatable {
	static func == (lhs: DialogStateType, rhs: DialogStateType) -> Bool {
		switch (lhs, rhs) {
		case (.none, .none):
			return true
		case (let .message(lhsMessage), let .message(rhsMessage)):
			return lhsMessage == rhsMessage
		case (let .messageWithActions(lhsTitle, lhsMessage, _, _), let .messageWithActions(rhsTitle, rhsMessage, _, _)):
			return lhsTitle == rhsTitle && lhsMessage == rhsMessage
		case (.unknown, .unknown):
			return true
		default:
			return false
		}
	}
}

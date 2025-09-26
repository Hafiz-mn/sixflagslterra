//
//  PassesView+Extensions.swift
//  SixFlags
//
//  Created by Ada Jiang on 7/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SwiftUI

extension PassesView {
	enum Segue {
		case buyPasses

		@ViewBuilder
		var destination: some View {
			switch self {
			case .buyPasses:
				BuyPassView(parkID: nil)
			}
		}
	}
}

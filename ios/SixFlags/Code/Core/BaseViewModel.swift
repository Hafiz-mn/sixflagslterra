//
//  BaseViewModel.swift
//  SixFlags
//
//  Created by Ciaran Sloan on 24/08/2022.
//  Copyright © 2022 Fueled. All rights reserved.
//

import shared
import SwiftUI

protocol BaseViewModel<VS: ViewState, VA: ViewAction> {
	let store: Store<VS, VA>

	func dispatch() {
	}
}

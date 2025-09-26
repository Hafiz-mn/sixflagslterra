//
//  SearchPlaceholder.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/6/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct SearchPlaceholder: View {
	let placeholder: String
	let onTapped: () -> Void

	var body: some View {
		SearchTextField(placeholder: placeholder)
			.padding(.horizontal, Constants.UI.Padding.default)
			.disabled(true)
			.onTapGesture {
				onTapped()
			}
	}
}

struct SearchPlaceholder_Previews: PreviewProvider {
	static var previews: some View {
		SearchPlaceholder(placeholder: Localizable.RestaurantMenu.Search.placeholder, onTapped: {})
	}
}

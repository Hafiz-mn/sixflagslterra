//
//  OrderTotalItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 4/11/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct OrderTotalItemView: View {
	private let item: String
	private let price: String
	private let size: Size

	init(item: String, price: String, size: Size = .small) {
		self.item = item
		self.price = price
		self.size = size
	}

	var body: some View {
		HStack {
			Text(item)
				.textStyle(size.textStyle)
			Spacer()
			Text(price)
				.textStyle(size.textStyle)
		}
		.foregroundColor(Asset.Colors.black.color)
	}
}

struct OrderTotalItemView_Previews: PreviewProvider {
	static var previews: some View {
		OrderTotalItemView(item: "Item Total", price: "$35.86")
	}
}

extension OrderTotalItemView {
	enum Size {
		case small
		case large

		var textStyle: TextStyle {
			switch self {
			case .small:
				return .smallBody
			case .large:
				return .header5
			}
		}
	}
}

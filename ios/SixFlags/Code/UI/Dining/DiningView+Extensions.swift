//
//  DiningView+Extensions.swift
//  SixFlags
//
//  Created by Ada Jiang on 7/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SixFlagsKMM
import SwiftUI

extension DiningView {
	enum FullScreenCover: Identifiable {
		case restaurant(RestaurantID)
		case ordersList
		case orderDetail(OrderID)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .restaurant(let restaurantID):
				RestaurantView(restaurantID: restaurantID)
			case .ordersList:
				OrdersView()
			case .orderDetail(let orderID):
				OrderDetailView(orderID: orderID, isModal: true)
			}
		}

		var id: String {
			switch self {
			case .restaurant(let restaurantID):
				return restaurantID.string
			case .ordersList:
				return "OrdersView"
			case .orderDetail(let orderID):
				return orderID
			}
		}
	}
}

extension RestaurantOptionFilterUiModel {
	var image: Image? {
		switch type {
		case .diningPass:
			return Asset.Images.Dining.diningPass.image
		case .mobileFoodOrdering:
			return Asset.Images.Dining.mobileOrdering.image
		default:
			LogError("Unknown RestaurantOptionFilter: \(self)")
			return nil
		}
	}
}

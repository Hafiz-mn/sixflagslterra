//
//  Constants+.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/9/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import MapKit
import SwiftUI

extension Constants {
	enum UI {
		static let cornerRadius = CGFloat(20.0)
		static let buttonIconSize = CGSize(width: 24, height: 24)
		static let refreshPillDuration = CGFloat(3)
		static let header5TwoLineTitleHeight = CGFloat(47)
		static let scrollToTopViewID = "scrollToTopViewID"
		static let scrollToBottomViewID = "scrollToBottomViewID"
		static let disabledColor = Asset.Colors.lightGray.color.opacity(0.5)
		static let pullToRefreshThreshold = CGFloat(120)

		// when the received deep link destination is the same as the presented modal,
		// we need to wait for the modal to fully dismiss before it can be presented again
		static let deepLinkPublisherDelay = RunLoop.SchedulerTimeType.Stride(0.8)

		enum NavigationBar {
			static let height = CGFloat(56)
			static let buttonSize = CGSize(width: 40, height: 40)
			static let backgroundColor = Asset.Colors.darkBlue.color
			enum HeroHeaderHeight {
				static let `default` = CGFloat(242)
				static let large = CGFloat(340)
			}
		}
		enum Padding {
			static let `default` = CGFloat(20.0)
			static let extraLarge = CGFloat(24)
			static let large = CGFloat(16.0)
			static let small = CGFloat(8.0)
			static let screenBottom = CGFloat(10)
		}
		enum Separator {
			static let height = CGFloat(1)
		}
		enum Shadow {
			static let color = Asset.Colors.black.color.opacity(0.25)
			static let radius = CGFloat(12)
			static let x = CGFloat(0)
			static let y = CGFloat(10)
		}
		enum AnimationDuration {
			static let `default` = CGFloat(0.3)
			static let fast = CGFloat(0.15)
		}
		enum LoadingItemCount {
			static let small = Int(3)
			static let large = Int(8)
		}
	}

	enum ApplePay {
		static let DefaultCurrencyCode = "USD"
		static let DefaultCountryCode = "US"
		static let MerchantIdentifier = "merchant.sixflags"
		static let PaymentSummaryLabel = "Six Flags"
	}
}

typealias ParkID = Int32
typealias RestaurantID = Int32
typealias TicketName = String
typealias OrderNumber = String
typealias FolioID = String
typealias PassID = String
typealias MenuItemID = String
typealias FilterID = Int32
typealias CartItemID = String
typealias MarkerID = String
typealias ShopID = Int32
typealias RideID = Int32
typealias EventID = Int32
typealias ShowID = Int32
typealias OrderID = String
typealias AddOnID = String
typealias GamingPassID = Int64

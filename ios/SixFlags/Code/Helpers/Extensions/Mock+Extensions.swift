//
//  Mock+Extensions.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/27/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SixFlagsKMM

extension ParkUiModel {
	static let mock = ParkUiModel(
		parkId: 1,
		name: "Six Flags Great Adventure",
		state: "New Jersey",
		isOpen: true,
		openTimeText: "Park hours 10:00 – 21:00",
		locationText: "90 Miles away  •  Jackson, NJ",
		showMap: true,
		latitude: .zero,
		longitude: .zero,
		parkImageUrl: "https://static.sixflags.com/sites/default/files/mobile/SFOT_Blur_1440x707.jpg",
		isPassAvailable: true,
		accessibilityLinks: AccessibilityLinks(accessibilityGuideUrl: nil, parkVisitLinks: [])
	)
}

extension SelectParkItem.SelectParkUiModel {
	static let mock = SelectParkUiModel(
		parkId: 0,
		name: "Six Flags Hurrican Harbor, Phoenix",
		distanceText: nil,
		locationText: "Location",
		parkImageUrl: "",
		isWaterPark: false,
		latitude: .zero,
		longitude: .zero
	)
}

extension LocationUiModel {
	/// Six Flags Magic Mountain
	static let mock = LocationUiModel(
		latitude: 34.4223,
		longitude: -118.5979
	)
}

extension SponsorUiModel {
	static let mock = SponsorUiModel(
		caption: "Coca Cola",
		logoUrl: "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png"
	)
}

extension EventUiModel {
	static let mock = EventUiModel(
		id: 1,
		name: "Celebrate Grandparents Day",
		thumbnailUrl: "https://staging-static.6flags.com/cdn-cgi/image/w=220,h=220,fit=cover/wp-content/uploads/2020/09/sfot_tasteofthestatefair_website_108580203.jpg",
		date: "Today - May 30th",
		url: "",
		eventSponsor: nil,
		isGamingHouse: false,
		sponsor: .mock
	)
}

extension RideUiModel {
	static let mock = RideUiModel(
		rideId: 1,
		name: "Bugs Bunny National Park Water Tower",
		isFlashPassEligible: true,
		showDirectionsCta: true,
		rideTypeText: "Thrill ride",
		imageUrl: "https://staging-static.6flags.com/cdn-cgi/image/w=220,h=220,fit=cover/wp-content/uploads/2020/04/3-1.jpg",
		captionText: "4 min walk",
		location: .mock,
		sponsor: .mock, 
		isLive: false
	)
}

extension FeaturedRestaurantUiModel {
	static let mock = FeaturedRestaurantUiModel(
		restaurantId: 1,
		name: "Funnel Cake Factory Boardwalk",
		imageUrl: "",
		cuisineTypeText: "American",
		hasMobileFoodOrdering: true,
		sponsor: .mock
	)
}

extension RestaurantUiModel {
	static let mock = RestaurantUiModel(
		restaurantId: 1,
		cuisines: [.american],
		name: "Bubba’s Texas Giant Hot Dogs",
		description: "Serving up all of the family favourites, from mouth watering cheeseburgers to vegan wraps.",
		hasMobileFoodOrdering: true,
		acceptsDiningPass: true,
		isOpen: false,
		imageUrl: "https://staging-static.6flags.com/cdn-cgi/image/w=220,h=220,fit=cover/wp-content/uploads/2020/04/3-1.jpg",
		cuisineLabelText: "American",
		showWayFindingCTA: true,
		location: .mock,
		sponsor: .mock
	)
}

extension PassUiModel_ {
	static let mock = PassUiModel_(
		folioId: "",
		ownerName: "Andrew Reynolds",
		passName: "2023 Gold Pass",
		mediaNumber: "60010000222860147683",
		expiryDate: "01/12/2023",
		passColor: .gold,
		showUpdatedPill: false,
		hasSpeedyAssociated: true,
		speedyRedeemableId: nil,
		passType: .day,
		dataForms: [],
		isFolioActive: false,
		isExpired: false,
		isUsed: false,
		isNewPass: false,
		hasBenefitsToShow: false
	)
}

extension MenuUiModel {
	static let mock = MenuItemUiModelRichItemUiModel(
		id: "",
		title: "Flags Famous Dog with Fries",
		thumbnailUrl: "",
		calorieText: "1024 kcal",
		priceText: "$12.99",
		diningPlanText: "Dining Pass: Snack"
	)
}

extension ParkHomeContent.AddOnsRowComponent {
	static let mock = ParkHomeContent.AddOnsRowComponent(
		id: "1",
		isStartBlock: true,
		isEndBlock: true,
		inProgress: false,
		errorMessage: nil,
		title: Localizable.MyPasses.Content.addOnsHeader,
		caption: Localizable.MyPasses.Content.addOnsCaption,
		showSeeAllCta: false,
		addOns: [
			AddOnUiModel(type: AddOnTypeUiModel.flashPass, url: "", hasSpeedyMouseAccess: true, deviceLanguage: DeviceLanguageUIModel.english),
			AddOnUiModel(type: AddOnTypeUiModel.parkingPass, url: "", hasSpeedyMouseAccess: true, deviceLanguage: DeviceLanguageUIModel.english),
			AddOnUiModel(type: AddOnTypeUiModel.diningPass, url: "", hasSpeedyMouseAccess: true, deviceLanguage: DeviceLanguageUIModel.english),
			AddOnUiModel(type: AddOnTypeUiModel.speedyPass, url: "", hasSpeedyMouseAccess: true, deviceLanguage: DeviceLanguageUIModel.english),
		],
		storeUrl: ""
	)
}

extension ParkHomeContent.EventsComponent {
	static let mock = ParkHomeContent.EventsComponent(
		id: "",
		isStartBlock: true,
		isEndBlock: true,
		inProgress: false,
		errorMessage: nil,
		title: Localizable.Home.EventsContent.title,
		subtitle: Localizable.Home.EventsContent.caption,
		showSeeAllCta: true,
		events: [.mock, .mock]
	)
}

extension ParkHomeContent.ShopsComponent {
	static let mock = ParkHomeContent.ShopsComponent(
		id: "",
		isStartBlock: true,
		isEndBlock: true,
		inProgress: false,
		errorMessage: nil,
		title: Localizable.Home.EventsContent.title,
		caption: Localizable.Home.EventsContent.caption,
		showSeeAllCta: true,
		shops: [ShopUiModel.mock]
	)
}

extension ParkHomeContent.ExploreParkComponent {
	static let mock = ParkHomeContent.ExploreParkComponent(
		id: "1",
		isStartBlock: true,
		isEndBlock: true,
		title: "Title",
		subtitle: "Subtitle"
	)
}

extension PassProductUiModel {
	static let mock = PassProductUiModel(
		id: "platinumsp",
		parkId: 32,
		accessoId: "platinumsp",
		title: "2022 Extreme Pass 2022",
		priceCaptionTexts: [
			.init(text: "$8.99", style: .bold),
			.init(text: "or $8.99/month*", style: .normal),
		],
		description: "Unlimited visits to Six Flags Discovery Kingdom through labor day",
		prePriceCaption: nil,
		priceText: "$8.99",
		includeMonthSuffix: true,
		postPriceCaption: "*after $7.99 initial payment, or a total of $8.99",
		passColor: .diamond,
		benefits: [
			.init(text: "Something that's included", isIncluded: true),
			.init(text: "Something that's NOT included", isIncluded: false),
		],
		showSaveMoreCTA: false,
		purchaseUrl: "",
		isAllParksPassport: false,
		footerText: nil
	)
}

extension CouponUiModel {
	static let mock = CouponUiModel(
		name: "Other",
		code: "123",
		validityText: "Validity text",
		remainingText: "2 of 3",
		expirationDayWarning: false,
		isRedeemed: false,
		mediaNumber: "",
		excludeBarcode: false
	)
}

extension RideUiModel_ {
	static let mock = RideUiModel_(
		id: 1,
		name: "AQUAMAN: Power Wave",
		waitTime: "35-45 min wait",
		thumbnailUrl: "",
		isFeatured: true,
		isFlashPassEligible: true,
		type: .family,
		status: .open,
		sponsor: .mock,
		isLive: false
	)
}

extension BagItemUiModel {
	static let mock = BagItemUiModel(
		itemId: "",
		lineId: "",
		title: "Bacon Cheeseburger with Fries ",
		price: "$10.99",
		captions: [
			"Add Ranch to your Fries ($0.89)",
			"No Tomato",
			"Coke Zero",
		],
		diningPlanText: "Dining Pass: Meal",
		quantity: 1
	)
}

extension ShopUiModel_ {
	static let mock = ShopUiModel_(
		id: 1,
		name: "Calico Gifts and Souvenirs and LOTS of other stuff",
		description: "",
		isFeatured: true,
		location: .init(latitude: 0, longitude: 0),
		thumbnailUrl: "",
		showWayFindingCTA: true,
		sponsor: .mock
	)
}

extension ShopUiModel {
	static let mock = ShopUiModel(
		id: 1,
		name: "Shop name",
		thumbnailUrl: "",
		showDirectionsCta: true,
		location: .mock,
		sponsor: .mock
	)
}

extension ShowUiModel {
	static let mock = ShowUiModel(
		id: 1,
		name: "Looney Tunes Countdown to the Thunderdome",
		locationInPark: "Silver Star Carousel Stage",
		thumbnailUrl: "",
		startTimes: ["11:30AM", "2:30PM", "4:30PM"],
		sponsor: .mock
	)
}

extension ParkHomeContent.ShowsComponent {
	static let mock = ParkHomeContent.ShowsComponent(
		id: "1",
		isStartBlock: true,
		isEndBlock: true,
		inProgress: false,
		errorMessage: nil,
		title: "More Fun",
		caption: "Save the date!",
		showSeeAllCta: true,
		shows: [.mock, .mock]
	)
}

extension ShowUiModel_ {
	static let mock = ShowUiModel_(
		id: 1,
		name: "Fat Tuesday’s Jamboree at the Bon Ami Bayou",
		thumbnailUrl: "",
		locationInPark: "Rockville to Crackaxle Canyon Screampunk District",
		startTimes: ["11:30AM", "2:30PM", "4:30PM"],
		type: .entertainment,
		isUpcoming: true,
		sponsor: .mock
	)
}

extension OrderTotalUiModel {
	static let mock = OrderTotalUiModel(
		inProgress: false,
		error: nil,
		lines: [
			.init(
				label: "Item Total",
				value: "$45.86",
				captions: [],
				valueUiTag: ""
			),
			.init(
				label: "Tax",
				value: "$2.03",
				captions: [],
				valueUiTag: ""
			),
			.init(
				label: "Dining Pass Credits Used",
				value: "-$14.99",
				captions: [
					"1x Chicken Bites",
					"1x Bacon Cheeseburger with Fries",
				],
				valueUiTag: ""
			),
			.init(
				label: "Member Benefits",
				value: "-$3.80",
				captions: [
					"1x Bottle of Water",
					"1x Corn Dog",
				],
				valueUiTag: ""
			),
		],
		grandTotalText: "$26.90"
	)
}

extension AccessibilityLinks {
	static let mock = AccessibilityLinks(
		accessibilityGuideUrl: "https://www.sixflags.com/overtexas/plan-your-visit/accessibility",
		parkVisitLinks: [
			ParkVisitLink(
				labelText: "Health & Safety Guide",
				url: "https://www.sixflags.com/overtexas/plan-your-visit/safety-protocols",
				analyticsEvent: TermsEvents.HealthSafetyViewIntent(),
				tag: ""
			),
			ParkVisitLink(
				labelText: "Guest Safety",
				url: "https://www.sixflags.com/overtexas/plan-your-visit/guest-safety",
				analyticsEvent: TermsEvents.GuestSafetyViewIntent(),
				tag: ""
			),
			ParkVisitLink(
				labelText: "Park Policies",
				url: "https://www.sixflags.com/overtexas/plan-your-visit/park-policies",
				analyticsEvent: TermsEvents.ParkPoliciesViewIntent(),
				tag: ""
			),
			ParkVisitLink(
				labelText: "FAQ",
				url: "https://www.sixflags.com/overtexas/help/frequently-asked-questions",
				analyticsEvent: TermsEvents.FaqViewIntent(),
				tag: ""
			),
		]
	)
}

extension GameUiModel {
	static let mock = GameUiModel(
		type: .leagueOfLegends,
		name: "League of Legends",
		station: "PC",
		minAge: 14,
		isSelected: false
	)
}

extension GamingPassUiModel {
	static let mock = GamingPassUiModel(
		mediaNumber: "#234567891011",
		firstName: "Julián",
		lastName: "Álvarez",
		isSelected: false
	)
}

extension GamingSignupContent.HeaderComponent {
	static let mock = GamingSignupContent.HeaderComponent(
		id: "",
		title: Localizable.Gaming.SignUp.title,
		date: Localizable.Gaming.Event.date,
		location: Localizable.Gaming.Event.location,
		locationStatus: .atThePark
	)
}

extension GamingSignupContent.PassSelectionComponent {
	static let mock = GamingSignupContent.PassSelectionComponent(
		id: "",
		title: Localizable.Gaming.PassSelection.title,
		passes: [.mock, .mock]
	)
}

extension GamingSignupContent.PlayerDetailsComponent {
	static let mock = GamingSignupContent.PlayerDetailsComponent(
		id: "",
		title: Localizable.Gaming.PlayerDetails.title,
		detailsForm: [
			.init(
				id: nil,
				inputType: .name,
				label: "First Name",
				value: "",
				error: nil,
				validationEnabled: false,
				validator: { _ in nil }
			),
		]
	)
}

extension GamingSignupContent.SweepstakesComponent {
	static let mock = GamingSignupContent.SweepstakesComponent(
		id: "",
		title: Localizable.Gaming.Sweepstakes.title,
		acceptedSweepstakesTerms: false,
		hasEnteredSweepstakes: false,
		error: nil
	)
}

extension GamingSignupContent.GameSelectionComponent {
	static let mock = GamingSignupContent.GameSelectionComponent(
		id: "",
		title: Localizable.Gaming.GameSelection.title,
		games: [.mock, .mock],
		isError: false
	)
}

extension TicketUiModel {
	static let mock = TicketUiModel(id: 1, ownerName: "Name Name", time: "11:40 - 12:00 ", station: "Fortnite - PC")
}
extension SelectPassholdersView {
	static let mock: SelectPassholdersView = {
		let passMealSummaryModel1 = SelectPassholdersView.buildPassMealSummaryModel(
			title: "Karon Mozie (3 Meal / 1 Snack)",
			options: [
				buildCreditDetailModel(
					type: "ssd",
					creditId: "09",
					title: "1 Snack Credit Available",
					status: UiCreditStatus(type: .available, subtitle: ""),
					options: [
						buildSelectableBagDetailModel(
							id: "khb",
							title: "Cheese Burger",
							price: "12.59",
							quantity: 2,
							uuid: "dfdf",
							diningPlanType: "fddfdf",
							enableCTA: true,
							isSelected: false,
							creditId: "dfdf",
							creditItemId: "creditItemId1",
							diningPassMealUiModel: buildDiningPassMealUIModel(
								title: "dff",
								price: 23,
								quantity: 2,
								uuid: "22323",
								diningPlanType: "23",
								enableCTA: true,
								isSelected: true,
								creditItemId: "creditItemId1"
							)
						),
						buildSelectableBagDetailModel(
							id: "khb",
							title: "BBQ Burger",
							price: "12.59",
							quantity: 2,
							uuid: "dfdf",
							diningPlanType: "fddfdf",
							enableCTA: true,
							isSelected: true,
							creditId: "ddf",
							creditItemId: "creditItemId1",
							diningPassMealUiModel: buildDiningPassMealUIModel(
								title: "dff",
								price: 23,
								quantity: 2,
								uuid: "22323",
								diningPlanType: "23",
								enableCTA: true,
								isSelected: true,
								creditItemId: "creditItemId1"
							)
						),
					],
					isSelected: true
				),
			],
			mealCreditCount: 2,
			snackCreditCount: 2
		)
		return SelectPassholdersView(
			navHeader: Localizable.Bag.Action.seasonDining,
			section: [passMealSummaryModel1],
			subNavHeader: "Select Passholder to apply dining pass"
		)
	}()
	// MARK: - 🛠️ Build for pass meal model
	static func buildPassMealSummaryModel(title: String, options: [CreditDetailsUiModel], mealCreditCount: Int32, snackCreditCount: Int32) -> PassDetailsUiModel {
		PassDetailsUiModel(title: title, credits: options, mealCreditCount: mealCreditCount, snackCreditCount: snackCreditCount)
	}
	// MARK: - 🛠️ Build for credit details model
	static func buildCreditDetailModel(type: String, creditId: String, title: String, status: UiCreditStatus, options: [EligibleItemsUiModel], isSelected: Bool) -> CreditDetailsUiModel {
		CreditDetailsUiModel(type: type, creditId: creditId, title: title, status: status, eligibleItems: options, isSelected: isSelected)
	}
	// MARK: - 🛠️ Build for bag details model
	static func buildSelectableBagDetailModel(
		id: String,
		title: String,
		price: String,
		quantity: Int,
		uuid: String,
		diningPlanType: String,
		enableCTA: Bool,
		isSelected: Bool,
		creditId: String,
		creditItemId: String,
		diningPassMealUiModel: DiningPassMealUiModel
	) -> EligibleItemsUiModel {
		let eligibleItemsUiModel = EligibleItemsUiModel(
			indexedId: "1",
			id: id,
			title: title,
			quantity: Int32(quantity),
			price: price,
			uuid: uuid,
			diningPlanType: diningPlanType,
			enableCTA: enableCTA,
			isSelected: isSelected,
			creditId: creditId,
			diningPassMealUiModel: diningPassMealUiModel,
			creditItemId: creditItemId
		)
		return eligibleItemsUiModel
	}
	// MARK: - 🛠️ Build for bag details model
	static func buildDiningPassMealUIModel(title: String, price: Double, quantity: Int, uuid: String, diningPlanType: String, enableCTA: Bool, isSelected: Bool, creditItemId: String) -> DiningPassMealUiModel {
		let mealUiModel = DiningPassMealUiModel(
			indexedLineItemId: uuid,
			itemId: uuid,
			name: title,
			priceText: String(format: "$%.2f", price),
			hasCreditApplied: false,
			diningPlanLabel: diningPlanType,
			enableApplyCTA: enableCTA,
			creditItemId: creditItemId
		)
		return mealUiModel
	}
}

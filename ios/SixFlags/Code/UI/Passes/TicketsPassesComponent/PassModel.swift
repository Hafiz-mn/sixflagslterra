//
//  PassModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 6/23/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import SixFlagsKMM

struct PassModel: Identifiable {
	let id: String
	let ownerName: String
	let passName: String
	let passType: String?
	let passColor: PassColorUiModel
	let mediaNumber: String?
	let folioID: String?
	let expiryDate: String?
	let station: String?
	let time: String?
	let showUpdatedPill: Bool
	let isGamingHouse: Bool
	let hasSpeedyAssociated: Bool
	let speedyReedemableId: String?
	let isExpired: Bool
	let hasBenefitsToShow: Bool
	let dataForms: [FormInput<EditLicensePlateInputId>]

	init(
		id: String,
		ownerName: String,
		passName: String,
		passColor: PassColorUiModel,
		mediaNumber: String? = nil,
		folioID: String? = nil,
		expiryDate: String? = nil,
		station: String? = nil,
		time: String? = nil,
		showUpdatedPill: Bool = false,
		passType: String? = nil,
		hasSpeedyAssociated: Bool = false,
		isExpired: Bool = false,
		speedyReedemableId: String? = nil,
		hasBenefitsToShow: Bool = false,
		dataForms: [FormInput<EditLicensePlateInputId>] = []
	) {
		self.id = id
		self.ownerName = ownerName
		self.passName = passName
		self.passType = passType
		self.passColor = passColor
		self.mediaNumber = mediaNumber
		self.folioID = folioID
		self.expiryDate = expiryDate
		self.station = station
		self.time = time
		self.showUpdatedPill = showUpdatedPill
		self.isGamingHouse = passColor == .red
		self.hasSpeedyAssociated = hasSpeedyAssociated
		self.speedyReedemableId = speedyReedemableId
		self.isExpired = isExpired
		self.dataForms = dataForms
		self.hasBenefitsToShow = hasBenefitsToShow
	}
}

extension PassModel {
	init(pass: PassUiModel_) {
		self.init(
			id: pass.id,
			ownerName: pass.ownerName,
			passName: pass.passName,
			passColor: pass.passColor,
			mediaNumber: pass.mediaNumber,
			folioID: pass.folioId,
			expiryDate: pass.expiryDate,
			showUpdatedPill: pass.showUpdatedPill,
			passType: pass.passType.name,
			hasSpeedyAssociated: pass.hasSpeedyAssociated,
			isExpired: pass.isExpired,
			speedyReedemableId: pass.speedyRedeemableId,
			hasBenefitsToShow: pass.hasBenefitsToShow,
			dataForms: pass.dataForms
		)
	}

	init(gamingTicket: TicketUiModel) {
		self.init(
			id: gamingTicket.id.string,
			ownerName: gamingTicket.ownerName,
			passName: Localizable.Events.gamingHouse,
			passColor: .red,
			station: gamingTicket.station,
			time: gamingTicket.time
		)
	}

	static let mock = PassModel(
		id: "",
		ownerName: "Name",
		passName: "Speedy Preferred",
		passColor: .speedy,
		passType: PassType.day.name,
		hasSpeedyAssociated: true,
		speedyReedemableId: nil,
		dataForms: []
	)

	init(speedyPass: SpeedyPassUiModel) {
		self.init(
			id: speedyPass.folioId,
			ownerName: speedyPass.ownerName,
			passName: speedyPass.passName,
			passColor: speedyPass.passColor,
			mediaNumber: speedyPass.mediaNumber,
			showUpdatedPill: false,
			passType: nil,
			hasSpeedyAssociated: speedyPass.hasSpeedy,
			speedyReedemableId: nil,
			dataForms: []
		)
	}
}

extension PassModel {
	var hasSpeedyPassWithSeason: Bool {
		passType == PassType.season.name && hasSpeedyAssociated
	}

	var hasSpeedyPassWithDay: Bool {
		passType == PassType.day.name && hasSpeedyAssociated
	}
}

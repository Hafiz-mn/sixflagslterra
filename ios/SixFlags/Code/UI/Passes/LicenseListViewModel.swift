//
//  LicenseListViewModel.swift
//  SixFlags
//
//  Created by Krishna Kumar on 8/31/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM

struct License: Identifiable {
	var id: Int
	var licensePlate: String
}

enum LicenseSheetState {
	case hidden
	case editing(Int)
}

extension LicenseListView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		@Published var licenses: [License] = []
		@Published var showSaveButton = false
		@Published var licenseSheetState: LicenseSheetState = .hidden
		var passModel: PassModel
		var licensePlateOne: String {
			licensePlate(for: 0)
		}

		var licensePlateTwo: String {
			licensePlate(for: 1)
		}

		init(pass: PassModel) {
			self.passModel = pass
		}

		func licensePlate(for index: Int) -> String {
			var id: EditLicensePlateInputId = .licensePlateOne
			if index == 1 {
				id = .licensePlateTwo
			}
			return passModel.dataForms.first(where: { $0.id == id })?.value ?? ""
		}

		func fetchLicensePlates() {
			self.licenses = [
				License(id: 0, licensePlate: licensePlateOne),
				License(id: 1, licensePlate: licensePlateTwo),
			]
		}

		func startEditingLicense(_ index: Int) {
			self.licenseSheetState = .editing(index)
		}

		func endEditingLicense() {
			self.licenseSheetState = .hidden
		}
	}
}

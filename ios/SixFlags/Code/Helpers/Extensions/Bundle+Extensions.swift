//
//  Bundle+Extensions.swift
//  SixFlags
//
//  Created by Ada Jiang on 5/30/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation

extension Bundle {
	var identifier: String? {
		infoDictionary?["CFBundleIdentifier"] as? String
	}

	var releaseVersion: String? {
		infoDictionary?["CFBundleShortVersionString"] as? String
	}

	var buildVersion: String? {
		infoDictionary?["CFBundleVersion"] as? String
	}

	var releaseVersionNumberPretty: String? {
		if let releaseVersion {
			return "Version: \(releaseVersion)"
		} else {
			return nil
		}
	}
}

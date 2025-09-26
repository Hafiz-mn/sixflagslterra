//
//  LaunchScreenViewModel.swift
//  SixFlags
//
//  Created by Ada Jiang on 5/30/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import FueledUtilsCombine
import SixFlagsKMM
import UIKit

extension LaunchScreenView {
	final class ViewModel: CombineExtensionsProvider, ObservableObject {
		private let viewModel: SplashLoadingViewModel = ViewModelProvider.shared.getSplashLoadingViewModel()
		private let state: StateObserver<SplashLoadingState, SplashLoadingAction>

		@Published private(set) var error: String?
		@Published private(set) var attemptForcedAppUpdate = false
		@Published private(set) var hasLoaded = false

		init() {
			state = StateObserver(viewModel)
			state.$value
				.sink { [weak self] in
					self?.error = $0.error
					self?.attemptForcedAppUpdate = $0.attemptForcedAppUpdate
					self?.hasLoaded = $0.hasLoaded
				}
				.store(in: &combineExtensions.cancellables)
		}

		func retry() {
			viewModel.onViewAction(action: .Retry())
		}

		func onUpdateCTAtap() {
			Task {
				do {
					let isUpdateAvailable = try await isUpdateAvailable()
					DispatchQueue.main.async {
						if isUpdateAvailable,
						   let url = URL(string: Constants.appStoreURL) {
							UIApplication.shared.open(url)
						} else {
							self.viewModel.onViewAction(action: .SkipAppUpdate())
						}
					}
				} catch {
					LogDebug("Force upgrade error: \(error.localizedDescription)")
					self.viewModel.onViewAction(action: .SkipAppUpdate())
				}
			}
		}

		private func isUpdateAvailable() async throws -> Bool {
			guard let currentVersion = Bundle.main.releaseVersion,
				  let identifier = Bundle.main.identifier,
				  let url = URL(string: "https://itunes.apple.com/lookup?bundleId=\(identifier)") else {
				throw VersionError.invalidBundleInfo
			}
			LogDebug("current release version:\(currentVersion), identifier:\(identifier)")

			let (data, response) = try await URLSession.shared.data(from: url)

			guard
				let response = response as? HTTPURLResponse,
				response.statusCode == 200,
				let json = try JSONSerialization.jsonObject(with: data, options: [.allowFragments]) as? [String: Any],
				let result = (json["results"] as? [Any])?.first as? [String: Any],
				let version = result["version"] as? String
			else {
				throw VersionError.invalidResponse
			}
			LogDebug("App store version:\(version)")
			return version != currentVersion
		}
	}

	enum VersionError: Error {
		case invalidResponse, invalidBundleInfo
	}
}

//
//  ParkMapViewModel.swift
//  SixFlags
//
//  Created by Robert Deans on 3/23/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import FueledUtilsCombine
import FueledUtilsCore
import SixFlagsKMM
import WebKit

typealias WayfindingLocation = (name: String, latitude: Double, longitude: Double, id: Int32)

extension ParkMapView {
	final class ViewModel: ObservableObject, CombineExtensionsProvider {
		private let viewModel = ViewModelProvider.shared.getMapViewModel()
		private var state: StateObserver<MapState, MapAction>

		@Published private(set) var mapURL: URL?
		@Published private(set) var isPdfUrl = false
		@Published private(set) var inProgress = false
		@Published private(set) var selectedMapLocation: MapLocationUiModel?
		@Published private(set) var isWayFindingMode = false
		@Published private(set) var errorMessage: String?
		@Published private(set) var filtersPillText = ""
		@Published private(set) var displayFiltersPill = false
		@Published private(set) var shouldExitWayFinding = false
		@Published private(set) var showWayFindingCTA = false
		@Published private(set) var showRecenterCTA = false

		private(set) var parkMapWebViewContainer: ParkMapWebViewContainer!

		init() {
			state = StateObserver(viewModel)

			parkMapWebViewContainer = ParkMapWebViewContainer(
				url: $mapURL,
				onURLChanged: { [weak self] in
					self?.viewModel.onViewAction(action: .UrlUpdated(url: $0))
				},
				onMarkerTapped: { [weak self] in
					self?.viewModel.onViewAction(action: .MarkerTapped(urlWithMarkerId: $0))
				}
			)

			state.$value.sink { [weak self] in
				self?.mapURL = URL(string: $0.mapUrl)
				self?.isPdfUrl = $0.isPdfUrl
				self?.isWayFindingMode = $0.isWayFindingMode
				self?.inProgress = $0.selectionInProgress
				self?.selectedMapLocation = $0.selectedMapLocation
				self?.errorMessage = $0.errorMessage
				self?.filtersPillText = $0.filtersPillText
				self?.displayFiltersPill = $0.displayFiltersPill
				self?.shouldExitWayFinding = $0.shouldExitWayFinding
				self?.showWayFindingCTA = $0.showWayFindingCTA
				self?.showRecenterCTA = $0.showReCenterCTA
			}
			.store(in: &combineExtensions.cancellables)
		}

		func onRecenterTapped() {
			viewModel.onViewAction(action: .RecenterMap())
		}

		func onCloseLocationViewTapped() {
			viewModel.onViewAction(action: .DeselectMarker())
		}

		func exitWayFindingMode() {
			parkMapWebViewContainer.executeExitWayFindingJavascript()
			viewModel.onViewAction(action: .ExitWayFinding())
		}

//		func initiateWayfinding(to location: WayfindingLocation) {
//			viewModel.onViewAction(
//				action: .InitiateWayFinding(
//					locationName: location.name,
//					locationLat: location.latitude,
//					locationLong: location.longitude,
//					id: location.id
//				)
//			)
//		}
	}
}

extension ParkMapView {
	final class ParkMapWebViewContainer: CombineExtensionsProvider {
		let webView = WKWebView(frame: .zero, configuration: .parkMapWebViewConfiguration)
		private var urlObserver: AnyObject?
		private let onURLChanged: (String) -> Void
		private let onMarkerTapped: (String) -> Void

		init(
			url mapViewURL: Published<URL?>.Publisher,
			onURLChanged: @escaping (String) -> Void,
			onMarkerTapped: @escaping (String) -> Void
		) {
			self.onURLChanged = onURLChanged
			self.onMarkerTapped = onMarkerTapped

			mapViewURL
				.ignoreNil()
				.removeDuplicates(by: { $0.absoluteString == $1.absoluteString })
				.receive(on: DispatchQueue.main)
				.sink { [weak self] url in
					/// Conflicting Xcode messages...
					/// Warning on `main` thread: "This method should not be called on the main thread as it may lead to UI unresponsiveness."
					/// Crash on .global(qos: .userInteractive: "WKWebView.load(:) must be used from main thread only"
					/// More info on the Apple bug here --> https://developer.apple.com/forums/thread/714467?answerId=734799022#734799022

					guard let markerID = ParkMapWebViewContainer.markerID(for: url) else {
						LogTrace("🗺 Map URL: \(url.absoluteString)")
						self?.webView.load(URLRequest(url: url))
						return
					}

					/// Apparently the order of the query parameters does matter to prevent hard reloads
					/// For consistency and best UX, moving the markerID query param to the end appears to deliver the best results
					let markerIDQueryParam = "?m/\(markerID)"
					let updatedURLString = url.absoluteString.replacingOccurrences(of: markerIDQueryParam, with: "").appending(markerIDQueryParam)
					let updatedURL = URL(string: updatedURLString)!
					LogTrace("🗺 Map URL: \(updatedURL.absoluteString)")
					self?.webView.load(URLRequest(url: updatedURL))
				}
				.store(in: &combineExtensions.cancellables)

			observeMarkerTaps()
		}

		private func observeMarkerTaps() {
			var previousMarkerID: MarkerID?

			urlObserver = webView.observe(\.url) { [weak self] webView, _ in
				guard let webViewURL = webView.url else {
					return
				}

				self?.onURLChanged(webViewURL.absoluteString)

				guard let markerID = Self.markerID(for: webViewURL) else {
					previousMarkerID = nil
					return
				}

				/// iOS WKWebView is more sensitive to query param changes than the Android equivalent.
				/// In order to prevent an infinite loop of KMM update and url observations,
				/// we need to check against sequential `markerID`s and filter accordingly
				if markerID == previousMarkerID {
					return
				}

				previousMarkerID = markerID
				self?.onMarkerTapped(webViewURL.absoluteString)
			}
		}

		fileprivate static func markerID(for url: URL?) -> String? {
			let regexMarkerIDString = #"(m/\d+)"#
			let regex = Regex(regexMarkerIDString)!

			guard
				let urlString = url?.absoluteString,
				let regexMatch = regex.groups(in: urlString).first?.first,
				let markerID = regexMatch.split(separator: "/").last
			else {
				return nil
			}
			return String(markerID)
		}

		fileprivate func executeExitWayFindingJavascript() {
			let exitWayFindingJavascript = """
document.getElementById("turn-by-turn").getElementsByClassName("close-button")[0].click();
"""
			webView.evaluateJavaScript(exitWayFindingJavascript)
		}

		deinit {
			urlObserver = nil
		}
	}
}

extension WKWebViewConfiguration {
	fileprivate static var parkMapWebViewConfiguration: WKWebViewConfiguration {
		/// Adding this Javascript code allows the WebView to hide location windows when a marker is tapped
		/// And the top navigation bar when way-finding is active
		let css = """
#balloon-wrapper {
	display:none!important;
}
#turn-by-turn .top-bar {
	display: none !important;
}
"""
		/// css for `innerHTML` must be transformed to single line
		let cssString = css.components(separatedBy: .newlines).joined()

		let hideConcept3DElements: String = """
javascript:(function() {
	var node = document.createElement('style');
	node.type = 'text/css';
	node.innerHTML = '\(cssString)';
	document.head.appendChild(node);
})();
"""

		let hideConcept3DElementsScript = WKUserScript(
			source: hideConcept3DElements,
			injectionTime: .atDocumentEnd,
			forMainFrameOnly: true
		)
		let userContentController = WKUserContentController()
		userContentController.addUserScript(hideConcept3DElementsScript)
		let configuration = WKWebViewConfiguration()
		configuration.userContentController = userContentController

		return configuration
	}
}

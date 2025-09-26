//
//  BarcodeScannerView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/28/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import AVFoundation
import Foundation
import SwiftUI

struct BarcodeScannerView: UIViewControllerRepresentable {
	@Binding var isScannerActive: Bool
	@Binding var scannerBounds: CGRect
	@Binding var shouldPauseSession: Bool

	let barcodeDetected: (String) -> Void

	func makeUIViewController(context: Context) -> UIViewController {
		let viewController = UIViewController()
		if let previewLayer = context.coordinator.previewLayer {
			viewController.view.layer.addSublayer(previewLayer)
			previewLayer.videoGravity = AVLayerVideoGravity.resizeAspectFill
			previewLayer.frame = viewController.view.layer.frame
		}

		return viewController
	}

	func makeCoordinator() -> Coordinator {
		let coordinator = Coordinator(self)
		return coordinator
	}

	func updateUIViewController(_ uiViewController: UIViewController, context: Context) {
		context.coordinator.updateOutput(isScannerActive: isScannerActive)
		context.coordinator.updateRectOfInterest(to: scannerBounds)
		context.coordinator.pauseResumeSession(shouldPause: shouldPauseSession)
	}

	static func dismantleUIViewController(_ uiViewController: UIViewController, coordinator: Coordinator) {
		coordinator.stopSession()
		coordinator.teardownAVCapture()
	}
}

extension BarcodeScannerView {
	class Coordinator: NSObject, AVCaptureMetadataOutputObjectsDelegate {
		private let parent: BarcodeScannerView

		private let session = AVCaptureSession()
		private let sessionQueue = DispatchQueue(label: "sessionQueue")
		private(set) var previewLayer: AVCaptureVideoPreviewLayer?
		private let captureMetadataOutput = AVCaptureMetadataOutput()

		init(_ parent: BarcodeScannerView) {
			self.parent = parent
			super.init()
			setupCaptureSession()

			switch AVCaptureDevice.authorizationStatus(for: .video) {
			case .notDetermined:
				AVCaptureDevice.requestAccess(for: .video) { [unowned self] granted in
					if granted {
						startSession()
					}
				}
			case .authorized:
				startSession()
			// TODO: if user has denied permission, show alert to enable permission in settings
			default:
				break
			}
		}

		private func setupCaptureSession() {
			guard
				let captureDevice = AVCaptureDevice.default(.builtInWideAngleCamera, for: .video, position: .back),
				let deviceInput = try? AVCaptureDeviceInput(device: captureDevice),
				session.canAddInput(deviceInput)
			else {
				return
			}

			session.addInput(deviceInput)
			session.addOutput(captureMetadataOutput)

			captureMetadataOutput.setMetadataObjectsDelegate(self, queue: sessionQueue)
			captureMetadataOutput.metadataObjectTypes = [.code128, .code39, .code93, .ean13, .ean8, .itf14, .upce, .qr]
			previewLayer = AVCaptureVideoPreviewLayer(session: session)
		}

		fileprivate func updateRectOfInterest(to scannerBounds: CGRect) {
			guard
				scannerBounds != .zero,
				let previewLayer = previewLayer
			else {
				return
			}
			captureMetadataOutput.rectOfInterest = previewLayer.metadataOutputRectConverted(fromLayerRect: scannerBounds)
		}

		fileprivate func updateOutput(isScannerActive: Bool) {
			if isScannerActive {
				if session.outputs.isEmpty {
					session.addOutput(captureMetadataOutput)
				}
			} else {
				if !session.outputs.isEmpty {
					session.removeOutput(captureMetadataOutput)
				}
			}
		}

		fileprivate func pauseResumeSession(shouldPause: Bool) {
			if shouldPause {
				stopSession()
			} else {
				startSession()
			}
		}

		private func startSession() {
			sessionQueue.async { [weak self] in
				if let self, !self.session.isRunning {
					self.session.startRunning()
				}
			}
		}

		fileprivate func stopSession() {
			sessionQueue.async { [weak self] in
				if let self, self.session.isRunning {
					self.session.stopRunning()
				}
			}
		}

		fileprivate func teardownAVCapture() {
			if let previewLayer = previewLayer {
				previewLayer.removeFromSuperlayer()
				self.previewLayer = nil
			}
		}

		func metadataOutput(_ output: AVCaptureMetadataOutput, didOutput metadataObjects: [AVMetadataObject], from connection: AVCaptureConnection) {
			guard
				let metadataObj = metadataObjects.first as? AVMetadataMachineReadableCodeObject,
				let barcodeValue = metadataObj.stringValue
			else {
				return
			}
			parent.barcodeDetected(barcodeValue)
		}
	}
}

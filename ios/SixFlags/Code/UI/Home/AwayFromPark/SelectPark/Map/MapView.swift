//
//  MapView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/22/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Foundation
import MapKit
import SixFlagsKMM
import SwiftUI

private enum MapConstants {
	static let selectParkRegion = MKCoordinateRegion(
		center: CLLocationCoordinate2D(latitude: 37.0902, longitude: -95.7129),
		span: MKCoordinateSpan(latitudeDelta: 60, longitudeDelta: 60)
	)
	static let userRegionSpan = MKCoordinateSpan(latitudeDelta: 1, longitudeDelta: 1)
}

struct MapView: UIViewRepresentable {
	let annotations: [ParkAnnotation]
	@Binding var selectedAnnotation: ParkAnnotation?
	@Binding var shouldSetRegionToUserLocation: Bool

	func makeUIView(context: Context) -> MKMapView {
		let mapView = MKMapView()
		mapView.delegate = context.coordinator
		mapView.setRegion(MapConstants.selectParkRegion, animated: true)
		mapView.showsUserLocation = true
		return mapView
	}

	func updateUIView(_ mapView: MKMapView, context: Context) {
		// user annotation gets added first
		if mapView.annotations.count < 2 {
			mapView.removeAnnotations(annotations)
			mapView.addAnnotations(annotations)
		}
		if shouldSetRegionToUserLocation {
			setRegionToUserLocation(from: mapView)
		}

		if selectedAnnotation == nil {
			mapView.annotations.forEach {
				mapView.deselectAnnotation($0, animated: true)
			}
		}
	}

	func makeCoordinator() -> Coordinator {
		 Coordinator(self)
	}

	private func setRegionToUserLocation(from mapView: MKMapView) {
		let userRegion = MKCoordinateRegion(
			center: mapView.userLocation.coordinate,
			span: MapConstants.userRegionSpan
		)
		mapView.setRegion(userRegion, animated: true)
	}
}

extension MapView {
	class Coordinator: NSObject, MKMapViewDelegate {
		private let parent: MapView

		init(_ parent: MapView) {
			self.parent = parent
		}

		func mapView(_ mapView: MKMapView, viewFor annotation: MKAnnotation) -> MKAnnotationView? {
			let annotationView = MKMarkerAnnotationView()
			annotationView.displayPriority = .required

			if let annotation = annotation as? ParkAnnotation {
				annotationView.glyphImage = UIImage(named: annotation.imageName)
				annotationView.markerTintColor = Asset.Colors.white.uiColor
				annotationView.glyphTintColor = annotation.color
			}

			return annotationView
		}

		func mapView(_ mapView: MKMapView, didSelect view: MKAnnotationView) {
			updateAnnotations(from: mapView)
			withAnimation {
				if let selectedAnnotation = view.annotation as? ParkAnnotation {
					self.parent.selectedAnnotation = selectedAnnotation
				}
			}
		}

		func mapView(_ mapView: MKMapView, didDeselect view: MKAnnotationView) {
			// called when switching to a new annotation before didSelect, or tapping on empty area of the map
			updateAnnotations(from: mapView)
			if parent.selectedAnnotation != nil {
				withAnimation {
					parent.selectedAnnotation = nil
				}
			}
		}

		func mapView(_ mapView: MKMapView, regionDidChangeAnimated animated: Bool) {
			DispatchQueue.main.async {
				self.parent.shouldSetRegionToUserLocation = false
			}
		}

		private func updateAnnotations(from mapView: MKMapView) {
			for annotation in mapView.annotations {
				if let annotation = annotation as? ParkAnnotation, let annotationView = mapView.view(for: annotation) as? MKMarkerAnnotationView {
					let isSelected = annotationView.isSelected
					annotationView.markerTintColor = isSelected ? annotation.color : Asset.Colors.white.uiColor
					annotationView.glyphTintColor = isSelected ? Asset.Colors.white.uiColor : annotation.color
				}
			}
		}
	}
}

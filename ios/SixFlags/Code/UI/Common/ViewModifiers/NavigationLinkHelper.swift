//
//  NavigationLinkHelper.swift
//  SixFlags
//
//  Created by Robert Deans on 2/20/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

extension View {
	func segue<T, Destination: View>(
		to segueType: Binding<T?>,
		destination: @escaping (T) -> Destination
	) -> some View {
		modifier(
			NavigationLinkHelper(
				segueType: segueType,
				destination: destination
			)
		)
	}
}

private struct NavigationLinkHelper<T, Destination: View>: ViewModifier {
	@Binding var segueType: T?
	let destination: (T) -> Destination

	func body(content: Content) -> some View {
		content
			.background(
				NavigationLink(
					isActive: .init(
						get: { segueType != nil },
						set: { segueType = $0 ? segueType : nil }
					),
					destination: {
						if let viewModel = segueType {
							destination(viewModel)
						}
					},
					label: {
						EmptyView()
					}
				)
			)
	}
}

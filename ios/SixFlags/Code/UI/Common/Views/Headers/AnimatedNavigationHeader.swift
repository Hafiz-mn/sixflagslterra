//
//  AnimatedNavigationHeader.swift
//  SixFlags
//
//  Created by Robert Deans on 2/17/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import SwiftUI

private enum Layout {
	static let scrollViewOffsetThreshold = CGFloat(-50)
	static let scrollViewCoordinateSpace = "ScrollView"
}

struct AnimatedNavigationHeader<Content: View, Compact: View>: View {
	private let scrollToTopPublisher: AnyPublisher<Void, Never>
	private let headerColor: Color
	private let backgroundColor: Color
	private let showSpinningLoader: Bool
	private let isRefreshing: Bool?
	private let compactHeader: (Bool) -> Compact
	private let content: (ScrollViewProxy, Bool) -> Content
	private let errorView: FullScreenErrorView?

	@State private var offsetY = CGFloat.zero
	@State private var didPull = false

	/// A ZStack containing scrollable content, and a compactHeader View
	/// When scrolled, a Boolean is passed to the compactHeader closure
	/// allowing that View to animate as desired
	/// - Parameters:
	///   - headerColor: background color of the navigation header
	///   - backgroundColor: background color of the content
	///   - showSpinningLoader: whether to show the centered spinning loader when content is loading
	///   - isRefreshing: whether to content is refreshing through pull to refresh, nil if screen doesn't support pull to refresh
	///   - compactHeader: static to bar; usually a NavigationBarView
	///   - content: scrollable content
	init(
		scrollToTopPublisher: AnyPublisher<Void, Never> = Empty().eraseToAnyPublisher(),
		headerColor: Color = Constants.UI.NavigationBar.backgroundColor,
		backgroundColor: Color = Asset.Colors.white.color,
		showSpinningLoader: Bool = false,
		isRefreshing: Bool? = nil,
		@ViewBuilder compactHeader: @escaping (Bool) -> Compact,
		@ViewBuilder content: @escaping (ScrollViewProxy, Bool) -> Content,
		errorView: FullScreenErrorView? = nil
	) {
		self.scrollToTopPublisher = scrollToTopPublisher
		self.headerColor = headerColor
		self.backgroundColor = backgroundColor
		self.showSpinningLoader = showSpinningLoader
		self.isRefreshing = isRefreshing
		self.compactHeader = compactHeader
		self.content = content
		self.errorView = errorView
	}

	var body: some View {
		ZStack(alignment: .top) {
			ScrollViewReader { scrollProxy in
				ScrollView(showsIndicators: false) {
					VStack(spacing: .zero) {
						EmptyView()
							.id(Constants.UI.scrollToTopViewID)

						Spacer()
							.frame(height: Constants.UI.NavigationBar.height)

						content(scrollProxy, didPull)
							.background(backgroundColor)
					}
					.background(
						GeometryReader { geometry in
							Color.clear
								.preference(
									key: FramePreferenceKey.self,
									value: geometry.frame(in: .named(Layout.scrollViewCoordinateSpace))
								)
						}
					)
				}
				.coordinateSpace(name: Layout.scrollViewCoordinateSpace)
				.background(
					/// the top half of the background color needs to be header's background
					///  color to create a collapsible header effect, the y offset of the scrollable
					///  content view determines the height of the header color
					VStack(spacing: .zero) {
						headerColor
							.frame(height: Constants.UI.NavigationBar.height + 1 + (offsetY < 0 ? 0 : offsetY))
						backgroundColor
					}
						.edgesIgnoringSafeArea(.bottom)
				)
				.modifier(RefreshableViewModifier(didPull: $didPull))
				.onPreferenceChange(FramePreferenceKey.self) { frame in
					offsetY = frame.minY
					if #available(iOS 17.0, *) {
					} else {
						didPull = frame.minY > Constants.UI.pullToRefreshThreshold
					}
				}
				.onReceive(scrollToTopPublisher) {
					withAnimation {
						scrollProxy.scrollTo(Constants.UI.scrollToTopViewID)
					}
				}
			}

			VStack {
				compactHeader(offsetY < Layout.scrollViewOffsetThreshold)

				Group {
					if showSpinningLoader {
						SpinningLoaderView()
							.frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
					} else if let errorView {
						errorView
					}
				}
				.offset(y: offsetY)
				.allowsHitTesting(true)
			}

			if let isRefreshing, isRefreshing || didPull {
				ProgressView()
					.progressViewStyle(CircularProgressViewStyle())
					.tint(Asset.Colors.white.color)
					.scaleEffect(1.5)
					.padding(.vertical, Constants.UI.Padding.small)
			}
		}
		.hideNavigationBar()
	}
}

struct AnimatedNavigationHeader_Previews: PreviewProvider {
	static var previews: some View {
		AnimatedNavigationHeader(
			backgroundColor: Asset.Colors.darkBlue.color,
			showSpinningLoader: true,
			compactHeader: { _ in Self.navigationHeaderView },
			content: { _, _ in Self.contentView },
			errorView: FullScreenErrorView(caption: "Error")
		)
	}

	private static var navigationHeaderView: some View {
		NavigationBarView(
			leadingView: { NavigationBarButton(image: Asset.Images.Home.Button.menu.image) {} },
			trailingView: { NavigationBarButton(image: Asset.Images.Home.Button.ticket.image) {} }
		)
	}

	@ViewBuilder
	private static var contentView: some View {
		Spacer()
			.frame(height: Constants.UI.NavigationBar.height)
		ToastHeader(
			leadingView: {
				Asset.Images.Home.sparkles.image
			},
			trailingButton: {
				Button(
					action: {},
					label: { Image(Asset.Images.Common.close.name) }
				)
			},
			textContentView: { Text("This is a toast header") }
		)
		VStack(spacing: .zero) {
			Text("This is a header")
				.textStyle(.header4)
				.frame(maxWidth: .infinity, alignment: .leading)
			Text("This is a bunch of little text")
				.textStyle(.smallBody)
				.frame(maxWidth: .infinity, alignment: .leading)
		}
		.padding(Constants.UI.Padding.default)
		.homeComponentModifier(isStartBlock: true, isEndBlock: true)
	}
}

struct RefreshableViewModifier: ViewModifier {
	@Binding var didPull: Bool
	func body(content: Content) -> some View {
		if #available(iOS 17.0, *) {
			content
				.refreshable {
					didPull = true
					Task {
						try? await Task.sleep(nanoseconds: 2 * 1_000_000_000)
						didPull = false
					}
				}
		} else {
			content
		}
	}
}

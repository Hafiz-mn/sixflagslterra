//
//  HeroViewNavigationHeader.swift
//  SixFlags
//
//  Created by Robert Deans on 3/20/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Combine
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let scrolledOffset = CGFloat(-150)
	static let overlapOffset = -Constants.UI.cornerRadius
	static let cornerColor = Asset.Colors.navyBlue.color
	static let scrollViewCoordinateSpace = "ScrollView"
}

struct HeroViewNavigationHeader<Hero: View, Compact: View, Content: View>: View {
	@Environment(\.safeAreaInsets) private var safeAreaInsets

	private let scrollToTopPublisher: AnyPublisher<Void, Never>
	private let scrollToBottomPublisher: AnyPublisher<Void, Never>
	private let heroView: () -> Hero
	private let heroHeaderHeight: CGFloat
	private let shouldOverlapHero: Bool
	private let backgroundColor: Color
	private let showSpinningLoader: Bool
	private let isRefreshing: Bool?
	private let isSheet: Bool
	private let compactHeader: ((Bool) -> Compact)
	private let content: (ScrollViewProxy, Bool) -> Content
	private let errorView: FullScreenErrorView?

	@State private var offsetY = CGFloat.zero
	@State private var didPull = false
	@Binding var scrollPosition: CGFloat

	init(
		scrollToTopPublisher: AnyPublisher<Void, Never> = Empty().eraseToAnyPublisher(),
		scrollToBottomPublisher: AnyPublisher<Void, Never> = Empty().eraseToAnyPublisher(),
		bindingScrollPosition: Binding<CGFloat> = .constant(0),
		@ViewBuilder heroView: @escaping () -> Hero,
		heroHeaderHeight: CGFloat = Constants.UI.NavigationBar.HeroHeaderHeight.default,
		shouldOverlapHero: Bool = true,
		backgroundColor: Color = Asset.Colors.white.color,
		showSpinningLoader: Bool = false,
		isRefreshing: Bool? = nil,
		isSheet: Bool = false,
		compactHeader: @escaping (Bool) -> Compact,
		@ViewBuilder content: @escaping (ScrollViewProxy, Bool) -> Content,
		errorView: FullScreenErrorView? = nil
	) {
		self.scrollToTopPublisher = scrollToTopPublisher
		self.scrollToBottomPublisher = scrollToBottomPublisher
		self._scrollPosition = bindingScrollPosition
		self.heroView = heroView
		self.heroHeaderHeight = heroHeaderHeight
		self.shouldOverlapHero = shouldOverlapHero
		self.backgroundColor = backgroundColor
		self.showSpinningLoader = showSpinningLoader
		self.isRefreshing = isRefreshing
		self.isSheet = isSheet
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

						GeometryReader {
							if isSheet {
								heroView()
							} else {
								Color.clear.background(heroView())
									.stretchable(in: $0)
							}
						}
						.frame(height: heroHeaderHeight)

						content(scrollProxy, didPull)
							.frame(
								maxWidth: .infinity,
								minHeight: UIScreen.main.bounds.height - heroHeaderHeight - safeAreaInsets.top,
								maxHeight: .infinity,
								alignment: .top
							)
							.background(
								backgroundColor
									.ignoresSafeArea()
							)
							.roundedCorners(top: true, bottom: false)
							.padding(.top, shouldOverlapHero ? Layout.overlapOffset : 1)
							.background(shouldOverlapHero ? .clear : Layout.cornerColor)

						Color.clear
							.id(Constants.UI.scrollToBottomViewID)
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
				.modifier(RefreshableViewModifier(didPull: $didPull))
				.onPreferenceChange(FramePreferenceKey.self) { frame in
					offsetY = frame.minY
					scrollPosition = offsetY
					if #available(iOS 17.0, *) {
					} else {
						didPull = frame.minY > Constants.UI.pullToRefreshThreshold
					}
				}
				.ignoresSafeArea(edges: .top)
				.onReceive(scrollToBottomPublisher) {
					withAnimation {
						scrollProxy.scrollTo(Constants.UI.scrollToBottomViewID)
					}
				}
				.onReceive(scrollToTopPublisher) {
					withAnimation {
						scrollProxy.scrollTo(Constants.UI.scrollToTopViewID)
					}
				}
			}

			Group {
				if showSpinningLoader {
					SpinningLoaderView()
						.frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
				} else if let errorView {
					errorView
				}
			}
			.padding(.top, heroHeaderHeight - Constants.UI.cornerRadius)
			.offset(y: offsetY)
			.ignoresSafeArea(edges: .top)
			.allowsHitTesting(true)

			compactHeader(offsetY < Layout.scrolledOffset)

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

extension View {
	@ViewBuilder
	fileprivate func stretchable(in proxy: GeometryProxy) -> some View {
		let minY = proxy.frame(in: .global).minY
		let useStandard = minY <= 0
		frame(height: proxy.size.height + (useStandard ? 0 : minY))
			.offset(y: useStandard ? 0 : -minY)
	}
}

struct HeroViewNavigationHeader_Previewers: PreviewProvider {
	static var previews: some View {
		let testImageHero = false
		HeroViewNavigationHeader(
			heroView: {
				if testImageHero {
					Asset.Images.Passes.Coupons.Heroes.attractions.image
						.resizable()
						.aspectRatio(contentMode: .fill)
				} else {
					regularHeader
				}
			},
			shouldOverlapHero: testImageHero,
			backgroundColor: Asset.Colors.navyBlue.color,
			compactHeader: { _ in EmptyView() },
			content: { _, _ in
				VStack(spacing: 10) {
					BenefitItemView(
						title: "coupon.name",
						caption: "coupon.validityText",
						minHeight: CGFloat(88),
						onItemTap: {}
					)
					Spacer()
				}
				.padding(Constants.UI.Padding.default)
				.padding(.bottom, Constants.UI.Padding.default)
				.background(Asset.Colors.white.color)
				.homeComponentModifier(isStartBlock: !testImageHero)
				.roundedCorners(top: testImageHero)
			}
		)
	}
	static var regularHeader: some View {
		ZStack(alignment: .bottomTrailing) {
			Asset.Colors.Pastel.green.color
			Asset.Images.Passes.Headers.dining.image
				.offset(CGSize(width: -30, height: -20))
			VStack(alignment: .leading, spacing: .zero) {
				Text(Localizable.Coupons.SpecialOffers.label)
					.textStyle(.bodySemiBold)
				Text("Dining")
					.textStyle(.header4)
			}
			.foregroundColor(Asset.Colors.navyBlue.color)
			.frame(maxWidth: .infinity, alignment: .leading)
			.padding(.horizontal, Constants.UI.Padding.default)
			.padding(.bottom, CGFloat(30))
		}
		.roundedCorners(bottom: true)
	}
}

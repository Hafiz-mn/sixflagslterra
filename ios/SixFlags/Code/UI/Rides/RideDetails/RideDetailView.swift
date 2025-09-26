//
//  RideDetailView.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 5/2/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import Kingfisher
import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let coverImageHeight = CGFloat(440)
	static let coverImageDimOpacity = CGFloat(0.5)
	static let statusTagViewTopPadding = CGFloat(70)
	static let statusTagViewTopPaddingInModal = CGFloat(30)
}

struct RideDetailView: View {
	@EnvironmentObject private var parkHomeRouter: ParkHomeRouter

	@Environment(\.dismiss) private var dismiss
	@Environment(\.safeAreaInsets) private var safeAreaInsets

	private let isModal: Bool
	@StateObject private var viewModel: ViewModel

	@State private var sheet: Sheet?
	@State private var showRefreshPill = true

	init(rideID: RideID, isModal: Bool = false) {
		_viewModel = StateObject(wrappedValue: ViewModel(rideID: rideID))
		self.isModal = isModal
	}

	var body: some View {
		ZStack(alignment: .top) {
			HeroViewNavigationHeader(
				scrollToTopPublisher: parkHomeRouter.userDidReselectTab,
				heroView: heroView,
				heroHeaderHeight: Layout.coverImageHeight,
				showSpinningLoader: viewModel.inProgress,
				isRefreshing: isModal ? nil : viewModel.isRefreshing,
				isSheet: isModal,
				compactHeader: navigationBar,
				content: contentView,
				errorView: errorView()
			)

			pullToRefreshPill
		}
		.sheet(item: $sheet) { $0.destination }
		.animation(.easeInOut, value: showRefreshPill)
		.onReceive(viewModel.$shouldNavigateToWayFinding.filter { $0 }) { _ in
			viewModel.resetNavigationState()
			parkHomeRouter.setTab(to: .map)
		}
		.background(Asset.Colors.navyBlue.color)
	}

	private func heroView() -> some View {
		ZStack(alignment: .top) {
			KFImage(viewModel.coverImageURL)
				.placeholder(shouldExpand: false)
				.resizable()
				.scaledToFillContentShape()
				.accessibilityIdentifier(UiTags.Common().CARD_THUMBNAIL_IMAGE)

			if viewModel.rideStatus != .open && viewModel.rideStatus != .comingSoon {
				Color.black
					.opacity(Layout.coverImageDimOpacity)
			}

			NavigationBarView(
				titleView: {
					if viewModel.rideStatus != .open {
						viewModel.rideStatus.tagView()
					} else {
						Spacer()
					}
				},
				trailingView: {
					if let url = viewModel.shareURL {
						ShareButton() {
							viewModel.trackShareRideIntent()
							sheet = .share(url)
						}
					} else {
						Spacer()
					}
				},
				backgroundColor: .clear
			)
			.padding(.top, isModal ? Constants.UI.Padding.default : safeAreaInsets.top)
		}
	}

	private func navigationBar(scrolled: Bool) -> some View {
		DismissibleNavigationHeaderView(
			isScrolled: scrolled,
			presentationType: isModal ? (viewModel.shareURL != nil ? .sheetWithShare : .sheet) : .segue
		)
	}

	@ViewBuilder
	private func contentView(proxy: ScrollViewProxy, didPull: Bool) -> some View {
		VStack(spacing: .zero) {
			ForEach(viewModel.detailsComponents, id: \.self) { item in
				componentView(for: item)
			}
		}
		.onChange(of: didPull) { didPull in
			guard !isModal else {
				return
			}
			if didPull {
				showRefreshPill = false
			} else {
				viewModel.refresh()
			}
		}
	}

	@ViewBuilder
	private func componentView(for content: RideDetailContent) -> some View {
		if !viewModel.inProgress && viewModel.errorMessage == nil {
			switch RideDetailContent.ContentType(content) {
			case .info(let component):
				RideInfoComponentView(
					component: component,
					rideStatus: viewModel.rideStatus,
					isDirectionsEnabled: viewModel.isDirectionsEnabled,
					getDirectionsAction: {
						if isModal {
							dismiss()
						}
						viewModel.initiateWayFinding(to: $0)
					},
					buyOneShotAction: { url in
						sheet = .flashPass(url)
					},
					getDailyFlashPassAction: { url in
						sheet = .flashPass(url)
					}
				)
			case .statsList(let component):
				RideStatsListComponentView(component: component, rideStatus: viewModel.rideStatus)
			case .text(let component):
				RideTextComponentView(component: component)
			case .statsGrid(let component):
				RideStatsGridComponentView(component: component, rideStatus: viewModel.rideStatus)
			case .accessibilityLinks, .video, .unknown:
				EmptyView()
			}
		}
	}

	private func errorView() -> FullScreenErrorView? {
		if let error = viewModel.errorMessage {
			return FullScreenErrorView(caption: error) {
				viewModel.retry()
			}
		} else {
			return nil
		}
	}

	@ViewBuilder
	private var pullToRefreshPill: some View {
		if !isModal && showRefreshPill {
			PullToRefreshPill()
				.onAppear {
					DispatchQueue.main.asyncAfter(deadline: .now() + Constants.UI.refreshPillDuration) {
						showRefreshPill = false
					}
				}
		}
	}
}

extension RideDetailContent {
	enum ContentType {
		case info(component: InfoComponent)
		case statsList(component: StatsListComponent)
		case text(component: TextComponent)
		case statsGrid(component: StatsGridComponent)
		case video(component: VideoComponent)
		case accessibilityLinks(component: AccessibilityLinksComponent)
		case unknown(component: RideDetailContent?)

		fileprivate init(_ content: RideDetailContent) {
			if let component = content as? InfoComponent {
				self = .info(component: component)
			} else if let component = content as? StatsListComponent {
				self = .statsList(component: component)
			} else if let component = content as? TextComponent {
				self = .text(component: component)
			} else if let component = content as? StatsGridComponent {
				self = .statsGrid(component: component)
			} else if let component = content as? VideoComponent {
				self = .video(component: component)
			} else if let component = content as? AccessibilityLinksComponent {
				self = .accessibilityLinks(component: component)
			} else {
				LogWarning("Unknown RideDetailContent.ContentType: \(content)")
				self = .unknown(component: content)
			}
		}
	}
}

extension RideStatType {
	var icon: ImageAsset {
		switch self {
		case .length:
			return Asset.Images.Rides.statLength
		case .duration:
			return Asset.Images.Rides.statDuration
		case .elevation:
			return Asset.Images.Rides.statElevation
		default:
			return Asset.Images.Rides.statStar
		}
	}

	var accessibilityIdentifier: String {
		switch self {
		case .topSpeed:
			return UiTags.RideDetail().RIDE_SPEED
		case .length:
			return UiTags.RideDetail().RIDE_LENGTH
		case .duration:
			return UiTags.RideDetail().RIDE_DURATION
		case .elevation:
			return UiTags.RideDetail().RIDE_ELEVATION
		case .thrillLevel:
			return UiTags.RideDetail().RIDE_THRILL_LEVEL
		case .minHeight, .specialFeatures, .introduced:
			return UiTags.RideDetail().RIDE_DETAILS_ITEM
		default:
			return ""
		}
	}
}

extension RideDetailView {
	private enum Sheet: Identifiable {
		case flashPass(URL)
		case share(URL)

		@ViewBuilder
		var destination: some View {
			switch self {
			case .flashPass(let url):
				SafariView(url: url)

			case .share(let url):
				ShareView(url: url)
			}
		}

		var id: String {
			switch self {
			case .flashPass(let url), .share(let url):
				return url.absoluteString
			}
		}
	}
}

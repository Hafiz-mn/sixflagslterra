//
//  PomvomMyPicturesView.swift
//  SixFlags
//
//  Created by Krishnarjun Dutta on 5/28/24.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

private enum Layout {
	static let textSpacing = CGFloat(6)
	static let titleSpacing = CGFloat(10)
	static let captionOpacity = CGFloat(0.6)
	static let ticketIconSize = CGSize(width: 33, height: 33)
	static let sparklesIconSize = CGSize(width: 22, height: 22)
	static let contentPadding = EdgeInsets(top: 16, leading: 20, bottom: 16, trailing: 20)
}
struct PomvomMyPicturesView: View {
	// MARK: - 🔄 Variables
	let isStartBlock: Bool
	let isEndBlock: Bool
	let pomVomURL: String
	// MARK: - 📦 Closers
	let myPicturesAction: () -> Void
	// MARK: - 🎨 View Body
	var body: some View {
		VStack(spacing: Constants.UI.Padding.small) {
			myPicturesView
		}
		.foregroundColor(Asset.Colors.white.color)
		.padding(Constants.UI.Padding.default)
		.homeComponentModifier(isStartBlock: isStartBlock, isEndBlock: isEndBlock)
	}
	// MARK: - 🎨 View My Picture
	private var myPicturesView: some View {
		Button(
			action: myPicturesAction,
			label: {
				HStack(alignment: .center, spacing: Constants.UI.Padding.large) {
					cameraImageView
					myPictureTextView
					Spacer()
				}
			}
		)
		.padding(Layout.contentPadding)
		.background(Asset.Colors.navyBlue.color)
		.cornerRadius(Constants.UI.cornerRadius)
		.accessibilityElement(children: .ignore)
		.accessibilityIdentifier(UiTags.Home().MY_PASSES)
	}
}
// MARK: - 🎨 My Picture Component Extension
extension PomvomMyPicturesView {
	// MARK: - 🏗️ Construct UI With Camera Image View
	private var cameraImageView: some View {
		Image(Asset.Images.Common.camera.name)
			.resizable()
			.frame(size: Layout.ticketIconSize)
	}
	// MARK: - 🏗️ Construct UI My Picture TextView View
	private var myPictureTextView: some View {
		VStack(alignment: .leading, spacing: Layout.textSpacing) {
			HStack(alignment: .center, spacing: Layout.titleSpacing) {
				Text(Localizable.MyPictures.Header.title)
					.textStyle(.header5)
			}
			Text(Localizable.AwayFromPark.MyPassesContent.caption)
				.textStyle(.bodySemiBold)
				.opacity(Layout.captionOpacity)
		}
	}
	// MARK: - 🏗️ Construct UI With Next Arraow Button Image View
	private var nextArrowImageView: some View {
		Image(Asset.Images.Common.chevronRight.name)
			.resizable()
			.frame(size: Constants.UI.buttonIconSize)
	}
}
// MARK: - 🔍 Initialisation
extension PomvomMyPicturesView {
	init(
		myPic: ParkHomeContent.MyPicturesComponent,
		viewPassesAction: @escaping () -> Void
	) {
		self.init(
			isStartBlock: myPic.isStartBlock,
			isEndBlock: myPic.isEndBlock,
			pomVomURL: myPic.pomVomUrl,
			myPicturesAction: viewPassesAction
		)
	}
}
// MARK: - 🔍 Preview
struct PomvomMyPicturesView_Previews: PreviewProvider {
	static var previews: some View {
		PomvomMyPicturesView(
			isStartBlock: false,
			isEndBlock: true,
			pomVomURL: "",
			myPicturesAction: {}
		)
	}
}

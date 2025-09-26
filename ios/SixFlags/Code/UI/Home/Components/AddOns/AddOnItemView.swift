//
//  AddOnItemView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/14/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct AddOnItemView: View {
	enum Layout {
		static let spacing = CGFloat(4)
		enum Style {
			case primary
			case custom
		}
	}
	let id: AddOnID
	let title: String
	let header: String
	let headerColor: Color
	let ctaText: String
	let image: Image?
	let language: DeviceLanguageUIModel?
	let viewAddOnAction: (AddOnID) -> Void
	let layout: Layout.Style

	var body: some View {
		Button(
			action: {
				viewAddOnAction(id)
			},
			label: {
				addOnCard
			}
		)
	}

	var addOnCard: some View {
		ZStack {
			if let image {
				image
					.resizable()
					.cornerRadius(Constants.UI.cornerRadius)
			} else {
				Color.gray
					.cornerRadius(Constants.UI.cornerRadius)
			}

			VStack(alignment: .leading, spacing: .zero) {
				Text(header)
					.textStyle(.smallBodySemiBold)
					.foregroundColor(headerColor)
					.padding(.top, Constants.UI.Padding.extraLarge)

				Spacer()

				Text(title)
					.textStyle(.header5)
					.foregroundColor(Asset.Colors.white.color)
					.padding(.bottom, Layout.spacing)

				HStack(spacing: Layout.spacing) {
					Text(ctaText)
						.textStyle(.buttonLarge)
						.foregroundColor(Asset.Colors.white.color)
					Image(Asset.Images.Common.chevronRight.name)
						.resizable()
						.frame(size: Constants.UI.buttonIconSize)
						.foregroundColor(Asset.Colors.white.color)
				}
				.padding(.bottom, Constants.UI.Padding.large)
			}
			.frame(maxWidth: .infinity, alignment: .leading)
			.padding(.horizontal, Constants.UI.Padding.default)
		}
		.accessibilityElement(children: .ignore)
		.accessibilityIdentifier(UiTags.Home().ADD_ON_ITEM)
	}
}

extension AddOnItemView {
	init(addOnModelAction addOn: CarouselItem.ModelAction<AddOnUiModel>) {
		self.init(
			id: addOn.model.url,
			title: addOn.model.title,
			header: addOn.model.header,
			headerColor: addOn.model.headerColor,
			ctaText: addOn.model.ctaText,
			image: addOn.model.image,
			language: addOn.model.deviceLanguage,
			viewAddOnAction: addOn.detailsAction,
			layout: addOn.model.layout
		)
	}
}

struct AddOnItemView_Previews: PreviewProvider {
	static let previewTypes: [AddOnTypeUiModel] = [.speedyPass, .flashPass, .parkingPass, .diningPass]

	static var previews: some View {
		ScrollView(.horizontal) {
			HStack(spacing: Constants.UI.Padding.small) {
				ForEach(previewTypes, id: \.self) {
					AddOnItemView(
						addOnModelAction: CarouselItem.ModelAction(
							model: AddOnUiModel(type: $0, url: "", hasSpeedyMouseAccess: true, deviceLanguage: DeviceLanguageUIModel.english),
							detailsAction: { _ in }
						)
					)
					.frame(size: CGSize(width: 350, height: 200))
				}
			}
			.padding(.horizontal, Constants.UI.Padding.default)
		}
	}
}

extension AddOnUiModel {
	var title: String {
		switch self.type {
		case .flashPass:
			return Localizable.AddOn.FlashPass.title
		case .parkingPass:
			return Localizable.AddOn.ParkingPass.title
		case .diningPass:
			return Localizable.AddOn.DiningPass.title
		case .speedyPass:
			return Localizable.AddOn.SpeedyPass.title
		case .pomVomPass:
			return Localizable.MyPictures.AddOn.subtitle
		case .allParksPass:
			return Localizable.AddOn.AllParks.content
		default:
			return ""
		}
	}

	var image: Image? {
		switch self.type {
		case .flashPass:
			return Asset.Images.AddOns.flashPass.image
		case .parkingPass:
			return Asset.Images.AddOns.parkingPass.image
		case .diningPass:
			if self.deviceLanguage == .french {
				return Asset.Images.AddOns.diningPassFR.image
			} else {
				return Asset.Images.AddOns.diningPass.image
			}
		case .speedyPass:
			return self.hasSpeedyMouseAccess ? Asset.Images.AddOns.speedyPass.image : Asset.Images.AddOns.speedyPassPlain.image
		case .pomVomPass:
			return Asset.Images.AddOns.picturePass.image
		case .allParksPass:
			return Asset.Images.AddOns.allParksPass.image
		default:
			return nil
		}
	}

	var header: String {
		switch self.type {
		case .flashPass:
			return Localizable.AddOn.FlashPass.header
		case .parkingPass:
			return Localizable.AddOn.ParkingPass.header
		case .diningPass:
			return Localizable.AddOn.DiningPass.header
		case .speedyPass:
			return Localizable.AddOn.SpeedyPass.content
		case .pomVomPass:
			return Localizable.MyPictures.AddOn.title
		case .allParksPass:
			return Localizable.AddOn.AllParks.title
		default:
			return ""
		}
	}

	var headerColor: Color {
		switch self.type {
		case .flashPass:
			return Asset.Colors.yellow.color
		case .parkingPass:
			return Asset.Colors.lightBlue.color
		case .diningPass:
			return Asset.Colors.yellow.color
		case .speedyPass:
			return Asset.Colors.yellow.color
		case .pomVomPass:
			return Asset.Colors.white.color
		case .allParksPass:
			return Asset.Colors.secondaryBlue.color
		default:
			return Asset.Colors.white.color
		}
	}

	var ctaText: String {
		switch self.type {
		case .flashPass:
			return Localizable.AddOn.FlashPass.cta
		case .parkingPass:
			return Localizable.AddOn.ParkingPass.cta
		case .diningPass:
			return Localizable.AddOn.DiningPass.cta
		case .speedyPass:
			return Localizable.AddOn.SpeedyPass.cta
		case .pomVomPass:
			return Localizable.MyPictures.AddOn.cta
		case .allParksPass:
			return Localizable.AddOn.FlashPass.cta
		default:
			return ""
		}
	}
	var layout: AddOnItemView.Layout.Style {
		switch self.type {
		case .speedyPass:
			return .custom
		default:
			return .primary
		}
	}
}

struct IdentifiableAddOn: Identifiable {
	let id: String

	init(_ addOn: String) {
		self.id = addOn
	}
}

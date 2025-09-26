//
//  IOSDynamicLinkGenerator.swift
//  SixFlags
//
//  Created by Oscar Esquivel on 5/19/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import FirebaseDynamicLinks
import SixFlagsKMM

public final class IOSDynamicLinkGenerator: DynamicLinkGenerator {
	public static let shared = IOSDynamicLinkGenerator()
	private let deepLinksFallback = URL(string: "https://sixflags.com")

	private init () {}

	public func generateShortLink(
		deepLink: String,
		linkMetaData: SocialMetaData,
		onGenerateSuccess: @escaping (String) -> Void,
		onGenerateFailure: @escaping () -> Void
	) {
		guard let deepLinkURL = URL(string: deepLink),
			  let link = DynamicLinkComponents(link: deepLinkURL, domainURIPrefix: DeepLinkUtils.shared.getDynamicLinkDomain()) else {
			return onGenerateFailure()
		}
		link.iOSParameters = DynamicLinkIOSParameters(bundleID: PackageUtils.shared.getIosBundleId())
		link.iOSParameters?.appStoreID = PackageUtils.shared.getIosAppStoreId()
		link.androidParameters = DynamicLinkAndroidParameters(packageName: PackageUtils.shared.getAndroidPackageName())
		link.socialMetaTagParameters = prepareMetaTagParameters(withData: linkMetaData)
		link.otherPlatformParameters = DynamicLinkOtherPlatformParameters()
		link.otherPlatformParameters?.fallbackUrl = deepLinksFallback
		link.shorten { url, _, _ in
			guard let url else {
				return onGenerateFailure()
			}
			onGenerateSuccess(url.absoluteString)
		}
	}

	private func prepareMetaTagParameters(withData linkMetaData: SocialMetaData) -> DynamicLinkSocialMetaTagParameters {
		let parameters = DynamicLinkSocialMetaTagParameters()
		parameters.title = linkMetaData.title
		parameters.descriptionText = linkMetaData.description_
		parameters.imageURL = URL(string: linkMetaData.thumbnailUrl)
		return parameters
	}
}

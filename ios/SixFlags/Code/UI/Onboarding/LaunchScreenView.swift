//
//  LaunchScreenView.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/9/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct LaunchScreenView: View {
	@StateObject private var viewModel = ViewModel()
	private let launchScreen = StoryboardScene.LaunchScreen.initialScene.instantiate()
	@State private var updateAlert: AlertView?

	var body: some View {
		ZStack {
			WrappedView {
				launchScreen.view
			}
			.ignoresSafeArea(.all)

			if let error = viewModel.error {
				ErrorView(errorMessage: error) {
					viewModel.retry()
				}
				.frame(maxHeight: .infinity, alignment: .bottom)
				.padding(Constants.UI.Padding.default)
			}

			updateAlert
		}
		.onReceive(viewModel.$attemptForcedAppUpdate) { attempForcedAppUpdate in
			if attempForcedAppUpdate {
				updateAlert = AlertView(
					title: Localizable.General.UpdateRequired.title,
					message: Localizable.General.UpdateRequired.message,
					primaryCTATitle: Localizable.Action.update,
					primaryCTAAction: viewModel.onUpdateCTAtap
				)
			}
		}
	}
}

struct LaunchScreenView_Previews: PreviewProvider {
	static var previews: some View {
		LaunchScreenView()
	}
}

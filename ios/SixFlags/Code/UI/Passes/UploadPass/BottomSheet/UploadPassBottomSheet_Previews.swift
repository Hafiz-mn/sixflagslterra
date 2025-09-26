//
//  UploadPassBottomSheet_Previews.swift
//  SixFlags
//
//  Created by Ada Jiang on 3/1/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SixFlagsKMM
import SwiftUI

struct UploadPassBottomSheet_Previews: PreviewProvider {
	static var previews: some View {
		Group {
			BottomSheet {
				UploadPassNameInputView(
					inProgress: false,
					confirmPassAction: { _ in },
					lookUpPassAction: {}
				)
			}
			BottomSheet {
				UploadPassSuccessView(
					ticketName: "2023 Gold Pass",
					addPassAction: {},
					continueToParkAction: {},
					contactAction: {}
				)
			}
			BottomSheet {
				UploadPassErrorView(
					errorText: "We are unable to locate your Pass record. Please check your name and Pass number.",
					purchasePassAction: {},
					tryAgainAction: {},
					contactAction: {}
				)
			}
		}
		.background(Color.black.edgesIgnoringSafeArea(.all))
	}
}

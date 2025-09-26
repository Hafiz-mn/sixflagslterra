//
//  Separator.swift
//  SixFlags
//
//  Created by Ada Jiang on 2/15/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

import SwiftUI

struct Separator: View {
	var body: some View {
		Asset.Colors.separator.color
			.frame(height: Constants.UI.Separator.height)
			.frame(maxWidth: .infinity)
	}
}

struct Separator_Previews: PreviewProvider {
	static var previews: some View {
		Separator()
	}
}

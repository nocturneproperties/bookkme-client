//
//  IconLabel.swift
//  iosApp
//
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct IconLabel<Title: View>: View {

	let icon: (any ImageDesc)?
	var iconColor: Color? = AppColors.secondary
	@ViewBuilder let title: () -> Title

	var body: some View {
		Label {
			title()
		} icon: {
			if let icon {
				if let iconColor {
					Image(desc: icon)
						.font(.subheadline)
						.foregroundStyle(iconColor)
				} else {
					Image(desc: icon)
						.font(.subheadline)
				}
			}
		}
	}
}

extension IconLabel where Title == Text {

	init(_ text: any StringDesc, icon: (any ImageDesc)?, iconColor: Color? = AppColors.secondary) {
		self.icon = icon
		self.iconColor = iconColor
		self.title = { Text(text.localized()) }
	}
}

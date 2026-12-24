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
	var iconOffset: CGFloat = 0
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
						.offset(x: iconOffset)
				} else {
					Image(desc: icon)
						.font(.subheadline)
						.offset(x: iconOffset)
				}
			}
		}
	}
}

extension IconLabel where Title == Text {

	init(
		_ text: any StringDesc,
		icon: (any ImageDesc)?,
		iconColor: Color? = AppColors.secondary,
		iconOffset: CGFloat = 0
	) {
		self.icon = icon
		self.iconColor = iconColor
		self.iconOffset = iconOffset
		self.title = { Text(text.localized()) }
	}
}

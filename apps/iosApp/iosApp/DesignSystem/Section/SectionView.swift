//
//  SectionView.swift
//  iosApp
//
//  Created by BookkMe on 27.05.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct SectionView: View {
	
	var action: Action
	var subtitle: (any StringDesc)? = nil
	
	var body: some View {
		HStack {
			VStack(alignment: .leading, spacing: 2) {
				Text(action.title.localized())
				if let subtitle {
					Text(subtitle.localized())
						.font(.subheadline)
						.foregroundStyle(AppColors.secondary)
				}
			}
			Spacer()
			Image(systemName: "chevron.right")
				.font(.subheadline)
				.bold()
				.foregroundStyle(.tertiary)
		}
		.contentShape(Rectangle())
		.onTapGesture {
			action.onClick()
		}
	}
}

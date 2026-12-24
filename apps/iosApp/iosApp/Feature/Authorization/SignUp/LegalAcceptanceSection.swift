//
//  LegalAcceptanceSection.swift
//  iosApp
//
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct LegalAcceptanceSection: View {
	let state: any LegalAcceptanceState

	var body: some View {
		SectionStateCheckBox(
			state.legalAcceptance,
			label: Text(acceptanceLabel()),
			textColor: AppColors.secondary,
			textSize: 10
		)
			.environment(\.openURL, OpenURLAction { url in
				guard let documents = state.legalDocuments,
					  let document = documents.links
					.first(where: { URL(string: $0.linkUrl) == url }) else {
					return .discarded
				}
				document.onLinkClick?()
				return .handled
			})

		if state.reloadLegalDocuments.isVisible {
			TextButton(state.reloadLegalDocuments)
		}
	}

	private func acceptanceLabel() -> AttributedString {
		var label = AttributedString(state.legalAcceptance.text.localized())
		guard let documents = state.legalDocuments else {
			return label
		}
		for document in documents.links {
			if let range = label.range(of: document.linkText.localized()) {
				label[range].link = URL(string: document.linkUrl)
				label[range].foregroundColor = AppColors.actionText
				label[range].underlineStyle = .single
			}
		}
		return label
	}
}

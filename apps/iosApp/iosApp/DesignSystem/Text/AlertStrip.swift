//
//  AlertStrip.swift
//  iosApp
//
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

enum AlertStripTone {
	case error
	case warning

	var content: Color {
		switch self {
		case .error: AppColors.error
		case .warning: AppColors.warning
		}
	}

	var tint: Color {
		content.opacity(0.12)
	}

	var line: Color {
		content.opacity(0.2)
	}
}

struct AlertStrip: View {

	var text: any StringDesc
	var action: (any ButtonState)?
	var icon: (any ImageDesc)?
	var tone: AlertStripTone = .error

	var body: some View {
		HStack(alignment: .center, spacing: 8) {
			if let icon {
				Image(desc: icon)
					.font(.footnote)
					.fontWeight(.medium)
					.foregroundStyle(tone.content)
					.frame(width: 16, height: 16)
					.accessibilityHidden(true)
			}
			Text(text.localized())
				.font(.footnote)
				.fontWeight(.medium)
				.foregroundStyle(tone.content)
				.lineLimit(1)
				.truncationMode(.tail)
				.frame(maxWidth: .infinity, alignment: .leading)
			actionView
		}
		.padding(.leading, 16)
		.padding(.trailing, 8)
		.frame(minHeight: 44)
		.frame(maxWidth: .infinity)
		.background(tone.tint)
		.background(AppColors.background)
		.overlay(alignment: .top) {
			Rectangle()
				.fill(tone.line)
				.frame(height: 1)
		}
	}

	@ViewBuilder
	private var actionView: some View {
		if let action {
			ActionView(action: action, color: tone.content)
		}
	}
}

private struct ActionView: View {

	var action: any ButtonState
	var color: Color

	var body: some View {
		if action.isLoading {
			ProgressView()
				.controlSize(.small)
				.tint(color)
				.padding(.horizontal, 14)
		} else {
			Button {
				action.onClick?()
			} label: {
				Text(action.text.localized())
					.font(.footnote)
					.fontWeight(.bold)
					.foregroundStyle(color)
					.padding(.horizontal, 8)
					.frame(minHeight: 44)
			}
			.disabled(!action.isEnabled)
		}
	}
}

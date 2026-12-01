import SwiftUI
import shared

struct FilterChipRow<Content: View>: View {
	@ViewBuilder let content: () -> Content

	var body: some View {
		ScrollView(.horizontal, showsIndicators: false) {
			HStack(spacing: 8) {
				content()
			}
		}
		.scrollClipDisabled()
	}
}

struct FilterChip: View {
	@Bindable var state: IOSFilterChipState

	init(_ state: any FilterChipState) {
		self._state = Bindable(wrappedValue: state.impl())
	}

	var body: some View {
		if state.isVisible {
			HStack(spacing: 4) {
				Text(state.text.localized())
					.font(.subheadline.weight(state.isApplied ? .semibold : .regular))
					.lineLimit(1)
				trailingIcon
			}
			.foregroundStyle(state.isApplied ? AppColors.actionText : AppColors.primary)
			.padding(.leading, 12)
			.padding(.trailing, 8)
			.padding(.vertical, 7)
			.background(
				Capsule().fill(state.isApplied ? AppColors.actionText.opacity(0.15) : AppColors.elevated)
			)
			.overlay(
				Capsule().strokeBorder(state.isApplied ? Color.clear : AppColors.divider, lineWidth: 1)
			)
			.contentShape(Capsule())
			.onTapGesture { state.onClick?() }
		}
	}

	@ViewBuilder
	private var trailingIcon: some View {
		if state.isApplied, let onClear = state.onClear {
			Button(action: onClear) {
				Image(systemName: "xmark")
					.font(.caption.weight(.semibold))
			}
			.buttonStyle(.plain)
			.accessibilityLabel(DesignSystem.strings().action_clear_filter.desc().localized())
		} else {
			Image(systemName: "chevron.down")
				.font(.caption.weight(.semibold))
				.foregroundStyle(AppColors.secondary)
		}
	}
}

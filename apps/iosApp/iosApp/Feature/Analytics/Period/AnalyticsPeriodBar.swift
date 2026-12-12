import shared
import SwiftUI

struct AnalyticsPeriodBar: View {

	let state: IOSAnalyticsPeriodState

	init(state: any AnalyticsPeriodState) {
		self.state = IOSAnalyticsPeriodState.cast(state)
	}

	var body: some View {
		VStack(spacing: 0) {
			LoadingPill(loading: state.loading)
			HStack(spacing: 0) {
				StepButton(state: state.previous.impl())
				PeriodMenu(state: state)
				StepButton(state: state.next.impl())
			}
			.padding(.horizontal, 4)
			.floatingCapsule()
			.animation(.smooth, value: periodText)
		}
		.dateRangePicker(state.customRange)
	}

	private var periodText: String {
		"\(state.title.localized()) \(state.kind.localized())"
	}
}

private struct LoadingPill: View {

	let loading: (any StringDesc)?
	@State private var isShown = false

	var body: some View {
		ZStack {
			if isShown, let loading {
				HStack(spacing: 8) {
					ProgressView()
						.controlSize(.small)
						.tint(AppColors.actionText)
					Text(loading.localized())
						.font(.caption)
						.foregroundStyle(AppColors.secondary)
				}
				.padding(.horizontal, 14)
				.padding(.vertical, 8)
				.floatingCapsule()
				.padding(.bottom, 8)
				.transition(.move(edge: .bottom).combined(with: .opacity))
			}
		}
		.animation(.easeInOut(duration: 0.25), value: isShown && loading != nil)
		.task(id: loading != nil) {
			await showAfterDelay(loading != nil)
		}
	}

	private func showAfterDelay(_ isLoading: Bool) async {
		if isLoading {
			do {
				try await Task.sleep(for: .milliseconds(AnalyticsPeriodStateKt.ANALYTICS_LOADING_DELAY_MILLIS))
			} catch {
				return
			}
		}
		isShown = isLoading
	}
}

private struct PeriodMenu: View {

	let state: IOSAnalyticsPeriodState

	var body: some View {
		Menu {
			ForEach(options.indices, id: \.self) { index in
				PeriodOption(option: options[index])
			}
		} label: {
			VStack(spacing: 1) {
				Text(state.title.localized())
					.font(.subheadline.weight(.semibold))
					.foregroundStyle(AppColors.primary)
					.lineLimit(1)
					.fixedSize()
				Text(state.kind.localized())
					.font(.caption)
					.foregroundStyle(AppColors.secondary)
					.lineLimit(1)
					.fixedSize()
			}
			.transaction { $0.animation = nil }
			.frame(minWidth: 140, minHeight: 44)
			.padding(.horizontal, 8)
			.contentShape(Capsule())
		}
		.accessibilityLabel(state.label.localized())
		.accessibilityValue("\(state.title.localized()), \(state.kind.localized())")
	}

	private var options: [IOSRadioButtonState] {
		[state.week, state.month, state.custom].map { IOSRadioButtonState.cast($0) }
	}
}

private struct PeriodOption: View {

	let option: IOSRadioButtonState

	var body: some View {
		Button {
			option.onClick?()
		} label: {
			if option.isSelected {
				Label(option.text.localized(), systemImage: "checkmark")
			} else {
				Text(option.text.localized())
			}
		}
		.disabled(!option.isEnabled)
	}
}

private struct StepButton: View {

	let state: IOSButtonState

	var body: some View {
		Button {
			state.onClick?()
		} label: {
			if let icon = state.icon {
				Image(desc: icon)
					.font(.body.weight(.semibold))
					.frame(width: 44, height: 44)
			}
		}
		.disabled(!state.isEnabled)
		.accessibilityLabel(state.text.localized())
	}
}

private extension View {

	@ViewBuilder
	func floatingCapsule() -> some View {
		if #available(iOS 26.0, *) {
			glassEffect(.regular, in: .capsule)
		} else {
			background(AppColors.elevated, in: Capsule())
				.shadow(color: .black.opacity(0.15), radius: 8, y: 4)
		}
	}
}

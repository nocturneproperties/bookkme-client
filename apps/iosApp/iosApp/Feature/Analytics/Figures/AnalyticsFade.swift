import SwiftUI

struct AnalyticsFadingSlot<Value, Content: View>: View {
	let value: Value?
	@ViewBuilder let content: (Value) -> Content
	@State private var latest = AnalyticsLatest<Value>()

	var body: some View {
		if let shown = latest.keep(value) {
			content(shown).analyticsFade(isShown: value != nil)
		}
	}
}

struct AnalyticsFadingSlots<Item, Content: View>: View {
	let items: [Item]
	@ViewBuilder let content: (Item) -> Content
	@State private var peak = AnalyticsPeak()

	var body: some View {
		ForEach(0..<peak.keep(items.count), id: \.self) { index in
			AnalyticsFadingSlot(
				value: items.indices.contains(index) ? items[index] : nil,
				content: content
			)
		}
	}
}

extension View {

	func analyticsFade(isShown: Bool) -> some View {
		modifier(AnalyticsFade(isShown: isShown))
	}
}

private struct AnalyticsFade: ViewModifier {
	let isShown: Bool

	func body(content: Content) -> some View {
		content
			.opacity(isShown ? 1 : 0)
			.allowsHitTesting(isShown)
			.accessibilityHidden(!isShown)
			.animation(.smooth, value: isShown)
	}
}

@MainActor
private final class AnalyticsLatest<Value> {
	private var value: Value?

	func keep(_ newValue: Value?) -> Value? {
		if let newValue { value = newValue }
		return value
	}
}

@MainActor
private final class AnalyticsPeak {
	private var count = 0

	func keep(_ newCount: Int) -> Int {
		count = max(count, newCount)
		return count
	}
}

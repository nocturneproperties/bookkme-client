import shared
import SwiftUI

struct AnalyticsAnimated<Value: Equatable, Content: View>: View {
	let value: Value
	@ViewBuilder let content: (Value) -> Content

	var body: some View {
		content(value)
			.contentTransition(.identity)
			.animation(.smooth, value: value)
	}
}

struct AnalyticsSegmentedBar: View {
	let segments: [UIAnalyticsSegment]
	let summary: any StringDesc
	var height: CGFloat = 14

	var body: some View {
		AnalyticsAnimated(value: segments) { segments in
			SegmentsLayout(spacing: 2) {
				ForEach(segments, id: \.id) { segment in
					Rectangle()
						.fill(segment.color.color)
						.layoutValue(key: SegmentWeight.self, value: CGFloat(max(segment.weight, 0)))
						.transition(.opacity)
				}
			}
		}
		.frame(maxWidth: .infinity)
		.frame(height: height)
		.clipShape(.rect(cornerRadius: 4))
		.accessibilityElement()
		.accessibilityLabel(summary.localized())
	}
}

private struct SegmentWeight: LayoutValueKey {
	static let defaultValue: CGFloat = 0
}

private struct SegmentsLayout: Layout {
	let spacing: CGFloat

	func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
		CGSize(width: proposal.width ?? 0, height: proposal.height ?? 0)
	}

	func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
		let weights = subviews.map { $0[SegmentWeight.self] }
		let total = weights.reduce(0, +)
		guard total > 0 else {
			subviews.forEach { $0.place(at: bounds.origin, proposal: .zero) }
			return
		}
		var before: CGFloat = 0
		for (subview, weight) in zip(subviews, weights) {
			let start = bounds.minX + bounds.width * before / total
			let leading = before > 0 ? spacing / 2 : 0
			let trailing = total - before - weight > 0 ? spacing / 2 : 0
			let width = max(bounds.width * weight / total - leading - trailing, 0)
			subview.place(
				at: CGPoint(x: start + leading, y: bounds.minY),
				proposal: ProposedViewSize(width: width, height: bounds.height)
			)
			before += weight
		}
	}
}

private struct MarkerLabelLayout: Layout {
	let fraction: CGFloat

	func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
		let height = subviews.first?.sizeThatFits(.unspecified).height ?? 0
		return CGSize(width: proposal.width ?? 0, height: proposal.height ?? height)
	}

	func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
		guard let label = subviews.first else { return }
		let size = label.sizeThatFits(.unspecified)
		let width = min(size.width, bounds.width)
		let centered = bounds.width * fraction - width / 2
		let x = min(max(centered, 0), bounds.width - width)
		label.place(
			at: CGPoint(x: bounds.minX + x, y: bounds.midY),
			anchor: .leading,
			proposal: ProposedViewSize(width: width, height: size.height)
		)
	}
}

struct AnalyticsRevenueBar: View {
	let revenue: UIAnalyticsRevenue
	@State private var shownMarker: UIAnalyticsMarker?

	var body: some View {
		let marker = revenue.marker ?? shownMarker
		let markerFraction = CGFloat(marker?.fraction ?? 0)
		let markerOpacity: Double = revenue.marker == nil ? 0 : 1
		VStack(alignment: .leading, spacing: 2) {
			GeometryReader { proxy in
				let width = proxy.size.width
				let earned = width * CGFloat(revenue.earnedFraction)
				let ahead = width * CGFloat(revenue.aheadFraction)
				ZStack(alignment: .leading) {
					RoundedRectangle(cornerRadius: 5)
						.fill(Color(.systemGroupedBackground))
						.frame(height: 18)
					HStack(spacing: 0) {
						Rectangle()
							.fill(AppColors.actionText)
							.frame(width: earned)
						AnalyticsStripes(color: AppColors.actionText)
							.frame(width: ahead)
					}
					.frame(height: 18)
					.clipShape(.rect(cornerRadius: 5))
					Rectangle()
						.fill(AppColors.primary)
						.frame(width: 2, height: 34)
						.offset(x: width * markerFraction - 1)
						.opacity(markerOpacity)
				}
				.frame(height: 34)
			}
			.frame(height: 34)
			MarkerLabelLayout(fraction: markerFraction) {
				Text(marker?.label.localized() ?? " ")
					.font(.caption)
					.foregroundStyle(AppColors.primary)
					.lineLimit(1)
			}
			.frame(height: 16)
			.opacity(markerOpacity)
		}
		.onChange(of: revenue.marker, initial: true) {
			if let marker = revenue.marker { shownMarker = marker }
		}
		.accessibilityElement()
		.accessibilityLabel(revenue.summary.localized())
	}
}

struct AnalyticsStripes: View {
	let color: Color

	var body: some View {
		Canvas { context, size in
			context.fill(Path(CGRect(origin: .zero, size: size)), with: .color(color.opacity(0.25)))
			var x = -size.height
			while x < size.width {
				var path = Path()
				path.move(to: CGPoint(x: x, y: size.height))
				path.addLine(to: CGPoint(x: x + size.height, y: 0))
				context.stroke(path, with: .color(color.opacity(0.45)), lineWidth: 3)
				x += 8
			}
		}
	}
}

struct AnalyticsShareRing: View {
	let fraction: Float
	let text: any StringDesc
	let summary: any StringDesc

	var body: some View {
		AnalyticsAnimated(value: RingValue(fraction: fraction, text: text.localized())) { ring in
			ZStack {
				Circle()
					.stroke(Color(.systemGroupedBackground), lineWidth: 10)
				Circle()
					.trim(from: 0, to: CGFloat(ring.fraction))
					.stroke(AppColors.actionText, style: StrokeStyle(lineWidth: 10, lineCap: .round))
					.rotationEffect(.degrees(-90))
				Text(ring.text)
					.font(.title3.bold())
					.contentTransition(.numericText())
			}
		}
		.frame(width: 92, height: 92)
		.accessibilityElement()
		.accessibilityLabel(summary.localized())
	}
}

private struct RingValue: Equatable {
	let fraction: Float
	let text: String
}

struct AnalyticsProgressLine: View {
	let fraction: Float
	var height: CGFloat = 6

	var body: some View {
		AnalyticsAnimated(value: fraction) { fraction in
			GeometryReader { proxy in
				ZStack(alignment: .leading) {
					Capsule().fill(Color(.systemGroupedBackground))
					Capsule()
						.fill(AppColors.actionText)
						.frame(width: proxy.size.width * CGFloat(min(max(fraction, 0), 1)))
				}
			}
		}
		.frame(height: height)
	}
}

struct AnalyticsSwatch: View {
	let color: Color
	let isStriped: Bool

	var body: some View {
		RoundedRectangle(cornerRadius: 3)
			.fill(isStriped ? color.opacity(0.45) : color)
			.frame(width: 10, height: 10)
	}
}

struct AnalyticsWeekdayBars: View {
	let weekdays: [UIAnalyticsWeekday]

	var body: some View {
		HStack(alignment: .bottom, spacing: 6) {
			ForEach(weekdays, id: \.id) { day in
				VStack(spacing: 4) {
					Text(day.count)
						.font(.caption2)
					RoundedRectangle(cornerRadius: 4)
						.fill(AppColors.actionText)
						.frame(width: 20, height: max(56 * CGFloat(day.fraction), 2))
					Text(day.label)
						.font(.caption2)
						.foregroundStyle(AppColors.secondary)
				}
				.frame(maxWidth: .infinity)
			}
		}
		.frame(height: 96, alignment: .bottom)
	}
}

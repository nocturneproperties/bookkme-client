import shared
import SwiftUI

struct WeekPager<Item: AnyObject, Content: View>: View {

	let weeks: WeekPages<Item>
	let onPreviousWeek: () -> Void
	let onNextWeek: () -> Void
	@ViewBuilder let week: ([Item]) -> Content

	@State private var slide = WeekSlide()
	@State private var width: CGFloat = 0
	@State private var isSettling = false

	var body: some View {
		ZStack {
			if width > 0, let previous = weeks.previous {
				SlidingWeek(slide: slide, shift: -width, content: week(items(previous)))
			}
			SlidingWeek(slide: slide, shift: 0, content: week(items(weeks.current)))
			if width > 0, let next = weeks.next {
				SlidingWeek(slide: slide, shift: width, content: week(items(next)))
			}
		}
		.frame(maxWidth: .infinity)
		.onGeometryChange(for: CGFloat.self) { $0.size.width } action: { width = $0 }
		.clipped()
		.contentShape(Rectangle())
		.gesture(
			HorizontalPanGesture(
				onChanged: { drag(to: $0) },
				onEnded: { settle(velocity: $0) }
			)
		)
	}

	private var swipe: WeekSwipe {
		WeekSwipe(hasPreviousWeek: weeks.previous != nil, hasNextWeek: weeks.next != nil)
	}

	private func items(_ week: [Any]) -> [Item] {
		week.compactMap { $0 as? Item }
	}

	private func drag(to translation: CGFloat) {
		guard !isSettling else { return }
		slide.offset = CGFloat(swipe.offset(translation: Float(translation), width: Float(width)))
	}

	private func settle(velocity: CGFloat) {
		guard !isSettling else { return }
		let offset = slide.offset
		let target = CGFloat(
			swipe.settledOffset(
				offset: Float(offset),
				velocity: Float(velocity),
				width: Float(width)
			)
		)
		let millis = swipe.settleMillis(offset: Float(offset), target: Float(target), velocity: Float(velocity))
		isSettling = true
		withAnimation(
			.timingCurve(0.2, 0.8, 0.2, 1, duration: Double(millis) / 1000),
			completionCriteria: .removed
		) {
			slide.offset = target
		} completion: {
			finishSettling(at: target)
		}
	}

	private func finishSettling(at target: CGFloat) {
		var transaction = Transaction()
		transaction.disablesAnimations = true
		withTransaction(transaction) {
			if target < 0 {
				onNextWeek()
			} else if target > 0 {
				onPreviousWeek()
			}
			slide.offset = 0
		}
		isSettling = false
	}
}

@Observable
@MainActor
private final class WeekSlide {
	var offset: CGFloat = 0
}

private struct SlidingWeek<Content: View>: View {

	let slide: WeekSlide
	let shift: CGFloat
	let content: Content

	var body: some View {
		content.offset(x: slide.offset + shift)
	}
}

private struct HorizontalPanGesture: UIGestureRecognizerRepresentable {

	let onChanged: (CGFloat) -> Void
	let onEnded: (CGFloat) -> Void

	func makeCoordinator(converter: CoordinateSpaceConverter) -> Coordinator {
		Coordinator()
	}

	func makeUIGestureRecognizer(context: Context) -> UIPanGestureRecognizer {
		let recognizer = UIPanGestureRecognizer()
		recognizer.delegate = context.coordinator
		return recognizer
	}

	func handleUIGestureRecognizerAction(_ recognizer: UIPanGestureRecognizer, context: Context) {
		switch recognizer.state {
		case .changed:
			onChanged(recognizer.translation(in: recognizer.view).x)
		case .ended, .cancelled, .failed:
			onEnded(recognizer.velocity(in: recognizer.view).x)
		default:
			break
		}
	}

	final class Coordinator: NSObject, UIGestureRecognizerDelegate {

		func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
			guard let pan = gestureRecognizer as? UIPanGestureRecognizer else { return false }
			let velocity = pan.velocity(in: pan.view)
			return abs(velocity.x) > abs(velocity.y)
		}
	}
}

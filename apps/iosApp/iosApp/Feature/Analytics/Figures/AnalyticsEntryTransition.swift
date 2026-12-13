import SwiftUI
import UIKit

extension View {

	func onEntryTransitionEnd(_ action: @escaping () -> Void) -> some View {
		background(EntryTransitionProbe(onEnd: action).frame(width: 0, height: 0))
	}
}

private struct EntryTransitionProbe: UIViewControllerRepresentable {
	let onEnd: () -> Void

	func makeUIViewController(context: Context) -> EntryTransitionProbeController {
		EntryTransitionProbeController(onEnd: onEnd)
	}

	func updateUIViewController(_ controller: EntryTransitionProbeController, context: Context) {
		controller.onEnd = onEnd
	}
}

private final class EntryTransitionProbeController: UIViewController {
	var onEnd: () -> Void

	init(onEnd: @escaping () -> Void) {
		self.onEnd = onEnd
		super.init(nibName: nil, bundle: nil)
	}

	required init?(coder: NSCoder) {
		nil
	}

	override func viewWillAppear(_ animated: Bool) {
		super.viewWillAppear(animated)
		transitionCoordinator?.animate(alongsideTransition: nil) { [weak self] context in
			if !context.isCancelled { self?.onEnd() }
		}
	}

	override func viewDidAppear(_ animated: Bool) {
		super.viewDidAppear(animated)
		onEnd()
	}
}

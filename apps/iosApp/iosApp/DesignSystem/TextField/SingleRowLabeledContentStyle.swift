import SwiftUI

struct SingleRowLabeledContentStyle: LabeledContentStyle {
	func makeBody(configuration: Configuration) -> some View {
		HStack(spacing: 8) {
			configuration.label
				.layoutPriority(1)
			configuration.content
		}
	}
}

extension LabeledContentStyle where Self == SingleRowLabeledContentStyle {
	static var singleRow: SingleRowLabeledContentStyle { SingleRowLabeledContentStyle() }
}

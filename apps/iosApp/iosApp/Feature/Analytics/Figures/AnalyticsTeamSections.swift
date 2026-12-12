import shared
import SwiftUI

struct AnalyticsTeamTotalSection: View {
	let total: UIAnalyticsTeamTotal

	var body: some View {
		Section {
			VStack(alignment: .leading, spacing: 12) {
				VStack(alignment: .leading, spacing: 2) {
					Text(total.title.localized())
						.font(.footnote)
						.foregroundStyle(AppColors.secondary)
					Text(total.value.localized())
						.font(.largeTitle.bold())
				}
				AnalyticsFadingSlot(value: total.segments.isEmpty ? nil : total.segments) { segments in
					AnalyticsSegmentedBar(
						segments: segments,
						summary: total.segmentsDescription,
						height: 20
					)
				}
			}
			.padding(.vertical, 4)
		}
	}
}

struct AnalyticsTeamMemberSection: View {
	let member: UIAnalyticsTeamMember

	var body: some View {
		Section {
			TeamMemberRow(member: member)
		}
	}
}

private struct TeamMemberRow: View {
	let member: UIAnalyticsTeamMember

	var body: some View {
		Button(action: member.onClick) {
			VStack(alignment: .leading, spacing: 12) {
				HStack(spacing: 10) {
					RoundedRectangle(cornerRadius: 4)
						.fill(member.color.color)
						.frame(width: 12, height: 12)
					VStack(alignment: .leading, spacing: 0) {
						Text(member.name)
							.font(.headline)
						AnalyticsFadingSlot(value: member.label) { label in
							Text(label)
								.font(.footnote)
								.foregroundStyle(AppColors.secondary)
						}
					}
					Spacer(minLength: 0)
					VStack(alignment: .trailing, spacing: 0) {
						Text(member.revenue.localized())
							.font(.headline)
						Text(member.share.localized())
							.font(.footnote)
							.foregroundStyle(AppColors.secondary)
					}
					Image(systemName: "chevron.right")
						.font(.footnote.weight(.semibold))
						.foregroundStyle(.tertiary)
				}
				HStack(spacing: 6) {
					ForEach(member.stats, id: \.id) { stat in
						VStack(alignment: .leading, spacing: 1) {
							Text(stat.value.localized())
								.font(.subheadline.weight(.semibold))
							Text(stat.label.localized())
								.font(.caption)
								.foregroundStyle(AppColors.secondary)
						}
						.frame(maxWidth: .infinity, alignment: .leading)
					}
				}
				.padding(.horizontal, 10)
				.padding(.vertical, 8)
				.background(Color(.systemGroupedBackground), in: .rect(cornerRadius: 8))
			}
			.contentShape(.rect)
		}
		.buttonStyle(.plain)
		.padding(.vertical, 4)
	}
}

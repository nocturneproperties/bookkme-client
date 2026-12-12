import shared
import SwiftUI

struct AnalyticsNewClientsSection: View {
	let section: UIAnalyticsNewClients

	var body: some View {
		Section {
			VStack(alignment: .leading, spacing: 12) {
				AnalyticsSectionTitle(title: section.title, subtitle: section.subtitle)
				AnalyticsSegmentedBar(segments: section.segments, summary: section.summary)
				AnalyticsLegend(items: section.legend)
			}
			.padding(.vertical, 4)
			AnalyticsStatLine(stat: section.firstVisits)
		}
	}
}

struct AnalyticsComingBackSection: View {
	let section: UIAnalyticsComingBack

	var body: some View {
		Section {
			VStack(alignment: .leading, spacing: 12) {
				AnalyticsSectionTitle(title: section.title, subtitle: section.subtitle)
				AnalyticsProgressBlock(progress: section.returning)
			}
			.padding(.vertical, 4)
			AnalyticsFiguresRow(figures: section.figures)
		}
	}
}

struct AnalyticsLostClientsSection: View {
	let section: UIAnalyticsLostClients

	var body: some View {
		Section {
			AnalyticsSectionTitle(title: section.title, subtitle: section.subtitle)
				.padding(.vertical, 4)
			AnalyticsFiguresRow(figures: section.figures)
			AnalyticsClientRows(clients: section.clients)
			AnalyticsFadingSlot(value: section.seeAll) { seeAll in
				Button {
					seeAll.onClick()
				} label: {
					Text(seeAll.text.localized())
						.font(.subheadline.weight(.semibold))
				}
				.analyticsGlassButton()
				.tint(AppColors.actionText)
				.padding(.vertical, 4)
			}
		}
	}
}

struct AnalyticsAccountsSection: View {
	let section: UIAnalyticsAccounts

	var body: some View {
		Section {
			VStack(alignment: .leading, spacing: 12) {
				AnalyticsSectionTitle(title: section.title, subtitle: section.subtitle)
				AnalyticsSegmentedBar(segments: section.segments, summary: section.summary)
				AnalyticsLegend(items: section.legend)
			}
			.padding(.vertical, 4)
			AnalyticsComparisonTable(section: section)
		} footer: {
			Text(section.note.localized())
		}
	}
}

struct AnalyticsClientListSection: View {
	let section: UIAnalyticsClientList

	var body: some View {
		Section {
			AnalyticsSectionTitle(title: section.title, subtitle: section.subtitle)
				.padding(.vertical, 4)
			AnalyticsClientRows(clients: section.clients)
		}
	}
}

struct AnalyticsHeatmapSection: View {
	let section: UIAnalyticsHeatmap

	var body: some View {
		Section {
			VStack(alignment: .leading, spacing: 12) {
				AnalyticsSectionTitle(title: section.title, subtitle: section.subtitle)
				AnalyticsHeatmapGrid(section: section)
				AnalyticsHeatmapLegend(section: section)
			}
			.padding(.vertical, 4)
		}
	}
}

struct AnalyticsLeadTimeSection: View {
	let section: UIAnalyticsLeadTime

	var body: some View {
		Section {
			VStack(alignment: .leading, spacing: 12) {
				AnalyticsSectionTitle(title: section.title, subtitle: section.subtitle)
				VStack(spacing: 8) {
					ForEach(section.bars, id: \.id) { AnalyticsLeadTimeBar(bar: $0) }
				}
			}
			.padding(.vertical, 4)
		}
	}
}

private struct AnalyticsLegend: View {
	let items: [UIAnalyticsLegendItem]

	var body: some View {
		VStack(spacing: 6) {
			ForEach(items, id: \.id) { AnalyticsLegendRow(item: $0, isValueStrong: false) }
		}
	}
}

private struct AnalyticsStatLine: View {
	let stat: UIAnalyticsStat

	var body: some View {
		HStack {
			Text(stat.label.localized())
			Spacer()
			Text(stat.value.localized())
				.fontWeight(.semibold)
				.contentTransition(.numericText())
				.animation(.smooth, value: stat.value.localized())
		}
		.font(.subheadline)
		.accessibilityElement(children: .combine)
		.padding(.vertical, 4)
	}
}

private struct AnalyticsProgressBlock: View {
	let progress: UIAnalyticsProgress

	var body: some View {
		VStack(alignment: .leading, spacing: 6) {
			HStack {
				Text(progress.label.localized())
				Spacer()
				Text(progress.value.localized())
					.fontWeight(.semibold)
					.contentTransition(.numericText())
					.animation(.smooth, value: progress.value.localized())
			}
			.font(.subheadline)
			AnalyticsProgressLine(fraction: progress.fraction, height: 8)
		}
		.accessibilityElement(children: .combine)
		.padding(.vertical, 4)
	}
}

private struct AnalyticsClientRows: View {
	let clients: [UIAnalyticsClientRow]

	var body: some View {
		AnalyticsFadingSlots(items: clients) { AnalyticsClientRowView(client: $0) }
	}
}

private struct AnalyticsClientRowView: View {
	let client: UIAnalyticsClientRow

	var body: some View {
		Button(action: client.onClick) {
			HStack(spacing: 8) {
				VStack(alignment: .leading, spacing: 2) {
					if let name = client.name {
						Text(name.localized())
					}
					Text(client.details.localized())
						.font(.footnote)
						.foregroundStyle(AppColors.secondary)
				}
				Spacer(minLength: 0)
				if let value = client.value {
					Text(value.localized())
						.fontWeight(.semibold)
						.foregroundStyle(client.valueColor.color)
				} else {
					Image(systemName: "chevron.right")
						.font(.footnote.weight(.semibold))
						.foregroundStyle(.tertiary)
				}
			}
			.frame(minHeight: 44)
			.contentShape(.rect)
		}
		.buttonStyle(.plain)
	}
}

private struct AnalyticsComparisonTable: View {
	let section: UIAnalyticsAccounts

	var body: some View {
		Grid(alignment: .leading, horizontalSpacing: 10, verticalSpacing: 8) {
			GridRow {
				Color.clear.gridCellUnsizedAxes([.horizontal, .vertical])
				Text(section.firstHeader.localized())
					.font(.footnote)
					.foregroundStyle(AppColors.secondary)
				Text(section.secondHeader.localized())
					.font(.footnote)
					.foregroundStyle(AppColors.secondary)
			}
			ForEach(section.rows, id: \.id) { row in
				GridRow {
					Text(row.label.localized())
						.frame(maxWidth: .infinity, alignment: .leading)
					Text(row.first.localized())
						.fontWeight(.semibold)
					Text(row.second.localized())
						.fontWeight(.semibold)
				}
				.font(.subheadline)
			}
		}
		.padding(.vertical, 4)
	}
}

private struct AnalyticsHeatmapGrid: View {
	let section: UIAnalyticsHeatmap

	var body: some View {
		VStack(spacing: 2) {
			ForEach(section.rows, id: \.id) { row in
				HStack(spacing: 2) {
					Text(row.label)
						.frame(width: 32, alignment: .leading)
					ForEach(row.cells, id: \.id) { cell in
						RoundedRectangle(cornerRadius: 3)
							.fill(section.color.color.opacity(Double(cell.alpha)))
							.frame(maxWidth: .infinity)
							.frame(height: 18)
					}
				}
			}
			HStack(spacing: 2) {
				Color.clear.frame(width: 32, height: 1)
				ForEach(section.hours, id: \.id) { hour in
					Text(hour.label ?? "")
						.fixedSize()
						.frame(maxWidth: .infinity, alignment: .leading)
				}
			}
		}
		.font(.caption2)
		.foregroundStyle(AppColors.secondary)
		.accessibilityElement(children: .ignore)
		.accessibilityLabel(section.summary.localized())
	}
}

private struct AnalyticsHeatmapLegend: View {
	let section: UIAnalyticsHeatmap

	var body: some View {
		HStack(spacing: 6) {
			Text(section.fewer.localized())
			ForEach(Array(section.legendAlphas.enumerated()), id: \.offset) { _, alpha in
				RoundedRectangle(cornerRadius: 2)
					.fill(section.color.color.opacity(Double(truncating: alpha)))
					.frame(width: 16, height: 10)
			}
			Text(section.more.localized())
		}
		.font(.caption)
		.foregroundStyle(AppColors.secondary)
		.accessibilityHidden(true)
	}
}

private struct AnalyticsLeadTimeBar: View {
	let bar: UIAnalyticsBar

	var body: some View {
		HStack(spacing: 8) {
			Text(bar.label.localized())
				.frame(width: 96, alignment: .leading)
			AnalyticsProgressLine(fraction: bar.fraction, height: 8)
			Text(bar.value.localized())
				.foregroundStyle(AppColors.secondary)
				.frame(width: 40, alignment: .trailing)
		}
		.font(.footnote)
		.accessibilityElement(children: .combine)
	}
}

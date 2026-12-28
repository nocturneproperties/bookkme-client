import shared
import SwiftUI

struct AnalyticsList: View {
	let period: any AnalyticsPeriodState
	let refresh: any RefreshState
	let listState: IOSListState<UIAnalyticsSection>
	@State private var isEntered = false

	init(period: any AnalyticsPeriodState, refresh: any RefreshState, sections: any ListState) {
		self.period = period
		self.refresh = refresh
		self.listState = IOSListState<UIAnalyticsSection>.cast(sections)
	}

	var body: some View {
		ListGroup(listState: listState, listStyle: .insetGrouped) { section in
			if isEntered {
				AnalyticsSectionView(section: section)
					.transition(.opacity)
			}
		}
		.onEntryTransitionEnd {
			if !isEntered {
				withAnimation(.smooth) { isEntered = true }
			}
		}
		.contentMargins(.top, listState.bannerError != nil ? 0 : nil, for: .scrollContent)
		.listSectionSpacing(.compact)
		.refreshable { await refresh.impl().awaitRefresh() }
		.safeAreaInset(edge: .bottom) {
			AnalyticsPeriodBar(state: period)
				.padding(.bottom, 8)
		}
	}
}

extension UIAnalyticsSection: @retroactive Identifiable {}

private struct AnalyticsSectionView: View {
	let section: UIAnalyticsSection

	var body: some View {
		switch section {
		case let headlines as UIAnalyticsHeadlines:
			AnalyticsHeadlinesSection(headlines: headlines.items)
		case let revenue as UIAnalyticsRevenue:
			AnalyticsRevenueSection(revenue: revenue)
		case let outcomes as UIAnalyticsOutcomes:
			AnalyticsOutcomesSection(outcomes: outcomes)
		case let online as UIAnalyticsOnline:
			AnalyticsOnlineSection(online: online)
		case let team as UIAnalyticsTeamSummary:
			AnalyticsTeamSummarySection(team: team)
		case let clients as UIAnalyticsClientsSummary:
			AnalyticsClientsSummarySection(clients: clients)
		case let services as UIAnalyticsServices:
			AnalyticsServicesSection(services: services)
		case let workingTime as UIAnalyticsWorkingTime:
			AnalyticsWorkingTimeSection(workingTime: workingTime)
		case let total as UIAnalyticsTeamTotal:
			AnalyticsTeamTotalSection(total: total)
		case let member as UIAnalyticsTeamMember:
			AnalyticsTeamMemberSection(member: member)
		case let newClients as UIAnalyticsNewClients:
			AnalyticsNewClientsSection(section: newClients)
		case let comingBack as UIAnalyticsComingBack:
			AnalyticsComingBackSection(section: comingBack)
		case let lost as UIAnalyticsLostClients:
			AnalyticsLostClientsSection(section: lost)
		case let accounts as UIAnalyticsAccounts:
			AnalyticsAccountsSection(section: accounts)
		case let list as UIAnalyticsClientList:
			AnalyticsClientListSection(section: list)
		case let heatmap as UIAnalyticsHeatmap:
			AnalyticsHeatmapSection(section: heatmap)
		case let leadTime as UIAnalyticsLeadTime:
			AnalyticsLeadTimeSection(section: leadTime)
		case let footnote as UIAnalyticsFootnote:
			Section {
			} footer: {
				Text(footnote.text.localized())
			}
		default:
			EmptyView()
		}
	}
}

struct AnalyticsSectionTitle: View {
	let title: any StringDesc
	let subtitle: (any StringDesc)?
	var showsChevron: Bool = false

	var body: some View {
		HStack(spacing: 12) {
			VStack(alignment: .leading, spacing: 2) {
				Text(title.localized())
					.font(.title3.weight(.semibold))
				if let subtitle {
					Text(subtitle.localized())
						.font(.footnote)
						.foregroundStyle(AppColors.secondary)
				}
			}
			if showsChevron {
				Spacer(minLength: 0)
				Image(systemName: "chevron.right")
					.font(.footnote.weight(.semibold))
					.foregroundStyle(.tertiary)
			}
		}
	}
}

struct AnalyticsChangePill: View {
	let change: UIAnalyticsChange

	var body: some View {
		Text(change.text.localized())
			.font(.caption)
			.foregroundStyle(change.color.color)
			.padding(.horizontal, 6)
			.padding(.vertical, 2)
			.background(change.color.color.opacity(0.14), in: .rect(cornerRadius: 6))
	}
}

struct AnalyticsHeadlinesSection: View {
	let headlines: [UIAnalyticsHeadline]

	var body: some View {
		if !headlines.isEmpty {
			Section {
				ForEach(Array(stride(from: 0, to: headlines.count, by: 2)), id: \.self) { index in
					HStack(alignment: .top, spacing: 12) {
						HeadlineCell(headline: headlines[index])
						Divider()
						if index + 1 < headlines.count {
							HeadlineCell(headline: headlines[index + 1])
						} else {
							Spacer().frame(maxWidth: .infinity)
						}
					}
				}
			}
		}
	}
}

private struct AnalyticsChangeSlot: View {
	let change: UIAnalyticsChange?
	@State private var shownChange: UIAnalyticsChange?

	var body: some View {
		Group {
			if let shownChange {
				AnalyticsChangePill(change: shownChange)
			} else {
				Text(verbatim: " ")
					.font(.caption)
					.padding(.vertical, 2)
			}
		}
		.analyticsFade(isShown: change != nil)
		.onChange(of: change, initial: true) {
			if let change { shownChange = change }
		}
	}
}

private struct HeadlineCell: View {
	let headline: UIAnalyticsHeadline

	var body: some View {
		VStack(alignment: .leading, spacing: 4) {
			Text(headline.title.localized())
				.font(.footnote)
				.foregroundStyle(AppColors.secondary)
			Text(headline.value.localized())
				.font(.title2.bold())
				.contentTransition(.numericText())
			AnalyticsChangeSlot(change: headline.change)
			AnalyticsFadingSlot(value: headline.note) { note in
				Text(note.localized())
					.font(.caption2)
					.foregroundStyle(AppColors.secondary)
			}
		}
		.frame(maxWidth: .infinity, alignment: .leading)
		.accessibilityElement(children: .combine)
	}
}

struct AnalyticsLegendRow: View {
	let item: UIAnalyticsLegendItem
	var isValueStrong: Bool = true

	var body: some View {
		HStack(spacing: 8) {
			AnalyticsSwatch(color: item.color.color, isStriped: item.isStriped)
			Text(item.label.localized())
				.font(.subheadline)
				.frame(maxWidth: .infinity, alignment: .leading)
			Text(item.value.localized())
				.font(.subheadline.weight(isValueStrong ? .semibold : .regular))
				.foregroundStyle(isValueStrong ? AppColors.primary : AppColors.secondary)
				.contentTransition(.numericText())
				.animation(.smooth, value: item.value.localized())
		}
	}
}

struct AnalyticsFiguresRow: View {
	let figures: [UIAnalyticsFigure]

	var body: some View {
		HStack(alignment: .top, spacing: 8) {
			ForEach(figures, id: \.id) { figure in
				VStack(alignment: .leading, spacing: 2) {
					Text(figure.value.localized())
						.font(.title3.bold())
						.foregroundStyle(figure.valueColor.color)
						.contentTransition(.numericText())
						.animation(.smooth, value: figure.value.localized())
					Text(figure.label.localized())
						.font(.footnote)
						.foregroundStyle(AppColors.secondary)
					AnalyticsFadingSlot(value: figure.note) { note in
						Text(note.text.localized())
							.font(.caption)
							.foregroundStyle(note.color.color)
					}
				}
				.frame(maxWidth: .infinity, alignment: .leading)
				.accessibilityElement(children: .combine)
			}
		}
	}
}

struct AnalyticsRevenueSection: View {
	let revenue: UIAnalyticsRevenue

	var body: some View {
		Section {
			VStack(alignment: .leading, spacing: 12) {
				AnalyticsRevenueTitle(title: revenue.title, subtitle: revenue.subtitle)
				AnalyticsAnimated(value: revenue) { revenue in
					AnalyticsRevenueBar(revenue: revenue)
				}
				VStack(spacing: 6) {
					AnalyticsLegendRow(item: revenue.earned)
					AnalyticsLegendSlot(item: revenue.bookedAhead, placeholder: revenue.earned)
				}
			}
			.padding(.vertical, 4)
			AnalyticsFiguresRow(figures: revenue.figures)
		}
	}
}

private struct AnalyticsRevenueTitle: View {
	let title: any StringDesc
	let subtitle: any StringDesc

	var body: some View {
		VStack(alignment: .leading, spacing: 2) {
			Text(title.localized())
				.font(.title3.weight(.semibold))
				.contentTransition(.numericText())
				.animation(.smooth, value: title.localized())
			Text(subtitle.localized())
				.font(.footnote)
				.foregroundStyle(AppColors.secondary)
				.animation(.smooth, value: subtitle.localized())
		}
	}
}

private struct AnalyticsLegendSlot: View {
	let item: UIAnalyticsLegendItem?
	let placeholder: UIAnalyticsLegendItem
	var isValueStrong: Bool = true
	@State private var shownItem: UIAnalyticsLegendItem?

	var body: some View {
		AnalyticsLegendRow(item: shownItem ?? placeholder, isValueStrong: isValueStrong)
			.analyticsFade(isShown: item != nil)
			.onChange(of: item, initial: true) {
				if let item { shownItem = item }
			}
	}
}

struct AnalyticsOutcomesSection: View {
	let outcomes: UIAnalyticsOutcomes

	var body: some View {
		Section {
			VStack(alignment: .leading, spacing: 12) {
				AnalyticsSectionTitle(title: outcomes.title, subtitle: outcomes.subtitle)
				AnalyticsSegmentedBar(segments: outcomes.segments, summary: outcomes.summary)
				LazyVGrid(columns: [GridItem(.flexible(), spacing: 12), GridItem(.flexible())], spacing: 8) {
					ForEach(0..<max(outcomes.legend.count, 6), id: \.self) { index in
						AnalyticsLegendSlot(
							item: outcomes.legend.indices.contains(index) ? outcomes.legend[index] : nil,
							placeholder: outcomes.legend[0],
							isValueStrong: false
						)
					}
				}
			}
			.padding(.vertical, 4)
			AnalyticsFiguresRow(figures: outcomes.figures)
			if let resolve = outcomes.resolve {
				AnalyticsResolveButton(resolve: resolve)
					.analyticsFade(isShown: resolve.isVisible)
			}
		}
	}
}

private struct AnalyticsResolveButton: View {
	let resolve: UIAnalyticsResolve

	var body: some View {
		Button {
			resolve.onClick()
		} label: {
			Text(resolve.text.localized())
				.font(.subheadline.weight(.semibold))
		}
		.analyticsGlassButton()
		.tint(AppColors.actionText)
		.padding(.vertical, 4)
	}
}

struct AnalyticsOnlineSection: View {
	let online: UIAnalyticsOnline

	var body: some View {
		Section {
			HStack(spacing: 16) {
				AnalyticsShareRing(fraction: online.share, text: online.shareText, summary: online.summary)
				VStack(alignment: .leading, spacing: 6) {
					Text(online.title.localized())
						.font(.headline)
					AnalyticsFadingSlots(items: online.lines) { line in
						Text(line.localized())
							.font(.footnote)
							.foregroundStyle(AppColors.secondary)
					}
				}
			}
			.padding(.vertical, 4)
		}
	}
}

struct AnalyticsTeamSummarySection: View {
	let team: UIAnalyticsTeamSummary

	var body: some View {
		Section {
			Button(action: team.onClick) {
				VStack(alignment: .leading, spacing: 10) {
					AnalyticsSectionTitle(title: team.title, subtitle: nil, showsChevron: true)
					HStack(spacing: 12) {
						AnalyticsInitialsStack(initials: team.initials)
						VStack(alignment: .leading, spacing: 2) {
							Text(team.headline.localized())
								.font(.subheadline.weight(.semibold))
							Text(team.details.localized())
								.font(.footnote)
								.foregroundStyle(AppColors.secondary)
						}
					}
				}
				.contentShape(.rect)
			}
			.buttonStyle(.plain)
			.padding(.vertical, 4)
		}
	}
}

private struct AnalyticsInitialsStack: View {
	let initials: [UIAnalyticsInitials]

	var body: some View {
		HStack(spacing: -8) {
			ForEach(initials, id: \.id) { AnalyticsInitialsBadge(initials: $0) }
		}
	}
}

struct AnalyticsClientsSummarySection: View {
	let clients: UIAnalyticsClientsSummary

	var body: some View {
		Section {
			Button(action: clients.onClick) {
				VStack(alignment: .leading, spacing: 10) {
					AnalyticsSectionTitle(title: clients.title, subtitle: nil, showsChevron: true)
					HStack(alignment: .top, spacing: 8) {
						ForEach(clients.stats, id: \.id) { AnalyticsClientStat(stat: $0) }
					}
				}
				.contentShape(.rect)
			}
			.buttonStyle(.plain)
			.padding(.vertical, 4)
		}
	}
}

private struct AnalyticsClientStat: View {
	let stat: UIAnalyticsStat

	var body: some View {
		VStack(alignment: .leading, spacing: 2) {
			Text(stat.value.localized())
				.font(.title3.bold())
				.contentTransition(.numericText())
				.animation(.smooth, value: stat.value.localized())
			Text(stat.label.localized())
				.font(.footnote)
				.foregroundStyle(AppColors.secondary)
		}
		.frame(maxWidth: .infinity, alignment: .leading)
	}
}

struct AnalyticsInitialsBadge: View {
	let initials: UIAnalyticsInitials

	var body: some View {
		Text(initials.text)
			.font(.footnote.weight(.semibold))
			.foregroundStyle(AppColors.background)
			.frame(width: 30, height: 30)
			.background(AppColors.primary.opacity(Double(InitialsAvatarBackground.shared.ALPHA)), in: .circle)
			.padding(2)
			.background(Color(.secondarySystemGroupedBackground), in: .circle)
	}
}

struct AnalyticsServicesSection: View {
	let services: UIAnalyticsServices

	var body: some View {
		Section {
			AnalyticsSectionTitle(title: services.title, subtitle: services.subtitle)
				.padding(.vertical, 4)
			AnalyticsFadingSlots(items: services.items) { AnalyticsServiceRow(item: $0) }
			AnalyticsFadingSlot(value: services.notBooked.isEmpty ? nil : services.notBooked) { chips in
				VStack(alignment: .leading, spacing: 8) {
					Text(services.notBookedTitle.localized())
						.font(.footnote)
						.foregroundStyle(AppColors.secondary)
					AnalyticsChips(chips: chips)
				}
				.padding(.vertical, 4)
			}
		}
	}
}

private struct AnalyticsServiceRow: View {
	let item: UIAnalyticsServiceItem

	var body: some View {
		HStack(spacing: 12) {
			Text(item.rank)
				.font(.subheadline.bold())
				.foregroundStyle(item.isFirst ? AppColors.onAction : AppColors.actionText)
				.frame(width: 28, height: 28)
				.background(
					item.isFirst ? AppColors.actionText : AppColors.actionText.opacity(0.14),
					in: .rect(cornerRadius: 8)
				)
			VStack(alignment: .leading, spacing: 5) {
				HStack {
					Text(item.name.localized())
					Spacer()
					Text(item.share.localized())
						.fontWeight(.semibold)
				}
				AnalyticsProgressLine(fraction: item.fraction)
				Text(item.details.localized())
					.font(.footnote)
					.foregroundStyle(AppColors.secondary)
			}
		}
		.accessibilityElement(children: .combine)
	}
}

private struct AnalyticsChips: View {
	let chips: [UIAnalyticsChip]

	var body: some View {
		ScrollView(.horizontal, showsIndicators: false) {
			HStack(spacing: 6) {
				ForEach(chips, id: \.id) { chip in
					Text(chip.text)
						.font(.footnote)
						.padding(.horizontal, 10)
						.padding(.vertical, 4)
						.background(Color(.systemGroupedBackground), in: .capsule)
				}
			}
		}
	}
}

struct AnalyticsWorkingTimeSection: View {
	let workingTime: UIAnalyticsWorkingTime

	var body: some View {
		Section {
			VStack(alignment: .leading, spacing: 12) {
				AnalyticsSectionTitle(title: workingTime.title, subtitle: workingTime.subtitle)
				VStack(alignment: .leading, spacing: 6) {
					HStack {
						Text(workingTime.bookedLabel.localized())
						Spacer()
						Text(workingTime.bookedValue.localized())
							.fontWeight(.semibold)
					}
					.font(.subheadline)
					AnalyticsProgressLine(fraction: workingTime.fraction, height: 10)
					AnalyticsFadingSlot(value: workingTime.freeLeft) { freeLeft in
						Text(freeLeft.localized())
							.font(.footnote)
							.foregroundStyle(AppColors.secondary)
					}
				}
				.accessibilityElement(children: .ignore)
				.accessibilityLabel(workingTime.summary.localized())
			}
			.padding(.vertical, 4)
			VStack(alignment: .leading, spacing: 8) {
				Text(workingTime.weekdaysTitle.localized())
					.font(.footnote)
					.foregroundStyle(AppColors.secondary)
				AnalyticsWeekdayBars(weekdays: workingTime.weekdays)
			}
			.padding(.vertical, 4)
		}
	}
}

extension View {

	@ViewBuilder
	func analyticsGlassButton() -> some View {
		if #available(iOS 26.0, *) {
			buttonStyle(.glass)
		} else {
			buttonStyle(.bordered)
		}
	}
}

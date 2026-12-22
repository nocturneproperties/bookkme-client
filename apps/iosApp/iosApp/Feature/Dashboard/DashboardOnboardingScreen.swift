//
//  DashboardOnboardingScreen.swift
//  iosApp
//
//  Created by BookkMe on 06.08.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct DashboardOnboardingScreen: View {

	var state: IOSOnboardingState

	init(state: OnboardingState) {
		self.state = state.impl()
	}

	var body: some View {
		OnboardingLayout(
			refresh: state.refresh,
			headline: DashboardRes.strings().dashboard_onboarding_headline.desc().localized(),
			subtitle: DashboardRes.strings().dashboard_onboarding_subtitle.desc().localized()
		) {
			CreateOrJoinBusinessActions(state: state)
		}
	}
}

struct DashboardBusinessSelectionScreen: View {

	var state: IOSOnboardingState

	init(state: OnboardingState) {
		self.state = state.impl()
	}

	var body: some View {
		OnboardingLayout(
			refresh: state.refresh,
			headline: DashboardRes.strings().dashboard_onboarding_select_headline.desc().localized(),
			subtitle: DashboardRes.strings().dashboard_onboarding_select_subtitle.desc().localized()
		) {
			ForEach(state.businesses, id: \.id) { business in
				OnboardingActionRow(
					systemImage: "building.2",
					title: business.name,
					onClick: { state.onBusinessClick?(business) }
				)
			}
			Text(DashboardRes.strings().dashboard_onboarding_select_or.desc().localized())
				.font(.caption)
				.foregroundColor(AppColors.secondary)
				.frame(maxWidth: .infinity)
			CreateOrJoinBusinessActions(state: state)
		}
	}
}

private struct CreateOrJoinBusinessActions: View {

	var state: IOSOnboardingState

	var body: some View {
		VStack(spacing: 12) {
			OnboardingActionRow(
				systemImage: "storefront",
				title: DashboardRes.strings().dashboard_onboarding_create_title.desc().localized(),
				subtitle: DashboardRes.strings().dashboard_onboarding_create_subtitle.desc().localized(),
				onClick: { state.onCreateBusinessClick?() }
			)
			OnboardingActionRow(
				systemImage: "person.badge.plus",
				title: DashboardRes.strings().dashboard_onboarding_join_title.desc().localized(),
				subtitle: DashboardRes.strings().dashboard_onboarding_join_subtitle.desc().localized(),
				onClick: { state.onJoinBusinessClick?() }
			)
		}
	}
}

struct DashboardSetupRequiredScreen: View {

	var state: IOSOnboardingState

	init(state: OnboardingState) {
		self.state = state.impl()
	}

	var body: some View {
		OnboardingLayout(
			refresh: state.refresh,
			headline: DashboardRes.strings().dashboard_onboarding_setup_headline.desc().localized(),
			subtitle: state.setupSubtitle.localized()
		) {
			if let note = state.setupNote {
				InfoNote(text: note.localized())
			}
			OnboardingStepRow(systemImage: "calendar.badge.checkmark", state: state.appointmentsStep)
			OnboardingStepRow(systemImage: "scissors", state: state.serviceStep)
			OnboardingStepRow(systemImage: "clock", state: state.workHoursStep)
			OnboardingStepRow(systemImage: "link", state: state.bookingLinkStep)
			OnboardingStepRow(systemImage: "bell.badge", state: state.notificationsStep)
		}
	}
}

private struct OnboardingStepRow: View {

	let systemImage: String
	var state: IOSOnboardingStepState

	init(systemImage: String, state: OnboardingStepState) {
		self.systemImage = systemImage
		self.state = state.impl()
	}

	var body: some View {
		OnboardingActionRow(
			systemImage: systemImage,
			title: state.title.localized(),
			subtitle: state.subtitle.localized(),
			isDone: state.isDone,
			isEnabled: state.isEnabled,
			skip: state.skip.impl().isVisible ? state.skip : nil,
			onClick: { state.onClick?() }
		)
	}
}

struct DashboardAwaitingSetupScreen: View {

	var state: IOSOnboardingState

	init(state: OnboardingState) {
		self.state = state.impl()
	}

	var body: some View {
		OnboardingLayout(
			refresh: state.refresh,
			headline: DashboardRes.strings().dashboard_onboarding_awaiting_headline.desc().localized(),
			subtitle: state.awaitingSetupMessage.localized()
		) {
			EmptyView()
		}
	}
}

private struct OnboardingLayout<Actions: View>: View {

	let refresh: any RefreshState
	let headline: String
	let subtitle: String
	@ViewBuilder let actions: () -> Actions

	var body: some View {
		GeometryReader { geometry in
			ScrollView {
				VStack(spacing: 0) {
					Spacer(minLength: 0)
					content
					Spacer(minLength: 0)
					Spacer(minLength: 0)
				}
				.frame(minHeight: max(geometry.size.height - verticalPadding * 2, 0))
				.padding(.horizontal, 16)
				.padding(.vertical, verticalPadding)
			}
			.refreshable { await refresh.impl().awaitRefresh() }
		}
		.screenBackground()
	}

	private let verticalPadding: CGFloat = 24

	private var content: some View {
		VStack(alignment: .leading, spacing: 24) {
			VStack(spacing: 8) {
				Text(headline)
					.font(.title3)
					.fontWeight(.semibold)
					.foregroundColor(AppColors.primary)
					.multilineTextAlignment(.center)

				Text(subtitle)
					.font(.subheadline)
					.foregroundColor(AppColors.secondary)
					.multilineTextAlignment(.center)
			}
			.frame(maxWidth: .infinity)

			VStack(spacing: 12) {
				actions()
			}
		}
	}
}

private struct OnboardingActionRow: View {

	let systemImage: String
	let title: String
	var subtitle: String? = nil
	var isDone: Bool = false
	var isEnabled: Bool = true
	var skip: (any ButtonState)? = nil
	let onClick: () -> Void

	var body: some View {
		HStack(spacing: 0) {
			Button(action: onClick) {
				HStack(spacing: 16) {
					Image(systemName: systemImage)
						.font(.title3)
						.foregroundColor(AppColors.actionText)
						.frame(width: 32)

					if let subtitle {
						texts(subtitle: subtitle)
					} else {
						ZStack(alignment: .leading) {
							texts(subtitle: " ")
								.hidden()
							titleText
						}
					}

					Spacer()

					if isDone {
						Image(systemName: "checkmark.circle.fill")
							.font(.title3)
							.foregroundColor(AppColors.success)
					} else if skip == nil {
						Image(systemName: "chevron.right")
							.font(.caption)
							.foregroundColor(AppColors.secondary)
					}
				}
				.padding(16)
				.contentShape(Rectangle())
			}
			.buttonStyle(.plain)
			.disabled(isDone || !isEnabled)

			if let skip {
				TextButton(skip)
					.font(.subheadline)
					.fixedSize()
					.padding(.trailing, 16)
			}
		}
		.opacity(isEnabled || isDone ? 1 : 0.5)
		.background(AppColors.elevated)
		.clipShape(RoundedRectangle(cornerRadius: 16))
	}

	private var titleText: some View {
		Text(title)
			.font(.body)
			.fontWeight(.medium)
			.foregroundColor(AppColors.primary)
	}

	private func texts(subtitle: String) -> some View {
		VStack(alignment: .leading, spacing: 2) {
			titleText
			ZStack(alignment: .topLeading) {
				Text(verbatim: "\n")
					.hidden()
				Text(subtitle)
			}
			.font(.caption)
			.foregroundColor(AppColors.secondary)
		}
	}
}

#Preview {
	DashboardOnboardingScreen(state: IOSOnboardingState())
}

//
//  BusinessPluginsScreen.swift
//  iosApp
//
//  Created by BookkMe on 10.06.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct BusinessPluginsScreen: View {
	
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: BusinessPluginsViewModel
	
	init(businessId: KotlinUuid, closesWhenEnabled: Bool = false) {
		self._viewModel = StateViewModel(
			wrappedValue: IOSBusinessDiKt.businessPluginsVM(id: businessId, closesWhenEnabled: closesWhenEnabled)
		)
	}
	
	var body: some View {
		ScrollView {
			VStack(spacing: 0) {
				if let bannerError = viewModel.uiState.bannerError {
					ListBannerErrorView(state: bannerError)
						.transition(.move(edge: .top).combined(with: .opacity))
				}
				VStack(spacing: 16) {
					BusinessPluginCard(state: viewModel.uiState.appointmentPlugin)
				}
				.padding(.vertical, 24)
				.padding(.horizontal, 16)
			}
			.animation(.easeInOut(duration: 0.25), value: viewModel.uiState.bannerError != nil)
			.withNavigationBar(viewModel.uiState.appBar)
			.sendLifecycleEventsTo(viewModel)
			.handleNotifications(viewModel.uiState.notifications)
			.handleNavigation(viewModel.uiState.navigation) { dest in
				switch dest {
				case is BusinessPluginsDestinations.Back:
					navigationStack.popLast()
				default:
					break
				}
			}
		}.background(Color(UIColor.systemGroupedBackground))
	}
}

struct BusinessPluginCard: View {
	
	var state: IOSBusinessPluginState
	
	init(state: BusinessPluginState) {
		self.state = IOSBusinessPluginState.cast(state)
	}
	
	private var headerRow: some View {
		HStack(alignment: .center, spacing: 0) {
			Image(systemName: "calendar")
				.resizable()
				.scaledToFit()
				.foregroundColor(AppColors.actionText)
				.padding(8)
				.frame(width: 54, height: 54)
				.background(AppColors.actionText.opacity(0.1))
				.clipShape(RoundedRectangle(cornerRadius: 8))
			
			VStack(alignment: .leading, spacing: 2) {
				Text(state.title.localized())
					.font(.title3)
					.fontWeight(.medium)
					.foregroundColor(.primary)
				Text(state.subtitle.localized())
					.font(.caption)
					.foregroundColor(.secondary)
			}
			.padding(.leading, 16)
			
			Spacer()
			
			Text(state.isEnabled ? BusinessRes.strings().business_plugin_enabled.desc().localized() : BusinessRes.strings().business_plugin_disabled.desc().localized())
				.font(.caption2)
				.foregroundColor(state.isEnabled ? AppColors.onAction : AppColors.primary)
				.padding(.horizontal, 8)
				.padding(.vertical, 2)
				.background(
					state.isEnabled
					? AppColors.actionText
					: AppColors.primary.opacity(0.1)
				)
				.clipShape(RoundedRectangle(cornerRadius: 8))
				.lineLimit(1)
		}
	}
	
	var body: some View {
		VStack(alignment: .leading, spacing: 0) {
			headerRow
			Divider()
				.padding(.top, 16)
			if state.isEnabled {
				whatsIncludedRow
			}
			if state.isExpanded {
				featureList
			}
			if state.isEnableSectionVisible {
				enableSection
			}
		}
		.padding(16)
		.background(AppColors.elevated)
		.clipShape(RoundedRectangle(cornerRadius: 16))
		.contentShape(RoundedRectangle(cornerRadius: 16))
		.onTapGesture {
			state.onClick?()
		}
		.animation(.easeInOut(duration: 0.25), value: state.isExpanded)
		.animation(.easeInOut(duration: 0.25), value: state.isEnabled)
		.animation(.easeInOut(duration: 0.25), value: state.isEnableSectionVisible)
	}
	
	private var whatsIncludedRow: some View {
		HStack {
			Text(state.whatsIncluded.localized())
				.font(.body)
				.fontWeight(.medium)
				.foregroundColor(.primary)
			Spacer()
			Image(systemName: "chevron.down")
				.foregroundColor(.secondary)
				.rotationEffect(.degrees(state.isExpanded ? 180 : 0))
		}
		.frame(minHeight: 44)
	}
	
	private var featureList: some View {
		VStack(alignment: .leading, spacing: 0) {
			ForEach(state.features.items(PluginFeature.self), id: \.self) { feature in
				PluginFeatureRow(feature: feature)
			}
		}
		.padding(.top, 8)
		.transition(.opacity)
	}
	
	private var enableSection: some View {
		VStack(alignment: .leading, spacing: 8) {
			if state.canEnable {
				StateButton(state.enable)
			}
			if let hint = state.permissionHint {
				Text(hint.localized())
					.font(.subheadline)
					.foregroundColor(.secondary)
			}
		}
		.padding(.top, 12)
	}
}

struct PluginFeatureRow: View {
	let feature: PluginFeature
	
	var body: some View {
		HStack(alignment: .top, spacing: 12) {
			Image(desc: feature.icon)
				.resizable()
				.scaledToFit()
				.frame(width: 20, height: 20)
				.foregroundColor(AppColors.actionText)
			VStack(alignment: .leading, spacing: 2) {
				Text(feature.title.localized())
					.font(.subheadline)
					.fontWeight(.medium)
					.foregroundColor(.primary)
				Text(feature.summary.localized())
					.font(.footnote)
					.foregroundColor(.secondary)
			}
			Spacer(minLength: 0)
		}
		.padding(.vertical, 6)
	}
}

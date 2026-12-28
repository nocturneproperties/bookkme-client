//
//  BusinessSettingsScreen.swift
//  iosApp
//
//  Created by BookkMe on 07.09.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//
import PhotosUI
import SwiftUI
import UniformTypeIdentifiers
import shared

struct BusinessSettingsScreen: View {

	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: BusinessSettingsViewModel

	init() {
		self._viewModel = StateViewModel(wrappedValue: IOSBusinessDiKt.businessSettingsVM())
	}

	var body: some View {
		List {
			BusinessSettingsContent(state: IOSBusinessSettingsState.cast(viewModel.uiState))
		}
		.listSectionSpacing(.compact)
		.scrollDismissesKeyboard(.immediately)
		.withNavigationBar(viewModel.uiState.appBar)
		.handleNotifications(viewModel.uiState.notifications)
		.sendLifecycleEventsTo(viewModel)
		.handleNavigation(viewModel.uiState.navigation) { dest in
			switch dest {
			case is BusinessSettingsDestination.Back:
				navigationStack.popLast()
			default :
				break
			}
		}
	}
}

struct BusinessSettingsContent: View {

	let state: IOSBusinessSettingsState
	@State private var pickedLogo: PhotosPickerItem?

	var body: some View {
		logoSection

		Section(state.name.label.localized()) {
			StateTextField(state.name, showsLabel: false)
				.textFieldStyle(.inList)
		}

		Section {
			StateTextField(state.description_, textEditor: true, showsLabel: false)
				.lineLimit(3, reservesSpace: true)
				.textFieldStyle(.inList)
		} header: {
			Text(state.description_.label.localized())
		} footer: {
			if let supporting = state.description_.supportingTextRes {
				Text(supporting.localized())
			}
		}

		ScheduleSections(
			state: state.schedule,
			dayOffsNote: BusinessRes.strings().business_settings_day_offs_supporting.desc().localized()
		)

		SectionTextField(
			state.address,
			header: state.address.label.localized(),
			showsLabel: false
		)
		.textFieldStyle(.inList)

		locationSection

		Section {
			StateTextField(state.phone)
				.textFieldStyle(.inList)
			StateTextField(state.telegram)
				.textFieldStyle(.inList)
			StateTextField(state.instagram)
				.textFieldStyle(.inList)
			StateTextField(state.viber)
				.textFieldStyle(.inList)
		} header: {
			Text(BusinessRes.strings().business_settings_contacts_title.desc().localized())
		} footer: {
			Text(BusinessRes.strings().business_settings_contacts_supporting.desc().localized())
		}

		Section {
			SingleSelectField(state.currency)
				.textFieldStyle(.inList)
		} footer: {
			if let supporting = state.currency.textField.supportingTextRes {
				Text(supporting.localized())
			}
		}

		SectionTextField(
			state.clientDataRetentionMonths,
			header: state.clientDataRetentionMonths.label.localized(),
			showsLabel: false
		)
		.textFieldStyle(.inList)
	}

	private var logoSection: some View {
		Section(BusinessRes.strings().business_settings_business_title.desc().localized()) {
			HStack(spacing: 16) {
				BusinessLogo(logo: state.logo, initials: state.logoInitials)
				VStack(alignment: .leading, spacing: 2) {
					Text(BusinessRes.strings().business_settings_logo_title.desc().localized())
					Text(state.logoHint.localized())
						.font(.footnote)
						.foregroundStyle(AppColors.secondary)
						.fixedSize(horizontal: false, vertical: true)
				}
				.frame(maxWidth: .infinity, alignment: .leading)
				TextButton(state.changeLogo)
					.fixedSize()
					.buttonStyle(.borderless)
			}
			.contentShape(Rectangle())
			.onTapGesture { state.changeLogo.onClick?() }
			.allowsHitTesting(state.changeLogo.isEnabled)
		}
		.photosPicker(
			isPresented: Binding(
				get: { state.isLogoPickerVisible },
				set: { state.isLogoPickerVisible = $0 }
			),
			selection: $pickedLogo,
			matching: .images
		)
		.onChange(of: pickedLogo) { _, item in
			guard let item else { return }
			pickedLogo = nil
			Task { await pick(item) }
		}
	}

	private var locationSection: some View {
		Section {
			HStack(spacing: 8) {
				StateTextField(state.location, showsLabel: false)
					.textFieldStyle(.inList)
				TextButton(state.testLocation)
					.fixedSize()
					.buttonStyle(.borderless)
			}
		} header: {
			Text(state.location.label.localized())
		} footer: {
			if let supporting = state.location.supportingTextRes {
				Text(supporting.localized())
					.foregroundStyle(state.location.validationState == .error ? AppColors.error : AppColors.secondary)
					.fixedSize(horizontal: false, vertical: true)
			}
		}
	}

	private func pick(_ item: PhotosPickerItem) async {
		guard let image = try? await item.loadTransferable(type: PickedImageFile.self) else { return }
		state.onLogoPicked(image.url.absoluteString)
	}
}

private struct PickedImageFile: Transferable {

	let url: URL

	static var transferRepresentation: some TransferRepresentation {
		FileRepresentation(importedContentType: .image) { received in
			PickedImageFile(url: try copyToPickedImagesDirectory(received.file))
		}
	}

	private static func copyToPickedImagesDirectory(_ file: URL) throws -> URL {
		let fileManager = FileManager.default
		let directory = fileManager.temporaryDirectory
			.appendingPathComponent("bookkme-picked-images", isDirectory: true)
		try? fileManager.removeItem(at: directory)
		try fileManager.createDirectory(at: directory, withIntermediateDirectories: true)
		let copy = directory.appendingPathComponent(file.lastPathComponent)
		try fileManager.copyItem(at: file, to: copy)
		return copy
	}
}

private struct BusinessLogo: View {

	let logo: (any ImageDesc)?
	let initials: String

	var body: some View {
		ZStack {
			if let logo {
				Image(desc: logo)
					.resizable()
					.scaledToFill()
					.id(logoIdentity)
					.transition(.opacity)
			} else {
				ZStack {
					AppColors.primary.opacity(Double(InitialsAvatarBackground.shared.ALPHA))
					Text(initials)
						.font(.title2.weight(.semibold))
						.foregroundStyle(AppColors.background)
				}
				.transition(.opacity)
			}
		}
		.frame(width: 88, height: 88)
		.clipShape(RoundedRectangle(cornerRadius: 16))
		.animation(.easeInOut(duration: 0.3), value: logoIdentity)
	}

	private var logoIdentity: NSObject? {
		logo as? NSObject
	}
}

#Preview {
	NavigationStack {
		BusinessSettingsScreen()
	}
}

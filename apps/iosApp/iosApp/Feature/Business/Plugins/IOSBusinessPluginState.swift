//
//  IOSBusinessPluginState.swift
//  iosApp
//
//  Created by BookkMe on 10.06.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//
import shared
import SwiftUI

@Observable
@MainActor
class IOSBusinessPluginState: @MainActor BusinessPluginState, NativeStateRepresentation {
	
	typealias SwiftType = IOSBusinessPluginState
	
	typealias KotlinType = BusinessPluginState
	
	var title: any StringDesc
	var subtitle: any StringDesc
	
	var isEnabled: Bool
	var canEnable: Bool
	var isExpanded: Bool
	
	let features: any ListState
	var whatsIncluded: any StringDesc
	var onClick: (() -> Void)?
	var isEnableSectionVisible: Bool
	var permissionHint: (any StringDesc)?
	
	let enable: any ButtonState
	
	init() {
		title = RawStringDesc(string: "")
		subtitle = RawStringDesc(string: "")
		isEnabled = false
		canEnable = false
		isExpanded = false
		features = IOSListState<PluginFeature>()
		whatsIncluded = RawStringDesc(string: "")
		onClick = nil
		isEnableSectionVisible = false
		permissionHint = nil
		enable = IOSButtonState()
	}
}

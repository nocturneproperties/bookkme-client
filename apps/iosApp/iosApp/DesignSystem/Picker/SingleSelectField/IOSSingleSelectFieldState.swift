//
//  IOSSingleSelectFieldState.swift
//  iosApp
//
//  Created by BookkMe on 06.09.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import shared
import SwiftUI

@Observable
@MainActor
class IOSSingleSelectFieldState: IOSViewState, @MainActor SingleSelectFieldState, NativeStateRepresentation {
	
	typealias SwiftType = IOSSingleSelectFieldState
	
	typealias KotlinType = SingleSelectFieldState
	
	var onItemPicked: (PickerPresentation?) -> Void
	var options: [PickerPresentation]
	var pickerTitle: any StringDesc
	var pickerType: SingleSelectFieldStatePickerType = SingleSelectFieldStatePickerType.bottomSheet
	var selectedItem: PickerPresentation? = nil
	var textField: any TextFieldState
	
	init(
		pickerTitle: any StringDesc = RawStringDesc(string: ""),
		options: [PickerPresentation] = [],
		pickerType: SingleSelectFieldStatePickerType = SingleSelectFieldStatePickerType.bottomSheet,
		textField: (any TextFieldState)? = nil,
		onItemPicked: @escaping (PickerPresentation?) -> Void = {_ in },
	) {
		self.onItemPicked = onItemPicked
		self.options = options
		self.pickerTitle = pickerTitle
		self.pickerType = pickerType
		self.textField = textField ?? IOSTextFieldState(readOnly: true)
	}
	
	
	func replaceOptions(options_: [PickerPresentation]) {
		self.options = options_
	}
}

extension SingleSelectFieldState {
	func impl() -> IOSSingleSelectFieldState {
		return self as! IOSSingleSelectFieldState
	}
}


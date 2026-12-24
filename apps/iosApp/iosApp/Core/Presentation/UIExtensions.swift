//
//  UIExtensions.swift
//  iosApp
//
//  Created by Antiufieiev Michael on 26.12.2024.
//  Copyright © 2024 BookkMe. All rights reserved.
//
import shared
import SwiftUI

extension Image {
	init(resource: shared.ImageResource?) {
		guard let uiImage = resource?.toUIImage() else {
			print("Warning: Couldn't convert ImageResource to UIImage")
			self.init(uiImage: UIImage())
			return
		}
		self.init(uiImage: uiImage)
	}

	init(desc: any ImageDesc) {
		if let system = desc as? SystemImageDesc {
			self.init(systemName: system.icon.sfSymbolName)
		} else if let resource = desc as? ImageDescResource {
			self.init(resource: resource.resource)
		} else if let bytes = desc as? BytesImageDesc {
			self.init(uiImage: UIImage(data: bytes.toNSData()) ?? UIImage())
		} else {
			print("Warning: Unsupported ImageDesc \(desc)")
			self.init(uiImage: UIImage())
		}
	}
}

extension String {
	func nonEditableBinding() -> Binding<String> {
		return Binding(get: { self }, set: { _ in })
	}
}

extension KotlinUuid: @retroactive Identifiable {
	public var id: String { toHexString() }
}



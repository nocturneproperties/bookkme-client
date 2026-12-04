//
//  ErrorState.swift
//  iosApp
//
//  Created by Antiufieiev Michael on 23.01.2025.
//  Copyright © 2025 BookkMe. All rights reserved.
//

import shared
import Combine

@MainActor
@Observable
class IOSNotificationState: @MainActor PresentationNotificationState {
    
    var presentationNotification: [any PresentationNotification] = []
	private(set) var revision = 0
    
    func add(notification: any PresentationNotification) {
		self.presentationNotification.append(notification)
		revision += 1
    }
    
	//DispatchQueue.main.async is used to allow changes to published value from within the onReceive. It moves execution to next ui loop pass.
	//Looks like value inside published property does not updated until all observers have been notified.
    func removeFirst() {
		DispatchQueue.main.async {
			self.presentationNotification.removeFirst()
			self.revision += 1
		}
    }
    
}

extension PresentationNotificationState {
    func impl() -> IOSNotificationState {
		return self as! IOSNotificationState
    }
}

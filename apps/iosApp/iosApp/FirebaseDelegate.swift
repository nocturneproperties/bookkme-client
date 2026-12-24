//
//  FirebaseDelegate.swift
//  iosApp
//
//  Created by BookkMe on 08.07.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//
import UIKit
import FirebaseCore
import FirebaseCrashlytics
import FirebaseMessaging
import shared

class FirebaseDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate, MessagingDelegate {

	func application(
		_ application: UIApplication,
		didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey : Any]? = nil
	) -> Bool {
		FirebaseApp.configure()
		Messaging.messaging().delegate = self
		UNUserNotificationCenter.current().delegate = self
		application.registerForRemoteNotifications()
		return true
	}

	func application(
		_ application: UIApplication,
		didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data
	) {
		Messaging.messaging().apnsToken = deviceToken
	}

	func application(
		_ application: UIApplication,
		didReceiveRemoteNotification userInfo: [AnyHashable: Any],
		fetchCompletionHandler completionHandler: @escaping (UIBackgroundFetchResult) -> Void
	) {
		NotificationBridge.shared.receivePush(notification: nil, data: userInfo.pushData)
		completionHandler(.noData)
	}

	func messaging(_ messaging: Messaging, didReceiveRegistration installationId: String?) {
		if let id = installationId {
			TokenBridge.shared.updateInstallationId(token: id)
		}
	}

	func userNotificationCenter(
		_ center: UNUserNotificationCenter,
		willPresent notification: UNNotification,
		withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
	) {
		NotificationBridge.shared.receivePush(
			notification: nil,
			data: notification.request.content.userInfo.pushData
		)
		completionHandler([.banner, .list, .sound, .badge])
	}

	func userNotificationCenter(
		_ center: UNUserNotificationCenter,
		didReceive response: UNNotificationResponse,
		withCompletionHandler completionHandler: @escaping () -> Void
	) {
		NotificationBridge.shared.openPush(data: response.notification.request.content.userInfo.pushData)
		completionHandler()
	}
}

private extension Dictionary where Key == AnyHashable, Value == Any {
	var pushData: [String: String] {
		reduce(into: [String: String]()) { data, entry in
			if let key = entry.key as? String, let value = entry.value as? String {
				data[key] = value
			}
		}
	}
}

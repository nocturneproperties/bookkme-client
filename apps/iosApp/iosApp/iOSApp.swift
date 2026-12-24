import SwiftUI
import shared

@main
struct iOSApp: App {
	
	@UIApplicationDelegateAdaptor(FirebaseDelegate.self) var delegate
    
    init() {
        DISetupKt.doInitBusinessApp(creator: IOSStateFactoryCreator())
		if CommandLine.arguments.contains("--disable-animations") {
			UIView.setAnimationsEnabled(false)
		}
		#if DEBUG
		if let email = ProcessInfo.processInfo.environment["BOOKKME_CAPTURE_EMAIL"] {
			DebugSignInLauncherKt.signInWithoutPasskey(email: email)
		}
		#endif
    }
    
	var body: some Scene {
		WindowGroup {
            BootstrapView()
		}
	}
}

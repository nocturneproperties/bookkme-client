import SwiftUI
import shared

struct BootstrapView: View {

	@StateViewModel var bootstrapVM = IOSAuthDiKt.bootstrapVM()
    @State var initialDestination: BootstrapNavigationDestination? = nil
	@State var logOutHandler = LogOutHandler {}
	@State var businessAccessSuspendedHandler = BusinessAccessSuspendedHandler {}
	
	var body: some View {
		ColorSchemeView(state: bootstrapVM.state) {
			StartDestinationView(state: bootstrapVM.state.impl())
		}
		.handleNotifications(bootstrapVM.state.notifications)
		.onAppear {
			logOutHandler = LogOutHandler { bootstrapVM.logOut() }
			businessAccessSuspendedHandler = BusinessAccessSuspendedHandler { bootstrapVM.onBusinessAccessSuspended() }
		}
		.environmentObject(logOutHandler)
		.environmentObject(businessAccessSuspendedHandler)
	}
}

struct StartDestinationView: View {
	
	let state: IOSBootstrapState
	
	var body: some View {
		ZStack {
			switch state.startDestination {
			case is BootstrapNavigationDestination.Main:
				DashboardScreen()
			case is BootstrapNavigationDestination.Login:
				AuthorizationRoot()
			case is BootstrapNavigationDestination.DemoEnded:
				DemoEndedRoot()
			default:
				Spacer()
			}
		}
		.screenBackground()
		.animation(.default, value: state.startDestination)
	}
}

struct ColorSchemeView<Content: View>: View {
	
	let state: IOSBootstrapState
	
	@ViewBuilder
	let content: Content
	
	@Environment(\.colorScheme)
	var colorScheme: ColorScheme
	
	@State
	var animationScheme: ColorScheme?
	
	init(state: BootstrapState, @ViewBuilder content: () -> Content) {
		self.state = state.impl()
		self.content = content()
		self.animationScheme = mapScheme(scheme: state.colorScheme)
	}
	
	var body: some View {
		VStack {
			content
				.preferredColorScheme(animationScheme)
				.onChange(of: state.colorScheme, initial: false) { _, newValue in
					withAnimation {
						animationScheme = mapScheme(scheme: newValue)
					}
				}
		}
	}
	
	private func mapScheme(scheme: BootstrapStateUIColorScheme) -> ColorScheme? {
		return switch(scheme) {
		case BootstrapStateUIColorScheme.dark: ColorScheme.dark
		case BootstrapStateUIColorScheme.light: ColorScheme.light
		default: nil
		}
	}
}

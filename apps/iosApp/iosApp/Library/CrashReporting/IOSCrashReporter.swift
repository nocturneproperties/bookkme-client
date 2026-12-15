import FirebaseCrashlytics
import shared

final class IOSCrashReporter: CrashReporter {

	func isCollectionEnabled() -> Bool {
		Crashlytics.crashlytics().isCrashlyticsCollectionEnabled()
	}

	func setCollectionEnabled(enabled: Bool) {
		Crashlytics.crashlytics().setCrashlyticsCollectionEnabled(enabled)
	}

	func deleteUnsentReports() {
		Crashlytics.crashlytics().deleteUnsentReports()
	}

	func recordNonFatal(error: KotlinThrowable) {
		let model = ExceptionModel(name: String(describing: type(of: error)), reason: error.message ?? "")
		model.stackTrace = stackFrames(of: error)
		Crashlytics.crashlytics().record(exceptionModel: model)
	}

	private func stackFrames(of error: KotlinThrowable) -> [StackFrame] {
		let trace = error.getStackTrace()
		return (0..<trace.size).compactMap { index in
			(trace.get(index: index) as? String).map { StackFrame(symbol: $0, file: "", line: 0) }
		}
	}
}

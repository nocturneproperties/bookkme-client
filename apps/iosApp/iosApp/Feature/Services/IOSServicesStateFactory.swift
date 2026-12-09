import shared

@MainActor
class IOSServicesStateFactory: @MainActor ServicesStateFactory {
	
	func createServiceListState() -> any ServiceListState {
		return IOSServiceListState()
	}
	
	func createServiceGroupListState() -> any ServiceGroupListState {
		return IOSServiceGroupListState()
	}
	
	func createServiceState() -> any AddServiceState {
		return IOSAddServiceState()
	}
	
	func createEditServiceState() -> any EditServiceState {
		return IOSEditServiceState()
	}
	
	func createSelectServicesState() -> any SelectServicesState {
		return IOSSelectServicesState()
	}
}

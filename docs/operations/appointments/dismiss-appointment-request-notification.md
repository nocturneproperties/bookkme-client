[← Operations](../README.md)

# Dismiss appointment request notification

`DismissAppointmentRequestNotification(requestId)` → no network call · called from
`AppointmentRequestResolvedPushHandler` (mobile app)

When a request stops being pending anywhere but on this device (the employee handles it on another device,
the owner handles an employee's request, the client withdraws it, it runs out of time or its client is
deleted), the backend sends the employee's devices a data-only push: data `type = appointment.request_resolved`
and `appointmentRequestId`, no `notification` block, a silent push (`content-available: 1`) on iOS.

`library/notifications` does not depend on features: `FCMService.onMessageReceived` (Android) and
`FirebaseDelegate.application(_:didReceiveRemoteNotification:fetchCompletionHandler:)` (iOS, `remote-notification`
background mode) pass every push to `NotificationBridge.receivePush`, whose `PushRouter` shows a push that has a
`notification` block and hands the data of every push to the Koin-bound `DataPushHandler` of its `type` (a tapped push goes through `PushRouter.open` instead, see [Open push target](../business/open-push-target.md)). A push with an
unknown or missing `type` is ignored, and a handler failure is only logged. The whole path is synchronous
(`NotificationManagerCompat` and `UNUserNotificationCenter` can be called from any thread), so the work is done
before `onMessageReceived` returns and before the iOS completion handler is called. Handlers do local work only
and never call the network inside `handle` (see **Data push handlers do local work only** in `AGENTS.md`).

The handler parses `appointmentRequestId` (a missing or malformed id is ignored) and calls this use case, which
removes the request's push (tag and APNs collapse id `appointment_request:<requestId>`) through
`LocalNotificationManager.cancel`. Removing a push that is not in the tray does nothing, so the device that
handled the request and a signed-out device need no special case. The pending requests list is not refreshed.

iOS does not deliver silent pushes to an app the user has force-quit and may throttle them; the push stays then.

```mermaid
flowchart TD
    Push([data-only push<br/>type = appointment.request_resolved]) --> Router{PushRouter<br/>DataPushHandler for type?}
    Router -- none --> Ignore([ignored])
    Router -- AppointmentRequestResolvedPushHandler --> Id{appointmentRequestId<br/>is a Uuid?}
    Id -- no --> Ignore
    Id -- yes --> Start([invoke requestId])
    Start --> Cancel[LocalNotificationManager.cancel<br/>appointment_request:requestId]
    Cancel --> R([Unit])
```

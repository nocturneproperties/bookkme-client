[← Operations](../README.md)

# Update notification settings

`UpdateNotificationSettings(settings)` → `PUT /api/notifications/settings`
· called from `NotificationSettingsViewModel` and [Turn on notifications](../business/turn-on-notifications.md)

The body is `NotificationSettingsUpdate(id, channels, personal, business)` (#1, #3, #4, #5; the old
`appointmentEnabled` #2 is gone since server 0.23.0). Both groups are always sent whole, with the switch the user
changed and the others as loaded, because the server stores them as sent:

| Group | Switch | Screen label | Covers |
|---|---|---|---|
| `personal` | `appointments` | My appointments → Appointment updates | as a client: request approved or declined, appointment cancelled |
| `personal` | `reminders` | My appointments → Reminders | as a client: reminders at the times the business chose |
| `business` | `appointments` | At work → Bookings and changes | as staff: new requests, the request-resolved data push, a cancellation for a deleted client |
| `business` | `reminders` | At work → 15 minutes before each appointment | as staff: push and Telegram only |
| `business` | `schedule` | At work → Tomorrow’s schedule in the evening | as staff: push and Telegram only |

The "At work" section is shown only while [Observe works in business](observe-works-in-business.md) emits `true`.

```mermaid
flowchart TD
    Start([invoke settings]) --> Net[NotificationSettingsDataSource.updateNotificationSettings<br/>PUT /api/notifications/settings]
    Net -- 2xx result --> Save[(saveNotificationSettingsInDB result)]
    Save --> R([return result])
    Net -- error --> EX([rethrow])
```

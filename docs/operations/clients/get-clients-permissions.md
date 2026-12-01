[← Operations](../README.md)

# Get clients permissions

`GetClientsPermissions(businessId)` → local only · called from `ClientsListViewModel`, `ClientDetailsViewModel` and `EditClientViewModel`

A wrapper in the clients domain keeps business and authorization dependencies out of clients presentation.
It takes the first emission of `ObserveUserBusinessesChanges`, finds the cached business and maps
`permissions.clients.update` and `permissions.clients.delete` to `canEdit` and `canDeleteDetached`.
`canViewAppointments` needs both `permissions.appointments.view` and the first emission of
`IsAppointmentsPluginEnabled.flow(businessId)` (`plugin_prefs`) being `true`: the business service grants the
owner and joined employees the appointments view whether or not the plugin is enabled, while the appointments
service denies its routes to a business that never enabled it. An unknown plugin state (`null`) denies it.

For a cached business with an owner, it takes the first local emission of `UserProfileCRUD.observe()`
and compares the profile id with that business's `ownerId`. Only a match sets `canDeleteIntegrated`.
Ownership of another business grants nothing. Missing business, owner or profile never grants integrated
client deletion. A missing owner or profile preserves ordinary client grants; a missing business denies
every permission. No network request or cache write is performed.

- `ClientsListViewModel` re-checks permissions on every current-business change (keyed `launch`, so a
  stale result is dropped) and shows the add-client toolbar action only with `canEdit`.
- `ClientDetailsViewModel` shows the edit toolbar action only with `canEdit`, and the "Appointment history" line
  (opening the appointment history filtered to the client) only with `canViewAppointments`.
- `EditClientViewModel` shows deletion for detached clients with `canDeleteDetached`, and for integrated clients
  with `canDeleteIntegrated`. The ownership check is independent of the delegated delete grant.

```mermaid
flowchart TD
    Start([invoke businessId]) --> Db[(ObserveUserBusinessesChanges.first<br/>businessDao.observeAllBusinesses)]
    Db --> Find{Business with matching id cached?}
    Find -- no --> Deny([canEdit=false, canDeleteDetached=false<br/>canDeleteIntegrated=false, canViewAppointments=false])
    Find -- yes --> Map[Read business.permissions.clients<br/>and permissions.appointments.view]
    Map --> Plugin[(IsAppointmentsPluginEnabled.flow businessId .first<br/>appointmentsView = appointments.view and plugin == true)]
    Plugin --> Owner{business.ownerId present?}
    Owner -- no --> Grants([canEdit=clients.update, canDeleteDetached=clients.delete<br/>canDeleteIntegrated=false, canViewAppointments=appointmentsView])
    Owner -- yes --> Profile[(UserProfileCRUD.observe.first<br/>profileDao.observeProfile)]
    Profile --> Match{Cached profile id matches business.ownerId?}
    Match -- no --> Grants
    Match -- yes --> Allow([canEdit=clients.update, canDeleteDetached=clients.delete<br/>canDeleteIntegrated=true, canViewAppointments=appointmentsView])
```

[← Operations](../README.md)

# Keep business access cached

`KeepBusinessAccessCached()` → local only · collected by `BootstrapViewModel` from its `init` for the app's
lifetime

A cross-feature wrapper that lets the authorization presentation layer start
[Cache business access](../business/cache-business-access.md) without depending on the business feature's domain
API. It returns the business use case's flow as `Flow<*>`, so the business type stays out of the authorization API;
the bootstrap screen only keeps it collected. A failure is logged and the collection retried with backoff.

```mermaid
flowchart TD
    Start([invoke]) --> Cache[CacheBusinessAccess<br/>saves each BusinessAccess in memory]
    Cache --> Emit([emit each value as Flow of *])
```

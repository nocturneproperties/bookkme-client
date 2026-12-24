[← Operations](../README.md)

# Unlock client database

`UnlockClientDatabase.doOnSignIn()` → `GET /api/auth/cache_key`, then the key goes to the SQLite worker
· a `SignInAction`, run first by [Initial app data fetch](initial-app-data-fetch.md)'s `rawFetch`, so after every
sign-in ([Sign in with Telegram](sign-in-with-telegram.md), [Sign in](sign-in.md),
[Finish sign-up](finish-sign-up.md)) and before anything is cached. Bound only in the client web app
(`authWebDomainModule()`, the domain module's `jsMain`); the apps keep their own key on the device (see
**Encryption at rest** in [the database docs](../../database/README.md)).

The browser has no key store, and a copy of the browser profile carries whatever IndexedDB or localStorage hold, so
the web app keeps the key of its encrypted `ClientDatabase` only on the server and in the SQLite worker's memory.
The server keeps one random 256-bit key per device (the account plus `device_prefs.device_uuid`), creates it on the
first request and deletes it when the device signs out, after 30 days without a sign-in and with the account, so a
copied database can no longer be opened. The answer is `Cache-Control: no-store` and is never stored.

`CacheKeyDataSource` (`CommonCacheKeyDataSource`, bound in the data module's `jsMain`) reads the key over the network
and hands it to `DatabaseUnlocker` (`WorkerDatabaseUnlocker` in `:database:client`'s `jsMain`), which posts
`{databaseKey: <64 hex digits>}` to the worker that Room's driver also talks to. Until then the worker holds every
Room request in its queue, so nothing reads or writes the database before sign-in. The worker takes the first
well-formed key and ignores later ones (a page keeps one key for its lifetime); a database file that key does not
open (a key the server replaced, or the plain database of earlier versions) is deleted and an empty one created. A failure
(no connection, 5xx, 404 for a device that signed out since its access token was issued) is not caught: the sign-in
fails with that error and is tried again.

```mermaid
flowchart TD
    Start([rawFetch: doOnSignIn]) --> Get[CacheKeyDataSource.getCacheKey<br/>GET /api/auth/cache_key]
    Get -- error --> Fail([rethrow: sign-in fails, nothing cached])
    Get -- 32-byte key --> Unlock[CacheKeyDataSource.unlockDatabase<br/>WorkerDatabaseUnlocker: postMessage databaseKey hex]
    Unlock --> Worker[[sqlite-worker.js: create storage with the key,<br/>then run the queued Room requests]]
    Worker --> Open{key opens bookk_me_client.db?}
    Open -- yes --> Done([cached data available])
    Open -- no, SQLITE_NOTADB --> Reset[delete the file and its -journal/-wal,<br/>open an empty database]
    Reset --> Done
```

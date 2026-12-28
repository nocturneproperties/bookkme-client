# Bookk Project Guidelines

Bookk is a Kotlin Multiplatform (KMP) mobile application for Android and iOS. Android UI is Jetpack Compose (`androidMain` of presentation modules); iOS UI is SwiftUI (`apps/iosApp/`). ViewModels, state interfaces, domain and data layers are shared in `commonMain`. A Kobweb (Kotlin/JS) website lives in `apps/site/` and the Kobweb client web app (the Telegram Mini App, later browser booking) in `apps/client/`; the domain layer, `core:presentation` and the shared `designsystem` state interfaces also compile for JS, with web state implementations and components in `:designsystem`'s `jsMain` (see **Web target**).

> **Canonical reference screen**: `BusinessPlugins` (feature/business, `screen/plugins` package + `apps/iosApp/iosApp/Feature/Business/Plugins/`). It is the newest screen and demonstrates the current pattern.
> **Outdated pattern — do NOT copy**: screens whose state is created with a `State.InitData` parameter (e.g. business `bootstrap`, `create`, `settings`). New screens must use parameterless state creation + the `setup()` extension pattern described below.

## Architecture Overview

Top-level directories:

- `apps/`: the applications, each moved here with its Gradle project name unchanged (`settings.gradle.kts` sets `projectDir`):
  - `apps/androidApp/`: Android entry point and configuration.
  - `apps/site/`: Kobweb website (Kotlin/JS, Compose HTML + Silk). Guidelines in `apps/site/README.md`; the guidelines both web apps share (web design system in `:designsystem`'s `jsMain`, JS runtime) are in `docs/web.md`.
  - `apps/client/`: `:client`, the Kobweb client web app on its own host (`app.bookkme.com`): the Telegram Mini App, where people who book sign in and will book. Guidelines in `apps/client/README.md`.
  - `apps/iosApp/`: iOS app (SwiftUI). Uses Xcode file-system-synchronized groups, so new `.swift` files under `apps/iosApp/iosApp/` are picked up automatically — no pbxproj editing needed.
- `shared/`: Mobile composition root (Android/iOS only): global DI wiring (`me/bookk/di/DISetup.kt` with `initBusinessApp`, called by both apps at startup; `me/bookk/di/feature/*DI.kt`) and the cross-feature `StateFactoryCreator`.
  - `shared/common/` (`:shared:common`, also JS): app wiring shared with the client web app: the Ktor `HttpClient` (`di/NetworkDI.kt`, with OkHttp/Darwin/Js engines per target), `ErrorMapperImpl`, the Napier `LoggerImpl`, `BuildKonfig` (`BASE_URL`, `DEBUG`, `VERSION_NAME`, `PROXY_URL`) and `commonModule()`/`initLogging()`, which `DISetup.kt` installs.
- `feature/`: Feature modules (`authorization`, `business`, `appointments`, `booking`, `clients`, `dashboard`, `services`, `settings`, …). `booking` is the client booking flow (services, specialist, time, confirmation) for the client web app (its JS-only `demo` module, `:feature:booking:demo`, runs the same screens on sample data for the site, with in-memory use cases bound in place of the domain ones: see **Booking demo** in `apps/site/README.md`); its presentation depends only on booking's own `domain/api`, whose use cases wrap the business, services and appointments use cases and keep what the client approved on each step (saved on its Continue, not on every pick) per business in an in-memory booking preparation (`InMemoryBookingPreparationDataSource`), so it survives moving back and forth between screens. That one datasource serves every booking step; never add a separate datasource per step. What a step loads from the backend (services, bookable employees) is read through the owning feature's Room-cached `flow()`/`refresh()` use case (e.g. employees' `GetBookableEmployees`), never kept in memory in booking. The one exception is free time slots (appointments' `GetFreeSlots`, `POST /api/appointments/slots`, wrapped by booking's `GetBookingSlots`): availability goes stale within minutes, so they are a network-only read on every request, neither cached in Room nor kept in the booking preparation.
  - `feature/authorization/debug` (`:feature:authorization:debug`): signs in by email without a passkey for the guide screenshots. `shared/build.gradle.kts` links it into the iOS framework for debug variants only, and Swift calls it under `#if DEBUG`; never make a module that ships depend on it.
- `core/`: Base classes (`core/presentation/ViewModel`, `core/data/DataSource`, navigation primitives).
- `designsystem/`: Shared UI components and reusable UI-state primitives (`AppBarState`, `ButtonState`, `ListState`, `NavigationState`, `PresentationNotificationState`, plus their `Android*`/`IOS*`/`Web*` implementations). Android components live in `androidMain`, web components (Compose HTML/Silk) in `jsMain`, both in package `me.bookk.designsystem`; it applies the Kobweb library plugin so the web apps register its `CssStyle`s and serve its `jsMain/resources/public/`.
- `library/`: Independent reusable modules (`cache`, `device`, `permissions`, `picker`, `credentials`, …).

### Feature Module Structure

```
feature/<name>/
  presentation/
    src/commonMain/  ViewModels, State interfaces, Destinations, <Feature>StateFactory,
                     di/<Feature>Di.kt (expect platform module), moko-resources strings
                     Screens live under .../presentation/screen/<screenname>/
    src/androidMain/ Compose Screens, Android*State impls, NavGraph destinations,
                     factory/Android<Feature>StateFactory.kt, di/<Feature>Di.android.kt
    src/iosMain/     di/IOS<Feature>Di.kt (actual module + @UsedInSwift VM accessors)
  domain/
    api/             UseCase interfaces + domain entities (commonMain)
    impl/            UseCase implementations + di/DI.kt (commonMain, internal classes)
  data/
    source/          Data source INTERFACES, package me.bookk.feature.<name>.domain.datasource
    src/commonMain/  Common*DataSource impls, Ktor routing/models, mappers, di/<Feature>DataDi.kt
```

iOS UI for a feature lives in `apps/iosApp/iosApp/Feature/<FeatureCapitalized>/`, one folder per screen, plus `IOS<Feature>StateFactory.swift`.

## Screen Creation (the current pattern)

Create every file and wiring step in the checklist below. Features name their DI and factory files differently (e.g. business uses `BusinessDi.android.kt`, `IOSBusinessDi.kt` and `factory/AndroidBusinessStateFactory.kt`; clients uses `AndroidClientsPresentationDi.kt` and `IosClientsPresentationDi.kt`), so find the feature's existing files before wiring.

### Checklist — files & wiring for a new screen `Foo` in feature `bar`

**commonMain** (`feature/bar/presentation/src/commonMain/.../presentation/screen/foo/`):

1. `FooState.kt` — `interface FooState` with `val appBar: AppBarState`, screen fields (`var x: StringDesc`, `var isY: Boolean`, sub-state interfaces, `ListState<...>`, `ButtonState`), `val notifications: PresentationNotificationState`, `val navigation: NavigationState<FooDestinations>`.
2. `FooDestinations.kt` — `sealed class FooDestinations : NavigationDestination()` with `data object Back` and any forward destinations.
3. `FooViewModel.kt`:
   ```kotlin
   class FooViewModel(
       @InjectedParam private val businessId: Uuid,   // screen args, if any
       private val someUseCase: SomeUseCase,
       stateFactory: BarStateFactory,
       vmArgs: VmArgs
   ) : ViewModel(vmArgs) {
       val uiState: FooState = stateFactory.createFooState().setup()

       private fun FooState.setup() = apply {
           appBar.title = BarRes.strings.foo_title.desc()
           appBar.onBackClick = weakSelfClosure { it.uiState.navigation.push(FooDestinations.Back) }
           button.onClick = weakSelfClosure { it.doSomething() }
       }
   }
   ```
   - **No `InitData`, no `createInitData()`** — state factory methods take no parameters; everything is set in `setup()`.
   - All callbacks inside `setup()` use `weakSelfClosure { it... }` (from `core.presentation.memory`) to avoid retain cycles on iOS.
   - Async work uses the base-class `launch` helper:
     ```kotlin
     launch(
         launchIn = DispatcherProvider.io,
         onStart = { uiState.button.startLoading() },
         call = { someUseCase(businessId) },
         onComplete = { uiState.x = it },
         onError = { uiState.notifications.add(it.notification()) },
         onTerminate = { uiState.button.stopLoading() }
     )
     ```
     Handle known use-case errors with a `when (it)` in `onError`; fall back to `uiState.notifications.add(it.notification())` only when the error is not already presented elsewhere. Use one error presentation per failure: when inline error or retry state already handles it, do not also add a notification.
   - Control overlapping async work with a stable `launch(key = ..., launchBehaviour = ...)`: use `LaunchBehaviour.DropLatest` to keep an active operation and ignore duplicate requests, or `DropOldest` to replace it. Do not infer active jobs from loading/enabled fields; those fields describe presentation state. Keep validation guards separate from concurrency control. Use separate keys for distinct operations so a refresh can be called directly from a mutation’s `onComplete` or `onError`. Share a key only when operations must exclude one another.
   - Inspect the actual callers and shared UI components on both platforms before adding ViewModel logic. Reuse existing button loading helpers; do not add enable-state helpers or duplicate domain snapshots when action visibility and the shared button lifecycle already express availability.
   - Trust UI interaction invariants. Do not add redundant ViewModel guards for hidden/disabled actions, obsolete callback identity, or empty selections when screen state already guarantees the action's prerequisites. Keep actual input/domain validation and keyed concurrency control. Tests should assert visibility, enabled state and current callbacks rather than invoke actions the UI cannot trigger to justify defensive checks.
   - Flows (`useCase.flow(...)`, `observe*()`) are collected with the base-class `safeOnEach` → `onError` → `observe()` operators — **never** `.onEach { }.launchIn(viewModelScope)`, `.retry()` or a terminal `.catch { }`:
     ```kotlin
     getClientsList.flow()
         .flowOn(DispatcherProvider.io)
         .safeOnEach { renderClients(it) }
         .onError { uiState.notifications.add(it.notification()) }
         .observe()
     ```
     `safeOnEach` runs the render action per value and routes an exception it throws to `handleError`, so one bad value never stops collection. `onError` catches upstream failures: it logs each one through `handleError`, calls its lambda only on the first failure of a streak, and resubscribes with exponential backoff (1 s doubling to a 30 s cap, reset after the next emission). `observe()` starts the collection in `viewModelScope` and applies the same backoff retry, logging only, for chains without `onError`. Always render in `safeOnEach`, not plain `onEach` — a failure in plain `onEach` would be treated as an upstream failure and retried. Add `onError` for flows that feed visible screen data; omit it for background observers (theme, auth status, badges) — they are logged only. `flow()` implementations must stay local-only (DB/prefs): network work belongs in `refresh()`, whose errors are handled by `launch`'s `onError`.
     For use cases exposing `flow()` and `refresh()`, the observer is the sole source of screen data. Refresh launches trigger the cache update and manage loading/error presentation only; do not render or keep a second copy of the refresh return value in `onComplete`.
4. Add `fun createFooState(): FooState` to `BarStateFactory` (and one method per sub-state interface if the screen has reusable sub-states, e.g. `createBusinessPluginState()`).

**androidMain**:

5. `AndroidFooState.kt` — `internal class AndroidFooState : FooState`, scalar fields via `by mutableStateOf(...)`, composites via design-system impls (`AndroidAppBarState()`, `AndroidButtonState()`, `AndroidListState()`, `AndroidNavigationState()`, `AndroidNotificationState()`).
6. `FooScreen.kt` — stateless `@Composable internal fun FooScreen(state: FooState)`; `Scaffold` + `AppTopBar(state.appBar)`; use `:designsystem` components; render moko strings with `.localized()`.
7. `FooDestination.kt` — Navigation 3 entry:
   ```kotlin
   internal fun EntryProviderScope<Any>.fooScreen(navigation: BarNavigation) {
       entry<BarDestination.Foo> { route ->
           val viewModel: FooViewModel = koinViewModel { parametersOf(route.id) }
           CompositionLocalProvider(LocalNavigation provides navigation) {
               ObserveNotifications(viewModel.uiState.notifications)
               SendLifecycleEventsTo(viewModel)
               FooScreen(viewModel.uiState)
           }
           ObserveNavigation(viewModel.uiState.navigation) {
               when (it) {
                   FooDestinations.Back -> navigation.onBack()
               }
           }
       }
   }
   ```
8. Add `@Serializable data class Foo(val id: Uuid)` (or `data object`) to `navigation/BarDestinations.kt` (commonMain), register `fooScreen(navigation)` in `navigation/BarEntries.kt`, and add a `toFoo` lambda to the feature's `BarNavigation`/`LocalNavigation` if other screens navigate to it; the app binds it in the feature's file in `apps/androidApp/.../navigation/` (e.g. `BarNavigation.kt` with `barNavigation(backStack)`) as `backStack.push(BarDestination.Foo(it))`. Android uses Navigation 3 with app-owned back stacks (`core.presentation.navigation.BackStack`): the root stack holds the sign-in screens or the dashboard, and each dashboard tab (Home, Business, Settings, plus the onboarding stack) has its own stack in `DashboardTabs.kt`, where every feature's entries are registered (`TabEntries.kt`), so any tab can push any screen and the bottom bar stays visible. Destination keys are public `@Serializable` classes with no Navigation dependency in commonMain; `BackStack` saves them by class name and JSON, so a key must never be `private`. Go back through the feature's navigation callback (`navigation.onBack()`), not the `OnBackPressedDispatcher`.
9. Add `override fun createFooState() = AndroidFooState()` to `factory/AndroidBarStateFactory.kt`.
10. Register the ViewModel in `di/BarDi.android.kt`: `viewModelOf(::FooViewModel)`.

**iosMain**:

11. In `di/IOSBarDi.kt`: add `factoryOf(::FooViewModel)` to `platformBarDiModule()` and a Swift accessor:
    ```kotlin
    @UsedInSwift
    fun fooVM(id: Uuid): FooViewModel =
        KoinPlatform.getKoin().get(parameters = { parametersOf(id) })
    ```

**iosApp** (`apps/iosApp/iosApp/Feature/Bar/Foo/`):

12. `IOSFooState.swift`:
    ```swift
    @Observable
    @MainActor
    class IOSFooState: @MainActor FooState, NativeStateRepresentation {
        typealias SwiftType = IOSFooState
        typealias KotlinType = FooState
        let appBar: any AppBarState
        var title: any StringDesc          // default: RawStringDesc(string: "")
        let navigation: any NavigationState
        let notifications: any PresentationNotificationState
        init() { appBar = IOSAppBarState(); /* ... IOSListState<...>(), IOSButtonState() ... */ }
    }
    ```
    Sub-state classes also conform to `NativeStateRepresentation` so views can `IOSFooSubState.cast(kotlinState)`.
13. `FooScreen.swift`:
    ```swift
    struct FooScreen: View {
        @EnvironmentObject var navigationStack: NavigationStackHolder
        @StateViewModel var viewModel: FooViewModel

        init(businessId: KotlinUuid) {
            self._viewModel = StateViewModel(wrappedValue: IOSBarDiKt.fooVM(id: businessId))
        }

        var body: some View {
            ScrollView { /* content */ }
                .withNavigationBar(viewModel.uiState.appBar)
                .sendLifecycleEventsTo(viewModel)
                .handleNotifications(viewModel.uiState.notifications)
                .handleNavigation(viewModel.uiState.navigation) { dest in
                    switch dest {
                    case is FooDestinations.Back: navigationStack.popLast()
                    default: break
                    }
                }
        }
    }
    ```
14. Add `func createFooState() -> any FooState { IOSFooState() }` to `IOS<Bar>StateFactory.swift`.
15. Wire forward navigation: register `.navigationDestination(for: ...)` in the feature tab (e.g. `BusinessTab.swift`) mapping the destination class pushed by the source screen's ViewModel to `FooScreen(...)`. Source screens push via `uiState.navigation.push(...)`; SwiftUI `NavigationLink(value:)` over `NavigationStack(path: $navigationStack.path)` also works for list items.

**Strings**: add keys to `feature/bar/presentation/src/commonMain/moko-resources/base/strings.xml` and translate them in the sibling `ru/`, `uk/` and `pl/` `strings.xml` files following [`docs/translations.md`](docs/translations.md) (see **Translations** under AI Agent Interaction Rules). Access in Kotlin: `BarRes.strings.key.desc()`; in Compose render with `.localized()`; in Swift: `BarRes.strings().key.desc().localized()`.

## Use Case (operation) Creation

1. **Interface** in `feature/<name>/domain/api` (one file per use case, verb-first name):
   ```kotlin
   interface EnableAppointmentsPlugin {
       suspend operator fun invoke(businessId: Uuid)

       sealed interface Error {
           class AlreadyEnabled : Exception()
       }
   }
   ```
   Domain errors are exception classes nested in a `sealed interface Error` inside the use case interface.
2. **Implementation** in `feature/<name>/domain/impl`, `internal class <Name>Impl(dataSources...) : <Name>`. Depend on data-source **interfaces** from the `data/source` module (package `me.bookk.feature.<name>.domain.datasource`). Map data errors to domain errors (`runCatching { ... }.onBusinessError { when (it.errorCode) { ... -> throw Error.X() } }`).
3. **Test by default**: every `<Name>Impl` gets a `<Name>ImplTest.kt` in `domain/impl/src/commonTest` — this is not optional or something to ask about, it is part of creating the use case. See `## Testing Rules` below for the required style (given/when/then, Mokkery, Fixture pattern); cover the happy path, the cached/DB-first branch if applicable, and every `Error` variant.
4. **Register** in `domain/impl/.../di/DI.kt`: `factoryOf(::EnableAppointmentsPluginImpl) bind EnableAppointmentsPlugin::class`.
5. **Inject** into the ViewModel constructor (Koin resolves it on both platforms — no extra per-platform wiring for use cases).
6. **App start and initial data fetch**: never add another feature's use case to `InitialAppDataFetchImpl`. A use case that must run as part of it implements a trigger from `me.bookk.core.domain.fetch` and is bound with `binds arrayOf(<Name>::class, <Trigger>::class)`, the same way datasources join logout through `LogOutAction`: `PublicDataFetchAction` (every start in its own job, also signed out, on the web before the database opens: public data kept in preferences, e.g. feature flags), `AppStartAction` (every start, before the throttle, also signed out: local cleanup), `SignInAction` (first in every sign-in's fetch, awaited, a failure fails the sign-in: the client web app's database key), `DataFetchAction` (authorized, awaited by bootstrap: keep it to what the first screens need), `BackgroundDataFetchAction` (launched afterwards, one at a time) or `BusinessDataFetchAction` (background, for the current dashboard business; most list `refresh(businessId)` use cases). Test the trigger method in the use case's own `ImplTest` and add the use case to the trigger table in `docs/operations/authorization/initial-app-data-fetch.md`.

If a new data-source method is needed: add it to the interface in `data/source`, implement in `Common<X>DataSource(httpClient) : DataSource(), <X>DataSource` in `data/src/commonMain` wrapping calls in `mapExceptions { ... }`, using Ktor `Resources` typed routes and request/response models in `data/remote/`. Register with `singleOf(::Common<X>DataSource) bind <X>DataSource::class` in the feature's data DI module. Always map remote/local models to domain entities — never leak Ktor models out of `data`.

**Remote model wire numbers are pinned explicitly.** API requests/responses are serialized as `application/x-protobuf` via `kotlinx-serialization-protobuf` (`core/data/.../Serialization.kt`). Every property on a `*Remote`/`*Request` model carries an explicit `@ProtoNumber(n)` (`kotlinx.serialization.protobuf.ProtoNumber`), numbered 1..N in declaration order. When adding a field, append it at the end of the constructor with the next unused number — never renumber or reuse an existing field's number, even if properties are reordered for readability. When removing a field, do not recycle its number for a new field. Fetch the current schema from the swagger endpoint (see API Documentation section) to confirm the field exists and get its type before wiring it up; a `*RemoteContractTest` alongside the model pins the `(fieldName, protoNumber)` pairs — update it in the same change. A wrong or reused number silently desyncs the wire format — Kotlin won't catch it, only a runtime bug will.

### DataSource method contract

Each datasource method must do **one thing**: either fetch from network, read from DB, or write to DB — never combine these in a single method. When a use case needs to fetch and then cache, it calls two separate datasource methods (e.g. `getAppointmentsForDate` then `saveAppointmentsForDate`). The use case is the only orchestrator of multi-step data operations.

### Mapper placement

- **Remote → domain**: embed as an instance method directly inside the remote model class (e.g. `fun toDomain()` in `AppointmentRemote`).
- **Domain ↔ local (DB entity)**: the database modules (`:database:schema`, `:database:business`, `:database:client`) must not depend on feature domain-api modules. Because of this cross-module boundary, embed mappers inside entities is not possible. Use a dedicated `<Feature>Mapper.kt` file in `feature/<name>/data/src/commonMain/…/mapping/` that contains extension functions (e.g. `Appointment.toEntity()`, `AppointmentLocal.toDomain()`). Never add domain-api dependencies to a database module to work around this.

### Local (Room) caching pattern

When adding local caching for a new entity:

1. **Database module**: there are two Room databases, `BusinessDatabase` (`:database:business`, `bookkme.db`, encrypted with SQLCipher, Android/iOS: the business app) and `ClientDatabase` (`:database:client`, `bookk_me_client.db`, encrypted with SQLite3 Multiple Ciphers in the SQLite worker, web: clients booking in the browser or Telegram). Every entity, relation, DAO and converter lives in `:database:schema` (packages `me.bookk.database.entity`/`relation`/`dao`/`converter`); each database has one DAO interface beside them with one Koin module binding its DAOs (in `me.bookk.database.di`): `BusinessDaos` (`businessDaoModule()`) is implemented by `BusinessDatabase` and `ClientDaos` (`clientDaoModule()`) by `ClientDatabase`; a DAO both apps use (account, business, service and appointment tables) is declared in both, and a table only the business app needs (e.g. `business_link`, `client`, `employee`) goes into `BusinessDaos` alone and never reaches `ClientDatabase`. Each database lists the entities it holds in its own `@Database`, implements its interface, binds itself to it and includes its module (`businessDatabaseModule()`, `clientDatabaseModule()`). A new DAO goes into the interface (and its module) of every database that needs it, so the compiler makes each of those databases provide it; add it to `ClientDaos` only when a web screen needs the table. Data modules depend on `:database:schema` and get DAOs from Koin, never a database class; the database modules hold only the `@Database` class, its builders and migrations. A database must hold every table its DAOs, relations and foreign keys reach, which Room checks at build time. A data module that needs a DAO its app's database does not provide fails only at runtime, so `ClientAppTest` resolves what the client web app installs (it replaces only the database behind `ClientDaos`, so the real bindings are exercised). Never make a target depend on both `:database:business` and `:database:client`: Room generates the shared DAO implementations in each, so the classes would collide. Then create `<X>Entity` (flat columns, `@PrimaryKey`), a child entity for any collection fields (composite PK + FK + CASCADE delete), and a relation class `<X>Local` (`@Embedded` + `@Relation`). Add an `<X>Dao` with upsert, delete, and a `@Transaction open suspend fun upsertWithChildren(...)` that deletes stale children before re-inserting. Register the entities in each database that needs them, bump each changed database's `version` by 1 (changing a `:database:schema` entity changes every database that lists it), and add `AutoMigration(from = N, to = N+1)` to it — Room generates the migration automatically for additive schema changes (new tables only).
2. **`data/source`**: add a `saveFor*(...)` method to the datasource interface.
3. **`data/src/commonMain`**: implement the save method in `Common<X>DataSource` (DB write only). Embed domain→entity conversion as private extensions inside the datasource file. Keep the network-fetch method a pure network call.
4. **`domain/impl`**: call the save method from the use case after a successful fetch, using `.also { dataSource.saveFor*(...) }`.

### Cache-then-remote (`cached()`) pattern

When a use case exposes both `invoke()` and a `cached(businessId, onResultAvailable: suspend (T) -> Unit)` — emit the DB value first (if there is one worth showing), then the freshly-fetched remote value (see `GetClientsListImpl`, `GetEmployeesImpl`, `GetEmployeeInvitationsImpl`, `GetServicesImpl`, `GetServiceGroupsImpl` for the canonical shape):

```kotlin
override suspend fun invoke(businessId: Uuid): List<X> {
    return dataSource.getX(businessId).also {
        dataSource.deleteXInDb()
        dataSource.saveXInDb(it)
        dataSource.saveLastSyncedAt(businessId)
    }
}

override suspend fun cached(businessId: Uuid, onResultAvailable: suspend (List<X>) -> Unit) {
    if (dataSource.getLastSyncedAt(businessId) != null) {
        onResultAvailable(dataSource.getXFromDb(businessId))
    }
    onResultAvailable(invoke(businessId))
}
```

**Never gate the cached emission on `it.isNotEmpty()` (or, for a single value, on a falsy/default placeholder).** An empty list or a default `false`/`null`-coalesced value is indistinguishable from "never synced yet" — skipping the callback in both cases means a business that has genuinely zero items (or a plugin that's genuinely disabled) sits on a loading spinner until the redundant remote call returns, instead of showing the correct state immediately from cache. Track sync state explicitly instead:

- **List/collection results**: add `getLastSyncedAt(businessId): Instant?` and `saveLastSyncedAt(businessId)` to the datasource interface, backed by a `PreferenceProvider` bucket (e.g. `preferenceProvider.get("<entity>_prefs")` — a name unique to this datasource, see **Prefs buckets** under AI Agent Interaction Rules, key `"last_synced_at_$businessId"`, value `Clock.System.now().toEpochMilliseconds()`) — not a new Room table. `cached()` checks `getLastSyncedAt(businessId) != null`, not the list's emptiness.
- **Single nullable domain record** (e.g. `GetNotificationSettingsImpl`, `GetAppointmentSettingsImpl`): `null` from the DB is already unambiguous — there's no "confirmed absent" state for a 1:1 settings row — so `dataSource.getXFromDb()?.let { onResultAvailable(it) }` is correct as-is and needs no marker.
- **Single Boolean/enum-like result** (e.g. `IsAppointmentsPluginEnabledImpl`): make the datasource getter return the nullable type (`Boolean?`) instead of defaulting the absent case to `false`, and only emit when non-null.
- Every datasource method that reads a cache for `cached()` must actually read from DB/prefs — never reuse the remote-fetch method for the "cached" branch (that silently turns "cache-then-remote" into "remote-then-remote").

Any new persisted marker (prefs bucket or DB table) must be cleared on logout: implement `LogOutAction` on the `Common<X>DataSource`/`<X>DataSourceImpl` class (`override suspend fun doOnLogOut() { preferences.clear(); xDao.clear() }`) and bind it in the feature's data DI module as `binds arrayOf(<X>DataSource::class, LogOutAction::class)` — never `bind` alone, or the logout hook silently never fires.

## Dependency Injection (Koin)

- Presentation: `di/<Feature>Di.kt` (commonMain) declares `internal expect fun platform<Feature>DiModule(): Module` and a public `<feature>PresentationModule()`; actuals in `androidMain` (`viewModelOf`) and `iosMain` (`factoryOf` + `@UsedInSwift` accessors). ViewModel screen arguments are passed with `@InjectedParam` (`org.koin.core.annotation.InjectedParam`) on the constructor parameter + `parametersOf(...)` at the call site (`koinViewModel { parametersOf(id) }` on Android, `KoinPlatform.getKoin().get(parameters = { parametersOf(id) })` on iOS). **When a parameter is annotated with `@InjectedParam`, always keep `viewModelOf(::FooViewModel)` / `factoryOf(::FooViewModel)` in the DI module — never switch to the manual lambda form `viewModel { FooViewModel(it.get(), get(), ...) }`. Koin resolves `@InjectedParam` fields automatically from the `parametersOf` block.**
- Domain: `<feature>DomainModule()` in `domain/impl`. Data: `<feature>DataModule()` in `data`.
- Per-feature aggregation: `shared/src/commonMain/kotlin/me/bookk/di/feature/<Feature>DI.kt` includes presentation + data + domain modules; installed in `shared/.../di/DISetup.kt`.
- New feature module set: add to `settings.gradle.kts`, `shared/build.gradle.kts` deps, create the `<Feature>DI.kt` aggregator, add the feature's `StateFactory` to `shared/.../presentation/StateFactoryCreator.kt`, and implement it in both `apps/iosApp/iosApp/Core/IOSStateFactoryCreator.swift` and the Android creator. Copy the module `build.gradle.kts` files and DI skeletons from an existing feature (e.g. `services`).

## Commands

- **Build Android**: `./gradlew :androidApp:assembleDevDebug`
- **Compile shared for iOS (quick check of commonMain/iosMain code)**: `./gradlew :shared:compileKotlinIosArm64`
- **Run Tests**: `./gradlew test testAndroidHostTest` (`test` alone only runs `androidApp`'s unit tests; `testAndroidHostTest` runs every KMP module's `commonTest` on the JVM)
- **Run JS Tests**: `./gradlew jsNodeTest` (web-target modules' `commonTest` + `jsTest` on Node.js; one module: `./gradlew :<module>:jsNodeTest`)
- **Lint**: `./gradlew detekt` (if configured)

## API Documentation

Current REST API specs are served by the local backend instance:

```
http://localhost/api/{feature_name}/internal/swagger/documentation.yaml
```

`{feature_name}` can be the short or long form of the feature, e.g. `auth` or `authorization`, `appointments`, `clients`, `services`, `business`, etc.

**Before reading any endpoint contract**, fetch the relevant YAML to get the authoritative, up-to-date schema. If the URL is not reachable, **stop and return an error**: the local backend is not running and the task cannot be completed safely without current API docs.

## Web target

**Before working on the web — anything in `apps/site/` or `apps/client/`, any `jsMain`/`jsTest` source set, `convention.kmm.web`, or the JS/npm build — read [`docs/web.md`](docs/web.md) (shared by both web apps), then [`apps/site/README.md`](apps/site/README.md) for the site or [`apps/client/README.md`](apps/client/README.md) for the client web app.** They hold the web design system, JS-runtime, site and client app guidelines and are not needed for mobile-only work. The rules below apply to every change to a shared module, because most of them also compile for JS:

- The JS target is opt-in, declared in `build-src/.../convention/KotlinConvention.kt`: `modulesWithWebTarget` (`:core`, `:core:domain`, `:core:data`, `:core:testFixtures`, `:core:presentation`, `:designsystem`, `:designsystem:testFixtures`, `:library:money`, `:library:notifications:api`, `:library:device:api`, `:library:device:impl`, `:library:credentials:api`, `:library:crashreporting:api`, `:library:cache:api`, `:library:cache:impl`, `:library:encryption:api`, `:library:files:api`, `:library:files:impl`, `:library:validation:api`, `:library:validation:impl`, `:library:permissions:api`, `:library:permissions:impl`, `:database:schema`, `:database:client`, `:feature:authorization:data`, `:feature:settings:data`, `:feature:appointments:data`, `:feature:business:data`, `:feature:services:data`, `:feature:employees:data`, `:feature:booking:data`, `:feature:authorization:presentation`, `:feature:dashboard:presentation`, `:feature:booking:presentation`, `:feature:settings:presentation`, `:shared:common`) plus every module ending in `:domain:api`, `:domain:impl` or `:data:source`. Modules that use platform UI stay Android/iOS only, except a presentation module whose ViewModels the client web app uses: its `commonMain` must compile for JS, its platform DI module gets a `jsMain` actual registering only the web screens' ViewModels and their state factories, and a web-only screen takes its own state factory interface (e.g. `ClientStateFactory`) so Android and iOS need no stub implementations. A presentation module with web screens only (e.g. `:feature:booking:presentation`) declares its Koin module in `jsMain` instead of an `expect` with empty Android/iOS actuals. Like `androidMain`, the module's `jsMain` holds the web screens (Compose HTML/Silk on `:designsystem`'s web components), their `Web*State` implementations and the web state factory, with each screen split the Android way (see `apps/client/README.md`): a public `FooDestination` and an internal, stateless `FooScreen(state)`, and the module's build script adds `KotlinPlatformType.js` to `composeCompiler.targetKotlinPlatforms` (the convention limits it to Android). The client app (`:client`) only hosts them: routing, page layout and Koin startup. To give another module a JS target, add it there and make sure its whole dependency graph has one.
- Every `expect` in a web-target module needs a `jsMain` actual (see `docs/web.md` for how they are built), and code in their `commonMain` must compile for JS. Run `./gradlew jsNodeTest` when you change a web-target module.
- Modules use only the default hierarchy (`androidMain`, `iosMain`, `jsMain`); do not add custom intermediate source sets such as `nonWeb`/`nonAndroid`. Platform-only code that Android and iOS share goes in commonMain when it compiles for every target (e.g. `FilePreferenceDataStoreProducer`, only bound in the Android/iOS DI actuals), otherwise behind a small `expect` with one actual per platform. The bundled SQLite driver is an `androidHostTest` dependency only (both apps ship SQLCipher, see below), so tests that open `BundledSQLiteDriver` live in `androidHostTest`, as does `CommonFileProviderTest`, which writes to the real disk through `FileSystem.SYSTEM` (Okio has no system file system on JS).
- iOS targets are `iosArm64` and `iosSimulatorArm64` only: Room 3, androidx SQLite 2.7 and DataStore 1.3 publish no `iosX64`, so Intel-Mac simulators are not supported.
- **Room 3** (`androidx.room3`, plugin `androidx.room3`, `room3 { schemaDirectory(...) }`): converters use `@ColumnTypeConverter`/`@ColumnTypeConverters`; `@Relation` takes arrays (`parentColumns = ["id"], entityColumns = ["businessId"]`); `Migration.migrate` is `suspend` and runs SQL through `androidx.sqlite.async.executeSQL`, the variant that also compiles for JS. `BusinessDatabase.create` and `ClientDatabase.create` are platform-neutral: the platform `getDatabaseBuilder()` sets the driver (`EncryptedSQLiteDriver` for `BusinessDatabase`, over Zetetic's `SQLCipherDriver` on Android and over `NativeSQLiteDriver` linked against SQLCipher on iOS, see **Encryption at rest** in `docs/database/README.md`; `WebWorkerSQLiteDriver` for `ClientDatabase` on JS). `:database:business` has no JS target. No iOS module may depend on `sqlite-bundled`: its unrenamed `sqlite3_*` symbols would take precedence over SQLCipher's. A module whose iOS binaries link `:database:business` applies the `convention.sqlite` plugin (`libs.plugins.convention.sqlite`, `build_src.sqlite`), which links SQLCipher into its iOS targets (and, on a JS target, serves the SQLite3 Multiple Ciphers WASM runtime, as in `:client`), and the SQLCipher version there must match the `SQLCipher.swift` package pinned in the Xcode project and the catalog's `sqlcipher-android`.
- Configuration on Demand stays off (`org.gradle.configureondemand=false`): Kotlin/JS does not support it, and with it on a single-module JS task configures only part of the npm workspace and fails the yarn lock check. Every build therefore configures every module, the iOS Xcode build included, so a build script must not require a CI-only file (keystores, `google-services.json`) at configuration time: `androidApp` reads `keystore.properties` (the dev and stage keys) only if it exists, reads `keystore.release.properties` (the prod key, created from a secret in the CI workflows that build prod) the same way, and leaves signing to fail at packaging. The Android flavors are `dev`, `stage` (`me.bookk.android.stage`, the staging server on `app.bookkme.app`) and `prod`, and the iOS targets are the same three (`me.bookk.ios.stage` for stage). The flavor alone picks the signing key, for debug and release builds alike: `dev` the `debug` signing config, `stage` the `stage` one, `prod` the `prod` one (`keystore/production.jks`).
- **App UI on the site is always real app UI.** A card, row, control or screen shown on the site as the app (landing pages, guides, mockups and design canvases included) must exist in the app and look as it does there: the same grouping, labels, order, value formats and controls. Never invent a card, merge sections from different places into one card, or restyle one to fit the layout: it misleads people about what they get. Prefer a real capture (see **Landing screenshots** and **Screenshots** in `apps/site/README.md`); where UI is drawn, copy it from the screen's source and use the app's own strings. The one exception: a drawn card may leave out a whole sentence of a row's hint that only helps someone using the app; never reword a hint, and never drop or change a row, label, value format or control. An idea the app has no card for is told in text, or with an illustration that cannot be taken for a screen.
- **Site icons are Google Material Icons only** (outlined, Apache 2.0, the set the Android app uses). Never hand-draw, generate or approximate an icon's SVG path, and never pull in an icon font or icon npm package. Add each icon as `apps/site/src/commonMain/moko-resources/images/material_<name>.svg` (or `designsystem/src/commonMain/moko-resources/images/` when a `:designsystem` web component draws it; those ship in the mobile apps' resources too), converted 1:1 from its `ImageVector` source in `androidx.compose.material:material-icons-extended`/`material-icons-core` (`icons/outlined/<Name>.kt`, one `<path>` per `materialPath` in a 24×24 viewBox), and draw it with `TintedIcon`/`IconTile` (see `apps/site/README.md`).
- `kotlin-js-store/yarn.lock` is committed. After changing Kotlin or any npm dependency, run `./gradlew kotlinUpgradeYarnLock --rerun` and commit the result.
- Mokkery must support the project's Kotlin version (see the compatibility table on mokkery.dev) or the JS test link step crashes.

## AI Agent Interaction Rules

- **Keep the local database ER diagrams current.** `docs/database/` documents the Room schema as Mermaid ER diagrams, one file per owning feature (`docs/database/<feature>.md`, indexed from `docs/database/README.md`), plus `overview.md` (real FKs vs logical references) and `preferences.md` (every `PreferenceProvider` bucket, its keys and whether logout clears it). Any change to an entity, relation, DAO write path, `AppDatabase` version/migration, prefs bucket/key, or `LogOutAction` binding must update the matching file (and the "What logout clears" table in `docs/database/README.md`) in the same change.
- **Keep the operation activity diagrams current.** `docs/operations/<feature>/<use-case>.md` holds one Mermaid flowchart per domain use case, indexed in `docs/operations/README.md`. Nodes carry the actual datasource calls, HTTP routes, backend error codes → domain `Error` mapping, Room/DataStore writes. Adding a use case, or changing an existing one's network calls, cache writes, error mapping or composed use cases, must add or update its diagram and its row in the README in the same change. Keep the README's "Use cases composed of other use cases" table in sync. Validate Mermaid syntax before committing — a diagram that fails to parse renders as an error block on GitHub.
- **Keep the site guides current.** The site's `/guides` describe the apps step by step (`apps/site/src/jsMain/kotlin/me/bookk/site/guides/`, one `Guide` per task in `*Guides.kt`, texts in the `site_guide_<slug>_*` strings; see **Guides** in `apps/site/README.md`). A change to the business app (Android/iOS) or the client app (the client web app / Telegram Mini App) that a guide describes must update that guide in the same change: screen and control names, where a control sits (the step's close-up, recaptured in every language and colour mode, see **Guides** in `apps/site/README.md`, or its sketch: tab, top bar, rows, buttons), steps, limits, permissions and who sees a control, error messages and what happens afterwards. Update the strings in all three site languages (`base`, `uk`, `pl`). Business app changes go into the business guides; client app changes go into the client guides (`/guides/clients`, `Client*Guides.kt`, `site_guide_client_<name>_*` strings). A new user-facing task gets a new guide, or say in the summary that it has none yet. Before finishing, `grep -rn` the site strings for the screen, control and message names you changed.
  - **A guide is one numbered list.** Opening the tab, finding the screen and doing the task are steps 1…n of the same list (`Guide.steps`, each a `GuideStep`). Never add a separate "where" section or a second list that starts again at 1.
  - **A step's close-up shows that step.** A step names its screenshot (`GuideStep.screen`): a crop of the real app showing only the part of the screen that step is about, with the control to tap ringed, in every language and colour mode. A new or reworded step, a moved control or a renamed label means a new capture in all six variants in the same change. A screen that cannot be captured keeps a drawn sketch. A step whose capture does not exist yet has no `screen` and shows as text only; a step never ships with a picture of a different step.
  - **Feature work keeps the screenshots current.** A feature that changes anything a guide's close-up shows (a label or string in any language, a control's position, a new row, switch or field on a captured screen, a colour) recaptures those crops in all six variants (en/uk/pl × light/dark) in the same change, with the scripts in `apps/site/tools/guide-screenshots/` (see its README: which section captures which screen, setup, how to add a section for a new step). Run the affected section, look at the crops with its `sheet.py`, and finish with `./gradlew :site:jsNodeTest`. A new screen or step that a guide describes gets its crop and a section in those scripts, not a hand-made screenshot.
  - **A tip goes under the step it belongs to.** If a tip is about what the user sees or has to choose at one step (a total that updates, a limit on a field, why a control is missing), it is that step's `note`. "Good to know" holds only what is about the whole task or its result. A tip is never shown in both places, and a step has at most one note: when it needs two, the step is doing too much and is split.
  - **The note for a control some roles do not see** goes under the step that shows that control, not at the end of the page.
  - **Guide texts stay real text.** Every instruction, tip and error message is a string on the page. Never put instruction text only inside a picture: screenshots are `aria-hidden` with an empty `alt`, and the page must read completely with images off.
  - **The index and chapter pages are built from the catalog.** A new guide appears in its chapter card and on its chapter page by being listed in `GuideCatalog` (with its path in `site.guidePaths`). A new chapter also needs a Material icon, a one-line description in all three site languages and its chapter path in `site.guidePaths`. The start path is the first chapter of each audience, so its order is the order a new user follows.
  - **Everyday tasks are hand-picked, at most six per audience** (`GuideCatalog.everydayTasks`). When a new guide describes something a user does every week, decide whether it replaces one of the six; do not grow the list.
  - **Search reads titles and summaries.** Write a guide's title as the task in the user's own words ("Reschedule an appointment") and put the words a user would type into its summary.
  - **No counted nouns in guide UI strings.** "10 guides" needs plural forms in Ukrainian and Polish; write the label and the number separately ("All guides (10)").
- **Use the newest screen as reference** (currently `BusinessPlugins`). Never copy from screens that pass `InitData` into state factories — that pattern is deprecated.
- **A "new screen" task is not done until both platforms are wired**: commonMain state/VM/destinations, Android state/screen/nav/DI/factory, iOS Kotlin DI accessor, Swift state/screen, Swift factory method, and navigation registration on both platforms.
- **Respect layer boundaries**: Ktor models, SQL, platform APIs stay in `data`; `presentation` only sees use cases and domain entities; ViewModels never touch data sources directly.
- **Minimize cross-feature domain dependencies in `presentation`**: a feature's `presentation` module should depend only on its own feature's `domain/api` (plus shared modules like `core`, `designsystem`). If a ViewModel needs behavior that actually lives in another feature's domain, do not add that other feature's `domain/api` as a dependency of `presentation` to call it directly. Instead add a wrapper use case to the owning feature's own `domain/api` (implemented in its `domain/impl`, which depends on the other feature's `domain/api` internally and maps its errors onto the wrapper's own `Error` type) — e.g. `business`'s `JoinBusiness` wraps `employees`'s `RedeemEmployeeInvitation` so `feature/business/presentation` never needs `feature.employees.domain.api` as a dependency.
- **UDF integrity**: UI reads only `State` interfaces; user actions flow through state callbacks set in `setup()`; navigation flows through `NavigationState.push(...)` and is observed at the edge (`ObserveNavigation` / `.handleNavigation`).
- **The mobile app works offline**: every Android/iOS screen must show its data without a network connection, read from the local database. A read use case exposes `flow()` (Room/prefs only) and `refresh()` (network, then save to Room); the ViewModel renders only what `flow()` emits, so data fetched once stays visible offline. A failed `refresh()` keeps the cached data on screen and shows its error beside it (inline, with pull to refresh to try again) instead of hiding the content or replacing it with a retry-only state. Never add a network-only read use case or a screen that waits for a request before showing its content. Only write requests to the backend (create, edit, delete) may fail offline; on success they save the returned data to the local database so observers update. Nothing is queued to be sent later.
- **Feature flags**: a feature hidden behind a server flag reads it as described in [`docs/feature-flags.md`](docs/feature-flags.md): through a use case of its own feature, off unless the stored value is `true`, never checked in a screen. Read it before adding, using or removing a flag.
- **Persistence**: use `library/cache` for scalar preferences, settings and sync metadata. Store structured domain models and collections in Room with explicit columns and migrations. Serializing such models as JSON in preferences is a code smell: it obscures the schema and makes backward-compatible evolution harder. Keep entity ↔ domain mapping in the feature data module. A bucket that holds credentials or tokens is opened with `preferenceProvider.getEncrypted(name)` (every value sealed with AES-GCM under the `preferences` key, see **Encryption at rest** in `docs/database/README.md`); other buckets use `get(name)`.
- **Prefs buckets are unique and opened once**: `PreferenceProvider.get(name)` backs each bucket with its own Jetpack DataStore file (`<name>.preferences_pb`), and DataStore throws `IllegalStateException` when two instances are active for the same file in one process. So:
  - Every bucket name is owned by exactly one class in the whole app. Name it after the owning datasource's entity (`appointment_requests_prefs`, `service_groups_prefs`), never just the feature — most features have several datasources. Before picking a name, `grep -rn 'preferenceProvider.get("' feature library` and make sure it is not taken.
  - Call `get(...)` exactly once, as a `private val preferences = preferenceProvider.get("...")` in a class registered with `single`/`singleOf`. Never call it per method, and never in a class registered with `factory`/`factoryOf`, since each instance would open another DataStore on the same file.
  - If a second class needs the same stored values, go through the owning datasource or a use case — never open the same bucket from two places.
- **No string literals in screens**: never hardcode user-visible strings in Compose/SwiftUI screen files. All strings must be defined in the feature's `moko-resources/base/strings.xml`, accessed in Kotlin via `FeatureRes.strings.key.desc()` and rendered in Compose with `.localized()` / in Swift with `.localized()`. Dynamic strings with runtime values use the `.format(vararg args)` extension (e.g. `AppointmentsRes.strings.appointments_create_subtotal.format(count)`).
- **Translations**: **before writing, changing or translating any user-visible string, read [`docs/translations.md`](docs/translations.md)** (voice, grammar and typography rules, the glossary every translation must follow, and the prompt to use when an AI or a subagent translates); a new term gets its glossary row in the same change. The app ships in English (`base`), Russian (`ru`), Ukrainian (`uk`) and Polish (`pl`). Every `moko-resources/base/strings.xml` has sibling `ru/`, `uk/` and `pl/` `strings.xml` files with exactly the same keys, placeholders (`%s`, `%1$d`) and `\n` breaks — adding, renaming, removing or rewording a base string must update all three in the same change. Values that are not language-dependent (ids, sample numbers/coordinates) are copied unchanged. Use typographic quotes («…» for ru/uk, „…” for pl) and the Ukrainian letter apostrophe `ʼ` (U+02BC) instead of `\'`. The supported locale list is **not** generated — AGP's `generateLocaleConfig` does not see moko resources in library modules — so adding or removing a language must update, besides the moko folders: `apps/androidApp/src/main/res/xml/locales_config.xml` (Android 13+ per-app language picker), `CFBundleLocalizations` in `apps/iosApp/iosApp/Info.plist` (iOS ignores moko `.lproj` folders for languages missing here) and `knownRegions` in `apps/iosApp/iosApp.xcodeproj/project.pbxproj`.
- **Data push handlers do local work only**: `DataPushHandler.handle` is synchronous and runs on the thread the push arrives on — the FCM worker thread on Android (about 20 s before the process may be killed, and messages queue behind it) and the main thread on iOS. Keep handlers to millisecond work: showing or cancelling a notification, a Room or prefs write. Never make a network call inside `handle`, and never add `runBlocking` to one (it blocks the iOS main thread and does not compile for JS). Data that a push makes stale is refreshed by the screen's own `refresh()` when it is next shown; when it must be fetched in the background, schedule platform background work (WorkManager on Android, `BGTaskScheduler` on iOS) instead. The one exception is a list that must update while the user is looking at the app: the handler may launch the use case's `refresh()` in the application scope, debounced, and return at once (see `AppointmentRequestCreatedPushHandler`). It is best effort: the system may stop the process before it finishes, so the screen still refreshes on its own.
- **Simplify long methods**: keep methods short and focused on one responsibility. Split long methods into clearly named helpers for distinct work such as mapping items, choosing display text, and applying screen state. Simplify the logic rather than adding layers or trivial forwarding helpers only to reduce line count.
- **Classes read top to bottom**: a class (use cases first of all) reads like a story from its entry points down. Order members as constructor, public/`override` members in the order of the interface, then each private helper below its first caller, in the order the callers use them, with the companion object last and top-level private functions after the class. A public method lists its steps, each a single line: a guard (`if (...) return`) first, a blank line, then the work, e.g. `refresh` = `now` → `if (!force && isFresh(...)) return` → `val counts = fetch(...)` → `save(...)`. A step that needs more than one line (a throttle check, a call wrapped in `runSuspendCatching` with its error mapping, a mapping) becomes a named private helper below, so a public method never mixes a decision, a network call with its error mapping and a write in one block. See `GetAnalyticsClientCountsImpl`.
- **The product name is `bookkme`, never `bookk`**: every new string, identifier in a string, file name, channel/worker/VFS name, temp-directory prefix, CSS variable prefix, prefs or channel key and doc text uses `bookkme` (`BookkMe` in prose). The `me.bookk` package, the `Bookk` Gradle root project and older strings that still say `bookk` are legacy: do not copy them as a pattern. Persisted names users already have on disk (database files, prefs buckets) are only renamed with a migration.
- **Never comment code**: do not add `//`, `/* */`, or `/** KDoc */` comments to Kotlin or Swift source. Code must be self-explanatory through clear naming, small functions, and the existing architectural patterns — if a piece of logic needs a comment to be understood, restructure or rename it instead. This applies to new code and to edits of existing code; do not add comments to files you touch even to explain a change. Pre-existing comments in files you edit may be left as-is unless the user asks for them to be removed.
- **Block bodies with `return`, not `=` expression bodies**: write Kotlin functions as `fun x(): T { return ... }`. Do not write `fun x(): T = a.b().c()` or `override fun flow(): Flow<T> =` followed by an operator chain. The only allowed expression body is a function whose whole body is a single call that takes a trailing lambda, e.g. ``fun `test name`() = runUnitTest { ... }``, `override suspend fun x() = mapExceptions { ... }`, `fun <T> Flow<T>.y(): Flow<T> = flow { ... }`. Apply this to new code and to functions you rewrite; do not mass-reformat untouched code.
- **Haptic feedback on create/edit/delete**: every ViewModel action that creates, edits or deletes an entity must add `PresentationNotification.SuccessHaptic` to the screen's notifications in `launch`'s `onComplete` (never in `onStart` or `onError`). It is rendered by the existing notification handlers (`UINotification.kt` on Android, `NotificationHandler.swift` on iOS) — never call `LocalHapticFeedback`/`.sensoryFeedback` from a screen for these actions. A success `GlobalMessage` does not vibrate on either platform, so add `SuccessHaptic` alongside it. Cover it in the ViewModel test with a "plays success haptic when X" test and a "does not play success haptic when X fails" test (see `AddServiceViewModelTest`).
- **Icons in state are `ImageDesc`, system icons are `ImageDesc.<icon>`**: every icon a ViewModel puts on state (`ButtonState.icon`/`endIcon`, `TextFieldState.startIcon`/`endIcon`, `AppBarActionState.icon`, `appBar.action(icon = …)`, a list item's icon) is a moko `ImageDesc`. For a system icon use the `ImageDesc.<icon>` extensions from `me.bookk.designsystem.resources.icon` (`ImageDesc.chevronRight`, `ImageDesc.add`, `ImageDesc.delete`, …, each a `SystemImageDesc(SystemIcon.X)`): iOS draws it as an SF Symbol (`SystemIcon.sfSymbolName`, iosMain), Android as an outlined Material `ImageVector` (`SystemIcon.imageVector`, androidMain) and the web as the matching `material_*.svg` (`SystemIcon.image`, jsMain). Each mapping is an exhaustive `when`, so a new `SystemIcon` entry must be mapped on all three platforms (with its web SVG converted 1:1 like the site icons below) before it compiles. Brand marks and illustrations keep their moko resource through `ImageResource.asImageDesc()`. Draw a state icon with `ImageDesc.painter()` (Android), `Image(desc:)` (iOS, `UIExtensions.swift`) or `TintedIcon`/`IconTile` (web, which also take an `ImageDesc`); never branch on the icon in a screen. Pick SF Symbols that follow iOS conventions (e.g. `hand.raised` for privacy), not a copy of the Material glyph. `EmptyState.image` stays an `ImageResource` (an illustration the empty views ignore). Icons a screen picks itself (`Icons.Outlined.*` in Compose, `Image(systemName:)` in SwiftUI) are already native and stay in the screen. ViewModel tests compare icons by value: `assertEquals(ImageDesc.add, action.icon)`.
- **No color resolution in screens**: when a state field needs a status-dependent color (a pill, a label, an icon tint), put a `me.bookk.designsystem.resources.color.ColorToken` on the state/item, computed in the ViewModel (or a `private fun <DomainEnum>.color(): ColorToken` beside the state, e.g. `AppointmentDetailsState.kt`'s `UIAppointmentStatus`) — never branch on the domain enum inside the Compose screen or SwiftUI view to pick a `Color`. Resolve the token to a themed color with the existing mapping only: `ColorToken.themed` (`@Composable` property, `me.bookk.designsystem.resources.color.ColorResolver.kt`) on Android, `ColorToken.color` (`apps/iosApp/iosApp/DesignSystem/Colors+DesignColor.swift`) on iOS. Do not write a new per-screen `when`/`switch` over `ColorToken`.

## Design System – Screen Building Blocks

Use this section to map a screenshot or wireframe to concrete components and state types.

### Screen Shell

```
┌─────────────────────────────────┐
│ ←   Title                [Act] │  AppTopBar (TopBarSize.SMALL)
├─────────────────────────────────┤
│ content                         │  Scaffold { paddingValues -> ... }
└─────────────────────────────────┘

┌─────────────────────────────────┐
│ ←                        [Act] │
│ Large Title                     │  AppTopBar (TopBarSize.LARGE)
│ subtitle text                   │
├─────────────────────────────────┤
│ content                         │  Scaffold { paddingValues -> ... }
└─────────────────────────────────┘
```

- `AppTopBar(state)` — back arrow from `state.onBackClick`; action buttons (icon or text) from `state.actions`; `TopBarSize.SMALL` = `CenterAlignedTopAppBar`, `LARGE` = `MediumTopAppBar` + optional subtitle below.
- `HidingAppBarScaffold(topBar = { AppTopBar(state) }) { paddingValues -> ... }` (Android) — hides the whole top bar, either size, while the content scrolls down and reveals it on any scroll up, before pull to refresh starts; use it for long scrolling screens with no action in the bar that must stay visible (e.g. analytics).
- Standard content: `Column(Modifier.verticalScroll(...).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp))`.

### Input Fields

```
 Label text                        ← Header (section label above a group)
┌─────────────────────────────────┐
│ placeholder / value             │  TextField(state)
└─────────────────────────────────┘
  supporting / error text

┌────────────────────────── [🔒] ─┐
│ ••••••••                        │  SecureTextField(state)  (password toggle on right)
└─────────────────────────────────┘

┌──────────────────────── [▾] ────┐
│ picked value or placeholder     │  SingleSelectField<T>(state)  type=BOTTOM_SHEET  (chevron-down icon)
└─────────────────────────────────┘

┌──────────────────────── [›] ────┐
│ picked value or placeholder     │  SingleSelectField<T>(state)  type=SCREEN  (chevron-right → opens screen)
└─────────────────────────────────┘

┌─────────────────────────────────┐
│ picked date                     │  DatePickerField(state)  (tap → material date picker dialog)
└─────────────────────────────────┘

┌─────────────────────────────────┐
│ picked time                     │  TimePickerField(state)  (tap → time picker dialog)
└─────────────────────────────────┘
```

`TextField` state keys: `label`, `placeholder`, `text`, `suffix`, `startIcon`, `endIcon`, `supportingTextRes`, `validationState` (`DEFAULT`/`WARNING`/`ERROR`), `inputType` (`TEXT`/`DIGIT`/`DECIMAL`/`PHONE`/`EMAIL`/`ASCII`/`PASSWORD`), `isValid`, `enabled`, `readOnly`, `maxLength`, `onTextChanged`.

### Multi-item Picker

```
 Section Header
╔═════════════════════════════════╗
║ Selected Item 1           [–]  ║  AppCard wrapping the list
║─────────────────────────────────║
║ Selected Item 2           [–]  ║
║─────────────────────────────────║
║ + Add item                      ║  TextButton (active color, visible when isEditable)
╚═════════════════════════════════╝
```

Two variants:
- `CustomMultiSelectPicker<T>(state, pickerContent = { /* e.g. SelectorBottomSheet */ }) { item, onRemove -> }` — `state.addItemButton` drives the add button; tapping it sets `state.isPickerVisible = true`; the `pickerContent` lambda is shown when `isPickerVisible`; item lambda renders each row inside the `AppCard`. Use when items come from a source screen or custom picker.
- `QuantitySelectPicker<T>(state) { item, onRemove -> }` — manages its own `SelectorBottomSheet` using `state.options`; the add button label comes from `state.addItemText`. Use when options are loaded into state directly. `selectedItems` holds `PickedItem<T>` states (`item`, mutable `quantity`), which each platform implements with its own observable field and the picker state creates through `createPickedItem(item, quantity)`; never build the selection list by hand. With `isQuantityEditable` each picked row gets a `QuantityStepper` (− count +) in place of the remove action (`onRemove` is then `null`), calling `onQuantityIncreaseRequested`/`onQuantityDecreaseRequested`. ViewModels change the selection only through the commonMain state helpers: `increaseQuantity(item)`/`decreaseQuantity(item)` change the row's quantity in place and touch the list only to add an item or remove it at 0, `pick(items)`/`unpick(items)` add (quantity 1) or remove items, `replacePicked(items)` resets the selection, and `quantityOf(item)` reads it. On the web, `QuantitySelectList(state) { option -> }` lists every option inline with an add button or a stepper.

### Toggle / Selection

```
Label text                  [ ● ]   StateSwitch(state, onCheckedChange)  (green when on)

[✓] Label text                      CheckBox(state)
    supporting / error text

 Label text                  [✓]    CheckBoxSelector(state)  (check icon appears on right when selected)

 Label text               ●         RadioButton(state)  (circle on right; selected = filled dot)
```

### Grouped Settings Rows

```
 Group title                        RowGroup(rows = listOf({ SwitchRow(a) }, { SingleSelectRow(b) }), title, footer)
╔═════════════════════════════════╗
║ Label                    [ ● ]  ║  SwitchRow(BooleanState)
║ hint text                       ║
║─────────────────────────────────║
║ Label            picked value ▾ ║  SingleSelectRow(SingleSelectFieldState)
║ hint text                       ║
║─────────────────────────────────║
║ Label                    10 min ║  TextFieldRow(TextFieldState)
║ hint text                       ║
╚═════════════════════════════════╝
```

Related settings share one card, and each row shows its own `supportingTextRes` under the label instead of a footer per setting. `SwitchGroup(switches, title, footer)` is a `RowGroup` of switches only. On iOS the group is one `Section`: `StateSwitch`, `SingleSelectField(state, showsHint: true)` with `.textFieldStyle(.inListTrailing)`, and a `StateTextField` over a `RowHint`. See `AppointmentSettingsScreen` on both platforms.

### Read-only Display

```
 Section Title                      Header(text)  — titleMedium, header color, h-padding 16dp

 title label (secondary)
 value text (primary)               InfoSection(InfoLine)  — optionally clickable; HorizontalDivider below
 ─────────────────────────

 [▣] Row label              ›       SectionItem(text, onClick, icon = null)  — 56dp row, chevron-right, optional leading
                                       ImageDesc icon (secondaryText, iconColor to override); iOS `IconLabel(text, icon:)`

 ████░░░░░░░░░░░░░░░        AnimatedLinearProgress(progress: Float 0..1)  — 4dp bar

─────────────────────────────────
 [🗑] Alert text…         Action     AlertStrip(text, action: ButtonState, icon)  — full-width 44dp strip, opaque 12% error
─────────────────────────────────      tint, one ellipsized line, bold error action (spinner while loading); iOS
                                       `AlertStrip(text:action:icon:)`, web `AlertStrip` + `BottomStripLayout`

╭─────────────────────────────────╮
│ (i) Optional title              │  InfoNote(text, title = null)  — informational text block:
│     Informational text          │    actionText info icon, actionText 20% tint background,
╰─────────────────────────────────╯    large shape; iOS `InfoNote(text:title:)` (clear list row), web `InfoNote(text, title)`
                                       Inside a list card: limit the text with `maxLines` (iOS `lineLimit:`)
```

### Lists

```
  [loading bar]                      List(state) when isInitialLoading
  item row                           List(state) { item -> } — LazyColumn; auto shows EmptyStateView
  item row
  ...
```

- `PullToRefresh(state) { List(...) }` — pull-to-refresh wrapper; `state.isRefreshing`, `state.onRefresh`.
- `EmptyStateView(state)` — centered illustration + label; used automatically inside `List` when `state.emptyState != null`.

### Cards

```
╔═════════════════════════════════╗
║  arbitrary content              ║  AppCard { content }  — elevated bg, drop shadow, medium shape
╚═════════════════════════════════╝
```

### Overlays

**Bottom sheet (generic):**
```
▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓
╔═════════════════════════════════╗
║ Optional Sheet Title            ║  DesignSystemBottomSheet(sheetState, title) { content }
║  content items 16dp apart       ║
╚═════════════════════════════════╝
```

**Selector bottom sheet:**
```
╔═════════════════════════════════╗
║ Picker Title                    ║  SelectorBottomSheet<T>(sheetState, title, data, ...)
║ ┌─────────────────────────────┐ ║
║ │ [icon] Option 1         [✓] │ ║  StandardSelectorItem  (56dp, check on right if selected)
║ └─────────────────────────────┘ ║
║ ┌─────────────────────────────┐ ║
║ │ [icon] Option 2             │ ║
║ └─────────────────────────────┘ ║
║ ╔═════════════════════════════╗ ║  ActionButton (only when requireConfirmation = true)
║ ║      Continue               ║ ║
║ ╚═════════════════════════════╝ ║
╚═════════════════════════════════╝
```

`StandardElevatedSelectorItem` — same but 72dp, `ElevatedCard`.

**Dialog:**
```
     ╔══════════════════════╗
     ║ Title (headlineSmall)║  AppDialog(title, subtitle, buttonDescriptors, onDismiss)
     ║ subtitle body text   ║    max width 312dp
     ║ [optional content]   ║
     ║        [Cancel] [OK] ║  buttons: ActionType.CANCEL / NEGATIVE / POSITIVE
     ╚══════════════════════╝
```

`AppDialogContainer` / `AppDialogScreenContainer` — bare Card wrappers for custom dialog layouts.

### Buttons

```
╔═════════════════════════════════╗  ActionButton(state)  — filled, buttonActive bg, min 48dp
║           Label                 ║
╚═════════════════════════════════╝

           Label                     TextButton(state)  — transparent bg, actionText color

  ○  ◉  (loading spinner)            Both: state.isLoading replaces text with CircularProgressIndicator
```

### Typography Quick Reference

| Style | Usage |
|---|---|
| `headlineLarge` | Large app bar title |
| `headlineSmall` | Dialog title |
| `titleMedium` | Section header, SectionItem row, strong inline label, button label (`ActionButton` SemiBold; `StateTextButton`, `AlignStartTextButton` and app-bar text actions Medium) |
| `titleSmall` | CustomMultiSelectPicker "add" button |
| `bodyLarge` | Body text, text field value |
| `bodyMedium` | Dialog subtitle, subtitles |
| `bodySmall` | Field supporting text, app bar subtitle |
| `labelMedium` / `labelSmall` | Small labels, validation messages |

Sizes and weights are Material 3's; `AppTypography` (`designsystem` `theme/typography`) sets the letter spacing of every `body*` and `label*` style to 0.

Color modifiers: `.primary()` = `primaryText`, `.secondary()` = `secondaryText`, `.active()` = `actionText`, `.error()` = `error`.

### Color Tokens (`LocalColors.current`)

| Token | Role |
|---|---|
| `background` | Screen & top bar background |
| `elevated` | Card / text field container |
| `primaryText` | Main readable text |
| `secondaryText` | Hints, labels, trailing icons |
| `actionText` | Tappable text, focus/active accent |
| `header` | `Header` component text |
| `divider` | Thin separator lines |
| `success` | Switch checked track |
| `error` | Error state, negative action |
| `buttonActive` / `buttonInactive` | `ActionButton` enabled / disabled bg |
| `hintText` | TextField placeholder |

### State Interfaces Cheat-Sheet (commonMain)

| Interface | Key fields |
|---|---|
| `AppBarState` | `title`, `subtitle`, `onBackClick`, `size: TopBarSize`, `actions: ListState<AppBarActionState>`, `createAction()` — build actions with `appBar.action(contentDescription, icon, type, onClick)` and keep a reference to toggle them |
| `AppBarActionState` | `icon` (`ImageDesc?`), `contentDescription`, `type: ActionType`, `isEnabled`, `isLoading`, `isVisible`, `onClick`; `startLoading()` / `stopLoading()` like `ButtonState` |
| `ButtonState` | `icon`, `endIcon` (`ImageDesc?`), `text`, `isEnabled`, `isLoading`, `onClick` |
| `TextFieldState` | `label`, `placeholder`, `text`, `suffix`, `startIcon`, `endIcon` (`ImageDesc?`), `supportingTextRes`, `validationState`, `inputType`, `isValid`, `enabled`, `readOnly`, `maxLength`, `onTextChanged` |
| `SingleSelectFieldState<T>` | `textField`, `options`, `selectedItem`, `onItemPicked`, `pickerTitle`, `pickerType`, `isPickerVisible`, `requiresConfirmation` (default `false`: a tap picks and closes the sheet on both platforms; `true` adds a Continue button). Multi-select sheets always confirm. `SingleSelectField` opens its picker by setting `isPickerVisible`; a screen that opens the picker from elsewhere (e.g. a `FilterChip`) sets it from the ViewModel and presents it with `PickerBottomSheet(state)` (Android) / `.singleSelectPicker(state)` (iOS), which close it after a pick or dismiss |
| `CustomMultiSelectPickerState<T>` | `pickerTitle`, `placeholder`, `selectedItems`, `onItemsPicked`, `onItemsRemoveRequested`, `addItemButton: ButtonState`, `isEditable`, `isPickerVisible` |
| `QuantitySelectPickerState<T>` | `pickerTitle`, `options`, `selectedItems: List<PickedItem<T>>` (`item`, mutable `quantity`), `isFirstPickHappened` (set by the first `replaceSelected`, the prefill included: prefill a selection only while it is `false` and only with a non-empty list), `createPickedItem(item, quantity)`, `onItemsPicked`, `onItemsRemoveRequested`, `onQuantityIncreaseRequested`, `onQuantityDecreaseRequested`, `addItemText`, `isEditable`, `isQuantityEditable` |
| `DatePickerFieldState` | `textField: TextFieldState`, `datePicker: DatePickerState` |
| `DatePickerState` | `isDatePickerVisible`, `pickedDate: LocalDate?`, `minDate`, `maxDate`, `onDatePicked` |
| `TimePickerFieldState` | `textField: TextFieldState`, `timePicker: TimePickerState` |
| `TimePickerState` | `isTimePickerVisible`, `pickedTime: LocalTime?`, `minTime`, `maxTime`, `onTimePicked` |
| `DateRangePickerState` | `title`, `isPickerVisible`, `startDate: DatePickerFieldState`, `endDate: DatePickerFieldState`, `onDateRangeSelected` — `DateRangePicker(state)` (Android) / `.dateRangePicker(state)` (iOS) present it while `isPickerVisible` and clear the flag on dismiss or select; `DateRangePickerSheet` / `DateRangePicker(state:onDismiss:)` is the bare content for hosts that own the sheet (e.g. `CustomMultiSelectPicker`) |
| `FilterChipState` | `text`, `isApplied`, `onClick`, `onClear` — `FilterChip(state)` inside `FilterChipRow { }` (Android, iOS); an applied chip shows ✕ calling `onClear` |
| `MultiSelectPickerState<T>` | `pickerTitle`, `options`, `selectedItems`, `onItemToggled`, `applyButton`, `resetButton`, `isPickerVisible`, `replaceOptions`, `replaceSelected` — a sheet of check-marked options whose selection stays in the state until Apply; toggle with the commonMain `toggle(item)` helper. Presented while `isPickerVisible` by `MultiSelectPickerSheet(state)` (Android) / `.multiSelectPicker(state)` (iOS); a dismiss clears the flag, Apply is the ViewModel's to close |
| `PickerOptionsState<T>` / `PickerSelectionState<T>` | `options` + `replaceOptions(options)` / `selectedItems` + `replaceSelected(items)` — the single declaration of these members for every picker state; a new picker extends them instead of redeclaring the methods, otherwise the ObjC export renames the Swift labels (`options_`, `options__`) |
| `DateTimePickerState` | `isDatePickerVisible`, `pickedDate: LocalDateTime?`, `minDate`, `maxDate`, `onDatePicked` |
| `MoneyFieldState` | `currentValue: Money`, `textState: TextFieldState`, `currency: TextIcon?` |
| `BooleanState` | `text`, `isEnabled`, `isChecked`, `isValid`, `validationState`, `supportingTextRes`, `onCheckedChange` — used for both `StateSwitch` and `CheckBox`/`CheckBoxSelector` |
| `RadioButtonState` | `text`, `isSelected`, `isEnabled`, `onClick` |
| `ListState<T>` | `items`, `isInitialLoading`, `emptyState`, `loadMore` |
| `RefreshState` | `isRefreshing`, `onRefresh` |
| `InfoLine` | `id: String`, `title: StringDesc`, `value: StringDesc`, `onClick?`, `showsChevron` (trailing chevron for a line that opens another screen) |
| `OptionalInfoLine` | `title: StringDesc`, `value: StringDesc?`, `onClick?` (auto-generates `id`) |
| `EmptyState` | `image: ImageResource`, `label: StringDesc`, `refreshAction: (() -> Unit)?` |
| `WeekPages<T>` | `previous: List<T>?` (null = can't go there), `current`, `next: List<T>?` — rendered by `WeekPager(weeks, onPreviousWeek, onNextWeek) { week -> }` (Android, iOS, web), which follows a horizontal swipe and calls the callback once it has slid to the neighbour; the swipe math is the shared `WeekSwipe` |


# Testing Rules

These rules govern how you write and maintain tests in this mobile repository (KMM shared layer, Jetpack Compose on Android, SwiftUI on iOS). They are non-negotiable unless I explicitly tell you to deviate for a specific task.

**Scope:** We test **logic only**. There is no UI testing in this repo for now — no Compose `composeTestRule`/Robolectric, no XCUITest/ViewInspector, no snapshot tests. Do not add UI, instrumentation, or snapshot tests, and do not add their dependencies. If a piece of behavior feels like it needs a UI test to verify, that is a signal the logic should be moved into a testable layer (see §2) — move it, don't test the UI.

## 1. Test-Driven Development (default workflow)

Implement every feature and bug fix using strict TDD:

1. **Red** — Write a failing test that captures the expected behavior. Show the failing output (or name the assertion that fails) before writing implementation.
2. **Green** — Write the minimum production code needed to make the test pass.
3. **Refactor** — Improve implementation and tests while all tests stay green.

Hard rules:
- Never write production code without a failing test that demands it.
- One behavior per test. Tests are named for the behavior they assert (`returns X when Y`), not for the method they call.
- After each step, run the relevant suite and confirm the expected pass/fail state before continuing.
- For a bug fix, first write a test that reproduces the bug (red), then fix it (green). The reproduction test is the proof.

## 2. What to test — logic only

All testable behavior lives below the UI. Push decision-making out of composables/views into state holders and the shared layer, then test it there.

**Always unit test:**
- **Every use case implementation, by default.** Each `<Name>Impl` in `domain/impl` gets a `<Name>ImplTest.kt` as part of creating or changing it — not something the user needs to ask for separately. See `## Use Case (operation) Creation` for where the test file lives.
- Business/domain logic in the KMM shared layer.
- State holders / ViewModels / presenters: given events/input, assert emitted state. Test the state object, never the view that renders it.
- Pure functions: validation, mapping, formatting, locale-aware logic (Polish formatting, currency, first-day-of-week, `IOSTextFieldState`/validation), date/time math with `kotlinx-datetime`.

**Never test (out of scope):**
- Anything that requires rendering, a UI test runtime, or a device/simulator: composables, SwiftUI views, navigation wiring, layout, visual appearance.
- Trivial mappers or one-line passthroughs with no logic.
- Framework behavior, language features, or third-party libraries.

**Guiding principle:** the view is a thin projection of state. A composable or SwiftUI view should contain no logic worth testing. If you can't fully verify a feature through state-holder and shared-layer tests, the architecture is wrong for this feature — refactor logic downward (ideally into `commonMain`) until it is testable without the UI.

## 3. Test quality

- **Behavior, not implementation.** Assert observable outcomes (returned values, emitted state, side effects), never private internals. Tests must survive refactors that preserve behavior.
- **Deterministic.** No reliance on wall-clock time, real network, random seeds, or test execution order. Inject clocks/dispatchers; use fakes.
- **Cover the edges.** Happy path + boundaries + failure modes (empty, null, invalid input, error states, concurrency where relevant). A feature isn't done until its failure cases are tested.
- **Arrange–Act–Assert** structure, with a clear single act per test.
- **Prefer fakes over mocks.** Mock only at true external boundaries (e.g. the network client). Don't assert on mock call sequences as a proxy for behavior.
- **No assertion-free tests, no tests that can't fail, no `assertTrue(true)` placeholders.** If you can't make it fail meaningfully, don't write it.

## 4. KMM / coroutines specifics

- Put tests in `commonTest`; only drop to `androidUnitTest` / `iosTest` source sets for `expect/actual` or platform-specific APIs.
- Use `runUnitTest` and `TestDispatcher` / `StandardTestDispatcher` for coroutine code; never `Thread.sleep` or real delays.
- Inject `Clock` and `Dispatchers` rather than calling `Clock.System.now()` or `Dispatchers.Default` directly, so tests stay deterministic.
- For concurrency primitives (`Mutex`, `atomicfu`), write a test that would fail under the unsynchronized version.
- When testing `expect/actual` (e.g. currency retrieval, locale first-day-of-week), assert the shared contract in `commonTest` and cover platform divergence in the platform source set.
- Keep `commonTest` fast and runnable on the JVM; these are plain unit tests, not instrumented ones.

## 5. Process rules for you (the agent)

- Run the relevant suite before declaring a task done, and report the result. Default to the affected source set during the loop; reserve the full `commonTest` run for a final check.
- If a requirement is ambiguous, encode your assumption as a test and state the assumption explicitly in your summary.
- Never delete, skip (`@Ignore` / `xit`), or weaken a failing test to make the suite green. If a test is genuinely wrong, explain why and propose the change before acting.
- Don't pad coverage with low-value tests to hit a number. Coverage is a side effect of testing real behavior, not a target.
- Do not introduce UI/instrumentation/snapshot test tooling or dependencies. If you believe a UI test is genuinely warranted, stop and raise it with me instead of adding one.
- When you add a feature, list which tests you added and what each one protects.

## 6. Platform-specific test setup (KMM unit tests)

**Test dispatcher boilerplate** — every test class that has suspend code needs:
```kotlin
private val testDispatcher = UnconfinedTestDispatcher()
@BeforeTest fun setUp() { Dispatchers.setMain(testDispatcher) }
@AfterTest fun tearDown() { Dispatchers.resetMain() }
```

**Fixture pattern** — use `private class Fixture { val dep = mock<Dep>(); val sut = Impl(dep) }` so a fresh SUT and fresh mocks are created for every test. Never share state between tests. Instantiate it as `val fixture = Fixture()` — never `val f = Fixture()`, `val fixture = Fixture()`, or any other name. Inside the body, the system under test is `fixture.sut(...)` and mocks are `fixture.dep`.

**Mocking library** — use **Mokkery** (`dev.mokkery`), a KMP compiler-plugin-based mock framework. Key API:
- `mock<T>()` — strict mock (throws on unstubbed calls); `mock<T>(MockMode.autofill)` for a relaxed placeholder
- `everySuspend { mock.suspendFn(any()) } returns value` — stub suspend functions
- `everySuspend { mock.suspendFn(any()) } returns Unit` — stub void suspend (replaces `coJustRun`)
- `everySuspend { mock.suspendFn(any()) } throws error` — stub suspend throws
- `every { mock.fn(any()) } returns value` — stub non-suspend functions (e.g. Flow-returning)
- `verifySuspend { mock.suspendFn(args) }` — verify suspend call
- `verifySuspend(VerifyMode.exactly(n)) { mock.suspendFn(args) }` — exact call count
- `verifySuspend(VerifyMode.order) { mock.fn1(a); mock.fn2(b) }` — ordered call sequence
- `any()` — any-argument matcher (from `dev.mokkery.matcher`)
- `matches({ "desc" }) { predicate }` — predicate matcher (replaces MockK's `match {}`)

**Fixture files** — when multiple test classes in a module share the same stub helpers, extract them into an `internal` top-level file (e.g. `AppointmentTestFixtures.kt`, `ServiceTestFixtures.kt`, `BusinessTestFixtures.kt`) in the `commonTest` source set at the module's root package. Sub-package test files import via `import me.bookk.feature.<name>.domain.impl.stubX`.

**Given/When/Then** — every `@Test` function **must** use `runUnitTest` (from `me.bookk.core.test`) and call `given()`, `whenn()`, and `then()` as structural markers. `runUnitTest` enforces their presence at runtime. The three markers divide the test body into: setup & mock-stubbing (`given`), the single action under test (`whenn`), and assertions & verifications (`then`). Example:
```kotlin
@Test
fun `returns created business`() = runUnitTest {
    given()
    val fixture = Fixture()
    everySuspend { fixture.dataSource.createBusiness(any(), any(), any()) } returns stubBusiness()

    whenn()
    val result = fixture.sut("My Salon")

    then()
    assertEquals(stubBusiness(), result)
}
```
Import: `import me.bookk.core.test.given`, `import me.bookk.core.test.whenn`, `import me.bookk.core.test.then`, `import me.bookk.core.test.runUnitTest`. The `testFixtures` of `:core` are added to `commonTest` by the convention plugin automatically.

**`invoke()` as operator** — some use case interfaces declare `suspend fun invoke(...)` without the `operator` modifier. These cannot be called with `fixture.sut(args)` shorthand; use `fixture.sut.invoke(args)` in tests.

**`PassKeyManager.Error.Unknown` constructor** — takes a required `cause: Throwable?` parameter. Throw it in tests as `PassKeyManager.Error.Unknown(null)`.


**ViewModel tests** — every ViewModel has a `<Name>ViewModelTest.kt` in its presentation module's `commonTest` (run with `./gradlew :feature:<name>:presentation:testAndroidHostTest`); a new ViewModel gets one in the same change. Shared tooling lives in `:designsystem:testFixtures` (`me.bookk.designsystem.test`), added to each presentation module's `commonTest` next to `:core:testFixtures`:
- `ViewModelTestDispatchers` — `install()` in `@BeforeTest` / `uninstall()` in `@AfterTest`; sets `Dispatchers.Main` and swaps `DispatcherProvider.main/io/default` to one `UnconfinedTestDispatcher`, so `launch`, `observe()` and `loadList` run synchronously. Never use `Dispatchers.Default`/`IO` directly in a ViewModel — it escapes the swap.
- `Fake*State` for every design-system state (`FakeTextFieldState.type(text)` sets text and fires `onTextChanged`; `FakeSingleSelectFieldState.pick(item)` fires `onItemPicked`), plus a per-feature `Fake<Feature>StateFactory` in the module's `commonTest` root.
- `FakeErrorMapper` records `mappedErrors`; assert with `assertMappedSingle(TestException::class)` — compare by type, not instance (coroutine stack-trace recovery re-creates the exception). `PresentationNotificationState.assertSingle<T>()`, `PresentationNotification.Message.tap(ActionType)` for dialog buttons, `FakeDateLocalizer` (formats with `toString()`).
- A flow that always throws makes `onError`'s backoff retry loop forever under `runTest`'s virtual time — use `failOnceThenSuspend()` to test the `onError` path.
- Presentation modules include Android resources in host tests (`KotlinConvention.hasAndroidResourcesInHostTests`), so moko `FeatureRes.strings.*` resolve; compare `StringDesc`s by value (`"x".desc()`, `Res.strings.key.format(n)`).

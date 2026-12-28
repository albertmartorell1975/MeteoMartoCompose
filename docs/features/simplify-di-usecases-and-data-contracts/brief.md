# Feature Brief: simplify-di-usecases-and-data-contracts

## Goal & Expected User-Visible Behavior
Slice 2 of the approved 3-slice codebase simplification sequence: remove dead UseCase, Repository, DataSource, and Room DAO methods (zero Room schema changes), collapse trivial single-use `*Interactors` bags and redundant Hilt `@Provides`/`@Binds` modules, and collapse single-implementation `SavedState*Store` abstractions while preserving 100% runtime behavior and Process Death restoration.

## Technical Context & Constraints
- Delete `IsCurrentCityFavoriteUseCase` and dead `isCurrentCityFavorite` / `loadCurrentCity` / `cleanTable` / `addCity` / `updateCity` / `makeAllCitiesAsNotJustAdded` / `UserDao.{getUserByEmail,getAll,updateUser}` methods; make `CityRoomDataSource.isEmpty()` `private`.
- Collapse `SplashInteractors` + `SplashModule`, `LoginInteractors` + `ValidateLoginUseCase` + `LoginModule`, and `SignUpInteractors` + `RegisterModule`; inject UseCases directly into `MainViewModel`, `LoginViewModel`, and `SignUpViewModel`.
- Add `@Inject constructor()` to `APIKeyInterceptor` and delete `@Provides fun providesApiKeyInterceptor()` in `AppProvideModule`.
- Rename `LocationLocalServerDataImpl.kt` -> `LocationRoomDataImpl.kt`.
- Collapse `PendingFavoriteDeleteStore` + `SavedStatePendingFavoriteDeleteStore` + `FavoritesViewModelBindingModule` into direct `SavedStateHandle` injection in `FavoritesViewModel`, and collapse `AuthEmailDraftStore` + `AuthViewModelBindingModule` into concrete `@Inject` `SavedStateAuthEmailDraftStore`.
- Preserve `CityWeatherInteractors`, Room v5 schema/migrations, `CONSTRAINTS.md` invariants, and all pure JVM tests (including Process Death restoration).

## Key Verification Expectations
- `node .agents/skills/workflow-validator/scripts/static-audit.mjs --base feature/simplify-di-usecases-and-data-contracts`
- `./gradlew testPreDebugUnitTest lintPreDebug --parallel --build-cache --configuration-cache`
- `./gradlew assemblePreDebug` (full Hilt DI graph verification) and PITest on any modified pure JVM `:data`/`:usecases` files if required by Enforcement Manifest.

# :core:network

Kotlin Multiplatform network module (targets: `android`, `jvm`). It wraps Ktor Client behind a small contract and has a mock mode that answers calls from JSON files. The mock engine lives in its own module, `:core:network-mock`, which is used only by this module and only in mock builds. The JSON files belong to the project that uses the network module (in this repository, `:shared`). Apart from those two modules, nothing imports `io.ktor.*`.

## Contract

Package `com.bernardo.whitelabel.core.network`, pure Kotlin, no Ktor or Android types.

```kotlin
// Every call names its server (baseUrl) and a path; the config holds no URL.
val result = networkClient.get<User>(baseUrl, "/users/1")
val created = networkClient.post<User>(baseUrl, "/users", body = jsonBody(newUser))

when (result) {
    is NetworkResult.Success -> result.data
    is NetworkResult.Failure.Http -> result.statusCode      // non-2xx
    is NetworkResult.Failure.Timeout -> result.cause
    is NetworkResult.Failure.Serialization -> result.cause
    is NetworkResult.Failure.Generic -> result.cause        // no connectivity, DNS, TLS, ...
}
```

| Type | Purpose |
|---|---|
| `NetworkClient` | One function per HTTP verb (`get`, `post`, `put`, `patch`, `delete`, `head`, `options`), each with an inline `<T>` helper (`head` has no response type and returns `NetworkResult<Unit>`). `post`, `put`, `patch` and `delete` take a `body`. An implementation provides all seven (`KtorNetworkClient` funnels them into a private `execute`) |
| `NetworkRequest` | `method`, `baseUrl` (the server of this call), `path` (always a path, joined to `baseUrl`), `headers`, `queryParams`, `body`, `timeoutMillis` |
| `NetworkBody` | `Json` (value + serializer), `Text`, `Empty`. Use `jsonBody(value)` to build a JSON body |
| `NetworkResult` | `Success` or one of `Failure.Http`, `Generic`, `Timeout`, `Serialization`. Failures are returned, never thrown (except `CancellationException`) |
| `NetworkConfig` | `defaultHeaders`, timeouts, `loggingEnabled`. Implemented by the app or brand layer. It has no base URL: every call passes its own |
| `RequestInterceptor` | Changes a request before it is sent. Every interceptor bound in Koin runs, in registration order |

`Unit` and `String` response types skip decoding. Other types are decoded with kotlinx.serialization (unknown keys are ignored in responses).

## Koin modules

| Module | Binds |
|---|---|
| `networkModule` | `NetworkClient` and the engine it runs on. The engine is chosen at build time: the platform engine (OkHttp on Android and JVM), or in mock builds a Ktor `MockEngine` driven by the project's JSON mock files |

`networkModule` also needs a `NetworkConfig` (app or brand layer) and an `AppLogger` (`:core:common`'s `commonModule`). In mock builds it also needs a `MockFileSource`; `packagedMockFileSource(Res::readBytes)` builds one from the files the plugin packages. The shared startup is `initKoin()` in `:sample:dnd`. Nobody chooses the engine at runtime, and apps have no `useMockNetwork` parameter. `NetworkMode.USE_MOCK_NETWORK` is the build's value, for the rare code that needs to know (for example to skip caching).

## Live or mock: `USE_MOCK_NETWORK`

An environment variable read at build time, only by the `whitelabel.network` Gradle plugin. `true` means mock; unset, empty or anything else means live (default).

```
export USE_MOCK_NETWORK=true     # Linux / macOS
$env:USE_MOCK_NETWORK="true"     # PowerShell
set USE_MOCK_NETWORK=true        # cmd
```

Android Studio only sees variables present in the environment it was started from, and the Gradle daemon keeps the environment it was started with. After changing the variable, restart Android Studio (or start it from that shell) and run `./gradlew --stop`.

- Entry points (`:app`, `:desktopApp`) do not read it: no `BuildConfig` field, no generated `BuildFlags`.
- Mock code and mock files are part of the build only when it is `true`:
  - `:core:network` depends on `:core:network-mock` only then. In every other build that module is not a dependency, so default and release builds contain no mock code. The choice is made in `core/network/build.gradle.kts` by compiling `src/mockEnabled` or `src/mockDisabled`, which each hold `NetworkMode` and the internal `engineModule`.
  - The plugin packages the project's mock files only then (see below).
- Release and distribution builds fail when it is `true` (`guardMockRelease`), and `verifyNoMockFiles` fails if a packaged APK, AAB or Desktop jar contains `files/mocks/` entries. The plugin wires both tasks itself in modules that apply `com.android.application` or Compose Desktop.

## Who owns the mock files

The project that uses this module owns the `mocks/` folder and gives it to the network module through the public `MockFileSource` interface (`listMockFiles()` and `read(path)`, paths relative to `mocks/`). In this repository `:sample:dnd` does it:

- `sample/dnd/mocks/` holds the JSON files.
- `sample/dnd/build.gradle.kts` applies the `whitelabel.network` plugin. When the module has a `mocks/` folder, the plugin copies it, generates `index.json`, and registers the result as a Compose resources directory only when `USE_MOCK_NETWORK=true`. No other build code is needed.
- `appModule` (in `:sample:dnd`) binds `MockFileSource` with `packagedMockFileSource(Res::readBytes)`. The library does not depend on Compose: the project passes its own `Res` reader.

Another project does the same with its own folder, or implements `MockFileSource` differently (for example reading from disk on Desktop).

## How to add a mock

Put a `.json` file anywhere under `sample/dnd/mocks/` (the project's mocks folder). That is all: the build copies the folder and generates `index.json`, which is never edited by hand or committed.

- Folders can be nested at any depth; they are only for organization. A mock has no name field: logs and errors identify it by its file path. Matching uses the file content (the path only breaks ties).
- Only `.json` files are read. Hidden files and folders (name starting with `.`), other file types and empty folders are ignored.
- Each mock is self-contained: the request and the whole response, payload included, live in one file.
- `mocks/index.json` is reserved for the generated index.

### Mock file format

```json
{
  "description": "Returns user 1",
  "method": "GET",
  "url": "https://api.example.com/v1/users/{id}",
  "queryParams": { "expand": "profile" },
  "response": {
    "statusCode": 200,
    "headers": { "Content-Type": "application/json" },
    "body": { "id": "1", "name": "Jane" },
    "delayMillis": 300
  },
  "failure": null,
  "enabled": true
}
```

| Field | Required | Description |
|---|---|---|
| `description` | no | Free text. |
| `method` | yes | HTTP verb of the request to answer. |
| `url` | yes | Full URL, starting with `http://` or `https://`, without the query string (use `queryParams`). It is matched exactly, unless it has `{name}` segments (`https://api.example.com/users/{id}`): then it is a template and each placeholder stands for exactly one non-empty segment. Braces are only allowed around a whole segment. A path alone is rejected. It must match the project's base URL. |
| `queryParams` | no | Query params the request must have. Extra params are ignored. |
| `response.statusCode` | yes* | Any HTTP status, 100 to 599. *The whole `response` block can be left out when `failure` is set; if `response` is present (for example to add `delayMillis` before a failure), `statusCode` is still required. |
| `response.headers` | no | Response headers. |
| `response.body` | no | Inline JSON value or string. |
| `response.delayMillis` | no | Simulated latency (also applied before a simulated failure). |
| `failure` | no | `timeout` (`Failure.Timeout`), `no-connection` (`Failure.Generic`), `malformed-response` (`Failure.Serialization` for typed calls). |
| `enabled` | no | `false` skips the file. Default `true`. |

Unknown keys are rejected, so typos are reported. Without a `Content-Type` response header, string bodies are sent as `text/plain` and JSON bodies as `application/json`.

### Matching rules

1. All files are loaded and validated once (on the first request) and cached.
2. A request matches when method, URL and every declared query param match. Request headers and bodies are not matched.
3. If several mocks match, the most specific wins (an exact URL > a template; more query params beat fewer). A tie goes to the first file path in alphabetical order, and a warning names the ignored files. The result never depends on the order the files are listed in, and identical calls always get the same answer.
4. If none match, the engine answers with a default error and logs it: the call returns `Failure.Http` with status `501` and this `body`:
   ```json
   { "error": "mock_not_available", "message": "Mock not available: no mock file matches GET https://api.example.com/x. Add a .json file for this request under mocks/." }
   ```
5. Invalid files are skipped and logged with path and reason; they never crash the app.

Not supported yet: response templating (`{{path.id}}`), GraphQL, recording real responses into mock files.

## Source layout

```
core/network/
  src/main/                       commonMain: contract (incl. MockFileSource, packagedMockFileSource), KtorNetworkClient, error mapping, networkModule
  src/mockEnabled/                NetworkMode (true) and the mock engineModule (compiled only when USE_MOCK_NETWORK=true)
  src/mockDisabled/               NetworkMode (false) and the platform engineModule (compiled in every other build)
  gradle-plugin/                  Included build: the `whitelabel.network` Gradle plugin and its tests
  src/android/, src/jvm/          OkHttp engine binding (internal expect/actual platformEngineModule)
  src/test/                       commonTest: tests (run on JVM and the Android host)
core/network-mock/                Mock engine: parser, matcher, createMockEngine(). Never depends on :core:network.
sample/dnd/mocks/                 This project's mock JSON files (packaged only when USE_MOCK_NETWORK=true)
```

## Gradle plugin: `whitelabel.network`

Build-time code cannot live in the runtime module (Gradle compiles it before any build script runs), so the library ships its own Gradle plugin in `core/network/gradle-plugin/`, an included build (`includeBuild` in `settings.gradle.kts`, named `network-gradle-plugin`). Apply it with `id("whitelabel.network")` in every module that uses the library; it detects what to do from the module's other plugins:

| Module has | The plugin does |
|---|---|
| any | Adds the `whitelabelNetwork.useMockNetwork` extension (the only reader of `USE_MOCK_NETWORK`), and the `guardMockRelease` and `verifyNoMockFiles` tasks |
| Compose plugin and a `mocks/` folder | Adds `generateMockResources` (copies `mocks/` to `files/mocks/` and writes `index.json`), registers it as a Compose resources directory in mock builds only, and clears stale Android asset copies |
| `com.android.application` | Release builds depend on `guardMockRelease`; `assembleRelease` / `bundleRelease` are followed by `verifyNoMockFiles` |
| Compose Desktop | Distribution tasks depend on both tasks; the runtime jars are inspected |

Its tests (`MockResourcesTest`, `MockFileVerifierTest`) run with `make test`. The file layout the plugin writes (`files/mocks/`, `index.json`) is read by `packagedMockFileSource` in this module: change both together.

## How to swap the HTTP library

Only this module knows Ktor. To use another library:

1. Write a new implementation of `NetworkClient` that maps your library's results to `NetworkResult` (see `KtorNetworkClient` and `ErrorMapping`).
2. Bind it in a Koin module in place of `networkModule`. The engine modules are Ktor specific and are not needed.
3. Feature code does not change: it only knows `NetworkClient`, `NetworkRequest` and `NetworkResult`.
4. The mock mode would need a new engine for that library. The matching and parsing code in `:core:network-mock` is independent of Ktor (only the engine factory uses it) and can be reused.

To add a platform (for example iOS), add the target and one `actual` for `platformEngineModule` (for iOS, the Darwin engine). `commonMain` does not change.

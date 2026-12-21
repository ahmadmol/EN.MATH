# Security

## Rules
- No secrets in Git: API keys, tokens, signing keys and passwords never go in source, resources or `libs.versions.toml`.
- Separate public config (base URL, feature flags) from secrets (local `.properties` ignored by Git, CI secrets).
- Access/refresh tokens go in **platform secure storage** (Android Keystore-backed storage, iOS Keychain) behind an `expect`/`actual` or interface. Never in DataStore preferences.
- Logout invalidates the session: clear tokens, caches with user data, and in-memory state.
- Logs and crash reports never contain tokens or personal data.
- Never invent permissions, payment flows or credentials. Ask for or stub them, and document the stub.
- Non-idempotent operations use backend idempotency keys (see `docs/api.md`).

## Do
- Keep R8 enabled in release; add only the keep rules you need (serialization, reflection, DI, JNI) and verify no screen crashes after shrinking.
- Request runtime permissions only when the feature needs them, with a clear explanation and a denied-state UI.
- Use HTTPS only; validate server input before trusting it.
- Mask sensitive fields (`SecureTextField(state)`) and allow native password autofill.
- Review `.gitignore` for `local.properties`, keystores and `*.jks`.

## Don't
- Don't hardcode test or production credentials in code or previews.
- Don't store PII or tokens in plain files, `UserDefaults` or preferences.
- Don't print request headers with `Authorization` in logs.
- Don't disable certificate checks, even in debug code that could ship.
- Don't add analytics, push, biometrics or payments that the project didn't ask for.

## Example
```kotlin
// commonMain
interface SecureStore {
    suspend fun put(key: String, value: String)
    suspend fun get(key: String): String?
    suspend fun remove(key: String)
}

class SessionManager(private val store: SecureStore) {
    suspend fun saveToken(token: String) = store.put(KEY_TOKEN, token)
    suspend fun token(): String? = store.get(KEY_TOKEN)
    suspend fun logout() = store.remove(KEY_TOKEN)

    private companion object { const val KEY_TOKEN = "access_token" }
}
// androidMain: Keystore-backed implementation · iosMain: Keychain implementation
```

# API

## Rules
- Never invent production endpoints, credentials, billing flows or business rules. If the contract is unknown, use a fake repository, state the assumption, and leave an extension point.
- One networking stack: Ktor client in `core:network`, with platform engines set in platform source sets.
- Map every DTO to a domain/UI model at the data boundary. UI never sees DTOs.
- Map errors to a small, typed set the UI can show (network, timeout, unauthorized, server, unknown).
- Add auth / token refresh / retry only when the product needs them.
- Non-idempotent calls (payment, order, upload) use backend **idempotency keys**. UI guards alone are not enough.
- Every call has a timeout and respects coroutine cancellation.

## Do
- Keep base URL and public config separate from secrets (see `docs/security.md`).
- Use `kotlinx.serialization` with `ignoreUnknownKeys = true` for forward compatibility.
- Return `Result`-like values or throw typed exceptions consistently in one project — pick one style.
- Page with the server's cursor/page contract; deduplicate rows by stable id.
- Log requests without tokens or personal data.
- Write tests for DTO mapping and error mapping.

## Don't
- Don't call the network from composables or from reusable components.
- Don't swallow `CancellationException`.
- Don't create a second HTTP client per feature.
- Don't hardcode tokens, API keys or test credentials in source.
- Don't block the main thread with parsing.

## Example
```kotlin
@Serializable
data class ProductDto(val id: String, val name: String, val priceMinor: Long)

data class Product(val id: String, val name: String, val priceMinor: Long)

fun ProductDto.toDomain() = Product(id = id, name = name, priceMinor = priceMinor)

sealed interface DataError {
    data object Network : DataError
    data object Unauthorized : DataError
    data class Server(val code: Int) : DataError
    data object Unknown : DataError
}

class ProductRepositoryImpl(private val client: HttpClient) : ProductRepository {
    override suspend fun products(): Result<List<Product>> = try {
        val dtos: List<ProductDto> = client.get("products").body()
        Result.success(dtos.map { it.toDomain() })
    } catch (cancel: CancellationException) {
        throw cancel
    } catch (error: Exception) {
        Result.failure(error) // map to DataError in one place
    }
}
```

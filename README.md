# com.omnider:omnider-kotlin

Official Kotlin SDK for the Omnider REST API (Android / JVM friendly).

## Requirements

- JDK **17+**
- Kotlin **2.0+**
- Gradle 8+

## Install

Gradle (Kotlin DSL):

```kotlin
dependencies {
    implementation("com.omnider:omnider-kotlin:0.1.0")
}
```

## Quick start

```kotlin
val omnider = OmniderClient(
    apiKey = System.getenv("OMNIDER_API_KEY") ?: "od_...",
)
println(omnider.baseUri)
```

## Develop

```bash
./gradlew test
```

(Gradle wrapper can be generated later with `gradle wrapper`.)

## Package

| Field | Value |
|-------|-------|
| Maven | `com.omnider:omnider-kotlin` |
| License | MIT |

## Contacts

| Method | HTTP |
|--------|------|
| `contacts.list` / `List` / `list` | `GET /contacts` |
| `contacts.find` | `GET /contacts/find` |
| `contacts.retrieve` | `GET /contacts/:id` |
| `contacts.create` | `POST /contacts` |
| `contacts.capture` | `POST /contacts/capture` |
| `contacts.update` | `PUT /contacts/:id` |
| `contacts.upsert` | `PUT /contacts/update` |

Auth: `Authorization: Bearer` + `X-API-Token`. Responses are native maps/dicts/objects.

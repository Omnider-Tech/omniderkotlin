# Agent notes — omniderkotlin

## Amaç

Maven artifact **`com.omnider:omnider-kotlin`**: Kotlin (JVM / Android-friendly) Omnider REST client. Java SDK’dan **bağımsız** paket; ortak API yüzeyi dokümantasyondan hizalanır.

## Bağımsızlık

- `com.omnider:omnider` (Java) dependency olarak ekleme (v1).
- Kod paylaşımı yok; gerekirse benzer API’yi Kotlin idiomlarıyla yaz.

## Kimlik

| | |
|--|--|
| Maven | `com.omnider:omnider-kotlin` |
| JDK | **17+** |
| Kotlin | **2.x** |
| HTTP | OkHttp |
| Base URI | `https://rest.omnider.com` |

## Superpowers

Orta/büyük işlerde brainstorm → plan → TDD. Küçük fix’te atlanabilir.

## Kaynak gerçek

- `omniderweb2` API reference
- `omniderrest/routes/`

## Hedef klasör yapısı

```
omniderkotlin/
  src/main/kotlin/com/omnider/
    OmniderClient.kt
    http/HttpClient.kt
    error/OmniderException.kt
    resource/Contacts.kt
    resource/Conversations.kt
    resource/Emails.kt
    …
  src/test/kotlin/com/omnider/
  build.gradle.kts
  settings.gradle.kts
  README.md
  AGENTS.md
```

## Responses (v1)

- JSON → **`Map<String, Any?>`** / listeler (veya kotlinx.serialization ile hafif `@Serializable` data class — davranış yok).
- Ağır domain DTO katmanı yok.
- Suspend fonksiyonlar opsiyonel (v1 sync OkHttp de kabul).

```kotlin
val res = client.contacts().list(page = 1)
```

## Resource sırası

Http/Auth/Errors → Contacts → Conversations (+ send) → Emails → kalanlar.

## Kurallar

- Gradle wrapper yoksa dokümante et; testleri çalıştırılabilir tut.
- Android UI yok; saf client library.
- Secrets commit etme.

## Commit

Kullanıcı istemeden commit/push yok.

## Integration tests

- Secrets: gitignored `.env` (see `.env.example`). Never commit tokens.
- Vars: `OMNIDER_BASE_URI`, `OMNIDER_API_TOKEN`, `OMNIDER_REFRESH_TOKEN`.
- Live tests skip when those vars are unset.

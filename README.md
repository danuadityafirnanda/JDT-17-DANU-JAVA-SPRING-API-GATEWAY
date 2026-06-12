# DOKUMENTASI PROYEK GATEWAY SERVICE
# JDT Day01 - Spring Boot API Gateway
# ====================================

## DAFTAR ISI
1. [Deskripsi Umum](#deskripsi-umum)
2. [Arsitektur Aplikasi](#arsitektur-aplikasi)
3. [Teknologi yang Digunakan](#teknologi-yang-digunakan)
4. [Struktur Folder dan File](#struktur-folder-dan-file)
5. [Penjelasan Setiap File](#penjelasan-setiap-file)
6. [Alur Autentikasi dan Alur Request](#alur-autentikasi-dan-alur-request)
7. [Konfigurasi Aplikasi](#konfigurasi-aplikasi)
8. [Cara Menjalankan Aplikasi](#cara-menjalankan-aplikasi)


---

## DESKRIPUM UMUM

**Gateway Service** adalah sebuah **API Gateway** yang dibangun menggunakan **Spring Cloud Gateway** dan **Spring Boot 4.0.6**. Aplikasi ini berfungsi sebagai **titik masuk tunggal (single entry point)** untuk semua request yang masuk ke sistem microservices.

### Fungsi Utama:
1. **Routing** — Mengarahkan request dari client ke microservice yang tepat
2. **Autentikasi JWT** — Memverifikasi token JWT (JWE/RSA) yang dikirim client
3. **Otorisasi** — Memeriksa apakah user memiliki izin untuk mengakses resource
4. **Global Error Handling** — Menangani error secara konsisten dan mengembalikan response JSON yang seragam
5. **Request Tracing** — Setiap request diberi Request ID untuk tracking antar layanan
6. **Rate Limiting** — Membatasi jumlah request per detik menggunakan Redis
7. **CORS Handling** — Mengatur izin cross-origin request
8. **i18n (Internasionalisasi)** — Mendukung pesan error dalam Bahasa Inggris dan Indonesia

### Port Default: 8082

---

## ARSITEKTUR APLIKASI

```
Client Request
      |
      v
+-----[Gateway Service]------+
|  Port: 8082                |
|                            |
|  1. CORS Filter            |
|  2. Rate Limiter (Redis)   |
|  3. Public Route? -> Langsung diteruskan
|  4. Protected Route? ->     |
|     a. Resolve Request ID  |
|     b. Parse JWT Token     |
|     c. Validate Claims     |
|     d. Load User (Redis)   |
|     e. Authenticate        |
|     f. Forward Request     |
|  5. Error Handling         |
+------------+---------------+
             |
             v
    [Microservice Tujuan]
    (OAuth Service: 8083, dll)
```

---

## TEKNOLOGI YANG DIGUNAKAN

| Teknologi | Versi | Kegunaan |
|---|---|---|
| Spring Boot | 4.0.6 | Framework utama aplikasi |
| Spring Cloud Gateway | 2025.1.1 | API Gateway / routing |
| Spring Security | ^ | Autentikasi & otorisasi |
| Spring Data Redis | ^ | Koneksi ke Redis cache |
| OAuth2 / Nimbus JOSE | ^ | Token JWT (JWE/RSA) |
| Java | 26 | Bahasa pemrograman |
| Lombok | ^ | Mengurangi boilerplate code |
| Maven | ^ | Build tool & dependency management |
| Redis | ^ | Cache user session & rate limiting |

---

## STRUKTUR FOLDER DAN FILE

```
gateway/
├── pom.xml                                    # Konfigurasi Maven & dependencies
├── mvnw / mvnw.cmd                           # Maven Wrapper
├── HELP.md                                   # Panduan Spring Boot
│
├── AIDev/                                    # Folder dokumentasi
│   └── README.md                             # File dokumentasi ini
│
└── src/
    ├── main/
    │   ├── java/com/indivaragroup/gateway/
    │   │   ├── Application.java                          # Entry point aplikasi
    │   │   │
    │   │   ├── component/
    │   │   │   ├── handler/
    │   │   │   │   ├── EmptyErrorBodyFilter.java        # Filter fallback error body
    │   │   │   │   ├── ErrorHandler.java                 # Handler untuk membuat error
    │   │   │   │   ├── GlobalWebExceptionHandler.java   # Global exception handler
    │   │   │   │   ├── LocalWebFilter.java              # Filter locale/i18n
    │   │   │   │   ├── OauthWebFilter.java              # Filter autentikasi JWT
    │   │   │   │   └── ServerAuthEntryPointJWT.java     # Entry point auth 401
    │   │   │   │
    │   │   │   ├── runtime/
    │   │   │   │   └── exception/
    │   │   │   │       └── CoreThrowHandler.java        # Custom exception handler
    │   │   │   │
    │   │   │   └── utility/
    │   │   │       └── GatewayJWTUtility.java           # Utility JWT & Request ID
    │   │   │
    │   │   ├── configuration/
    │   │   │   ├── CloudGateway.java                    # Konfigurasi route gateway
    │   │   │   ├── CloudGatewayInternationalization.java # Konfigurasi i18n/locale
    │   │   │   ├── CloudGatewayJWT.java                 # Konfigurasi JWT encoder/decoder
    │   │   │   ├── CloudGatewaySecurity.java             # Konfigurasi Spring Security
    │   │   │   ├── GatewayUserInfo.java                  # UserDetails dari OauthDTO
    │   │   │   └── RedisConfiguration.java               # Konfigurasi Redis template
    │   │   │
    │   │   ├── data/
    │   │   │   └── response/
    │   │   │       ├── RestApiError.java                # Enum error code & message
    │   │   │       ├── RestApiErrorDTO.java             # Error DTO (code, message)
    │   │   │       ├── RestApiPath.java                 # Konstanta path API
    │   │   │       ├── RestApiResponse.java             # Generic response wrapper
    │   │   │       └── module/
    │   │   │           ├── OAuthDTO.java                # DTO untuk data OAuth
    │   │   │           └── OauthDTO.java                # DTO (user_id, status, roles)
    │   │   │
    │   │   └── service/
    │   │       └── repository/
    │   │           └── UserInfoRepositories.java        # Repository Redis user cache
    │   │
    │   └── resources/
    │       ├── application.yaml                         # Konfigurasi utama aplikasi
    │       ├── certs/
    │       │   ├── keypair.pem                          # Key pair RSA
    │       │   ├── private-key.pem                      # Private key RSA (dekripsi JWT)
    │       │   └── public-key.pem                       # Public key RSA (verifikasi JWT)
    │       └── language/messages/
    │           ├── messages_en.properties               # Pesan error Bahasa Inggris
    │           └── messages_id.properties               # Pesan error Bahasa Indonesia
    │
    └── test/
        └── java/com/indivaragroup/gateway/
            └── GatewayApplicationTests.java             # Test class
```

---

## PENJELASAN SETIAP FILE

### A. FILE ENTRY POINT

#### `Application.java`
- **Lokasi:** `src/main/java/com/indivaragroup/gateway/Application.java`
- **Kegunaan:** Entry point (titik masuk) utama aplikasi Spring Boot. Method `main` akan menjalankan `SpringApplication.run()` yang memulai seluruh konteks Spring, including semua bean, filter, dan konfigurasi otomatis.
- **Anotasi:** `@SpringBootApplication` — mengaktifkan auto-configuration, component scanning, dan Spring Boot features.

---

### B. KOMPONEN HANDLER (Filter & Exception Handler)

#### `OauthWebFilter.java`
- **Lokasi:** `component/handler/OauthWebFilter.java`
- **Kegunaan:** Filter utama untuk **autentikasi JWT**. Ini adalah filter yang dieksekusi pada setiap request untuk:
    1. Resolve/generate **Request ID** untuk tracing
    2. Mengekstrak token JWT dari header `Authorization`
    3. Mendekripsi token JWE menggunakan **RSA private key**
    4. Memvalidasi claim token (user_id, role, dll)
    5. Mengambil data user dari **Redis cache** via `UserInfoRepositories`
    6. Memverifikasi kecocokan username token dengan data di database
    7. Jika valid, meng-set **Spring Security Authentication** context
    8. Menyematkan header tambahan (`X-User-ID`, `X-User-IP`, `X-Request-ID`)
    9. Jika gagal, menulis **JSON error response** yang seragam
- **Order:** `-1` (dijalankan paling awal di antara filter)
- **Ketika dilewati:** Request OPTIONS (preflight CORS) langsung diteruskan tanpa autentikasi

#### `LocalWebFilter.java`
- **Lokasi:** `component/handler/LocalWebFilter.java`
- **Kegunaan:** Filter sederhana untuk menentukan **locale (bahasa)** dari setiap request:
    1. Membaca header `Accept-Language` dari request
    2. Jika tidak ada, default ke `Locale.ENGLISH`
    3. Menyimpan locale ke Reactor Context agar bisa diakses oleh komponen lain (misalnya `resolveMessage()`)
- **Order:** `1` (dijalankan setelah OauthWebFilter)

#### `EmptyErrorBodyFilter.java`
- **Lokasi:** `component/handler/EmptyErrorBodyFilter.java`
- **Kegunaan:** **Global filter** yang menangani response HTTP error (status 4xx/5xx) yang tidak memiliki body. Filter ini:
    1. Membungkus response dengan `ServerResponseDecorator`
    2. Memantau apakah body response sudah ditulis
    3. Jika status error tapi body kosong, menyuntikkan **JSON fallback** berformat `RestApiResponse` yang berisi kode error, pesan, dan map error kosong
    4. Menyertakan `X-Request-ID` di header response
- **Order:** `0`
- **Catatan:** Method `filter()` saat ini `return null` (belum menyambungkan decorator ke chain) — ini adalah `@todo` yang perlu diselesaikan.

#### `ErrorHandler.java`
- **Lokasi:** `component/handler/ErrorHandler.java`
- **Kegunaan:** Service helper untuk **membuat response error secara terpusat**. Menggunakan `CoreThrowHandler.create()` untuk:
    1. Mendapatkan error DTO dari enum `RestApiError` (termasuk terjemahan i18n)
    2. Membangun `CoreThrowHandler` exception
    3. Melempar error tersebut via `Mono::error` agar bisa ditangkap oleh `GlobalWebExceptionHandler`

#### `ServerAuthEntryPointJWT.java`
- **Lokasi:** `component/handler/ServerAuthEntryPointJWT.java`
- **Kegunaan:** Implementasi `ServerAuthenticationEntryPoint` yang dipanggil ketika user **tidak terautentikasi** mencoba mengakses resource yang dilindungi. Menghasilkan response JSON dengan:
    - Status HTTP **401 Unauthorized**
    - Body JSON berisi error code dan pesan dari `RestApiError.X_API_ACCESS_KEY`

#### `GlobalWebExceptionHandler.java`
- **Lokasi:** `component/handler/GlobalWebExceptionHandler.java`
- **Kegunaan:** **Global exception handler** untuk semua exception `CoreThrowHandler` yang terjadi selama pemrosesan request:
    1. Mengecek apakah exception adalah instance `CoreThrowHandler`
    2. Jika ya, membangun `RestApiResponse` dari data exception (code, message, error map)
    3. Menetapkan status HTTP sesuai kode error
    4. Menulis response JSON ke client
    5. Menerjemahkan pesan error menggunakan `MessageSource` (i18n)
- **Order:** `-2` (dijalankan sebelum handler default)

---

### C. KOMPONEN RUNTIME / EXCEPTION

#### `CoreThrowHandler.java`
- **Lokasi:** `component/runtime/exception/CoreThrowHandler.java`
- **Kegunaan:** Custom exception class yang **membungkus informasi error** secara terstruktur:
    - `code` — kode HTTP error (401, 500, dll)
    - `message` — pesan error
    - `error` — Map tambahan untuk detail error
    - `create()` — factory method static yang membangun exception dari enum `RestApiError` + `MessageSource`

---

### D. KOMPONEN UTILITY

#### `GatewayJWTUtility.java`
- **Lokasi:** `component/utility/GatewayJWTUtility.java`
- **Kegunaan:** Kelas utilitas utama untuk **operasi JWT dan Request ID**:
    - **Konstanta:** `HEADER_NAME_REQUEST_ID`, `HEADER_NAME_USER_ID`, `HEADER_AUTHORIZATION_NAME_TOKEN`, `HEADER_NAME_USER_IP`, `REDIS_AUTH_TOKEN`, `ALLOWED_ORIGINS`
    - `getRequestId()` — Mengambil Request ID dari exchange attributes
    - `resolveRequestId()` — Mendapatkan Request ID dari header atau generate UUID baru
    - `validateClaimsSet()` — Parse dan dekripsi token JWE menggunakan RSA private key, return `JWTClaimsSet`
    - `getUserDetails()` — Mengambil data user dari Redis via `UserInfoRepositories`, return `UserDetails`
    - `isTokenValid()` — Membandingkan username dari token dengan `UserDetails`
    - `getUserName()` — Mengambil subject dari JWT claims
- **Dependency:** `UserInfoRepositories` (inject via `@RequiredArgsConstructor`)

---

### E. KONFIGURASI

#### `CloudGatewaySecurity.java`
- **Lokasi:** `configuration/CloudGatewaySecurity.java`
- **Kegunaan:** **Konfigurasi utama Spring Security** untuk Gateway:
    - **CORS Filter** — Menggunakan daftar `ALLOWED_ORIGINS` dari `GatewayJWTUtility`
    - **Public Chain** (Order 0) — Route yang bisa diakses tanpa login: `/api/v1/oauth/login`, `/api/v1/oauth/logout`, `/`, `/_next/**`, `/public/**`
    - **Protected Chain** (Order 1) — Route yang wajib autentikasi: semua route lainnya
    - **Filter Chain:** `LocalWebFilter` → `OauthWebFilter` → Security filters
    - **Authentication Manager:** `UserDetailsRepositoryReactiveAuthenticationManager`
    - **ReactiveUserDetailsService:** Mengambil user dari Redis via `GatewayJWTUtility`
    - **Password Encoder:** `BCryptPasswordEncoder`

#### `CloudGatewayJWT.java`
- **Lokasi:** `configuration/CloudGatewayJWT.java`
- **Kegunaan:** Konfigurasi **JWT Encoder dan Decoder** berbasis RSA:
    - `jwtEncoder()` — Membuat `NimbusJwtEncoder` dari keypair RSA
    - `jwtDecoder()` — Membuat `NimbusJwtDecoder` dari public key RSA
    - `loadPrivateKey()` — Membaca dan parse private key dari file PEM
    - `loadPublicKey()` — Membaca dan parse public key dari file PEM
    - File key dibaca dari `src/main/resources/certs/`

#### `CloudGatewayInternationalization.java`
- **Lokasi:** `configuration/CloudGatewayInternationalization.java`
- **Kegunaan:** Konfigurasi **internasionalisasi (i18n)**:
    - `messageSource()` — Membaca file properties dari `classpath:language/messages/messages`
    - `localeContextResolver()` — Menggunakan `AcceptHeaderLocaleContextResolver` dengan support Bahasa Inggris dan Indonesia

#### `CloudGateway.java`
- **Lokasi:** `configuration/CloudGateway.java`
- **Kegunaan:** **Konfigurasi route** Spring Cloud Gateway:
    - Route OAuth: `/api/v1/oauth/**` → diteruskan ke OAuth service
    - Route OAuth Actuator: `/api/v1/oauth/actuator/**` → rewrite path ke `/actuator/**`
    - Menggunakan `RestApiPath` untuk konstanta path

#### `RedisConfiguration.java`
- **Lokasi:** `configuration/RedisConfiguration.java`
- **Kegunaan:** Konfigurasi **Redis Template** untuk akses Redis:
    - Key serializer: `StringRedisSerializer`
    - Value serializer: `GenericJacksonJsonRedisSerializer` (JSON via Jackson)
    - Digunakan oleh `UserInfoRepositories` untuk cache data user

#### `GatewayUserInfo.java`
- **Lokasi:** `configuration/GatewayUserInfo.java`
- **Kegunaan:** Implementasi **Spring Security `UserDetails`** yang membungkus `OauthDTO`:
    - `getUsername()` — Mengambil dari `usersOauthIDF` (UUID)
    - `getPassword()` — Mengambil dari `usersOauthCredentials`
    - `getAuthorities()` — Mengambil dari `usersOauthRoles` (list of roles)
    - Semua flag `isAccount*` dan `isEnabled` return `true`

---

### F. DATA RESPONSE (DTO & Enum)

#### `RestApiResponse.java`
- **Lokasi:** `data/response/RestApiResponse.java`
- **Kegunaan:** **Generic wrapper** untuk semua response API dengan format JSON:
  ```json
  {
    "code": 200,
    "result": { ... },
    "message": "OK",
    "error": {}
  }
  ```
    - `restApiResponseHttpCode` — Kode HTTP (200, 401, 500, dll)
    - `restApiResponseResult` — Data hasil (generic type T)
    - `restApiResponseMessage` — Pesan status
    - `restApiResponseError` — Map detail error (jika ada)

#### `RestApiError.java`
- **Lokasi:** `data/response/RestApiError.java`
- **Kegunaan:** **Enum** yang mendefinisikan semua tipe error yang bisa terjadi:
    - `ACCOUNT_NOT_FOUND` (401) — Akun tidak ditemukan
    - `X_API_ACCESS_KEY` (401) — Access token tidak valid/tidak ada
    - `X_AUTH_ACCESS_KEY` (401) — Session expired / auth token tidak ditemukan
    - `INTERNAL_SERVER_ERROR` (500) — Error server internal
    - `getRestApiError()` — Method untuk translate key message ke bahasa yang sesuai (i18n)

#### `RestApiErrorDTO.java`
- **Lokasi:** `data/response/RestApiErrorDTO.java`
- **Kegunaan:** **Data Transfer Object** sederhana untuk error:
    - `code` — Kode error
    - `message` — Pesan error

#### `RestApiPath.java`
- **Lokasi:** `data/response/RestApiPath.java`
- **Kegunaan:** **Konstanta path** API yang digunakan di seluruh aplikasi:
    - `BASE_PATH` = `/gateway/public`
    - `OAUTH_BASE_PATH` = `/oauth/**`
    - `SERVICE_OAUTH_MAIN` = `/api/v1/oauth/**`

#### `OauthDTO.java`
- **Lokasi:** `data/response/module/OauthDTO.java`
- **Kegunaan:** **Data Transfer Object** untuk data OAuth user yang disimpan di Redis:
    - `usersOauthIDF` — UUID user
    - `usersOauthStatus` — Status aktif user (true/false)
    - `usersOauthDevice` — Device info
    - `usersOauthCredentials` — Credential/password (nullable di JSON)
    - `usersOauthRoles` — List role user

---

### G. SERVICE / REPOSITORY

#### `UserInfoRepositories.java`
- **Lokasi:** `service/repository/UserInfoRepositories.java`
- **Kegunaan:** **Repository** untuk mengambil data user dari **Redis cache**:
    1. Membangun Redis key: `users-token::{userID}`
    2. Mengambil data dari Redis via `RedisTemplate`
    3. Deserialize ke `OauthDTO` via Jackson `ObjectMapper`
    4. Fallback: jika field `status` tidak ada, cari dari raw map
    5. Return `Optional<OauthDTO>` — empty jika user tidak aktif atau tidak ditemukan
    6. Throw `CoreThrowHandler` jika terjadi error saat fetch

---

### H. RESOURCE FILES

#### `application.yaml`
- **Lokasi:** `src/main/resources/application.yaml`
- **Kegunaan:** **Konfigurasi utama** aplikasi:
    - `spring.application.name` — Nama aplikasi: `gateway`
    - `spring.cache.type` — Tipe cache: `redis`
    - `spring.codec.max-in-memory-size` — Batas ukuran buffer (32MB)
    - `spring.cloud.gateway` — Konfigurasi gateway (timeout, pool, CORS, rate limiter)
    - `spring.data.redis` — Koneksi Redis (host, password, port)
    - `server.port` — Port aplikasi: 8082
    - `gateway.server` — Batas ukuran request (header, chunk, form)
    - `service.oauth` — Konfigurasi OAuth service (id, url)

#### `certs/private-key.pem`
- **Kegunaan:** **Private key RSA** untuk mendekripsi token JWE (JWT encrypted). Digunakan oleh `CloudGatewayJWT.loadPrivateKey()` dan `GatewayJWTUtility.validateClaimsSet()`.

#### `certs/public-key.pem`
- **Kegunaan:** **Public key RSA** untuk memverifikasi token JWT. Digunakan oleh `CloudGatewayJWT.loadPublicKey()`.

#### `certs/keypair.pem`
- **Kegunaan:** **Key pair RSA** (berisi private + public key). Digunakan oleh `CloudGatewayJWT.jwtEncoder()`.

#### `language/messages/messages_en.properties`
- **Kegunaan:** File **terjemahan Bahasa Inggris** untuk pesan error dan validasi. Contoh:
    - `error.account_not_found=ACCOUNT NOT FOUND`
    - `error.x_auth_access_key=SESSION HAS BEEN EXPIRED...`

#### `language/messages/messages_id.properties`
- **Kegunaan:** File **terjemahan Bahasa Indonesia** untuk pesan error dan validasi. Contoh:
    - `error.account_not_found=AKUN TIDAK DITEMUKAN`
    - `error.x_auth_access_key=SESSI login kamu sudah berakhir...`

---

### I. TEST

#### `GatewayApplicationTests.java`
- **Lokasi:** `src/test/java/com/indivaragroup/gateway/GatewayApplicationTests.java`
- **Kegunaan:** **Unit test** sederhana untuk memastikan Spring Boot context bisa dimuat dengan benar. Method `contextLoads()` tidak melakukan apa-apa — hanya memastikan tidak ada error saat startup.

---

## ALUR AUTENTIKASI DAN ALUR REQUEST

### Alur Request Normal (Terautentikasi):

```
1. Client mengirim request dengan header:
   Authorization: Bearer <JWT_TOKEN>
   X-Request-Id: <optional>
   Accept-Language: en/id

2. CORS Filter → Cek origin, method, header

3. Rate Limiter → Cek jumlah request via Redis

4. CloudGatewaySecurity → Cek apakah route public atau protected

5. LocalWebFilter → Set locale dari Accept-Language

6. OauthWebFilter:
   a. Resolve Request ID (dari header atau generate UUID)
   b. Cek method OPTIONS → skip auth
   c. Ekstrak token dari header Authorization
   d. Hapus prefix "Bearer " dari token
   e. Dekripsi JWE token → JWTClaimsSet
   f. Ambil user_id dari claims
   g. Load user dari Redis via UserInfoRepositories
   h. Validasi: bandingkan username token vs database
   i. Jika valid → set Security Authentication context
   j. Forward request ke microservice tujuan

7. Microservice memproses request

8. Response kembali melalui Gateway

9. EmptyErrorBodyFilter → Jika response error tanpa body,
   suntikkan JSON fallback

10. GlobalWebExceptionHandler → Jika ada exception CoreThrowHandler,
    tulis JSON error response
```

### Alur Request Gagal Autentikasi:

```
1. Request tanpa token / token invalid

2. OauthWebFilter gagal validasi → return error response JSON

3. Atau: request ke protected route tanpa auth →
   ServerAuthEntryPointJWT.commence() → 401 JSON response

4. Atau: exception CoreThrowHandler dilempar →
   GlobalWebExceptionHandler.handle() → JSON error response
```

### Alur Request Public (Tanpa Auth):

```
1. Request ke /api/v1/oauth/login, /public/**, dll

2. CloudGatewaySecurity publicChain → permitAll()

3. Request langsung diteruskan tanpa autentikasi
```

---

## KONFIGURASI APLIKASI

### application.yaml — Penjelasan Detail:

```yaml
spring:
  application:
    name: gateway              # Nama aplikasi (untuk service discovery)

  cache:
    type: redis                # Menggunakan Redis sebagai cache

  codec:
    max-in-memory-size: 32MB   # Batas ukuran buffer in-memory

  cloud:
    gateway:
      server:
        webflux:
          httpclient:
            ssl:
              use-insecure-trust-manager: true  # Trust semua SSL (dev only)
            connect-timeout: 5000               # Timeout koneksi 5 detik
            response-timeout: 40s                # Timeout response 40 detik
            pool:
              type: fixed                      # Pool koneksi tetap
              max-connections: 500              # Maks 500 koneksi
          discovery:
            locator:
              enabled: true                    # Auto-discovery dari service registry
              lower-case-service-id: true      # Service ID huruf kecil
          globalcors:
            cors-configurations:
              '[/**]':                         # CORS untuk semua route
                allowedOrigins:
                  - "http://localhost:3000"
                  - "https://agenin-muh-uat.devops.indivaragroup.com"
                  - "https://wsmm-bersamahome-sit.devops.indivaragroup.com"
                  - "https://agenin-muh-sit.devops.indivaragroup.com"
                  - "https://testing.muh.agenin.id"
                  - "https://muh.agenin.id"
                allowedMethods: [GET, POST, PUT, DELETE, OPTIONS]
                allowedHeaders: ["*"]
                allowCredentials: true
          default-filters:
            - name: RequestRateLimiter       # Rate limiting via Redis
              args:
                redis-rate-limiter.replenishRate: 100   # 100 request/detik
                redis-rate-limiter.burstCapacity: 200    # Burst 200 request

  data:
    redis:
      host: localhost            # Host Redis
      password: admin1234        # Password Redis
      port: 6379                 # Port Redis

server:
  port: 8082                     # Port Gateway

gateway:
  server:
    max-initial-line-length: 4194304   # Batas panjang URL (4MB)
    max-header-size: 4194304           # Batas ukuran header (4MB)
    max-chunk-size: 4194304            # Batas ukuran chunk (4MB)
    form-max-size: 33554432            # Batas ukuran form (32MB)
    form-max-in-memory-size: 1048576   # Batas form in-memory (1MB)

service:
  oauth:
    id: oauth-service            # ID route OAuth
    url: http://localhost:8083   # URL OAuth Service
```

---

## CARA MENJALANKAN APLIKASI

### Prasyarat:
1. **Java 26** terinstall
2. **Redis** berjalan di `localhost:6379`
3. **Maven** atau Maven Wrapper (`./mvnw`)
4. File certificate RSA di `src/main/resources/certs/`

### Langkah-langkah:

```bash
# 1. Masuk ke folder proyek
cd /workspace/JDT/Day01-Spring1/gateway/gateway

# 2. Build proyek
./mvnw clean install

# 3. Jalankan aplikasi
./mvnw spring-boot:run

# Atau jalankan langsung
java -jar target/gateway-0.0.1-SNAPSHOT.jar
```

### Verifikasi:
- Aplikasi berjalan di: `http://localhost:8082`
- Health check: `http://localhost:8082/actuator/health` (jika actuator aktif)

### Environment Variables yang Dapat Dikonfigurasi:
| Variable | Default | Kegunaan |
|---|---|---|
| `REDIS_HOST` | localhost | Host Redis |
| `REDIS_PORT` | 6379 | Port Redis |
| `REDIS_PASSWORD` | admin1234 | Password Redis |
| `CLOUD_GATEWAY_PORT` | 8082 | Port Gateway |
| `AGENIN_OAUTH_SERVICE` | http://localhost:8083 | URL OAuth Service |
| `GATEWAY_RATE_REPLENISH_PER_SEC` | 100 | Rate limit per detik |
| `GATEWAY_RATE_BURST_CAPACITY` | 200 | Burst capacity |
| `SPRING_CODEC_MAX_IN_MEMORY_SIZE` | 32MB | Batas buffer |

---

## CATATAN PENGEMBANGAN

1. **`EmptyErrorBodyFilter.filter()`** — Saat ini `return null`. Perlu diperbaiki menjadi:
   ```java
   return chain.filter(exchange.mutate().response(serverHttpResponseDecorator).build());
   ```

2. **`CloudGateway.java`** — Properti `service.server.url` dan `service.server.id` belum didefinisikan di `application.yaml`. Perlu ditambahkan atau diberikan default value.

3. **Certificate files** — Pastikan file `private-key.pem`, `public-key.pem`, dan `keypair.pem` tersedia di folder `src/main/resources/certs/`.

4. **Redis** — Pastikan Redis berjalan sebelum menjalankan aplikasi, karena `UserInfoRepositories` dan rate limiter bergantung pada Redis.

---

*Dokumentasi ini dibuat secara otomatis oleh AI Assistant (OWL) pada tanggal 12 Juni 2026.*
*Untuk pertanyaan atau perbaikan, silakan hubungi tim pengembang.*
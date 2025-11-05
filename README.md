# Bank Uygulaması (Spring Boot)

Basit bir banka servisinin REST API örneği. Müşteri bilgileri ve hesaplar üzerinde temel işlemler (müşteri oluşturma, müşteri sorgulama, hesaplar arası para transferi) sunar. Spring Boot 3, H2 bellek içi veritabanı ve katmanlı mimari (Controller → Service → Repository) kullanır.

## Özellikler

- REST API ile müşteri yönetimi ve transfer işlemleri
- H2 (in-memory) veritabanı ile hızlı geliştirme ve test
- Spring Data JPA ile repository tabanı
- Spring Boot DevTools ile canlı yenileme (hot reload)

## Teknolojiler

- Java 25
- Spring Boot 3.5.7
- Spring Web, Spring Data JPA, H2 Database
- Maven

## Proje Yapısı (özet)

- `controllers/` → HTTP uç noktaları (API)
- `services/` → İş mantığı (servis katmanı)
- `repository/` → JPA repository arayüzleri
- `entity/` → JPA varlıkları (Customer, Account)
- `dto/` → Veri aktarım nesneleri (CustomerDto, TransferRequestDto)

## Gereksinimler

- Java 25 (JDK)
- Maven wrapper (repo ile geliyor): Windows için `mvnw.cmd`

## Konfigürasyon

`src/main/resources/application.properties`

- H2 bellek içi veritabanı: `jdbc:h2:mem:bankdb`
- H2 konsolu açık: `/h2-console`
- JPA: `spring.jpa.hibernate.ddl-auto=update`
- Varsayılan port: 8080 (özelleştirilmemişse)

## Çalıştırma

Geliştirme sırasında uygulamayı başlatmak için:

```powershell
# Proje kök dizininde
./mvnw.cmd spring-boot:run
```

Jar olarak paketleyip çalıştırmak için:

```powershell
./mvnw.cmd -DskipTests package
java -jar .\target\bank-0.0.1-SNAPSHOT.jar
```

> Not: DevTools eklidir; IDE üzerinden çalıştırırken değişiklikler otomatik yeniden yüklenebilir.

## H2 Console

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:bankdb`
- User: `sa`
- Password: (boş)

Hesap ve müşteri verilerini hızlıca incelemek/eklemek için kullanılabilir.

## API Referansı

Temel kök: `http://localhost:8080`

### Banka Bilgisi

- GET `/api/bank/balance`
  - Örnek yanıt (text): `Your balance is $1000`

### Müşteri İşlemleri

- GET `/api/customers/{id}`
  - Yanıt: `CustomerDto`
  - Örnek:
    ```json
    {
      "id": 1,
      "name": "Ada Lovelace",
      "email": "ada@example.com"
    }
    ```

- POST `/api/customers`
  - İstek gövdesi: `CustomerDto`
    ```json
    {
      "name": "Ada Lovelace",
      "email": "ada@example.com"
    }
    ```
  - Yanıt: Oluşturulan müşteri (`CustomerDto`)

### Transfer İşlemleri

- POST `/api/transactions/transfer`
  - İstek gövdesi: `TransferRequestDto`
    ```json
    {
      "fromIban": "TR000000000000000001",
      "toIban": "TR000000000000000002",
      "amount": 150.0
    }
    ```
  - Yanıt: `200 OK` (gövde yok)
  - Hata durumları (örnek):
    - `From account not found` → kaynak IBAN bulunamadı
    - `To account not found` → hedef IBAN bulunamadı
    - `Insufficient funds` → yetersiz bakiye

> Not: Bu hatalar şu an `IllegalArgumentException` olarak fırlatılıyor ve global hata yakalayıcı eklenmediği için 500 olarak dönebilir. Üretim için `@ControllerAdvice` ile uygun HTTP durumları (404/400) önerilir.

## Veri Modelleri

- `Customer`
  - `id: Long`, `name: String`, `email: String`
- `Account`
  - `id: Long`, `iban: String`, `balance: Double`, `customer: Customer (ManyToOne)`
- `CustomerDto`
  - `id: Long`, `name: String`, `email: String`
- `TransferRequestDto`
  - `fromIban: String`, `toIban: String`, `amount: Double`

## PowerShell ile Örnek İstekler

PowerShell için `Invoke-RestMethod` örnekleri:

```powershell
# Bakiye
Invoke-RestMethod -Method GET -Uri http://localhost:8080/api/bank/balance

# Müşteri oluşturma
$customer = @{ name = "Ada Lovelace"; email = "ada@example.com" } | ConvertTo-Json
Invoke-RestMethod -Method POST -Uri http://localhost:8080/api/customers -ContentType 'application/json' -Body $customer

# Müşteri sorgulama
Invoke-RestMethod -Method GET -Uri http://localhost:8080/api/customers/1

# Transfer
$transfer = @{ fromIban = "TR000000000000000001"; toIban = "TR000000000000000002"; amount = 150.0 } | ConvertTo-Json
Invoke-RestMethod -Method POST -Uri http://localhost:8080/api/transactions/transfer -ContentType 'application/json' -Body $transfer
```

> Hızlı denemeler için H2 Console'dan `accounts` tablosuna uygun `iban` ve `balance` değerlerine sahip kayıtlar ekleyin.

## Geliştirme Notları

- Repository katmanı: `AccountRepository#findByIban`, `CustomerRepository#findByEmail`
- Servis katmanı: `TransactionService#transferMoney`, `CustomerService#getCustomerById|createCustomer`
- `ddl-auto=update` yalnızca geliştirme içindir. Üretimde migration aracı (Flyway/Liquibase) önerilir.

## Yol Haritası / İyileştirmeler

- Global hata yönetimi (`@ControllerAdvice`) ve tutarlı hata yanıtları
- Hesap CRUD uç noktaları (hesap oluşturma/listeleme)
- Basit doğrulamalar (`@Valid`) ve DTO seviyesinde kısıtlar
- Örnek başlangıç verisi (`data.sql` veya `CommandLineRunner`)
- Testler: Servis ve controller katmanı için kapsamlı birim/entegrasyon testleri

## Sonraki Adımlar (Yol Haritası)

- [ ] Modül 4: Hata Yönetimi (Exception Handling)
  - .NET Analojisi: Exception Middleware veya [ApiExceptionFilter]
  - Spring Analojisi: `@ControllerAdvice` ve `@ExceptionHandler` ile global hata yakalama.
    - `RuntimeException` yerine `CustomerNotFoundException` gibi alan-özel istisnalar fırlatıp doğru HTTP durumlarına eşlemek (örn. 404 Not Found).
    - Hata yanıt sözleşmesi: `timestamp`, `path`, `message`, `errorCode` gibi alanlar.

- [ ] Modül 5: Güvenlik (Spring Security)
  - .NET Analojisi: ASP.NET Core Identity ve `[Authorize]`
  - Spring Analojisi: Spring Security; özellikle JWT (JSON Web Token) ile API güvenliği.
    - `SecurityFilterChain` bean konfigürasyonu (örn. `http.csrf().disable()`, yetkilendirme kuralları).
    - Kimlik doğrulama akışı: login → JWT üretimi → header'da taşıma → filtrede doğrulama.
    - Rollere göre uç nokta koruması (örn. `/api/transactions/**` sadece `ROLE_USER`).

- [ ] Modül 6: Test (JUnit & Mockito)
  - .NET Analojisi: xUnit (veya NUnit) ve Moq
  - Spring Analojisi: JUnit 5 ve Mockito.
    - Servis testleri: bağımlılıkları mock'layarak (`@ExtendWith(MockitoExtension.class)`) iş kurallarını doğrulama.
    - Controller testleri: `@WebMvcTest` + `MockMvc` ile HTTP davranışlarını ve doğrulama hatalarını test etme.
    - Repository için slice/entegrasyon testleri (H2 üzerinde minimal veri ile).

- [ ] Modül 7: Yaşam Kalitesi (Lombok, MapStruct, Logging)
  - Lombok: `@Getter`, `@Setter`, `@RequiredArgsConstructor`, `@Builder` ile boilerplate azaltma.
  - MapStruct: .NET'teki AutoMapper muadili; DTO ↔ Entity dönüşümlerini interface tabanlı ve derleme zamanında üretir.
  - Logging: SLF4J/Logback; `.NET ILogger` karşılığı. Anlamlı log seviyeleri, hata detaylarını maskeleme.

---

Bu proje eğitim/demonstrasyon amaçlıdır.

# Fabrika Stok ERP (Spring Boot)

Bu belge, projeyi **Docker üzerinde PostgreSQL** ile yerelde ayağa kaldırmak için gereken tüm adımları ve yapılandırma detaylarını anlatır.

## Gereksinimler

| Yazılım | Not |
|--------|-----|
| **Java 17** | `pom.xml` içinde `java.version` 17. `java -version` ile doğrulayın. |
| **Maven 3.9+** | Bağımlılıklar Maven Central’dan iner. |
| **Docker Desktop** (Windows/macOS) veya **Docker Engine + Compose** (Linux) | PostgreSQL ve pgAdmin konteynerleri için zorunlu. |

İnternet erişimi: İlk `mvn` çalıştırmasında kütüphaneler indirilir.

---

## Depo yapısı (klon sonrası)

GitHub’dan klonladığınızda kök dizinde `fabrika` adlı Maven modülü bulunur. **Docker ve Spring komutlarını bu modülün içinde** (`pom.xml` ve `docker-compose.yml` ile aynı klasörde) çalıştırın:

```bash
cd fabrika
```

Aşağıdaki tüm `docker compose` ve `mvn` örnekleri bu `fabrika` klasörü için yazılmıştır.

---

## Docker Compose ile PostgreSQL ve pgAdmin

`docker-compose.yml` dosyası iki servis ve kalıcı veri için bir volume tanımlar.

### Servis: `db` (PostgreSQL)

| Özellik | Değer |
|--------|--------|
| **Docker imajı** | `postgres:15-alpine` |
| **Konteyner adı** | `fabrika_db` |
| **Ağdaki DNS adı** | `db` (aynı Compose ağındaki diğer konteynerler `db` ile bağlanır) |
| **Konteyner içi port** | `5432` (PostgreSQL varsayılanı) |
| **Bilgisayarınıza yayılan port** | `5435` → eşleme `5435:5432` |
| **Veritabanı adı** | `stok_takip_db` |
| **Kullanıcı** | `postgres` |
| **Şifre** | `123` |
| **Kalıcılık** | `postgres_data` adlı Docker volume; konteyner silinse bile volume silinmedikçe veriler kalır |
| **Sağlık kontrolü** | `pg_isready -U postgres -d stok_takip_db` — veritabanı hazır olunca `healthy` olur |

**Yerel makineden JDBC (Spring Boot bilgisayarda çalışıyorsa):**

- URL: `jdbc:postgresql://localhost:5435/stok_takip_db`
- Kullanıcı: `postgres`
- Şifre: `123`

Port **5435** bilinçli seçilmiştir; makinenizde başka bir PostgreSQL 5432 kullanıyorsa çakışma olmaz.

### Servis: `pgadmin` (pgAdmin 4)

| Özellik | Değer |
|--------|--------|
| **Docker imajı** | `dpage/pgadmin4` |
| **Konteyner adı** | `fabrika_pgadmin` |
| **Web arayüzü** | Tarayıcıda `http://localhost:8081` |
| **İlk giriş e-postası** | `admin@admin.com` |
| **İlk giriş şifresi** | `admin` |
| **Bağımlılık** | `db` servisi `healthy` olana kadar pgAdmin başlatılmaz |

**pgAdmin içinden PostgreSQL’e bağlanırken** (Register → Server):

- **Host**: `db` (localhost değil; pgAdmin konteynerinin içinden veritabanına giden adres servis adıdır)
- **Port**: `5432`
- **Maintenance database**: `stok_takip_db`
- **Username**: `postgres`
- **Password**: `123`

### Ağ ve volume

- **Ağ**: `fabrika-net` (bridge). Servisler birbirine servis adıyla erişir.
- **Volume**: `postgres_data` → PostgreSQL veri dizini `/var/lib/postgresql/data`.

---

## Adım adım: veritabanını başlatma

1. Docker Desktop’ı açın ve hazır olduğundan emin olun.
2. Modül klasörüne girin:

   ```bash
   cd fabrika
   ```

3. Konteynerleri arka planda başlatın:

   ```bash
   docker compose up -d
   ```

4. Durumu kontrol edin:

   ```bash
   docker compose ps
   ```

   `fabrika_db` satırında **(healthy)** görmelisiniz.

5. İsteğe bağlı: sadece veritabanı (pgAdmin olmadan):

   ```bash
   docker compose up -d db
   ```

### Durdurma ve temizlik

- Durdurma (veri volume’da kalır):

  ```bash
  docker compose down
  ```

- Durdurma ve **anonim olmayan** volume’ları da silme (dikkat: veritabanı dosyaları gider):

  ```bash
  docker compose down -v
  ```

---

## Spring Boot uygulamasını PostgreSQL ile çalıştırma

Varsayılan profilde `application.properties` **localhost:5435** üzerinden PostgreSQL kullanır. Önce yukarıdaki gibi `docker compose up -d` çalıştırılmış olmalı.

```bash
cd fabrika
mvn spring-boot:run "-Dmaven.test.skip=true"
```

Windows PowerShell için projede `run.ps1` betiği vardır:

```powershell
cd fabrika
.\run.ps1
```

Uygulama varsayılan olarak **http://localhost:8080** adresinde dinler.

### Yapılandırma dosyaları (özet)

| Dosya | Amaç |
|--------|------|
| `src/main/resources/application.properties` | Yerel geliştirme: `localhost:5435`, PostgreSQL, JPA `ddl-auto=update`, springdoc OpenAPI 3.0. |
| `src/main/resources/application-docker.properties` | İleride uygulama aynı Compose ağında ayrı bir konteynerde çalışırsa JDBC host **`db`**, port **`5432`**. Aktifleştirmek için `--spring.profiles.active=docker`. |
| `src/main/resources/application-dev.properties` | Docker olmadan **H2 bellek** veritabanı. Profil: `dev`. |

Docker’sız hızlı deneme:

```bash
mvn spring-boot:run "-Dmaven.test.skip=true" "-Dspring-boot.run.profiles=dev"
```

veya `.\run-dev.ps1`.

---

## API ve dokümantasyon

| Kaynak | URL |
|--------|-----|
| OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| Swagger UI | http://localhost:8080/swagger-ui.html (çoğu kurulumda `/swagger-ui/index.html` adresine yönlendirir) |
| Sağlık kontrolü | http://localhost:8080/api/v1/system/health |

---

## Sık karşılaşılan sorunlar

**`Connection refused` (PostgreSQL)**  
Docker çalışmıyor veya `docker compose up -d` yapılmamış. Önce `docker compose ps` ile `fabrika_db` durumuna bakın.

**Port 5435 veya 8080 kullanımda**  
Aynı portu kullanan başka programı kapatın veya `docker-compose.yml` / `application.properties` içinde portu değiştirip her iki yeri de tutarlı tutun.

**pgAdmin’de 401 veya giriş sorunu**  
`docker-compose.yml` içinde `PGADMIN_CONFIG_SERVER_MODE: "False"` kullanmayın; web arayüzü için sunucu modu uygun değildir. Güncel dosyada bu ayar yoktur; eski bir imaj/cache varsa `docker compose up -d --force-recreate pgadmin` deneyin.

**Swagger boş veya hata**  
Uygulama güncel mi; tarayıcı önbelleğini temizleyin veya gizli pencerede `http://localhost:8080/swagger-ui/index.html` açın.

---

## Güvenlik notu

`docker-compose.yml` ve `application.properties` içindeki şifreler **yalnızca yerel geliştirme** içindir. Üretim ortamında güçlü şifreler, gizli yönetimi (ör. ortam değişkenleri veya Docker secrets) ve ağ kısıtlamaları kullanın.

---

## Özet komutlar

```bash
git clone https://github.com/cetinkarasar/fabrika-stok-erp.git
cd fabrika-stok-erp
cd fabrika
docker compose up -d
mvn spring-boot:run "-Dmaven.test.skip=true"
```

İlk `cd` satırı, klonladığınız klasör adına göre değişebilir (`git clone ... benim-projem` gibi). Önemli olan `pom.xml` ve `docker-compose.yml` dosyalarının bulunduğu **`fabrika`** alt dizinine girmenizdir.

Tarayıcı: API **http://localhost:8080**, pgAdmin **http://localhost:8081**.

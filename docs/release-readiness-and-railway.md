# Első release és Railway-kitelepítés

_Ellenőrzés dátuma: 2026-08-19. Auditált verzió: a távoli [`main` ág `8c43ceb` commitja](https://github.com/Zsolten/nisztor-bukovina-platform/tree/8c43cebe9e0eac5025c778419be307db35b52c1f) és az abban lévő [Requirements_updated.pdf](https://github.com/Zsolten/nisztor-bukovina-platform/blob/8c43cebe9e0eac5025c778419be307db35b52c1f/docs/Requirements_updated.pdf). A helyi checkout jelenleg régebbi (`4eca0bf`), ezért kitelepítés előtt ellenőrizni kell, hogy valóban a távoli `main` legyen a forrás._

## Rövid válasz

**Demó release-ként igen, kiadható állapot közelében van. A friss requirement PDF szerinti teljes P0 MVP-ként még nem kész.**

A legerősebb részek már megvannak: két panzió és többnyelvű tartalom, foglalási kalkuláció és kérelem, vendégoldali lemondás, e-mail/outbox infrastruktúra, védett adminfelület, booking- és tartalomszerkesztés, csillagtúra-térkép, útvonal-cache, valamint localStorage-os kedvencek. A repó 31 Flyway-migrációt, 41 backend- és 25 frontend-tesztfájlt tartalmaz; a CI ezeket futtatja. **A jelenlegi CI-eredményt és a futó rendszert ebben az auditban nem ellenőriztem, szolgáltatást és tesztcsomagot nem indítottam.**

Ajánlott első topológia:

```text
Látogató
   |
   v
Vercel: React/Vite frontend + statikus képek
   |
   | /api/* rewrite
   v
Railway: Spring Boot backend  --->  Railway PostgreSQL
          |        |
          |        +-------------> SMTP szolgáltató
          +----------------------> Google Routes API
```

## MVP-állapot

| Terület | Állapot | Bizonyíték / eltérés |
|---|---:|---|
| Két panzió, szobák, árlista, három nyelv | Kész közeli | Publikus lista/részletoldal, fordítási táblák és admin szerkesztők megvannak. |
| Foglalási kalkuláció és kérelem | Kész közeli | Backend újraszámolás, idempotency key, validáció és 30 fős határ megvan. |
| Vendég kezelési link és lemondás | Részleges | Lekérdezés és lemondás van; a PDF P0 `FR-BOOK-008` szerinti módosítási endpoint/UI nincs. |
| E-mail értesítések | Implementálva, élőben igazolandó | DB-outbox, retry worker, token és vendég/admin levelek megvannak; valódi SMTP-konfigurációval smoke test kell. |
| Admin | Kész közeli | JWT, BCrypt, logout/revocation, login rate limit, booking-, tartalom- és turizmuskezelés van. Egyetlen `ADMIN` szerep van, ami megfelel a friss PDF-nek; abban nincs külön szerkesztői szerepkör. |
| Csillagtúrák | Részleges | Két seedelt túra, programpontok, térkép, Google Routes cache és admin editor van. A PDF körülbelül tíz túrát, külön közvetlen túra-URL-t, indulási/visszaérkezési időt, nehézséget és teljes idővonalat kér. A seedelt turisztikai tartalom jelenleg csak magyar; román/angol lekéréskor nincs fallback. |
| Kedvencek | Részleges | A `favoriteStarTours` JSON-tárolás, hozzáadás/eltávolítás és hibás adat kezelése megvan. A P0 külön kedvencek oldal nincs. |
| Publikus booking rate limit | Hiányzik | Bucket4j jelenleg admin loginhoz és túraútvonalhoz látszik bekötve; a PDF P0 IP/e-mail/napi booking limitje nincs a publikus booking controller előtt. |
| Ár- és adószabályok | Requirement-konfliktus | A PDF P0-ként kér érvényességi időszakot, szezonális dézsaárat, 11%-os adót és 1%-os idegenforgalmi adót a kalkulációban. A kód a booking-adószámítást későbbi migrációban eltávolítja; árperiódus és szezonális szolgáltatásár sem látszik. Ha ezek tudatosan nem részei az első release-nek, a PDF-et kell újrabaseline-olni. |

### Döntés

- **„Első bemutatható release”**: igen, ha az alábbi kitelepítési blokkolókat lezárod, és a hiányzó PDF-P0 elemeket dokumentáltan következő release-re teszed.
- **„A Requirements_updated.pdf minden P0 pontja teljesült”**: nem igazolható a jelenlegi kódból.

## Release előtti kötelező lista

1. **Verzió rögzítése:** a Railway és Vercel ugyanazt a `main` commitot deployolja. A helyi checkout ne legyen a release alapja, amíg nincs szinkronban.
2. **Railway-port:** a backend jelenleg csak `SERVER_PORT`-ot olvas, Railway pedig `PORT`-ot ad. Módosítandó:

   ```yaml
   server:
     port: ${PORT:${SERVER_PORT:8080}}
   ```

3. **Production admin létrehozása:** a meglévő bootstrap `@Profile("dev")`. Productionben ne kapcsold be a `dev` profilt; készíts egyszer futó, production-safe provisionert vagy ellenőrzött BCrypt-hashsel admin rekordot.
4. **Vercel API rewrite:** a frontend mindenhol relatív `/api` URL-t használ, és nincs `vercel.json`. Explicit rewrite kell a Railway backendhez.
5. **Publikus booking rate limit:** implementáld vagy dokumentáltan vedd ki a P0 release-scope-ból. Éles foglalásnál ezt nem hagynám el.
6. **Képek optimalizálása:** a `frontend/public` kb. 68 MiB. A kezdőoldal négy eager hero-képe együtt kb. 15,5 MiB; a legnagyobb JPEG kb. 10,4 MiB. Készíts megfelelő méretű WebP/AVIF variánsokat és `srcset`-et.
7. **Éles smoke test:** health, Flyway, HU/RO/EN publikus oldalak, quote + booking, e-mail, kezelési link, admin login/logout, booking workflow, túra és közvetlen SPA-URL frissítés.
8. **Dokumentáció frissítése:** a gyökér README és a traceability fájl jóval le van maradva a megvalósítástól.

## Railway: backend + PostgreSQL

Railway-projektben két service kell: `Postgres` és `backend`.

Backend beállítások:

| Mező | Érték |
|---|---|
| Source | GitHub repository, `main` |
| Root Directory | `/backend` |
| Build Command | `./gradlew bootJar --no-daemon` |
| Start Command | `java -jar build/libs/bukovina-platform-backend-0.0.1-SNAPSHOT.jar` |
| Healthcheck Path | `/actuator/health` |
| Public domain | Generate Domain |

Minimális változók; a `Postgres` namespace-et a tényleges service nevére kell cserélni:

```properties
DB_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
DB_USERNAME=${{Postgres.PGUSER}}
DB_PASSWORD=${{Postgres.PGPASSWORD}}
ADMIN_JWT_ISSUER=nisztor-bukovina-platform
ADMIN_JWT_SECRET=<veletlen-32-byte-Base64>
APP_PUBLIC_BASE_URL=https://<frontend-domain>
APP_ADMIN_BASE_URL=https://<frontend-domain>
```

Értesítésekhez még:

```properties
NOTIFICATIONS_ENABLED=true
BOOKING_NOTIFICATION_TOKEN_ENCRYPTION_KEY=<veletlen-32-byte-Base64-AES-kulcs>
MAIL_HOST=<smtp-host>
MAIL_PORT=587
MAIL_USERNAME=<smtp-user>
MAIL_PASSWORD=<smtp-password>
MAIL_FROM_ADDRESS=<felado-email>
MAIL_STARTTLS_ENABLE=true
```

Túraútvonalhoz:

```properties
GOOGLE_ROUTES_API_KEY=<backend-re-korlatozott-kulcs>
```

A frontend böngészőkulcsai (`VITE_GOOGLE_MAPS_API_KEY`, opcionálisan `VITE_GOOGLE_MAPS_MAP_ID`) továbbra is a Vercel build environmentbe kerüljenek, megfelelő domain/API restrictionnel.

## Vercel vagy Railway a frontendhez?

**Technikailag mindkettő működik.** Railwayen a `/frontend` rootból Vite build és Caddy SPA fallback kell. Külön frontend service-t azonban ennél az alkalmazásnál most nem választanék.

### Ajánlás

- **Nem kereskedelmi disszertációs/demó használat:** maradjon Vercelen. Ingyenes CDN-t, preview deployt és a 68 MiB statikus asset kiszolgálását leveszi a Railway számláról.
- **Valódi üzleti panzióoldal/foglalás:** a Vercel Hobby hivatalosan csak személyes, nem kereskedelmi használatra engedélyezett. Itt Vercel Pro kell, vagy át lehet vinni a statikus frontendet Railwayre.
- **Ha Railwayre viszed:** vagy könnyű Caddy service-ként deployold, vagy építsd a statikus frontendet a Spring Boot artifactba. A külön Node dev server productionben nem jó megoldás. A képeket előbb mindenképp optimalizáld.

Vercelen a `frontend/vercel.json` ajánlott váza:

```json
{
  "$schema": "https://openapi.vercel.sh/vercel.json",
  "rewrites": [
    {
      "source": "/api/:path*",
      "destination": "https://<backend>.up.railway.app/api/:path*"
    },
    {
      "source": "/(.*)",
      "destination": "/index.html"
    }
  ]
}
```

## Mit jelent a Railway $5 Hobby a látogatókra?

Railway nem látogatót, hanem tényleges RAM-, CPU-, volume- és egress-használatot számláz. A Hobby $5/hó, és ebben $5 usage credit van. A jelenlegi hivatalos egységárak:

- RAM: **$10 / GB / hó**
- CPU: **$20 / vCPU / hó**
- hálózati egress: **$0,05 / GB**
- volume: **$0,15 / GB / hó**

Az alábbi csak tervezési modell, nem mért production adat:

| Átlagos backend + DB használat | Becsült resource-költség | Havi számla |
|---|---:|---:|
| 0,375 GB RAM + 0,01 vCPU + 1 GB volume | kb. $4,10 | $5 minimum |
| 0,60 GB RAM + 0,02 vCPU + 1 GB volume | kb. $6,55 | kb. $6,55 |
| 0,75 GB RAM + 0,05 vCPU + 2 GB volume | kb. $8,80 | kb. $8,80 |

Egy Spring Boot JVM és egy PostgreSQL adatbázis miatt a **$5 inkább határeset, mint biztos plafon**. Első hónapra **$7–10** Railway-költséggel terveznék, majd 7–14 nap Metrics adat alapján pontosítanék.

Ha a frontend és a képek Vercelen maradnak, egy feltételezett látogató 10 könnyű API-kéréssel, összesen 250 KB backend egress-szel és 0,5 CPU-másodperccel csak kb. **$0,000016** változó Railway-költséget jelent. Ebben a leegyszerűsített modellben:

| Havi látogató | Becsült plusz Railway traffic-költség |
|---:|---:|
| 10 000 | kb. $0,16 |
| 20 000 | kb. $0,32 |
| 50 000 | kb. $0,80 |

Ez alapján **10–50 ezer könnyű havi látogató reális nagyságrend lehet**, de nem terhelésteszt-eredmény és nem SLA. A tényleges korlátot előbb a JVM/DB alap RAM-ja, a lekérdezések, az egyidejűség, az SMTP és a Google API-k használata adja, nem a látogatószám.

A Vercel Hobby 100 GB/hó Fast Data Transfert tartalmaz. A jelenlegi kb. 15,5 MiB-os eager kezdőoldali hero-letöltéssel ez elméletben már nagyjából **6 ezer teljesen új, cache nélküli kezdőoldal-látogatásnál** elfogyhat. Képoptimalizálás után ez többszörösére nőhet. Ha ugyanezeket a képeket Railway szolgálná ki, 10 000 ilyen letöltés önmagában kb. 162 GB, vagyis kb. $8,10 egress lenne.

### Várható havi összköltség

| Felállás | Nagyságrend | Megjegyzés |
|---|---:|---|
| Vercel Hobby + Railway backend/DB | $5–10 | Csak nem kereskedelmi demó/personal használatnál megfelelő. |
| Vercel Pro + Railway backend/DB | kb. $25–30-tól | Valódi üzleti használatnál tiszta, kevés üzemeltetési munka. |
| Railway backend/DB + Railway static frontend | kb. $6–15 alacsony forgalomnál | Lehet olcsóbb a Vercel Prónál, de az egress és a CDN/cache beállítás fontos. |

## Képtárolás a következő fázisban

A mostani, verziózott statikus képek maradhatnak a frontend buildben az első demóhoz. Adminból feltölthető jövőbeli képeket ne PostgreSQL-ben és ne a Railway service ideiglenes fájlrendszerén tárold. Railway Bucket S3-kompatibilis objektumtár használható presigned upload/download URL-lel; jelenlegi ára $0,015/GB/hó, a bucket egress díjmentes. Mivel a bucket privát, publikus képeknél cache/CDN vagy kontrollált presigned URL stratégia kell.

## Hivatalos források

- [Railway pricing és egységárak](https://docs.railway.com/pricing/plans)
- [Railway PostgreSQL változók](https://docs.railway.com/databases/postgresql)
- [Railway variable reference](https://docs.railway.com/variables/reference)
- [Railway monorepo deploy](https://docs.railway.com/guides/deploying-a-monorepo)
- [Railway Spring Boot deploy](https://docs.railway.com/guides/spring-boot)
- [Railway React/Vite és SPA routing](https://docs.railway.com/guides/spa-routing-configuration)
- [Railway Storage Buckets](https://docs.railway.com/storage-buckets)
- [Vercel Hobby feltételek](https://vercel.com/docs/plans/hobby)
- [Vercel pricing és limitek](https://vercel.com/pricing)
- [Vercel rewrites](https://vercel.com/docs/routing/rewrites)

## Javasolt következő lépés

Először egy kis **release/deployment hardening PR** készüljön: Railway `PORT`, production admin provisionálás, Vercel rewrite, publikus booking rate limit és képtömörítés. Utána staging Railway DB+backend, majd a fenti smoke test. A PDF P0-eltérésekről külön scope-döntést kell hozni: vagy bekerülnek az első release-be, vagy az updated requirements új verziójában egyértelműen későbbre kerülnek.

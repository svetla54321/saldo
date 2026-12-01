# Deploy na besplatne servise

Frontend je na Vercelu, backend na Renderu (Docker), a baza na Neonu. Vercel prosljeđuje `/api/*` na Render, pa je sve na jednoj domeni i kolačići za prijavu rade bez CORS-a.

Render backend nakon 15 minuta bez prometa zaspe. Prvo otvaranje nakon toga traje do minute, a frontend za to vrijeme sam ponavlja zahtjev. Provjera cijene dizela se ne gubi: ako je backend spavao u 7:30, provjera se pokrene čim se probudi.

## 1. GitHub

Na github.com napravi prazan privatni repozitorij `saldo`, bez README-a i `.gitignore`-a. Render i Vercel deployaju iz njega.

## 2. Neon (baza)

1. Prijava na neon.tech preko GitHub računa.
2. Novi projekt `saldo`, regija AWS Europe Central (Frankfurt), Postgres 18.
3. Na "Connect" isključi "Connection pooling" i zapiši host, ime baze, korisnika i lozinku.

Spring traži JDBC adresu bez korisnika i lozinke:

```
jdbc:postgresql://<host>/<baza>?sslmode=require
```

Primjer: `jdbc:postgresql://ep-cool-name-123456.eu-central-1.aws.neon.tech/neondb?sslmode=require`.

### Prijenos lokalnih podataka (po želji)

Napravi ovo prije prvog pokretanja na Renderu, dok je Neon baza prazna. Dump sadrži i Flywayevu tablicu, pa Flyway poslije neće ništa ponovo izvoditi.

```bash
docker compose exec -T db pg_dump -U saldo --no-owner --no-acl saldo > saldo-backup.sql
docker run --rm -i postgres:18 psql "postgresql://<korisnik>:<lozinka>@<host>/<baza>?sslmode=require" < saldo-backup.sql
```

## 3. Lozinka za prijavu

```bash
docker run --rm httpd:2.4-alpine htpasswd -nbBC 12 "" 'tvoja-duga-lozinka' | tr -d ':\n'
```

Ispis (počinje s `$2y$12$`) je vrijednost za `SALDO_AUTH_PASSWORD_HASH`. Aplikacija je javna na internetu i nema zaštitu od pogađanja, pa uzmi dugu lozinku.

## 4. Render (backend)

1. Prijava na render.com preko GitHub računa.
2. New, pa Blueprint, pa odaberi repozitorij `saldo`. Render pročita `render.yaml`.
3. Upiši vrijednosti koje traži:
   - `SPRING_DATASOURCE_URL`: JDBC adresa iz koraka 2
   - `SPRING_DATASOURCE_USERNAME` i `SPRING_DATASOURCE_PASSWORD`: s Neona
   - `SALDO_AUTH_USERNAME`: npr. `luka`
   - `SALDO_AUTH_PASSWORD_HASH`: iz koraka 3
   - `SALDO_AUTH_REMEMBER_ME_KEY` Render generira sam.
4. Prvi build traje nekoliko minuta. Gotovo je kad https://saldo-api-ej52.onrender.com/actuator/health/readiness vrati `{"status":"UP"}`.

Ako je ime `saldo-api` zauzeto, Render da drugu adresu. Tu adresu onda upiši u `frontend/vercel.json` i pushaj.

## 5. Vercel (frontend)

1. Prijava na vercel.com preko GitHub računa.
2. Add New, pa Project, pa uvezi repozitorij `saldo`.
3. Root Directory postavi na `frontend`. Framework (Vite), build i output Vercel prepozna sam.
4. Deploy. Aplikacija je na adresi koju Vercel pokaže, npr. `https://saldo-xyz.vercel.app`.

Svaki push na `main` ponovo deploya i Vercel i Render.

## 6. Buđenje u 7:25 (po želji)

Bez ovog koraka cijena dizela se provjeri kad prvi put otvoriš aplikaciju nakon 7:30. Ako želiš da bude spremna ranije, na cron-job.org napravi posao:

- URL: `https://saldo-api-ej52.onrender.com/actuator/health/readiness`
- Vrijeme: svaki dan u 7:25, vremenska zona Europe/Zagreb

Poziv probudi backend, a zakazana provjera u 7:30 se onda izvede normalno.

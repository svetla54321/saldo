# Saldo

Lokalna aplikacija za praćenje troškova zajedničkog prijevoza Ivanić-Grad - Zagreb. Dani iz tjednog rasporeda (pon, uto, čet) računaju se sami. Upisuju se samo odstupanja: kad vozim ja, kad ne idemo zajedno, drukčiji kilometri ili jedan smjer. Gorivo i ENC dijele se 50 : 50, a uplata kolegi zaključava sve dane do datuma presjeka.

Java 25, Spring Boot 4.1, PostgreSQL 18, Flyway · React 19, TypeScript, Vite · Docker Compose

## Pokretanje

Treba samo Docker Desktop.

```bash
cp .env.example .env
docker compose up -d --build
```

Aplikacija je na http://localhost:3000. Prijava s primjerom iz `.env.example` je `luka` / `saldo`. Prvo pokretanje traje nekoliko minuta jer se grade slike. Backend se diže do dvije minute, a frontend se pokrene tek kad je backend spreman.

Zaustavljanje:

```bash
docker compose down
```

Podaci ostaju u volumenu `saldo_db-data`. Brišu se samo s `docker compose down -v`.

Portovi, lozinka baze i prijava mijenjaju se u datoteci `.env`.

## Prijava

Korisnik je jedan i zadaje se kroz tri varijable:

- `SALDO_AUTH_USERNAME`: korisničko ime
- `SALDO_AUTH_PASSWORD_HASH`: bcrypt hash lozinke
- `SALDO_AUTH_REMEMBER_ME_KEY`: tajni ključ za kolačić "zapamti me", najmanje 32 znaka

Hash i ključ za svoju lozinku:

```bash
docker run --rm httpd:2.4-alpine htpasswd -nbBC 12 "" 'moja-lozinka' | tr -d ':\n'
openssl rand -hex 32
```

U `.env` hash ide u jednostruke navodnike jer sadrži `$`. Profil `local` ima svoje testne vrijednosti (`luka` / `saldo`) u `application-local.yaml`.

## Razvoj

Treba JDK 25, Node 24 i Docker.

1. Baza: `docker compose up -d db`
2. Backend: pokreni `SaldoApplication` iz IntelliJ-a s profilom `local` ili `./mvnw spring-boot:run -Dspring-boot.run.profiles=local` u `backend/`. Swagger UI je na http://localhost:8080/swagger-ui.html.
3. Frontend: `cd frontend`, `npm ci`, `npm run dev`, pa http://localhost:5173.

U profilu `local` Flyway sam obriše i ponovno izgradi bazu ako se skripta migracije promijeni. Do prvog stvarnog korištenja shema se mijenja izravno u `V01` i `V02`, a nakon toga samo novim migracijama.

## Deploy

Besplatno na Vercel, Render i Neon. Koraci su u [documentation/deploy.md](documentation/deploy.md).

## Sigurnosna kopija

```bash
docker compose exec -T db pg_dump -U saldo saldo > saldo-backup.sql
```

Vraćanje u praznu bazu:

```bash
docker compose exec -T db psql -U saldo -d saldo < saldo-backup.sql
```

## Odluke

- **Vožnje se ne spremaju unaprijed.** Kalendar se za svaki upit izračuna iz rasporeda, odsutnosti, blagdana i upisanih odstupanja. Zato promjena rasporeda, kilometara ili cijene odmah vrijedi za sve nezaključane dane.
- **Poravnanje zamrzava iznose.** Za svaki dan do datuma presjeka sprema se cijeli izračun (km, litre, cijena, ENC, udio). Kasnije promjene cijena ne diraju te dane. Zadnje poravnanje može se poništiti.
- **Prednost za jedan dan:** upisano odstupanje, pa odsutnost, pa blagdan, pa raspored. Blagdan i godišnji na isti dan ne oduzimaju se dvaput.
- **Blagdani se računaju** prema Zakonu o blagdanima, uključujući Uskrs, Uskrsni ponedjeljak i Tijelovo (Uskrs + 60 dana). Dodatni neradni dani upisuju se kao odsutnost.
- **ENC ovisi o uređaju u autu.** Kolega ima prepaid: 21,74 %, a od 1. 11. do 31. 3. 33,48 %. Moj Audi ima standardnih 21,74 %. Iznos po prolasku zaokružuje se na cent kao kod HAC-a.
- **Novac** je u bazi `numeric`, a u Javi `BigDecimal`. Gorivo i udio računaju se na 6 decimala, a saldo se zaokružuje jednom, na kraju (`HALF_UP`).
- **Cijena dizela s Ministarstva.** Svako jutro u 7:30 aplikacija dohvati `https://mzoe-gor.hr/data.json`. Za svaku postaju u Ivanić-Gradu uzme najjeftiniji eurodizel, pa medijan tih cijena. Ako nema postaja u mjestu, uzme medijan za cijelu Hrvatsku. Vrijednosti izvan 0,80 - 4,00 €/L odbacuju se jer ih u podacima ima. Rezultat je prijedlog koji se prihvaća ili odbacuje. U postavkama se može uključiti automatska primjena promjena do 10 %. Odbačena cijena se ne predlaže ponovno.
- **U `fuel_price` jedinstveni indeks** vrijedi samo za važeće cijene (`status = 'ACTIVE'`), jer prijedloga i odbijenih cijena za isti dan može biti više.
- **Prijava preko kolačića "zapamti me".** Spring Security form login, a nakon prijave kolačić vrijedi 30 dana. Kolačić je potpisan ključem iz varijable, pa prijava preživi restart backenda. Obična sesija u memoriji bi se izgubila svaki put kad besplatni hosting uspava backend. CSRF zaštita je uključena: frontend čita `XSRF-TOKEN` kolačić i šalje ga u zaglavlju `X-XSRF-TOKEN`. Promjena lozinke poništi sve stare kolačiće.
- **Osobe su enum** (`ME`, `COLLEAGUE`), a ne tablica, jer ih uvijek ima točno dvije.
- **Nema automatskih testova.** Aplikacija je mali osobni alat, pa se promjene provjeravaju pokretanjem.

## Nije napravljeno

- Izvoz i uvoz JSON sigurnosne kopije iz sučelja. Za sada se koristi `pg_dump`.
- Uređivanje ENC tarifa iz sučelja. Tarife se mijenjaju u tablici `toll_tariff`.
- Dohvat cijene benzina. Oba auta su dizelaši, pa se automatski provjerava samo eurodizel.
- Pristup s mobitela izvan kućne mreže.

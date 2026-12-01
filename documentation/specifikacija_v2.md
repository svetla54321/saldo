# Prijevoz na posao: specifikacija v2

Verzija 2.0, 13. 10. 2026. Zamjenjuje prvu specifikaciju (`specifikacija_aplikacije_prijevoz_na_posao.md`) tamo gdje se razlikuju. Iz prve verzije ostaju formule, ENC tarife i pravila zaokruživanja. Rekonstrukcija prošlosti, razine pouzdanosti i potvrđivanje svake vožnje se izbacuju.

## 1. Što aplikacija radi

Aplikacija prati zajedničke vožnje na relaciji Ivanić-Grad - Zagreb od odabranog datuma nadalje i računa koliko dugujem kolegi. Trošak čine samo gorivo i ENC cestarina, a dijeli se 50 : 50.

Polazi od zadanog rasporeda: ponedjeljkom, utorkom i četvrtkom vozi kolega svojim autom i on plaća gorivo i ENC. Svaki takav dan se automatski računa kao odvožen. Unosim samo odstupanja: kad vozim ja, kad ne idemo zajedno, kad idemo izvan rasporeda ili samo u jednom smjeru. Godišnji i bolovanje unosim kao razdoblje, a blagdani se znaju unaprijed i aplikacija ih sama postavlja.

Kad platim kolegi, označim to kao poravnanje. Sve vožnje do tog datuma se zaključaju i više ne ulaze u obračun.

Aplikacija radi lokalno, na mom računalu i s mojom bazom. Nema prijave ni drugih korisnika.

### Početno stanje

| Parametar | Vrijednost |
|---|---|
| Početak praćenja | 13. 10. 2026. (uključivo) |
| Početni saldo | 0,00 €, sve prije je plaćeno |
| Raspored | pon, uto, čet, vozi kolega |
| Relacija | Ivanić-Grad - Zagreb, 75 km povratno, 2 ENC prolaza |
| Kolegin auto | Škoda Octavia 2026, 2.0 TDI, 120 KS, dizel, 3,8 L/100 km |
| Moj auto | Audi A4 2016, 2.0 TDI, dizel, 5,0 L/100 km (pretpostavka, treba izmjeriti) |
| ENC | Kolega ima prepaid: 21,74 %, a od 1. 11. do 31. 3. sezonskih 33,48 % |
| Osnovna cestarina | 1,70 € po prolasku, I. skupina |
| Eurodizel | 1,84 €/L od 6. 10. 2026. (Gorivo.hr) |
| Udio | 50 : 50 |

Potrošnja od 3,8 L/100 km je kolegina procjena iz prve verzije. Nije bilo provjereno odnosi li se na Octaviju, pa je treba potvrditi s putnog računala. Za Audi nema podatka. 5,0 L/100 km je radna vrijednost za autocestu i grad dok se ne izmjeri.

### Promjene u odnosu na prvu verziju

| Prva verzija | Ova verzija |
|---|---|
| Rekonstrukcija ožujak - listopad 2026. | Prošlost se ne prati. Postoji samo opcionalni početni saldo |
| Dva puta tjedno, dani nepoznati | Pon, uto, čet kao zadani raspored koji se može mijenjati |
| Svaka vožnja se mora potvrditi | Dan iz rasporeda računa se kao odvožen dok ga ne promijenim |
| Razine pouzdanosti cijena i troška | Izbačeno. Uz cijenu se pamti samo izvor |
| Segmenti vožnje (više vožnji u danu) | Izbačeno. Dan ima smjer: povratno, samo jutro ili samo popodne |
| Uplate kao zasebne stavke u saldu | Uplata je poravnanje koje zaključava sve vožnje do datuma |
| React PWA, IndexedDB u pregledniku | Spring Boot + PostgreSQL lokalno, React sučelje |

## 2. Pojmovi

**Zadani dan** je dan koji odgovara tjednom rasporedu, nije blagdan i nije u odsutnosti. Ako za njega nema unosa, računa se kao povratna vožnja kolegin autom koju je platio kolega.

**Unos dana** mijenja zadano ponašanje za jedan datum. Može reći da nismo išli, da sam vozio ja, da je vožnja bila samo u jednom smjeru ili da smo išli na dan izvan rasporeda. Brisanjem unosa dan se vraća na zadano.

**Smjer** zamjenjuje segmente iz prve verzije. Segment je tamo značio da se jedan dan može sastojati od više odvojenih vožnji, na primjer ujutro vozi kolega, a popodne se vraćam sam ili s nekim drugim. Za dvoje ljudi s fiksnom relacijom to je previše. Dovoljno je da dan ima smjer (povratno, samo u Zagreb ili samo iz Zagreba), a kilometri i broj ENC prolazaka slijede iz smjera. Za rijedak slučaj kad je jutro vozio kolega, a popodne ja, upisuju se ručni iznosi i napomena.

**Pouzdanost** je u prvoj verziji označavala je li trošak izračunat iz stvarnog računa ili iz procjene (mjesečni prosjek, pretpostavljena potrošnja). Ta razlika je bila važna za rekonstrukciju prošlosti. Za buduće vožnje dogovor je da se računa po zadanim parametrima, pa se pouzdanost izbacuje. Uz svaku cijenu goriva ostaje samo izvor (ručno, Ministarstvo, EU bilten), da se vidi odakle je broj.

**Otvoreni saldo** je zbroj mog neto udjela za sve vožnje od zadnjeg poravnanja do danas, plus ostatak iz zadnjeg poravnanja. Pozitivan znači da ja dugujem kolegi, a negativan da kolega duguje meni.

**Projekcija** je procjena za ostatak mjeseca: dani iz rasporeda koji još nisu prošli, po trenutno važećim cijenama. Prikazuje se odvojeno i nikad ne ulazi u saldo.

**Poravnanje** je uplata s datumom presjeka. Sve vožnje zaključno s tim datumom dobivaju zamrznute iznose i više se ne mijenjaju, ni kad se naknadno promijeni cijena ili raspored.

## 3. Obračun

### 3.1. Trošak jednog dana

```text
km          = 75 za povratno, 37,5 za jedan smjer, ili ručni iznos
litre       = km * potrošnja_vozila(datum) / 100
gorivo      = litre * cijena_dizela(datum)
enc_prolaz  = zaokruži_na_cent(osnovna_cestarina * (1 - enc_popust(datum)))
enc         = enc_prolaz * broj_prolazaka     (2 povratno, 1 jedan smjer, 0 bez autoceste)
ukupno      = gorivo + enc
moj_udio    = ukupno * 0,5
moj_neto    = moj_udio - ono što sam ja platio
```

Ručni iznos goriva ili ENC-a za dan ima prednost pred formulom.

Zadano je da vozač plaća gorivo i ENC. Kad vozi kolega, `moj_neto = +ukupno / 2`. Kad vozim ja svojim autom, `moj_neto = -ukupno / 2`, a računa se s potrošnjom mog auta. Ako je ENC platio onaj koji nije vozio, to se upisuje u unos dana i obračun ide po stvarnom platitelju.

### 3.2. Saldo

```text
otvoreni_saldo = početni_saldo (samo prije prvog poravnanja)
               + ostatak iz zadnjeg poravnanja
               + suma(moj_neto) za sve vožnje od zadnjeg poravnanja do danas
```

### 3.3. Zaokruživanje

- Novac u bazi kao `numeric`, u Javi `BigDecimal`, u sučelju samo prikaz.
- ENC po prolasku zaokružen na cent (HAC tako tereti).
- Gorivo i udio se računaju bez zaokruživanja. Saldo se zaokružuje jednom, na kraju, na 2 decimale, `HALF_UP`.
- Kod poravnanja se zamrzava iznos svakog dana na 4 decimale i ukupni iznos na 2 decimale.

### 3.4. Primjer s današnjim cijenama

Pretpostavke su vrijednosti iz početnog stanja: 75 km, eurodizel 1,84 €/L, ENC 1,33 € po prolasku do 31. 10., a 1,13 € od 1. 11. do 31. 3.

| Stavka | Vozi kolega, listopad | Vozi kolega, studeni - ožujak | Vozim ja, listopad |
|---|---:|---:|---:|
| Litre | 2,85 L | 2,85 L | 3,75 L |
| Gorivo | 5,244 € | 5,244 € | 6,90 € |
| ENC | 2,66 € | 2,26 € | 2,66 € |
| Ukupno po danu | 7,904 € | 7,504 € | 9,56 € |
| Moj neto | +3,952 € | +3,752 € | -4,78 € |

Za dane kad vozim ja pretpostavka je da plaćam ENC sa svog uređaja po standardnom popustu. Ako nemam ENC, cestarina je 1,70 € po prolasku.

Od 13. 10. do 31. 12. 2026. raspored pon/uto/čet daje 8 dana u listopadu, 13 u studenom i 14 u prosincu. Blagdani do kraja godine (1. 11. nedjelja, 18. 11. srijeda, 25. i 26. 12. petak i subota) ne padaju na dane iz rasporeda, a godišnji preko blagdana još nije unesen. Ako svaki dan vozi kolega, moj udio je 31,62 € za ostatak listopada, 48,78 € za studeni i 52,53 € za prosinac.

## 4. Raspored, odsutnosti i blagdani

### 4.1. Tjedni raspored

Pravilo rasporeda ima dane u tjednu, zadanog vozača i razdoblje važenja (`od`, opcionalno `do`). Početno pravilo je pon, uto, čet, vozi kolega. Promjena rasporeda (na primjer od siječnja pon, sri, čet) dodaje novo pravilo od datuma i zatvara staro. Zaključani dani se ne mijenjaju.

### 4.2. Odsutnosti

Razdoblje `od` - `do` uključivo, s vrstom (godišnji, bolovanje, rad od kuće, ostalo) i osobom. Odsutnost bilo koga od nas dvoje znači da taj dan nema zajedničke vožnje. Ako unutar odsutnosti ipak postoji unos dana s vožnjom, vožnja se računa, a u kalendaru se prikaže upozorenje.

### 4.3. Blagdani

Aplikacija sama generira hrvatske blagdane za svaku godinu prema Zakonu o blagdanima, spomendanima i neradnim danima: fiksne datume i one vezane za Uskrs (Uskrs, Uskrsni ponedjeljak, Tijelovo = Uskrs + 60 dana). Mogu se dodati i dodatni neradni dani tvrtke.

Blagdani koji padaju na dane iz rasporeda:

| Datum | Blagdan | Dan |
|---|---|---|
| 29. 3. 2027. | Uskrsni ponedjeljak | ponedjeljak |
| 27. 5. 2027. | Tijelovo | četvrtak |
| 22. 6. 2027. | Dan antifašističke borbe | utorak |
| 5. 8. 2027. | Dan pobjede i domovinske zahvalnosti | četvrtak |
| 1. 11. 2027. | Svi sveti | ponedjeljak |
| 18. 11. 2027. | Dan sjećanja na žrtve Domovinskog rata | četvrtak |

Blagdan, odsutnost i unos dana se ne zbrajaju. Dan ili ima vožnju ili nema, pa nema dvostrukog odbitka.

### 4.4. Prednost pravila za jedan datum

1. Unos dana, ako postoji.
2. Odsutnost.
3. Blagdan.
4. Tjedni raspored.
5. Inače nema vožnje.

## 5. Cijene

### 5.1. Gorivo

Cijena goriva je zapis s vrstom goriva, cijenom, datumom od kojeg vrijedi i izvorom. Za dan se uzima zadnja cijena čiji je datum važenja jednak ili raniji od tog dana. Nova cijena utječe samo na nezaključane dane od svog datuma nadalje.

Provjereni izvori:

| Izvor | Što daje | Za što ga koristiti |
|---|---|---|
| Ministarstvo gospodarstva, `https://mzoe-gor.hr/data.json` | Trenutne cijene na svim postajama u Hrvatskoj (oko 900 postaja), JSON, bez povijesti. U Ivanić-Gradu ima više postaja | Glavni automatski izvor |
| Europska komisija, Weekly Oil Bulletin | Tjedni nacionalni prosjek s porezima, XLSX, objava četvrtkom, povijest od 2005. | Rezerva i provjera |
| Ručni unos | Cijena s računa ili s totema | Uvijek dostupno, ima prednost |

Ministarstvov JSON nije dokumentiran kao javni API i nema objavljenih uvjeta korištenja. Struktura je `postajas[].cjenici[] {gorivo_id, cijena}`, a vrsta goriva se nalazi preko `gorivos` i `vrsta_gorivas` (eurodizel s aditivima i bez njih su različite vrste). Uočeni problemi u podacima:

- pojedine cijene su očito pogrešne (eurodizel 13,08 €/L, 1,31 €/L);
- `lat` i `long` su zamijenjeni;
- poslužitelj vraća `Last-Modified` iz lipnja 2026., a medijan eurodizela bez aditiva u datoteci je 1,72 €/L, dok Gorivo.hr za listopad navodi 1,84 €/L. Datoteka je možda zastarjela ili se cijene objavljuju drugdje. Prije implementacije treba provjeriti mijenja li se sadržaj iz dana u dan.

Zato automatika samo predlaže, a ja odlučujem:

1. Dnevni posao (`@Scheduled`, jednom ujutro) i gumb "Provjeri cijenu" dohvate JSON.
2. Izračuna se cijena eurodizela bez aditiva za odabrane postaje (zadano: postaje u Ivanić-Gradu, inače medijan za Hrvatsku). Odbacuju se vrijednosti izvan raspona 0,80 - 4,00 €/L.
3. Ako se razlikuje od važeće cijene za više od 0,005 €, nastaje prijedlog.
4. U postavkama biram način rada: "pitaj me" (zadano) ili "primijeni automatski ako je promjena manja od 10 %". Veća promjena uvijek traži potvrdu.
5. Ako je izvor nedostupan ili se tjednima ne mijenja, u sučelju se vidi datum zadnje uspješne provjere.

U Hrvatskoj Vlada uredbom određuje najviše maloprodajne cijene naftnih derivata (zadnja je u NN 102/2026), pa se cijene mijenjaju skokovito, obično utorkom. Tjedna provjera bi bila dovoljna, a dnevna ništa ne košta.

### 5.2. ENC

ENC tarifa ima osnovnu cijenu po prolasku (1,70 € za Ivanić Grad - Zagreb istok, I. skupina), popust i razdoblje važenja. Tarifa je vezana uz ENC uređaj, ne uz relaciju, jer kolega i ja možemo imati različite modele. Kolega ima prepaid, pa njegov profil ima 21,74 % i sezonsko pravilo od 33,48 % za 1. 11. - 31. 3. koje se ponavlja svake godine. Moj profil je zadano standardnih 21,74 %. HAC nema javni API za cjenik ni za osobna terećenja, pa se promjene unose ručno. Cestarine se rijetko mijenjaju.

### 5.3. Potrošnja vozila

Svako vozilo ima potrošnju s datumom važenja. Kad se potrošnja izmjeri, dodaje se nova vrijednost od tog datuma, a stari dani ostaju na staroj. Oba auta su dizelaši, pa se za oba uzima ista cijena eurodizela. Model podržava i benzin za slučaj promjene auta.

## 6. Poravnanje

1. Na pregledu stoji otvoreni saldo i gumb "Poravnaj".
2. Biram datum presjeka (zadano danas) i vidim popis dana koji ulaze, s iznosima.
3. Upisujem uplaćeni iznos (zadano jednak saldu), datum uplate i smjer (ja kolegi ili kolega meni).
4. Potvrdom nastaje zapis poravnanja sa zamrznutim stavkama po danu. Razlika između salda i uplate (na primjer zaokruženo na 50 €) prenosi se kao ostatak u sljedeći otvoreni saldo.
5. Zaključani dani su u kalendaru označeni lokotom i ne mogu se mijenjati.
6. Zadnje poravnanje se može poništiti. Tada se dani otključaju i ponovno računaju.

## 7. Zasloni

Sučelje je na hrvatskom, s brojevima i datumima u hrvatskom formatu (`1.234,56 €`, `13. 10. 2026.`). Mora jednako dobro raditi na mobitelu i na računalu.

**Pregled.** Velika kartica s otvorenim saldom i smjerom duga, ispod nje broj vožnji i iznos od zadnjeg poravnanja, projekcija do kraja mjeseca, trenutna cijena dizela s izvorom i datumom provjere te graf mjesečnih troškova. Brze akcije: "Danas nismo išli", "Danas vozim ja", "Poravnaj".

**Kalendar.** Mjesečni prikaz. Svaki dan nosi oznaku stanja: kolega vozi, ja vozim, nismo išli, odsutnost, blagdan, izvan rasporeda, zaključano. Prošli dani se razlikuju od budućih. Klik na dan otvara bočnu ploču (na mobitelu ploču odozdo) s unosom dana.

**Unos dana.** Odabir jednim dodirom: vozi kolega, vozim ja, nismo išli. Za vožnju se bira smjer (povratno, samo u Zagreb, samo iz Zagreba) i po potrebi kilometri za taj dan. Napredni dio ima tko je platio ENC, ručne iznose i napomenu. Odmah se vidi izračun: litre, gorivo, ENC i moj udio.

**Odsutnosti.** Popis razdoblja ispod kalendara i dodavanje novog s datumima od i do.

**Cijene.** Vremenska linija cijena dizela, prijedlozi koji čekaju potvrdu, ručni unos, kilometri relacije od datuma, potrošnja vozila i ENC tarife.

**Poravnanja.** Otvorene vožnje, povijest uplata i poništavanje zadnjeg poravnanja.

**Postavke.** Početak praćenja, početni saldo, udio, automatska primjena cijena i tjedni raspored.

### Vizualni smjer

- Mirna neutralna podloga, jedna naglasna boja, svijetla i tamna tema prema sustavu.
- Font Inter ili Geist, brojevi s `tabular-nums` da se iznosi poravnaju.
- Saldo je najveći element na ekranu. Zeleno kad meni duguju, neutralno kad dugujem ja, bez crvene za normalno stanje.
- Kartice s blagim rubom umjesto teških sjena, zaobljenja 12 - 16 px.
- Na mobitelu donja navigacija s pet stavki (Pregled, Kalendar, Cijene, Poravnanja, Postavke), na računalu bočna.
- Kratke animacije kod promjene stanja dana i salda, bez animacija radi animacija.
- Prazna stanja i greške napisane kao rečenica koja kaže što napraviti.

Odobreni prototip je u `prototip.html`.

## 8. Tehnologija

| Dio | Izbor |
|---|---|
| Backend | Java 25, Spring Boot 4.1, Spring Web MVC, Spring Data JPA, Flyway, Lombok, MapStruct, springdoc |
| Baza | PostgreSQL 18 u Docker Composeu |
| Frontend | React 19, TypeScript, Vite, React Router, vlastiti CSS iz prototipa |
| Pokretanje | `docker compose up -d --build`: baza, backend i nginx s frontendom na http://localhost:3000 |

Umjesto Tailwinda i shadcn/ui frontend koristi stilove iz odobrenog prototipa, a podatke dohvaća malim vlastitim klijentom, kao u projektu `large_scale_browser_based_file_system`. Automatskih testova nema, na zahtjev. Obračun je provjeren usporedbom s brojevima iz ove specifikacije.

Aplikacija radi na računalu, pa je unos s mobitela moguć samo u istoj mreži.

### Struktura projekta

```text
transport/
  backend/           Spring Boot aplikacija
  frontend/          React aplikacija
  compose.yaml       baza, backend i frontend
  documentation/
```

Backend paketi po funkcionalnosti, svaki s podpaketima `api`, `dto`, `domain`, `mapper`, `repository`, `service`, `validator`, `exception`:

- `cost`: čisti obračun jednog dana (`TripCostCalculator`), bez Springa i baze.
- `calendar`: raspored, odsutnosti, blagdani, unosi dana i `DayPlanner` koji za raspon datuma izračuna dane.
- `pricing`: vozila i potrošnja, kilometri relacije, ENC tarife, cijene goriva i dohvat s Ministarstva.
- `settlement`: poravnanja i zamrznute stavke.
- `overview`: podaci za početni ekran.
- `settings`: postavke.

## 9. Model podataka

| Tablica | Važna polja |
|---|---|
| `app_settings` | jedan red: `tracking_start`, `opening_balance`, `my_share`, `fuel_auto_apply`, `last_fuel_check_at`, `last_fuel_check_failed` |
| `vehicle` | `owner` (`ME`, `COLLEAGUE`), `name`, `fuel_type`, `toll_profile` (`STANDARD`, `PREPAID`) |
| `vehicle_consumption` | `vehicle_id`, `valid_from`, `liters_per_100km` |
| `route_distance` | `valid_from`, `round_trip_km` |
| `toll_tariff` | `profile`, `valid_from`, `base_one_way`, `discount`, `seasonal_discount` |
| `fuel_price` | `fuel_type`, `valid_from`, `price`, `source`, `status` (`ACTIVE`, `PROPOSED`, `REJECTED`), `fetched_at` |
| `schedule_rule` | `valid_from`, `valid_to`, `weekdays`, `driver` |
| `absence` | `person`, `type`, `start_date`, `end_date`, `note` |
| `day_entry` | `day` (jedinstven), `status`, `driver`, `direction`, `km`, `toll_payer`, `fuel_amount`, `toll_amount`, `note` |
| `settlement` | `cutoff_date`, `amount_due`, `amount_paid`, `paid_on`, `payer`, `carry_over`, `note` |
| `settlement_line` | `settlement_id`, `day`, `driver`, `direction` i cijeli izračun dana (km, litre, cijena, gorivo, ENC, udio, neto) |

Osobe nisu tablica nego enum jer ih uvijek ima točno dvije. Blagdani se ne spremaju nego računaju. Vožnje iz rasporeda se ne spremaju unaprijed. Kalendar se za svaki upit izračuna iz pravila rasporeda, odsutnosti, blagdana i unosa dana. Spremaju se samo odstupanja i zamrznute stavke poravnanja. Zato promjena rasporeda, kilometara ili cijene sama ispravi sve nezaključane dane, a zaključani ostaju kakvi su bili.

### Kilometri

Kilometri se mijenjaju na dva mjesta:

- **Relacija** (Cijene, kartica "Relacija"): nova povratna udaljenost od datuma, na primjer 78 km od 1. 11. Vrijedi za sve nezaključane dane od tog datuma. Jedan smjer je pola povratne udaljenosti.
- **Jedan dan** (unos dana u kalendaru, polje "Kilometri"): vrijedi samo za taj dan, na primjer za obilazak. Prazno polje znači udaljenost relacije.

## 10. API

Sve putanje počinju s `/api/v1`. Swagger UI je u profilu `local` na http://localhost:8080/swagger-ui.html.

| Metoda i putanja | Svrha |
|---|---|
| `GET /overview` | Saldo, današnji dan, projekcija, mjeseci, cijena dizela |
| `GET /calendar?from=&to=` | Izračunati dani s troškom i stanjem, najviše 400 dana |
| `PUT /days/{day}` | Spremi unos dana |
| `DELETE /days/{day}` | Vrati dan na raspored |
| `POST /days/{day}/preview` | Izračunaj dan bez spremanja |
| `GET/POST /absences`, `DELETE /absences/{id}` | Odsutnosti |
| `GET /holidays?year=` | Blagdani u godini |
| `GET/POST /schedule-rules` | Tjedni raspored od datuma |
| `GET/POST /fuel-prices`, `GET /fuel-prices/state` | Cijene goriva |
| `POST /fuel-prices/check` | Dohvati cijenu s Ministarstva sada |
| `POST /fuel-prices/{id}/accept`, `/reject`, `DELETE /fuel-prices/{id}` | Odluka o prijedlogu, brisanje |
| `GET /vehicles`, `POST /vehicles/{id}/consumptions` | Vozila i potrošnja od datuma |
| `GET/POST /route-distances` | Kilometri relacije od datuma |
| `GET /toll-tariffs` | ENC tarife |
| `GET /settlements`, `GET /settlements/preview?cutoff=` | Povijest i pregled prije poravnanja |
| `POST /settlements`, `DELETE /settlements/latest` | Poravnaj, poništi zadnje |
| `GET/PUT /settings` | Postavke |

Greške su `application/problem+json` s poljima `code`, `requestId` i, kod validacije, `errors`.

## 11. Validacija i rubni slučajevi

| Situacija | Ponašanje |
|---|---|
| Unos dana na blagdan ili u odsutnosti | Dopušten, dan se u kalendaru označi točkom |
| Unos dana za zaključan datum | 409 `DAY_LOCKED`. Treba poništiti poravnanje |
| Unos dana prije početka praćenja | 409 `DAY_BEFORE_TRACKING_START` |
| Dan iz rasporeda u budućnosti | Projekcija, ne ulazi u saldo |
| Danas | Ulazi u saldo, osim ako je označeno "nismo išli" |
| Nova cijena ili kilometri s datumom u prošlosti | Mijenjaju samo nezaključane dane od tog datuma |
| Promjena rasporeda | Novo pravilo od datuma, staro se zatvara dan prije |
| Odsutnost s `od` nakon `do` | 400 `DATE_RANGE_REVERSED` |
| Vožnja bez vozača ili smjera | 400 `DRIVER_REQUIRED`, `DIRECTION_REQUIRED` |
| Kilometri izvan 0,1 - 500, potrošnja izvan 1 - 30, cijena izvan 0,80 - 4,00 | 400 |
| Uplata 0 € ili manje | 400 `AMOUNT_OUT_OF_RANGE` |
| Presjek prije prvog otvorenog dana ili poslije danas | 409 `CUTOFF_OUT_OF_RANGE` |
| Promjena početka ili početnog salda nakon prvog poravnanja | 409 `OPENING_STATE_LOCKED` |
| `3,8` i `3.8` u poljima | Isti broj |
| Promjena ljetnog i zimskog vremena | Sve po `LocalDate`, zona Europe/Zagreb |

## 12. Provjereni izračuni

Ovi brojevi provjereni su na pokrenutoj aplikaciji:

| Slučaj | Rezultat |
|---|---|
| Kolega vozi, listopad | 2,85 L, gorivo 5,244 €, ENC 2,66 €, moj neto +3,952 € |
| Kolega vozi samo iz Zagreba, studeni | 37,5 km, 1 prolaz od 1,13 €, moj neto +1,876 € |
| Vozim ja, 82 km | 4,1 L, ukupno 10,20 €, moj neto -5,10 € |
| Moj udio u studenom i prosincu 2026. | 48,78 € i 52,53 € |
| Tijelovo 2027. | 27. 5. 2027. |
| Saldo 3,95 €, uplata 4,00 € | Ostatak -0,05 €, dan zaključan, poništavanje vraća saldo na 3,95 € |
| Kilometri relacije 78 od 1. 11. | Dan 2. 11. računa 78 km |

## 13. Stanje

Napravljeno je sve iz poglavlja 1 - 7 osim stavki ispod.

Nije napravljeno:

- izvoz i uvoz JSON sigurnosne kopije iz sučelja (za sada `pg_dump`, upute su u README-u);
- uređivanje ENC tarifa iz sučelja;
- automatski dohvat cijene benzina;
- izvoz poravnanja u CSV.

## 14. Otvorena pitanja

| Pitanje | Zadano dok se ne odgovori |
|---|---|
| Kolika je stvarna potrošnja Octavije? | 3,8 L/100 km |
| Kolika je stvarna potrošnja Audija? | 5,0 L/100 km |
| Imam li ja ENC i koji model? | Standardni ENC, 21,74 % |
| Cijena dizela iz postaja u Ivanić-Gradu ili prosjek za Hrvatsku? | Postaje u Ivanić-Gradu |
| Treba li unos s mobitela izvan kućne mreže? | Ne |

## 15. Izvori

- HAC, cjenik A3 s ulazom Ivanić Grad: https://www.hac.hr/hr/cestarina/cjenik/a3?entry=Ivani%C4%87+Grad
- HAC, ENC popusti: https://www.hac.hr/hr/odnosi-s-javnoscu/novosti/ujednaceni-popusti-za-sve-enc-korisnike
- Ministarstvo gospodarstva, tražilica cijena goriva: https://mzoe-gor.hr/ (podaci: https://mzoe-gor.hr/data.json)
- Europska komisija, Weekly Oil Bulletin: https://energy.ec.europa.eu/data-and-analysis/weekly-oil-bulletin_en
- Gorivo.hr, cijena dizela: https://www.gorivo.hr/cijena-dizela
- Uredba o utvrđivanju najviših maloprodajnih cijena naftnih derivata, NN 102/2026: https://www.zakon.hr/c/vijest/1420910/nn-102-2026-%2814.9.2026.%29%2C-uredba-o-utvrdivanju-najvisih-maloprodajnih-cijena-naftnih-derivata

Izvori cijena i podaci iz JSON-a Ministarstva provjereni su 13. 10. 2026.

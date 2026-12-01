# Aplikacija za evidenciju i obračun troškova zajedničkog prijevoza na posao

**Detaljna funkcionalna i tehnička specifikacija (PRD + obračunska pravila)**  
**Verzija:** 1.0 · **Stanje informacija:** 12. listopada 2026. · **Jezik:** hrvatski · **Valuta:** EUR · **Vremenska zona:** Europe/Zagreb

> **Svrha:** izraditi aplikaciju koja dokazivo, po datumima, računa koliko jedna osoba duguje drugoj za zajednički prijevoz na posao. Aplikacija mora razlikovati stvarne vožnje od procjena; povijesne cijene goriva od današnje cijene; ENC tarife od nominalnih cestarina; izostanke i godišnje odmore od odrađenih vožnji; te međusobna dugovanja od već izvršenih uplata.

## 1. Sažetak zahtjeva iz razgovora

Dvoje kolega dijeli troškove zajedničkog prijevoza između Ivanić-Grada i Zagreba. Za jedan radni dan ukupno prijeđu približno **75 km u oba smjera**. Voze se prosječno **dva puta tjedno**, ali konkretni dani nisu potvrđeni. Najčešće vozi kolega, povremeno vozi i korisnik. Dogovor je podjela **50 : 50**, i to **samo goriva i stvarno plaćene cestarine**. Ne uračunavaju se održavanje, gume, servis, amortizacija, osiguranje niti vrijednost vremena.

Za povijesni obračun bitno je razdoblje **od 4. ožujka 2026. do 12. listopada 2026., uključujući oba datuma**. Iz tog razdoblja potrebno je isključiti **cijeli srpanj** te **pola kolovoza** zbog godišnjeg odmora. Nije potvrđeno je li se radilo o prvoj ili drugoj polovici kolovoza; primjer u dokumentu koristi **1.–15. kolovoza samo kao ilustrativnu pretpostavku**. Potrebno je pravilno tretirati hrvatske blagdane i nekoliko dana kada je korisnik osobno vozio.

### 1.1. Poznato, pretpostavljeno i nepoznato

| Parametar | Vrijednost | Status / komentar |
|---|---:|---|
| Početak praćenja | 2026-03-04 | Korisnički podatak |
| Datum posljednjeg obračuna | 2026-10-12 | Trenutačni presjek; nakon toga aplikacija može nastaviti s evidencijom |
| Relacija | Ivanić-Grad – Zagreb | Poznato, ali konkretna polazna/odredišna adresa nije potvrđena |
| Dnevna povratna udaljenost | 75 km | Korisnička procjena; omogućiti ispravak po datumu |
| Prosječna učestalost | 2 povratna odlaska/tjedno | Procjena, **nije evidencija stvarnih datuma** |
| Broj sudionika | 2 | Korisnik i kolega |
| Podjela zajedničkih troškova | 50 % / 50 % | Dogovor |
| Kolegin automobil | Peugeot 308, 2020., dizel | Korisnički podatak; motor nije potvrđen |
| Kolegina stvarna potrošnja | oko 4 L/100 km, čak i manje | Prema korisniku, nije preuzeto s putnog računala |
| Radna vrijednost potrošnje | 3,8 L/100 km | **Pretpostavka** za primjere; uređivati |
| Gorivo | Eurodizel | Poznato |
| Cestarina po smjeru bez popusta | 1,70 € | HAC, A3 Ivanić Grad → Zagreb istok, I. skupina |
| Cestarina povratno bez popusta | 3,40 € | Dva smjera |
| Način naplate | ENC | Poznato; točan model i stvarno terećenje treba potvrditi |
| Uobičajeni ENC popust | 21,74 % | HAC-ov standardni popust; nije automatski 25 % |
| Sezonski ENC popust | 33,48 % | Za odgovarajući prepaid model od 1. 11. do 31. 3. |
| Godišnji u srpnju | Cijeli mjesec | Korisnički podatak |
| Godišnji u kolovozu | Pola mjeseca | **Nepoznata konkretna polovica/datumi** |
| Dani kada je korisnik vozio | Nekoliko dana | **Broj i datumi nisu poznati** |
| Stvarni datumi ostalih vožnji | Nepoznati | Nužni za točan obračun |
| Dosadašnje uplate kolegi | Nepoznate | Moraju se moći unijeti |
| Troškovi održavanja | 0 € | Izričito isključeni iz ugovorenog obračuna |

**Važna odluka proizvoda:** prikazati broj kao **konačni dug** samo ako su sve relevantne vožnje, vozači, cijene i uplate potvrđeni. U protivnom ga jasno označiti kao **procjenu**.

---

## 2. Provjerene vanjske činjenice i izvori

### 2.1. Cestarina

HAC-ov cjenik za ulaz **Ivanić Grad**, izlaz **Zagreb istok**, **I. skupinu vozila** navodi **1,70 € po smjeru**, odnosno **3,40 € za dvije naplate** bez popusta. Peugeot 308 bez prikolice u pravilu odgovara I. skupini; aplikacija svejedno treba omogućiti izbor kategorije vozila.

**Izvor:** [HAC – cjenik A3, ulaz Ivanić Grad](https://www.hac.hr/hr/cestarina/cjenik/a3?entry=Ivani%C4%87+Grad).

HAC navodi **21,74 % standardnog popusta za laka vozila** na odgovarajućim ENC modelima i **33,48 % sezonskog popusta od 1. studenoga do 31. ožujka za prepaid model**. Korisnikova tvrdnja o 25 % može opisivati vlastitu procjenu ili poseban efekt plaćanja, ali ne treba je automatski tretirati kao službenu stopu.

**Izvori:** [HAC – ujednačeni ENC popusti](https://www.hac.hr/hr/odnosi-s-javnoscu/novosti/ujednaceni-popusti-za-sve-enc-korisnike), [HAC – ENC](https://www.hac.hr/hr/cestarina/enc).

#### Konkretna nominalna i snižena cijena

| Režim | Obračun | Po smjeru, zaokruženo | Povratno, dva prolaza |
|---|---|---:|---:|
| Bez ENC-a | 1,70 € | 1,70 € | 3,40 € |
| Standardni ENC 21,74 % | 1,70 × (1 − 0,2174) | 1,33 € | 2,66 € |
| Sezonski prepaid ENC 33,48 % | 1,70 × (1 − 0,3348) | 1,13 € | 2,26 € |
| Hipotetski ENC 25 % | 1,70 × (1 − 0,25) | 1,28 €* | 2,56 €* |

\*Kod hipotetskih 25 % postoje različiti ishodi zaokruživanja: **2,55 €** kada se popust obračuna na ukupan povratni iznos i zaokruži jednom; **2,56 €** kada se svaki iznos od 1,275 € zasebno zaokruži na 1,28 €. Zato je **stvarno terećenje ENC-a po prolazu najviši izvor istine**, a ne aritmetička pretpostavka.

**Bitna razlika:** uplata 50 € na ENC račun nije trošak konkretne vožnje; trošak su **prolasci i pripadajuća terećenja**. Nadoplatu ENC-a nikada ne smijemo ponovno pribrojiti tim prolascima.

### 2.2. Povijesne cijene eurodizela

Ovo su vrijednosti dostupne na Gorivo.hr u trenutku izrade dokumenta. Riječ je o **povijesnim mjesečnim prosjecima**; nisu dokaz što je plaćeno na određenoj benzinskoj postaji niti su zamjena za cijenu na računu za gorivo.

| Mjesec 2026. | Prosječni eurodizel, €/L | Napomena |
|---|---:|---|
| Ožujak | 1,60 | Koristiti od 4. 3. nadalje |
| Travanj | 1,80 | Povijesni mjesečni prosjek |
| Svibanj | 1,69 | Povijesni mjesečni prosjek |
| Lipanj | 1,59 | Povijesni mjesečni prosjek |
| Srpanj | 1,62 | U predmetnom razdoblju nema zajedničkih vožnji zbog godišnjeg |
| Kolovoz | 1,78 | Ovisi o točnim datumima godišnjeg |
| Rujan | 1,85 | Povijesni mjesečni prosjek |
| Listopad, do 12. 10. | 1,84 | Dosadašnji listopadski podatak, ne konačni prosjek cijelog mjeseca |

**Izvori:** [Gorivo.hr – povijest cijena goriva](https://www.gorivo.hr/povijest-cijena-goriva), [Gorivo.hr – kretanje cijene dizela](https://www.gorivo.hr/cijena-dizela). Prema potonjem izvoru, 6. 10. 2026. prikazana je promjena prosječne cijene dizela na 1,84 €/L.

Aplikacija treba imati **više razina preciznosti** za cijenu: stvarna cijena s računa → ručno potvrđena cijena za datum → dnevna/tjedna povijesna cijena → mjesečni prosjek → unaprijed postavljena procjena. Izvor i razina pouzdanosti moraju biti vidljivi.

### 2.3. Hrvatski blagdani u relevantnom razdoblju

| Datum 2026. | Dan u tjednu | Blagdan | Treba li izostaviti vožnju? |
|---|---|---|---|
| 6. 4. | ponedjeljak | Uskrsni ponedjeljak | Samo ako je bila planirana vožnja, a nije se išlo |
| 1. 5. | petak | Praznik rada | Isto |
| 30. 5. | subota | Dan državnosti | Obično bez utjecaja na raspored pon.–pet. |
| 4. 6. | četvrtak | Tijelovo | Samo ako je bila planirana vožnja, a nije se išlo |
| 22. 6. | ponedjeljak | Dan antifašističke borbe | Isto |
| 5. 8. | srijeda | Dan pobjede i domovinske zahvalnosti i Dan hrvatskih branitelja | Možda već obuhvaćeno godišnjim; bez dvostrukog odbitka |
| 15. 8. | subota | Velika Gospa | Obično bez utjecaja na raspored pon.–pet. |

Uskrs je bio **5. travnja, u nedjelju**. Ni on se ne oduzima kao dodatni radni dan.

**Izvori:** [Hrvatski sabor – zakonski blagdani](https://sabor.hr/hr/cesta-pitanja), [MVEP – kalendar blagdana 2026.](https://mvep.gov.hr/print.aspx?id=277427&url=print).

**Pravilo koje se ne smije prekršiti:** ako je 5. 8. već isključen godišnjim odmorom, ne oduzima se opet zbog blagdana. Ako radni blagdan padne na datum na koji ionako nije bila planirana vožnja, ne oduzima se ništa. Za dane s potvrđenom stvarnom vožnjom ne poništavati vožnju samo zato što je blagdan.

---

## 3. Glavni koncept aplikacije

Aplikacija je **evidencija stvarno ostvarenih zajedničkih putovanja i financijskih transfera**, a ne samo kalkulator `broj_tjedana × dva dana × prosječna cijena`.

Tri odvojena sloja:

1. **Plan**: očekivani dani putovanja, uobičajena učestalost, godišnji i blagdani. Plan služi kao pomoć pri popunjavanju kalendara.
2. **Evidencija**: za svaki datum bilježi se je li putovanje zaista ostvareno, tko je vozio, koji je auto korišten, jesu li oba smjera vožena, te jesu li troškovi stvarni ili procijenjeni.
3. **Financijska knjiga**: trošak dijeli među sudionicima, bilježi tko je što platio i izračunava neto dug nakon uplata i eventualnih korekcija.

**Kritično:** planirana vožnja nikad se ne smije automatski tretirati kao stvarno odvožena bez potvrde; procjena može biti prikazana, ali odvojeno.

### 3.1. Što jest u trošku

- Potrošeno gorivo za stvarnu udaljenost na zajedničkoj relaciji.
- Stvarno naplaćena cestarina/ENC na zajedničkim prolascima.
- Po želji ručna korekcija tih dviju komponenti, uz razlog i zapis izmjene.

### 3.2. Što nije u trošku

- Održavanje, amortizacija, registracija, osiguranje, ulje, gume, pranje.
- Cijeli račun za tankiranje kao trošak jednog dana (osim ako se namjerno koristi model raspodjele računa po prijeđenim kilometrima, što nije zadani način).
- Nadoplata ENC novčanika kao dodatni trošak povrh pojedinačnih prolazaka.
- Odlasci kada korisnik ili kolega putuju sami, osim ako se eksplicitno dogovori drukčije.
- Praznici ili godišnji kao negativne stavke; oni samo **uklanjaju planirane vožnje** koje se nisu dogodile.

---

## 4. Točne matematičke formule

### 4.1. Trošak goriva za jedan povratni odlazak

```text
litre = udaljenost_km × potrosnja_L_na_100km / 100
trosak_goriva = litre × cijena_dizela_EUR_po_L
```

Primjer: `75 × 3,8 / 100 = 2,85 L`. Pri **1,70 €/L** to iznosi **4,845 €**, što se na prikazu može pokazati kao **4,85 €**. Za izračun razdoblja zadržati veću decimalnu preciznost.

Ako je vožnja bila jednosmjerna, zadano koristiti 37,5 km, ali omogućiti izmjenu (npr. druga ruta, privatni usputni kilometri koji se ne dijele).

### 4.2. ENC za svaki pojedini prolazak

```text
enc_po_prolasku = zaokruzi_na_cent(
    osnovna_cestarina_po_prolasku × (1 − enc_popust)
)

ukupan_enc_na_dan = zbroj(stvarnih_prolazaka)
```

Ako postoji stvarno ENC terećenje u centima, koristiti **njega** umjesto formule. Ako se jedan smjer vozio autocestom, a drugi lokalnom cestom, evidentirati samo stvarni ENC prolazak.

### 4.3. Ukupni zajednički trošak

```text
trosak_putovanja = trosak_goriva + ukupan_enc_na_dan
udio_korisnika = trosak_putovanja × 0,50
udio_kolege = trosak_putovanja × 0,50
```

Kod različitih automobilskih parametara koristiti **potrošnju i troškove auta kojim se taj datum stvarno vozilo**. Korisnikov automobil ne smije slijepo naslijediti potrošnju 3,8 L/100 km ako troši drukčije.

### 4.4. Temeljna formula međusobnog dugovanja

Umjesto da se dug računa samo prema identitetu vozača, model mora uzeti u obzir **tko je stvarno platio** pojedini trošak:

```text
saldo_korisnika_po_putovanju =
    korisnikov_dogovoreni_udio_u_trosku
    − iznos_koji_je_korisnik_platio_za_to_putovanje

ukupni_saldo = suma(saldo_korisnika_po_putovanju)
             − suma(uplata_korisnika_kolegi)
             + suma(uplata_kolege_korisniku)
             + suma(rucnih_korekcija_salda)
```

**Konvencija znaka:** pozitivan saldo = **korisnik duguje kolegi**; negativan saldo = **kolega duguje korisniku**; nula = **poravnato**.

Primjeri za jednake udjele i ukupan trošak 8,00 €:

| Tko je što platio? | Obračun korisnika | Promjena salda |
|---|---:|---:|
| Kolega platio svih 8 € | 4 € udjela − 0 € uplata | **+4,00 €** |
| Korisnik platio svih 8 € | 4 € udjela − 8 € uplata | **−4,00 €** |
| Kolega platio 5 € goriva, korisnik 3 € ENC-a | 4 € udjela − 3 € uplata | **+1,00 €** |
| Korisnik uplatio kolegi 20 € za stari dug | Nije nova vožnja | **−20,00 €** |
| Kolega uplatio korisniku 10 € | Nije nova vožnja | **+10,00 €** |

Time se izbjegava zamka da se automatski pretpostavlja kako vozač uvijek plaća sve, iako je drugi možda osobno platio ENC ili gorivo.

### 4.5. Kad korisnik umjesto kolege vozi obojicu

Ako je projekcija prvotno sadržavala *koleginu* vožnju s troškom **C₁**, a korisnik je taj datum zapravo vozio *svojim* autom uz trošak **C₂**, pri plaćanju svega od strane vozača:

```text
izvorno:       + C₁ / 2   (korisnik duguje kolegi)
stvarno:       − C₂ / 2   (kolega duguje korisniku)
razlika:       − (C₁ + C₂) / 2
```

Ako su troškovi jednaki (`C₁ = C₂ = C`), **zamjena jednog datuma smanjuje prethodno projektirani saldo za C**, odnosno oko 7–8 €, a ne samo za pola troška. Ali ako taj datum **nije ni bio pribrojen** u prethodnom izračunu, tada treba unijeti samo novu obvezu `−C₂ / 2`, bez dodatnog oduzimanja zamišljene kolegine vožnje.

Najsigurnija implementacija: **nikad ne računati retroaktivne odbitke 'od oka'**. Za svaki datum postoje samo stvarno obavljene vožnje/segmenti ili nijedna vožnja, i saldo se uvijek iznova generira iz tih zapisa.

### 4.6. Pravila zaokruživanja

- Novac spremati bez pogrešaka binarnih `float` brojeva: decimalni tip u bazi i decimalnu biblioteku u aplikaciji.
- **Stvarno naplaćeni ENC** po prolasku ima već zaokružen iznos u centima; taj iznos ne mijenjati.
- Procijenjene litre i trošak goriva računati s barem 4–6 decimala, bez preranog zaokruživanja.
- Iznos za prikaz pojedinog datuma zaokružiti na 2 decimale, a **ukupni saldo izračunati iz nezaokruženih iznosa pa ga zaokružiti jednom** na 2 decimale.
- Razlika od nekoliko centi između zbroja zasebno zaokruženih dnevnih vrijednosti i ukupnog salda moguća je zbog zaokruživanja; prikazati informativnu napomenu ili u strožem knjigovodstvenom načinu raspodijeliti cent pri mjesečnom zatvaranju.
- Koristiti jedan konzistentan način zaokruživanja, npr. `ROUND_HALF_UP`, dokumentiran u sučelju i testovima.

---

## 5. Primjer izračuna za jedan dan

**Pretpostavke:** 75 km povratno, 3,8 L/100 km, dizel 1,70 €/L, dvije ENC naplate po standardnih 21,74 %, vozač je kolega i on je podmirio gorivo i ENC.

| Stavka | Izračun | Rezultat |
|---|---|---:|
| Potrošeno dizela | `75 × 3,8 / 100` | 2,85 L |
| Cijena goriva | `2,85 × 1,70` | 4,845 € |
| ENC prvi smjer | `round(1,70 × 0,7826, 2)` | 1,33 € |
| ENC drugi smjer | Isto | 1,33 € |
| ENC ukupno | `1,33 + 1,33` | 2,66 € |
| Ukupni trošak | `4,845 + 2,66` | 7,505 € |
| Udio korisnika | `7,505 / 2` | **3,7525 € → 3,75 €** |

Ako je korisnik toga dana vozio obojicu i sam sve platio, **saldo za taj dan iznosi −3,75 €**, uz istu ukupnu cijenu (s malim centnim razlikama ovisno o konačnom obračunskom pravilu).

Pri dizelu od **1,84 €/L**: gorivo `2,85 × 1,84 = 5,244 €`, ENC `2,66 €`, ukupno `7,904 €`, a korisnikov udio **3,952 € → 3,95 €**.

---

## 6. Studija slučaja: procjena za dosadašnje razdoblje

**Razdoblje:** 4. 3. – 12. 10. 2026. **Ovo nije potvrđeni osobni dug**, nego transparentan primjer s potpuno navedenim pravilima.

Za razliku od ranije grubih brojki, ovdje je moguće reproducirati svaki broj. Uzimamo sljedeći *ilustrativni raspored*:

- Putovanja **ponedjeljkom i četvrtkom** (to korisnik **nije potvrdio**).
- **Nema vožnji od 1. do 31. srpnja**, ni **od 1. do 15. kolovoza** (nepoznata polovica kolovoza odabrana samo za primjer).
- Nema putovanja na radne hrvatske blagdane, ako su na planirane dane (6. 4., 4. 6., 22. 6.).
- Za svaki ostali planirani datum uzima se da su **obojica stvarno putovala i da je kolega vozio i platio sve**.
- Potrošnja je **3,8 L/100 km**, ukupna dnevna udaljenost **75 km**, a dizel ima **mjesečnu cijenu** iz tablice.
- Za **ožujak** se **pretpostavlja ispunjavanje uvjeta sezonskog prepaid ENC-a 33,48 %**; za ostale mjesece ENC 21,74 %. Ako kolega nema taj ENC model, obračun treba promijeniti.
- Korisnikove vlastite vožnje i već izvršene uplate **nisu oduzete**, jer datumi i iznosi nisu poznati.

### 6.1. Primjer broja vožnji i obračuna po mjesecima

U prikazanoj tablici mjesečni iznos je polovica ukupnih procijenjenih troškova tog mjeseca, sa zaokruživanjem na 2 decimale.

| Mjesec | Planirani, stvarno uračunati povratni odlasci | Dizel, €/L | Ukupni ENC po danu | Korisnikov mjesečni udio |
|---|---:|---:|---:|---:|
| Ožujak (od 4. 3.) | 8 | 1,60 | 2,26 € | **27,28 €** |
| Travanj | 8 | 1,80 | 2,66 € | **31,16 €** |
| Svibanj | 8 | 1,69 | 2,66 € | **29,91 €** |
| Lipanj | 7 | 1,59 | 2,66 € | **25,17 €** |
| Srpanj | 0 | 1,62 | — | **0,00 €** |
| Kolovoz (od 16. 8.) | 5 | 1,78 | 2,66 € | **19,33 €** |
| Rujan | 8 | 1,85 | 2,66 € | **31,73 €** |
| Listopad (do 12. 10.) | 4 | 1,84 | 2,66 € | **15,81 €** |
| **Ukupno** | **48** | | | **180,39 €** |

Provjera agregata (za ilustraciju): **236,29 € procijenjenog goriva za oba sudionika** + **124,48 € stvarno primijenjenog ENC modela za oba sudionika** = **360,77 € zajedničkih troškova**. Polovica iznosi **180,385 € → 180,39 €**.

Ako u ožujku **nije** vrijedio sezonski popust i umjesto njega se cijelo vrijeme primjenjivao standardni ENC, ovaj ilustrativni rezultat postaje **181,99 €** (8 ožujskih povratnih vožnji × 0,40 € dodatnog ENC-a / 2 = 1,60 €).

Ako je korisnik, primjerice, vozio **tri** navedena dana u travnju umjesto kolege, uz identične troškove oba automobila i jednako plaćanje troškova od strane vozača, prethodni saldo se smanjuje za `3 × 7,79 € = 23,37 €`; ilustrativni neto saldo postaje **157,02 €**, prije eventualnih uplata. Ovo je **računski scenarij**, ne tvrdnja da je korisnik vozio baš te dane.

### 6.2. Zašto prethodno spominjani iznosi nisu konačni

U razgovoru su se redom pojavljivali iznosi oko **325 €**, **264 €**, **240 €**, **191 €** i **185 €**. Oni su se mijenjali jer su naknadno ispravljani potrošnja, ENC popust, godišnji odmor i blagdani. Nisu to iznosi koji se mogu nepobitno potvrditi bez evidencije vožnji. Posebno je pogrešno:

1. koristiti potrošnju **5,3 L/100 km** nakon što je navedena stvarna potrošnja oko **4 L/100 km**;
2. tretirati **25 %** kao opći HAC ENC popust;
3. obračunavati **2 vožnje svakoga tjedna** unatoč godišnjem;
4. oduzimati svaki blagdan kao cijelu izgubljenu vožnju kad ne znamo dane odlazaka;
5. ponovno oduzeti blagdan već obuhvaćen godišnjim;
6. za dan koji je korisnik vozio samo 'odbiti njegovu vožnju' bez pravilnog međusobnog salda;
7. koristiti mjesečni prosjek dizela kao da je dokaz stvarne cijene goriva na svakoj pojedinoj vožnji.

**Zaključak studije:** ilustrativni rezultat **180,39 €** pokazuje što aplikacija izračuna za *točno deklariran* raspored i tarifu. Nije opravdano tvrditi da je taj rezultat stvarni dug. Ako se dani mijenjaju, broj vožnji, njihove cijene, blagdan i korisnikovi odlasci mogu promijeniti saldo.

---

## 7. Funkcionalnosti aplikacije

### 7.1. Početno postavljanje (onboarding)

Korisnik unosi:

- sebe i kolegu (ime/nadimak; nije potreban OIB niti druga osjetljiva identifikacija);
- datum početka evidencije i početni saldo (zadano **0,00 €** ako raniji dug nije dogovoren);
- glavnu relaciju i 75 km povratno;
- vozila i njihove potrošnje, početno kolegin dizel 3,8 L/100 km kao **promjenjivu procjenu**;
- udjele po sudioniku: početno 50 : 50;
- osnovnu cestarinu 1,70 € po smjeru, kategoriju i ENC tarifni profil;
- očekivane dane putovanja ili samo ciljanu učestalost `2 puta tjedno` bez izmišljanja datuma;
- povijesne izostanke (cijeli srpanj i konkretne datume u kolovozu);
- polazni izvor cijena dizela i preferencije zaokruživanja.

Za nepoznato tražiti unos **'Nije poznato'** i označiti izračun kao procjenu; ne prisiljavati proizvoljnu vrijednost.

### 7.2. Kalendar i upravljanje statusom dana

Svakom datumu pridružiti jedan od statusa:

| Status | Značenje | Utjecaj na trošak |
|---|---|---|
| `planned` | Predviđena vožnja | Samo projekcija, ne potvrđeni dug |
| `completed` | Obavljena zajednička vožnja | Ulazi u potvrđeni ili procijenjeni obračun prema pouzdanosti cijena |
| `vacation` | Godišnji/odmor | Bez vožnje ako nema eksplicitnog stvarnog unosa |
| `holiday` | Neradni blagdan | Bez automatski potvrđene vožnje; može imati stvarni unos |
| `sick_leave` | Bolovanje | Bez putovanja |
| `remote_work` | Rad od kuće | Bez putovanja |
| `canceled` | Vožnja otkazana | 0 € |
| `unknown` | Nije poznato | Ne ulazi u potvrđeni dug; može u zasebnu procjenu |

**Napomena:** dan i vožnja nisu ista stvar: na jedan dan mogu se dogoditi dvije odvojene jednosmjerne vožnje, promjena vozača ili izniman usputni trošak. Zato se u bazi koriste zasebni objekti `calendar_day` i `trip`.

Prioritet prikaza za prijedlog rasporeda: potvrđeni unosi > godišnji/bolovanje > blagdan > planirani raspored > nepoznato. **Nikad ne brisati stvarno obavljenu vožnju zbog naknadnog uvoza godišnjeg**; prikazati konflikt koji korisnik treba razriješiti.

### 7.3. Brzi unos dnevne vožnje (5–10 sekundi)

Na datum korisnik može odabrati:

- **Vozio kolega**; **Vozio sam ja**; **Nismo išli**; **Ne znam**.
- Povratno / jedan smjer / dva odvojena segmenta.
- Automobil; automatski predložiti potrošnju tog automobila.
- Udaljenost, dizelsku cijenu i ENC; sve se može ručno prilagoditi.
- Plaćanje: 'sve platio vozač' (zadano) ili prilagođena podjela po stavkama.
- Oznaku `potvrđeno` ili `procjena`, komentar te po potrebi prilog računa.

Unos pojedinog datuma mora biti moguće naknadno ispraviti, uz povijest izmjena.

### 7.4. Upravljanje godišnjim i odsutnostima

Unos intervala `od`–`do` uključivo, tip: godišnji, bolovanje, rad od kuće ili drugo. Mogućnost blokiranja masovnog kreiranja planiranih vožnji. Pri preklapanju s blagdanom stvara se **jedan dan bez vožnje**, a ne dva financijska odbitka. Ako je tijekom godišnjeg ipak bila stvarna zajednička vožnja, ručno potvrđena vožnja ima prednost i dobiva upozorenje.

### 7.5. Povijesne cijene goriva

- Evidencija promjena cijena s datumom početka važenja i datumom kraja važenja (isključivo).
- Ručno dodavanje cijene iz računa ili zapis iz odabranog izvora.
- Uvoz mjesečnih prosjeka za povijesne datume.
- Automatski odabir vrijednosti koja vrijedi na datum vožnje.
- Za svaki izračun vidjeti `izvor_cijene`, `razina_pouzdanosti`, `vrijeme_preuzimanja`.
- Kada se povijesna cijena korigira, zahtijevati pregled utjecaja na zaključane mjesece prije izmjene.
- Ako se cijena naknadno promijeni na izvornoj stranici, **ne smije se tiho promijeniti već potvrđen saldo**.

### 7.6. ENC pravila i stvarna terećenja

- Tablica tarifa s datumima važenja, tarifnom skupinom, tipom ENC računa i popustom.
- Zadano: standardni 21,74 %; sezonski 33,48 % samo uz korisnikovu potvrdu uvjeta.
- Dva naplatna prolaska nisu nužno jednaka: svaki se zasebno evidentira.
- Može se unijeti stvarni skinuti iznos, čime se preskače formula popusta.
- Uvoz/preslikavanje iz ENC izvoda, ako se jednom dobije kompatibilan izvoz.
- **Ne unositi trošak nadoplate kao trošak putovanja**, nego samo eventualno voditi novčanik odvojeno od knjige podijeljenih troškova.

### 7.7. Uplate, poravnanja i zaključavanje razdoblja

- Evidencija uplate s iznosom, datumom, platiteljem, primateljem, opisom i poveznicom na obračun.
- Podržati parcijalnu uplatu, povrat sredstava i storno pogrešne uplate.
- 'Zatvori mjesec' kreira **snapshot ulaznih cijena, vožnji i salda**. Naknadna izmjena otvara novu korekcijsku stavku ili novu verziju, ne briše prethodni trag.
- Prikaz 'potvrđeni saldo', 'procijenjeni budući trošak' i 'ukupno kada bi se procjena ostvarila' kao **tri odvojene brojke**.
- Poseban gumb 'Poravnaj dug' koji ne mijenja povijesne troškove, nego dodaje uplatu.

### 7.8. Izvještaji

Minimalno:

1. **Sažetak**: koliko dugujem / koliko mi duguje, koliko je već plaćeno, potvrđeni i nepotvrđeni dani.
2. **Mjesečni obračun**: broj vožnji po vozaču, litara, gorivo, ENC, ukupno, udio svakoga, neto saldo.
3. **Kalendar**: stvarne, planirane i izostavljene vožnje.
4. **Detalj datuma**: formula, cijena dizela, korišteni ENC popust/izvod, vozilo, platitelj i izmjene.
5. **Rekonstrukcija duga**: saldo na početku + promjene po putovanjima − uplate = saldo na kraju.
6. **Povijesna promjena cijene goriva**: vizualna vremenska linija ili graf s mogućim promjenama izvora.
7. **Izvoz**: CSV (vožnje, stavke, uplate), JSON (backup) i PDF/print obračuna (kasnija faza).

---

## 8. Predloženi korisnički zasloni

### Zaslon A — Nadzorna ploča

```text
PRIJEVOZ NA POSAO                      Listopad 2026.

SALDO: +180,39 €   [PROCJENA — primjer rasporeda]
Pozitivan saldo = ti duguješ kolegi

Ovaj mjesec: 4 zajedničke vožnje  |  15,81 € tvoj udio
Neprovjereno: ? datuma  |  Zadnja uplata: nije unesena

[ + Dodaj vožnju ]  [ + Uplata ]  [ Kalendar ]

Dug po mjesecima | Detaljan obračun | Izvori cijena
```

Broj iz makete služi samo da pokaže informacijski raspored, **nije stvarna knjigovodstvena potvrda**.

### Zaslon B — Kalendar

Za svaki dan neutralna boja/status i ikona vozača: kolega, korisnik, odmor, blagdan, plan, nepoznato. Filtri: `Sve`, `Samo završene`, `Nije potvrđeno`, `Odsutnosti`. Grupna potvrda dana omogućena je samo uz eksplicitnu korisničku akciju.

### Zaslon C — Dnevna vožnja

```text
Datum:           [ 2026-04-09 ]
Status:          (•) Odvezeno  ( ) Nismo išli
Vozač:           (•) Kolega     ( ) Ja
Smjer:           (•) Povratno   ( ) Jednosmjerno
Vozilo:          [ Peugeot 308 dizel ]
Udaljenost:      [ 75,0 ] km
Potrošnja:       [ 3,8 ] L/100 km
Dizel:           [ 1,80 ] €/L  (izvor: mjesečni prosjek)
ENC:             [ 1,33 ] + [ 1,33 ] €
Platio gorivo:   [ Kolega ]
Platio ENC:      [ Kolega ]

Gorivo: 5,13 € | ENC: 2,66 € | Ukupno: 7,79 €
Tvoj udio: 3,90 € (prikazno zaokruženo)
[ Spremi ]
```

### Zaslon D — Obračun / poravnanje

Detaljan saldo s filtrima razdoblja, izvozom i dokazivom formulom. Svaki redak nosi indikator `STVARNO / PROCJENA`, datum i izvor cijene. Uplata nikad ne briše izvorni trošak.

---

## 9. Model podataka (relacijska baza)

Za MVP je dovoljno 8–10 tablica. Predložene ključne strukture:

| Entitet | Važna polja | Razlog |
|---|---|---|
| `people` | `id`, `display_name` | Sudionici obračuna |
| `vehicles` | `id`, `owner_id`, `make`, `model`, `model_year`, `fuel_type`, `consumption_l100` | Različiti auti i potrošnje |
| `routes` | `id`, `label`, `default_roundtrip_km`, `toll_base_one_way`, `vehicle_class` | Dnevna relacija i tarifa |
| `fuel_prices` | `id`, `fuel_type`, `price_eur_l`, `valid_from`, `valid_to`, `source_type`, `source_url`, `captured_at`, `confidence` | Povijesne cijene |
| `toll_tariffs` | `id`, `profile`, `valid_from`, `valid_to`, `base_eur`, `discount_pct`, `source_url` | Pravila ENC-a kroz vrijeme |
| `calendar_exceptions` | `id`, `start_date`, `end_date`, `reason`, `note` | Godišnji, praznici, odsutnosti |
| `trips` | `id`, `trip_date`, `status`, `driver_id`, `vehicle_id`, `route_id`, `distance_km`, `consumption_snapshot`, `price_snapshot`, `notes`, `confirmation_status` | Stvarno putovanje i zamrznuti ulazi |
| `trip_expenses` | `id`, `trip_id`, `kind`, `amount_eur`, `paid_by_person_id`, `source`, `source_ref` | Gorivo i pojedinačni ENC prolazi |
| `trip_participants` | `trip_id`, `person_id`, `share_fraction` | Tko je bio prisutan i koliko snosi |
| `payments` | `id`, `paid_at`, `from_person_id`, `to_person_id`, `amount_eur`, `reference`, `note` | Stvarna poravnanja |
| `audit_log` | `id`, `entity`, `entity_id`, `action`, `before_json`, `after_json`, `changed_at` | Povijest izmjena |
| `settlements` | `id`, `period_start`, `period_end`, `snapshot_json`, `balance_eur`, `status`, `closed_at` | Zaključana mjesečna poravnanja |

#### Primjer JSON zapisa stvarne vožnje

```json
{
  "trip_id": "2026-04-09-1",
  "date": "2026-04-09",
  "status": "completed",
  "route": "Ivanic-Grad-Zagreb-return",
  "distance_km": "75.0",
  "driver": "colleague",
  "vehicle": "peugeot-308-2020-diesel",
  "consumption_l_per_100km": "3.8",
  "diesel_eur_per_l": "1.80",
  "fuel_price_source": "monthly_average",
  "toll_passages_eur": ["1.33", "1.33"],
  "fuel_paid_by": "colleague",
  "toll_paid_by": "colleague",
  "participant_shares": {"user": "0.50", "colleague": "0.50"},
  "cost_status": "estimated",
  "confirmed_trip": true
}
```

**Napomena:** `confirmed_trip = true` samo potvrđuje da se putovanje dogodilo. `cost_status = estimated` kaže da trošak nije potvrđen stvarnom cijenom/ENC terećenjem. Te dvije vrste pouzdanosti ne smiju se poistovjetiti.

---

## 10. Pseudokod obračunskog mehanizma

Primijeniti **čiste funkcije** (bez pristupa bazi, vremenu ili mreži) kako bi se svi testovi mogli pouzdano reproducirati.

```ts
// Pseudokod: decimalne vrijednosti, ne JS float.
// Koristiti decimal.js, big.js ili jednakovrijednu decimalnu aritmetiku.

function calculateTrip(trip, tariff, fuelPrice) {
  if (trip.status !== 'completed') {
    return { countInConfirmedBalance: false, netUser: decimal(0) };
  }

  const liters = decimal(trip.distanceKm)
    .mul(trip.vehicleConsumptionL100)
    .div(100);

  const fuel = trip.actualFuelCost ?? liters.mul(fuelPrice.value);

  const tollCharges = trip.tollPassages.map(passage =>
    passage.actualCharge ?? roundToCent(
      decimal(passage.basePrice).mul(decimal(1).minus(passage.discount))
    )
  );
  const toll = sum(tollCharges);

  const total = fuel.plus(toll);
  const userShare = total.mul(trip.userShareFraction);

  const paidByUser =
    (trip.fuelPaidBy === 'user' ? fuel : decimal(0))
    .plus(sum(trip.tollPassages.map((passage, i) =>
      passage.paidBy === 'user' ? tollCharges[i] : decimal(0)
    )));

  return { countInConfirmedBalance: true,
           fuel, toll, total,
           netUser: userShare.minus(paidByUser) };
}

function calculateBalance(completedTrips, payments) {
  const tripNet = sum(completedTrips.map(t => calculateTrip(t).netUser));
  const userToColleague = sum(payments
    .filter(p => p.from === 'user' && p.to === 'colleague')
    .map(p => p.amount));
  const colleagueToUser = sum(payments
    .filter(p => p.from === 'colleague' && p.to === 'user')
    .map(p => p.amount));

  return roundToCent(tripNet.minus(userToColleague).plus(colleagueToUser));
}
```

U stvarnoj implementaciji `calculateTrip` mora uvijek dobiti **dva prepoznatljiva, eksplicitna izvora**: potvrđene parametre datuma i stvarnog platitelja svakog izdatka. Gornji pseudokod prikazuje poslovnu logiku; nije kompletan izvršivi TypeScript (nedostaju tipovi, implementacije pomoćnih funkcija i provjere ulaza).

### 10.1. Generiranje kalendarskih prijedloga

```text
za svaki datum između start i end, uključivo:
  ako postoji stvarna potvrđena vožnja → zadrži je
  inače ako je datum unutar odsutnosti → nema predložene vožnje
  inače ako je neradni blagdan → nema predložene vožnje
  inače ako datum odgovara točno zadanom tjednom rasporedu:
      označi ga kao PLANNED (ne COMPLETED)
  inače:
      ostavi bez putovanja
```

Ako je zadano samo `2 puta tjedno` bez navedenih dana, **ne generirati lažno precizan povijesni popis datuma**. Prikazati raspon/procjenu i ponuditi kalendar za rekonstrukciju stvarnih putovanja.

---

## 11. Pravila integriteta i rubni slučajevi

| Situacija | Obvezno ponašanje |
|---|---|
| Godišnji i blagdan na isti dan | Trošak 0, odbitak samo jednom |
| Blagdan, ali potvrđena stvarna vožnja | Vožnja ulazi u trošak |
| Samo jedan smjer | Naplatiti samo odvezeni broj kilometara i ENC prolaz(a) |
| Povratak drugom rutom | Dva segmenta s odvojenim kilometražama i cestarina |
| Korisnik vozi umjesto kolege | Negativni saldo za korisnika prema iznosima koje je platio |
| Korisnik vozi, kolega plati ENC | Podjela se vodi po stvarnim platiteljima, ne samo vozaču |
| Nema oba sudionika | Ne dijeliti trošak ako nije bilo zajedničke vožnje |
| Stvarni ENC izvod drukčiji od formule | Stvarno terećenje ima prednost |
| Cijena dizela se promijeni tijekom mjeseca | Odabrati cijenu važeću na datum ili točan račun; ne prosjek cijelog perioda |
| Nepoznata cijena na datum | Označiti procjenu i izvor, ne izmišljati račun |
| Potrošnja se promijeni ili izmjeri | Sačuvati snapshot po vožnji, naknadnu korekciju prikazati jasno |
| Korisnik uplati dio duga | Evidentirati uplatu; ne smanjivati kilometre niti broj vožnji |
| Isti datum unesen dvaput | Upozoriti na duplikat, ali dopustiti dva legitimna segmenta |
| Spremanje s decimalnim zarezom | `3,8` i `3.8` moraju se jednako protumačiti |
| Prikaz u hrvatskoj lokalizaciji | `1.234,56 €`, datum `12. 10. 2026.` |
| Put kroz promjenu ljetnog/zimskog vremena | Obračun po ISO kalendarskom datumu, ne po broju milisekundi dana |
| Zaključeni mjesec | Ispravke uz reviziju i novi izračun, ne tiho mijenjanje |
| Drukčija cijena goriva ili drugi auto korisnika | Koristiti vlastitu potrošnju, cijenu i stvarne ENC prolaze |

### 11.1. Validacija unosa

- `distance_km > 0` za dovršenu vožnju; podržati nula ENC prolazaka.
- `consumption_l100 > 0`, uz razumno upozorenje za ekstremne vrijednosti (ne automatsko odbijanje).
- `fuel_price >= 0`, `toll_cost >= 0`; iznimne korekcije zasebnim zapisima.
- Udio svih prisutnih putnika mora se zbrojiti na 100 %.
- Svaka stavka troška mora imati poznatog platitelja ili status `nepoznat platitelj`, koji onemogućuje konačni saldo dok se ne razriješi.
- Transakcija uplate mora imati različitog platitelja i primatelja.
- Kod intervala `[start_date, end_date]` početni datum ne smije biti nakon završnog.

---

## 12. Testni slučajevi koje aplikacija mora proći

| ID | Ulaz | Očekivani rezultat |
|---|---|---|
| T01 | 75 km, 3,8 L/100 km | **2,85 L** |
| T02 | 2,85 L × 1,70 €/L | **4,845 €** prije zaokruživanja |
| T03 | Cestarina 1,70 €, ENC 21,74 % | **1,33 € po prolasku** |
| T04 | Dva prolaska uz standardni ENC | **2,66 € povratno** |
| T05 | Cestarina 1,70 €, sezonski ENC 33,48 % | **1,13 € po prolasku**, 2,26 € povratno |
| T06 | Trošak 8 €, sve platio kolega | `saldo += 4,00 €` |
| T07 | Trošak 8 €, sve platio korisnik | `saldo -= 4,00 €` |
| T08 | Gorivo 5 € platio kolega, ENC 3 € korisnik | `saldo += 1,00 €` |
| T09 | Korisnik uplati kolegi 20 € | `saldo -= 20,00 €` |
| T10 | Kolegina predviđena vožnja 8 € zamijenjena korisnikovom od 8 € | Saldo se u odnosu na projekciju smanjuje **8,00 €** |
| T11 | Godišnji 1.–31. 7. i blagdan unutar odsutnosti | Nema dvostrukog oduzimanja |
| T12 | 5. 8. je blagdan, ali postoji potvrđena zajednička vožnja | Trošak postoji; status konflikta informativan |
| T13 | Datumski raspored ponedjeljak + četvrtak uz navedene izostanke | **48 planiranih povratnih vožnji** u ilustrativnom razdoblju |
| T14 | Cijene iz ovog dokumenta, 48 vožnji, sezonski ožujak | Agregatni saldo **180,39 €** prije korisnikovih vožnji i uplata |
| T15 | Isti scenarij, ali standardni ENC i u ožujku | Agregatni saldo **181,99 €** |
| T16 | Tri travanjske vožnje po 7,79 € zamijenjene identičnim korisnikovim vožnjama | Iz T14 dobiva se **157,02 €** |
| T17 | Samo `2 puta tjedno`, bez točnih dana | Izračun se označava kao procjena, ne kao potvrđen dug |
| T18 | Dnevne prikazane vrijednosti razlikuju se za cent od ukupnog salda | Ukupni saldo i prikaz postupka ostaju dosljedni; objašnjenje zaokruživanja |
| T19 | Ista ENC nadoplata i svi prolazi iz izvoda | Nadoplata **nije** dvostruko pribrojena kao trošak |
| T20 | Zaključeni mjesec pa izmjena stare cijene | Zahtjev za revizijom; ne mijenja se potajno prethodno poravnanje |

Automatizirati testove obračunske jezgre (`Vitest`/`Jest`) i barem jedan end-to-end test (`Playwright`) za unos vožnje → izmjenu vozača → uplatu → izvoz.

---

## 13. Predložena tehnička arhitektura

### 13.1. MVP — jednostavna PWA aplikacija

**Preporuka:** `React + TypeScript + Vite` ili `Next.js` za sučelje, `Dexie/IndexedDB` za offline podatke, decimalna biblioteka (`decimal.js`) za izračun i `date-fns` / `Temporal`-kompatibilni pristup za kalendar. Aplikacija treba normalno raditi na mobitelu, uključujući brzi unos iz kalendara.

Prednosti lokalnog MVP-a:

- nema potrebe za računom, serverom ili pohranom privatnih financijskih podataka kod treće strane;
- može raditi bez interneta;
- jednostavno spremanje i oporavak putem JSON sigurnosne kopije;
- nema mjesečnog troška infrastrukture;
- obračunska logika se kasnije lako prenosi na višekorisničku aplikaciju.

**Ograničenje:** lokalni podaci mogu se izgubiti ako korisnik obriše podatke preglednika ili izgubi uređaj. Zato su **izvoz/uvoz sigurnosne kopije MVP zahtjev**, ne luksuz.

### 13.2. Kasnije: dijeljenje s kolegom

Ako obojica žele potvrđivati vožnje, dodati backend (`Supabase/PostgreSQL` ili sličan), prijavu, autorizaciju po obračunskom paru i evidenciju tko je odobrio koji datum. Preporučiti **potvrdu obiju osoba prije zaključavanja mjeseca**, ali bez te ovisnosti u MVP-u.

### 13.3. Granice automatizacije

- **Gorivo:** koristiti povijesne cijene ako postoji zakonit, stabilan izvoz/API; u protivnom ručni CSV import. Ne oslanjati se na HTML scraping bez provjere uvjeta izvora i pouzdanosti.
- **ENC:** stvarni obračuni su najtočniji iz izvoda korisnika. Ne pretpostavljati da HAC nudi javno dokumentiran API za osobne ENC transakcije.
- **Blagdani:** lokalno verzioniran skup hrvatskih blagdana s izvorom i godinom, uz mogućnost označavanja dodatnih neradnih dana konkretne tvrtke.
- **Privatnost:** ne tražiti GPS kontinuirano; korisni su datumi, troškovi i kilometri, ne praćenje lokacije zaposlenika.

---

## 14. Prioriteti razvoja

### MVP — mora postojati

1. Postavljanje korisnika, kolege, auta, rute, 50 : 50 i ENC profila.
2. Kalendar s ručnim unosom stvarnih vožnji, vozača i izostanaka.
3. Povijesne mjesečne cijene dizela, moguće ručne korekcije po datumu.
4. Pravilan trošak goriva + ENC po prolasku, bez održavanja.
5. Neto saldo s promjenom predznaka kada je korisnik vozio/platio.
6. Uplate, detaljan mjesečni izvještaj, oznaka procjene.
7. Izvoz CSV i JSON backup te uvoz backup datoteke.
8. Testovi obračuna iz poglavlja 12.

### Verzija 1.1 — korisno nakon MVP-a

- Uvoz cijena goriva iz podržanog izvora.
- Uvoz ENC izvoda kroz CSV ako format to omogućuje.
- Mjesečno zaključavanje i povijest izmjena.
- Prilozi računa, dodatne vrste odsutnosti, prilagodba tjednog rasporeda po razdoblju.
- Obavijest za nepotvrđene dane i završetak mjesečnog obračuna (uz korisnikov pristanak).

### Verzija 2.0 — kada aplikaciju koriste obje osobe

- Sinkronizacija između uređaja, dvije korisničke prijave, prihvaćanje/odbijanje vožnje.
- Zajedničko mjesečno poravnanje i potpis/odobrenje obračuna.
- Više relacija i vozila, eventualno više od dva sudionika.
- Poboljšana analitika, više tarifa i izrada PDF izvještaja.

---

## 15. Kriteriji da bi aplikacija bila 'gotova'

Aplikacija je spremna za realnu uporabu kada korisnik može:

1. odabrati razdoblje 4. 3. – 12. 10. 2026.;
2. unijeti sve poznate stvarne datume zajedničkih putovanja;
3. označiti cijeli srpanj i **točne** datume polovice kolovoza kao godišnji;
4. vidjeti hrvatske blagdane i potvrditi koji su zaista utjecali na vožnje;
5. za svaki datum odabrati tko je vozio i koji automobil te cijenu dizela s izvorom;
6. koristiti stvarni ENC iznos ili važeću tarifu bez dvostrukog brojenja;
7. unijeti koliko je puta korisnik vozio i koliko je bilo međusobnih uplata;
8. dobiti saldo koji se može rekonstruirati iz pojedinačnih datuma;
9. na izvozu jasno razlikovati **potvrđeno**, **procijenjeno** i **nepoznato**;
10. izvesti podatke, vratiti ih iz sigurnosne kopije i dobiti isti rezultat bez promjene.

---

## 16. Popis otvorenih pitanja — ne blokiraju razvoj

Ove podatke aplikacija treba omogućiti unijeti naknadno. **Nijedan se ne smije proizvoljno predstavljati kao utvrđena činjenica.**

| Pitanje | Zašto utječe na obračun | Sigurno zadano ponašanje |
|---|---|---|
| Koja dva dana u tjednu ste najčešće putovali? | Definira blagdane i točne planirane datume | 'Nepoznato'; samo procjena |
| Koja je polovica kolovoza bila godišnji? | Mijenja broj i cijene vožnji | Ostaviti interval za unos; studija koristi 1.–15. 8. |
| Kojih je datuma korisnik vozio? | Mijenja znak salda | Ne oduzimati proizvoljan broj vožnji |
| Kakva je potrošnja korisnikova auta? | Trošak njegovih vožnji može biti drukčiji | Odvojeno vozilo s nepotvrđenim parametrima |
| Je li kolegin ENC prepaid sezonski model? | Ožujski popust može biti 33,48 % ili standardni | Zadani standardni 21,74 %, sezonski samo uz potvrdu |
| Postoji li ENC izvod s terećenjima? | Uklanja dvojbe o popustu i zaokruživanju | Koristiti tarifu kao procjenu |
| Pokazuje li Peugeot 3,7, 3,8, 3,9 ili 4,0 L? | Utječe na trošak po vožnji | Uredivo 3,8 L kao pretpostavka |
| Jesu li već izvršene uplate? | Mijenja preostali dug, ne cijenu vožnje | Ne unositi izmišljene uplate |
| Je li udaljenost uvijek bila 75 km? | Mogući drugi izlazi i usputne rute | Predložiti 75 km i dopustiti odstupanja |
| Jesu li obje osobe uvijek bile u autu? | Udio se dijeli samo na zajedničke vožnje | Zatražiti potvrdu sudionika |

---

## 17. Predloženi redoslijed implementacije

**Faza 1 — matematička jezgra:** `calculateFuel`, `calculateToll`, `calculateTrip`, `calculateBalance`, rounding i testovi. Testni scenariji T01–T20 prije izrade grafičkog sučelja.

**Faza 2 — podaci:** tablice `trips`, `vehicles`, `fuel_prices`, `toll_tariffs`, `calendar_exceptions`, `payments` i sigurnosna kopija. Napraviti migracije kako naknadna verzija aplikacije ne bi izgubila podatke.

**Faza 3 — UX:** onboarding, kalendar, brzo spremanje jedne vožnje, pregled ukupnog duga i detalj svakog dana.

**Faza 4 — rekonstrukcija:** unaprijed popuniti potvrđene postavke iz ovog dokumenta, ali ne označiti automatski predložene dane kao dovršene. Omogućiti grupno označavanje stvarnih dana i godišnjeg.

**Faza 5 — pouzdanost:** izvori cijena, zaključavanje mjeseca, eksport/backup, testovi i revizijski trag.

### Konačna preporuka

Za ovu konkretnu potrebu **najveću vrijednost ne daje automatsko dohvaćanje cijena goriva, nego precizna evidencija datuma i stvarnog platitelja**. Nekoliko pogrešno pretpostavljenih odlazaka može promijeniti dug više nego mala razlika između mjesečne i dnevne cijene dizela. Razvijati aplikaciju najprije oko **kalendara stvarnih vožnji i čistog salda**, zatim oko automatizacije cijena i ENC-a.

---

## 18. Izvori i datum provjere

Svi izvori pregledani su **12. listopada 2026.**. Cijene goriva i cestarine mogu se mijenjati; aplikacija mora čuvati povijesni snapshot i datum pristupa.

1. Hrvatske autoceste (HAC), **A3 cjenik s ulazom Ivanić Grad**: https://www.hac.hr/hr/cestarina/cjenik/a3?entry=Ivani%C4%87+Grad
2. HAC, **standardni i sezonski ENC popusti**: https://www.hac.hr/hr/odnosi-s-javnoscu/novosti/ujednaceni-popusti-za-sve-enc-korisnike
3. HAC, **opis ENC naplate**: https://www.hac.hr/hr/cestarina/enc
4. Gorivo.hr, **povijest prosječnih cijena goriva**: https://www.gorivo.hr/povijest-cijena-goriva
5. Gorivo.hr, **cijena eurodizela i povijesne promjene**: https://www.gorivo.hr/cijena-dizela
6. Hrvatski sabor, **zakonski popis blagdana i neradnih dana**: https://sabor.hr/hr/cesta-pitanja
7. Ministarstvo vanjskih i europskih poslova, **blagdani 2026.**: https://mvep.gov.hr/print.aspx?id=277427&url=print

**Ograničenje izvora:** Gorivo.hr prikazuje agregirane cijene koje nisu isto što i cijena koju je kolega platio na konkretnoj pumpi. HAC-ov objavljeni tarifni režim ne dokazuje koji je ENC profil kolega koristio. Samo stvarni izvodi i evidencija vožnji mogu omogućiti konačno obračunavanje pojedinog troška.

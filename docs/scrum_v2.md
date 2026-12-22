# Scrum V2 – Moja kuharica

## 1. Opis funkcionalnosti

### 1.1 Predlaganje receptov glede na razpoložljive sestavine

V okviru druge Scrum naloge bomo aplikacijo **Moja kuharica** nadgradili s funkcionalnostjo predlaganja receptov na podlagi sestavin, ki jih ima uporabnik trenutno doma.

Uporabnik bo lahko vnesel seznam razpoložljivih sestavin, aplikacija pa bo poiskala recepte, ki jih lahko pripravi iz vnesenih sestavin.

**Glavni cilj funkcionalnosti** je zmanjšati količino zavržene hrane in nepotrebne nakupe, saj bo uporabnik lažje uporabil sestavine, ki jih že ima.

### 1.2 Predvideno delovanje

1. Uporabnik odpre razdelek za predlaganje receptov.
2. Vnese sestavine, ki jih ima doma, ločene z vejicami.
3. Klikne gumb **Poišči recepte**.
4. Aplikacija primerja vnesene sestavine s sestavinami obstoječih receptov.
5. Prikaže recepte, za katere ima uporabnik vse potrebne sestavine.
6. Uporabnik lahko odpre podrobnosti posameznega recepta in prebere navodila za pripravo.

### 1.3 Tehnologije

Pri implementaciji bomo uporabili obstoječe tehnologije projekta:

- **Java in Spring Boot** – implementacija zaledne logike in REST API-ja.
- **React** – uporabniški vmesnik za vnos sestavin in prikaz predlogov.
- **PostgreSQL** – podatkovna baza obstoječih receptov.
- **JUnit 5 in Mockito** – enotno testiranje zaledja.
- **Git in GitHub** – verzioniranje kode, GitHub Issues in Scrum tabla.

### 1.4 Omejitve prve različice

V prvi različici bomo implementirali preprosto primerjavo nazivov sestavin.

Pri primerjavi ne bomo upoštevali velikih in malih črk ter odvečnih presledkov.

Samodejno prepoznavanje sopomenk, slovničnih oblik, količin sestavin, merskih enot in uporaba umetne inteligence niso del te implementacije.

## 2. Uporabniška zgodba in sprejemni kriteriji

### 2.1 Uporabniška zgodba US-8

**Uporabniška zgodba:**

Kot uporabnik želim vnesti sestavine, ki jih imam trenutno doma, in prejeti predloge receptov, ki jih lahko pripravim iz teh sestavin, da zmanjšam količino zavržene hrane in nepotrebne nakupe.

**Prioriteta:** Visoka

**Product Owner:** Janja Đokić

**Scrum Master:** Ivan Todić

**Razvojna skupina:** Janja Đokić, Ivan Todić, Branka Jelača

**GitHub Issue:** [#36 – US-8: Predlaganje receptov](https://github.com/todatataa/moja-kuharica/issues/36)

**Ocena zahtevnosti:** Določena bo z metodo Planning Poker.

### 2.2 Sprejemni kriteriji

#### AC-1: Vnos sestavin

**Given:** Uporabnik ima odprto aplikacijo.

**When:** Vnese sestavine, na primer »jajca, mleko, moka«.

**Then:** Aplikacija sprejme seznam sestavin za iskanje ustreznih receptov.

#### AC-2: Uspešno predlaganje receptov

**Given:** V podatkovni bazi obstaja recept, ki zahteva samo sestavine, ki jih je uporabnik vnesel.

**When:** Uporabnik sproži iskanje.

**Then:** Aplikacija prikaže ta recept med predlogi.

#### AC-3: Izključitev neustreznih receptov

**Given:** Recept vsebuje sestavino, ki je uporabnik nima.

**When:** Uporabnik sproži iskanje.

**Then:** Recept se ne prikaže med recepti, ki jih lahko pripravi.

#### AC-4: Normalizacija sestavin

**Given:** Uporabnik vnese sestavine z različnimi velikimi črkami ali dodatnimi presledki.

**When:** Aplikacija primerja sestavine.

**Then:** Ujemanje je enako, kot če

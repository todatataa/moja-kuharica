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

**Then:** Ujemanje je enako, kot če bi bile sestavine zapisane z malimi črkami in brez odvečnih presledkov.

#### AC-5: Prazen vnos in ni rezultatov

**Given:** Uporabnik ne vnese nobene sestavine ali za vnesene sestavine ni ustreznih receptov.

**When:** Poskuša poiskati recepte.

**Then:** Aplikacija prikaže ustrezno sporočilo in ne prikazuje napačnih predlogov.

#### AC-6: Ogled podrobnosti recepta

**Given:** Aplikacija prikaže predlagane recepte.

**When:** Uporabnik izbere posamezen recept.

**Then:** Lahko si ogleda njegove sestavine in navodila za pripravo.

### 2.3 Upoštevanje načel INVEST

| Načelo | Utemeljitev |
|---|---|
| **I – Independent** | Funkcionalnost je mogoče razviti kot samostojno nadgradnjo obstoječe aplikacije. |
| **N – Negotiable** | Podrobnosti primerjave sestavin lahko razvojna skupina uskladi pred implementacijo. |
| **V – Valuable** | Uporabniku omogoča učinkovitejšo uporabo sestavin, ki jih že ima doma. |
| **E – Estimable** | Funkcionalnost lahko razdelimo na manjše naloge in ocenimo njihovo zahtevnost. |
| **S – Small** | Obseg prve različice je omejen na ročni vnos in preprosto primerjavo sestavin. |
| **T – Testable** | Funkcionalnost lahko preverimo na podlagi šestih sprejemnih kriterijev. |

### 2.4 Zaključek priprave zahtev

Uporabniška zgodba US-8 določa pričakovano funkcionalnost in korist za uporabnika.

Sprejemni kriteriji omogočajo preverjanje pravilnega delovanja aplikacije, načela INVEST pa pomagajo zagotoviti, da je uporabniška zgodba dovolj jasna, izvedljiva in primerna za agilni razvoj.

Uporabniško zgodbo bomo razdelili na manjše naloge, ki jih bomo vodili kot GitHub Issues.

## 3. Organizacija dela po metodi Scrum

### 3.1 Načrtovanje in ocenjevanje

Pri razvoju funkcionalnosti uporabljamo agilni pristop Scrum.

Zahteve stranke smo zapisali kot uporabniško zgodbo US-8, ki smo ji določili sprejemne kriterije.

Uporabniško zgodbo razdelimo na manjše naloge, ki jih vodimo kot GitHub Issues.

Zahtevnost nalog bomo ocenili z metodo **Planning Poker** in Fibonacci-jevo lestvico (1, 2, 3, 5, 8).

Pri ocenjevanju sodelujejo vsi člani razvojne skupine.

**Rezultati Planning Pokerja:** Dopolnimo po skupinskem ocenjevanju.

### 3.2 Spremljanje napredka

Napredek nalog spremljamo na GitHubu.

Predvideni statusi nalog so:

- **Todo** – naloga še ni začeta.
- **In Progress** – naloga se izvaja.
- **Done** – naloga je zaključena in preverjena.

Vsak član je odgovoren za posodabljanje statusa svojih nalog.

## 4. Razdelitev nalog – Janja Đokić

Glavna uporabniška zgodba je evidentirana kot [Issue #36](https://github.com/todatataa/moja-kuharica/issues/36).

Za razvoj zaledne logike smo pripravili tri podnaloge.

| Naloga | Opis | Prioriteta | GitHub Issue |
|---|---|---|---|
| US-8.1 | Normalizacija sestavin | Visoka | [#37](https://github.com/todatataa/moja-kuharica/issues/37) |
| US-8.2 | Algoritem predlaganja receptov | Visoka | [#38](https://github.com/todatataa/moja-kuharica/issues/38) |
| US-8.3 | Enotni testi predlaganja receptov | Visoka | [#39](https://github.com/todatataa/moja-kuharica/issues/39) |

**Odgovorna članica:** Janja Đokić

**Ocene zahtevnosti:** Dopolnimo po Planning Pokerju.

## 5. Implementacija zaledja – predlaganje receptov

**Odgovorna članica:** Janja Đokić

### 5.1 Normalizacija sestavin

Za obdelavo in primerjavo sestavin smo pripravili razred `RecipeSuggestionService.java`, ki uporablja ogrodje Spring Boot.

Implementirali smo metodo `normalizeIngredients(String ingredients)`, ki vhodno besedilo pretvori v množico normaliziranih nazivov sestavin.

Metoda izvede naslednje operacije:

- Razdeli seznam sestavin glede na vejice.
- Odstrani začetne in končne presledke.
- Odstrani odvečne presledke znotraj nazivov sestavin.
- Pretvori vse črke v male črke.
- Odstrani prazne vrednosti in podvojene sestavine.
- Pri praznem vhodu ali vrednosti `null` vrne prazno množico.

Za obdelavo smo uporabili Java Stream API, razred `Arrays`, podatkovno strukturo `Set` in `Locale.ROOT`.

**Primer:**

Vhod: `JAJCA, mleko, MOKA, jajca`

Rezultat: množica `jajca`, `mleko`, `moka`.

Normalizacija zagotavlja, da razlike v velikosti črk in odvečni presledki ne vplivajo na primerjavo sestavin.

**Povezana naloga:** [US-8.1 – Normalizacija sestavin](https://github.com/todatataa/moja-kuharica/issues/37)

### 5.2 Algoritem za predlaganje receptov

V razredu `RecipeSuggestionService.java` smo implementirali metodo `suggestRecipes(String ingredients)`.

Metoda najprej normalizira sestavine, ki jih vnese uporabnik.

Nato prek obstoječega `RecipeRepository` pridobi recepte iz podatkovne baze z metodo `findAll()`.

Za vsak recept normalizira seznam potrebnih sestavin in preveri, ali uporabnik razpolaga z vsemi sestavinami, potrebnimi za pripravo.

Osrednji del algoritma uporablja metodo:

`available.containsAll(required)`

Metoda vrne vrednost `true`, če množica razpoložljivih sestavin vsebuje vse sestavine, ki jih zahteva recept.

Če pogoj velja, se recept doda med predloge.

Če recept vsebuje sestavino, ki je uporabnik nima, se ne prikaže med predlaganimi recepti.

Recepti brez navedenih sestavin se izključijo. Pri praznem uporabnikovem vnosu metoda vrne prazen seznam.

Za filtriranje receptov smo uporabili Java Stream API.

**Primer delovanja:**

Uporabnik vnese sestavine: `jajca, mleko, moka`.

| Recept | Potrebne sestavine | Rezultat |
|---|---|---|
| Palačinke | jajca, mleko, moka | Recept se predlaga |
| Mlečni napitek | mleko | Recept se predlaga |
| Omleta | jajca, sir | Recept se ne predlaga |

Algoritem predlaga palačinke in mlečni napitek, saj ima uporabnik vse potrebne sestavine. Omlete ne predlaga, ker uporabnik nima sira.

**Povezana naloga:** [US-8.2 – Algoritem predlaganja receptov](https://github.com/todatataa/moja-kuharica/issues/38)

### 5.3 Enotno testiranje

Za preverjanje pravilnega delovanja zaledja smo pripravili testni razred `RecipeSuggestionServiceTest.java`.

Pri testiranju smo uporabili **JUnit 5** in **Mockito**.

Z uporabo anotacij `@Mock` in `@InjectMocks` smo simulirali delovanje repozitorija ter pripravili teste poslovne logike brez povezave s pravo podatkovno bazo.

Pripravili smo sedem enotnih testov:

| Test | Namen |
|---|---|
| `shouldNormalizeIngredients` | Preverjanje normalizacije sestavin |
| `shouldHandleEmptyIngredients` | Preverjanje praznega vnosa in `null` |
| `shouldSuggestMatchingRecipes` | Preverjanje uspešnega predlaganja receptov |
| `shouldIgnoreCaseAndWhitespace` | Preverjanje velikosti črk in presledkov |
| `shouldReturnEmptyListWhenNoRecipesMatch` | Preverjanje odsotnosti ustreznih receptov |
| `shouldReturnEmptyListForEmptyInput` | Preverjanje praznega uporabnikovega vnosa |
| `shouldIgnoreRecipesWithoutIngredients` | Preverjanje receptov brez sestavin |

Teste zaženemo v mapi `backend` z ukazom:

`./mvnw -Dtest=RecipeSuggestionServiceTest test`

**Rezultat izvajanja testov:** Dopolnimo po preverjanju izpisa Maven.

**Povezana naloga:** [US-8.3 – Enotni testi](https://github.com/todatataa/moja-kuharica/issues/39)

### 5.4 Omejitve implementacije

Trenutni algoritem uporablja preprosto primerjavo nazivov sestavin.

Ne prepoznava samodejno različnih slovničnih oblik, sopomenk ali količin sestavin.

Na primer, zapisa `jajca` in `2 jajci` se ne obravnavata kot enakovredna.

Za prvo različico funkcionalnosti smo se odločili za preprost in preverljiv pristop, ki ne zahteva sprememb obstoječega podatkovnega modela.

Trenutna implementacija pridobi vse recepte iz podatkovne baze in jih nato filtrira v aplikaciji. Ta pristop je primeren za manjšo podatkovno množico, pri večji količini receptov pa bi bilo smiselno optimizirati iskanje.

### 5.5 Uporabljene tehnologije

- **Java** – obdelava sestavin in primerjava množic.
- **Spring Boot** – implementacija servisnega razreda.
- **Spring Data JPA** – dostop do receptov prek `RecipeRepository`.
- **JUnit 5** – enotno testiranje.
- **Mockito** – simulacija repozitorija.
- **GitHub** – verzioniranje kode in spremljanje nalog.

### 5.6 GitHub implementacija

Backend implementacija je pripravljena na ločeni razvojni veji:

`feature/recipe-suggestion-service`

Razvita sta bila naslednja razreda:

- `RecipeSuggestionService.java`
- `RecipeSuggestionServiceTest.java`

Implementacija je povezana z uporabniško zgodbo US-8 in nalogami #37, #38 ter #39.

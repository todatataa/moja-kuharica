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

Aplikacija ne preverja zaloge po količinah, ne pretvarja enot in ne prepoznava sopomenk ali slovničnih oblik.

## 2. Uporabniška zgodba in sprejemni kriteriji

### 2.1 Uporabniška zgodba US-8

**Uporabniška zgodba:**

Kot uporabnik želim vnesti sestavine, ki jih imam trenutno doma, in prejeti predloge receptov, ki jih lahko pripravim iz teh sestavin, da zmanjšam količino zavržene hrane in nepotrebne nakupe.

**Prioriteta:** Visoka

**Product Owner:** Janja Đokić

**GitHub Issue:** [#36 – US-8: Predlaganje receptov](https://github.com/todatataa/moja-kuharica/issues/36)

**Ocena zahtevnosti:** ocene po nalogah so v poglavju 3.1.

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

Uporabniško zgodbo smo razdelili na devet nalog, ki jih spremljamo na GitHubu.

## 3. Organizacija dela po metodi Scrum

### Vloge v skupini

| Član | Vloga in odgovornost |
|---|---|
| Janja Đokić | Product Owner – priprava zgodbe US-8 in sprejemnih kriterijev, pregled skladnosti z zahtevo stranke. Razvoj storitve za predloge. |
| Branka Jelača | Razvojna članica – obrazec, prikaz predlogov, testi obličja in dokumentacija obličja. |
| Ivan Todić | Scrum Master – organizacija razdelitve zgodbe na naloge, vodenje Planning Pokerja, spremljanje table in usklajevanje napredka. Razvoj REST kontrolerja, povezave z API-jem in integracijskih testov. |

### Razdelitev zgodbe

Za izvedbo US-8 smo predvideli devet nalog. Razdelitev omogoča ločeno spremljanje zaledja, povezave API in obličja.

| Naloga | Odgovorni član | Vsebina | Issue |
|---|---|---|---|
| US-8.1 | Janja | Normalizacija sestavin | [#37](https://github.com/todatataa/moja-kuharica/issues/37) |
| US-8.2 | Janja | Algoritem predlaganja | [#38](https://github.com/todatataa/moja-kuharica/issues/38) |
| US-8.3 | Janja | Enotni testi | [#39](https://github.com/todatataa/moja-kuharica/issues/39) |
| US-8.4 | Ivan | REST kontroler | [#53](https://github.com/todatataa/moja-kuharica/issues/53) |
| US-8.5 | Ivan | Povezava z Janjino storitvijo | [#54](https://github.com/todatataa/moja-kuharica/issues/54) |
| US-8.6 | Ivan | API-pomožnik in integracijski testi | [#55](https://github.com/todatataa/moja-kuharica/issues/55) |
| US-8.7 | Branka | Obrazec za sestavine | [#45](https://github.com/todatataa/moja-kuharica/issues/45) |
| US-8.8 | Branka | Prikaz predlogov | [#46](https://github.com/todatataa/moja-kuharica/issues/46) |
| US-8.9 | Branka | Preverjanje in dokumentacija obličja | [#47](https://github.com/todatataa/moja-kuharica/issues/47) |

### 3.1 Načrtovanje in ocenjevanje

Pri razvoju funkcionalnosti uporabljamo agilni pristop Scrum.

Zahteve stranke smo zapisali kot uporabniško zgodbo US-8, ki smo ji določili sprejemne kriterije.

Uporabniško zgodbo razdelimo na manjše naloge, ki jih vodimo kot GitHub Issues.

Za načrtovanje uporabljamo metodo **Planning Poker** in Fibonacci-jevo lestvico (1, 2, 3, 5, 8).

Scrum Master pripravi seznam nalog za ocenjevanje vseh članov. Pri Planning Pokerju člani primerjajo ocene in razložijo razlike. Spodnja tabela vsebuje delovne ocene zahtevnosti in prioritete.

| Naloga | Predlog (SP) | Predlagana prioriteta | Razlog |
|---|---:|---|---|
| US-8.1 | 2 | Visoka | Normalizacija besedila, presledkov in praznih vrednosti. |
| US-8.2 | 5 | Visoka | Primerjava sestavin in filtriranje receptov prek repozitorija. |
| US-8.3 | 3 | Visoka | Več testnih primerov za ujemanje in prazne podatke. |
| US-8.4 | 3 | Visoka | Priprava REST kontrolerja in odgovora JSON. |
| US-8.5 | 2 | Visoka | Povezava kontrolerja z obstoječo storitvijo. |
| US-8.6 | 3 | Visoka | API-pomožnik in preverjanje uspešnega ter praznega odgovora. |
| US-8.7 | 2 | Visoka | Obrazec z vnosom sestavin in preprečevanjem praznega vnosa. |
| US-8.8 | 3 | Visoka | Prikaz rezultatov, podrobnosti in praznega seznama. |
| US-8.9 | 5 | Visoka | Testi, uskladitev z API-jem, dokumentacija in skupno preverjanje. |
| **Skupaj** | **28** | | |

Ocene izražajo relativno zahtevnost nalog na lestvici 1, 2, 3, 5, 8.

**Ocene zahtevnosti:** tabela zgoraj.

### 3.2 Spremljanje napredka

Napredek nalog spremljamo na skupni tabli [Moja kuharica – Scrum](https://github.com/users/todatataa/projects/1).

Predvideni statusi nalog so:

- **Todo** – naloga še ni začeta.
- **In Progress** – naloga se izvaja.
- **Done** – naloga je zaključena in preverjena.

Vsak član je odgovoren za posodabljanje statusa svojih nalog.

Scrum Master Ivan spremlja povezave podnalog z zgodbo #36, odgovorne osebe in statuse. Člani premikajo naloge med Todo, In Progress in Done glede na napredek. Ivan spremlja napredek skupine in beleži pomembne spremembe v poročilu.

Dne 27. 12. 2026 je bilo pri zgodbi #36 zaprtih šest od devetih podnalog (#37–#39 in #45–#47). Odprte so bile še #53–#55.

## 4. Razdelitev nalog – Janja Đokić

Glavna uporabniška zgodba je evidentirana kot [Issue #36](https://github.com/todatataa/moja-kuharica/issues/36).

Za razvoj zaledne logike smo pripravili tri podnaloge.

| Naloga | Opis | Prioriteta | GitHub Issue |
|---|---|---|---|
| US-8.1 | Normalizacija sestavin | Visoka | [#37](https://github.com/todatataa/moja-kuharica/issues/37) |
| US-8.2 | Algoritem predlaganja receptov | Visoka | [#38](https://github.com/todatataa/moja-kuharica/issues/38) |
| US-8.3 | Enotni testi predlaganja receptov | Visoka | [#39](https://github.com/todatataa/moja-kuharica/issues/39) |

**Odgovorna članica:** Janja Đokić

**Ocene zahtevnosti:** glej poglavje 3.1.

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

**Rezultat izvajanja testov:** 7 uspešnih testov, 0 napak.

**Povezana naloga:** [US-8.3 – Enotni testi](https://github.com/todatataa/moja-kuharica/issues/39)

### 5.4 Omejitve implementacije

Trenutni algoritem uporablja preprosto primerjavo nazivov sestavin.

Pri primerjavi izpusti začetno številčno količino in podprto mersko enoto. Tako vnos `moka, mleko, jajca` najde tudi recept s sestavinami `200 g moka, 500 ml mleko, 3 kos jajca`. Zapis v bazi ostane nespremenjen. Različnih slovničnih oblik in sopomenk ne izenačuje.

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

### REST API in integracijski testi – Ivan Todić

- **US-8.4** – `RecipeSuggestionController` sprejme javni zahtevek `GET /api/recipes/suggestions?ingredients=moka,mleko`. Če parameter manjka ali vsebuje le presledke in vejice, vrne HTTP 400.
- **US-8.5** – Kontroler pokliče `RecipeSuggestionService.suggestRecipes`. Za vsak ustrezen recept vrne identifikator in naslov, na primer `[{"id":12,"title":"Palačinke"}]`. Če ni zadetkov, vrne HTTP 200 in `[]`. Podrobnosti se naložijo šele ob kliku na **Poglej** prek `GET /api/recipes/{id}`.
- **US-8.6** – Funkcija `fetchRecipeSuggestions` v modulu `suggestionsApi.js` kodira parameter z `URLSearchParams` in pošlje zahtevek prek `apiFetch`. Ob neuspešnem zahtevku ali neveljavnem odgovoru komponenta prikaže sporočilo o napaki.

Vseh sedem primerov v `RecipeSuggestionIntegrationTest` je uspelo. Spring Boot in MockMvc sta s pravo storitvijo in repozitorijem na začasni bazi H2 v načinu PostgreSQL preverila ujemanje kljub presledkom in velikim črkam, izločitev recepta z manjkajočo sestavino, prazen rezultat ter manjkajoč, prazen ali neveljaven vnos. Dodatni test preveri iskanje po nazivih, izločitev recepta brez jajc v vnosu in ohranitev prvotnih količin. Po vsakem testu se spremembe v bazi razveljavijo.

## 6. Implementacija obličja – Branka Jelača

| Naloga | Vsebina | GitHub Issue | Predlagana prioriteta |
|---|---|---|---|
| US-8.7 | Obrazec za vnos razpoložljivih sestavin | [#45](https://github.com/todatataa/moja-kuharica/issues/45) | Visoka |
| US-8.8 | Prikaz predlogov, praznega rezultata in podrobnosti | [#46](https://github.com/todatataa/moja-kuharica/issues/46) | Visoka |
| US-8.9 | Preverjanje in dokumentacija obličja | [#47](https://github.com/todatataa/moja-kuharica/issues/47) | Visoka |

Komponenta `RecipeSuggestionsForm.jsx` sprejme sestavine, ločene z vejicami. Prazen vnos onemogoči iskanje. `RecipeSuggestions.jsx` upravlja nalaganje in napake. Povezava z zaledjem uporablja Ivanov kontroler in modul `suggestionsApi.js`.

`RecipeSuggestionsResults.jsx` izpiše naslove predlaganih receptov. Gumb Poglej pridobi podrobnosti recepta in prikaže sestavine ter navodila. Pri praznem seznamu se prikaže obvestilo. Komponenta je vključena v `App.jsx`, videz pa je urejen v `App.css`.

Uporabljeni so React, JavaScript, CSS, Spring Boot in REST. Primerjava sestavin uporablja nazive, ločene z vejicami. Količine in sopomenke niso vključene v obseg te različice.

## 7. Preverjanje obličja

| Preverjanje | Rezultat | Način |
|---|---|---|
| Vnos sestavin | Uspešno | Test izrisa obrazca in namiga za vnos. |
| Prikaz predloga | Uspešno | Test preveri naslov recepta in gumb Poglej. |
| Prazen rezultat | Uspešno | Test preveri obvestilo o odsotnosti ustreznih receptov. |
| Nalaganje | Uspešno | Test preveri prikaz stanja nalaganja. |
| Napaka | Uspešno | Test preveri prikaz opozorila pri podani napaki. |
| Gradnja obličja | Uspešno | `npm run build` |
| Klic API-ja | Uspešno | Dva testa s simuliranim odzivom preverita kodiranje, seznam, prazne rezultate, HTTP 400 in neveljavno obliko odgovora. |
| Napaka API-ja in podrobnosti | Prikaz pripravljen | Test preverja prikaz opozorila pri podani napaki. |

Ukaz `node --test test/RecipeSuggestions.test.js` v mapi `frontend` preverja obrazec, prikaz naslova in gumba ter prazen rezultat.

Za demonstracijo zaženite PostgreSQL, zaledje in obličje. Vnesite nazive sestavin, kot so zapisani v receptih, kliknite **Poišči recepte** in nato **Poglej**. Preverite tudi vnos, za katerega ni ustreznega recepta.

## 8. Zaključek in spremljanje

### 8.1 Navodila za demonstracijo

1. Zaženite bazo, zaledje in obličje po navodilih v README.
2. Pripravite recept z nekaj sestavinami, ločenimi z vejicami.
3. V razdelku Predlogi receptov vnesite iste nazive in kliknite **Poišči recepte**.
4. Preverite, da se prikaže ustrezen recept. Z gumbom **Poglej** odprite sestavine in navodila.
5. Vnesite naziv, ki ga ni v nobenem receptu, ter preverite obvestilo o praznem rezultatu.
6. Preverite tudi velike črke, odvečne presledke in prazen vnos.

### 8.2 Naloge za spremljanje

Za US-8.7, US-8.8 in US-8.9 je odgovorna Branka Jelača. Ob začetku dela se naloge premaknejo v **In Progress**, po preverjanju v **Done**. Naloge #45–#47 so podnaloge glavne zgodbe [US-8 #36](https://github.com/todatataa/moja-kuharica/issues/36).

Za Planning Poker uporabite lestvico 1, 2, 3, 5, 8. Vsak član poda oceno, skupina primerja razlike in določi končno oceno. Prioritete nalog so navedene v poglavju 3.1.

### 8.3 Zaključek

Uspešno smo izvedli sedem enotnih in sedem integracijskih testov zaledja ter sedem testov obličja za US-8. Gradnja obličja je uspela. V brskalniku smo potrdili, da iskanje po nazivih najde recept s količinami in enotami. Lokalni API je za `moka, mleko, jajca` vrnil recept Palacinke (ID 22), tudi ob uporabi velikih črk in dodatnih presledkov. Za `moka, mleko` je vrnil prazen seznam.

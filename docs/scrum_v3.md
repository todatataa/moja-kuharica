# Scrum V3 – Moja kuharica

## 1. Opis funkcionalnosti

### 1.1 Prilagajanje količin sestavin glede na število porcij

V okviru tretje Scrum naloge smo aplikacijo **Moja kuharica** nadgradili s funkcionalnostjo samodejnega preračunavanja količin sestavin glede na želeno število porcij.

Uporabnik pri posameznem receptu spremeni število porcij, aplikacija pa samodejno preračuna količine sestavin glede na osnovno število porcij recepta.

**Glavni cilj funkcionalnosti** je uporabniku omogočiti enostavno prilagajanje receptov različnemu številu oseb, ne da bi moral količine sestavin izračunavati ročno.

### 1.2 Delovanje

1. Uporabnik odpre recept.
2. Aplikacija prikaže osnovno število porcij in količine sestavin.
3. Uporabnik izbere želeno število porcij.
4. Aplikacija samodejno preračuna količine vseh sestavin s številčno določenimi količinami.
5. Uporabniku prikaže nove količine, pri čemer ohrani nazive sestavin in merske enote.
6. Če uporabnik ponovno izbere osnovno število porcij, se prikažejo prvotne količine.

### 1.3 Formula za preračunavanje

Za preračunavanje uporabljamo naslednjo formulo:

**Nova količina = osnovna količina × (novo število porcij / osnovno število porcij)**

**Primer:**

Recept za 2 porciji vsebuje:

- 200 g moke,
- 300 ml mleka,
- 2 jajci.

Če uporabnik izbere 4 porcije, aplikacija prikaže:

- 400 g moke,
- 600 ml mleka,
- 4 jajca.

### 1.4 Uporabljene tehnologije

Pri implementaciji uporabljamo obstoječe tehnologije projekta:

- **Java in Spring Boot** – implementacija poslovne logike in REST API-ja.
- **Spring Data JPA** – upravljanje podatkov o receptih in sestavinah.
- **PostgreSQL** – shranjevanje podatkov.
- **React** – uporabniški vmesnik za izbiro števila porcij in prikaz preračunanih količin.
- **JUnit 5** – enotno testiranje zaledja.
- **Git in GitHub** – verzioniranje kode, GitHub Issues in Scrum tabla.

### 1.5 Omejitve prve različice

Prva različica omogoča preračunavanje številčno določenih količin sestavin.

Za pravilno preračunavanje potrebujemo osnovno število porcij ter strukturirane podatke o sestavinah, ki vsebujejo naziv, količino in mersko enoto.

Obstoječi recepti brez teh podatkov ostanejo dostopni, vendar samodejno preračunavanje pri njih ni na voljo, dokler avtor ne dopolni podatkov.

Samodejno pretvarjanje merskih enot, na primer iz gramov v kilograme, ni del prve različice.

## 2. Uporabniška zgodba in sprejemni kriteriji

### 2.1 Uporabniška zgodba US-9

**Uporabniška zgodba:**

Kot uporabnik želim prilagoditi količine sestavin glede na število porcij, pri čemer se vse količine samodejno preračunajo, da lahko recept pripravim za različno število oseb.

**Prioriteta:** Visoka

**Product Owner:** Janja Đokić

**GitHub Issue:** [#40 – US-9: Prilagajanje količin sestavin glede na število porcij](https://github.com/todatataa/moja-kuharica/issues/40)

**Ocena zahtevnosti:** 28 SP (vsota ocen devetih nalog v poglavju 3.1).

### 2.2 Sprejemni kriteriji

#### AC-1: Določitev osnovnega števila porcij

**Given:** Uporabnik ustvarja ali ureja recept.

**When:** Vnese osnovno število porcij.

**Then:** Aplikacija shrani osnovno število porcij recepta.

#### AC-2: Vnos količin sestavin

**Given:** Uporabnik ustvarja ali ureja recept.

**When:** Vnese naziv sestavine, številčno količino in mersko enoto.

**Then:** Aplikacija shrani podatke, potrebne za preračunavanje.

#### AC-3: Povečanje števila porcij

**Given:** Recept je pripravljen za 2 porciji in vsebuje 200 g moke.

**When:** Uporabnik izbere 4 porcije.

**Then:** Aplikacija prikaže 400 g moke.

#### AC-4: Zmanjšanje števila porcij

**Given:** Recept je pripravljen za 4 porcije in vsebuje 400 ml mleka.

**When:** Uporabnik izbere 2 porciji.

**Then:** Aplikacija prikaže 200 ml mleka.

#### AC-5: Samodejno preračunavanje vseh količin

**Given:** Recept vsebuje več sestavin s številčnimi količinami.

**When:** Uporabnik spremeni število porcij.

**Then:** Aplikacija samodejno preračuna vse količine, pri tem pa ohrani nazive sestavin in merske enote.

#### AC-6: Preverjanje veljavnosti vnosa

**Given:** Uporabnik vnese neveljavno število porcij, na primer 0 ali negativno vrednost.

**When:** Poskuša potrditi vnos.

**Then:** Aplikacija prikaže ustrezno opozorilo in prepreči preračunavanje z neveljavno vrednostjo.

#### AC-7: Prikaz osnovnih količin

**Given:** Uporabnik spremeni število porcij.

**When:** Ponovno izbere osnovno število porcij recepta.

**Then:** Aplikacija prikaže prvotne količine sestavin.

#### AC-8: Združljivost z obstoječimi recepti

**Given:** V aplikaciji obstaja starejši recept brez strukturiranih količin.

**When:** Uporabnik odpre recept.

**Then:** Aplikacija še vedno prikaže njegove sestavine in navodila, ne da bi prikazovala napačno preračunane količine.

### 2.3 Upoštevanje načel INVEST

| Načelo | Utemeljitev |
|---|---|
| **I – Independent** | Funkcionalnost predstavlja samostojno nadgradnjo obstoječega sistema za upravljanje receptov. |
| **N – Negotiable** | Podrobnosti zapisa sestavin, merskih enot in zaokroževanja količin lahko razvojna skupina uskladi pred implementacijo. |
| **V – Valuable** | Uporabniku omogoča enostavno prilagajanje receptov različnemu številu oseb. |
| **E – Estimable** | Funkcionalnost lahko razdelimo na manjše naloge in ocenimo njihovo zahtevnost. |
| **S – Small** | Prva različica je omejena na preračunavanje številčnih količin glede na število porcij. |
| **T – Testable** | Funkcionalnost lahko preverimo na podlagi osmih sprejemnih kriterijev. |

### 2.4 Zaključek priprave zahtev

Uporabniška zgodba US-9 določa pričakovano funkcionalnost in koristi za uporabnika.

Sprejemni kriteriji omogočajo preverjanje pravilnega delovanja preračunavanja količin sestavin, načela INVEST pa pomagajo zagotoviti, da je uporabniška zgodba dovolj jasna, izvedljiva in primerna za agilni razvoj.

Uporabniško zgodbo smo razdelili na manjše naloge, ki jih vodimo kot GitHub Sub-issues.

## 3. Razdelitev nalog in spremljanje napredka

### Vloge v skupini

| Član | Vloga |
|---|---|
| Janja Đokić | Product Owner – zahteve, sprejemni kriteriji in servis za preračunavanje. |
| Ivan Todić | Scrum Master – razdelitev nalog, Planning Poker, spremljanje table ter REST povezava in integracijski testi. |
| Branka Jelača | Razvojna članica – obrazec, izbira porcij, prikaz količin, frontend testi in dokumentacija obličja. |

Glavna uporabniška zgodba je evidentirana kot [Issue #40](https://github.com/todatataa/moja-kuharica/issues/40).

### 3.1 Naloge in ocene zahtevnosti

Pri ocenjevanju smo uporabili lestvico za Planning Poker (1, 2, 3, 5, 8). Ivan je predlagal ocene za vseh devet nalog, Janja in Branka pa sta jih potrdili brez sprememb. Točke (SP) izražajo relativno zahtevnost nalog.

| Naloga | Član | Opis | Ocena (SP) | Prioriteta | GitHub Issue |
|---|---|---|---:|---|---|
| US-9.1 | Janja | Algoritem preračunavanja količin sestavin | 3 | Visoka | [#41](https://github.com/todatataa/moja-kuharica/issues/41) |
| US-9.2 | Janja | Validacija in zaokroževanje količin | 2 | Visoka | [#42](https://github.com/todatataa/moja-kuharica/issues/42) |
| US-9.3 | Janja | Enotni testi preračunavanja količin | 3 | Visoka | [#43](https://github.com/todatataa/moja-kuharica/issues/43) |
| US-9.4 | Ivan | Razširitev podatkovnega modela za porcije in sestavine | 5 | Visoka | [#56](https://github.com/todatataa/moja-kuharica/issues/56) |
| US-9.5 | Ivan | REST API za preračunavanje količin sestavin | 3 | Visoka | [#57](https://github.com/todatataa/moja-kuharica/issues/57) |
| US-9.6 | Ivan | Integracijski testi shranjevanja in preračunavanja sestavin | 3 | Visoka | [#58](https://github.com/todatataa/moja-kuharica/issues/58) |
| US-9.7 | Branka | Obrazec za osnovne porcije in sestavine | 3 | Visoka | [#49](https://github.com/todatataa/moja-kuharica/issues/49) |
| US-9.8 | Branka | Izbira porcij in prikaz preračunanih količin | 3 | Visoka | [#50](https://github.com/todatataa/moja-kuharica/issues/50) |
| US-9.9 | Branka | Frontend testi in dokumentacija | 3 | Visoka | [#51](https://github.com/todatataa/moja-kuharica/issues/51) |
| **Skupaj** | | | **28** | | |

Naloga US-9.4 je ocenjena s 5 SP, ker vključuje spremembo podatkovnega modela, shranjevanje in urejanje sestavin ter združljivost s starejšimi recepti.

### 3.2 Spremljanje napredka

Na skupni tabli [Moja kuharica – Scrum](https://github.com/users/todatataa/projects/1) člani skupine ob začetku dela premaknejo nalogo iz **Todo** v **In Progress**, po preverjanju pa v **Done**.

Dne 27. 12. 2026 je bilo pri zgodbi #40 zaprtih šest od devetih podnalog (#41–#43 in #49–#51). Po testiranju smo spremembe za naloge #56–#58 prek [PR #60](https://github.com/todatataa/moja-kuharica/pull/60) združili v vejo `main` in naloge premaknili v **Done**. S tem smo zaključili vseh devet nalog.

## 4. Implementacija zaledja – preračunavanje količin

**Odgovorna članica:** Janja Đokić

### 4.1 Servis za preračunavanje količin

Za implementacijo poslovne logike smo pripravili razred `IngredientScalingService.java`.

Razred vsebuje anotacijo `@Service`, s katero ga Spring Boot prepozna kot servisno komponento.

V razredu smo implementirali metodo:

`scaleQuantity(BigDecimal originalQuantity, int originalServings, int newServings)`

Metoda sprejme tri parametre:

- `originalQuantity` – osnovna količina sestavine;
- `originalServings` – osnovno število porcij recepta;
- `newServings` – novo število porcij, ki ga želi uporabnik.

Metoda izračuna novo količino sestavine glede na razmerje med novim in osnovnim številom porcij.

**Uporabljena formula:**

`novaKolicina = originalQuantity * newServings / originalServings`

**Primer:**

Recept vsebuje 200 g moke za 2 porciji.

Če uporabnik želi 4 porcije, izračunamo:

`200 × 4 / 2 = 400`

Nova količina sestavine znaša 400 g.

Metoda je zasnovana tako, da jo lahko uporabimo za posamezno sestavino, pri kasnejši integraciji pa se lahko izvede za vse sestavine izbranega recepta.

**Povezana naloga:** [US-9.1 – Algoritem preračunavanja količin](https://github.com/todatataa/moja-kuharica/issues/41)

### 4.2 Natančnost izračunov

Pri preračunavanju uporabljamo podatkovni tip `BigDecimal`.

Ta je primeren za natančne decimalne izračune in omogoča nadzor nad zaokroževanjem.

Rezultate preračunavanja zaokrožujemo na dve decimalni mesti z uporabo:

`RoundingMode.HALF_UP`

**Primer:**

Osnovna količina: 1

Osnovno število porcij: 8

Novo število porcij: 1

Izračun:

`1 × 1 / 8 = 0,125`

Rezultat po zaokroževanju: `0,13`

S tem zagotovimo enoten prikaz rezultatov in preprečimo nenadzorovano število decimalnih mest.

### 4.3 Validacija vhodnih podatkov

V metodi `scaleQuantity()` smo implementirali preverjanje veljavnosti vhodnih podatkov.

Pred preračunavanjem preverimo:

- ali je osnovna količina sestavine različna od `null`;
- ali je osnovna količina večja ali enaka 0;
- ali je osnovno število porcij večje od 0;
- ali je novo število porcij večje od 0.

Če katerikoli pogoj ni izpolnjen, metoda sproži izjemo:

`IllegalArgumentException`

**Primeri neveljavnih podatkov:**

| Podatek | Vrednost | Rezultat |
|---|---|---|
| Osnovno število porcij | 0 | Napaka |
| Novo število porcij | -3 | Napaka |
| Osnovna količina | -100 | Napaka |
| Osnovna količina | `null` | Napaka |

Ničelna količina sestavine je dovoljena, saj ne predstavlja negativne vrednosti.

Validacija preprečuje nepravilne izračune in deljenje z nič.

**Povezana naloga:** [US-9.2 – Validacija in zaokroževanje količin](https://github.com/todatataa/moja-kuharica/issues/42)

## 5. Enotno testiranje

**Odgovorna članica:** Janja Đokić

### 5.1 Priprava testov

Za preverjanje pravilnega delovanja servisa smo pripravili testni razred:

`IngredientScalingServiceTest.java`

Za enotno testiranje uporabljamo **JUnit 5**.

Testi preverjajo pravilnost matematičnega izračuna, zaokroževanje in obravnavo neveljavnih vhodnih podatkov.

Ker servis za preračunavanje trenutno nima odvisnosti od repozitorija ali drugih zunanjih komponent, uporaba ogrodja Mockito ni potrebna.

Z anotacijo `@BeforeEach` pred vsakim testom ustvarimo novo instanco razreda `IngredientScalingService`.

### 5.2 Pregled enotnih testov

Pripravili smo deset enotnih testov:

| Test | Namen |
|---|---|
| `shouldIncreaseQuantity` | Preverjanje povečanja količine pri večjem številu porcij |
| `shouldDecreaseQuantity` | Preverjanje zmanjšanja količine pri manjšem številu porcij |
| `shouldKeepOriginalQuantity` | Preverjanje nespremenjene količine pri enakem številu porcij |
| `shouldRoundDecimalQuantity` | Preverjanje zaokroževanja decimalnih vrednosti |
| `shouldAllowZeroQuantity` | Preverjanje dovoljene ničelne količine |
| `shouldRejectZeroOriginalServings` | Preverjanje neveljavnega osnovnega števila porcij |
| `shouldRejectZeroNewServings` | Preverjanje neveljavnega novega števila porcij |
| `shouldRejectNegativeServings` | Preverjanje negativnega števila porcij |
| `shouldRejectNullQuantity` | Preverjanje vrednosti `null` |
| `shouldRejectNegativeQuantity` | Preverjanje negativne količine sestavine |

### 5.3 Uporabljene metode za testiranje

Pri testiranju uporabljamo naslednje metode JUnit 5:

- `assertEquals()` – preverja, ali se dejanski rezultat ujema s pričakovanim;
- `assertThrows()` – preverja, ali metoda pri neveljavnih podatkih sproži pričakovano izjemo.

**Primer pozitivnega testa:**

Če uporabimo 200 g moke, 2 osnovni porciji in 4 nove porcije, pričakujemo rezultat `400.00`.

**Primer negativnega testa:**

Če uporabimo 0 kot novo število porcij, pričakujemo izjemo `IllegalArgumentException`.

### 5.4 Zagon testov

Teste zaženemo v mapi `backend` z ukazom:

`./mvnw -Dtest=IngredientScalingServiceTest test`

Vseh 10 enotnih testov razreda `IngredientScalingServiceTest` je uspelo pri zagonu z JUnit Platform.

**Povezana naloga:** [US-9.3 – Enotni testi preračunavanja količin](https://github.com/todatataa/moja-kuharica/issues/43)

## 6. Podatkovni model, REST API in integracijski testi – Ivan Todić

### 6.1 Shranjevanje in urejanje (#56)

`Recipe` hrani osnovno število porcij (`baseServings`) in urejen seznam `ingredientDetails`. JPA shrani vrednosti tipa `RecipeIngredient` v tabelo `recipe_ingredients`. Vsaka vrstica vsebuje povezavo na recept, vrstni red, naziv, količino tipa `BigDecimal` in enoto. Sestavina brez količine, na primer »sol po okusu«, ostane nespremenjena.

`POST /api/recipes` ustvari recept, `PUT /api/recipes/{id}` pa po preverjanju pravic posodobi recept in njegove sestavine. Pri strukturiranem vnosu zahtevamo pozitivno celo število porcij, vsaj eno sestavino z nazivom in nenegativne količine, kadar so podane. Zaledje iz seznama sestavi tudi besedilo `ingredients`. Pri predlaganju receptov se uporabijo nazivi brez merskih enot.

Stari recepti ohranijo besedilne sestavine. Za preračun avtor odpre urejanje, izbere **Vnos porcij in količin**, vnese osnovno število porcij, preveri sestavine in shrani recept.

### 6.2 Preračunavanje (#57)

`GET /api/recipes/{id}/scaled?servings=4` vrne JSON s polji `baseServings`, `servings` in `ingredientDetails`. Kontroler za vsako številčno količino pokliče `IngredientScalingService.scaleQuantity`. Pri osnovnem številu porcij vrne prvotne količine brez zaokroževanja. Izračun ne spremeni zapisa v bazi.

Če število porcij manjka, ni pozitivno celo število ali recept nima podatkov za preračun, API vrne HTTP 400. Za neobstoječ recept vrne HTTP 404.

### 6.3 Integracijski testi (#58)

Vseh 11 primerov v `IngredientScalingIntegrationTest` je uspelo. Uporabili smo Spring Boot, MockMvc, JUnit Platform in začasno bazo H2 v načinu PostgreSQL.

| Preverjanje | Rezultat |
|---|---|
| Shranjevanje, povečanje in zmanjšanje porcij | Pri prehodu z 2 na 4 porcije se 200 g, 500 ml in 3 kosi spremenijo v 400 g, 1000 ml in 6 kosov. Pri eni porciji dobimo 1,5 kosa. |
| Urejanje in natančnost | Po urejanju ostane pri treh porcijah 1,005 l, pri eni porciji dobimo 0,34 l. |
| Stari recepti | Besedilo ostane dostopno. Po dopolnitvi recepta delujeta preračun in iskanje po nazivu. |
| Neveljavni podatki | Preverili smo manjkajoče, prazne, ničelne, negativne, decimalne in neštevilske vnose porcij, negativno količino, prazen naziv ter neobstoječ recept. |

Za ponovitev v mapi `backend` uporabimo `./mvnw -Dtest=IngredientScalingIntegrationTest,IngredientScalingServiceTest test` s pripravljeno testno bazo.

### 6.4 Omejitve

Samodejno pretvarjanje merskih enot ni implementirano. Izračun spreminja številčno količino, merska enota pa ostane nespremenjena.

Rezultat se zaokroži na dve decimalni mesti, kar je primerno za večino običajnih količin, vendar pri zelo majhnih količinah lahko povzroči izgubo natančnosti.

## 7. Uporabljene tehnologije

Pri pripravi zalednega dela funkcionalnosti smo uporabili:

- **Java** – implementacija matematičnih izračunov.
- **Spring Boot** – implementacija servisnega razreda.
- **BigDecimal** – natančno računanje z decimalnimi vrednostmi.
- **RoundingMode.HALF_UP** – nadzorovano zaokroževanje rezultatov.
- **JUnit 5** – enotno testiranje.
- **Git in GitHub** – verzioniranje kode, spremljanje uporabniške zgodbe in podnalog.

## 8. GitHub implementacija

Janja je logiko za preračunavanje razvila na veji

`feature/ingredient-scaling-service`

Pripravljena sta naslednja razreda:

- `IngredientScalingService.java`
- `IngredientScalingServiceTest.java`

Razvojna naloga je povezana z uporabniško zgodbo US-9 in naslednjimi GitHub Issues:

- [#41 – Algoritem preračunavanja količin](https://github.com/todatataa/moja-kuharica/issues/41)
- [#42 – Validacija in zaokroževanje količin](https://github.com/todatataa/moja-kuharica/issues/42)
- [#43 – Enotni testi preračunavanja količin](https://github.com/todatataa/moja-kuharica/issues/43)

Ivanova veja `feature/ingredient-scaling-api` zajema naloge #56, #57 in #58 iz poglavja 3.

## 9. Obličje – Branka Jelača

### 9.1 Obrazec

`RecipeIngredientsEditor.jsx` omogoča vnos osnovnega števila porcij ter naziva, količine in enote sestavine. Sestavine lahko dodajamo in odstranjujemo. Obrazec preverja pozitivno celo število porcij in nenegativne količine. Uporabnik lahko izbere tudi besedilni vnos za starejše recepte.

`App.jsx` pripravi polja `baseServings` in `ingredientDetails` ter besedilni zapis `ingredients` za obstoječi obrazec. Ob urejanju znova naloži shranjene porcije in sestavine.

### 9.2 Prikaz

`RecipePortionSelector.jsx` omogoča vnos, povečanje in zmanjšanje porcij ter vrnitev na osnovno število. `ScaledIngredients.jsx` prikazuje količine z nazivi in enotami. `RecipePortions.jsx` poveže prikaz s podrobnostmi recepta. Če osnovno število porcij manjka, se sestavine prikažejo brez izbire porcij.

Ob spremembi porcij komponenta `RecipePortions.jsx` prek `apiFetch` pridobi preračunane sestavine. Prejšnji zahtevek prekliče, da starejši odgovor ne prepiše trenutnega. Ob napaki prikaže opozorilo in osnovne količine. Gumb **Osnovne porcije** obnovi izvirni seznam brez novega zahtevka.

`App.css` določa prilagodljivo postavitev vnosnih vrstic, izbire porcij in opozoril. Uporabljeni so React, JavaScript in CSS.

### 9.3 Testi

V mapi `frontend` izvedemo `node --test test/RecipePortions.test.js`. Pet testov preverja povečanje, zmanjšanje, enako število porcij, decimalne in ničelne količine, neveljavne porcije, prikaz enot ter stare recepte. Dodatna testa s simuliranim odgovorom preverita klic API-ja, prikaz brez ponovnega množenja in obravnavo napak. Vseh sedem testov in gradnja `npm run build` so uspeli.

### 9.4 Demonstracija in ročni preizkus

V brskalniku smo preverili delovanje izbire porcij. Pri receptu Palacinke (ID 22) smo odzive preverili tudi neposredno prek lokalnega API-ja `GET /api/recipes/22/scaled?servings=4` s spremembo parametra `servings`.

| Porcije | Moka | Mleko | Jajca |
|---|---:|---:|---:|
| 2 (osnovne) | 200 g | 500 ml | 3 kos |
| 4 | 400 g | 1000 ml | 6 kos |
| 1 | 100 g | 250 ml | 1,5 kos |

Zahtevek za 0 porcij je vrnil HTTP 400. Po vrnitvi na 2 porciji je API vrnil prvotne količine.

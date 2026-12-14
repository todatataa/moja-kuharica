# Scrum – Moja kuharica

## 1. Izbrana uporabniška zgodba

### US-7: Hranilna vrednost receptov

**Uporabniška zgodba:**

Kot uporabnik želim spremljati hranilno vrednost posameznih receptov (kalorije, beljakovine, ogljikove hidrate in maščobe), da lahko izbiram obroke glede na svoje prehranske cilje.

**Prioriteta:** Visoka

**Odgovorni člani:** Janja Đokić, Ivan Todić, Branka Jelača

### Opis funkcionalnosti

V aplikaciji Moja kuharica bomo implementirali funkcionalnost za vnos, shranjevanje, urejanje in prikaz hranilnih vrednosti posameznih receptov.

Prijavljeni avtor recepta bo lahko ročno vnesel naslednje podatke:

- Kalorije (kcal)
- Beljakovine (g)
- Ogljikovi hidrati (g)
- Maščobe (g)

Vrednosti bodo izražene **na eno porcijo**.

Hranilni podatki bodo neobvezni, saj starejši recepti teh informacij še ne vsebujejo. Če recept nima vnesenih hranilnih vrednosti, se bo prikazalo ustrezno sporočilo.

Podatki bodo shranjeni v podatkovni bazi PostgreSQL in dostopni prek obstoječega REST API-ja.

Funkcionalnost bomo razvili z uporabo Spring Boot za zaledje in React za obličje.

Samodejni izračun hranilnih vrednosti na podlagi sestavin ni del te implementacije.

## 2. Sprejemni kriteriji

### AC-1: Uspešen vnos hranilnih vrednosti

**Given:** Sem prijavljen uporabnik in ustvarjam nov recept.

**When:** Vnesem veljavne hranilne vrednosti, na primer 450 kcal, 25 g beljakovin, 50 g ogljikovih hidratov in 15 g maščob, ter shranim recept.

**Then:** Recept se uspešno shrani skupaj z vnesenimi hranilnimi vrednostmi.

### AC-2: Prikaz hranilnih vrednosti

**Given:** Obstaja recept z vnesenimi hranilnimi vrednostmi.

**When:** Odprem podrobnosti recepta.

**Then:** Prikažejo se kalorije, beljakovine, ogljikovi hidrati in maščobe na eno porcijo z ustreznimi merskimi enotami.

### AC-3: Neveljavne hranilne vrednosti

**Given:** Sem prijavljen avtor recepta in vnašam ali urejam hranilne podatke.

**When:** Vnesem negativno vrednost, na primer -100 kcal.

**Then:** Zaledje zavrne zahtevo s statusom HTTP 400, podatki se ne shranijo in uporabniku se prikaže sporočilo o napaki.

### AC-4: Recept brez hranilnih podatkov

**Given:** Obstaja recept, ki nima vnesenih hranilnih vrednosti.

**When:** Odprem podrobnosti recepta.

**Then:** Aplikacija prikaže sporočilo »Hranilni podatki niso na voljo«, recept pa ostane dostopen za ogled.

### AC-5: Urejanje hranilnih vrednosti

**Given:** Sem prijavljen avtor obstoječega recepta.

**When:** Spremenim hranilne vrednosti recepta in shranim spremembe.

**Then:** Posodobljeni podatki se shranijo v podatkovno bazo in se pravilno prikažejo pri receptu.

### AC-6: Preprečevanje nepooblaščenega urejanja

**Given:** Sem prijavljen uporabnik, vendar nisem avtor izbranega recepta.

**When:** Poskusim spremeniti njegove hranilne vrednosti.

**Then:** Zaledje zavrne zahtevo s statusom HTTP 403, obstoječi podatki pa ostanejo nespremenjeni.

## 3. Ocena specifikacije po modelu EPIC

**Ročna ocena:** Branka Jelača

Predmet ocenjevanja je specifikacija US-7. Pri presoji primerjamo opis zgodbe in AC-1–AC-6 z nalogami iz 4. poglavja ter povezavami na GitHub v 6. poglavju. Ocene zahtevnosti iz poglavja 5 se nanašajo na obseg dela in se pri ocenjevanju kakovosti specifikacije ne uporabljajo.

Ocene v preglednicah so individualne. Skupina jih pred oddajo pregleda in uskladi.

**Lestvica**

1 – sploh se ne strinjam · 2 – ne strinjam se · 3 – niti se strinjam niti se ne strinjam · 4 – strinjam se · 5 – popolnoma se strinjam

### 3.1 I – Interpretable (razumljivost in doslednost)

| Oznaka | Trditev za ocenjevanje | Ocena (1–5) | Utemeljitev |
|---|---|:---:|---|
| I1.1 | Specifikacija sledi standardni zgradbi dokumenta. | 5 | Dokument ima deset oštevilčenih poglavij od opisa zgodbe do rezultatov testiranja. |
| I1.2 | Vsaka zahteva ima enolično oznako, ki ostane enaka tudi ob spremembah. | 5 | Oznake US-7, AC-1–AC-6 in US-7.1–US-7.9 se ponavljajo v načrtu in pri opisu izvedbe. |
| I1.3 | Predloga za zapis zahtev je izrecno določena in dosledno uporabljena. | 4 | Vseh šest kriterijev uporablja obliko Given–When–Then, vendar predloga ni izrecno predpisana. |
| I2.1 | Izrazi za hranilne vrednosti, porcijo in vloge uporabnikov so opredeljeni in se uporabljajo dosledno. | 5 | Opis določa štiri vrednosti na porcijo. AC-5 in AC-6 jasno ločita avtorja od drugega prijavljenega uporabnika. |
| I2.2 | Oznake zahtev, merske enote in drugi zapisi so poenoteni. | 5 | Kalorije so izražene v kcal, preostale tri vrednosti v g. Oznake nalog sledijo istemu vzorcu. |
| I2.3 | Zgodba, sprejemni kriteriji in naloge na GitHubu so med seboj usklajeni in povezani tako, da lahko sledimo vsaki zahtevi. | 5 | Poglavje 4 poveže naloge s kriteriji, poglavje 6 pa iste naloge s številkami GitHub Issues. |
| I2.4 | Istovrstni deli dokumenta, na primer vsi sprejemni kriteriji, imajo enako notranjo zgradbo. | 5 | Vsak sprejemni kriterij najprej opiše začetno stanje, nato dejanje in pričakovani rezultat. |
| I3.1 | Naslovi in zaporedje poglavij bralcu pomagajo hitro najti posamezno zahtevo. | 5 | Iz naslovov je razvidno, kje poiskati zahteve, izvedbo na obličju in rezultate preverjanja. |
| I3.2 | Sklici pojasnijo namen povezanih dokumentov in omogočajo preprost dostop do njih. | 4 | Povezave vodijo do nalog in table Scrum. Do posameznih testnih datotek ni neposrednih povezav. |
| I3.3 | Primeri bralcu pomagajo razumeti pričakovano delovanje, tudi ko podatki manjkajo ali so neveljavni. | 5 | Primera 450 kcal in −100 kcal ponazarjata veljaven in neveljaven vnos. AC-4 navaja točno besedilo ob manjkajočih podatkih. |

### 3.2 C – Compartmentalized (razmejitev obsega in načrtovanje izvedbe)

| Oznaka | Trditev za ocenjevanje | Ocena (1–5) | Utemeljitev |
|---|---|:---:|---|
| C1.1 | Specifikacija jasno določa, kako se aplikacija odzove na dejanja uporabnika pri vnosu, urejanju in ogledu recepta. | 5 | AC-1–AC-6 opisujejo shranjevanje, prikaz, urejanje ter odzive ob napakah in nedovoljenem dostopu. |
| C1.2 | Zahteve glede delovanja aplikacije so ločene od razdelitve dela, časovnih ocen in spremljanja napredka. | 5 | Poglavji 1 in 2 opisujeta delovanje aplikacije, poglavja 4–6 in 9 pa organizacijo dela. |
| C1.3 | Za vsak sprejemni kriterij je razvidno, katere izvedbene naloge iz njega izhajajo. | 5 | Iz AC-2 izhajata prikaz vrednosti pri receptu (US-7.7) in prikaz enot (US-7.8). |
| C2.1 | Opis obstoječe aplikacije pojasni, na katerih tehnologijah in vmesnikih temelji izvedba. | 4 | Opis povezuje React, REST API, Spring Boot in PostgreSQL. Manjkajo podrobnosti o različicah in nastavitvah okolja. |
| C2.2 | Načrt izvedbe določa vsebino nalog, odgovorne člane in odvisnosti med nalogami. | 5 | Devet nalog ima določene izvajalce in ocene zahtevnosti. Iz vsebine US-7.9 je razvidno, da preverjanje zahteva delujoč vnos, shranjevanje in prikaz. |
| C2.3 | Iz opisa izvedenih sprememb in testov je mogoče ugotoviti, katere zahteve pokrivajo. | 5 | Poglavji 7 in 8 opisujeta spremembe po nalogah, poglavje 10 pa za vsak kriterij navaja preizkus in rezultat. |
| C2.4 | Načrt opisuje spremembe podatkovnega modela in način obravnave starejših receptov brez hranilnih vrednosti. | 5 | Štiri nova polja tipa BigDecimal so neobvezna. Starejši recepti ostanejo dostopni tudi brez teh vrednosti. |

### 3.3 Povzetek ocenjevanja

Povprečna ocena za razumljivost in doslednost je **4,80/5** (48 od 50 točk), za razmejitev obsega in načrtovanje izvedbe pa **4,86/5** (34 od 35 točk).

Za izboljšanje specifikacije predlagam, da pred AC-1 opredelimo predlogo Given–When–Then, v poglavju 10 dodamo povezave do testov in navedemo različice ter nastavitve testnega okolja.

## 4. Razdelitev na manjše naloge

Zgodbo US-7 smo razdelili na devet nalog. Pri vsaki nalogi smo določili, kako bomo preverili rezultat.

| Naloga | Pričakovani rezultat | Sprejemni kriteriji |
|---|---|---|
| US-7.1 | Recept lahko hrani štiri neobvezne hranilne vrednosti na porcijo. | AC-1, AC-4 |
| US-7.2 | Zaledje pri dodajanju in urejanju zavrne negativne vrednosti s statusom HTTP 400. | AC-3 |
| US-7.3 | Enotni testi preverijo ustvarjanje in urejanje recepta, negativne vrednosti, ničle in manjkajoče podatke. | AC-1, AC-3, AC-4, AC-5 |
| US-7.4 | Avtor lahko vnese vse štiri vrednosti in jih ob urejanju ponovno vidi. | AC-1, AC-5 |
| US-7.5 | Obrazec označi neveljavno polje in po popravku omogoči shranjevanje. | AC-3 |
| US-7.6 | Obrazec pošlje podatke z zahtevama POST in PUT ter razlikuje med ničlo in praznim poljem. | AC-1, AC-5 |
| US-7.7 | Uporabnik v podrobnostih recepta vidi hranilne vrednosti na porcijo. | AC-2, AC-5 |
| US-7.8 | Prikaz vključuje enote kcal in g. Če podatkov ni, se izpiše »Hranilni podatki niso na voljo«. | AC-2, AC-4 |
| US-7.9 | Skupno preverjanje zajema vnos, shranjevanje, urejanje in prikaz. Postopek uporabe je dokumentiran. | AC-1–AC-6 |

## 5. Planning Poker – postopek in ocene

Vsak član je ocenil zahtevnost vseh devetih nalog v točkah (SP). Po primerjavi individualnih ocen smo se dogovorili o končni oceni za vsako nalogo.

| Naloga | Ivan Todić | Janja Đokić | Branka Jelača | Končna ocena (SP) |
|---|---:|---:|---:|---:|
| US-7.1 | 2 | 2 | 2 | 2 |
| US-7.2 | 2 | 1 | 2 | 2 |
| US-7.3 | 3 | 3 | 3 | 3 |
| US-7.4 | 3 | 3 | 3 | 3 |
| US-7.5 | 2 | 1 | 2 | 2 |
| US-7.6 | 3 | 3 | 3 | 3 |
| US-7.7 | 2 | 2 | 1 | 2 |
| US-7.8 | 1 | 2 | 3 | 2 |
| US-7.9 | 3 | 3 | 3 | 3 |
| **Skupaj (SP)** | 21 | 20 | 22 | **22** |

Pri petih nalogah smo vsi trije podali enako oceno. Pri US-7.2, US-7.5, US-7.7 in US-7.8 so se začetne ocene razlikovale. Za vsako od teh štirih nalog smo se dogovorili za 2 SP. Skupna ocena vseh devetih nalog je **22 SP**.

## 6. GitHub Issues in povezave

Krovna uporabniška zgodba je [US-7 – Hranilna vrednost receptov (#23)](https://github.com/todatataa/moja-kuharica/issues/23).

| Naloga | GitHub Issue | Odgovorna oseba | SP |
|---|---|---|---|
| US-7.1 – Podatkovni model | [#24](https://github.com/todatataa/moja-kuharica/issues/24) | Janja Đokić | 2 |
| US-7.2 – Validacija na zaledju | [#25](https://github.com/todatataa/moja-kuharica/issues/25) | Janja Đokić | 2 |
| US-7.3 – Enotni testi | [#26](https://github.com/todatataa/moja-kuharica/issues/26) | Janja Đokić | 3 |
| US-7.4 – Obrazec za vnos in urejanje | [#27](https://github.com/todatataa/moja-kuharica/issues/27) | Ivan Todić | 3 |
| US-7.5 – Preverjanje vnosa in prikaz napak | [#28](https://github.com/todatataa/moja-kuharica/issues/28) | Ivan Todić | 2 |
| US-7.6 – Povezava obrazca z REST API-jem | [#29](https://github.com/todatataa/moja-kuharica/issues/29) | Ivan Todić | 3 |
| US-7.7 – Prikaz hranilnih vrednosti pri receptu | [#31](https://github.com/todatataa/moja-kuharica/issues/31) | Branka Jelača | 2 |
| US-7.8 – Prikaz manjkajočih podatkov in enot | [#32](https://github.com/todatataa/moja-kuharica/issues/32) | Branka Jelača | 2 |
| US-7.9 – Integracijsko preverjanje in dokumentacija uporabe | [#33](https://github.com/todatataa/moja-kuharica/issues/33) | Branka Jelača | 3 |

## 7. Podrobnosti implementacije – zaledje

**Odgovorna članica:** Janja Đokić

**Uporabniška zgodba:** US-7 – Hranilna vrednost receptov

**Povezane naloge:**
- [US-7.1 – Podatkovni model hranilnih vrednosti](https://github.com/todatataa/moja-kuharica/issues/24)
- [US-7.2 – Validacija hranilnih vrednosti](https://github.com/todatataa/moja-kuharica/issues/25)
- [US-7.3 – Enotni testi hranilnih vrednosti](https://github.com/todatataa/moja-kuharica/issues/26)

### 7.1 Razširitev podatkovnega modela

V razredu `Recipe.java` sem dodala štiri nova polja za shranjevanje hranilnih vrednosti na eno porcijo:

- `calories` – kalorije (kcal)
- `protein` – beljakovine (g)
- `carbohydrates` – ogljikovi hidrati (g)
- `fat` – maščobe (g)

Za podatkovni tip sem uporabila `BigDecimal`, ki omogoča natančno predstavitev decimalnih vrednosti.

Polja so označena z anotacijo `@Column(precision = 10, scale = 2)`, ki določa natančnost shranjenih številskih vrednosti.

Dodala sem tudi ustrezne getter in setter metode.

Hranilni podatki so neobvezni, zato lahko obstoječi recepti ostanejo brez teh vrednosti.

### 7.2 Shranjevanje in posodabljanje

V razredu `RecipeController.java` sem dopolnila metodo `update()`, da pri urejanju recepta posodobi tudi hranilne vrednosti.

Metoda `create()` že sprejema objekt `Recipe`, zato je mogoče nove hranilne podatke posredovati prek obstoječega REST API-ja.

Za shranjevanje uporabljamo metodo `repository.save()`.

Ohranila sem tudi preverjanje lastništva recepta z metodo `requireOwner()`, ki preprečuje nepooblaščeno urejanje receptov drugih uporabnikov.

### 7.3 Validacija hranilnih vrednosti

V razredu `RecipeController.java` sem implementirala metodo `validateNutrition()`.

Metoda preverja, da vnesene hranilne vrednosti niso negativne.

Za primerjavo uporabljam metodo `compareTo()` in konstanto `BigDecimal.ZERO`.

Dovoljene so pozitivne vrednosti, vrednost nič in manjkajoči podatki (`null`).

Če je katera od hranilnih vrednosti negativna, zaledje sproži `ResponseStatusException` s statusom `400 Bad Request`.

Validacija se izvede pred shranjevanjem novega recepta in pred posodabljanjem obstoječega recepta.

### 7.4 Enotno testiranje

Za preverjanje delovanja sem pripravila razred `RecipeNutritionUnitTest.java` z uporabo JUnit 5 in Mockito.

Pripravljenih je pet enotnih testov:

| Test | Namen |
|---|---|
| `shouldCreateRecipeWithValidNutrition()` | Preverja uspešno ustvarjanje recepta z veljavnimi hranilnimi vrednostmi. |
| `shouldRejectNegativeCalories()` | Preverja zavrnitev negativnih kalorij s statusom 400 in preprečitev klica `save()`. |
| `shouldAllowZeroNutritionValues()` | Preverja, da so vrednosti nič dovoljene. |
| `shouldCreateRecipeWithoutNutrition()` | Preverja ustvarjanje recepta brez hranilnih podatkov. |
| `shouldUpdateRecipeNutrition()` | Preverja posodabljanje hranilnih vrednosti obstoječega recepta. |

Pri testiranju sem uporabila anotacije `@Test`, `@ExtendWith`, `@Mock` in `@InjectMocks`.

Z uporabo Mockito sem simulirala repozitorije, zato testi preverjajo logiko kontrolerja brez povezave z dejansko podatkovno bazo PostgreSQL.

### 7.5 Zaključek

Na zaledju je bila implementirana podpora za hranilne vrednosti receptov, vključno s podatkovnim modelom, shranjevanjem, posodabljanjem in validacijo.

Pripravljeni so bili tudi enotni testi za pozitivne in negativne scenarije.

Za celovito preverjanje uporabniške zgodbe je potrebna še povezava z obličjem in preverjanje shranjevanja podatkov v podatkovno bazo.

## 8. Podrobnosti implementacije – obličje

### 8.1 Vnos in urejanje hranilnih vrednosti

**Odgovorni član:** Ivan Todić

Pri nalogi [US-7.4](https://github.com/todatataa/moja-kuharica/issues/27) sem v `frontend/src/App.jsx` razširil obrazec za dodajanje in urejanje receptov. Komponenta `NutritionInput` prikaže posamezno neobvezno polje z mersko enoto. Uporabnik vnese kalorije (kcal), beljakovine (g), ogljikove hidrate (g) in maščobe (g) na porcijo. Funkcija `startEdit` naloži shranjene vrednosti. Če podatek manjka, polje ostane prazno, vnesena ničla pa se ohrani.

Pri nalogi [US-7.5](https://github.com/todatataa/moja-kuharica/issues/28) sem preverjanje vnosa uskladil z natančnostjo stolpcev v podatkovni bazi. Dovoljene so vrednosti od 0 do 99 999 999,99 z največ dvema decimalnima mestoma. Brskalnik prepreči oddajo neveljavnega obrazca. Ob polju se prikaže pojasnilo v slovenščini, ki po popravku izgine. Videz polj in napak je določen v `frontend/src/App.css`.

Pri nalogi [US-7.6](https://github.com/todatataa/moja-kuharica/issues/29) sem prilagodil funkcijo `handleSubmit`. Za nov recept pošlje zahtevo `POST /api/recipes`, za spremembo pa `PUT /api/recipes/{id}`. V telesu zahteve so vrednosti `calories`, `protein`, `carbohydrates` in `fat` zapisane kot števila ali `null`. Tako lahko avtor obstoječi podatek odstrani tako, da izprazni polje. Ob odgovoru HTTP 400 obrazec ohrani vnos in prikaže sporočilo zaledja.

### 8.2 Prikaz hranilnih vrednosti pri receptu (AC-2)

**Odgovorna članica:** Branka Jelača

Pri nalogi [US-7.7](https://github.com/todatataa/moja-kuharica/issues/31) sem prikaz vključila v podrobnosti recepta.

Na seznamu receptov kliknite **Poglej**. Pod sestavinami in navodili je razdelek **Hranilne vrednosti na porcijo**. S klikom na **Skrij** zaprete podrobnosti.

V [App.jsx](../frontend/src/App.jsx) funkcija `toggleDetail` ob kliku na **Poglej** pridobi recept z zahtevo `GET /api/recipes/{id}`. Objekt `detail` sem posredovala komponenti [RecipeNutrition](../frontend/src/RecipeNutrition.jsx). Tako se hranilne vrednosti naložijo skupaj s sestavinami in navodili. Po urejanju se podrobnosti zaprejo. Ob ponovnem odprtju aplikacija prebere posodobljen recept.

V [App.css](../frontend/src/App.css) sem razdelek razširila čez oba stolpca podrobnosti. Število stolpcev s hranilnimi vrednostmi se prilagodi razpoložljivi širini.

### 8.3 Prikaz manjkajočih podatkov in enot (AC-4)

Pri nalogi [US-7.8](https://github.com/todatataa/moja-kuharica/issues/32) sem ločila manjkajoče podatke od ničelnih vrednosti.

Kalorije so izražene v kcal, beljakovine, ogljikovi hidrati in maščobe pa v gramih. Decimalke so zapisane z vejico. Pomišljaj (—) pomeni, da podatek ni vnesen. Vrednost nič se prikaže z enoto. Če manjkajo vsi podatki, se izpiše »Hranilni podatki niso na voljo«.

Za oblikovanje števil sem uporabila `Intl.NumberFormat("sl-SI")` z največ dvema decimalnima mestoma. Komponenta obravnava manjkajoče polje enako kot vrednost `null`.

| Podatek v odgovoru API | Primer vrednosti | Prikaz na porcijo |
|---|---|---|
| `calories` | `450` | Kalorije · 450 kcal |
| `protein` | `25.5` | Beljakovine · 25,5 g |
| `carbohydrates` | `null` | Ogljikovi hidrati · — |
| `fat` | `0` | Maščobe · 0 g |

## 9. Spremljanje napredka Scrum

Na [tabli Moja kuharica – Scrum Sprint 1 (US-7)](https://github.com/users/todatataa/projects/1/views/1) so naloge razvrščene v stolpce **Todo**, **In Progress** in **Done**. Član skupine ob začetku dela premakne svojo nalogo v **In Progress**, po preverjanju rezultata pa v **Done**.

| Datum | Napredek |
|---|---|
| 14. 12. 2026 | Ob vzpostavitvi table so bile v stolpcu Todo krovna zgodba #23 in naloge zaledja #24–#26. |
| 14. 12. 2026 | Ivan je zgodbi #23 dodal podnaloge #27–#29. Na tabli je bilo tako sedem kartic, od tega šest podnalog. |
| 14. 12. 2026 | Ivan je pri receptu »jaja« preveril, da se po osvežitvi strani vrednosti ponovno naložijo, da obrazec zavrne negativno vrednost in da se sprememba kalorij shrani. |
| 14. 12. 2026 | Ivan je z zahtevkom za združitev [#30](https://github.com/todatataa/moja-kuharica/pull/30) združil spremembe za US-7.4, US-7.5 in US-7.6. |
| 14. 12. 2026 | Branka je zgodbi [#23](https://github.com/todatataa/moja-kuharica/issues/23) dodala podnaloge #31–#33. Ob pregledu je bilo zaključenih šest od devetih podnalog. |
| 14. 12. 2026 | Branka je dodala prikaz hranilnih vrednosti na porcijo ([#31](https://github.com/todatataa/moja-kuharica/issues/31)) ter merskih enot in manjkajočih podatkov ([#32](https://github.com/todatataa/moja-kuharica/issues/32)). Po integracijskem preizkusu in preverjanju v brskalniku je v 10. poglavju zapisala rezultate in navodila za uporabo ([#33](https://github.com/todatataa/moja-kuharica/issues/33)). Vse tri naloge je na GitHubu označila kot zaključene. |

## 10. Testiranje in zaključek Sprinta

**Odgovorna članica:** Branka Jelača – [US-7.9](https://github.com/todatataa/moja-kuharica/issues/33)

V mapi `frontend` zaženite `node --test test/RecipeNutrition.test.js`. Vsi trije testi prikaza s pripravljenimi podatki so uspeli. Preverjajo popolne podatke, odsotnost vseh podatkov in delni vnos z ničlo.

Uspešno je bilo tudi vseh pet testov v `RecipeNutritionUnitTest` in integracijski test `RecipeNutritionIntegrationTest`. Slednji prek MockMvc in začasne baze PostgreSQL 18 preveri shranjevanje in ponovno branje štirih vrednosti (AC-1, AC-2), zavrnitev negativnega vnosa (HTTP 400, AC-3) in urejanja s strani drugega uporabnika (HTTP 403, AC-6). Po obeh zavrnitvah preveri, da sta kalorijska vrednost in količina maščob nespremenjeni. Avtor nato izbriše podatek o beljakovinah in spremeni maščobe na 0 g. Ponovno branje potrdi obe spremembi (AC-5).

### 10.1 Rezultati po sprejemnih kriterijih

Preizkus v brskalniku je potekal 14. 12. 2026 z lokalno aplikacijo React, zaledjem Spring Boot in ločeno testno bazo PostgreSQL 18. Uporabljen je bil recept »Juha« s sestavino »Korenje« in navodilom »Skuhaj.«

| Kriterij | Preizkus in opaženi rezultat | Izid |
|---|---|---|
| AC-1 | Po vnosu 450 kcal, 25,5 g beljakovin, 50 g ogljikovih hidratov in 15 g maščob se je recept pojavil na seznamu. | Uspešno |
| AC-2 | Po osvežitvi strani in kliku na **Poglej** so se vse štiri vrednosti ujemale z vnosom. Prikaz je uporabil decimalno vejico in enote na porcijo. | Uspešno |
| AC-3 | Pri −100 kcal je obrazec preprečil oddajo in prikazal »Vrednost ne sme biti negativna.« Po popravku je bilo shranjevanje mogoče. Neposredna zahteva z negativno vrednostjo je v integracijskem testu vrnila HTTP 400. | Uspešno |
| AC-4 | Po izbrisu vseh štirih vrednosti in osvežitvi se je izpisalo »Hranilni podatki niso na voljo«. Sestavine in navodila so ostali vidni. Test komponente je zajel tudi starejši zapis brez polj. | Uspešno |
| AC-5 | Ob kliku na **Uredi** so bila vsa štiri polja izpolnjena. Po izbrisu beljakovin, spremembi maščob na 0 g in ponovnem nalaganju je bil prikaz 450 kcal, —, 50 g in 0 g. | Uspešno |
| AC-6 | V integracijskem testu je drug prijavljen uporabnik poskusil spremeniti recept. Zaledje je vrnilo HTTP 403. Ponovno branje je potrdilo prvotnih 450 kcal in 15 g maščob. | Uspešno |

### 10.2 Navodila za uporabo

1. Prijavite se in v obrazec za nov recept vnesite naslov. Hranilne vrednosti vnesite za **eno porcijo**. Podatke, ki jih ne poznate, pustite prazne.
2. Kliknite **Dodaj recept**. Na seznamu izberite **Poglej** in pod navodili preverite vrednosti.
3. Za spremembo lastnega recepta kliknite **Uredi**. Če želite podatek odstraniti, izpraznite polje. Ničlo vnesite le, če je dejanska vrednost nič.
4. Kliknite **Shrani spremembe** in ponovno odprite podrobnosti. Če je vnos negativen, ga pred shranjevanjem popravite.

### 10.3 Zaključek Sprinta

Pri zgodbi US-7 je bilo uspešno preverjenih vseh šest sprejemnih kriterijev. Uspeli so trije testi prikaza, pet enotnih testov zaledja, en integracijski test in gradnja obličja. Preizkus v brskalniku je potrdil, da obrazec, shranjevanje in prikaz delujejo skupaj ter da uporabnik lahko loči manjkajoč podatek od ničelne vrednosti.

Pri dopolnitvi specifikacije predlagam, da se v AC-4 posebej zapiše tudi primer delnega vnosa iz AC-5. Pred oddajo dokumentacije mora skupina v poglavju 3 še uskladiti ročne ocene in utemeljitve.

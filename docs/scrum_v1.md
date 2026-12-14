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

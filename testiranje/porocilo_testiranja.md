# Poročilo o unit testiranju zaledja

## Opis testov

### Branka Jelača

| Št. | Test | Funkcionalnost | Kaj preverja in pričakovani rezultat | Zakaj je pomemben |
|---|---|---|---|---|
| 1 | Ocenjevanje recepta z oceno 1 | US-1 | Prijavljeni uporabnik prvič oceni obstoječi recept drugega uporabnika. Zaledje sprejme oceno in jo shrani z vrednostjo 1. | Preverja, da je spodnja meja dovoljenega razpona vključena. |
| 2 | Ocenjevanje recepta z oceno 5 | US-1 | Prijavljeni uporabnik prvič oceni obstoječi recept drugega uporabnika. Zaledje sprejme oceno in jo shrani z vrednostjo 5. | Preverja, da je zgornja meja dovoljenega razpona vključena. |
| 3 | Pregled priljubljenih receptov | US-3 | Dva uporabnika imata različne priljubljene recepte. Rezultat vsebuje samo recepte prijavljenega uporabnika. | Preverja, da so priljubljeni recepti ločeni po uporabnikih. |
| 4 | Uporabnik nima priljubljenih receptov | US-3 | Prijavljeni uporabnik nima priljubljenih receptov. Zaledje uspešno vrne prazen seznam `[]`. | Preverja, da je seznam brez zadetkov veljaven rezultat, ki ga lahko obličje pravilno prikaže. |

Testa 1 in 2 sta v razredu `RecipeRatingUnitTest`, testa 3 in 4 pa v razredu `FavoriteRecipeLookupUnitTest`. Anotacija `@Test` označi posamezen test, `@BeforeEach` pa pripravo pred vsakim testom. Mockito nadomesti repozitorije in omogoča preverjanje posredovane ocene, poizvedbe za pravega uporabnika in vrnjenega rezultata brez povezave z bazo.

### Ivan Todić

| Št. | Test | Funkcionalnost | Kaj preverja in pričakovani rezultat | Zakaj je pomemben |
|---|---|---|---|---|
| 1 | Oddaja ocene 4 | US-1 | Kontroler posreduje oceno 4 repozitoriju za pravega uporabnika in recept. Po uspešnem vnosu osveži in vrne recept. | Preverja običajen potek oddaje veljavne ocene. |
| 2 | Oddaja ocene 0 | US-1 | Kontroler vrne napako s statusom `400 Bad Request` brez poskusa vnosa ocene. | Preverja zavrnitev vrednosti pod dovoljenim razponom. |
| 3 | Oddaja ocene 6 | US-1 | Kontroler vrne napako s statusom `400 Bad Request` brez poskusa vnosa ocene. | Preverja zavrnitev vrednosti nad dovoljenim razponom. |
| 4 | Ponovna oddaja ocene za isti recept | US-1 | Isti uporabnik poskusi po oceni 4 oddati oceno 5 za isti recept. Repozitorij sporoči, da ni vstavil druge ocene, kontroler pa zavrne zahtevek s statusom `409 Conflict`. | Preverja odziv zaledja, ko je uporabnik recept že ocenil. |

Vsi štirje testi so v razredu `RecipeRatingSubmissionUnitTest`. Anotacija `@Test` označi posamezen scenarij, `@BeforeEach` pa pripravi kontroler in testne podatke. Mockito simulira repozitorije in `EntityManager`, zato testi preverjajo obnašanje kontrolerja brez povezave s PostgreSQL.


## Člani skupine in razdelitev dela

| Član skupine | Testi |
|---|---|
| Branka Jelača | Testa 1 in 2 za ocenjevanje receptov (US-1) ter testa 3 in 4 za pregled priljubljenih receptov (US-3). |
| Janja Đokić | Štirje testi za dodajanje in odstranjevanje priljubljenih receptov (US-3). |
| Ivan Todić | Štirje testi za oddajo ocene 4, zavrnitev ocen 0 in 6 ter zavrnitev ponovnega ocenjevanja istega recepta (US-1). |

## Analiza rezultatov

### Branka Jelača

Vsi štirje testi iz razredov `RecipeRatingUnitTest` in `FavoriteRecipeLookupUnitTest` so pri zagonu z Mavenom in JDK 21 uspeli, brez napak ali preskočenih testov. V preverjenih scenarijih testi niso odkrili napak v kodi zaledja, zato popravki niso bili potrebni.

V lokalnem okolju se je samodejno pripenjanje agenta Mockito ustavilo. Ponovni zagon z agentom, podanim ob zagonu JVM, je uspel.

### Ivan Todić

Vsi štirje testi v razredu `RecipeRatingSubmissionUnitTest` so uspešno prestali neposredni zagon z JUnit Jupiter in JDK 25. V istem zagonu je bilo uspešnih tudi vseh osem obstoječih enotnih testov. V preverjenih scenarijih ni bilo odkritih napak, zato spremembe kode zaledja niso bile potrebne. Odziv na podvojeno oceno je bil preverjen s simuliranim rezultatom repozitorija.


## Opis testov
### Janja Đokić

Za testiranje funkcionalnosti **US-3: Priljubljeni recepti** sem pripravila štiri enotne teste v razredu `FavoriteRecipeServiceTest`.

Testi preverjajo pravilnost delovanja razreda `FavoriteRecipeService`, ki skrbi za dodajanje in odstranjevanje receptov s seznama priljubljenih. Pri testiranju sem uporabila **JUnit 5** in **Mockito**, s katerim sem simulirala delovanje repozitorijev brez povezave z dejansko podatkovno bazo.

| Št. | Test | Funkcionalnost | Kaj preverja in pričakovani rezultat | Zakaj je pomemben |
|---|---|---|---|---|
| 1 | Uspešno dodajanje recepta med priljubljene | US-3 | Prijavljen uporabnik doda obstoječi recept, ki ga še nima med priljubljenimi. Preveri se, da se metoda `save()` pokliče s pravilnim uporabnikom in receptom. | Preverja osnovno funkcionalnost dodajanja priljubljenih receptov in pravilno povezavo med uporabnikom ter receptom. |
| 2 | Uspešno odstranjevanje priljubljenega recepta | US-3 | Uporabnik odstrani recept, ki je že shranjen med priljubljenimi. Preveri se, da se metoda `delete()` pokliče za ustrezni zapis `FavoriteRecipe`. | Zagotavlja pravilno odstranjevanje receptov s seznama priljubljenih brez poseganja v sam recept. |
| 3 | Preprečevanje podvojenega dodajanja recepta | US-3 | Uporabnik poskusi ponovno dodati recept, ki je že med njegovimi priljubljenimi. Preveri se, da se metoda `save()` ne izvede. | Preprečuje ustvarjanje podvojenih zapisov in zagotavlja pravilno delovanje poslovne logike. |
| 4 | Dodajanje neobstoječega recepta | US-3 | Uporabnik poskusi dodati recept z neobstoječim ID-jem. Zaledje sproži `ResponseStatusException` s statusom HTTP 404, metoda `save()` pa se ne izvede. | Preverja pravilno obravnavanje napak in preprečuje shranjevanje neveljavnih podatkov. |

Testne metode so poimenovane `shouldAddRecipeToFavorites`, `shouldRemoveRecipeFromFavorites`, `shouldNotAddDuplicateFavorite` in `shouldRejectNonExistingRecipe`.

Pri implementaciji sem uporabila anotacije `@Test`, `@ExtendWith`, `@Mock` in `@InjectMocks`. Anotacija `@Test` označuje testne metode, `@ExtendWith(MockitoExtension.class)` omogoča uporabo knjižnice Mockito, `@Mock` ustvari simulirane repozitorije, `@InjectMocks` pa jih vstavi v testirani razred `FavoriteRecipeService`.

Za preverjanje rezultatov sem uporabila metode `verify()`, `never()`, `assertThrows()` in `assertEquals()`. Testi tako preverjajo pravilno izvajanje metod, preprečevanje neželenih operacij in pravilno obravnavanje izjem.

## Analiza rezultatov 
### Janja Đokić

Vsi štirje enotni testi v razredu `FavoriteRecipeServiceTest` so bili uspešno izvedeni v razvojnem okolju IntelliJ IDEA.

**Rezultati testiranja:**

- Število izvedenih testov: **4**
- Uspešni testi: **4**
- Neuspešni testi: **0**
- Preskočeni testi: **0**

Testi so potrdili pravilno dodajanje in odstranjevanje priljubljenih receptov ter ustrezno obravnavanje primerov, ko je recept že med priljubljenimi ali ko recept ne obstaja.

Pri izvajanju testov **niso bile odkrite napake v preverjeni poslovni logiki**, zato dodatni popravki implementacije niso bili potrebni.

Ker so bili repozitoriji simulirani z uporabo knjižnice Mockito, testi niso zahtevali povezave s podatkovno bazo PostgreSQL. Preverjeno je bilo obnašanje razreda `FavoriteRecipeService` in njegovo sodelovanje z repozitoriji, ne pa dejansko shranjevanje podatkov v podatkovno bazo.

Testiranje je pokazalo, da preverjeni scenariji funkcionalnosti **US-3: Priljubljeni recepti** delujejo v skladu s pričakovanji.

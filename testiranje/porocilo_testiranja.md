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

### Janja Đokić

Razred `FavoriteRecipeServiceTest` preverja uspešno dodajanje in odstranjevanje priljubljenega recepta, preprečevanje podvojenega zapisa in zavrnitev dodajanja neobstoječega recepta s statusom `404`. Ti scenariji preverjajo spremembe seznama priljubljenih in odziv na napake.

## Člani skupine in razdelitev dela

| Član skupine | Testi |
|---|---|
| Branka Jelača | Testa 1 in 2 za ocenjevanje receptov (US-1) ter testa 3 in 4 za pregled priljubljenih receptov (US-3). |
| Janja Đokić | Štirje testi za dodajanje in odstranjevanje priljubljenih receptov (US-3). |
| Ivan Todić | |

## Analiza rezultatov

### Branka Jelača

Vsi štirje testi iz razredov `RecipeRatingUnitTest` in `FavoriteRecipeLookupUnitTest` so pri zagonu z Mavenom in JDK 21 uspeli, brez napak ali preskočenih testov. V preverjenih scenarijih testi niso odkrili napak v kodi zaledja, zato popravki niso bili potrebni.

V lokalnem okolju se je samodejno pripenjanje agenta Mockito ustavilo. Ponovni zagon z agentom, podanim ob zagonu JVM, je uspel.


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

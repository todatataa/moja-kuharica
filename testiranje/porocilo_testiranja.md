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

Skupni zagon razredov `RecipeRatingUnitTest`, `FavoriteRecipeLookupUnitTest` in `FavoriteRecipeServiceTest` z Mavenom in JDK 21 je izvedel osem testov. Vsi štirje Brankini in vsi štirje Janjini testi so uspeli, brez napak ali preskočenih testov. V preverjenih scenarijih testi niso odkrili napak v kodi zaledja, zato popravki niso bili potrebni.

V lokalnem okolju se je samodejno pripenjanje agenta Mockito ustavilo. Ponovni zagon z agentom, podanim ob zagonu JVM, je uspel.


# Uporabniške zgodbe – Vaja 8

## US-4: Ogled svojih receptov

### Uporabniška zgodba

**Kot** prijavljen uporabnik  
**želim** pregledovati seznam receptov, ki sem jih sam objavil,  
**da** lahko hitro najdem in upravljam svoje recepte.

**Odgovorna članica:** Janja Đokić  
**Ocenjena zahtevnost:** Srednja (3 story points)  
**GitHub Issue:** [US-4 – Ogled svojih receptov](https://github.com/todatataa/moja-kuharica/issues/12)

### Sprejemni kriteriji

**AC-1: Uspešen ogled svojih receptov**

- **Given:** Sem prijavljen uporabnik in imam objavljena dva recepta.
- **When:** Odprem razdelek »Moji recepti«.
- **Then:** Prikažeta se oba moja recepta, recepti drugih uporabnikov pa niso prikazani.

**AC-2: Uporabnik brez objavljenih receptov**

- **Given:** Sem prijavljen uporabnik, ki še ni objavil nobenega recepta.
- **When:** Odprem razdelek »Moji recepti«.
- **Then:** Prikaže se sporočilo »Nimate še objavljenih receptov.«

**AC-3: Neprijavljen uporabnik**

- **Given:** Nisem prijavljen v aplikacijo.
- **When:** Poskusim dostopati do svojih receptov.
- **Then:** Dostop ni dovoljen. Razdelek »Moji recepti« ni dostopen, zaščitena API-končna točka pa vrne HTTP 401.

**AC-4: Prikaz samo lastnih receptov**

- **Given:** Sem prijavljen uporabnik in v aplikaciji obstajajo recepti več uporabnikov.
- **When:** Odprem seznam svojih receptov.
- **Then:** Prikažejo se samo recepti, katerih avtor sem jaz.

### Podrobnosti implementacije

#### US-4.1: Zaledje (Spring Boot)

Za pridobivanje receptov trenutno prijavljenega uporabnika je bila implementirana zaščitena REST-končna točka:

`GET /api/me/recipes`

Implementacija vključuje:

- Dodano metodo `findByOwnerId(Long ownerId)` v razredu `RecipeRepository`.
- Ustvarjen razred `MyRecipesController`.
- Pridobivanje identitete prijavljenega uporabnika prek Spring Security.
- Pridobivanje receptov glede na identifikator avtorja (`ownerId`).
- Vračanje HTTP 200 in seznama uporabnikovih receptov.
- Vračanje praznega seznama `[]`, če uporabnik nima objavljenih receptov.
- Zavrnitev dostopa neprijavljenemu uporabniku s HTTP 401.

Identifikator uporabnika se pridobi na strežniku in ga odjemalec ne more poljubno določiti.

#### US-4.2: Obličje (React)

V uporabniškem vmesniku je bil dodan razdelek »Moji recepti«.

Implementacija vključuje:

- Dodano konstanto `MY_RECIPES_API` v datoteki `api.js`.
- Dodano stanje `myRecipes` za shranjevanje uporabnikovih receptov.
- Pridobivanje receptov prek `useEffect` in `apiFetch`.
- Dodan gumb »Moji recepti«, ki je viden samo prijavljenim uporabnikom.
- Prikaz receptov trenutnega uporabnika.
- Prikaz sporočila »Nimate še objavljenih receptov«, če je seznam prazen.
- Prikaz stanja nalaganja in obravnavanje napak pri pridobivanju podatkov.
- Skrita pretraga, razvrščanje in paginacija v razdelku »Moji recepti«.
- Ohranjeni obstoječi funkcionalnosti »Vsi recepti« in »Moji priljubljeni«.

### Testiranje

Funkcionalnost je bila preverjena v Swagger UI in spletnem brskalniku.

Preverjeni scenariji:

- Prijavljen uporabnik lahko pridobi svoje recepte.
- API vrne HTTP 200 za uspešno zahtevo.
- Uporabnik brez objavljenih receptov prejme prazen seznam.
- Neprijavljen uporabnik prejme HTTP 401.
- Na seznamu »Moji recepti« se prikazujejo samo recepti prijavljenega uporabnika.
- V primeru neuspešnega nalaganja se prikaže sporočilo o napaki.

### Povezana podopravila

- US-4.1: Zaledje – pridobivanje receptov prijavljenega uporabnika.
- US-4.2: Obličje – prikaz svojih receptov.

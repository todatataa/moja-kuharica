
# Uporabniške zgodbe – Vaja 8

Dokument vsebuje uporabniške zgodbe za ustvarjanje in urejanje nakupovalnih seznamov ter ogled lastnih receptov v aplikaciji Moja kuharica.

## Pregled

| ID | Zgodba | Prioriteta | Ocena zahtevnosti (SP) | Odgovorni član |
|---|---|---|---|---|
| US-4 | Ogled lastnih receptov prek profila | Visoka | 5 | Janja Đokić |
| US-5 | Ustvarjanje nakupovalnega seznama | Visoka | 5 | Branka Jelača |
| US-6 | Urejanje nakupovalnega seznama | Visoka | 5 | Ivan Todić |

**Ocena zahtevnosti:** v točkah zgodbe (SP), kjer 1 pomeni zelo majhno in 8 veliko delo.

## Predpogoj: registracija in prijava uporabnikov

Za ustvarjanje in urejanje nakupovalnih seznamov ter ogled lastnih receptov prek profila mora biti uporabnik prijavljen. Zaledje določi trenutnega uporabnika iz obstoječe prijavne seje.

## Splošno za vse zgodbe

**Odvisnost med zgodbami.** US-6 uporablja nakupovalne sezname, ustvarjene v US-5, in obstoječo prijavno sejo. US-4 uporablja obstoječo prijavo in podatke o avtorjih receptov.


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

## US-5: Ustvarjanje nakupovalnega seznama

**Odgovorni član:** Branka Jelača  
**Prioriteta:** Visoka  
**Ocena zahtevnosti:** 5 SP  
**GitHub Issue:** https://github.com/todatataa/moja-kuharica/issues/15 

### Uporabniška zgodba

Kot **prijavljen uporabnik** želim **ustvariti nakupovalni seznam z naslovom, datumom nakupa in postavkami s količinami**, da **lahko pripravim ločen seznam za posamezen nakup**.

### Sprejemni kriteriji

1. **Uspešno ustvarjanje**
   - **Given:** sem prijavljen in imam odprt obrazec za nov nakupovalni seznam,
   - **When:** vnesem naslov »Tedenski nakup«, izberem datum nakupa, dodam sestavino »Mleko« s količino »2 l« in shranim seznam,
   - **Then:** se med mojimi nakupovalnimi seznami takoj prikaže »Tedenski nakup« z izbranim datumom in postavko »Mleko – 2 l«.

2. **Prazno ali predolgo ime**
   - **Given:** sem prijavljen in imam odprt obrazec za nov seznam,
   - **When:** poskusim shraniti seznam s praznim imenom, imenom iz samih presledkov ali imenom, daljšim od 100 znakov,
   - **Then:** se seznam ne ustvari in prikaže se sporočilo, da mora ime imeti od 1 do 100 znakov.

3. **Neprijavljen uporabnik**
   - **Given:** nisem prijavljen,
   - **When:** kliknem »Ustvari seznam«,
   - **Then:** se seznam ne ustvari in prikaže se sporočilo »Za ustvarjanje nakupovalnega seznama se moraš prijaviti.«

### Podrobnosti implementacije

- Entiteta `ShoppingList` vsebuje ID, naslov, datum nakupa in povezavo z lastnikom. Vsaka `ShoppingListItem` vsebuje sestavino in količino ter pripada seznamu.
- `POST /api/shopping-lists` ustvari seznam za trenutno prijavljenega uporabnika in vrne `201`.
- `GET /api/shopping-lists` vrne nakupovalne sezname trenutno prijavljenega uporabnika.
- Zaledje preveri naslov od 1 do 100 znakov, obvezen datum nakupa ter ime in količino vsake vnesene postavke.
- Obličje prikaže gumb »Ustvari seznam«. Prijavljenemu uporabniku odpre obrazec za naslov, datum in poljubno število postavk. Neprijavljenemu uporabniku prikaže poziv k prijavi.

### Naloge (sub-issues)

| Naloga | Opis | Odgovorni |
|---|---|---|
| US-5.1 Zaledje: ustvarjanje nakupovalnega seznama | Entiteti `ShoppingList` in `ShoppingListItem`, končni točki za ustvarjanje in branje lastnih seznamov, preverjanje vnosa ter določitev lastnika iz prijavne seje. | Branka Jelača |
| US-5.2 Obličje: ustvarjanje nakupovalnega seznama | Gumb »Ustvari seznam«, obrazec za vnos naslova, datuma, sestavin in količin, prikaz novega seznama med mojimi nakupovalnimi seznami, sporočilo ob neveljavnem vnosu in poziv k prijavi za neprijavljenega uporabnika. | Branka Jelača |

---

## US-6: Urejanje nakupovalnega seznama

**Odgovorni član:** Ivan Todić\
**Prioriteta:** Visoka\
**Ocena zahtevnosti:** 5 SP\
**GitHub Issue:** [US-6 – Urejanje nakupovalnega seznama](https://github.com/todatataa/moja-kuharica/issues/18)

### Uporabniška zgodba

Kot **prijavljen uporabnik** želim **urejati ime in izdelke na svojem nakupovalnem seznamu**, da **lahko seznam prilagodim svojim potrebam pred nakupom**.

### Sprejemni kriteriji

1. **Uspešno preimenovanje seznama**
   - **Given:** sem prijavljen in imam ustvarjen svoj nakupovalni seznam,
   - **When:** spremenim ime seznama v »Nakup za vikend« in shranim spremembe,
   - **Then:** se novo ime shrani in prikaže med mojimi nakupovalnimi seznami.

2. **Dodajanje izdelka**
   - **Given:** sem prijavljen in urejam svoj nakupovalni seznam,
   - **When:** dodam izdelek »Mleko« s količino »1 l«,
   - **Then:** se izdelek shrani in prikaže na seznamu.

3. **Spreminjanje in odstranjevanje izdelkov**
   - **Given:** moj nakupovalni seznam vsebuje izdelka »Mleko« in »Kruh«,
   - **When:** spremenim količino mleka na »2 l« in odstranim kruh,
   - **Then:** se na seznamu prikaže mleko s posodobljeno količino, kruh pa ni več prikazan. Spremembe ostanejo shranjene tudi po ponovnem odprtju seznama.

4. **Neveljavni podatki**
   - **Given:** sem prijavljen in urejam svoj nakupovalni seznam,
   - **When:** vnesem prazno ime seznama, ime iz samih presledkov, ime z več kot 100 znaki ali izdelek brez veljavnega imena,
   - **Then:** se neveljavne spremembe ne shranijo in prikaže se ustrezno sporočilo o napaki.

5. **Neprijavljen uporabnik**
   - **Given:** nisem prijavljen,
   - **When:** poskusim urejati nakupovalni seznam,
   - **Then:** se spremembe ne shranijo, obličje prikaže poziv k prijavi, API pa vrne HTTP 401.

6. **Urejanje seznama drugega uporabnika**
   - **Given:** sem prijavljen, vendar nakupovalni seznam pripada drugemu uporabniku,
   - **When:** poskusim spremeniti njegovo ime ali izdelke,
   - **Then:** se spremembe ne shranijo in API vrne HTTP 403.

### Podrobnosti načrtovane implementacije

- Uporaba obstoječe entitete `ShoppingList` iz US-5 in nova entiteta `ShoppingListItem` z ID-jem, imenom izdelka, količino in povezavo z nakupovalnim seznamom.
- `GET /api/shopping-lists/{id}` vrne podrobnosti lastnega seznama z izdelki.
- `PUT /api/shopping-lists/{id}` posodobi ime lastnega seznama in vrne HTTP 200.
- `POST /api/shopping-lists/{id}/items` doda izdelek in vrne HTTP 201.
- `PUT /api/shopping-lists/{id}/items/{itemId}` posodobi izdelek in vrne HTTP 200.
- `DELETE /api/shopping-lists/{id}/items/{itemId}` odstrani izdelek in vrne HTTP 204.
- Zaledje preveri lastništvo seznama in pripadnost izdelka izbranemu seznamu ter veljavnost podatkov. Neveljavni podatki vrnejo HTTP 400, neobstoječi seznam ali izdelek pa HTTP 404.
- Ime seznama in ime izdelka morata po odstranitvi robnih presledkov vsebovati od 1 do 100 znakov; količina je neobvezno besedilo z največ 50 znaki.
- Obličje omogoča preimenovanje seznama ter dodajanje, spreminjanje in odstranjevanje izdelkov. Po uspešni zahtevi osveži prikaz in ob napaki prikaže ustrezno sporočilo.

### Naloge (sub-issues)

| Naloga | Opis | Odgovorni |
|---|---|---|
| US-6.1 Zaledje: urejanje nakupovalnega seznama | Razširitev obstoječe implementacije `ShoppingList`, entiteta `ShoppingListItem`, repozitorij, servis, REST-končne točke za urejanje seznama in izdelkov, validacija ter preverjanje lastništva. | Ivan Todić |
| US-6.2 Obličje: urejanje nakupovalnega seznama | Obrazec za preimenovanje seznama, prikaz izdelkov, dodajanje, urejanje in odstranjevanje izdelkov, povezava z API-jem in prikaz napak. | Ivan Todić |

### Načrt testiranja

- Preimenovanje seznama ter dodajanje, spreminjanje in odstranjevanje izdelkov.
- Preverjanje, da se spremembe ohranijo po ponovnem odprtju seznama.
- Zavrnitev neveljavnih podatkov, neprijavljenega uporabnika in urejanja tujega seznama.

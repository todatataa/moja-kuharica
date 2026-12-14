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
import { useEffect, useState } from "react";
import "./App.css";
import { API, FAVORITES_API, MY_RECIPES_API, apiFetch, errorMessage } from "./api";
import { useAuth } from "./AuthContext";
import AuthPanel from "./AuthPanel";
import ShoppingLists from "./ShoppingLists";
import RecipeComments from "./RecipeComments";
import RecipeRating, { RatingSummary } from "./RecipeRating";
import RecipeNutrition from "./RecipeNutrition";
import RecipeSuggestions from "./RecipeSuggestions";
import RecipeIngredientsEditor from "./RecipeIngredientsEditor";
import RecipePortions from "./RecipePortions";
import { ingredientText, parseIngredient, validServings } from "./portionIngredients";

const PAGE_SIZE = 5;

const SORT_OPTIONS = [
  { value: "id,desc", label: "Najnovejši" },
  { value: "id,asc", label: "Najstarejši" },
  { value: "title,asc", label: "Naslov A–Z" },
  { value: "title,desc", label: "Naslov Z–A" },
  { value: "preparationTimeMinutes,asc", label: "Najhitrejši" },
  { value: "preparationTimeMinutes,desc", label: "Najdaljši čas" },
];

const nutritionFields = [
  { name: "calories", label: "Kalorije (kcal)" },
  { name: "protein", label: "Beljakovine (g)" },
  { name: "carbohydrates", label: "Ogljikovi hidrati (g)" },
  { name: "fat", label: "Maščobe (g)" },
];

function NutritionInput({ name, label, value, onChange }) {
  const [error, setError] = useState("");

  const validate = (event) => {
    const { validity } = event.currentTarget;
    if (validity.badInput) setError("Vnesite veljavno število.");
    else if (validity.rangeUnderflow) setError("Vrednost ne sme biti negativna.");
    else if (validity.rangeOverflow) setError("Največja dovoljena vrednost je 99 999 999,99.");
    else if (validity.stepMismatch) setError("Vnesite največ dve decimalni mesti.");
    else setError("");
  };

  return (
    <label>
      {label}
      <input type="number" name={name} min="0" max="99999999.99" step="0.01"
        value={value} onChange={onChange} onInput={validate} onInvalid={validate}
        aria-invalid={Boolean(error)} aria-describedby={error ? name + "-error" : undefined} />
      {error && <span id={name + "-error"} role="alert">{error}</span>}
    </label>
  );
}

const emptyForm = {
  title: "",
  description: "",
  ingredients: "",
  instructions: "",
  preparationTimeMinutes: "",
  calories: "",
  protein: "",
  carbohydrates: "",
  fat: "",
  baseServings: "2",
  ingredientDetails: [{ name: "", quantity: "", unit: "" }],
  structured: true,
};

export default function App() { //nova stanja
  const { user, loading, logout, sessionExpired } = useAuth();
  const [recipes, setRecipes] = useState([]);
  const [favorites, setFavorites] = useState([]);
  const [showFavorites, setShowFavorites] = useState(false);
  const [showShoppingLists, setShowShoppingLists] = useState(false);
  const [myRecipes, setMyRecipes] = useState([]);
  const [showMyRecipes, setShowMyRecipes] = useState(false);
  const [myRecipesLoading, setMyRecipesLoading] = useState(false);
  const [myRecipesError, setMyRecipesError] = useState("");
  const [total, setTotal] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [page, setPage] = useState(0);
  const [searchInput, setSearchInput] = useState("");
  const [search, setSearch] = useState("");
  const [sort, setSort] = useState("id,desc");
  const [refresh, setRefresh] = useState(0);

  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [openId, setOpenId] = useState(null);
  const [detail, setDetail] = useState(null);
  const [confirmId, setConfirmId] = useState(null);
  const [status, setStatus] = useState({ text: "", error: false });

  const say = (text, error = false) => setStatus({ text, error });
  const reload = () => setRefresh((n) => n + 1);

  // Zaledje vrne 401, ko je seja potekla: uporabnika odjavimo in ga prosimo za novo prijavo.
  const handleAuthFailure = (res) => {
    if (res.status !== 401) return false;
    sessionExpired();
    cancelEdit();
    setConfirmId(null);
    say("Seja je potekla. Prijavi se znova.", true);
    return true;
  };

  // 403: recept pripada drugemu uporabniku.
  const handleForbidden = (res) => {
    if (res.status !== 403) return false;
    setConfirmId(null);
    say("Recept lahko ureja ali briše samo njegov avtor.", true);
    return true;
  };

  // Gumba Uredi/Izbriši prikažemo samo avtorju (stari recepti brez avtorja so odprti za vse prijavljene).
  const canModify = (r) => Boolean(user) && (r.ownerId == null || r.ownerId === user.id);

  const handleLogout = async () => {
    await logout();
    cancelEdit();
    setConfirmId(null);
    say("Odjavljen si.");
  };

  // pretraga s delayom
  useEffect(() => {
    const t = setTimeout(() => {
      setSearch(searchInput.trim());
      setPage(0);
    }, 300);
    return () => clearTimeout(t);
  }, [searchInput]);

  // glavni read svih
  useEffect(() => {
    let cancelled = false;
    const [sortBy, direction] = sort.split(",");
    const params = new URLSearchParams({ q: search, page, size: PAGE_SIZE, sortBy, direction });

    (async () => {
      try {
        const res = await apiFetch(`${API}?${params}`);
        if (!res.ok) throw new Error();
        const data = await res.json();
        if (cancelled) return;
        if (data.content.length === 0 && page > 0) {
          setPage(page - 1); // izbrisan zadnji recept na strani
          return;
        }
        setRecipes(data.content);
        setTotal(data.totalElements);
        setTotalPages(data.totalPages);
        setStatus((s) => (s.error ? { text: "", error: false } : s));
      } catch {
        if (!cancelled) say("Zaledje ni dosegljivo. Preveri, ali teče na vratih 8080.", true);
      }
    })();

    return () => {
      cancelled = true;
    };
  }, [search, page, sort, refresh]);


  // Nalaganje priljubljenih receptov prijavljenega uporabnika
  useEffect(() => {
    let cancelled = false;

    // Neprijavljen uporabnik nima dostopa do priljubljenih receptov
    if (!user) {
      setFavorites([]);
      setShowFavorites(false);
      return;
    }

    const loadFavorites = async () => {
      try {
        const res = await apiFetch(FAVORITES_API);

        if (!res.ok) {
          throw new Error("Napaka pri nalaganju priljubljenih receptov.");
        }

        const data = await res.json();

        if (!cancelled) {
          setFavorites(data);
        }
      } catch {
        if (!cancelled) {
          setStatus({
            text: "Priljubljenih receptov ni bilo mogoče naložiti.",
            error: true
          });
        }
      }
    };

    loadFavorites();

    return () => {
      cancelled = true;
    };
  }, [user]);


  // US-4.2: Nalaganje receptov trenutno prijavljenega uporabnika
  useEffect(() => {
    let cancelled = false;

    // Neprijavljen uporabnik nima dostopa do svojih receptov
    if (!user) {
      setMyRecipes([]);
      setShowMyRecipes(false);
      setMyRecipesLoading(false);
      setMyRecipesError("");
      return;
    }

    // Recepte naložimo, ko uporabnik odpre razdelek Moji recepti
    if (!showMyRecipes) return;

    const loadMyRecipes = async () => {
      setMyRecipesLoading(true);
      setMyRecipesError("");

      try {
        const res = await apiFetch(MY_RECIPES_API);

        if (cancelled) return;

        if (res.status === 401) {
          sessionExpired();
          setMyRecipes([]);
          setShowMyRecipes(false);
          say("Seja je potekla. Prijavi se znova.", true);
          return;
        }

        if (!res.ok) {
          throw new Error("Napaka pri nalaganju receptov.");
        }

        const data = await res.json();

        if (!cancelled) {
          setMyRecipes(data);
        }

      } catch {
        if (!cancelled) {
          setMyRecipes([]);
          setMyRecipesError("Tvojih receptov ni bilo mogoče naložiti.");
        }
      } finally {
        if (!cancelled) {
          setMyRecipesLoading(false);
        }
      }
    };

    loadMyRecipes();

    return () => {
      cancelled = true;
    };
  }, [user, showMyRecipes, refresh]);




  // Dodajanje ali odstranjevanje recepta iz priljubljenih
  const toggleFavorite = async (recipe) => {

    if (!user) {
      say("Za shranjevanje priljubljenih receptov se moraš prijaviti.", true);
      return;
    }

    const isFavorite = favorites.some(
        (favorite) => favorite.id === recipe.id
    );

    try {
      const res = await apiFetch(`${API}/${recipe.id}/favorite`, {
        method: isFavorite ? "DELETE" : "PUT"
      });

      if (handleAuthFailure(res)) return;

      if (!res.ok) {
        throw new Error("Napaka pri posodabljanju priljubljenih.");
      }

      if (isFavorite) {
        setFavorites((prev) =>
            prev.filter((favorite) => favorite.id !== recipe.id)
        );
        say("Recept je odstranjen iz priljubljenih.");
      } else {
        setFavorites((prev) => [...prev, recipe]);
        say("Recept je dodan med priljubljene.");
      }

    } catch {
      say("Priljubljenih receptov ni bilo mogoče posodobiti.", true);
    }
  };

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  // CREATE + UPDATE
  const handleSubmit = async (e) => {
    e.preventDefault();
    const { structured, ingredientDetails, baseServings, ...fields } = form;
    if (structured && !validServings(baseServings)) {
      say("Število porcij mora biti celo število, večje od 0.", true);
      return;
    }
    const body = { ...fields, preparationTimeMinutes: Number(form.preparationTimeMinutes) || 0 };
    if (structured) {
      if (!ingredientDetails.length || ingredientDetails.some(item => !item.name.trim())) {
        say("Vnesite vsaj eno sestavino in izpolnite vse nazive.", true);
        return;
      }
      body.ingredients = ingredientDetails.map(ingredientText).join(", ");
      body.baseServings = Number(baseServings);
      body.ingredientDetails = ingredientDetails.map(item => ({
        name: item.name.trim(), unit: item.unit.trim(),
        quantity: item.quantity === "" ? null : Number(item.quantity),
      }));
    }
    // Prazno polje pomeni manjkajoč podatek, tudi pri brisanju obstoječe vrednosti.
    for (const { name } of nutritionFields) {
      body[name] = form[name] === "" ? null : Number(form[name]);
    }
    const url = editingId ? `${API}/${editingId}` : API;
    try {
      const res = await apiFetch(url, {
        method: editingId ? "PUT" : "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
      });
      if (handleAuthFailure(res)) return;
      if (handleForbidden(res)) return;
      if (res.status === 400) {
        say(await errorMessage(res, "Preverite vnesene podatke recepta."), true);
        return;
      }
      if (!res.ok) throw new Error();
      if (!editingId) {
        // nov recept: počisti iskanje in pojdi na prvo stran
        setSearchInput("");
        setSearch("");
        setPage(0);
      }
      say(editingId ? "Recept je shranjen." : "Recept je dodan.");
      setForm(emptyForm);
      setEditingId(null);
      setOpenId(null);
      setDetail(null);
      reload();
    } catch {
      say("Recepta ni bilo mogoče shraniti.", true);
    }
  };

  // READ (en zapis)
  const toggleDetail = async (id) => {
    if (openId === id) {
      setOpenId(null);
      setDetail(null);
      return;
    }
    try {
      const res = await apiFetch(`${API}/${id}`);
      if (!res.ok) throw new Error();
      setDetail(await res.json());
      setOpenId(id);
    } catch {
      say("Recepta ni bilo mogoče naložiti.", true);
    }
  };

  const handleRated = (updated) => {
    setDetail((current) => current?.id === updated.id ? updated : current);
    setFavorites((current) => current.map((recipe) => recipe.id === updated.id ? updated : recipe));
    reload();
  };

  const startEdit = (r) => {
    setEditingId(r.id);
    setForm({
      title: r.title ?? "",
      description: r.description ?? "",
      ingredients: r.ingredients ?? "",
      instructions: r.instructions ?? "",
      preparationTimeMinutes: r.preparationTimeMinutes ?? "",
      calories: r.calories ?? "",
      protein: r.protein ?? "",
      carbohydrates: r.carbohydrates ?? "",
      fat: r.fat ?? "",
      baseServings: r.baseServings ?? "",
      ingredientDetails: r.ingredientDetails?.length ? r.ingredientDetails.map(item => ({
        name: item.name ?? "", unit: item.unit ?? "", quantity: item.quantity ?? "",
      })) : (r.ingredients || "").split(",").filter(s => s.trim()).map(parseIngredient),
      structured: validServings(r.baseServings),
    });
    say("");
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const cancelEdit = () => {
    setEditingId(null);
    setForm(emptyForm);
  };

  // DELETE
  const handleDelete = async (id) => {
    try {
      const res = await apiFetch(`${API}/${id}`, { method: "DELETE" });
      if (handleAuthFailure(res)) return;
      if (handleForbidden(res)) return;
      if (!res.ok) throw new Error();
      say("Recept je izbrisan.");
      if (openId === id) {
        setOpenId(null);
        setDetail(null);
      }
      if (editingId === id) cancelEdit();
      setConfirmId(null);
      reload();
    } catch {
      say("Recepta ni bilo mogoče izbrisati.", true);
    }
  };


  // Izbira med vsemi recepti, priljubljenimi recepti in svojimi recepti
  const visibleRecipes = showMyRecipes
      ? myRecipes
      : showFavorites
          ? favorites
          : recipes;

  return (
    <div className="page">
      <header className="masthead">
        <div className="userbar">
          {user && (
            <>
              <span>Prijavljen kot <strong>{user.username}</strong></span>
              <button className="btn-text" onClick={handleLogout}>Odjava</button>
            </>
          )}
        </div>
        <h1>Recepti</h1>
        <p>Recepti, ki jih ne želiš izgubiti.</p>
      </header>

      <div className="layout">
        {loading ? (
          <section className="editor" aria-busy="true" />
        ) : user ? (
          <section className="editor">
            {editingId && <span className="editing-badge">Urejanje recepta</span>}
            <h2>{editingId ? "Uredi recept" : "Nov recept"}</h2>
            <p className="hint">Sestavine loči z vejico.</p>
            <form onSubmit={handleSubmit}>
              <label>
                Naslov
                <input name="title" value={form.title} onChange={handleChange} placeholder="npr. Palačinke" required />
              </label>
              <label>
                Kratek opis
                <input name="description" value={form.description} onChange={handleChange} placeholder="npr. Klasične palačinke za zajtrk" />
              </label>
              <label className="portion-toggle">
                <input type="checkbox" checked={form.structured} onChange={event => {
                  const structured = event.target.checked;
                  setForm(current => ({
                    ...current, structured,
                    ingredients: structured ? current.ingredients : current.ingredientDetails.map(ingredientText).join(", "),
                    ingredientDetails: structured && current.ingredients
                      ? current.ingredients.split(",").filter(s => s.trim()).map(parseIngredient)
                      : current.ingredientDetails,
                  }));
                }} />
                Vnos porcij in količin
              </label>
              {form.structured ? (
                <RecipeIngredientsEditor base={form.baseServings} ingredients={form.ingredientDetails}
                  onBaseChange={baseServings => setForm(current => ({ ...current, baseServings }))}
                  onChange={ingredientDetails => setForm(current => ({ ...current, ingredientDetails }))} />
              ) : (
                <label>Sestavine
                  <textarea name="ingredients" value={form.ingredients} onChange={handleChange} placeholder="200 g moke, 2 jajci, 300 ml mleka" />
                </label>
              )}
              <label>
                Navodila
                <textarea name="instructions" value={form.instructions} onChange={handleChange} placeholder="Zmešaj sestavine in speci na ponvi." />
              </label>
              <label>
                Čas priprave (minute)
                <input type="number" min="0" name="preparationTimeMinutes" value={form.preparationTimeMinutes} onChange={handleChange} placeholder="30" />
              </label>
              <fieldset className="nutrition-fields" key={editingId ?? "new"}>
                <legend>Hranilne vrednosti na porcijo</legend>
                <p>Vnos je neobvezen.</p>
                {nutritionFields.map(({ name, label }) => (
                  <NutritionInput key={name} name={name} label={label}
                    value={form[name]} onChange={handleChange} />
                ))}
              </fieldset>
              <div className="actions">
                <button type="submit" className="btn-primary">
                  {editingId ? "Shrani spremembe" : "Dodaj recept"}
                </button>
                {editingId && (
                  <button type="button" className="btn-text" onClick={cancelEdit}>
                    Prekliči
                  </button>
                )}
              </div>
            </form>
            <p className={`status ${status.error ? "error" : ""}`} role="status">{status.text}</p>
          </section>
        ) : (
          <AuthPanel notice={status} />
        )}

        <section>


          <RecipeSuggestions />
          <div className="row-actions">
            <button
                type="button"
                className="btn-text"
                onClick={() => {
                  setShowFavorites(false);
                  setShowMyRecipes(false);
                  setShowShoppingLists(false);
                }}
                aria-pressed={!showFavorites && !showMyRecipes && !showShoppingLists}
            >
              Vsi recepti
            </button>

            {user && (
                <>
                  <button
                      type="button"
                      className="btn-text"
                      onClick={() => {
                        setShowShoppingLists(false);
                        setShowFavorites(true);
                        setShowMyRecipes(false);
                      }}
                      aria-pressed={showFavorites}
                  >
                    ♥ Moji priljubljeni
                  </button>

                </>
            )}
            <button
              className="btn-text"
              type="button"
              aria-pressed={showShoppingLists}
              onClick={() => {
                setShowFavorites(false);
                setShowMyRecipes(false);
                setShowShoppingLists(true);
              }}
            >
              Moj nakupovalni seznam
            </button>
            {user && (
              <button
                type="button"
                className="btn-text"
                onClick={() => {
                  setShowShoppingLists(false);
                  setShowMyRecipes(true);
                  setShowFavorites(false);
                }}
                aria-pressed={showMyRecipes}
              >
                Moji recepti
              </button>
            )}
          </div>

          {showShoppingLists && (
            <ShoppingLists
              key={user?.id ?? "guest"}
              user={user}
              authLoading={loading}
              onSessionExpired={sessionExpired}
            />
          )}

          <div hidden={showShoppingLists}>
          <div className="list-head">
            <h2>
              {showMyRecipes
                  ? "Moji recepti"
                  : showFavorites
                      ? "Moji priljubljeni recepti"
                      : "Vsi recepti"}
            </h2>

            <span className="count">
    {showMyRecipes
        ? myRecipesLoading
            ? "Nalaganje..."
            : myRecipesError
                ? "Napaka pri nalaganju"
                : `Objavljeni recepti: ${myRecipes.length}`
        : showFavorites
            ? `${favorites.length} priljubljenih receptov`
            : search
                ? `${total} zadetkov za »${search}«`
                : `${total} receptov`}
  </span>
          </div>


          {!showFavorites && !showMyRecipes && (
              <div className="toolbar">
            <input
              type="search"
              className="search"
              placeholder="Išči po naslovu ali sestavinah"
              value={searchInput}
              onChange={(e) => setSearchInput(e.target.value)}
              aria-label="Iskanje receptov"
            />
            <select
              className="sort"
              value={sort}
              onChange={(e) => {
                setSort(e.target.value);
                setPage(0);
              }}
              aria-label="Razvrščanje"
            >
              {SORT_OPTIONS.map((o) => (
                <option key={o.value} value={o.value}>{o.label}</option>
              ))}
            </select>
          </div> )}



          {showMyRecipes && myRecipesLoading ? (
              <p className="empty">Nalaganje receptov...</p>
          ) : showMyRecipes && myRecipesError ? (
              <p className="empty" role="alert">
                {myRecipesError}
              </p>
          ) : visibleRecipes.length === 0 ? (
              <p className="empty">
                {showMyRecipes
                    ? "Nimate še objavljenih receptov."
                    : showFavorites
                        ? "Še nimaš priljubljenih receptov."
                        : search
                            ? "Ni zadetkov. Poskusi z drugo besedo."
                            : "Še ni receptov. Dodaj prvega v obrazcu."}
              </p>
          ) : (


              <ul className="recipes">
              {visibleRecipes.map((r) => (
                <li key={r.id} className="recipe">
                  <div className="recipe-row">
                    <div className="time">
                      <strong>{r.preparationTimeMinutes}</strong>
                      <span>min</span>
                    </div>
                    <div>
                      <h3>{r.title}</h3>
                      <RatingSummary recipe={r} />
                      {r.description && <p className="desc">{r.description}</p>}
                      <div className="row-actions">
                        <button className="btn-text" onClick={() => toggleDetail(r.id)}>
                          {openId === r.id ? "Skrij" : "Poglej"}
                        </button>


                        <button
                            type="button"
                            className="btn-text"
                            onClick={() => toggleFavorite(r)}
                            aria-pressed={favorites.some((f) => f.id === r.id)}
                        >
                          {favorites.some((f) => f.id === r.id)
                              ? "♥ Odstrani iz priljubljenih"
                              : "♡ Dodaj med priljubljene"}
                        </button>

                        {canModify(r) && (
                          <>
                            <button className="btn-text" onClick={() => startEdit(r)}>Uredi</button>
                            {confirmId === r.id ? (
                              <>
                                <span className="confirm">Izbrišem recept?</span>
                                <button className="btn-text danger" onClick={() => handleDelete(r.id)}>Da, izbriši</button>
                                <button className="btn-text" onClick={() => setConfirmId(null)}>Ne</button>
                              </>
                            ) : (
                              <button className="btn-text danger" onClick={() => setConfirmId(r.id)}>Izbriši</button>
                            )}
                          </>
                        )}
                      </div>

                      {openId === r.id && detail?.id === r.id && (
                        <>
                          <div className="detail">
                            <RecipePortions key={detail.id} recipe={detail} />
                            <div>
                              <h4>Navodila</h4>
                              <p>{detail.instructions}</p>
                            </div>
                            <RecipeNutrition recipe={detail} />
                          </div>
                          <RecipeRating
                            key={`${detail.id}:${user?.id ?? "guest"}`}
                            recipe={detail}
                            user={user}
                            onRated={handleRated}
                          />
                          <RecipeComments
                            key={`comments:${detail.id}:${user?.id ?? "guest"}`}
                            recipeId={detail.id}
                          />
                        </>
                      )}
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          )}

          {!showFavorites && totalPages > 1 && (
            <nav className="pager" aria-label="Strani">
              <button className="btn-text" disabled={page === 0} onClick={() => setPage(page - 1)}>
                Prejšnja
              </button>
              <span>Stran {page + 1} od {totalPages}</span>
              <button className="btn-text" disabled={page + 1 >= totalPages} onClick={() => setPage(page + 1)}>
                Naslednja
              </button>
            </nav>
          )}
          </div>
        </section>
      </div>
    </div>
  );
}

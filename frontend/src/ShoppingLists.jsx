import { useEffect, useRef, useState } from "react";
import { SHOPPING_LISTS_API, apiFetch, errorMessage } from "./api";
import ShoppingListEditor from "./ShoppingListEditor";

const loginMessage = "Za ustvarjanje nakupovalnega seznama se moraš prijaviti.";
const dateFormat = new Intl.DateTimeFormat("sl-SI", { dateStyle: "long", timeZone: "UTC" });
const emptyItem = (key) => ({ key, name: "", quantity: "" });
const emptyForm = () => ({ name: "", shoppingDate: "", items: [emptyItem(0)] });

export default function ShoppingLists({ user, authLoading, onSessionExpired }) {
  const [lists, setLists] = useState([]);
  const [loadState, setLoadState] = useState("loading");
  const [reload, setReload] = useState(0);
  const [form, setForm] = useState(emptyForm);
  const [showForm, setShowForm] = useState(false);
  const [saving, setSaving] = useState(false);
  const [status, setStatus] = useState(null);
  const [editingId, setEditingId] = useState(null);
  const [openingId, setOpeningId] = useState(null);
  const nextItemKey = useRef(1);

  useEffect(() => {
    if (!user) return;
    const controller = new AbortController();

    async function loadLists() {
      try {
        const response = await apiFetch(SHOPPING_LISTS_API, { signal: controller.signal });
        if (controller.signal.aborted) return;
        if (response.status === 401) {
          onSessionExpired();
          return;
        }
        if (!response.ok) throw new Error();

        const data = await response.json();
        if (!controller.signal.aborted) {
          setLists(data);
          setLoadState("ready");
        }
      } catch {
        if (!controller.signal.aborted) setLoadState("error");
      }
    }

    loadLists();
    return () => controller.abort();
  }, [user, reload, onSessionExpired]);

  function startCreate() {
    if (!user) {
      setStatus({ text: loginMessage, error: true });
      return;
    }
    setForm(emptyForm());
    setStatus(null);
    setShowForm(true);
  }

  function replaceList(updated) {
    setLists((current) => current.map((list) => list.id === updated.id ? updated : list));
  }

  async function startEdit(id) {
    setOpeningId(id);
    setStatus(null);
    const fallback = "Nakupovalnega seznama ni bilo mogoče naložiti.";
    try {
      const response = await apiFetch(`${SHOPPING_LISTS_API}/${id}`);
      if (response.status === 401) {
        onSessionExpired();
        return;
      }
      if (!response.ok) throw new Error(await errorMessage(response, fallback));
      replaceList(await response.json());
      setEditingId(id);
    } catch (error) {
      setStatus({ text: error instanceof TypeError ? fallback : error.message, error: true });
    } finally {
      setOpeningId(null);
    }
  }

  function updateItem(key, field, value) {
    setForm((current) => ({
      ...current,
      items: current.items.map((item) => item.key === key ? { ...item, [field]: value } : item),
    }));
  }

  function addItem() {
    const item = emptyItem(nextItemKey.current++);
    setForm((current) => ({ ...current, items: [...current.items, item] }));
  }

  function removeItem(key) {
    setForm((current) => ({ ...current, items: current.items.filter((item) => item.key !== key) }));
  }

  async function createList(event) {
    event.preventDefault();
    if (saving || !user) return;

    const name = form.name.trim();
    const items = form.items
      .map((item) => ({ name: item.name.trim(), quantity: item.quantity.trim() }))
      .filter((item) => item.name || item.quantity);

    let problem = "";
    if (!name || name.length > 100) {
      problem = "Naslov seznama mora vsebovati od 1 do 100 znakov.";
    } else if (!form.shoppingDate) {
      problem = "Izberi datum nakupa.";
    } else if (items.some((item) => !item.name || !item.quantity)) {
      problem = "Za vsako postavko vnesi sestavino in količino.";
    } else if (items.some((item) => item.name.length > 100 || item.quantity.length > 50)) {
      problem = "Ime sestavine ima lahko največ 100 znakov, količina pa največ 50.";
    }
    if (problem) {
      setStatus({ text: problem, error: true });
      return;
    }

    setSaving(true);
    setStatus(null);
    const fallback = "Nakupovalnega seznama ni bilo mogoče shraniti.";
    try {
      const response = await apiFetch(SHOPPING_LISTS_API, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, shoppingDate: form.shoppingDate, items }),
      });
      if (response.status === 401) {
        onSessionExpired();
        return;
      }
      if (!response.ok) throw new Error(await errorMessage(response, fallback));

      const created = await response.json();
      setLists((current) => [created, ...current]);
      setShowForm(false);
      setStatus({ text: "Nakupovalni seznam je shranjen.", error: false });
    } catch (error) {
      setStatus({ text: error instanceof TypeError ? fallback : error.message, error: true });
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="shopping-lists">
      <div className="list-head">
        <h2>Moji nakupovalni seznami</h2>
        {!showForm && (
          <button
            className="btn-primary"
            type="button"
            onClick={startCreate}
            disabled={authLoading || editingId !== null || openingId !== null || (Boolean(user) && loadState !== "ready")}
          >
            + Ustvari seznam
          </button>
        )}
      </div>

      {showForm && (
        <form className="shopping-form" onSubmit={createList} noValidate>
          <fieldset disabled={saving}>
            <legend>Nov nakupovalni seznam</legend>
            <div className="shopping-fields">
              <label>
                Naslov seznama
                <input value={form.name} required onChange={(event) => {
                  setForm({ ...form, name: event.target.value });
                }} />
              </label>
              <label>
                Datum nakupa
                <input type="date" value={form.shoppingDate} required onChange={(event) => {
                  setForm({ ...form, shoppingDate: event.target.value });
                }} />
              </label>
            </div>
            {form.items.map((item, index) => (
              <div className="shopping-item" key={item.key}>
                <label>
                  Sestavina
                  <input value={item.name} placeholder="npr. Mleko"
                    onChange={(event) => updateItem(item.key, "name", event.target.value)} />
                </label>
                <label>
                  Količina
                  <input value={item.quantity} placeholder="npr. 2 l"
                    onChange={(event) => updateItem(item.key, "quantity", event.target.value)} />
                </label>
                <button className="btn-text" type="button" aria-label={`Odstrani vrstico ${index + 1}`}
                  onClick={() => removeItem(item.key)}>Odstrani</button>
              </div>
            ))}
            <button className="btn-text" type="button" onClick={addItem}>+ Dodaj sestavino</button>
            <div className="actions">
              <button className="btn-primary" type="submit">{saving ? "Shranjujem …" : "Shrani seznam"}</button>
              <button className="btn-text" type="button" onClick={() => {
                setShowForm(false);
                setStatus(null);
              }}>Prekliči</button>
            </div>
          </fieldset>
        </form>
      )}

      {status && (
        <p className={`status${status.error ? " error" : ""}`} role="status">{status.text}</p>
      )}
      {!user && !authLoading && <p className="comment-hint">Za urejanje nakupovalnega seznama se moraš prijaviti.</p>}
      {user && loadState === "loading" && <p role="status">Nalagam sezname …</p>}
      {user && loadState === "error" && (
        <p className="status error" role="status">
          Seznamov ni bilo mogoče naložiti.{" "}
          <button className="btn-text" type="button" onClick={() => {
            setLoadState("loading");
            setReload((current) => current + 1);
          }}>Poskusi znova</button>
        </p>
      )}
      {user && loadState === "ready" && (lists.length === 0 ? (
        <p className="empty">Še nimaš nakupovalnih seznamov.</p>
      ) : (
        <ul className="recipes">
          {lists.map((list) => (
            <li className="recipe" key={list.id}>
              <h3>{list.name}</h3>
              <time dateTime={list.shoppingDate}>{dateFormat.format(new Date(list.shoppingDate))}</time>
              {editingId !== list.id && list.items.length > 0 && (
                <ul className="shopping-saved-items">
                  {list.items.map((item) => (
                    <li key={item.id}><span>{item.name}</span><span>{item.quantity}</span></li>
                  ))}
                </ul>
              )}
              {editingId === list.id ? (
                <ShoppingListEditor list={list} onChange={replaceList} onClose={() => setEditingId(null)}
                  onSessionExpired={onSessionExpired} />
              ) : (
                <button className="btn-text" type="button" disabled={showForm || editingId !== null || openingId !== null}
                  onClick={() => startEdit(list.id)}>{openingId === list.id ? "Nalagam …" : "Uredi seznam"}</button>
              )}
            </li>
          ))}
        </ul>
      ))}
    </div>
  );
}

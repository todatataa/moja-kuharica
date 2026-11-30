import { useState } from "react";
import { SHOPPING_LISTS_API, apiFetch, errorMessage } from "./api";

const emptyItem = { name: "", quantity: "" };

export default function ShoppingListEditor({ list, onChange, onClose, onSessionExpired }) {
  const [name, setName] = useState(list.name);
  const [date, setDate] = useState(list.shoppingDate);
  const [item, setItem] = useState(emptyItem);
  const [editingItemId, setEditingItemId] = useState(null);
  const [saving, setSaving] = useState(false);
  const [status, setStatus] = useState(null);
  const url = `${SHOPPING_LISTS_API}/${list.id}`;

  async function request(path, method, body, apply) {
    if (saving) return;
    setSaving(true);
    setStatus(null);
    const fallback = "Sprememb ni bilo mogoče shraniti.";
    try {
      const response = await apiFetch(url + path, {
        method,
        ...(body && { headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) }),
      });
      if (response.status === 401) {
        onSessionExpired();
        return;
      }
      if (!response.ok) throw new Error(await errorMessage(response, fallback));
      apply(response.status === 204 ? null : await response.json());
      setStatus({ text: "Spremembe so shranjene.", error: false });
    } catch (error) {
      setStatus({ text: error instanceof TypeError ? fallback : error.message, error: true });
    } finally {
      setSaving(false);
    }
  }

  function invalid(text) {
    setStatus({ text, error: true });
  }

  function saveList(event) {
    event.preventDefault();
    const trimmedName = name.trim();
    if (!trimmedName || trimmedName.length > 100) {
      invalid("Naslov seznama mora vsebovati od 1 do 100 znakov.");
      return;
    }
    if (!date) return invalid("Izberi datum nakupa.");
    request("", "PUT", { name: trimmedName, shoppingDate: date }, (updated) => {
      onChange(updated);
      setName(updated.name);
      setDate(updated.shoppingDate);
    });
  }

  function resetItem() {
    setItem(emptyItem);
    setEditingItemId(null);
  }

  function saveItem(event) {
    event.preventDefault();
    const body = { name: item.name.trim(), quantity: item.quantity.trim() };
    if (!body.name || body.name.length > 100 || body.quantity.length > 50) {
      return invalid("Ime sestavine mora vsebovati od 1 do 100 znakov, količina pa največ 50.");
    }
    const updating = editingItemId !== null;
    request(updating ? `/items/${editingItemId}` : "/items", updating ? "PUT" : "POST", body, (saved) => {
      onChange({ ...list, items: updating
        ? list.items.map((entry) => entry.id === saved.id ? saved : entry)
        : [...list.items, saved] });
      resetItem();
    });
  }

  function deleteItem(id) {
    request(`/items/${id}`, "DELETE", null, () => {
      onChange({ ...list, items: list.items.filter((entry) => entry.id !== id) });
      if (editingItemId === id) resetItem();
    });
  }

  return (
    <div className="shopping-form shopping-editor">
      <form onSubmit={saveList} noValidate>
        <fieldset disabled={saving}>
          <legend>Uredi nakupovalni seznam</legend>
          <div className="shopping-fields">
            <label>Naslov seznama<input value={name} onChange={(e) => setName(e.target.value)} /></label>
            <label>Datum nakupa<input type="date" value={date} onChange={(e) => setDate(e.target.value)} /></label>
          </div>
          <button className="btn-primary" type="submit">Shrani seznam</button>
        </fieldset>
      </form>
      <h4>Sestavine</h4>
      {list.items.length === 0 && <p>Seznam še nima sestavin.</p>}
      <ul className="shopping-editor-items">
        {list.items.map((entry) => (
          <li key={entry.id}>
            <span>{entry.name} {entry.quantity && `– ${entry.quantity}`}</span>
            <div className="shopping-editor-actions">
              <button className="btn-text" disabled={saving} type="button" onClick={() => {
                setEditingItemId(entry.id);
                setItem({ name: entry.name, quantity: entry.quantity });
                setStatus(null);
              }}>Uredi</button>
              <button className="btn-text" disabled={saving} type="button" onClick={() => deleteItem(entry.id)}>Odstrani</button>
            </div>
          </li>
        ))}
      </ul>
      <form onSubmit={saveItem} noValidate>
        <fieldset disabled={saving}>
          <legend>{editingItemId === null ? "Dodaj sestavino" : "Uredi sestavino"}</legend>
          <div className="shopping-fields">
            <label>Sestavina<input value={item.name} onChange={(e) => setItem({ ...item, name: e.target.value })} /></label>
            <label>Količina (neobvezno)<input value={item.quantity} onChange={(e) => setItem({ ...item, quantity: e.target.value })} /></label>
          </div>
          <div className="actions">
            <button className="btn-primary" type="submit">{editingItemId === null ? "+ Dodaj sestavino" : "Shrani sestavino"}</button>
            {editingItemId !== null && <button className="btn-text" type="button" onClick={resetItem}>Prekliči</button>}
          </div>
        </fieldset>
      </form>
      {saving && <p role="status">Shranjujem …</p>}
      {status && <p className={`status${status.error ? " error" : ""}`} role="status">{status.text}</p>}
      <button className="btn-text" type="button" disabled={saving} onClick={onClose}>Končaj urejanje</button>
    </div>
  );
}

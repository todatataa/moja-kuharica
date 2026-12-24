import { useState } from "react";
import { API, apiFetch } from "./api";

export default function RecipeSuggestionsResults({ recipes }) {
  const [detail, setDetail] = useState(null);
  const [error, setError] = useState("");
  const [loadingId, setLoadingId] = useState(null);

  async function open(id) {
    setError("");
    if (detail?.id === id) { setDetail(null); return; }
    setLoadingId(id);
    try {
      const response = await apiFetch(`${API}/${id}`);
      if (!response.ok) throw new Error();
      setDetail(await response.json());
    } catch {
      setDetail(null);
      setError("Podrobnosti recepta ni bilo mogoče naložiti.");
    } finally { setLoadingId(null); }
  }

  if (!recipes.length) return <p>Ni ustreznih receptov za vnesene sestavine.</p>;
  return (
    <div className="suggestions-results">
      {error && <p role="alert">{error}</p>}
      <ul>{recipes.map(recipe => (
        <li key={recipe.id}>
          <strong>{recipe.title}</strong>{" "}
          <button type="button" className="btn-text" disabled={loadingId !== null}
            onClick={() => open(recipe.id)} aria-expanded={detail?.id === recipe.id}>
            {detail?.id === recipe.id ? "Skrij" : "Poglej"}
          </button>
          {detail?.id === recipe.id && <div>
            <h4>Sestavine</h4>
            <ul>{(detail.ingredients || "").split(",").filter(s => s.trim()).map((s, i) => <li key={i}>{s.trim()}</li>)}</ul>
            <h4>Navodila</h4><p>{detail.instructions || "Navodila niso na voljo."}</p>
          </div>}
        </li>
      ))}</ul>
    </div>
  );
}

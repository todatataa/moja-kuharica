import { useState } from "react";

export default function RecipeSuggestionsForm({ onSearch, loading }) {
  const [ingredients, setIngredients] = useState("");
  return (
    <form className="suggestions-form" onSubmit={(event) => {
      event.preventDefault();
      onSearch(ingredients.trim());
    }}>
      <label>
        Sestavine doma
        <input value={ingredients} onChange={(event) => setIngredients(event.target.value)}
          placeholder="jajca, mleko, moka" />
      </label>
      <p className="hint">Nazive sestavin ločite z vejico.</p>
      <button className="btn-primary" disabled={loading || !ingredients.split(",").some(s => s.trim())}>
        {loading ? "Iščem …" : "Poišči recepte"}
      </button>
    </form>
  );
}

import { useState } from "react";

export default function RecipeSuggestionsForm({ onSearch, loading }) {
  const [ingredients, setIngredients] = useState("");
  const hasIngredients = ingredients.split(",").some(s => s.trim());
  return (
    <form className="suggestions-form" onSubmit={(event) => {
      event.preventDefault();
      if (loading || !hasIngredients) return;
      onSearch(ingredients.trim());
    }}>
      <label>
        Sestavine doma
        <input value={ingredients} onChange={(event) => setIngredients(event.target.value)}
          placeholder="jajca, mleko, moka" />
      </label>
      <p className="hint">{hasIngredients ? "Nazive sestavin ločite z vejico." : "Vnesite vsaj eno sestavino. Nazive ločite z vejico."}</p>
      <button className="btn-primary" disabled={loading || !hasIngredients}>
        {loading ? "Iščem …" : "Poišči recepte"}
      </button>
    </form>
  );
}

import { validServings } from "./portionIngredients";

export default function RecipePortionSelector({ base, value, onChange }) {
  const valid = validServings(value);
  return <div className="portion-selector">
    <p>Osnovno število porcij {base}</p>
    <label>
      Želeno število porcij
      <input type="number" min="1" step="1" value={value}
        onChange={event => onChange(event.target.value)} aria-invalid={!valid} />
    </label>
    <div className="portion-actions">
      <button type="button" className="btn-text" disabled={!valid || Number(value) <= 1}
        onClick={() => onChange(String(Number(value) - 1))}>− Ena porcija</button>
      <button type="button" className="btn-text" disabled={!valid || !Number.isSafeInteger(Number(value) + 1)}
        onClick={() => onChange(String(Number(value) + 1))}>+ Ena porcija</button>
    </div>
    {!valid && <p role="alert">Vnesite celo število porcij, večje od 0.</p>}
    <button type="button" className="btn-text" onClick={() => onChange(String(base))}>Osnovne porcije</button>
  </div>;
}

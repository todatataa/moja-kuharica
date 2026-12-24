import { validServings } from "./portionIngredients";

export default function RecipeIngredientsEditor({ base, ingredients, onBaseChange, onChange }) {
  function update(index, field, value) {
    onChange(ingredients.map((item, i) => i === index ? { ...item, [field]: value } : item));
  }
  return <fieldset className="portion-editor">
    <legend>Porcije in sestavine</legend>
    <label>Osnovno število porcij
      <input type="number" min="1" step="1" required value={base}
        onChange={event => onBaseChange(event.target.value)} />
    </label>
    {!validServings(base) && <p role="alert">Število porcij mora biti celo število, večje od 0.</p>}
    {ingredients.map((item, index) => <div className="ingredient-row" key={index}>
      <label>Naziv
        <input value={item.name} required onChange={e => update(index, "name", e.target.value)} />
      </label>
      <label>Količina
        <input type="number" min="0" step="any" value={item.quantity}
          onChange={e => update(index, "quantity", e.target.value)} />
      </label>
      <label>Enota
        <input value={item.unit} placeholder="g, ml, kos" onChange={e => update(index, "unit", e.target.value)} />
      </label>
      <button type="button" className="btn-text" onClick={() => onChange(ingredients.filter((_, i) => i !== index))}>Odstrani</button>
    </div>)}
    <button type="button" className="btn-text" onClick={() => onChange([...ingredients, { name: "", quantity: "", unit: "" }])}>Dodaj sestavino</button>
  </fieldset>;
}

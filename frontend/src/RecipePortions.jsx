import { useState } from "react";
import RecipePortionSelector from "./RecipePortionSelector";
import ScaledIngredients from "./ScaledIngredients";
import { parseIngredient, validServings } from "./portionIngredients";

export default function RecipePortions({ recipe }) {
  const base = recipe.baseServings;
  const [servings, setServings] = useState(String(base ?? ""));
  const legacy = (recipe.ingredients || "").split(",").filter(s => s.trim()).map(parseIngredient);
  const items = Array.isArray(recipe.ingredientDetails) ? recipe.ingredientDetails : legacy;
  return <section className="recipe-portions">
    <h4>Sestavine</h4>
    {validServings(base) && <RecipePortionSelector base={base} value={servings} onChange={setServings} />}
    <ScaledIngredients ingredients={items} base={base} servings={servings} />
  </section>;
}

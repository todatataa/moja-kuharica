import { useEffect, useRef, useState } from "react";
import RecipePortionSelector from "./RecipePortionSelector";
import ScaledIngredients from "./ScaledIngredients";
import { validServings } from "./portionIngredients";
import { API, apiFetch } from "./api";

export async function fetchScaledIngredients(id, servings, signal) {
  if (!validServings(servings)) throw new Error("Neveljavno število porcij.");
  const response = await apiFetch(`${API}/${id}/scaled?servings=${Number(servings)}`, { signal });
  if (!response.ok) throw new Error(`HTTP ${response.status}`);
  const data = await response.json();
  if (data.servings !== Number(servings) || !Array.isArray(data.ingredientDetails)) {
    throw new Error("Neveljaven odgovor strežnika.");
  }
  return data.ingredientDetails;
}

export default function RecipePortions({ recipe }) {
  const base = recipe.baseServings;
  const [servings, setServings] = useState(String(base ?? ""));
  const [scaled, setScaled] = useState(null);
  const [status, setStatus] = useState("");
  const request = useRef(null);
  useEffect(() => () => request.current?.abort(), []);

  async function changeServings(value) {
    request.current?.abort();
    setServings(value);
    setScaled(null);
    setStatus("");
    if (!validServings(value) || Number(value) === base) return;

    const controller = new AbortController();
    request.current = controller;
    setStatus("loading");
    try {
      const items = await fetchScaledIngredients(recipe.id, value, controller.signal);
      if (controller.signal.aborted) return;
      setScaled(items);
      setStatus("");
    } catch {
      if (!controller.signal.aborted) setStatus("error");
    }
  }

  const structured = validServings(base) && recipe.ingredientDetails?.length > 0;
  const items = structured ? recipe.ingredientDetails :
    (recipe.ingredients || "").split(",").filter(s => s.trim()).map(name => ({ name: name.trim() }));

  return <section className="recipe-portions">
    <h4>Sestavine</h4>
    {structured && <RecipePortionSelector base={base} value={servings} onChange={changeServings} />}
    {status === "loading" && <p role="status">Preračunavam količine …</p>}
    {status === "error" && <p role="alert">Preračun ni uspel. Prikazane so osnovne količine.</p>}
    {status !== "loading" && <ScaledIngredients ingredients={scaled ?? items} />}
  </section>;
}

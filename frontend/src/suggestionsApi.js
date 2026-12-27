import { API, apiFetch } from "./api";

export async function fetchRecipeSuggestions(ingredients) {
  const params = new URLSearchParams({ ingredients });
  const response = await apiFetch(`${API}/suggestions?${params}`);
  if (!response.ok) throw new Error(`HTTP ${response.status}`);
  const recipes = await response.json();
  if (!Array.isArray(recipes)) throw new Error("Neveljaven seznam receptov.");
  return recipes;
}

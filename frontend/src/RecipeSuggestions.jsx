import { useRef, useState } from "react";
import RecipeSuggestionsForm from "./RecipeSuggestionsForm";
import RecipeSuggestionsResults from "./RecipeSuggestionsResults";
import RecipeSuggestionsStatus from "./RecipeSuggestionsStatus";

export default function RecipeSuggestions() {
  const [results, setResults] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [search, setSearch] = useState(0);
  const request = useRef(0);

  async function find(ingredients) {
    const id = ++request.current;
    setLoading(true);
    setError("");
    setResults(null);
    try {
      // Ivanova povezava z API-jem bo na voljo po združitvi njegove veje.
      const modules = import.meta.glob("./suggestionsApi.js");
      if (!modules["./suggestionsApi.js"]) throw new Error("API še ni povezan.");
      const { fetchRecipeSuggestions } = await modules["./suggestionsApi.js"]();
      const data = await fetchRecipeSuggestions(ingredients);
      if (id === request.current) { setResults(data); setSearch(id); }
    } catch {
      if (id === request.current) setError("Predlogov ni bilo mogoče naložiti. Poskusite znova.");
    } finally { if (id === request.current) setLoading(false); }
  }

  return <section className="suggestions">
    <h2>Predlogi receptov</h2>
    <RecipeSuggestionsForm onSearch={find} loading={loading} />
    <RecipeSuggestionsStatus loading={loading} error={error} />
    {results !== null && <RecipeSuggestionsResults key={search} recipes={results} />}
  </section>;
}

export default function RecipeSuggestionsStatus({ loading, error }) {
  if (loading) return <p role="status">Nalaganje predlogov …</p>;
  if (error) return <p role="alert">{error}</p>;
  return null;
}

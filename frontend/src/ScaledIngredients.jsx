import { formatQuantity, ingredientText } from "./portionIngredients";

export default function ScaledIngredients({ ingredients }) {
  return <ul>
    {ingredients.map((item, index) => (
      <li key={index}>{ingredientText({
        ...item, quantity: item.quantity == null ? "" : formatQuantity(item.quantity),
      })}</li>
    ))}
  </ul>;
}

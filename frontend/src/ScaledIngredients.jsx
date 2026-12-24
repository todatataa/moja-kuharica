import { formatQuantity, ingredientText, scalePreview, validServings } from "./portionIngredients";

export default function ScaledIngredients({ ingredients, base, servings }) {
  return <ul>
    {ingredients.map((item, index) => {
      const quantity = scalePreview(item.quantity, base, servings);
      return <li key={index}>{validServings(servings) && quantity !== null
        ? ingredientText({ ...item, quantity: formatQuantity(quantity) })
        : ingredientText(item)}</li>;
    })}
  </ul>;
}

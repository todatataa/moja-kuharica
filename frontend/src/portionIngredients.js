// Prepozna količino in enoto na začetku zapisa, npr. "200 g moke".
export function parseIngredient(text) {
  const match = String(text).trim().match(/^(\d+(?:[.,]\d+)?)\s+([^\s]+)\s+(.+)$/);
  return match
    ? { quantity: match[1].replace(",", "."), unit: match[2], name: match[3] }
    : { quantity: "", unit: "", name: String(text).trim() };
}

export function ingredientText({ quantity, unit, name }) {
  return [quantity, unit, name].filter(value => value != null && String(value).trim()).join(" ");
}

export function validServings(value) {
  return /^\d+$/.test(String(value)) && Number(value) <= 2147483647 && Number(value) > 0;
}

export function scalePreview(quantity, base, target) {
  if (!validServings(base) || !validServings(target) || quantity == null || quantity === "" ||
      !Number.isFinite(Number(quantity)) || Number(quantity) < 0) return null;
  const scaled = Number(quantity) * Number(target) / Number(base);
  return Number.isFinite(scaled) ? Math.round((scaled + Number.EPSILON) * 100) / 100 : null;
}

const decimal = new Intl.NumberFormat("sl-SI", { maximumFractionDigits: 10, useGrouping: false });
export const formatQuantity = value => decimal.format(value);

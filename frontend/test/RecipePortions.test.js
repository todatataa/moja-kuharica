import assert from "node:assert/strict";
import { after, test } from "node:test";
import { createElement } from "react";
import { renderToStaticMarkup } from "react-dom/server";
import { createServer } from "vite";

const vite = await createServer({
  server: { middlewareMode: true, hmr: false, watch: null },
  optimizeDeps: { noDiscovery: true },
});
after(() => vite.close());
const { scalePreview, validServings, parseIngredient } = await vite.ssrLoadModule("/src/portionIngredients.js");
const { default: ScaledIngredients } = await vite.ssrLoadModule("/src/ScaledIngredients.jsx");
const { default: RecipePortions } = await vite.ssrLoadModule("/src/RecipePortions.jsx");

test("Povečanje in zmanjšanje porcij", () => {
  assert.equal(scalePreview(200, 2, 4), 400);
  assert.equal(scalePreview(400, 4, 2), 200);
});
test("Osnovne in decimalne količine", () => {
  assert.equal(scalePreview(25.5, 2, 2), 25.5);
  assert.equal(scalePreview(1, 3, 2), 0.67);
  assert.equal(scalePreview(0, 2, 4), 0);
});
test("Neveljavne porcije ne sprožijo izračuna", () => {
  for (const value of ["", "0", "-1", "1.5", "abc"]) {
    assert.equal(validServings(value), false);
    assert.equal(scalePreview(200, 2, value), null);
  }
  assert.equal(scalePreview(null, 0, 2), null);
  assert.equal(scalePreview(-1, 2, 4), null);
});
test("Prikaz ohrani naziv in enoto", () => {
  const html = renderToStaticMarkup(createElement(ScaledIngredients, {
    ingredients: [{ quantity: 200, unit: "g", name: "moke" }], base: 2, servings: 4,
  }));
  assert.match(html, /400 g moke/);
});
test("Stari recept ostane viden brez izbire porcij", () => {
  assert.deepEqual(parseIngredient("200 g moke"), { quantity: "200", unit: "g", name: "moke" });
  const html = renderToStaticMarkup(createElement(RecipePortions, { recipe: { ingredients: "sol po okusu" } }));
  assert.match(html, /sol po okusu/);
  assert.doesNotMatch(html, /Želeno število porcij/);
});

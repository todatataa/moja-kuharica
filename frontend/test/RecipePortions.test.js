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
const { default: RecipePortions, fetchScaledIngredients } = await vite.ssrLoadModule("/src/RecipePortions.jsx");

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
    ingredients: [{ quantity: 400, unit: "g", name: "moke" }],
  }));
  assert.match(html, /400 g moke/);
});
test("Stari recept ostane viden brez izbire porcij", () => {
  assert.deepEqual(parseIngredient("200 g moke"), { quantity: "200", unit: "g", name: "moke" });
  const html = renderToStaticMarkup(createElement(RecipePortions, { recipe: { ingredients: "sol po okusu", ingredientDetails: [] } }));
  assert.match(html, /sol po okusu/);
  assert.doesNotMatch(html, /Želeno število porcij/);
});

test("API vrne količine za izbrano število porcij brez ponovnega množenja", async (t) => {
  const items = [{ name: "moka", quantity: 400, unit: "g" }, { name: "sol po okusu", quantity: null }];
  t.mock.method(globalThis, "fetch", async (url) => {
    assert.ok(url.endsWith("/22/scaled?servings=4"));
    return Response.json({ servings: 4, ingredientDetails: items });
  });
  const ingredients = await fetchScaledIngredients(22, "4");
  assert.deepEqual(ingredients, items);
  const html = renderToStaticMarkup(createElement(ScaledIngredients, { ingredients }));
  assert.match(html, /400 g moka/);
  assert.match(html, /<li>sol po okusu<\/li>/);
});

test("Neveljavne porcije ne sprožijo zahtevka, napaka API-ja se posreduje obličju", async (t) => {
  const request = t.mock.method(globalThis, "fetch", async () => new Response(null, { status: 400 }));
  await assert.rejects(fetchScaledIngredients(22, "0"), /Neveljavno/);
  assert.equal(request.mock.callCount(), 0);
  await assert.rejects(fetchScaledIngredients(22, "4"), /HTTP 400/);
});

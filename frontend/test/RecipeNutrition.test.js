import assert from "node:assert/strict";
import { after, test } from "node:test";
import { createElement } from "react";
import { renderToStaticMarkup } from "react-dom/server";
import { createServer } from "vite";

// Testi za preverjanje pravilnega prikaza hranilnih vrednosti,
// merskih enot ter obravnave manjkajočih in ničelnih vrednosti.

const vite = await createServer({
  server: { middlewareMode: true, hmr: false, watch: null },
  optimizeDeps: { noDiscovery: true },
});
after(() => vite.close());
const { default: RecipeNutrition } = await vite.ssrLoadModule("/src/RecipeNutrition.jsx");

function render(recipe) {
  return renderToStaticMarkup(createElement(RecipeNutrition, { recipe }));
}

test("AC-2: hranilne vrednosti na porcijo z enotami", () => {
  const html = render({ calories: 450, protein: 25.5, carbohydrates: 50, fat: 15 });
  assert.match(html, /Hranilne vrednosti na porcijo/);
  assert.match(html, /Kalorije<\/dt><dd>450 kcal/);
  assert.match(html, /Beljakovine<\/dt><dd>25,5 g/);
  assert.match(html, /Ogljikovi hidrati<\/dt><dd>50 g/);
  assert.match(html, /Maščobe<\/dt><dd>15 g/);
});

test("AC-4: recept brez podatkov ali z vrednostmi null", () => {
  for (const recipe of [{}, { calories: null, protein: null, carbohydrates: null, fat: null }]) {
    assert.match(render(recipe), /Hranilni podatki niso na voljo/);
  }
});

test("Ničla je veljavna, manjkajoče vrednosti označuje pomišljaj", () => {
  const html = render({ calories: null, fat: 0 });
  assert.match(html, /Maščobe<\/dt><dd>0 g/);
  assert.equal(html.match(/<dd>—<\/dd>/g)?.length, 3);
});

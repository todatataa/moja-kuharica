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
const { default: Form } = await vite.ssrLoadModule("/src/RecipeSuggestionsForm.jsx");
const { default: Results } = await vite.ssrLoadModule("/src/RecipeSuggestionsResults.jsx");
const { default: Status } = await vite.ssrLoadModule("/src/RecipeSuggestionsStatus.jsx");
const render = (component, props) => renderToStaticMarkup(createElement(component, props));

test("Obrazec prikazuje vnos sestavin", () => {
  const html = render(Form, { onSearch() {}, loading: false });
  assert.match(html, /Sestavine doma/);
  assert.match(html, /jajca, mleko, moka/);
});
test("Rezultati vsebujejo naslov in odpiranje", () => {
  const html = render(Results, { recipes: [{ id: 1, title: "Palačinke" }] });
  assert.match(html, /Palačinke/);
  assert.match(html, /Poglej/);
});
test("Prazen rezultat ima sporočilo", () => {
  assert.match(render(Results, { recipes: [] }), /Ni ustreznih receptov/);
});
test("Med iskanjem je prikazano nalaganje", () => {
  assert.match(render(Status, { loading: true }), /role="status"/);
});
test("Ob napaki se prikaže obvestilo", () => {
  const html = render(Status, { error: "Predlogov ni bilo mogoče naložiti." });
  assert.match(html, /role="alert"/);
  assert.match(html, /Predlogov ni bilo mogoče naložiti/);
});

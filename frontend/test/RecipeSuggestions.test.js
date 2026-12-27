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
const { fetchRecipeSuggestions } = await vite.ssrLoadModule("/src/suggestionsApi.js");
const render = (component, props) => renderToStaticMarkup(createElement(component, props));

test("Obrazec prikazuje vnos sestavin", () => {
  const html = render(Form, { onSearch() {}, loading: false });
  assert.match(html, /Sestavine doma/);
  assert.match(html, /Vnesite vsaj eno sestavino/);
  assert.match(html, /<button[^>]*disabled/);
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

test("API pravilno kodira sestavine in vrne predloge", async (t) => {
  const ingredients = "česen, sol & poper";
  const recipes = [{ id: 1, title: "Juha" }];
  t.mock.method(globalThis, "fetch", async (url) => {
    const request = new URL(url, "http://localhost");
    assert.ok(request.pathname.endsWith("/suggestions"));
    assert.equal(request.searchParams.get("ingredients"), ingredients);
    return Response.json(recipes);
  });
  assert.deepEqual(await fetchRecipeSuggestions(ingredients), recipes);
});

test("API razlikuje med praznim seznamom in napako", async (t) => {
  const fetchMock = t.mock.method(globalThis, "fetch", async () => Response.json([]));
  assert.deepEqual(await fetchRecipeSuggestions("moka"), []);
  fetchMock.mock.mockImplementation(async () => new Response(null, { status: 400 }));
  await assert.rejects(fetchRecipeSuggestions(","), /HTTP 400/);
  fetchMock.mock.mockImplementation(async () => Response.json({}));
  await assert.rejects(fetchRecipeSuggestions("moka"), /Neveljaven seznam/);
});

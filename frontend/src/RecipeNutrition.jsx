// Komponenta za prikaz hranilnih vrednosti recepta na eno porcijo.
// Upošteva manjkajoče podatke in slovenski zapis decimalnih števil.

const nutrients = [
  ["calories", "Kalorije", "kcal"],
  ["protein", "Beljakovine", "g"],
  ["carbohydrates", "Ogljikovi hidrati", "g"],
  ["fat", "Maščobe", "g"],
];

const number = new Intl.NumberFormat("sl-SI", { maximumFractionDigits: 2 });

export default function RecipeNutrition({ recipe }) {
  const available = nutrients.some(([key]) => recipe[key] != null);

  return (
    <section className="nutrition">
      <h4>Hranilne vrednosti na porcijo</h4>
      {available ? (
        <dl>
          {nutrients.map(([key, label, unit]) => (
            <div key={key}>
              <dt>{label}</dt>
              <dd>{recipe[key] == null ? "—" : `${number.format(recipe[key])} ${unit}`}</dd>
            </div>
          ))}
        </dl>
      ) : (
        <p>Hranilni podatki niso na voljo</p>
      )}
    </section>
  );
}

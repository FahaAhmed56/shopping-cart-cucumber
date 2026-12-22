# Shopping Cart — Cucumber BDD (CSE482 Lab Project, Part A)

COMSATS CSE482 (Automated Software Testing) — Question 1, Part A: a Java
`shop.Cart` class (Maven + Cucumber 7 + JUnit 5) tested with Gherkin feature
files, covering Task 1 (Gherkin & Cucumber basics) and Task 2 (intermediate
Cucumber: Background, Scenario Outline, Data Tables, custom parameter types,
hooks, tags, reporting, shared state via picocontainer).

## ⚠️ Read this first — one thing you must do before submitting

This project was built and the **business logic was verified directly in
plain Java** (see `verify/`), but it was *not* possible to run the real
`mvn test` in the environment it was built in, because that sandbox's
network allow-list blocks `repo.maven.apache.org` (Maven Central) — so
Cucumber/JUnit could never be downloaded there. That is a restriction of
the build box, not of this project: on your own laptop, with normal
internet access, `mvn test` will download the dependencies the first time
and run normally.

**Before you submit, on your own machine:**
1. Run `mvn test` once. Confirm it actually passes (see "Run the tests"
   below). This also downloads everything into your local `~/.m2` cache.
2. The brief (1C) asks for a screenshot of the **undefined-step snippets**
   Cucumber prints *before* you have step definitions. Since this
   submission already includes finished step definitions, reproduce that
   moment by temporarily hiding them, then restore them:
   ```bash
   mkdir -p /tmp/steps-backup
   mv src/test/java/shop/steps/*.java /tmp/steps-backup/
   mvn test            # Cucumber now prints "You can implement this step..." snippets
   # take your screenshot of that console output
   mv /tmp/steps-backup/*.java src/test/java/shop/steps/
   mvn test            # confirm everything is back to green before you submit
   ```
3. Take the two required screenshots for submission: **all scenarios
   passing**, and **one tag run** (see commands below).

## Prerequisites

- Java 17+
- Maven 3.6+
- A normal internet connection (to resolve Cucumber/JUnit from Maven Central
  the first time)

## Project layout

```
pom.xml
README.md
src/main/java/shop/Cart.java                     business logic (Task 1D) — no Spring/DB/browser
src/test/java/shop/runner/RunCucumberTest.java    JUnit 5 @Suite entry point (Task 1A)
src/test/java/shop/steps/CartSteps.java           Task 1 step definitions (plain fields, 1C)
src/test/java/shop/steps/World.java               Task 2 shared state (2G)
src/test/java/shop/steps/Hooks.java                @Before/@After/@AfterStep (2D)
src/test/java/shop/steps/ParameterTypes.java       custom {money} type (2C)
src/test/java/shop/steps/AdvancedCartSteps.java    Task 2 step definitions (data table, outline, errors)
src/test/resources/features/cart.feature           Task 1 scenarios (1B, 1E)
src/test/resources/features/cart_advanced.feature   Task 2 scenarios (2A–2G)
src/test/resources/junit-platform.properties        glue package, tags, reporting plugins (Task 2E/2F)
reports/                                            HTML + JSON report land here after `mvn test`
verify/VerifyCartLogic.java                         plain-Java logic check (not part of the suite, see above)
```

## Run the tests

```bash
mvn test
```

This runs every scenario in both feature files and writes:
- `reports/cucumber.html` — human-readable report (commit this, per the
  submission requirements)
- `reports/cucumber.json` — machine-readable report

## Run by tag (Task 2E)

Scenarios are tagged `@smoke`, `@regression` and `@negative`.

```bash
mvn test -Dcucumber.filter.tags="@smoke"        # only smoke scenarios
mvn test -Dcucumber.filter.tags="@regression"   # only regression scenarios
mvn test -Dcucumber.filter.tags="@negative"     # only the negative/error scenarios
mvn test -Dcucumber.filter.tags="not @negative" # everything EXCEPT the negative ones
```

(Defaults — the glue package and the reporting plugins — live in
`src/test/resources/junit-platform.properties`; the tag filter is left open
by default so a plain `mvn test` runs everything, and is overridden from the
command line as above.)

## What each rule means (for the cart)

| Rule | Behaviour |
|---|---|
| Catalogue | Pen $2, Notebook $5, Backpack $40, Headphones $60 |
| Max per item | 10 units; the 11th attempt throws `"Cannot have more than 10 of <Item> in the cart"` |
| Quantity | Must be ≥ 1; `addItem(x, 0)` throws `"Quantity must be at least 1"` |
| SAVE10 | 10% off, any subtotal |
| SAVE20 | 20% off, only once the subtotal is ≥ $100 (otherwise accepted but has no effect) |
| Any other code | throws `"Invalid code"` |
| Shipping | $5, free once the **discounted** subtotal is ≥ $50, and free on an empty cart (nothing to ship) |

That last empty-cart case is the one subtlety worth knowing about: the
brief's own Task 1B scenario requires an empty cart's **total** to be $0.00.
Read literally, "$5 unless the discounted subtotal is $50+" would charge $5
shipping on nothing — so `Cart.getShippingCost()` explicitly returns $0 when
the cart is empty. This was actually caught by the plain-Java verification
run (see `verify/`), not assumed up front — worth mentioning if your
instructor asks about edge cases.

## Task 2 feature highlights

- **Background** creates a fresh empty cart before every scenario (2A).
- **Scenario Outline** (`cart_advanced.feature`) drives 7 rows of discount
  code / shipping-boundary combinations through one set of step lines, using
  a Data Table whose cells reference the Outline's `<placeholders>` — Cucumber
  substitutes those before the table is parsed (2A + 2B together).
- **Custom `{money}` parameter type** (`ParameterTypes.java`) parses `"$45.00"`
  straight to a `Double`, used in the grand-total and shipping-fee steps (2C).
- **`@Before`/`@After`/`@AfterStep`** hooks in `Hooks.java` create/clear the
  shared cart and attach a note to the scenario if a step fails (2D).
- **Shared `World`**, injected by `cucumber-picocontainer`, is how
  `Hooks` and `AdvancedCartSteps` see the same `Cart` and the same caught
  exception across steps (2G). All three error rules (zero quantity, an
  11th unit, an invalid code) are exercised against this shared cart, each
  checking the exact exception message.

Task 1's `CartSteps.java` deliberately keeps its own cart in a private field
(per 1C) rather than using `World`, so Task 1 stands on its own; Task 2's
steps are worded differently ("hold" vs "contain", "attempts to add" vs
"tries to add") so the two step classes never collide as duplicate/ambiguous
matches.

## Git

```bash
git init
git add .
git commit -m "Part A: Cucumber BDD for the Shopping Cart (Task 1 + Task 2)"
git remote add origin <your-empty-GitHub-repo-URL>
git push -u origin main
```

# Agent guide

A private planner and journal that people host themselves. One Spring Boot process serves the API and the React frontend and keeps its data in one PostgreSQL database.

The product has no name yet. `hibisumi` is the repository name and "Planner" is a placeholder on the page. Keep both out of package names and module IDs.

**State:** the foundation runs, CI checks it, and the first person can create an account and sign in. Invitations and spaces come next. Foundation tasks that wait for the first code that needs them: the event envelope of FND.08, then FND.09, FND.10 and FND.17. The dark run of FND.16 waits for the theme switch (UI.09).

## Run it

```sh
docker compose up --build     # everything at http://localhost:8080
docker compose down           # stop and keep the data
```

To work on the code, run the three parts separately:

```sh
docker compose up -d db
./gradlew bootRun             # API at http://localhost:8080
cd frontend && npm install && npm run dev   # page at http://localhost:5173
```

Gradle downloads Java 25 by itself but needs some Java (17 or newer) to start. With Homebrew's Java:

```sh
export JAVA_HOME="$(brew --prefix openjdk)/libexec/openjdk.jdk/Contents/Home"
```

`APP_PORT`, `DB_PORT` and `DB_PASSWORD` can be set in `.env`. The default password is for local use only.

## Check it

```sh
./gradlew build               # compiles, tests on a real PostgreSQL, checks modules and tables (needs Docker)
cd frontend && npm run build  # type check and build

cd frontend && npx playwright install chromium # once
npm run test:browser         # starts its own app with an empty database and removes it afterwards
```

CI runs all of this on every pull request.

After changing a dependency in `build.gradle.kts`, run `./gradlew dependencies --write-locks`.

## Where to look

| Question | Place |
|---|---|
| What the product does and why | `docs/product-plan.md` |
| Decisions and their reasons | `docs/adr`, one file each. Add the next number for a new one |
| Tasks, their order and when each is done | `docs/backlog.md`, the same tasks are in Jira project HS |
| Look, wording, motion and controls | `docs/design-book.html`, open it in a browser |
| Colours, sizes and timings in code | `frontend/src/tokens.css` |
| Server settings | `src/main/resources/application.yaml` |
| Backend code | `src/main/java/app/<module>` |
| Database migrations | `src/main/resources/db/migration/<module>` |
| Frontend code | `frontend/src` |

`docs/backlog.csv` was imported into Jira once. Importing it again would duplicate every task.

## Modules

Create a package when work on its module starts, not before. Update the last column in the same change.

| Module | Package | Owns | Backlog | Jira | State |
|---|---|---|---|---|---|
| Identity | `app.identity` | Accounts, sign-in, sessions | IDN | HS-4 | IDN.01, IDN.02, IDN.03 and IDN.06 done |
| Spaces | `app.spaces` | Personal and shared spaces, members, roles | SPC | HS-5 | Not started |
| Module registry | `app.registry` | Installed modules, switches, access, day summaries | REG | HS-7 | Not started |
| Planner | `app.planner` | Week, day, tasks, contexts | PLN | HS-9 | Not started |
| Calendar | `app.calendar` | Events, repeats, birthdays, holidays | CAL | HS-10 | Not started |
| Files | `app.files` | Uploads and downloads | FIL | HS-11 | Not started |
| Journal | `app.journal` | Entries, photos, revisions | JRN | HS-12 | Not started |
| Search | `app.search` | One search across modules | SRC | HS-13 | Not started |
| Export | `app.export` | Export archive | EXP | HS-14 | Not started |
| Family Space | `app.family` | Family template, shopping lists | FAM | HS-15 | Not started |
| Habits | `app.habits` | Habits, targets, results | HAB | HS-16 | Not started |
| Fitness | `app.fitness` | Activities, weight, mood, sleep | FIT | HS-17 | Not started |
| Trackers | `app.trackers` | Trackers that people define | TRK | HS-18 | Not started |
| Games | `app.games` | Library, sessions, sharing | GAM | HS-19 | Not started |
| Finance | `app.finance` | Accounts, ledger, budgets, reports | FIN | HS-20 | Not started |
| Reviews | `app.reviews` | Goals, collections, recaps | REV | HS-21 | Not started |
| Messaging | `app.messaging` | Telegram and Slack | MSG | HS-23 | Not started |
| Investments | `app.investments` | Portfolios, property, net worth | INV | HS-24 | Not started |

Work outside a single module: decisions (DEC, HS-1), foundation (FND, HS-3), design system (UI, HS-6), installable app (PWA, HS-8), paid packages and cloud (COM, HS-22).

### Rules for a module

- Other modules may use only the classes directly in `app.<module>`. Everything in its subpackages is internal. `ModulesTest` fails when this is broken.
- A module reads and writes only its own tables and names them `<module>_<name>`. Foreign keys to another module are not allowed either. `TableOwnershipTest` checks the code and the migrations.
- Migrations are `V1__what_it_does.sql`, `V2__…` inside the module's folder. Each module counts from 1. Never edit a migration that has been merged.
- Use a direct call when both changes must succeed together. Use an event for side effects.
- Every record belongs to a space and has an author, a version and timestamps. Check membership on the server for every request, including search, export and downloads.
- Store birthdays and day entries as local dates. Store timed events as an instant with the original time zone.

### Start a module

1. Read its section in `docs/backlog.md` and the plan sections named there.
2. Modules with screens start with a design review task. Do that first.
3. Create `app.<module>` with a `package-info.java` that says what the module owns.
4. Add its migrations and tests, then update the table above.

### API

- Everything under `/api/` needs a signed-in person unless `SecurityConfig` names it as open.
- `Principal.getName()` is the account ID. Read the name and the role from the database, because they can change during a session.
- The status says what went wrong. For wrong input, `fields` maps each field to the text to show next to it. Put that text in the validation annotation. See `ApiErrors`.
- Take the time from the `Clock` bean, so a test can set it. PostgreSQL creates IDs with `uuidv7()`.

## Frontend

- Follow `docs/design-book.html`. Text on the page is British English.
- Take every colour, size and timing from `tokens.css`. The design book has its own copy of these values, so change both together.
- Styles go in CSS Modules next to the component. Load server data with TanStack Query.
- Shared controls are in `frontend/src/ui`. Call the server through `api()` in `frontend/src/api.ts`, which adds the protection token and reads errors.
- API addresses start with `/api/`. Every other address opens the frontend.

## Tasks

Tasks have codes such as `PLN.05`. The code is in the Jira summary:

```sh
acli jira workitem search --jql 'project = HS AND summary ~ "PLN.05"' --fields key,summary,status
```

Take tasks in milestone order and finish the ones listed under "After" first. "Done for every task" at the top of the backlog applies to all of them. Questions that only the owner can answer are in DEC. Ask instead of choosing.

Work on a branch and open a pull request. The owner reviews and merges it.

# Agent guide

A private planner and journal that people host themselves. One Spring Boot process serves the API and the React frontend and keeps its data in one PostgreSQL database.

The product has no name yet. `hibisumi` is the name of the repository and of the Java package, and both stay when the product gets its name. "Planner" is a placeholder on the page. Keep both names out of module IDs.

The code is under AGPL-3.0, see `LICENSE`. Every dependency needs a license that is compatible with it. Ask the owner before code from anyone else is merged: paid modules need a contributor agreement first.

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
| What the product does, its tasks, their order and status | Jira project HS |
| Decisions and their reasons | Jira, the DEC tasks in epic HS-1. Done means agreed |
| Look, wording, motion and controls | `docs/design-book.html`, open it in a browser |
| Colours, sizes and timings in code | `frontend/src/tokens.css` |
| Server settings | `src/main/resources/application.yaml` |
| Backend code | `src/main/java/dev/mardeus/hibisumi/<module>` |
| Database migrations | `src/main/resources/db/migration/<module>` |
| Frontend code | `frontend/src` |

## Modules

Packages are inside `dev.mardeus.hibisumi`. Create one when work on its module starts, not before.

| Module | Package | Owns | Task codes | Jira epic |
|---|---|---|---|---|
| Identity | `identity` | Accounts, sign-in, sessions | IDN | HS-4 |
| Spaces | `spaces` | Personal and shared spaces, members, roles | SPC | HS-5 |
| Module registry | `registry` | Installed modules, switches, access, day summaries | REG | HS-7 |
| Planner | `planner` | Week, day, tasks, contexts | PLN | HS-9 |
| Calendar | `calendar` | Events, repeats, birthdays, holidays | CAL | HS-10 |
| Files | `files` | Uploads and downloads | FIL | HS-11 |
| Journal | `journal` | Entries, photos, revisions | JRN | HS-12 |
| Search | `search` | One search across modules | SRC | HS-13 |
| Export | `export` | Export archive | EXP | HS-14 |
| Family Space | `family` | Family template, shopping lists | FAM | HS-15 |
| Habits | `habits` | Habits, targets, results | HAB | HS-16 |
| Fitness | `fitness` | Activities, weight, mood, sleep | FIT | HS-17 |
| Trackers | `trackers` | Trackers that people define | TRK | HS-18 |
| Games | `games` | Library, sessions, sharing | GAM | HS-19 |
| Finance | `finance` | Accounts, ledger, budgets, reports | FIN | HS-20 |
| Reviews | `reviews` | Goals, collections, recaps | REV | HS-21 |
| Messaging | `messaging` | Telegram and Slack | MSG | HS-23 |
| Investments | `investments` | Portfolios, property, net worth | INV | HS-24 |

Work outside a single module: decisions (DEC, HS-1), foundation (FND, HS-3), design system (UI, HS-6), installable app (PWA, HS-8), paid packages and cloud (COM, HS-22).

### Rules for a module

- Other modules may use only the classes directly in the module's package. Everything in its subpackages is internal. `ModulesTest` fails when this is broken.
- A module with real rules, such as Finance, Calendar, Planner or Spaces, has layers as subpackages: `web`, `application`, `domain` and `infrastructure`. `domain` holds the rules and uses neither Spring, SQL nor another layer. The first such module adds an ArchUnit test for this. A small module, such as Identity, stays flat.
- A module reads and writes only its own tables and names them `<module>_<name>`. Foreign keys to another module are not allowed either. `TableOwnershipTest` checks the code and the migrations.
- Migrations are `V1__what_it_does.sql`, `V2__…` inside the module's folder. Each module counts from 1. Never edit a migration that has been merged.
- Use a direct call when both changes must succeed together. Use an event for side effects.
- Every record belongs to a space and has an author, a version and timestamps. Check membership on the server for every request, including search, export and downloads.
- Store birthdays and day entries as local dates. Store timed events as an instant with the original time zone.

### Start a module

1. Read its epic in Jira and the tasks inside.
2. Modules with screens start with a design review task. Do that first.
3. Create the module's package with its migrations and tests.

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

## Code comments

Do not write comments that repeat the code, say what a class or function does, or mark a placeholder. Use a clear name instead. Write a comment only for a reason that the code cannot show and that someone would otherwise break.

## Tasks

Plans, tasks, decisions and their status live only in Jira, project HS. Do not add them or progress notes to the repository. Write the answer to a question from DEC in its task, and add a DEC task for a new decision.

Tasks have codes such as `PLN.05`. The code is in the Jira summary:

```sh
acli jira workitem search --jql 'project = HS AND summary ~ "PLN.05"' --fields key,summary,status
```

Take tasks in milestone order (labels `m01` to `m16`) and finish the ones listed under "After" first. "Done for every task" in the description of each epic applies to all of its tasks. Questions that only the owner can answer are in DEC. Ask instead of choosing.

Work on a branch and open a pull request. The owner reviews and merges it.

# Personal planner · Product and engineering plan

Revision 0.1 · 30 December 2026 · Working title pending

## 1. Product contract

An English-language, private planner for Linux self-hosting and a future managed cloud. Start with January 2027 fixtures. Accept arbitrary years, leap days, user time zones and configurable weeks. The first release works with manual entry and no provider accounts. Light is the default. Keep dark mode, keyboard access and touch input equally usable. No work time sheets, rewards, streak pressure or illustrations.

A week shows a short summary for each day. Opening a date presents its full plan and journal. Returning restores the exact week, position and focus. Calendar and diary use the same underlying entries. Never surface personal summaries in a family view. Use the global design book and tokens.css. Each module gets its own design review before implementation. This document fixes behaviour and leaves command placement, page composition and navigation density open.

### Decisions and proposals

| Agreed direction | Implementation proposal |
|---|---|
| Java, modular product, Linux | Java 25, Spring Boot 4, Spring Modulith, Gradle Kotlin DSL, Docker Compose |
| React or Angular, English PWA | React, TypeScript, Vite, TanStack Router and Query, CSS Modules, accessible primitives and Tiptap |
| Multiple accounts and shared spaces | Personal space per user plus invitation-only shared spaces, role and module access per membership |
| Free self-hosted base, paid extensions, hosted plans | Separate community distribution, optional commercial packages and managed service |
| Manual data first | Installable online-first PWA, then opt-in Telegram and Slack adapters |

Confirm brand, package namespace, licenses, exact tariff boundaries, hosting costs and extension distribution before publishing. Until then use internal module IDs independent of the name. Pin compatible dependency versions at implementation and record them in lockfiles.

## 2. Boundaries and decisions

### ADR 01 · One deployment

One Spring Boot process and PostgreSQL instance. Give each module its own Java package, migrations, tables and public API. Separate Gradle projects where that improves build isolation. Keep domain types internal. Use synchronous facades for commands that must complete in one transaction. Use durable events for secondary effects such as summaries, with a unique event ID and idempotent handlers. Keep files on a mounted volume behind a storage interface. Back up files and database together.

Check ApplicationModules.of(Application.class).verify() in CI. Reject cycles, internal imports and direct queries against another module's tables. Use Testcontainers for PostgreSQL, JUnit for domain tests and Playwright for workflow checks. A small shared kernel holds IDs, clock abstractions and event envelopes. Each module owns its own validation rules. Cross-module activity summaries are projections that can be rebuilt and filtered by the current permissions.

### ADR 02 · Spaces

Identity owns users and sessions. Spaces owns memberships, invitations and roles. Create a private personal space at signup. A family is a shared space template. One person can belong to multiple shared spaces. Start with owner, editor and viewer. Require explicit access to sensitive shared modules such as Finance. A family owner has no application-level access to another person's personal space. A self-host administrator with database access is a separate trust boundary.

Scope each record and file by space, with an author, version and timestamps. Resolve membership on the server for every operation including search, exports and downloads. Scope unique keys and references by space. Clear cached queries on switching or leaving a space. Personal is the default capture destination. Moving private content into a shared space requires explicit confirmation. Block removal of the final owner until ownership is transferred. Revoke active access on membership removal. Do not promise recall of previous exports.

### ADR 03 · Modules and paid access

Separate installed packages, administrator policy, plan entitlements, space permissions and user visibility preferences. Hiding an item only changes navigation. Disabling a module for a space suspends ordinary reads, writes, jobs, search projections and integrations there. Preserve records and provide an authorized export path. Re-enabling restores data and rebuilds projections without replaying external notifications. Block disablement if a required dependency is active and explain why. Optional links degrade gracefully.

Each module declares a stable ID, version, capabilities, dependencies, migrations, navigation contributions, optional day summaries, export handler and cleanup behaviour. Keep the community build operable without billing infrastructure. Start with packages selected at build or startup and runtime switches for installed features. Defer third-party executable plugins. Check authorization at the server even when routes are hidden. Plan expiry should preserve read/export access to previously entered data under the existing space permissions.

### ADR 04 · Time, files and PWA

Use local dates for birthdays and day entries. Store timed events as instants plus the original IANA zone and recurrence rules in wall time. Split durations at local midnight for daily reports. Test Europe/Warsaw clock changes and ambiguous times. Use a single logical session ID across days. Unknown start times count towards totals only.

Installable shell with manifest, icons, explicit update prompt and offline state. Initially cache versioned public assets only. Keep journal, financial responses, attachments and auth endpoints out of shared caches. When offline, show unsaved state, retain the current draft in the open page and allow explicit retry. No offline write queue in release one. Later evaluate per-user offline storage and conflict resolution. Store journal blocks in versioned JSON with migrations, stable attachment references and text export.

## 3. Delivery sequence

Each row is a vertical delivery slice. Deliver a runnable build after each milestone. No calendar deadline is assumed.

| ID | Deliverable | Acceptance example |
|---|---|---|
| 01 | Compose, health check, migrations, CI, module checks | Fresh volumes boot and a second boot preserves data. A forbidden module import fails CI. |
| 02 | Identity, personal spaces, owner invitations, role checks | Two users cannot discover each other's private entries via IDs, search or export. |
| 03 | Registry, capability API, themes and PWA shell | A disabled module rejects direct writes and restores records when re-enabled. Reload keeps theme. |
| 04 | Week and day routes, contexts, task inbox, dates, deadlines, carry-over history | Move a task across New Year. It appears once and retains its previous date in history. |
| 05 | Calendar with colour and text labels, recurrence, birthdays, holidays, timed and all-day events | Move and resize by pointer or keyboard. Editing one occurrence leaves the series intact. Define leap-day policy. |
| 06 | Journal blocks, slash menu, links, location, photos, autosave, revisions and search | Paste a photo and a link, reopen the day, restore a revision and export text with originals. Concurrent edits retain both drafts. |
| 07 | Export, recovery and release rehearsal | Restore database plus media into clean volumes and compare counts, permissions and attachment checksums. |
| 08 | Family Space with shared tasks, calendar and shopping lists | Accept an invite, edit together, revoke access and verify private daily summaries never appear. |
| 09 | Habits, fitness, weight, mood, sleep | Record 35 minutes of cycling once. A linked 30-minute habit resolves once. Missing, skipped and failed days remain distinct. |
| 10 | User-defined trackers | Create an iRating tracker. Version its units and field types without reinterpreting prior entries. Chart numeric values and export history. |
| 11 | Private games library and session reporting | Rate a game, update its status and record 23:30–00:30. Both days receive 30 minutes and the library receives one hour. |
| 12 | Finance B in the increments below | Reconcile accounts and reports with the same fixture in personal and shared spaces. |
| 13 | Goals, collections, reviews, mood calendar, annual recap, memorable timeline and On This Day | Hide gaming and rebuild a recap without game data. Distinguish missing measurements from zero. |
| 14 | Commercial packaging and cloud readiness | Boot community edition disconnected. Rehearse expiry, export, backup restoration and tenant isolation before subscriptions. |
| 15 | Opt-in gaming sharing and messaging integrations | Revoked links fail. Duplicate bot delivery creates exactly one entry. |
| 16 | Finance C after Finance B reconciliation gates | Rebuild historical net worth from postings, prices, valuations and exchange rates. |

### Module details for later design reviews

- Planner supports context colours and names, priorities, subtasks, links, repeat rules and manual carry-over. A scheduled day and a deadline are independent. No automatic task rollovers.
- Journal accepts multiple entries per date. Support paragraphs, headings, lists, checklists, quotes, code, images, galleries, links and location labels. Include keyboard block movement. Do not automatically contact third-party preview services.
- Habits support completion, quantity, duration, minimum and maximum targets, chosen weekdays, weekly frequency, pause and archive. Fitness covers running, cycling, walking and custom activities, distance, duration, calories, weight history and trend. Derive pace or speed only when inputs permit it.
- Trackers support text, numbers, units, dates, durations, flags and choices. Use versioned definitions and validated values. Offer table, timeline and appropriate charts. Keep dedicated financial records out of custom tracker JSON.
- Games support Wishlist, Backlog, Playing, Paused, Completed, Dropped, Endless and Replaying. Store platform, cover, optional score out of ten, review, private notes, status and rating history. Log manual sessions or duration only. Warn on overlaps. Show playtime by title, weekday, hour and category, optional weekly targets and separate simracing. Sharing is private by default. Allow explicit fields for selected viewers, revocable links or public pages. Never publish private notes, costs or exact session times by implication.
- Reviews compare periods with coverage counts and show trends without causal conclusions. Exclude time-sheet features. All optional modules work independently where feasible.

## 4. Finance B · Household accounting

Deliver the complete B scope before investment features. Manual entry comes first. The examples below are product test fixtures.

| Slice | Requirements | Release check |
|---|---|---|
| B1 Accounts | Bank, savings, cash, digital wallets, credit liabilities, opening balances and reconciliation. Cards reference accounts. Archive without losing history. | Two debit cards on a 5,000 PLN account report 5,000 PLN total. |
| B2 Ledger | Atomic double-entry journals, income, expenses, transfers, refunds, corrections, split receipts, categories, payees, tags and media. | Move 1,000 PLN from 5,000 to 2,000. Balances become 4,000 and 3,000. Income and spending stay unchanged. A 5 PLN fee adds exactly 5 PLN spending. |
| B3 FX | Base currency per space, original amounts, currency precision, manual rate, source and timestamp. Explicit FX clearing postings and rounding policy. | Exchange 430 PLN for 100 EUR. A subsequent valuation change leaves the original conversion intact. Missing rates make totals visibly incomplete. |
| B4 Planning | Weekly, monthly and project budgets, savings targets, subscriptions, renewals, trials, bills and scheduled payments. | Planned rent affects forecast once. Matching a posted payment removes the forecast occurrence without a second expense. |
| B5 Debt | Credit limits, loans, repayments, interest, debt balances and optional amortization projections. | A 1,000 PLN payment split into 850 principal and 150 interest reduces the liability by 850 and records 150 spending. |
| B6 Reports | Cash flow, income, spending, net worth, debt, savings rate, average daily spend, trends, forecast, breakdown by merchant, category, account, tag and currency. Custom periods, comparisons, CSV and XLSX. | Drill down from category totals to the contributing postings. Zero income produces an undefined savings rate. A refund reduces category spend. |
| B7 Sharing | Shared household ledger and budgets, finance-specific access, change history, reconciliation and export. | A family viewer can read authorized shared accounts only. Simultaneous edits cannot silently replace each other. |

### Accounting invariants

Use BigDecimal and PostgreSQL NUMERIC with explicit currency scales and rounding. Each posted journal balances per currency, including FX clearing legs. One database transaction commits all postings. Enforce an idempotency key scoped to space and operation. Correct posted records with linked reversals and replacements. Exclude opening equity, internal transfers and principal repayments from income and expense. Track cash movements separately from spending. Calculate savings rate as net income after expenses divided by income for positive income. State valuation date, base currency and any missing rates. Support historical snapshots and reconciliation before enabling Finance C.

## 5. Finance C · Investments and complete net worth

C extends the B ledger. Keep investment prices, FX rates and property valuations as dated observations. Start with manual quotes. External feeds require a separate opt-in decision.

| Slice | Scope | Release check |
|---|---|---|
| C1 Portfolios | Brokerage accounts, exchange and wallet custody, instrument identifiers, stocks, ETFs, crypto, fractional quantities and lots | A transfer between owned wallets moves units and cost basis without a sale. Track network fees separately. |
| C2 Activity | Buys, sells, dividends, distributions, reinvestment, interest, trading fees, withholding, stock splits and corrections | Buying 10 shares at 100 plus a 5 fee creates basis 1,005 under the proposed fee policy. A 2-for-1 split doubles units and preserves total basis. |
| C3 Valuation | Historical quotes, market value, allocation, realized and unrealized gains, cash flows, time-weighted and money-weighted returns | Show missing or stale prices. A deposit increases capital without appearing as trading performance. Flag undefined returns. |
| C4 Property | Real estate, ownership percentage, purchase costs, dated appraisals, linked mortgages, rental income and maintenance | A fully owned 800,000 PLN home with 300,000 PLN debt adds 500,000 PLN net equity. The mortgage appears once. |
| C5 Consolidation | Assets and liabilities across cash, investments, crypto and property. Historical net worth, allocation and liquidity views, currency effects and exports | Reconcile current and historical totals to ledger and valuation records. Separate ownership shares from liability shares and eliminate duplicate linked accounts. |

Decide lot matching, return methodology and fee treatment in an ADR before C2. Treat performance reports as personal records. Tax filing and trading execution are outside this roadmap.

## 6. Commercial and integration roadmap

Proposed community baseline includes identity, spaces, planner, calendar, journal, habits, backups, export and module management. Decide packaging for Fitness, Games, Trackers and Finance separately. Candidate commercial add-ons include advanced financial reporting, portfolio analytics, external connectors and custom report templates. Managed cloud adds operation, storage, updates and restore support. No prices or licensing terms are settled. Document the community license and commercial boundaries before accepting contributions.

Introduce a shared messaging port with separate Telegram and Slack adapters. Begin with personal inbox capture, then optional reminders, then explicit commands for habits or draft expenses. Bind a verified external identity to one user and selected space. Default to private destinations, show the target before shared writes and require confirmation for financial posting. Validate incoming requests, deduplicate provider events, retry safely and support revocation. Keep private journal content and balances out of group notifications by default. Treat cloud billing and each connector as optional dependencies.

## 7. Engineering workflow

Architect writes a narrow issue with module ownership, public contracts, migration and rollback notes, UI states, test fixtures and exclusions. Nitpicker reviews the plan for High or Critical risks. Forge implements one slice and supplies test evidence. Nitpicker checks the diff against the plan, records High or Critical findings with reproducible steps and returns fixes to Forge. Merge after automated gates and final review.

Each slice must cover keyboard, touch, both themes, reduced motion, narrow widths, empty and long data, failure and retry, cross-space denial, disabled features and migration compatibility where applicable. Keep architecture decisions in the repository. Start with issues 01–03 and a single end-to-end week-to-day path before expanding the module catalogue.

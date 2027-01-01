# Backlog

Small tasks from `product-plan.md` revision 0.1, grouped by module. Each module is one Jira epic and each row is one Jira task. `backlog.csv` holds the same tasks for import.

- **Milestone** is the delivery row in section 3 of the plan.
- **After** lists the tasks to finish first.
- Codes such as PLN.07 are our own references. Jira gives each task its own key.

## Done for every task

A task with a screen also works:

- with a keyboard and by touch, in both themes and with reduced motion
- at 320 px width, with empty data and with very long names
- after a failed save, with the draft kept and a retry offered
- when the module is off, or when the person has no access to the space

A task that changes stored data has a migration, and data from the previous version still opens.

## Left out on purpose

The plan postpones or excludes these, so they have no tasks: saving changes offline, plugins from other developers, custom report templates and other possible paid add-ons, tax filing and trading.

## DEC · Decisions

Choices the plan leaves open. Each one blocks the tasks that name it.

### Milestone 02

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| DEC.01 | Choose how people sign in | Pick password, passkey or both. Decide how someone gets back in when the server cannot send email. | An ADR names the sign-in method, the recovery method and how long a session lasts. | — |
| DEC.02 | Choose who can create an account | Pick open signup or invitation only. Decide who becomes the first administrator and whether an invitation is a link, an email or both. | An ADR describes the first account, later accounts and how an invitation reaches a person. | — |

### Milestone 05

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| DEC.03 | Set the leap-day rule | Decide where a 29 February birthday or yearly event appears in a common year. | The rule is written down with examples for 2027 and 2028. | — |
| DEC.04 | Choose where holidays come from | Pick a list shipped with the app or manual entry. Name the countries for the first release. | The source, its license and the way it is updated are recorded. | — |

### Milestone 14

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| DEC.05 | Choose the product name | Pick Daybinding, Dayquire, Marginwell or a new name. Check the domain and existing trademarks. | The name is confirmed. Internal module IDs stay as they are. | — |
| DEC.06 | Choose the package namespace | Set the final Java package and the published image names. | The namespace is recorded and the rename is planned. | DEC.05 |
| DEC.07 | Choose the licenses | Pick the community license and the terms for paid packages. | Both are recorded before the first outside contribution. | — |
| DEC.08 | Choose which modules are paid | Decide separately for Fitness, Games, Trackers and Finance. Set the exact limits of each plan. | A table lists every module and the plan it belongs to. | DEC.07 |
| DEC.09 | Work out the hosting cost | Estimate compute, storage, backup and support for the managed cloud. | The cost per space is known well enough to set a price. | — |
| DEC.10 | Choose how paid packages are delivered | Decide how a self-hosted owner gets, installs and updates a paid package. | The delivery steps are written down. | DEC.07, DEC.08 |

### Milestone 16

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| DEC.11 | Set the investment accounting rules | Write an ADR for lot matching, return methods and fee treatment. | The ADR has a worked example for each rule. C2 does not start without it. | — |
| DEC.12 | Decide on external price feeds | Choose whether prices and rates may come from an outside service, and how a person opts in. | The decision is recorded. Manual quotes work either way. | — |

## FND · Foundation

One Spring Boot process, one PostgreSQL database and a build that catches broken module boundaries. Plan: ADR 01.

### Milestone 01

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| FND.01 | Create the repository and the Gradle build | Java 25, Spring Boot 4 and the Gradle Kotlin DSL. Pin versions in lockfiles. | A fresh clone builds with one command. | — |
| FND.02 | Set up Spring Modulith | Add the application class and one Java package per module. | `ApplicationModules.verify()` passes in a test. | FND.01 |
| FND.03 | Create the frontend project | React, TypeScript, Vite, TanStack Router, TanStack Query and CSS Modules. | The build produces static files and the type check passes. | FND.01 |
| FND.04 | Serve the frontend from Spring Boot | Ship the page and the API from one process. | Reloading a nested address opens the same page. | FND.02, FND.03 |
| FND.05 | Set up database migrations per module | Each module keeps its migrations and tables in its own folder. | An empty database gets every table. A second start changes nothing. | FND.02 |
| FND.06 | Write the Docker Compose file | The app, PostgreSQL, and volumes for the database and the files. | Fresh volumes boot. A second boot keeps the data. | FND.04, FND.05 |
| FND.07 | Add the health check | Check the app, the database and the file volume. Use it in Compose. | Stopping PostgreSQL makes the check fail. | FND.06 |
| FND.08 | Add the shared kernel | IDs, a replaceable clock and the event envelope, nothing else. | A test can set the current date and time. | FND.02 |
| FND.09 | Split a duration at local midnight | One function that takes a start, an end and a time zone. | 23:30–00:30 gives 30 minutes to each day. Nights when the clocks change give the right total. | FND.08 |
| FND.10 | Add durable events | Store each event with a unique ID. Retry after a restart. | Stopping the app before a handler runs loses nothing. Delivering an event twice changes nothing. | FND.05, FND.08 |
| FND.11 | Define one error format for the API | Cover field errors, no access, conflict and server failure. | The frontend can place an error next to its field without reading the message text. | FND.04 |
| FND.12 | Set up CI | Build and test the backend and the frontend on every push. | A failing test blocks the merge. | FND.02, FND.03 |
| FND.13 | Check module boundaries in CI | Reject cycles and imports of another module's internals. | A forbidden import fails CI. | FND.12 |
| FND.14 | Check table ownership in CI | Reject queries against another module's tables. | A test query on a foreign table fails CI. | FND.05, FND.12 |
| FND.15 | Run database tests on real PostgreSQL | Set up Testcontainers. | The same tests pass locally and in CI. | FND.05, FND.12 |
| FND.16 | Set up Playwright | Prepare runs for desktop, phone width, touch, dark theme and reduced motion. | One simple test opens the page in every run. | FND.04, FND.12 |
| FND.17 | Add sample data for January 2027 | One command fills a development database. | The command refuses to run in production. | FND.05 |
| FND.18 | Move the ADRs into the repository | One file for each of ADR 01 to 04. | New decisions have a template and a place. | FND.01 |

## IDN · Identity

Accounts and sessions. Plan: ADR 02.

### Milestone 02

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| IDN.01 | Create an account | Store the user and the sign-in details chosen in DEC.01. | A name already in use is rejected. Secrets never reach the logs. | DEC.01, DEC.02, FND.05 |
| IDN.02 | Sign in and sign out | Start and end a session on the server. | After signing out, the old session no longer works. | IDN.01 |
| IDN.03 | Build the sign-in and signup screens | Use the shared fields and buttons. | A password manager fills the form. Errors appear next to the field. | IDN.02, UI.04, UI.05 |
| IDN.04 | End expired sessions politely | Send the person to sign in and then back to the same page. | A draft on the page survives signing in again. | IDN.02, IDN.03 |
| IDN.05 | List and end other sessions | Show active sessions and let the person end any of them. | An ended session fails on its next request. | IDN.02, UI.04 |
| IDN.06 | Protect sign-in | Secure cookies, protection against forged requests and a limit on repeated attempts. | A forged request is refused. Repeated wrong attempts are slowed down. | IDN.02 |
| IDN.07 | Recover access | Build the recovery method from DEC.01. | A person who cannot sign in gets back without anyone editing the database. | IDN.02, DEC.01 |
| IDN.08 | Edit the profile | Display name, time zone and the first day of the week. | The values are saved and the API returns them. | IDN.01, UI.05 |
| IDN.09 | Add the administrator role | An administrator manages accounts and installed modules. | The app refuses to show an administrator someone else's personal space. | IDN.01, SPC.02 |

## SPC · Spaces

Personal and shared spaces, members and roles. Plan: ADR 02.

### Milestone 02

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| SPC.01 | Store spaces and memberships | A space has members. Each member has one role. | One person can belong to several spaces. | IDN.01 |
| SPC.02 | Create a personal space at signup | Make it private and the default place for new items. | Every new account has exactly one personal space. | SPC.01 |
| SPC.03 | Create a shared space | The person who creates it becomes its owner. | Only members can see that the space exists. | SPC.01 |
| SPC.04 | Check the role on every request | Owner, editor and viewer, always resolved on the server. | Tests cover each role for reading, writing and managing. | SPC.01 |
| SPC.05 | Scope every record to a space | Space, author, version and timestamps. Unique keys and references include the space. | A reference to a record in another space is rejected. | SPC.01 |
| SPC.06 | Detect conflicting edits | Compare the version on every write. | The second of two simultaneous edits gets a conflict and overwrites nothing. | SPC.05, FND.11 |
| SPC.07 | Create and cancel an invitation | An owner picks the role. Each invitation expires. | A cancelled or expired invitation does not work. | SPC.03, DEC.02 |
| SPC.08 | Accept an invitation | Show the space name and the role before joining. | An invitation works once. | SPC.07, IDN.03 |
| SPC.09 | Change a member's role | Only an owner can do it. | The new role applies to the next request. | SPC.04 |
| SPC.10 | Remove a member or leave a space | End the person's access at once. | An open page loses access on its next request. | SPC.04 |
| SPC.11 | Protect the last owner | Block leaving or removal until someone else owns the space. | The message explains how to transfer ownership. | SPC.10 |
| SPC.12 | Transfer ownership | Make another member an owner. | The previous owner can then leave. | SPC.09 |
| SPC.13 | Build the members screen | Members, roles, invitations and the actions above. | A viewer sees the list without the actions. | SPC.08, SPC.09, SPC.10, UI.06 |
| SPC.14 | Switch between spaces | Keep the active space visible. Clear cached data on switching or leaving. | Nothing from the previous space stays in the cache. | SPC.03, UI.08 |
| SPC.15 | Test that spaces stay separate | Try every endpoint with IDs from another person's space. | Two users cannot find each other's entries by ID. A new endpoint without such a test fails CI. | SPC.04, SPC.05 |

## UI · Design system

The design book as working React components. The first group comes before milestone 03 because the sign-in screens need it.

### Milestone 02

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| UI.01 | Use tokens.css in the app | Make it the only source of colours, sizes and timings. | A check fails when a component sets its own colour. | FND.03 |
| UI.02 | Ship the Gelasio font | Add the font files and their license. | A phone without Georgia shows Gelasio. | UI.01 |
| UI.03 | Add the icons | The Lucide icons from the design book at 20 px. | Only Close and Search appear without a visible label. | UI.01 |
| UI.04 | Build the buttons | Primary, outline, text, icon and disabled. | Every button is at least 44 px high and shrinks to 97% when pressed. | UI.01, UI.03 |
| UI.05 | Build the form fields | Text, long text, list, date and time with a label and an error. | A screen reader announces the error with its field. | UI.01 |
| UI.06 | Build the dialog | Title, text and two actions. | Escape closes it and focus returns to the button that opened it. | UI.04 |
| UI.07 | Build the save status | Saved, Saving, Needs attention and Not saved with a retry. | Each state has an icon and text. Changing state does not move the page. | UI.03, UI.04 |
| UI.08 | Build the page frame | Header, active space and a place for navigation. | The layout follows the limits at 720 and 1080 px. | UI.01 |

### Milestone 03

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| UI.09 | Add light and dark themes | Light is the default. Remember the choice. | A reload keeps the theme without a flash of the other one. | UI.01, UI.08 |
| UI.10 | Build the checkbox and the switch | A checkbox for tasks, a switch for settings that apply at once. | Both work with Space and announce their state. | UI.01 |
| UI.11 | Build the context label | A colour square and a name in the six shared colours. | A long name wraps and the square keeps its size. | UI.01 |
| UI.12 | Add the motion rules | Enter, leave, press and slide from the design book. | With reduced motion nothing moves and the fades stay. | UI.04, UI.06 |
| UI.13 | Build the empty, loading, read-only and error states | One shared set for all modules. | A module can show each state without its own styles. | UI.03, UI.04 |

## REG · Module registry

Modules that can be installed, switched on and hidden. Plan: ADR 03.

### Milestone 03

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| REG.01 | Describe a module | ID, version, capabilities, dependencies, migrations, navigation, day summary, export and cleanup. | A sample module declares all of them. | FND.02 |
| REG.02 | Read installed modules at startup | Check IDs, versions and dependencies. | A missing dependency stops the start with a clear message. | REG.01 |
| REG.03 | Switch a module for the whole server | An administrator turns an installed module on or off. | The change applies without a rebuild. | REG.02, IDN.09 |
| REG.04 | Switch a module for a space | An owner turns a module on or off in one space. | Other spaces are not affected. | REG.03, SPC.04 |
| REG.05 | Refuse requests to a disabled module | Block ordinary reads and writes on the server. | A direct write is rejected. Switching the module on brings the records back. | REG.04 |
| REG.06 | Pause background work of a disabled module | Stop its jobs, search updates and integrations in that space. | No job of a disabled module runs. | REG.05, FND.10 |
| REG.07 | Protect required modules | Block switching off a module that another active module needs. | The message names the module that needs it. | REG.04 |
| REG.08 | Rebuild summaries after switching on | Recreate derived data from the records. | The data matches the records and no old notification is sent again. | REG.06 |
| REG.09 | Tell the frontend what is available | One endpoint with modules, permissions and plan limits for the active space. | The frontend never guesses what is allowed. | REG.05 |
| REG.10 | Add the plan limits interface | The community build allows everything and has no billing code. | The app runs with no billing service. | REG.09 |
| REG.11 | Build navigation from modules | Each module adds its own items. | A disabled module disappears from navigation. | REG.09, UI.08 |
| REG.12 | Hide a module for one person | A personal preference that only changes navigation. | A direct link to the hidden module still works. | REG.11 |
| REG.13 | Set module access for each member | Sensitive modules such as Finance need explicit access. | A member without access cannot open the module or its data. | REG.05, SPC.13 |
| REG.14 | Handle links to a missing module | Show that the linked record is unavailable. | The page with the link still opens and saves. | REG.05 |
| REG.15 | Collect day summaries from modules | Each module can give a short line for a day, filtered by current permissions. | Removing access removes the line. | REG.09 |
| REG.16 | Build the module settings screen | Switches, dependencies and the reason a switch is blocked. | The owner sees that switching off keeps the records. | REG.04, REG.07, UI.10 |

## PWA · Installable app

Installing, updating and working without a connection. Plan: ADR 04.

### Milestone 03

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| PWA.01 | Add the manifest and app icons | Name, colours and icons for every platform. | The app installs on Android, iOS and a desktop. | UI.08 |
| PWA.02 | Cache the public files only | Cache versioned scripts, styles and fonts. | The cache holds no journal text, money, attachments or sign-in responses. | FND.04 |
| PWA.03 | Ask before updating | Show that a new version is ready. | The page never reloads on its own while someone is writing. | PWA.02 |
| PWA.04 | Show the offline state | Say that there is no connection and what is not saved. | The state clears when the connection returns. | PWA.02, UI.07 |
| PWA.05 | Keep the open draft offline | Hold the draft in the open page and offer a retry. | The draft is saved after a retry. Nothing is queued in the background. | PWA.04 |

## PLN · Planner

The week, the day and tasks. Plan: sections 1 and 3.

### Milestone 04

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| PLN.01 | Hold the planner design review | Agree the content order and commands for the week, the day and the inbox. | The agreed screens are in the repository, including empty, offline, loading, read-only and error states. | UI.13 |
| PLN.02 | Return any week by date | Use the person's time zone and first day of the week. | The week from 28 December 2026 to 3 January 2027 is correct. So is the week with 29 February 2028. | IDN.08, REG.15 |
| PLN.03 | Build the week screen | Seven days with a short summary each. | An empty day looks intentional. | PLN.01, PLN.02 |
| PLN.04 | Build the day screen | The full plan for one date. | Each module has its place on the page. | PLN.01, PLN.02 |
| PLN.05 | Open a day and go back | Keep the date in the address. | Back restores the week, the scroll position and the keyboard focus. | PLN.03, PLN.04 |
| PLN.06 | Move between weeks | Previous, next, today and a chosen date. | Any year can be opened. | PLN.03 |
| PLN.07 | Test the path from week to day | Playwright, with keyboard and touch. | The test runs in CI in both themes. | PLN.05, FND.16 |
| PLN.08 | Manage contexts | Create, rename, recolour and remove a context. | Removing a context keeps its tasks. | SPC.05, UI.11 |
| PLN.09 | Create, edit and delete a task | Name, note and context. | A failed save keeps what was typed. | PLN.04, PLN.08, UI.07 |
| PLN.10 | Build the task inbox | Tasks with no day yet. | A new task goes to the personal inbox by default. | PLN.09 |
| PLN.11 | Complete and reopen a task | A tick and a line through the name. | Reopening restores the task as it was. | PLN.09, UI.10 |
| PLN.12 | Schedule a task for a day | Set, change or clear the day. | The task appears on that day and leaves the inbox. | PLN.10 |
| PLN.13 | Set a deadline | Keep it separate from the scheduled day. | Changing one leaves the other alone. | PLN.12 |
| PLN.14 | Carry a task over | The person moves it. Nothing moves by itself. | A task moved across New Year appears once. | PLN.12 |
| PLN.15 | Show where a task has been | Keep the previous dates in its history. | The task moved across New Year still shows its old date. | PLN.14 |
| PLN.16 | Set a priority | Show it with text as well as style. | Tasks can be ordered by priority. | PLN.09 |
| PLN.17 | Add subtasks | Create, tick and remove them. | The task shows how many are done. | PLN.11 |
| PLN.18 | Add links to a task | An address with an optional title. | The app contacts no outside service for a preview. | PLN.09 |
| PLN.19 | Repeat a task | Daily, weekly, monthly and yearly rules. | Completing one occurrence leaves the others open. | PLN.12 |
| PLN.20 | Show tasks in the week summary | Count or name the tasks of a day. | The line follows the current permissions. | PLN.12, REG.15 |

## CAL · Calendar

Events, repeats, birthdays and holidays. Plan: ADR 04.

### Milestone 05

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| CAL.01 | Hold the calendar design review | Agree the views, the density and the commands. | The agreed screens are in the repository with all states. | PLN.05 |
| CAL.02 | Store events | Keep the instant and the original time zone for timed events, local dates for all-day ones. | An event made in Warsaw keeps its Warsaw time when the person's zone changes. | FND.08, SPC.05 |
| CAL.03 | Manage calendars | Name and one of the six shared colours. | Every event shows the calendar name beside the colour. | CAL.02, UI.11 |
| CAL.04 | Create, edit and delete an event | Name, calendar, start, end and note. | An end before the start shows an error next to the field. | CAL.02, CAL.03 |
| CAL.05 | Add all-day and multi-day events | Use local dates without a time. | The event covers the same dates in every time zone. | CAL.04 |
| CAL.06 | Build the calendar view | The view agreed in the review. | Overlapping events stay readable on a phone. | CAL.01, CAL.04 |
| CAL.07 | Show events in the day and the week | Use the same records as the calendar. | An edit in one place shows in the others. | CAL.04, REG.15 |
| CAL.08 | Move an event with a pointer | Drag to another time or day. | Escape cancels the move. A failed save puts the event back. | CAL.06 |
| CAL.09 | Resize an event with a pointer | Drag either edge. | The event cannot end before it starts. | CAL.06 |
| CAL.10 | Move and resize with a keyboard | Offer the same changes without dragging. | A screen reader announces the new time. | CAL.08, CAL.09 |
| CAL.11 | Repeat an event | Keep the local time in the original zone. | A weekly 09:30 event in Warsaw stays at 09:30 after 28 March 2027. | CAL.04 |
| CAL.12 | Edit one occurrence | Change its time, name or note. | The rest of the series stays as it was. | CAL.11 |
| CAL.13 | Edit or delete a whole series | Ask whether the change is for one occurrence or all of them. | Occurrences edited earlier are handled as the dialog says. | CAL.12 |
| CAL.14 | Test the clock changes | Use Warsaw on 28 March and 31 October 2027. | 02:30 follows a written rule on both days, when it does not exist and when it happens twice. | CAL.11 |
| CAL.15 | Add birthdays | A local date with an optional birth year. | The leap-day rule from DEC.03 passes its tests for 2027 and 2028. | CAL.05, DEC.03 |
| CAL.16 | Add holidays | Use the source from DEC.04. | A person can choose a country or turn holidays off. | CAL.05, DEC.04 |

## FIL · Files

Photos, covers and receipts in one place. Plan: ADR 01.

### Milestone 06

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| FIL.01 | Add the storage interface | Write and read files on a mounted volume. | A module never touches the disk directly. | FND.06 |
| FIL.02 | Upload a file | Limit the size and check the real type. | A refused file gets a clear message. A broken upload leaves nothing behind. | FIL.01, SPC.05 |
| FIL.03 | Download a file | Check membership on every request. | Another user's link does not open. The response stays out of shared caches. | FIL.02, SPC.04 |
| FIL.04 | Store a checksum | Save the size and checksum with each file. | A changed file is detected. | FIL.02 |
| FIL.05 | Make smaller images | Create sizes for the page and keep the original. | The original file does not change. | FIL.02 |
| FIL.06 | Remove unused files | Delete files that no record or revision uses. | A photo in an old revision is never removed. | FIL.02, JRN.16 |

## JRN · Journal

Entries with photos, history and safe saving. Plan: section 3 and ADR 04.

### Milestone 06

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| JRN.01 | Hold the journal design review | Agree the writing page, the slash menu and the history view. | The agreed screens are in the repository with all states. | PLN.05 |
| JRN.02 | Store entries as versioned JSON | Allow several entries per date. Include a format version. | An entry in an old format opens after the format changes. | SPC.05 |
| JRN.03 | Create and delete an entry | Start from the day screen. | The dialog names the entry before it is deleted. | JRN.01, JRN.02 |
| JRN.04 | Set up the editor | Tiptap with paragraphs and headings in the journal type style. | A saved entry reopens exactly as written. | JRN.03 |
| JRN.05 | Add lists and checklists | Bulleted, numbered and with ticks. | Ticks are saved. | JRN.04 |
| JRN.06 | Add quotes and code | Two block types. | Code keeps its spaces and line breaks. | JRN.04 |
| JRN.07 | Add the slash menu | Insert any block from the keyboard. | The menu filters while typing and Escape closes it. | JRN.05, JRN.06 |
| JRN.08 | Move blocks with a keyboard | Move the current block up or down. | Focus stays in the moved block. | JRN.04 |
| JRN.09 | Add links | Paste or type an address. | The app contacts no preview service. | JRN.04 |
| JRN.10 | Add a location label | Plain text that the person types. | No map service is contacted. | JRN.04 |
| JRN.11 | Add photos | Paste, drop or choose a file. | A pasted photo is still there when the day is reopened. | JRN.04, FIL.03, FIL.05 |
| JRN.12 | Add galleries | Several photos in one block. | The order can be changed with a keyboard. | JRN.11 |
| JRN.13 | Save automatically | Save after a pause in typing and show the status. | The status never says Saved before the server confirms. | JRN.04, UI.07 |
| JRN.14 | Keep the draft after a failure | Hold the text in the page and offer a retry. | Text typed offline is saved after a retry. | JRN.13, PWA.05 |
| JRN.15 | Keep both drafts after a conflict | Show both versions when two pages edit one entry. | Neither text is lost. | JRN.13, SPC.06 |
| JRN.16 | Store and show revisions | List earlier versions with their dates. | An old version opens without changing the current one. | JRN.13 |
| JRN.17 | Restore a revision | Save the old version as the newest one. | The version it replaced stays in the history. | JRN.16 |
| JRN.18 | Export an entry | Text with the original photos. | The exported photos match the originals. | JRN.11 |
| JRN.19 | Show the journal in the day and the week | The full entry in the day, a short line in the week. | The line appears only to people who can open the entry. | JRN.03, REG.15 |
| JRN.20 | Test the journal from start to finish | Paste a photo and a link, reopen, restore a revision and export. | The test runs in CI. | JRN.09, JRN.17, JRN.18 |

## SRC · Search

One search across the modules, limited to what a person may see.

### Milestone 06

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| SRC.01 | Build the search index | Tasks, events and journal entries in PostgreSQL. | An edit is found under its new text. | CAL.04, FND.10, JRN.02, PLN.09 |
| SRC.02 | Limit results to what a person can see | Check current membership and module access. | Two users cannot find each other's private entries. | SRC.01, REG.13, SPC.04 |
| SRC.03 | Build the search screen | A query, results and a link to the day. | Back returns to the same results. | SRC.02 |
| SRC.04 | Follow module switches | Remove a disabled module from results. Rebuild when it returns. | Results match the records after switching on. | SRC.01, REG.08 |

## EXP · Export and recovery

Getting the data out and bringing it back. Plan: milestone 07.

### Milestone 07

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| EXP.01 | Build the export archive | Ask each module for its data and pack it into one file. | The archive lists its contents and its version. | FND.10, REG.01 |
| EXP.02 | Export tasks and contexts | Include history, repeats and links. | The counts match the database. | EXP.01, PLN.19 |
| EXP.03 | Export calendars and events | Include repeats, changed occurrences and time zones. | The counts match the database. | EXP.01, CAL.13 |
| EXP.04 | Export the journal | Include revisions and original photos. | The checksums match. | EXP.01, FIL.04, JRN.18 |
| EXP.05 | Limit exports to what a person can see | Check membership when the export starts and when it is downloaded. | A removed member cannot download an export made earlier. | EXP.01, SPC.10 |
| EXP.06 | Export from a disabled module | Keep the export available to authorised members. | The records export without switching the module on. | EXP.01, REG.05 |
| EXP.07 | Build the export screen | Start, progress, download and failure. | The person can leave the page and come back. | EXP.05 |
| EXP.08 | Back up the database and files together | One command for both. | The backup holds no record without its file. | FIL.04 |
| EXP.09 | Restore into clean volumes | One command and a clear result. | The app starts on the restored data. | EXP.08 |
| EXP.10 | Check a restored copy | Compare counts, permissions and checksums. | The check names anything that differs. | EXP.09 |
| EXP.11 | Rehearse an update | Update a copy that holds data from the previous version. | The data opens. The way back is written down and tested. | EXP.10 |
| EXP.12 | Write the self-hosting guide | Install, update, back up and restore. | Someone new can follow it on a clean Linux server. | EXP.11 |

## FAM · Family Space

A shared space for a household. Plan: milestone 08.

### Milestone 08

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| FAM.01 | Hold the Family Space design review | Agree what the family sees and where private things stop. | The agreed screens are in the repository with all states. | PLN.05, SPC.14 |
| FAM.02 | Add the family template | Create a shared space with tasks, a calendar and shopping lists. | A new family space is ready to use. | FAM.01, SPC.03 |
| FAM.03 | Share tasks | Use planner tasks in the shared space. | A viewer can read them and cannot change them. | FAM.02, PLN.12 |
| FAM.04 | Share a calendar | Use calendar events in the shared space. | A viewer can read them and cannot change them. | FAM.02, CAL.07 |
| FAM.05 | Create shopping lists | Create, rename and delete a list. | The dialog names the list before it is deleted. | FAM.02 |
| FAM.06 | Add and tick shopping items | Name and optional amount. | Ticked items can be cleared together. | FAM.05 |
| FAM.07 | Show other people's changes | Refresh shared pages while they are open. | A new item appears without a reload. Typing is not interrupted. | FAM.03, FAM.06 |
| FAM.08 | Name the space when writing to it | Show the destination beside the save action. | It is clear before saving who will see the item. | FAM.03 |
| FAM.09 | Move a private item to the family | Ask for confirmation and name the space. | Cancel changes nothing. | FAM.08 |
| FAM.10 | Test that private days stay private | Look for personal summaries in every family view. | None appear, including in search and export. | FAM.04, EXP.05, SRC.02 |
| FAM.11 | Test family life from start to finish | Accept an invitation, edit together and remove a member. | The removed person loses access at once. The test runs in CI. | FAM.07, SPC.10 |

## HAB · Habits

Habits without streak pressure. Plan: milestone 09.

### Milestone 09

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| HAB.01 | Hold the habits design review | Agree the daily list, the history and the wording for missed days. | The agreed screens are in the repository. No streaks or rewards. | PLN.05 |
| HAB.02 | Create a habit | Completion, quantity or duration. | Each type accepts only its own values. | HAB.01, SPC.05 |
| HAB.03 | Set a target | A minimum, a maximum or both. | "At most two coffees" and "at least 30 minutes" both resolve correctly. | HAB.02 |
| HAB.04 | Choose the weekdays | Pick the days a habit applies to. | Other days are not counted as missed. | HAB.02 |
| HAB.05 | Set a weekly frequency | For example, three times a week on any day. | The week resolves once. | HAB.02 |
| HAB.06 | Log a habit from the day | One action for completion, a value for the rest. | A wrong entry can be changed or removed. | HAB.02, PLN.04 |
| HAB.07 | Tell missing, skipped and failed apart | Three states with their own text. | A day without an entry never turns into a failure. | HAB.06 |
| HAB.08 | Pause and archive a habit | Pause for a time or put it away. | Paused days are not counted. History stays. | HAB.04, HAB.05 |
| HAB.09 | Link a habit to an activity | Resolve the habit from a fitness record. | 35 minutes of cycling, recorded once, resolves a 30-minute habit once. | HAB.03, FIT.09 |
| HAB.10 | Show the habit history | A period with its states and values. | Missing days look different from zero. | HAB.07 |
| HAB.11 | Show habits in the week summary | A short line for the day. | The line can be read without colour. | HAB.06, REG.15 |
| HAB.12 | Export habits | Definitions, targets and entries. | The counts match the database. | HAB.08, EXP.01 |

## FIT · Fitness and wellbeing

Activities, weight, mood and sleep. Plan: milestone 09.

### Milestone 09

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| FIT.01 | Hold the fitness design review | Agree the entry forms and the history. | The agreed screens are in the repository with all states. | PLN.05 |
| FIT.02 | Record an activity | Running, cycling or walking with date, duration, distance and calories. | Only the activity and the date are required. | FIT.01, SPC.05 |
| FIT.03 | Add custom activities | A name and the fields it uses. | A custom activity works like a built-in one. | FIT.02 |
| FIT.04 | Work out pace and speed | Use distance and duration. | Nothing is shown when either one is missing. | FIT.02 |
| FIT.05 | Show the activity history | A list with totals for a period. | Totals say how many activities have no distance. | FIT.02 |
| FIT.06 | Record weight | A date, a value and a unit. | Changing the unit does not change old entries. | FIT.01 |
| FIT.07 | Show the weight trend | A chart with a table. | Gaps stay gaps. | FIT.06 |
| FIT.08 | Record mood | One or more entries per day. | Each choice has a written label. | FIT.01 |
| FIT.09 | Announce a new activity to other modules | Send an event when an activity is added, changed or removed. | Fitness works with Habits switched off. | FIT.02, FND.10 |
| FIT.10 | Record sleep | Start and end, or the duration only. | A night across midnight is stored once. Its parts fall on the right days. | FIT.01, FND.09 |
| FIT.11 | Show fitness in the week summary | A short line for activity, mood and sleep. | The line appears only to its owner. | FIT.02, FIT.08, FIT.10, REG.15 |
| FIT.12 | Export fitness data | Activities, weight, mood and sleep. | The counts match the database. | FIT.03, FIT.06, FIT.08, FIT.10, EXP.01 |

## TRK · Trackers

Trackers that people define themselves. Plan: milestone 10.

### Milestone 10

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| TRK.01 | Hold the trackers design review | Agree how a person builds a tracker and adds an entry. | The agreed screens are in the repository with all states. | PLN.05 |
| TRK.02 | Store tracker definitions | Text, number, unit, date, duration, flag and choice fields. | There is no money field. Money belongs to Finance. | TRK.01, SPC.05 |
| TRK.03 | Build the tracker editor | Add, name, order and remove fields. | The form can be tried before it is saved. | TRK.02 |
| TRK.04 | Version the definitions | A change makes a new version. | Changing a unit or a type leaves earlier entries as they were. | TRK.02 |
| TRK.05 | Add an entry | Build the form from the definition. Check the values on the server. | A wrong value shows an error next to its field. | TRK.03, TRK.04 |
| TRK.06 | Show entries in a table | Sort by any field. | A wide table scrolls inside its own area. | TRK.05 |
| TRK.07 | Show entries on a timeline | Group by date. | Entries from different versions show their own units. | TRK.05 |
| TRK.08 | Chart the numbers | Offer charts only for number and duration fields. | The chart marks where a unit changed. | TRK.05 |
| TRK.09 | Show trackers in the week summary | A short line for chosen trackers. | A tracker is not shown until the person chooses it. | TRK.05, REG.15 |
| TRK.10 | Export a tracker | Every version and entry. | The history can be read without the app. | TRK.04, TRK.05, EXP.01 |
| TRK.11 | Test an iRating tracker | Create it, add values, change the unit, chart and export. | The test runs in CI. | TRK.08, TRK.10 |

## GAM · Games

A private games library with play sessions. Plan: milestones 11 and 15.

### Milestone 11

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| GAM.01 | Hold the games design review | Agree the library, the game page and the reports. | The agreed screens are in the repository with all states. | PLN.05 |
| GAM.02 | Add a game | Title, platform and cover. | A game without a cover looks complete. | GAM.01, FIL.03, SPC.05 |
| GAM.03 | Set the status | Wishlist, Backlog, Playing, Paused, Completed, Dropped, Endless and Replaying. | Each change is kept with its date. | GAM.02 |
| GAM.04 | Rate a game | An optional score out of ten. | A new score keeps the old one in the history. | GAM.02 |
| GAM.05 | Write a review and private notes | Two separate fields. | The notes are marked as private. | GAM.02 |
| GAM.06 | Build the library | Filter by status and platform. | The filters survive opening a game and going back. | GAM.03 |
| GAM.07 | Record a session with times | A start and an end. | 23:30–00:30 gives 30 minutes to each day and one hour to the library. | GAM.02, FND.09 |
| GAM.08 | Record a duration only | A date and the time played. | It counts in the totals and not in the reports by hour. | GAM.02 |
| GAM.09 | Warn about overlapping sessions | Show the other session. | The person can still save. | GAM.07 |
| GAM.10 | Report playtime by game and category | Totals for a chosen period. | The sum matches the sessions. | GAM.07, GAM.08 |
| GAM.11 | Report playtime by weekday and hour | Use sessions with known times. | The report says how much time has no known hour. | GAM.07, GAM.08 |
| GAM.12 | Show simracing separately | Its own category in the reports. | Simracing and other games add up to the total. | GAM.10 |
| GAM.13 | Set a weekly target | Optional and off by default. | The week shows time against the target without judgement. | GAM.10 |
| GAM.14 | Show games in the week summary | A short line with the time played. | A session across midnight shows on both days. | GAM.07, REG.15 |
| GAM.15 | Export the library | Games, histories and sessions. | The counts match the database. | GAM.04, GAM.08, EXP.01 |

### Milestone 15

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| GAM.16 | Choose what to share | Pick the fields and preview the result. Everything starts private. | Notes, costs and exact times are shared only when picked by name. | GAM.06 |
| GAM.17 | Share with chosen people | Pick viewers who have an account. | Removing a viewer ends their access at once. | GAM.16 |
| GAM.18 | Share by link | Create and revoke a link. | A revoked link fails. | GAM.16 |
| GAM.19 | Publish a public page | Turn a public page on or off. | The page holds only the chosen fields, including in its source. | GAM.16 |

## FIN · Finance B

Household accounting with double entry. Plan: section 4. Finish each slice before the next one.

### Milestone 12 · B1 Accounts

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| FIN.01 | Hold the finance design review | Agree accounts, entry forms and reports. | The agreed screens are in the repository with all states. | REG.13 |
| FIN.02 | Define money and rounding | BigDecimal and NUMERIC with a scale for each currency. | The rounding rule is written down and tested. | FND.05 |
| FIN.03 | Store double-entry journals | Save all postings in one transaction. | A journal that does not balance in each currency is rejected. | FIN.02, SPC.05 |
| FIN.04 | Create accounts | Bank, savings, cash, digital wallet and credit. | Credit accounts count as debt. | FIN.01, FIN.03 |
| FIN.05 | Set an opening balance | Post it against opening equity. | It does not count as income. | FIN.04 |
| FIN.06 | Add cards | A card points to an account and has no balance. | Two debit cards on a 5,000 PLN account report 5,000 PLN in total. | FIN.04 |
| FIN.07 | Archive an account | Hide it from new entries. | Its history and past reports stay the same. | FIN.04 |
| FIN.08 | Reconcile an account | Compare the balance with a statement and mark checked postings. | Any difference is shown, not hidden. | FIN.05 |

### Milestone 12 · B2 Ledger

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| FIN.09 | Manage categories, payees and tags | Create, rename and archive. | A rename shows in old records too. | FIN.01, SPC.05 |
| FIN.10 | Record income and expenses | Date, amount, account, category and payee. | The account balance changes by the exact amount. | FIN.04, FIN.09 |
| FIN.11 | Prevent double posting | One key per operation in a space. | Sending the same request twice creates one record. | FIN.03 |
| FIN.12 | Transfer between own accounts | One journal for both sides. | Moving 1,000 PLN from 5,000 to 2,000 leaves 4,000 and 3,000. Income and spending stay the same. | FIN.10 |
| FIN.13 | Add a transfer fee | Post the fee as spending. | A 5 PLN fee adds exactly 5 PLN to spending. | FIN.12 |
| FIN.14 | Split a receipt | Several categories in one payment. | The parts must add up to the total. | FIN.10 |
| FIN.15 | Record a refund | Link it to the purchase when there is one. | It lowers the spending of its category and is not income. | FIN.10 |
| FIN.16 | Correct a posted record | Post a reversal and a replacement, linked together. | The original record stays visible. | FIN.10 |
| FIN.17 | Attach a receipt | A photo or a PDF. | Only people with finance access can open it. | FIN.10, FIL.03, REG.13 |
| FIN.18 | Build the transaction list | Filter by date, account, category, payee and tag. | The filters are kept in the address. | FIN.10 |

### Milestone 12 · B3 Currencies

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| FIN.19 | Set the base currency | One for each space. | Records keep their original amount and currency. | FIN.02 |
| FIN.20 | Enter exchange rates | A rate with its source and time. | An old rate is kept when a new one is added. | FIN.19 |
| FIN.21 | Exchange currency | Use clearing postings. | 430 PLN for 100 EUR balances in each currency. | FIN.12, FIN.20 |
| FIN.22 | Show totals in the base currency | State the date and the rates used. | A missing rate makes the total visibly incomplete. A later rate leaves the 430 PLN exchange alone. | FIN.20, FIN.21 |

### Milestone 12 · B4 Planning

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| FIN.23 | Set weekly and monthly budgets | An amount for chosen categories. | Refunds give the money back to the budget. | FIN.15 |
| FIN.24 | Set project budgets | A budget with its own dates. | One expense can count towards a month and a project. | FIN.23 |
| FIN.25 | Set savings targets | An amount and an optional date. | Progress comes from real balances. | FIN.05 |
| FIN.26 | Schedule bills and payments | One-off and repeating. | A planned payment does not change a balance. | FIN.10 |
| FIN.27 | Track subscriptions | Price, renewal date and trial end. | The next renewal and the end of a trial are visible. | FIN.26 |
| FIN.28 | Forecast the balance | Use planned payments and income. | Planned rent counts once. | FIN.26 |
| FIN.29 | Match a payment to its plan | Link the posted payment to the planned one. | The planned payment leaves the forecast without a second expense. | FIN.28 |

### Milestone 12 · B5 Debt

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| FIN.30 | Track credit limits | The limit, the amount used and what is left. | Unused credit never counts as money owned. | FIN.04 |
| FIN.31 | Add loans | The amount owed and the interest. | The loan shows as debt. | FIN.04 |
| FIN.32 | Record a repayment | Split it into principal and interest. | 1,000 PLN split into 850 and 150 lowers the debt by 850 and records 150 as spending. | FIN.31 |
| FIN.33 | Show the repayment schedule | An optional projection to the last payment. | It is marked as a projection and posts nothing. | FIN.32 |

### Milestone 12 · B6 Reports

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| FIN.34 | Choose the report period | Presets, custom dates and a comparison. | Periods of different length say so. | FIN.18 |
| FIN.35 | Report income and spending | Leave out transfers, principal and opening balances. | The totals match the postings. | FIN.22, FIN.32, FIN.34 |
| FIN.36 | Report cash flow | Money in and out of accounts. | It is shown separately from spending. | FIN.22, FIN.34 |
| FIN.37 | Report net worth and debt | At a chosen date. | The report states the date, the currency and any missing rates. | FIN.22, FIN.32 |
| FIN.38 | Report the savings rate and daily average | Income after expenses divided by income. | With no income the rate is shown as undefined. | FIN.35 |
| FIN.39 | Break spending down | By payee, category, account, tag and currency. | Each breakdown says how it treats records with several tags. | FIN.35 |
| FIN.40 | Open the postings behind a total | From any number in a breakdown. | The list adds up to that number. | FIN.39 |
| FIN.41 | Show money trends | Chosen figures over time. | Months without data look different from zero. | FIN.35 |
| FIN.42 | Export reports to CSV and XLSX | Use the current period and filters. | The totals match the screen. | FIN.39 |

### Milestone 12 · B7 Sharing

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| FIN.43 | Limit access to chosen accounts | Set it for each member. | A family viewer reads only the shared accounts they were given. Totals leave out the rest. | FIN.35, REG.13 |
| FIN.44 | Share a household ledger and budgets | Use them in a shared space. | The space is named before anything is posted. | FIN.23, FIN.43, FAM.08 |
| FIN.45 | Show the change history | Who changed what and when. | Corrections show both records. | FIN.16 |
| FIN.46 | Handle simultaneous edits | Show the conflict. | Two people cannot silently replace each other's change. | FIN.44, SPC.06 |
| FIN.47 | Save historical snapshots | Keep balances at a chosen date. | A snapshot can be compared with the ledger. | FIN.37 |
| FIN.48 | Export the ledger | Accounts, journals, rates, plans and receipts. | The exported journals balance. | FIN.17, FIN.22, FIN.29, EXP.01 |
| FIN.49 | Show finance in the week summary | Off until the person turns it on. | No amount appears to a member without access. | FIN.10, FIN.43, REG.15 |
| FIN.50 | Check accounts against reports | Run one set of sample data in a personal and a shared space. | Both give the same totals. Finance C does not start until this passes. | FIN.08, FIN.42, FIN.44, FIN.47 |

## REV · Goals and reviews

Looking back across the modules. Plan: milestone 13.

### Milestone 13

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| REV.01 | Hold the goals and reviews design review | Agree what a goal and a collection hold. The plan only names them. | The agreed screens are in the repository with all states. | PLN.05 |
| REV.02 | Add goals | Create, edit, finish and drop a goal. | A dropped goal keeps its history. | REV.01, SPC.05 |
| REV.03 | Add collections | Group entries under a name. | Removing a collection keeps the entries. | REV.01, SPC.05 |
| REV.04 | Compare two periods | Use the data the modules provide. | Each figure says how many days have data. | REV.01, FIT.05, HAB.10 |
| REV.05 | Show trends | Describe the change and not its cause. | No text claims that one thing led to another. | REV.04 |
| REV.06 | Build the mood calendar | A month or a year of mood entries. | It can be read without colour. Empty days stay empty. | FIT.08 |
| REV.07 | Build the annual recap | One year from the active modules. | Missing measurements look different from zero. | REV.04 |
| REV.08 | Leave a module out of the recap | Rebuild the recap without it. | After hiding games, no game data remains in it. | REV.07, GAM.10 |
| REV.09 | Mark memorable days | Show them on a timeline. | The mark can be removed without touching the entry. | JRN.03 |
| REV.10 | Show On This Day | Entries from the same date in earlier years. | 29 February works. Only entries the person can open appear. | DEC.03, JRN.03 |
| REV.11 | Export goals and collections | Include memorable marks. | The counts match the database. | REV.02, REV.03, REV.09, EXP.01 |

## COM · Paid packages and cloud

A community edition that stands alone and a cloud that is safe to sell. Plan: section 6.

### Milestone 14

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| COM.01 | Separate the community build | Leave out every paid package. | It boots and works with no internet connection. | DEC.08, REG.10 |
| COM.02 | Load paid packages | Add them at build or startup. | Removing a package keeps its records. | COM.01, DEC.10 |
| COM.03 | Apply plan limits | Turn a plan into the modules it allows. | The server checks the limit even when the screen hides it. | DEC.08, REG.10 |
| COM.04 | Handle an expired plan | Stop new entries and keep reading and export. | A person can read and export everything they entered. | COM.03, EXP.06 |
| COM.05 | Connect billing | Keep it in an optional package. | The app works when billing is down. | COM.03 |
| COM.06 | Test that customers stay separate | Try to cross between two customers in the cloud setup. | No request, search, file or export crosses over. | EXP.05, SPC.15, SRC.02 |
| COM.07 | Rehearse a cloud restore | Restore one backup into a clean setup. | The check from EXP.10 passes and the time taken is recorded. | EXP.10 |
| COM.08 | Rehearse a cloud update | Update a setup that holds data, then go back. | The steps are written down and the downtime is known. | EXP.11 |
| COM.09 | Rehearse a customer leaving | Let the plan expire, export and check the archive. | The archive is complete. | COM.04 |
| COM.10 | Write the contribution guide | The license, the paid boundary and how to send a change. | It is public before the first outside contribution. | DEC.06, DEC.07 |

## MSG · Telegram and Slack

Optional ways to add things from a chat. Plan: section 6.

### Milestone 15

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| MSG.01 | Define the messaging interface | One interface for every chat service. | The app works with no service connected. | FND.10, REG.14 |
| MSG.02 | Link a chat account | Confirm the identity and choose one space. | One chat account belongs to one user. | MSG.01 |
| MSG.03 | Unlink a chat account | End the access from either side. | A message sent after that creates nothing. | MSG.02 |
| MSG.04 | Check incoming requests | Verify that they come from the service. | A forged request is refused. | MSG.01 |
| MSG.05 | Handle repeated and failed deliveries | Remember each event and retry safely. | A message delivered twice creates one entry. | MSG.04 |
| MSG.06 | Add a task from Telegram | Send text to the personal inbox. | The reply says where the task went. | MSG.02, MSG.05, PLN.10 |
| MSG.07 | Add a task from Slack | Send text to the personal inbox. | The reply says where the task went. | MSG.02, MSG.05, PLN.10 |
| MSG.08 | Confirm before writing to a shared space | Name the space first. | Without a confirmation nothing is saved. | MSG.06, FAM.08 |
| MSG.09 | Send reminders | Off by default, for chosen tasks and events. | A moved event sends one reminder at the new time. | MSG.06, CAL.07 |
| MSG.10 | Log a habit from a chat | One clear command. | An unclear command asks and does not guess. | MSG.06, HAB.06 |
| MSG.11 | Draft an expense from a chat | Save a draft that waits for approval. | Nothing is posted until the person confirms. | MSG.06, FIN.10 |
| MSG.12 | Keep private things out of group chats | Leave out journal text and balances by default. | A test checks every kind of message. | MSG.09 |

## INV · Finance C

Investments, property and complete net worth. Plan: section 5. Starts after FIN.50 passes.

### Milestone 16 · C1 Portfolios

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| INV.01 | Hold the investments design review | Agree portfolios, activity and reports. | The agreed screens are in the repository with all states. | FIN.50 |
| INV.02 | Add brokerage accounts and wallets | Include exchanges and own wallets. | Cash in a brokerage account stays in the ledger. | INV.01 |
| INV.03 | Add instruments | Stocks, ETFs and crypto with their identifiers. | The same instrument is not added twice. | INV.01 |
| INV.04 | Store quantities and lots | Allow fractions. | Each lot keeps its date, quantity and cost. | INV.02, INV.03 |
| INV.05 | Move units between own wallets | Carry the units and their cost across. | No sale is recorded. The network fee is tracked separately. | INV.04 |

### Milestone 16 · C2 Activity

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| INV.06 | Record a purchase | Use the fee rule from DEC.11. | 10 shares at 100 with a fee of 5 cost 1,005. | INV.04, DEC.11 |
| INV.07 | Record a sale | Use the lot rule from DEC.11. | The result matches the worked example in the ADR. | INV.06 |
| INV.08 | Record dividends and distributions | Include tax withheld. | The gross amount, the tax and the net amount are all visible. | INV.06 |
| INV.09 | Record a reinvestment | Income and a purchase in one step. | The new lot has the right cost. | INV.08 |
| INV.10 | Record interest and other fees | For accounts and wallets. | Each one appears once in the ledger. | INV.02 |
| INV.11 | Record a stock split | Change the quantity of every lot. | A 2-for-1 split doubles the units and keeps the total cost. | INV.06 |
| INV.12 | Correct an activity | Reverse and replace, as in the ledger. | Later lots and gains are worked out again. | INV.07, FIN.16 |

### Milestone 16 · C3 Valuation

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| INV.13 | Enter prices by hand | A price with its date and source. | Old prices are kept. | INV.03 |
| INV.14 | Show the market value | Use the latest price for the chosen date. | Missing and old prices are marked. | INV.04, INV.13, FIN.22 |
| INV.15 | Show the allocation | By instrument, type and currency. | The parts add up to the market value. | INV.14 |
| INV.16 | Show realised and unrealised gains | Keep the two apart. | The figures match the lots. | INV.07, INV.14 |
| INV.17 | Separate deposits from performance | Track money put in and taken out. | A deposit raises the capital and not the return. | INV.14 |
| INV.18 | Calculate the time-weighted return | Use the method from DEC.11. | It matches the worked example. An undefined return is marked. | INV.17, DEC.11 |
| INV.19 | Calculate the money-weighted return | Use the method from DEC.11. | It matches the worked example. An undefined return is marked. | INV.17, DEC.11 |

### Milestone 16 · C4 Property

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| INV.20 | Add a property | Purchase price, costs and the share owned. | A half share counts as half. | INV.01 |
| INV.21 | Record appraisals | A value with its date. | Net worth at an older date uses the older value. | INV.20 |
| INV.22 | Link a mortgage | Use a loan from the ledger. | An 800,000 PLN home with 300,000 PLN of debt adds 500,000 PLN. The mortgage counts once. | INV.21, FIN.31 |
| INV.23 | Record rent and maintenance | Link ledger records to the property. | Each record appears once in the reports. | INV.20, FIN.10 |

### Milestone 16 · C5 Complete net worth

| ID | Task | What to do | Done when | After |
|---|---|---|---|---|
| INV.24 | Show the current net worth | Cash, investments, crypto, property and debt. | Each part opens the records behind it. | INV.14, INV.22, FIN.37 |
| INV.25 | Count linked accounts once | Keep the share owned apart from the share of the debt. | Linking an account twice does not change the total. | INV.24 |
| INV.26 | Show the net worth over time | Rebuild it from postings, prices, valuations and rates. | Running it again gives the same history. | INV.25 |
| INV.27 | Show allocation and liquidity | What is owned and how quickly it could be used. | The parts add up to the net worth. | INV.24 |
| INV.28 | Show the effect of currencies | Separate price changes from rate changes. | The two add up to the whole change. | INV.26 |
| INV.29 | Export investments and net worth | Lots, activity, prices, property and history. | The exported totals match the screen. | INV.26, EXP.01 |
| INV.30 | Check net worth against the records | Compare today and past dates with the ledger and the valuations. | Any difference is named. | INV.26, INV.28 |

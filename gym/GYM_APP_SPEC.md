# Gym Workout Tracker (Android): Requirements & Design Spec

> Purpose: a complete specification for building the app in Google Antigravity (or any AI-assisted IDE).
> Owner: single primary user first; later shared with gym friends.
> Build instruction for the AI agent: implement **Phase 1 and Phase 2** fully. **Phase 3 (weight & calories)** is designed here but must only be *prepared for* (schema/extensibility), not built, until asked.

---

## 1. Product Overview

A **fully local, offline-first** Android app to log gym workouts. The user picks a muscle by tapping a **3D human body model**, sees the exercises for that muscle, and logs **sets, reps and weight** per exercise. The app keeps a history of every workout per exercise and per muscle.

### 1.1 Goals
- Fast logging at the gym (as few taps as possible, one-handed use).
- Muscle-first navigation through an interactive 3D body.
- Reliable history and progress per exercise and per muscle.
- No account, no server, no internet required. All data on-device.
- Easy to hand to friends: each install is independent, with its own data.

### 1.2 Non-Goals (v1)
- No cloud sync, login, social features or leaderboards.
- No workout-plan marketplace or AI coaching.
- No iOS version.
- Weight and calorie tracking are **not** built in v1 (see Phase 3), but the design must not block them.

### 1.3 Target Platform
- Android 8.0 (API 26) minimum; target latest stable API.
- Phones only (portrait primary; landscape not required).

---

## 2. Tech Stack (Recommended)

| Area | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM, unidirectional data flow, repository pattern |
| DI | Hilt |
| Async | Kotlin Coroutines + Flow |
| Database | Room (SQLite), with exported schemas and migrations |
| Preferences | Jetpack DataStore |
| 3D | SceneView (Filament-based) loading a `.glb` model from `assets/` |
| Charts | Vico (Compose charts) |
| Navigation | Navigation Compose |
| Testing | JUnit, Room in-memory tests, Compose UI tests |

Rules: no network permission is required in v1. Do not add INTERNET to the manifest until Phase 3 needs it.

---

## 3. Feature List

### 3.1 Phase 1: Core tracker (no 3D dependency)
| ID | Feature | Priority |
|---|---|---|
| F1 | Muscle hierarchy (groups and specific muscles), pre-seeded | Must |
| F2 | Exercise library: add, edit, delete exercises, each tagged to a primary muscle (and optional secondary muscles) | Must |
| F3 | Exercise list per muscle (group view shows all child muscles' exercises, with filter chips) | Must |
| F4 | Log workout: start today's session, add exercise, add sets (reps + weight) | Must |
| F5 | Edit/delete a set, edit/delete a logged exercise in a session | Must |
| F6 | Exercise history: past sessions by date with all sets | Must |
| F7 | Muscle history: all sessions that trained this muscle, "last trained X days ago" | Must |
| F8 | "Previous performance" hint when logging (last session's sets for that exercise) | Must |
| F9 | Units setting: kg or lb (storage always kg) | Must |
| F10 | Starter exercise seed list (editable and deletable) | Should |
| F11 | Local backup: export/import full data as JSON file | Should |
| F12 | Export history as CSV | Could |

### 3.2 Phase 2: 3D body and progress
| ID | Feature | Priority |
|---|---|---|
| F13 | Interactive 3D body: rotate, pinch-zoom, front/back view | Must |
| F14 | Tap a muscle to open its Muscle screen; tap a group region to open the group | Must |
| F15 | Highlight tapped muscle; tint muscles by recency (for example trained in last 48h) | Should |
| F16 | Progress chart per exercise: max weight, estimated 1RM, total volume over time | Should |
| F17 | Personal records (PR) detection and badge (heaviest weight, best volume) | Should |
| F18 | Rest timer (configurable, runs in foreground notification) | Could |
| F19 | "Copy last workout" / repeat a previous session | Could |
| F20 | 2D body fallback (SVG/regions) if the 3D asset fails to load | Should |

### 3.3 Phase 3: Weight & calories (design now, build later)
| ID | Feature |
|---|---|
| F21 | Body weight log (manual entry) with trend chart |
| F22 | Daily calorie log: manual entries (name, kcal, optional macros) |
| F23 | Daily calorie goal and remaining calories dashboard |
| F24 | Food search via Open Food Facts / USDA FoodData Central (needs INTERNET permission) |
| F25 | Barcode scan (ML Kit) |
| F26 | Optional Health Connect sync (weight, steps, active calories) |
| F27 | Combined view: calories in vs. weight trend vs. training volume |

Phase 3 constraint: the Phase 1/2 schema, navigation and settings must allow adding these tabs and tables with **additive Room migrations only**, with no redesign.

---

## 4. Muscle Hierarchy

Two levels: **Group → Muscle**. Stored in the database (seeded on first launch). Each muscle has a stable string `code` used by the 3D mesh mapping.

| Group (code) | Muscles (code) |
|---|---|
| **Chest** (`CHEST`) | Upper Chest (`CHEST_UPPER`), Mid Chest (`CHEST_MID`), Lower Chest (`CHEST_LOWER`) |
| **Back** (`BACK`) | Lats (`LATS`), Traps (`TRAPS`), Rhomboids (`RHOMBOIDS`), Lower Back (`LOWER_BACK`) |
| **Shoulders** (`SHOULDERS`) | Front Delts (`DELT_FRONT`), Side Delts (`DELT_SIDE`), Rear Delts (`DELT_REAR`) |
| **Arms** (`ARMS`) | Biceps (`BICEPS`), Triceps (`TRICEPS`), Forearms (`FOREARMS`) |
| **Core** (`CORE`) | Abs (`ABS`), Obliques (`OBLIQUES`) |
| **Legs** (`LEGS`) | Quads (`QUADS`), Hamstrings (`HAMSTRINGS`), Glutes (`GLUTES`), Calves (`CALVES`), Adductors (`ADDUCTORS`), Abductors (`ABDUCTORS`) |

### 4.1 Behaviour rules
- Tapping a **specific muscle** (for example Quads): show only exercises whose primary or secondary muscle is that muscle.
- Tapping a **group** (for example the leg region or a "Legs" chip): show all exercises for all muscles in that group. Show filter chips for each child muscle plus "All".
- Left/right sides map to the **same** muscle (`quad_L` and `quad_R` both → `QUADS`).
- The hierarchy is seeded and **not user-editable in v1**. Exercises are fully user-editable.
- An exercise has exactly **one primary muscle** and **zero or more secondary muscles**. History for a muscle counts sessions where it was the primary muscle; secondary involvement is shown in a lighter style.

### 4.2 Starter exercises (seed, user can edit or delete)
- Chest: Barbell Bench Press, Incline Dumbbell Press, Cable Fly, Decline Press
- Back: Pull-up, Lat Pulldown, Barbell Row, Seated Cable Row, Deadlift, Back Extension
- Shoulders: Overhead Press, Lateral Raise, Face Pull, Rear Delt Fly
- Arms: Barbell Curl, Hammer Curl, Preacher Curl, Triceps Pushdown, Skull Crusher, Wrist Curl
- Core: Crunch, Hanging Leg Raise, Plank, Russian Twist
- Legs: Back Squat, Leg Press, Leg Extension (Quads); Romanian Deadlift, Leg Curl (Hamstrings); Hip Thrust (Glutes); Standing Calf Raise (Calves)

---

## 5. 3D Body Design

### 5.1 Asset requirements
- File: `app/src/main/assets/body_muscles.glb`.
- Each muscle must be a **separate, named mesh node** (for example `quad_L`, `quad_R`, `biceps_L`, `pec_upper_R`).
- Must include front and back muscles. Target under ~10 MB and under ~150k triangles for smooth mobile rendering.
- License must permit use in an app, and it must be shareable with friends (check before using).
- Asset is supplied by the owner (purchased, commissioned or split in Blender). The agent must build against a **mesh-name mapping file**, not hardcode names in code.

### 5.1a Chosen asset (decided)
- Use `assets/z-anatomy-muscles.glb` (Z-Anatomy muscular system, CC BY-SA 4.0; 7.5 MB, 462 meshes, one per muscle per side, glTF node names like `STR-MUS-0001`, with `extras.concept` and `extras.side`).
- Mapping is already built: `assets/mesh_map.json` (node name → muscle code, `null` = decorative, rendered but not tappable; 160 mapped, 302 decorative) and `assets/muscle_catalog.json` (which anatomical muscles feed each code).
- The model uses **EXT_meshopt_compression** and **KHR_mesh_quantization**. If SceneView/Filament cannot load it, decompress it first (for example with glTF-Transform) before bundling. Verify this first, before building the rest of the 3D screen.
- The About screen must show the credit in `assets/CREDITS.md`.
- Not covered by this model: the neck/face muscles are decorative only; serratus anterior, pec minor and the rotator cuff (except infraspinatus/teres minor) are decorative.

### 5.2 Mesh mapping file (format; the real file is provided, see 5.1a)
`app/src/main/assets/mesh_map.json`, a lookup from mesh node name to muscle code:
```json
{
  "quad_L": "QUADS",
  "quad_R": "QUADS",
  "biceps_L": "BICEPS",
  "biceps_R": "BICEPS",
  "triceps_L": "TRICEPS",
  "triceps_R": "TRICEPS"
}
```
Unmapped meshes are non-interactive (for example skin, head).

### 5.3 Interaction
- One-finger drag rotates; pinch zooms (clamped min/max); double-tap resets the camera.
- A "Front / Back" toggle snaps the camera to either side.
- Tap → hit-test → mesh name → muscle code → navigate to the Muscle screen.
- Tapped muscle gets a highlight color before navigating.
- Optional recency tint: muscles trained in the last 48h shown in an accent color.
- Tapping a mesh whose muscle belongs to a group opens the **muscle** by default. A "Group" chip row on the home screen opens a group view. (Gesture alternative: long-press = open group.)

### 5.4 Fallback
If the model fails to load or the device is too weak, show a **2D front/back body diagram** with tappable regions backed by the same `mesh_map` codes. A "Muscle list" screen is always reachable as a non-3D entry point.

---

## 6. Screen Flow

### 6.1 Navigation map
```
Bottom nav:  [Body]  [Today]  [History]  [Settings]
                         (Phase 3 adds [Weight] [Calories])

Body (3D) ──tap muscle──► Muscle screen ──tap exercise──► Exercise screen
   │                          │                               │
   └─ group chips ─► Group screen (same layout as Muscle,     ├─ Log sets (today)
                    with child-muscle filter chips)           ├─ History tab
                                                              └─ Progress tab

Today ──► Active session ──► Exercise screen (logging)
History ──► Session detail  /  Muscle history  /  Exercise history
Settings ──► Units, Backup/Restore, Rest timer, About
```

### 6.2 Screen specs

**S1 Body (home)**
- Full-screen 3D model, Front/Back toggle, "Reset view" button.
- Group chips along the top (Chest, Back, Shoulders, Arms, Core, Legs).
- Floating button "Start workout" (jumps to Today).
- Empty state if the model is missing: shows the 2D fallback.

**S2 Muscle / Group screen**
- Header: muscle name, "Last trained: N days ago", total sessions.
- Group view only: filter chips (All, plus each child muscle).
- Exercise list: name, last performed date, last best set. Search field.
- "+ Add exercise" button (muscle preselected).
- Tap exercise → S3. Long-press → edit/delete.

**S3 Exercise screen**: tabs: **Log | History | Progress**
- *Log tab*: shows today's sets for this exercise. "Previous session" card lists last time's sets for reference. Each set row has reps and weight steppers or keypad, with a "+ Add set" button that **pre-fills with the previous set's values**. Swipe a set to delete; tap to edit. Optional note field.
- *History tab*: list grouped by date; each shows sets (for example `3 × 10 @ 60 kg`) and total volume.
- *Progress tab*: charts (max weight, est. 1RM, volume over time) with range selector (1M / 3M / 1Y / All) and PR badges.

**S4 Today (active session)**
- If no session today: "Start workout" button. If one exists: list of exercises logged today with set counts.
- "+ Add exercise" opens a muscle/exercise picker.
- "Finish workout" closes the session and shows a summary (duration, total volume, PRs).
- Sessions can be left open and resumed; only one open session at a time.

**S5 History**
- Calendar or list of sessions by date. Tap → session detail (muscles trained, exercises, sets).
- Segment toggle: **By date | By muscle | By exercise**.

**S6 Add / Edit Exercise (dialog or screen)**
- Fields: Name (required, unique, case-insensitive), Primary muscle (required, picker over the hierarchy), Secondary muscles (multi-select, optional), Notes (optional), Equipment (optional free text).
- Delete is allowed. If the exercise has history, ask: "Archive (keep history)" or "Delete with history".

**S7 Settings**
- Weight unit (kg / lb), default rest timer, theme (system / light / dark), Export JSON, Import JSON, Export CSV, About and version.

---

## 7. Data Model

All primary keys are `Long` auto-generated unless stated. Timestamps are epoch milliseconds (UTC); the `date` fields are `LocalDate` stored as an ISO string (`yyyy-MM-dd`) in the user's local zone. **Weights are always stored in kilograms** as `Double`; convert at the UI layer.

### 7.1 Tables (Phase 1/2)

**`muscle`**
| Column | Type | Notes |
|---|---|---|
| id | Long PK | |
| code | String UNIQUE | e.g. `QUADS`, `LEGS` |
| name | String | Display name |
| parentId | Long? FK → muscle.id | null for groups |
| sortOrder | Int | |

**`exercise`**
| Column | Type | Notes |
|---|---|---|
| id | Long PK | |
| name | String | unique (nocase) among non-archived |
| primaryMuscleId | Long FK → muscle.id | must be a leaf muscle |
| equipment | String? | |
| notes | String? | |
| isArchived | Boolean | default false |
| isSeeded | Boolean | true for starter list |
| createdAt | Long | |

**`exercise_secondary_muscle`**: many-to-many
| Column | Type |
|---|---|
| exerciseId | Long FK |
| muscleId | Long FK |
| PK (exerciseId, muscleId) | |

**`workout_session`**
| Column | Type | Notes |
|---|---|---|
| id | Long PK | |
| date | String | ISO local date |
| startedAt | Long | |
| endedAt | Long? | null = open session |
| notes | String? | |

**`session_exercise`**: an exercise performed in a session
| Column | Type | Notes |
|---|---|---|
| id | Long PK | |
| sessionId | Long FK → workout_session.id (CASCADE) | |
| exerciseId | Long FK → exercise.id | |
| orderIndex | Int | order within the session |
| notes | String? | |

**`set_entry`**
| Column | Type | Notes |
|---|---|---|
| id | Long PK | |
| sessionExerciseId | Long FK → session_exercise.id (CASCADE) | |
| setNumber | Int | 1-based |
| reps | Int | ≥ 0 |
| weightKg | Double | ≥ 0 (0 = bodyweight) |
| isWarmup | Boolean | default false; excluded from PR/volume |
| completedAt | Long | |

**`app_settings`** is stored in **DataStore**, not Room: `weightUnit`, `restTimerSeconds`, `theme`.

### 7.2 Indexes
- `exercise(primaryMuscleId)`, `exercise(name)`
- `session_exercise(sessionId)`, `session_exercise(exerciseId)`
- `set_entry(sessionExerciseId)`
- `workout_session(date)`

### 7.3 Derived values (compute in queries/use-cases, don't store)
- **Volume** = Σ (reps × weightKg) over non-warmup sets.
- **Estimated 1RM** (Epley) = weight × (1 + reps / 30).
- **Last trained (muscle)** = max session date among sessions whose exercises have that primary muscle.
- **Previous performance** = sets of the most recent *earlier* session containing that exercise.
- **PR** = highest weight at ≥ 1 rep, and highest single-session volume for that exercise.

### 7.4 Phase 3 tables (additive migrations; do not create until Phase 3)
```
body_weight_entry(id, date, weightKg, note, createdAt)
food_entry(id, date, mealType, name, kcal, proteinG, carbsG, fatG, createdAt)
calorie_goal(id, effectiveFromDate, dailyKcal, proteinG?, carbsG?, fatG?)
```

### 7.5 Room requirements
- `exportSchema = true`; keep schema JSON in the repo.
- Provide a proper `Migration` for every version bump. No `fallbackToDestructiveMigration`.
- Foreign keys enforced; cascade deletes from session → session_exercise → set_entry.
- Seed muscles and starter exercises with a `RoomDatabase.Callback` or a first-run initializer that is idempotent.

---

## 8. Architecture

```
app/
 ├─ data/
 │   ├─ local/ (Room: entities, DAOs, database, migrations, seed)
 │   ├─ prefs/ (DataStore)
 │   └─ repository/ (ExerciseRepo, WorkoutRepo, MuscleRepo, BackupRepo)
 ├─ domain/ (models, use-cases: LogSet, GetPreviousPerformance, ComputePRs, ...)
 ├─ ui/
 │   ├─ body/ (3D screen, MeshPicker, MeshMap loader, 2D fallback)
 │   ├─ muscle/ exercise/ today/ history/ settings/
 │   ├─ components/ (SetRow, StepperField, Chips, Charts)
 │   └─ theme/
 ├─ di/ (Hilt modules)
 └─ MainActivity.kt, NavGraph.kt
```
- ViewModels expose `StateFlow<UiState>`; the UI is stateless and observes state.
- Repositories are the only layer touching DAOs.
- Backup format is versioned JSON (`schemaVersion`) so future app versions can import old files.

---

## 9. Business Rules & Validation

- Reps: integer 0–999. Weight: 0–1000 kg (decimal; step 0.5 kg or 1 lb). Set count per exercise: no hard limit.
- Exercise name: 1–60 chars, unique case-insensitive (ignoring archived).
- Primary muscle must be a leaf muscle (not a group).
- Only one open session at a time; a session auto-closes at the end of the day if left open (set `endedAt` to the last set's time).
- Deleting an exercise with history requires the archive-or-delete choice (S6).
- Warm-up sets are logged but excluded from volume and PR calculations.
- Unit toggle never changes stored data; it only changes display and input conversion.
- All writes go through Room transactions so a set is never saved half-way.

---

## 10. UX Requirements

- **Logging speed:** adding a set must take ≤ 3 taps (pre-filled from the previous set, one tap on "+ Add set" then adjust).
- Large touch targets (≥ 48dp); numeric keypad for reps and weight inputs.
- Screen stays awake while a session is open (toggle in Settings).
- Dark theme is the default look; also support light, following the system.
- Haptic feedback on set saved; undo snackbar on delete.
- Empty states with a clear next action on every list screen.
- Accessibility: content descriptions on controls; the muscle list screen offers a non-3D path to everything.

---

## 11. Non-Functional Requirements

| Area | Requirement |
|---|---|
| Offline | 100% functional with no network |
| Privacy | No analytics, no trackers, no network calls in v1; data never leaves the device |
| Performance | 3D view ≥ 30 fps on a mid-range phone; app cold start < 2 s; history queries < 200 ms for 5 years of data |
| Storage | APK < 50 MB incl. 3D asset |
| Reliability | No data loss on process death; the open session is restored |
| Sharing with friends | Sideload APK or Play internal testing; each install has its own local DB; JSON export/import lets a user move devices |
| Compatibility | API 26+; tested on ≥ 2 screen sizes |

---

## 12. Build Order for the Agent

1. **Scaffold**: project, Compose theme, Hilt, Navigation, bottom nav with placeholder screens.
2. **Data layer**: Room entities/DAOs/migrations, seed muscles and starter exercises, DataStore, repositories, unit tests.
3. **Muscle & exercise screens** (no 3D): muscle list → exercise list → add/edit exercise.
4. **Logging**: Today screen, Exercise Log tab, previous-performance hint, set CRUD.
5. **History**: by date/muscle/exercise, session detail.
6. **Settings & backup**: units, JSON export/import, CSV export.
7. **3D body**: load `.glb`, mesh picker via `mesh_map.json`, rotate/zoom/toggle, tap → navigate, 2D fallback. *(Needs the model asset from the owner. Use a placeholder cube set until it's provided.)*
8. **Progress**: charts, 1RM, PRs, recency tint.
9. **Polish**: rest timer, copy last workout, haptics, empty states, accessibility.
10. **Hardening**: migration tests, process-death tests, release build, signing.
11. *(Later)* Phase 3: weight and calories.

---

## 13. Acceptance Criteria (v1 = Phase 1 + 2)

- [ ] Tapping the bicep in 3D opens the Biceps screen listing only biceps exercises.
- [ ] Tapping the quad shows only quad exercises; opening **Legs** shows all leg exercises with Quads/Hamstrings/Glutes/Calves/etc. filter chips.
- [ ] I can add my own exercise, tagged to a primary muscle (and optional secondaries).
- [ ] In an exercise, I can add multiple sets, each with reps and weight, and edit or delete them.
- [ ] The exercise screen shows my previous session's sets and the full history by date.
- [ ] Each muscle shows when I last trained it and its session history.
- [ ] The kg/lb toggle changes display everywhere without altering stored data.
- [ ] The app works in airplane mode, with no INTERNET permission in the manifest.
- [ ] Killing the app mid-session and reopening restores the open session.
- [ ] JSON export → wipe app data → import restores everything.
- [ ] Adding Phase 3 tables requires only additive migrations.

---

## 14. Open Items for the Owner

1. Supply the 3D muscle `.glb` model (named meshes) and confirm its license allows sharing with friends. Until then the agent uses placeholders.
2. Confirm the final exercise starter list (or provide your own).
3. Decide the app name and package id (for example `com.yourname.gymtracker`).
4. Decide the distribution method for friends: sideloaded APK vs. Play internal testing.

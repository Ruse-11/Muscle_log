# PROMPT 1: Sub-part exercises with roll-up to the group

FEATURE: Add exercises per muscle/sub-part inside the app, with automatic roll-up to the group.

CONTEXT
The app (MuscleLog, local-only, Room + Compose + Hilt) is already built and passing its tests. Do not rebuild it. Extend it. The user must be able to add their own exercises from inside the app, to any muscle or sub-muscle. Each exercise must appear in its own sub-part and in every parent up to the group. This changes the muscle hierarchy from 2 levels (Group -> Muscle) to a tree of up to 3 levels (Group -> Muscle -> Part). Update the data model, seed data, queries, UI and tests. Do not break the existing logging, history, backup or timer features.

## 1. Muscle hierarchy (seed data; replaces the old 2-level list)
Every node has a stable `code`, a display name, a parentId (null for groups) and a sortOrder.

- CHEST: CHEST_UPPER, CHEST_MID, CHEST_LOWER
- SHOULDERS: DELT_FRONT, DELT_SIDE, DELT_REAR
- BICEPS: BICEPS_LONG (long head), BICEPS_SHORT (short head), BICEPS_BRACHIALIS (brachialis)
- TRICEPS: TRICEPS_LONG (long head), TRICEPS_LATERAL (lateral head), TRICEPS_MEDIAL (medial head)
- LEGS:
  - QUADS: QUADS_RECTUS_FEMORIS, QUADS_VASTUS_LATERALIS, QUADS_VASTUS_MEDIALIS, QUADS_VASTUS_INTERMEDIUS
  - HAMSTRINGS, GLUTES, CALVES, ADDUCTORS, ABDUCTORS (leaf muscles with no parts)
- BACK: LATS, TRAPS, RHOMBOIDS, LOWER_BACK
- CORE: ABS, OBLIQUES
- FOREARMS (its own group, leaf)

"Arms" is no longer a group. Biceps, Triceps and Forearms are each top-level groups. The user-facing groups are: Chest, Shoulders, Biceps, Triceps, Legs, Back, Core, Forearms.

The tree depth is not fixed. Write all code generically (recursive), so a part can be added later without code changes.

## 2. Data model changes
- `muscle`: keep (id, code, name, parentId, sortOrder). Add `depth` (0 = group) and `path` (e.g. "/3/12/") for fast descendant queries.
- `exercise.primaryMuscleId` may now point to ANY node: a part (BICEPS_LONG), a muscle (QUADS) or a group (BICEPS). Remove the old rule that it must be a leaf.
  Example: "Barbell Curl" tagged to BICEPS (the whole group) is valid and shows in the Biceps group, not in a specific part.
- `exercise_secondary_muscle` stays many-to-many to any node.
- Write a Room migration (new DB version) that adds the columns, inserts the new nodes, remaps old data (old BICEPS/TRICEPS/FOREARMS/ARMS rows -> new nodes) and rewrites existing exercise tags. No destructive fallback, and no loss of any logged sets or history. Add a migration test.
- Export the Room schema JSON as before. JSON backup must include the new fields and keep importing old backup files (versioned).

## 3. Roll-up rules (the core requirement)
An exercise tagged to node N is "in" N and in EVERY ANCESTOR of N.
- Exercise tagged QUADS_VASTUS_LATERALIS appears in: Vastus Lateralis, Quads, Legs.
- Exercise tagged BICEPS_LONG appears in: Long Head, Biceps.
- Exercise tagged BICEPS appears in: Biceps only.
Viewing a node shows all exercises tagged to that node OR any DESCENDANT of it.

Counting rules (no double counting):
- An exercise is counted ONCE per group, even if the group contains several of its muscles (primary + secondary in the same group count once).
- Exercise count of a node = distinct exercises in its subtree.
- Total sets, reps and volume of a group = the sum over distinct logged sets of all exercises in its subtree. Each set is counted once. Warm-up sets are excluded from volume.
- Session count for a group = distinct sessions that contain at least one exercise in the subtree.
- "Last trained" for a node = most recent session date in its subtree.
- Secondary-muscle involvement is shown with a lighter style and is NOT counted in volume totals (primary only).
Implement the subtree query with the `path` column (LIKE '/3/%') or a recursive CTE. Do not loop in Kotlin. Return Flow so the UI updates live.

## 4. UI / flow
a) Muscle screen (for any node: group, muscle or part)
- Header: name, breadcrumb (Legs > Quads > Vastus Lateralis), "Last trained N days ago", exercise count, total volume.
- Child chips: "All" plus one chip per direct child (for BICEPS: Long Head, Short Head, Brachialis). Selecting a chip filters the list to that child's subtree. Show the exercise count on each chip.
- Exercise list: all exercises in the current subtree. Each row has a small tag showing WHERE it is tagged (for example "Short Head") when viewing a parent. Rows show the last performed date and last best set.
- "+ Add exercise" button: the node you are currently on is preselected as the primary muscle. If a chip is selected, preselect that child instead.

b) Add / Edit exercise screen
- Name (required, unique case-insensitive among non-archived), notes and equipment (optional).
- Primary muscle picker: an expandable tree of the full hierarchy (not a flat list). The user can pick a group, a muscle or a part. Show the chosen path as a breadcrumb.
- Secondary muscles: multi-select tree, optional.
- Changing the primary muscle later moves the exercise (and its roll-up) immediately. History is kept.
- Delete: if the exercise has history, ask "Archive (keep history)" or "Delete with history".

c) Body screen: tapping a 3D/2D muscle opens that node's Muscle screen. Group chips open the group node. Mesh codes from `mesh_map.json` may refer to part codes: look codes up in the DB, and if a code is unknown, fall back to its nearest known parent. Never crash on an unknown code.

d) Exercise Log / History / Progress tabs work exactly as before, whatever level the exercise is tagged to.

## 5. Edge cases
- An exercise tagged at the group level shows only in that group's own list, and when viewing a child chip it is not shown.
- Empty states: "No exercises yet. Add one for <node name>" with an add button.
- Renaming or moving an exercise never duplicates it in a roll-up.
- Re-tag seeded starter exercises to the most specific node that makes sense (Preacher Curl -> BICEPS_SHORT, Incline Dumbbell Curl -> BICEPS_LONG, Hammer Curl -> BICEPS_BRACHIALIS, Skull Crusher -> TRICEPS_LONG, Leg Extension -> QUADS, Back Squat -> QUADS).
- Seed is idempotent and never overwrites user-added exercises.

## 6. Tests (write and run them)
- DAO test: add an exercise to BICEPS_LONG; assert BICEPS_LONG and BICEPS return it, and BICEPS_SHORT does not.
- Add exercises to QUADS_VASTUS_LATERALIS and HAMSTRINGS; assert LEGS returns both, QUADS returns only the first, and each is counted once.
- Group volume = sum of the sets of all distinct exercises in the subtree (known numbers, one warm-up set excluded).
- Exercise with primary BICEPS_LONG and secondary BICEPS_SHORT is counted once in the Biceps group, and its volume is not counted under Short Head.
- Migration test: an old DB with old BICEPS/ARMS data and logged sets migrates with all sets intact.
- Compose test (written even if it can't be run here): add an exercise from the Short Head chip and confirm it shows under Biceps > All and in Short Head.

## 7. Done when
- I can open Biceps, tap Add exercise, pick "Short Head", and see it in both Short Head and the Biceps group list.
- I can add "Leg Extension" to Quads and see it in Quads and Legs.
- Group totals (exercise count, sets, volume, last trained) include all child parts, without double counting.
- Existing logs and history are unchanged after the update.
- `.\gradlew.bat assembleDebug testDebugUnitTest --no-daemon` passes. State what was and was not tested.

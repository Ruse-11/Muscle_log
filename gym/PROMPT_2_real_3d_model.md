# PROMPT 2: Replace the placeholder 3D body with the real Z-Anatomy model

Run this AFTER Prompt 1 has finished and its tests pass.

I am adding a real anatomical 3D model. Please replace the placeholder body.

FILES (I have copied them into app/src/main/assets/; they overwrite the placeholders):
- z-anatomy-muscles.glb: Z-Anatomy muscular system, 462 meshes, one per muscle per side. Node names look like `STR-MUS-0001`, with `extras.concept` (the anatomical name) and `extras.side` (l/r).
- mesh_map.json: node name -> muscle code. A `null` value means decorative (drawn, not tappable). It uses the part codes from Prompt 1 (BICEPS_LONG, BICEPS_SHORT, BICEPS_BRACHIALIS, TRICEPS_LONG, TRICEPS_LATERAL, TRICEPS_MEDIAL, QUADS_RECTUS_FEMORIS, QUADS_VASTUS_*, plus DELT_*, CHEST_*, LATS, TRAPS, GLUTES, HAMSTRINGS, CALVES, ADDUCTORS, ABDUCTORS, ABS, OBLIQUES, FOREARMS, LOWER_BACK, RHOMBOIDS).
- muscle_catalog.json: reference only (which anatomical muscles feed each code).
- CREDITS.md: attribution text.

TASKS
1. Load the .glb in the body screen. Remove the old body_muscles.glb placeholder and any old mesh_map.json, and keep one mesh map. Do not hardcode mesh names in Kotlin. Read mesh_map.json at runtime.
2. Tap a mesh -> look up its code -> open that node's Muscle screen (a part code opens the part screen, and its group page shows it through the roll-up). Left and right sides open the same node. Ignore null meshes. If a code is not in the DB, fall back to its parent and never crash.
3. Highlight the tapped muscle. Keep rotate, pinch-zoom, the Front/Back toggle and the double-tap reset.
4. IMPORTANT: the GLB uses EXT_meshopt_compression and KHR_mesh_quantization. FIRST verify the file loads in the SceneView/Filament version we use. If it does not, decompress it with glTF-Transform (for example `npx @gltf-transform/cli copy in.glb out.glb`) and bundle the decompressed file. Do NOT silently fall back to the 2D view. Tell me which way it went.
5. Keep the 2D body fallback only for when the model fails to load, using the same codes.
6. Show the CREDITS.md text on the Settings > About screen (the model is CC BY-SA 4.0).
7. Performance: aim for about 30 fps on a mid-range phone. If you cannot measure, say so. If needed, simplify only the decorative meshes.
8. Add a unit test that every non-null code in mesh_map.json exists in the seeded muscle table, and that every seeded leaf muscle that has a mesh code is reachable from the map.
9. Run `.\gradlew.bat assembleDebug testDebugUnitTest --no-daemon`. Report what was and was not tested (there is no emulator).

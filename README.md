# COMP452_AnticsAStar

This project is a grid-based pathfinding demo built on a small reusable orchestration layer.
It provides a start screen, a multi-step configuration flow, and a step-driven A* runtime.

## Runtime Entry

- `src/Runtime/Main.java`
  - Creates the `AudioManager` and starts looping `main.wav`.
  - Builds a `WorldAdmin` that owns the start screen and configuration flow.
  - Wraps the world in `WorldPanel` and launches the Swing window.

## Orchestration Layer (Reusable Framework)

- `src/Orchestration/WorldPanel.java`
  - Owns the update/render loop.
  - Syncs preferred size and timer delay.
  - Registers keyboard input and keeps focus.

- `src/Orchestration/WorldAdmin.java`
  - Drives the flow: Start screen -> Config screen -> Running world.
  - Uses `OverlayRenderer` and `Style` for UI overlays.
  - Routes keyboard input and handles reset transitions.

- `src/Orchestration/OverlayRenderer.java`, `src/Orchestration/Style.java`
  - Shared UI layout, colors, fonts, and overlay rendering helpers.

- `src/Orchestration/WorldRenderer.java`
  - Draws the arena background and perimeter.

## PathApp (Configuration + Runtime)

- `src/PathApp/PathfindingConfigScreen.java`
  - Multi-step configuration UI:
    1) Start/goal
    2) Terrain edits
    3) Final confirm (batch settings)
  - Produces a `Map<String, Object>` used to create the world.

- `src/PathApp/PathfindingWorld.java`
  - Consumes the config map and runs the A* simulation.
  - Drives stepping, HUD updates, and completion summary.
  - Uses `PathfindingGridController` for grid edits and cursor movement.

- `src/PathApp/GridRenderer.java`
  - Draws terrain, grid lines, overlays, and the final path.

- `src/PathApp/HudRenderer.java`
  - Draws the HUD, legend, and completion summary.

- `src/PathApp/PathfindingGridController.java`
  - Centralizes grid edits, start/goal edits, and cursor movement.

- `src/PathApp/PathfindingSearchState.java`
  - Tracks timing and status transitions for the search.

- `src/PathApp/RandomGridGenerator.java`
  - Random grid size, start/goal, and terrain generation.

## Pathfinding Module

- `src/Pathfinding/AStarSearch.java`
  - Step-driven A* search.
  - Priority queue ordered by lowest f, then lowest g.
  - Duplicate PQ entries are allowed; stale entries are skipped on pop.
  - Stops when the goal is dequeued (expanded), not when first discovered.
  - Tracks last expansion info for HUD summaries.
  - Optional audio cues (throttled).

- `src/Pathfinding/GridMap.java`
  - 2D grid of `GridCell` instances with bounds checks and terrain mutation.

- `src/Pathfinding/GridCell.java`
  - Immutable coordinates and mutable `CellType`.

- `src/Pathfinding/CellType.java`, `src/Pathfinding/TerrainType.java`
  - Minimal traversal cost + blocked state.

- `src/Pathfinding/GridPos.java`
  - Lightweight immutable integer coordinate.

- `src/Pathfinding/SearchStatus.java`
  - Search lifecycle states: IDLE, RUNNING, FOUND, NO_PATH.

## Audio and Assets

- `src/Orchestration/AudioManager.java`
  - Loads music and SFX from disk; manages pooled SFX clips.
  - `main.wav` loops during RUNNING.
  - `win.wav` on FOUND; `lose.wav` on NO_PATH.

- `src/Orchestration/AudioAssistant.java`
  - Stateless helper to safely play a `Clip`.

- `src/Orchestration/AssetManager.java`
  - Loads sprites/backgrounds from disk using shared path resolution.
  - Preserves sprite filename conventions (e.g., `player0.png`..`playerN.png`).

- `src/Orchestration/AssetAssistant.java`
  - Placeholder sprite creation and scaling helpers.

## Text-Based Flow

[Main]
  -> WorldAdmin(Start)
     -> SPACE
       -> PathfindingConfigScreen(Start/Goal)
          -> SPACE confirm start X
          -> SPACE confirm start Y
          -> SPACE confirm goal X
          -> SPACE confirm goal Y
          -> SPACE confirm start/goal
       -> PathfindingConfigScreen(Terrain)
          -> SPACE confirm cell X
          -> SPACE confirm cell Y
          -> SPACE confirm terrain type
          -> SPACE confirm cell
          -> (repeat as needed)
          -> SPACE with empty Cell X -> final confirm
       -> PathfindingConfigScreen(Batch)
          -> Enter batch count
          -> SPACE to run
       -> WorldAdmin(Running)
          -> A* steps
          -> Completion summary
          -> SPACE (if batch remaining) -> next run
          -> R -> back to config

## Controls (Default)

- Start screen: SPACE to begin configuration.
- Start/Goal screen: type numbers, SPACE to confirm each field, TAB to randomize, ESC to reset screen.
- Terrain screen: type numbers, SPACE to confirm each field, TAB to randomize, ESC to reset screen.
- Batch screen: enter batch count, SPACE to start, TAB toggles random batch.
- During run: SPACE advances to next batch run (when available), R returns to config.

## A* Performance Notes

- Priority queue with lazy deletion is O(E log V).
- For the default 16x16 grid (V = 256), runtime is small and stable.
- Arrays (`gScore`, `inOpen`, `closed`, `cameFrom`) provide O(1) lookups.
- Heuristic = Manhattan distance * `TerrainType.OPEN.getCost()`.
  - This is admissible only if OPEN is the minimum traversal cost.

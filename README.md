# COMP452_AnticsAStar

This project is a grid-based pathfinding demo built on a small reusable orchestration layer.
It provides a start screen, a multi-step configuration flow, and a step-driven A* runtime.

## Runtime Entry

- `src/Runtime/Main.java`
  - Creates the `AudioManager` and starts looping `main.wav`.
  - Builds a `WorldAdmin` that owns the start screen and configuration flow.
  - Wraps the world in `WorldLoopPanel` (Swing surface + timer) and launches the Swing window.

- `src/Runtime/WorldLoopPanel.java`
  - Extends `JPanel` so Swing can supply a `Graphics2D` in `paintComponent`.
  - Owns the Swing `Timer` update loop and triggers repaint on the EDT.
  - Registers keyboard input and keeps focus.

## Orchestration Layer (Reusable Framework)

- `src/Orchestration/WorldAdmin.java`
  - Drives the flow: Start screen -> Config context -> Running world.
  - Uses `OverlayRenderer` and `Style` for UI overlays.
  - Routes keyboard input and handles reset transitions.

- `src/Orchestration/OverlayRenderer.java`, `src/Orchestration/Style.java`
  - Shared UI layout, colors, fonts, and overlay rendering helpers.

- `src/Orchestration/WorldRenderer.java`
  - Draws the arena background and perimeter.

## PathApp (Runtime + Grid)

- `src/PathApp/PathfindingConfigKeys.java`
  - Config map keys used to build the pathfinding world.

- `src/PathApp/PathfindingWorld.java`
  - Consumes the config map and runs the A* simulation.
  - Drives stepping, HUD updates, and completion summary.
  - Uses `PathfindingGridController` for grid edits and cursor movement.

- `src/PathApp/GridRenderer.java`
  - Draws terrain, grid lines, overlays, and the final path.

- `src/PathApp/HudRenderer.java`
  - Legacy HUD renderer (unused; retained for reference).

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
       -> WorldAdmin(Config: Start/Goal)
          -> SPACE confirm start X
          -> SPACE confirm start Y
          -> SPACE confirm goal X
          -> SPACE confirm goal Y
          -> SPACE confirm start/goal
       -> WorldAdmin(Config: Terrain)
          -> SPACE confirm cell X
          -> SPACE confirm cell Y
          -> SPACE confirm terrain type
          -> SPACE confirm cell
          -> (repeat as needed)
          -> SPACE with empty Cell X -> final confirm
       -> WorldAdmin(Config: Batch prompt)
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

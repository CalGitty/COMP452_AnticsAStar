package Pathfinding;

// SearchStatus tracks the current state of a pathfinding run.
// PathfindingWorld and UI components use it to drive overlays and flow.
public enum SearchStatus
{
    IDLE,
    RUNNING,
    FOUND,
    NO_PATH
}


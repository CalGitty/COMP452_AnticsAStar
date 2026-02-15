package Pathfinding;

// SearchStatus tracks the current state of a pathfinding run.
// PathfindingWorld uses it to trigger audio and completion UI.
public enum SearchStatus
{
    IDLE,
    RUNNING,
    FOUND,
    NO_PATH
}


package Pathfinding;

// StepResult captures the outcome of a single A* step.
// It reports the current status and whether a step advanced.
public class StepResult
{
    private final SearchStatus status;
    private final boolean advanced;
    private final GridCell current;

    // Construct the step result.
    public StepResult(SearchStatus status, boolean advanced, GridCell current)
    {
        this.status = status;
        this.advanced = advanced;
        this.current = current;
    }

    // Return the search status after the step.
    public SearchStatus getStatus()
    {
        return status;
    }

    // Return whether the step advanced the search.
    public boolean didAdvance()
    {
        return advanced;
    }

    // Return the current expanded cell (if any).
    public GridCell getCurrent()
    {
        return current;
    }
}

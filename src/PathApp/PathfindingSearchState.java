package PathApp;

import Pathfinding.SearchStatus;

// PathfindingSearchState tracks search timing and status transitions.
// PathfindingWorld uses it to drive HUD updates and completion flow.
public class PathfindingSearchState
{
    private long searchStartNs;
    private Long searchEndNs;
    private SearchStatus lastStatus = SearchStatus.IDLE;

    // Begin a new search timing window.
    public void beginSearch()
    {
        searchStartNs = System.nanoTime();
        searchEndNs = null;
    }

    // Mark the search as complete to freeze the elapsed time.
    public void markComplete()
    {
        // Check to see if searchEndNs == null.
        if (searchEndNs == null)
            {
            // Outcome: handle when searchEndNs == null is true.
                searchEndNs = System.nanoTime();
            }
    }

    // Return elapsed time in milliseconds since the search began.
    public double getElapsedMs()
    {
        // Check to see if searchStartNs == 0L.
        if (searchStartNs == 0L)
            {
            // Outcome: handle when searchStartNs == 0L is true.
                return 0.0;
            }
        long end = searchEndNs != null ? searchEndNs : System.nanoTime();
        return (end - searchStartNs) / 1_000_000.0;
    }

    // Return the last status observed for the search.
    public SearchStatus getLastStatus()
    {
        return lastStatus;
    }

    // Update the last observed status.
    public void setLastStatus(SearchStatus status)
    {
        // Check to see if status == null.
        if (status == null)
            {
            // Outcome: handle when status == null is true.
                return;
            }
        lastStatus = status;
    }
}

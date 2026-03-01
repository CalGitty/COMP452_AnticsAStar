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
        if (searchEndNs == null)
            {
                searchEndNs = System.nanoTime();
            }
    }

    // Return elapsed time in milliseconds since the search began.
    public double getElapsedMs()
    {
        if (searchStartNs == 0L)
            {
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
        if (status == null)
            {
                return;
            }
        lastStatus = status;
    }
}


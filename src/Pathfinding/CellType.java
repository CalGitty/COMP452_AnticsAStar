package Pathfinding;

// CellType defines the minimal cost + blocking data required by pathfinding.
// GridCell and GridRenderer use it to determine traversal and visuals.
public interface CellType
{
    // Return the traversal cost for this cell type.
    int getCost();
    // Return whether this cell type blocks path traversal.
    boolean isBlocked();
}


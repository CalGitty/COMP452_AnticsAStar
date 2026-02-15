package Pathfinding;
// GridCell stores a cell's grid coordinates and type metadata.
// GridMap and AStarSearch use it to track terrain and costs.

public class GridCell
{
    public final int x;
    public final int y;
    private CellType type;

    // Construct the grid cell.
    public GridCell(int x, int y, CellType type)
    {
        this.x = x;
        this.y = y;
        this.type = type == null ? TerrainType.OPEN : type;
    }

    // Return the type.
    public CellType getType()
    {
        return type;
    }

    // Update the type.
    public void setType(CellType type)
    {
        this.type = type == null ? TerrainType.OPEN : type;
    }

    // Return the cost.
    public int getCost()
    {
        return type.getCost();
    }

    // Return whether blocked.
    public boolean isBlocked()
    {
        return type.isBlocked();
    }
}

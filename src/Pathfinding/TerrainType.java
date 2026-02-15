package Pathfinding;

// TerrainType describes the traversable cost of a grid cell.
// It maps to CellType values used by search logic and rendering.
public enum TerrainType implements CellType
{
    OPEN(1, false),
    GRASSLAND(3, false),
    SWAMPLAND(4, false),
    OBSTACLE(Integer.MAX_VALUE, true);

    private final int cost;
    private final boolean blocked;

    // Configure a terrain entry with cost and passability.
    TerrainType(int cost, boolean blocked)
    {
        this.cost = cost;
        this.blocked = blocked;
    }
    // Return the movement cost for this terrain.
    public int getCost()
    {
        return cost;
    }
    // Return whether this terrain blocks movement.
    public boolean isBlocked()
    {
        return blocked;
    }
}


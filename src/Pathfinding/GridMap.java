package Pathfinding;

// GridMap stores terrain types for a 2D grid.
// PathfindingWorld and config screens mutate it while searching.
public class GridMap
{
    private final int width;
    private final int height;
    private final GridCell[][] cells;

    // Build a grid with the provided dimensions and default terrain.
    public GridMap(int width, int height)
    {
        this.width = Math.max(1, width);
        this.height = Math.max(1, height);
        this.cells = new GridCell[this.width][this.height];
        // Initialize all cells to open terrain.
        for (int x = 0; x < this.width; x++)
            {
                for (int y = 0; y < this.height; y++)
                    {
                        cells[x][y] = new GridCell(x, y, TerrainType.OPEN);
                    }
            }
    }

    // Check whether a position is inside the grid.
    public boolean inBounds(int x, int y)
    {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    // Check whether a position is inside the grid.
    public boolean inBounds(GridPos pos)
    {
        // Check to see if pos == null.
        if (pos == null)
           {
            // Outcome: handle when pos == null is true.
                return false;
            }
        return inBounds(pos.x, pos.y);
    }

    // Get the cell at a grid location.
    public GridCell getCell(int x, int y)
    {
        // Check to see if !inBounds(x, y).
        if (!inBounds(x, y))
            {
            // Outcome: handle when !inBounds(x, y) is true.
                return null;
            }
        return cells[x][y];
    }

    // Get the cell at a grid location.
    public GridCell getCell(GridPos pos)
    {
        // Check to see if pos == null.
        if (pos == null)
            {
            // Outcome: handle when pos == null is true.
                return null;
            }
        return getCell(pos.x, pos.y);
    }

    // Get the terrain at a grid location.
    public CellType getTerrain(int x, int y)
    {
        GridCell cell = getCell(x, y);
        // Check to see if cell == null.
        if (cell == null)
            {
            // Outcome: handle when cell == null is true.
                return TerrainType.OBSTACLE;
            }
        return cell.getType();
    }

    // Get the terrain at a grid location.
    public CellType getTerrain(GridPos pos)
    {
        // Check to see if pos == null.
        if (pos == null)
            {
            // Outcome: handle when pos == null is true.
                return TerrainType.OBSTACLE;
            }
        return getTerrain(pos.x, pos.y);
    }
    // Set the terrain at a grid location.
    public void setTerrain(int x, int y, CellType type)
    {
        GridCell cell = getCell(x, y);
        // Check to see if cell == null.
        if (cell == null)
            {
            // Outcome: handle when cell == null is true.
               return;

            }
        cell.setType(type);
    }

    // Set the terrain at a grid location.
    public void setTerrain(GridPos pos, CellType type)
    {
        // Check to see if pos == null.
        if (pos == null)
            {
            // Outcome: handle when pos == null is true.
                return;
            }
        setTerrain(pos.x, pos.y, type);
    }

    // Return whether a cell blocks movement.
    public boolean isBlocked(int x, int y)
    {
        return getTerrain(x, y).isBlocked();
    }

    // Return whether a cell blocks movement.
    public boolean isBlocked(GridPos pos)
    {
        return getTerrain(pos).isBlocked();
    }
    // Return the traversal cost for a cell.
    public int getCost(int x, int y)
    {
        return getTerrain(x, y).getCost();
    }

    // Return the traversal cost for a cell.
    public int getCost(GridPos pos)
    {
        return getTerrain(pos).getCost();
    }

    // Grid width accessor.
    public int getWidth()
    {
        return width;
    }

    // Grid height accessor.
    public int getHeight()
    {
        return height;
    }
}


package PathApp;

import Pathfinding.CellType;
import Pathfinding.GridMap;
import Pathfinding.GridPos;
import Pathfinding.TerrainType;

// PathfindingGridController manages grid edits, start/goal placement, and current position movement.
// It centralizes grid mutation logic so the world can focus on orchestration and rendering.
public class PathfindingGridController
{
    private GridMap grid;
    private GridPos start;
    private GridPos goal;
    private GridPos currentPosition;

    // Construct a controller bound to the provided grid.
    public PathfindingGridController(GridMap grid)
    {
        this.grid = grid;
    }

    // Update the active grid reference.
    public void setGrid(GridMap grid)
    {
        this.grid = grid;
    }

    // Return the active grid reference.
    // Output: the current GridMap instance.
    public GridMap getGrid()
    {
        return grid;
    }

    // Return the current start position.
    // Output: the start GridPos or null if not set.
    public GridPos getStart()
    {
        return start;
    }

    // Return the current goal position.
    // Output: the goal GridPos or null if not set.
    public GridPos getGoal()
    {
        return goal;
    }

    // Return the current position.
    // Output: the current position GridPos or null if not set.
    public GridPos getCurrentPosition()
    {
        return currentPosition;
    }

    // Set up initial positions for a new or loaded grid.
    public void configureInitialPositions(GridPos requestedStart, GridPos requestedGoal)
    {
        // Check to see if the grid is missing.
        if (grid == null)
            {
            // Outcome: handle when grid == null is true.
                return;
            }
        
        start = getValidPosition(requestedStart, 0, 0);
        goal = getValidPosition(requestedGoal, grid.getWidth() - 1, grid.getHeight() - 1);
        
        // Check to see if start and goal collide on a non-trivial grid.
        if (start.equals(goal) && (grid.getWidth() > 1 || grid.getHeight() > 1))
            {
            // Outcome: handle when start.equals(goal) && (grid.getWidth() > 1 || grid.getHeight() > 1) is true.
                goal = getAlternateGoal(start);
            }
        grid.setTerrain(start, TerrainType.OPEN);
        grid.setTerrain(goal, TerrainType.OPEN);
        currentPosition = new GridPos(start.x, start.y);
    }

    // Randomize the grid, start/goal, and current position for batch runs.
    public void applyRandomBatchConfig(int defaultGridSize)
    {
        // Compute grid size from the current grid or a default.
        int width = grid != null ? grid.getWidth() : defaultGridSize;
        int height = grid != null ? grid.getHeight() : defaultGridSize;
        grid = new GridMap(width, height);
        GridPos[] pair = RandomGridGenerator.generateRandomStartGoal(grid);
        start = pair[0];
        goal = pair[1];
        grid.setTerrain(start, TerrainType.OPEN);
        grid.setTerrain(goal, TerrainType.OPEN);
        RandomGridGenerator.generateRandomTerrain(grid, start, goal);
        currentPosition = new GridPos(start.x, start.y);
    }

    // Move the current position by a delta, clamped to grid bounds.
    // Output: true when the current position moves, false when blocked.
    public boolean moveCurrentPosition(int dx, int dy)
    {
// Check to see if the grid or current position is missing.
        if (grid == null || currentPosition == null)
            {
            // Outcome: handle when grid == null || currentPosition == null is true.
                return false;
            }
        // Compute next current position coordinates.
        int nx = currentPosition.x + dx;
        int ny = currentPosition.y + dy;
// Check to see if the new position is out of bounds.
        if (!grid.inBounds(nx, ny))
            {
            // Outcome: handle when !grid.inBounds(nx, ny) is true.
                return false;
            }
        currentPosition = new GridPos(nx, ny);
        return true;
    }

    // Update the start position and open its cell.
    // Output: true when the start position is updated.
    public boolean setStart(GridPos pos)
    {
// Check to see if the grid or position is missing.
        if (grid == null || pos == null)
            {
            // Outcome: handle when grid == null || pos == null is true.
                return false;
            }
        grid.setTerrain(pos, TerrainType.OPEN);
        start = pos;
        return true;
    }

    // Update the goal position and open its cell.
    // Output: true when the goal position is updated.
    public boolean setGoal(GridPos pos)
    {
// Check to see if the grid or position is missing.
        if (grid == null || pos == null)
            {
            // Outcome: handle when grid == null || pos == null is true.
                return false;
            }
        grid.setTerrain(pos, TerrainType.OPEN);
        goal = pos;
        return true;
    }

    // Toggle obstacle at the given grid position.
    // Output: true when the terrain is changed.
    public boolean toggleObstacle(GridPos pos)
    {
// Check to see if the grid/position is invalid or protected.
        if (grid == null || pos == null || pos.equals(start) || pos.equals(goal))
            {
            // Outcome: handle when grid == null || pos == null || pos.equals(start) || pos.equals(goal) is true.
                return false;
            }
        CellType current = grid.getTerrain(pos);
// Check to see if the cell is currently an obstacle.
        if (current == TerrainType.OBSTACLE)
            {
            // Outcome: handle when current == TerrainType.OBSTACLE is true.
                grid.setTerrain(pos, TerrainType.OPEN);
            }
        // Check for the backup condition.
        else
            {
            // Outcome: handle when previous conditions are false.
                grid.setTerrain(pos, TerrainType.OBSTACLE);
            }
        return true;
    }

    // Set the terrain at a location, avoiding start/goal overrides.
    // Output: true when the terrain is applied.
    public boolean setTerrain(GridPos pos, TerrainType terrain)
    {
// Check to see if inputs are invalid.
        if (grid == null || pos == null || terrain == null)
            {
            // Outcome: handle when grid == null || pos == null || terrain == null is true.
                return false;
            }
// Check to see if the position is protected (start/goal).
        if (pos.equals(start) || pos.equals(goal))
            {
            // Outcome: handle when pos.equals(start) || pos.equals(goal) is true.
                grid.setTerrain(pos, TerrainType.OPEN);
            }
        // Check for the backup condition.
        else
            {
            // Outcome: handle when previous conditions are false.
                grid.setTerrain(pos, terrain);
            }
        return true;
    }

    // Get a position that is valid for the grid, falling back to the provided coordinates.
    // Output: a valid GridPos inside the grid.
    private GridPos getValidPosition(GridPos pos, int backupX, int backupY)
    {
// Check to see if the grid is missing.
        if (grid == null)
            {
            // Outcome: handle when grid == null is true.
                return pos;
            }
// Check to see if the provided position is already valid.
        if (pos != null && grid.inBounds(pos))
            {
            // Outcome: handle when pos != null && grid.inBounds(pos) is true.
                return pos;
            }
        // Compute a clamped backup position.
        int x = clamp(backupX, 0, grid.getWidth() - 1);
        int y = clamp(backupY, 0, grid.getHeight() - 1);
        return new GridPos(x, y);
    }

    // Get a backup goal on the far edge of the grid.
    // Output: a goal position that differs from the start when possible.
    private GridPos getAlternateGoal(GridPos base)
    {
// Check to see if the grid or base position is missing.
        if (grid == null || base == null)
            {
            // Outcome: handle when grid == null || base == null is true.
                return base;
            }
        // Compute the far-edge coordinates.
        int altX = base.x == grid.getWidth() - 1 ? 0 : grid.getWidth() - 1;
        int altY = base.y == grid.getHeight() - 1 ? 0 : grid.getHeight() - 1;
// Check to see if the alternate coordinate is valid and different.
        if (grid.inBounds(altX, altY) && (altX != base.x || altY != base.y))
            {
            // Outcome: handle when grid.inBounds(altX, altY) && (altX != base.x || altY != base.y) is true.
                return new GridPos(altX, altY);
            }
        return base;
    }

    // Clamp a value between min and max.
    // Output: the clamped integer.
    private int clamp(int value, int min, int max)
    {
// Check to see if the range is inverted.
        if (max < min)
            {
            // Outcome: handle when max < min is true.
                return min;
            }
        return Math.max(min, Math.min(max, value));
    }
}

package PathApp;

import java.awt.Dimension;
import java.util.Random;
import Pathfinding.GridMap;
import Pathfinding.GridPos;
import Pathfinding.TerrainType;

// RandomGridGenerator produces randomized grid sizes, start/goal positions, and terrain layouts.
// It is used by PathfindingGridController and configuration flows to create varied test cases.
public final class RandomGridGenerator
{

    //private static final double PROB_OPEN = 0.6;
    private static final double PROB_GRASS = 0.2;
    private static final double PROB_SWAMP = 0.15;
    private static final double PROB_OBSTACLE = 0.05;

    // Shared random number generator for deterministic sampling.
    private static final Random RNG = new Random();
    // Hide the constructor to enforce static usage.
    private RandomGridGenerator()
    {
    }

    // Generate a random square-ish grid size between the provided bounds.
    // Output: a Dimension with width and height within the clamped bounds.
    public static Dimension generateRandomGridSize(int minSize, int maxSize)
    {
        // Compute clamped bounds to avoid invalid ranges.
        int min = Math.max(1, minSize);
        int max = Math.max(min, maxSize);
        int width = randomBetween(min, max);
        int height = randomBetween(min, max);
        return new Dimension(width, height);
    }

    // Randomize terrain types for every non-reserved cell.
    public static void generateRandomTerrain(GridMap grid, GridPos start, GridPos goal)
    {
// Check to see if the grid is missing.
       if (grid == null)
            {
           // Outcome: handle when grid == null is true.
                return;
            }
          
            for (int x = 0; x < grid.getWidth(); x++)
                {
                    for (int y = 0; y < grid.getHeight(); y++)
                        {
                            // Check to see if this cell is reserved for start/goal.
                            if (isReservedCell(x, y, start, goal))
                                {
                                // (x, y, start, goal) is true sets the terrain to open. 
                                    grid.setTerrain(x, y, TerrainType.OPEN);
                                    continue;
                            }
                            grid.setTerrain(x, y, pickTerrain());
                        }
                }
    }

    // Generate random start and goal positions inside the grid.
    // Output: a GridPos array with two entries (start, goal).
    public static GridPos[] generateRandomStartGoal(GridMap grid)
    {
// Check to see if the grid is missing.
        if (grid == null)
            {
            // Outcome: handle when grid == null is true.
                return new GridPos[] { new GridPos(0, 0), new GridPos(0, 0) };
           }
        int width = grid.getWidth();
        int height = grid.getHeight();
        // Compute random positions within bounds.
        int startX = randomBetween(0, Math.max(0, width - 1));
        int startY = randomBetween(0, Math.max(0, height - 1));
        int goalX = randomBetween(0, Math.max(0, width - 1));
        int goalY = randomBetween(0, Math.max(0, height - 1));

// Check to see if the grid has more than one cell.
        if (width * height > 1)
            {
            // Outcome: handle when width * height > 1 is true.
                int guard = 0;
                while (goalX == startX && goalY == startY && guard < 20)
                    {
                        goalX = randomBetween(0, Math.max(0, width - 1));
                        goalY = randomBetween(0, Math.max(0, height - 1));
                        guard++;
                   }
// Check to see if the guard loop failed to separate start/goal.
                if (goalX == startX && goalY == startY)
                    {
                    // Outcome: handle when goalX == startX && goalY == startY is true.
                         goalX = (startX + 1) % width;
                    }
            }

        return new GridPos[]
        {
            new GridPos(startX, startY),
            new GridPos(goalX, goalY)
        };
    }

    // Check whether a cell is reserved for the start or goal.
    // Output: true when the coordinates match start or goal.
    private static boolean isReservedCell(int x, int y, GridPos start, GridPos goal)
 
    {
// Check to see if the start position matches this cell.
        if (start != null && start.x == x && start.y == y)
            {
            // Outcome: handle when start != null && start.x == x && start.y == y is true.
                return true;
            }
// Check to see if the goal position matches this cell.
        if (goal != null && goal.x == x && goal.y == y)
            {
            // Outcome: handle when goal != null && goal.x == x && goal.y == y is true.
                return true;
            }
        return false;
    }

    // Pick a terrain type based on weighted probabilities.
    // Output: a TerrainType sampled by the configured probabilities.

    private static TerrainType pickTerrain()
    {
        double roll = RNG.nextDouble();
// Check to see if the roll falls into obstacle probability.
        if (roll < PROB_OBSTACLE)
            {
            // Outcome: handle when roll < PROB_OBSTACLE is true.
                return TerrainType.OBSTACLE;
            }

        roll -= PROB_OBSTACLE;
// Check to see if the roll falls into swamp probability.
        if (roll < PROB_SWAMP)
            {
            // Outcome: handle when roll < PROB_SWAMP is true.
                return TerrainType.SWAMPLAND;
            }

        roll -= PROB_SWAMP;
// Check to see if the roll falls into grass probability.
        if (roll < PROB_GRASS)
            {
            // Outcome: handle when roll < PROB_GRASS is true.
                return TerrainType.GRASSLAND;
            }
        return TerrainType.OPEN;
    }

    // Return a random integer within the inclusive range.
    // Output: a value between min and max, inclusive.
    private static int randomBetween(int min, int max)
    {
// Check to see if the range is invalid or collapsed.
        if (max <= min)
            {
            // Outcome: handle when max <= min is true.
                return min;
            }
        return RNG.nextInt(max - min + 1) + min;
    }

}


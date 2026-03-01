package Pathfinding;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import Orchestration.AudioAssistant;
import Orchestration.AudioManager;
// AStarSearch implements a step-driven A* search for grid maps.
// PathfindingWorld and renderers query it for progress, open sets, and results.
public class AStarSearch
{
    private static final int[] DX = { 1, -1, 0, 0 };
    private static final int[] DY = { 0, 0, 1, -1 };
    private GridMap grid;
    private GridCell start;
    private GridCell goal;
    private SearchStatus status = SearchStatus.IDLE;
    private GridCell current;
    private AudioManager audio;
    private static final long SFX_BLOCKED_COOLDOWN_MS = 200;
    private static final long SFX_BETTER_COOLDOWN_MS = 120;
    private static final long SFX_RECORD_COOLDOWN_MS = 300;
    private final Map<String, Long> sfxLastPlay = new HashMap<>();
    private int stepCount = 0;
    private int closedCount = 0;
    private String[] lastExpansionLines = new String[0];
    private final PriorityQueue<NodeRecord> openSet;
    private boolean[][] inOpen;
    private boolean[][] closed;
    private double[][] gScore;
    private GridCell[][] cameFrom;
    // Construct the A* search.
    public AStarSearch()
    {
        openSet = new PriorityQueue<>();
    }
    // Update the audio manager.
    public void setAudioManager(AudioManager audio)
    {
        this.audio = audio;
    }
    // Begin a new search with the provided start, goal, and grid.
    public void start(GridCell start, GridCell goal, GridMap grid)
    {
        this.grid = grid;
        this.start = start;
        this.goal = goal;
        this.current = null;
        openSet.clear();
        stepCount = 0;
        closedCount = 0;
        lastExpansionLines = new String[] { "Waiting to start..." };
        if (grid == null || start == null || goal == null)
            {
             status = SearchStatus.NO_PATH;
                return;
            }
        ensureArrays(grid);
        resetArrays();
        if (!grid.inBounds(start.x, start.y) || !grid.inBounds(goal.x, goal.y))
            {
                status = SearchStatus.NO_PATH;
                return;
            }
        if (grid.isBlocked(start.x, start.y) || grid.isBlocked(goal.x, goal.y))
            {
                status = SearchStatus.NO_PATH;
                return;
            }
        gScore[start.x][start.y] = 0.0;
        double fScore = heuristic(start, goal);
        openSet.add(new NodeRecord(start, 0.0, fScore));
        inOpen[start.x][start.y] = true;
        status = SearchStatus.RUNNING;
    }
    // Reset the search state without changing the grid reference.
    public void reset()
    {
        openSet.clear();
        current = null;
        status = SearchStatus.IDLE;
        stepCount = 0;
        closedCount = 0;
        lastExpansionLines = new String[] { "Waiting to start..." };
        if (grid != null)
            {
                ensureArrays(grid);
                resetArrays();
            }
    }
    // Perform one A* expansion step.
    public StepResult step()
    {
        if (status != SearchStatus.RUNNING)
            {
                return new StepResult(status, false, current);
            }
        NodeRecord record = pollNextRecord();
        if (record == null)
            {
                status = SearchStatus.NO_PATH;
                lastExpansionLines = new String[]
                {
                    "Step " + stepCount + ": open set empty",
                    "Status: NO PATH"
                };
                return new StepResult(status, true, current);
            }
       current = record.pos;
        inOpen[current.x][current.y] = false;
        closed[current.x][current.y] = true;
        closedCount++;
        stepCount++;
        // Stop when the goal is dequeued (expanded), not when first discovered.
        if (current.equals(goal))
            {
                status = SearchStatus.FOUND;
                lastExpansionLines = new String[]
                {
                    "Step " + stepCount + ": goal reached",
                    "Current: (" + current.x + "," + current.y + ")",
                    "Status: FOUND"
                };
                return new StepResult(status, true, current);
            }
        int blockedCount = 0;
        int outOfBoundsCount = 0;
        int closedSkipCount = 0;
        int updatedCount = 0;
        for (int i = 0; i < DX.length; i++)
            {
                int nx = current.x + DX[i];
                int ny = current.y + DY[i];
                if (!grid.inBounds(nx, ny))
                    {
                        outOfBoundsCount++;
                        playSfxBlocked();
                        continue;
                    }
                if (grid.isBlocked(nx, ny))
                    {
                        blockedCount++;
                        playSfxBlocked();
                        continue;
                    }
                if (closed[nx][ny])
                    {
                        closedSkipCount++;
                        continue;
                    }
                double tentativeG = gScore[current.x][current.y] + grid.getCost(nx, ny);
                if (tentativeG < gScore[nx][ny])
                    {
                        GridCell neighbor = grid.getCell(nx, ny);
                        if (neighbor == null)
                            {
                                continue;
                            }
                        cameFrom[nx][ny] = current;
                        gScore[nx][ny] = tentativeG;
                        double fScore = tentativeG + heuristic(neighbor, goal);
                        openSet.add(new NodeRecord(neighbor, tentativeG, fScore));
                        inOpen[nx][ny] = true;
                        updatedCount++;
                        playSfxBetter();
                    }
            }
        lastExpansionLines = new String[]
        {
            "Step " + stepCount + " | Open: " + openSet.size() + " Closed: " + closedCount,
            "Current: (" + current.x + "," + current.y + ") g=" + String.format("%.0f", record.g),
            "Updated: " + updatedCount + " Blocked: " + blockedCount + " OOB: " + outOfBoundsCount,
            "Closed skips: " + closedSkipCount
        };
        return new StepResult(status, true, current);
    }
    // Pop the next valid node record using lazy updates.
    private NodeRecord pollNextRecord()
    {
        while (!openSet.isEmpty())
            {
                NodeRecord record = openSet.poll();
                GridCell pos = record.pos;
                if (closed[pos.x][pos.y])
                    {
                        continue;
                    }
                if (record.g > gScore[pos.x][pos.y])
                    {
                        continue;
                    }
                playSfxRecord();
                return record;
            }
        return null;
    }
    // Ensure backing arrays match the grid size.
    private void ensureArrays(GridMap grid)
    {
        if (grid == null)
            {
                return;
            }
        int w = grid.getWidth();
        int h = grid.getHeight();
        if (gScore == null || gScore.length != w || gScore[0].length != h)
            {
                gScore = new double[w][h];
                inOpen = new boolean[w][h];
                closed = new boolean[w][h];
                cameFrom = new GridCell[w][h];
            }
    }
    // Reset array contents for a new search.
    private void resetArrays()
    {
        for (int x = 0; x < gScore.length; x++)
            {
                for (int y = 0; y < gScore[0].length; y++)
                    {
                        gScore[x][y] = Double.POSITIVE_INFINITY;
                        inOpen[x][y] = false;
                        closed[x][y] = false;
                        cameFrom[x][y] = null;
                    }
            }
    }
    // Manhattan heuristic using the minimum terrain cost.
    // Assumes OPEN is the lowest-cost terrain; update if a cheaper type is added.
    private double heuristic(GridCell a, GridCell b)
    {
        int dx = Math.abs(a.x - b.x);
        int dy = Math.abs(a.y - b.y);
        return (dx + dy) * TerrainType.OPEN.getCost();
    }
    // Reconstruct the final path when the goal is found.
    public List<GridCell> getPath()
    {
        if (status != SearchStatus.FOUND || goal == null)
            {
                return Collections.emptyList();
            }
        List<GridCell> path = new ArrayList<>();
        GridCell step = goal;
        while (step != null)
            {
                path.add(step);
                step = cameFrom[step.x][step.y];
            }
        Collections.reverse(path);
        return path;
    }
    // Search status accessor.
    public SearchStatus getStatus()
    {
        return status;
    }
    // Current node accessor.
    public GridCell getCurrent()
    {
        return current;
    }
    // Check if a node is in the open set.
    public boolean isInOpen(int x, int y)
    {
        if (grid == null || inOpen == null || !grid.inBounds(x, y))
            {
                return false;
            }
        return inOpen[x][y];
    }
    // Check if a node is in the closed set.
    public boolean isClosed(int x, int y)
    {
        if (grid == null || closed == null || !grid.inBounds(x, y))
            {
                return false;
            }
        return closed[x][y];
    }
    // Get the stored g-score for a node.
    public double getGScore(int x, int y)
    {
        if (grid == null || gScore == null || !grid.inBounds(x, y))
            {
                return Double.POSITIVE_INFINITY;
            }
        return gScore[x][y];
    }
    // Get the parent of a node from the current search tree.
    public GridCell getCameFrom(int x, int y)
    {
        if (grid == null || cameFrom == null || !grid.inBounds(x, y))
            {
                return null;
            }
        return cameFrom[x][y];
    }
    // Start node accessor.
    public GridCell getStart()
    {
        return start;
    }
    // Goal node accessor.
    public GridCell getGoal()
    {
        return goal;
    }
    // Return the last expansion lines.
    public String[] getLastExpansionLines()
    {
        return lastExpansionLines;
    }
    // Play the sfx blocked.
    private void playSfxBlocked()
    {
        playSfxThrottled("player_hit.wav", SFX_BLOCKED_COOLDOWN_MS);
    }
    // Play the sfx better.
    private void playSfxBetter()
    {
        playSfxThrottled("power_up.wav", SFX_BETTER_COOLDOWN_MS);
    }
    // Play the sfx record.
    private void playSfxRecord()
    {
        playSfxThrottled("relax.wav", SFX_RECORD_COOLDOWN_MS);
    }

    // Play the sfx throttled.
    private void playSfxThrottled(String filename, long cooldownMs)
    {
        if (audio == null || filename == null || cooldownMs < 0)
            {
                return;
            }
        long now = System.currentTimeMillis();
        Long last = sfxLastPlay.get(filename);
        if (last != null && now - last < cooldownMs)
            {
                return;
            }
        sfxLastPlay.put(filename, now);
        AudioAssistant.playSfx(audio.getNextSfxClip(filename));
    }
    // Internal record used by the open set.
    private static class NodeRecord implements Comparable<NodeRecord>
    {
        public final GridCell pos;
        public final double g;
        public final double f;
        // Run the node record.
        public NodeRecord(GridCell pos, double g, double f)
        {
            this.pos = pos;
            this.g = g;
            this.f = f;
        }
        // Compare this instance to the other value.
        @Override
        public int compareTo(NodeRecord other)
        {
            // PriorityQueue ordering: lowest f first, then lowest g.
            if (other == null)
                {
                    return -1;
                }
            int fCompare = Double.compare(this.f, other.f);
            if (fCompare != 0)
                {
                    return fCompare;
                }
            return Double.compare(this.g, other.g);
        }
    }
}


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
    // Construct the a star search.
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
        // Check to see if grid == null || start == null || goal == null.
        if (grid == null || start == null || goal == null)
            {
            // Outcome: handle when grid == null || start == null || goal == null is true.
             status = SearchStatus.NO_PATH;
                return;
            }
        ensureArrays(grid);
        resetArrays();
        // Check to see if !grid.inBounds(start.x, start.y) || !grid.inBounds(goal.x, goal.y).
        if (!grid.inBounds(start.x, start.y) || !grid.inBounds(goal.x, goal.y))
            {
            // Outcome: handle when !grid.inBounds(start.x, start.y) || !grid.inBounds(goal.x, goal.y) is true.
                status = SearchStatus.NO_PATH;
                return;
            }
        // Check to see if grid.isBlocked(start.x, start.y) || grid.isBlocked(goal.x, goal.y).
        if (grid.isBlocked(start.x, start.y) || grid.isBlocked(goal.x, goal.y))
            {
            // Outcome: handle when grid.isBlocked(start.x, start.y) || grid.isBlocked(goal.x, goal.y) is true.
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
        // Check to see if grid != null.
        if (grid != null)
            {
            // Outcome: handle when grid != null is true.
                ensureArrays(grid);
                resetArrays();
            }
    }
    // Perform one A* expansion step.
    public void step()
    {
        // Check to see if status != SearchStatus.RUNNING.
        if (status != SearchStatus.RUNNING)
            {
            // Outcome: handle when status != SearchStatus.RUNNING is true.
                return;
            }
        NodeRecord record = pollNextRecord();
        // Check to see if record == null.
        if (record == null)
            {
            // Outcome: handle when record == null is true.
                status = SearchStatus.NO_PATH;
                lastExpansionLines = new String[]
                {
                    "Step " + stepCount + ": open set empty",
                    "Status: NO PATH"
                };
                return;
            }
       current = record.pos;
        inOpen[current.x][current.y] = false;
        closed[current.x][current.y] = true;
        closedCount++;
        stepCount++;
        // Stop when the goal is dequeued (expanded), not when first discovered.
        // Check to see if current.equals(goal).
        if (current.equals(goal))
            {
            // Outcome: handle when current.equals(goal) is true.
                status = SearchStatus.FOUND;
                lastExpansionLines = new String[]
                {
                    "Step " + stepCount + ": goal reached",
                    "Current: (" + current.x + "," + current.y + ")",
                    "Status: FOUND"
                };
                return;
            }
        int blockedCount = 0;
        int outOfBoundsCount = 0;
        int closedSkipCount = 0;
        int updatedCount = 0;
        for (int i = 0; i < DX.length; i++)
            {
                int nx = current.x + DX[i];
                int ny = current.y + DY[i];
                // Check to see if !grid.inBounds(nx, ny).
                if (!grid.inBounds(nx, ny))
                    {
                    // Outcome: handle when !grid.inBounds(nx, ny) is true.
                        outOfBoundsCount++;
                        playSfxBlocked();
                        continue;
                    }
                // Check to see if grid.isBlocked(nx, ny).
                if (grid.isBlocked(nx, ny))
                    {
                    // Outcome: handle when grid.isBlocked(nx, ny) is true.
                        blockedCount++;
                        playSfxBlocked();
                        continue;
                    }
                // Check to see if closed[nx][ny].
                if (closed[nx][ny])
                    {
                    // Outcome: handle when closed[nx][ny] is true.
                        closedSkipCount++;
                        continue;
                    }
                double tentativeG = gScore[current.x][current.y] + grid.getCost(nx, ny);
                // Check to see if tentativeG < gScore[nx][ny].
                if (tentativeG < gScore[nx][ny])
                    {
                    // Outcome: handle when tentativeG < gScore[nx][ny] is true.
                        GridCell neighbor = grid.getCell(nx, ny);
                        // Check to see if neighbor == null.
                        if (neighbor == null)
                            {
                            // Outcome: handle when neighbor == null is true.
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
    }
    // Pop the next valid node record using lazy updates.
    private NodeRecord pollNextRecord()
    {
        while (!openSet.isEmpty())
            {
                NodeRecord record = openSet.poll();
                GridCell pos = record.pos;
                // Check to see if closed[pos.x][pos.y].
                if (closed[pos.x][pos.y])
                    {
                    // Outcome: handle when closed[pos.x][pos.y] is true.
                        continue;
                    }
                // Check to see if record.g > gScore[pos.x][pos.y].
                if (record.g > gScore[pos.x][pos.y])
                    {
                    // Outcome: handle when record.g > gScore[pos.x][pos.y] is true.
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
        // Check to see if grid == null.
        if (grid == null)
            {
            // Outcome: handle when grid == null is true.
                return;
            }
        int w = grid.getWidth();
        int h = grid.getHeight();
        // Check to see if gScore == null || gScore.length != w || gScore[0].length != h.
        if (gScore == null || gScore.length != w || gScore[0].length != h)
            {
            // Outcome: handle when gScore == null || gScore.length != w || gScore[0].length != h is true.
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
        // Check to see if status != SearchStatus.FOUND || goal == null.
        if (status != SearchStatus.FOUND || goal == null)
            {
            // Outcome: handle when status != SearchStatus.FOUND || goal == null is true.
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
        // Check to see if grid == null || inOpen == null || !grid.inBounds(x, y).
        if (grid == null || inOpen == null || !grid.inBounds(x, y))
            {
            // Outcome: handle when grid == null || inOpen == null || !grid.inBounds(x, y) is true.
                return false;
            }
        return inOpen[x][y];
    }
    // Check if a node is in the closed set.
    public boolean isClosed(int x, int y)
    {
        // Check to see if grid == null || closed == null || !grid.inBounds(x, y).
        if (grid == null || closed == null || !grid.inBounds(x, y))
            {
            // Outcome: handle when grid == null || closed == null || !grid.inBounds(x, y) is true.
                return false;
            }
        return closed[x][y];
    }
    // Get the stored g-score for a node.
    public double getGScore(int x, int y)
    {
        // Check to see if grid == null || gScore == null || !grid.inBounds(x, y).
        if (grid == null || gScore == null || !grid.inBounds(x, y))
            {
            // Outcome: handle when grid == null || gScore == null || !grid.inBounds(x, y) is true.
                return Double.POSITIVE_INFINITY;
            }
        return gScore[x][y];
    }
    // Get the parent of a node from the current search tree.
    public GridCell getCameFrom(int x, int y)
    {
        // Check to see if grid == null || cameFrom == null || !grid.inBounds(x, y).
        if (grid == null || cameFrom == null || !grid.inBounds(x, y))
            {
            // Outcome: handle when grid == null || cameFrom == null || !grid.inBounds(x, y) is true.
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
        // Check to see if audio == null || filename == null || cooldownMs < 0.
        if (audio == null || filename == null || cooldownMs < 0)
            {
            // Outcome: handle when audio == null || filename == null || cooldownMs < 0 is true.
                return;
            }
        long now = System.currentTimeMillis();
        Long last = sfxLastPlay.get(filename);
        // Check to see if last != null && now - last < cooldownMs.
        if (last != null && now - last < cooldownMs)
            {
            // Outcome: handle when last != null && now - last < cooldownMs is true.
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
            // Check to see if other == null.
            if (other == null)
                {
                // Outcome: handle when other == null is true.
                    return -1;
                }
            int fCompare = Double.compare(this.f, other.f);
            // Check to see if fCompare != 0.
            if (fCompare != 0)
                {
                // Outcome: handle when fCompare != 0 is true.
                    return fCompare;
                }
            return Double.compare(this.g, other.g);
        }
    }
}

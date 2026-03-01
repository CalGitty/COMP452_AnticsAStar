package PathApp;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Map;
import Orchestration.AgentRenderer;
import Orchestration.AssetManager;
import Orchestration.AudioManager;
import Orchestration.GameConfig;
import Orchestration.InputHandler;
import Orchestration.Style;
import Orchestration.World;
import Data.Vector2;
import Entity.Agent;
import Pathfinding.*;

// PathfindingWorld hosts a step-driven A* search on a grid.
// It coordinates input, search stepping, and rendering with PathApp helpers.
public class PathfindingWorld implements World, KeyListener, InputHandler
{
    private final AStarSearch search;
    private final PathfindingSearchState searchState;
    private final PathfindingGridController gridController;
    private final Agent agent;
    private final Style style;
    private final GridRenderer gridRenderer;
    private final HudRenderer hudRenderer;
    private final AgentRenderer agentRenderer;
    private final AssetManager assetManager;
    private final java.awt.image.BufferedImage[] agentFrames;

    private AudioManager audio;
    private int batchRemaining = 1;
    private boolean batchRandom = false;
    private boolean batchAwaitingAdvance = false;
    private int stepsPerTick = 1;
    private boolean running = false;
    private double agentFrameTimer;
    private int agentFrameIndex;

    // Construct the pathfinding world.
    public PathfindingWorld()
    {
        this(null, null);
    }

    // Construct the pathfinding world.
    public PathfindingWorld(Map<String, Object> config)
    {
        this(config, null);
    }

    // Construct the pathfinding world.
    public PathfindingWorld(Map<String, Object> config, AudioManager audio)
    {
        this.assetManager = new AssetManager();
        this.agent = new Agent(Vector2.zero());
        this.style = new Style();
        this.gridRenderer = new GridRenderer(GameConfig.PATHFINDING_CELL_SIZE, style);
        this.hudRenderer = new HudRenderer(GameConfig.PATHFINDING_HUD_LINE_COUNT);
        this.agentRenderer = new AgentRenderer(GameConfig.PATHFINDING_CELL_SIZE);

        GridMap configGrid = null;
        GridPos configStart = null;
        GridPos configGoal = null;
        Integer batchCount = null;
        Boolean batchRandomConfig = null;
        if (config != null)
            {
            // handle when config != null is true.
                Object gridObj = config.get(PathfindingConfigKeys.KEY_GRID);
                if (gridObj instanceof GridMap)
                    {
                    // handle when gridObj instanceof GridMap is true.
                        configGrid = (GridMap) gridObj;
                    }
                Object startObj = config.get(PathfindingConfigKeys.KEY_START);
                if (startObj instanceof GridPos)
                    {
                    // handle when startObj instanceof GridPos is true.
                        configStart = (GridPos) startObj;
                    }
                Object goalObj = config.get(PathfindingConfigKeys.KEY_GOAL);
                if (goalObj instanceof GridPos)
                    {
                    // handle when goalObj instanceof GridPos is true.
                        configGoal = (GridPos) goalObj;
                    }
                Object batchCountObj = config.get(PathfindingConfigKeys.KEY_BATCH_COUNT);
                if (batchCountObj instanceof Integer)
                    {
                    // handle when batchCountObj instanceof Integer is true.
                        batchCount = (Integer) batchCountObj;
                    }
                Object batchRandomObj = config.get(PathfindingConfigKeys.KEY_BATCH_RANDOM);
                if (batchRandomObj instanceof Boolean)
                    {
                    // handle when batchRandomObj instanceof Boolean is true.
                        batchRandomConfig = (Boolean) batchRandomObj;
                    }
            }

        int gridWidth = GameConfig.PATHFINDING_DEFAULT_GRID_SIZE;
        int gridHeight = GameConfig.PATHFINDING_DEFAULT_GRID_SIZE;
        if (configGrid == null)
            {
            // handle when configGrid == null is true.
                configGrid = new GridMap(gridWidth, gridHeight);
            }
        this.gridController = new PathfindingGridController(configGrid);

        this.search = new AStarSearch();
        this.searchState = new PathfindingSearchState();
        setAudioManager(audio);

        this.agentFrames = assetManager.loadPlayerFrames(GameConfig.PATHFINDING_PLAYER_FRAME_COUNT, 0);

        gridController.configureInitialPositions(configStart, configGoal);
        batchRemaining = batchCount != null ? Math.max(1, batchCount) : 1;
        batchRandom = batchRandomConfig != null && batchRandomConfig.booleanValue();
        if (batchRandom)
            {
            // handle when batchRandom is true.
                applyRandomBatchConfig();
            }

        setDefaultLayers();
        resetSearch();
        setRunning(true);
    }

    // Assign the audio manager so search events can trigger SFX.
    public void setAudioManager(AudioManager audio)
    {
        this.audio = audio;
        search.setAudioManager(audio);
        if (audio != null)
            {
            // handle when audio != null is true.
                audio.initializeSfxPool(GameConfig.PATHFINDING_SFX_FILES, GameConfig.PATHFINDING_SFX_POOL_SIZE);
            }
    }

    // Run the update.
    @Override
    public void update(double dt)
    {
        updateAgentAnimation(dt);
        if (!running || search.getStatus() != SearchStatus.RUNNING)
            {
            // handle when !running || search.getStatus() != SearchStatus.RUNNING is true.
                return;
            }
        stepSearch(dt);
    }

    void stepSearch(double dt)
    {
        SearchStatus status = search.getStatus();
        for (int i = 0; i < stepsPerTick; i++)
            {
                StepResult result = search.step();
                status = result.getStatus();
                if (status != SearchStatus.RUNNING)
                    {
                        break;
                    }
            }
        updateSearchStatus(status);
    }

    // Run the render.
    @Override
    public void render(Graphics2D g2)
    {
        if (g2 == null)
            {
            // handle when g2 == null is true.
                return;
            }
        GridMap grid = gridController.getGrid();
        if (grid == null)
            {
            // handle when grid == null is true.
                return;
            }
        GridPos start = gridController.getStart();
        GridPos goal = gridController.getGoal();
        gridRenderer.draw(g2, grid, search, start, goal);
        drawAgentOverlay(g2);

        Dimension viewport = getPreferredSize();
        int gridPixelWidth = grid.getWidth() * GameConfig.PATHFINDING_CELL_SIZE;
        SearchStatus status = search.getStatus();
        if (status == SearchStatus.RUNNING)
            {
            // handle when status == SearchStatus.RUNNING is true.
                String[] lines = search.getLastExpansionLines();
                hudRenderer.drawHud(g2, style, lines, gridPixelWidth, viewport);
                hudRenderer.drawLegend(g2, style, gridPixelWidth, viewport);
                return;
            }
        if (status == SearchStatus.FOUND || status == SearchStatus.NO_PATH)
            {
            // handle when status == SearchStatus.FOUND || status == SearchStatus.NO_PATH is true.
                double cost = Double.POSITIVE_INFINITY;
                if (goal != null)
                    {
                    // handle when goal != null is true.
                        cost = search.getGScore(goal.x, goal.y);
                    }
                double elapsedMs = searchState.getElapsedMs();
                String resetText = batchAwaitingAdvance
                    ? "Press R to reset. Press SPACE to run next batch."
                    : "Press R to reset.";
                hudRenderer.drawCompletionSummary(g2, style, viewport, status, cost, elapsedMs, resetText);
            }
    }

    // Return the preferred viewport size for the simulation.
    @Override
    public Dimension getPreferredSize()
    {
        GridMap grid = gridController.getGrid();
        int width = GameConfig.PATHFINDING_DEFAULT_GRID_SIZE;
        int height = GameConfig.PATHFINDING_DEFAULT_GRID_SIZE;
        if (grid != null)
            {
            // handle when grid != null is true.
                width = grid.getWidth();
                height = grid.getHeight();
            }
        int minWidth = GameConfig.PATHFINDING_MIN_VIEWPORT_WIDTH;
        int minHeight = GameConfig.PATHFINDING_MIN_VIEWPORT_HEIGHT;
        int pixelWidth = width * GameConfig.PATHFINDING_CELL_SIZE;
        int pixelHeight = height * GameConfig.PATHFINDING_CELL_SIZE;
        return new Dimension(Math.max(minWidth, pixelWidth), Math.max(minHeight, pixelHeight));
    }

    // Return the background color for the world.
    @Override
    public Color getBackgroundColor()
    {
        return style.panelBackgroundColor;
    }

    // Return the timer delay ms.
    @Override
    public int getTimerDelayMs()
    {
        return GameConfig.PATHFINDING_TIMER_DELAY_MS;
    }

    // Return the time step.
    @Override
    public double getTimeStep()
    {
        return GameConfig.PATHFINDING_TIME_STEP;
    }

    // Handle key pressed input for the running world.
    @Override
    public void keyPressed(KeyEvent e)
    {
        if (e == null)
            {
            // handle when e == null is true.
                return;
            }
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_LEFT)
            {
            // handle when code == KeyEvent.VK_LEFT is true.
                moveCurrentPosition(-1, 0);
                return;
            }
        if (code == KeyEvent.VK_RIGHT)
            {
            // handle when code == KeyEvent.VK_RIGHT is true.
                moveCurrentPosition(1, 0);
                return;
            }
        if (code == KeyEvent.VK_UP)
            {
            // handle when code == KeyEvent.VK_UP is true.
                moveCurrentPosition(0, -1);
                return;
            }
        if (code == KeyEvent.VK_DOWN)
            {
            // handle when code == KeyEvent.VK_DOWN is true.
                moveCurrentPosition(0, 1);
                return;
            }
        if (code == KeyEvent.VK_SPACE)
            {
            // handle when code == KeyEvent.VK_SPACE is true.
                handleStartOrConfirm();
                return;
            }
        if (code >= KeyEvent.VK_0 && code <= KeyEvent.VK_9)
            {
            // handle when code >= KeyEvent.VK_0 && code <= KeyEvent.VK_9 is true.
                handleNumberInput(code - KeyEvent.VK_0);
                return;
            }
        handleAdditionalKey(code);
    }

    // Run the key typed.
    @Override
    public void keyTyped(KeyEvent e)
    {
    }

    // Run the key released.
    @Override
    public void keyReleased(KeyEvent e)
    {
    }

    // Handle input for the world admin flow.
    @Override
    public boolean handleInput(KeyEvent e)
    {
        if (e == null)
            {
            // handle when e == null is true.
                return false;
            }
        if (e.getKeyCode() == KeyEvent.VK_R)
            {
            // handle when e.getKeyCode() == KeyEvent.VK_R is true.
                restartMusic();
                return true;
            }
        return false;
    }

    // Toggle search stepping on/off.
    public void setRunning(boolean running)
    {
        this.running = running;
    }

    // Return whether the search loop is running.
    public boolean isRunning()
    {
        return running;
    }

    // Adjust the number of A* steps per tick.
    public void setStepsPerTick(int stepsPerTick)
    {
        this.stepsPerTick = Math.max(1, stepsPerTick);
    }

    // Return the number of A* steps per tick.
    public int getStepsPerTick()
    {
        return stepsPerTick;
    }

    // Update the default layers.
    private void setDefaultLayers()
    {
        gridRenderer.setLayerVisibility(
            true,  // terrain
            true,  // grid lines
            true,  // open/closed
            true,  // parent pointers
            true,  // scores
            true,  // path
            true,  // current
            true  // start/goal
        );
    }

    // Update the completion layers.
    private void setCompletionLayers()
    {
        gridRenderer.setLayerVisibility(
            true,  // terrain
            false,  // grid lines
            false,  // open/closed
            false,  // parent pointers
            false,  // scores
            true,  // path
            false,  // current
            true  // start/goal
        );
    }

    // Reset the search state without clearing the grid.
    private void resetSearch()
    {
        setDefaultLayers();
        GridMap grid = gridController.getGrid();
        GridPos start = gridController.getStart();
        GridPos goal = gridController.getGoal();
        search.start(grid.getCell(start), grid.getCell(goal), grid);
        searchState.beginSearch();
        updateSearchStatus(search.getStatus());
    }

    // Reset the search and pause stepping.
    private void resetSearchAndStop()
    {
        resetSearch();
        setRunning(false);
    }

    // Update the start position and reset the search.
    public void setStart(GridPos pos)
    {
        if (gridController.setStart(pos))
            {
            // handle when gridController.setStart(pos) is true.
                resetSearchAndStop();
            }
    }

    // Update the goal position and reset the search.
    public void setGoal(GridPos pos)
    {
        if (gridController.setGoal(pos))
            {
            // handle when gridController.setGoal(pos) is true.
                resetSearchAndStop();
            }
    }

    // Toggle obstacle at the given grid position.
    public void toggleObstacle(GridPos pos)
    {
        if (gridController.toggleObstacle(pos))
            {
            // handle when gridController.toggleObstacle(pos) is true.
                resetSearchAndStop();
            }
    }

    // Restart the main loop music when returning to config.
    public void restartMusic()
    {
        if (audio != null)
            {
            // handle when audio != null is true.
                audio.loopMusic("main.wav");
            }
    }

    // Handle start/confirm input from the space bar.
    public void handleStartOrConfirm()
    {
        if (batchAwaitingAdvance)
            {
            // handle when batchAwaitingAdvance is true.
                advanceBatchRun();
                return;
            }
        if (search.getStatus() == SearchStatus.RUNNING)
            {
            // handle when search.getStatus() == SearchStatus.RUNNING is true.
                setRunning(!isRunning());
            }
        else if (search.getStatus() == SearchStatus.FOUND || search.getStatus() == SearchStatus.NO_PATH)
            {
            // handle when search.getStatus() == SearchStatus.FOUND || search.getStatus() == SearchStatus.NO_PATH is true.
                return;
            }
        // Check for the backup condition.
        else
            {
            // handle when previous conditions are false.
                resetSearch();
                setRunning(true);
            }
    }

    // Return the current position.
    public GridPos getCurrentPosition()
    {
        return gridController.getCurrentPosition();
    }

    // Move the current position by a delta, clamped to grid bounds.
    public void moveCurrentPosition(int dx, int dy)
    {
        gridController.moveCurrentPosition(dx, dy);
    }

    // Set the terrain at a location, avoiding start/goal overrides.
    public void setTerrain(GridPos pos, TerrainType terrain)
    {
        if (gridController.setTerrain(pos, terrain))
            {
            // handle when gridController.setTerrain(pos, terrain) is true.
                resetSearchAndStop();
            }
    }

    // Update the search status.
    private void updateSearchStatus(SearchStatus status)
    {
        SearchStatus activeStatus = status != null ? status : search.getStatus();
        if (activeStatus == searchState.getLastStatus())
            {
            // handle when activeStatus == searchState.getLastStatus() is true.
                return;
            }
        if (activeStatus == SearchStatus.FOUND)
            {
            // handle when activeStatus == SearchStatus.FOUND is true.
                markSearchComplete();
                if (audio != null)
                    {
                    // handle when audio != null is true.
                        audio.playMusicOnce("win.wav");
                    }
                setCompletionLayers();
            }
        else if (activeStatus == SearchStatus.NO_PATH)
            {
            // handle when activeStatus == SearchStatus.NO_PATH is true.
                markSearchComplete();
                if (audio != null)
                    {
                    // handle when audio != null is true.
                        audio.playMusicOnce("lose.wav");
                    }
            }
        else if (activeStatus == SearchStatus.RUNNING)
            {
            // handle when activeStatus == SearchStatus.RUNNING is true.
                if (audio != null)
                    {
                    // handle when audio != null is true.
                        audio.loopMusic("main.wav");
                    }
                setDefaultLayers();
            }
        searchState.setLastStatus(activeStatus);
        if (activeStatus == SearchStatus.FOUND || activeStatus == SearchStatus.NO_PATH)
            {
            // handle when activeStatus == SearchStatus.FOUND || activeStatus == SearchStatus.NO_PATH is true.
                handleBatchCompletion();
            }
    }

    // Run the mark search complete.
    private void markSearchComplete()
    {
        searchState.markComplete();
    }

    // Handle the batch completion.
    private void handleBatchCompletion()
    {
        if (batchRemaining <= 1)
            {
            // handle when batchRemaining <= 1 is true.
                return;
            }
        batchRemaining--;
        setRunning(false);
        batchAwaitingAdvance = true;
    }

    // Run the advance batch run.
    private void advanceBatchRun()
    {
        if (!batchAwaitingAdvance)
            {
            // handle when !batchAwaitingAdvance is true.
                return;
            }
        if (batchRandom)
            {
            // handle when batchRandom is true.
                applyRandomBatchConfig();
            }
        resetSearch();
        setRunning(true);
        batchAwaitingAdvance = false;
        if (audio != null)
            {
            // handle when audio != null is true.
                audio.loopMusic("main.wav");
            }
    }

    // Apply the random batch config.
    private void applyRandomBatchConfig()
    {
        gridController.applyRandomBatchConfig(GameConfig.PATHFINDING_DEFAULT_GRID_SIZE);
        setDefaultLayers();
    }

    // Update the active agent animation frame index.
    private void updateAgentAnimation(double dt)
    {
        if (agentFrames == null || agentFrames.length == 0)
            {
            // handle when agentFrames == null || agentFrames.length == 0 is true.
                return;
            }
        agentFrameTimer += dt;
        if (agentFrameTimer >= GameConfig.PATHFINDING_PLAYER_FRAME_DELAY_SEC)
            {
            // handle when agentFrameTimer >= GameConfig.PATHFINDING_PLAYER_FRAME_DELAY_SEC is true.
                agentFrameIndex = (agentFrameIndex + 1) % agentFrames.length;
                agentFrameTimer = 0.0;
            }
    }

    // Draw the search agent on the current cell.
    private void drawAgentOverlay(Graphics2D g2)
    {
        if (g2 == null)
            {
            // handle when g2 == null is true.
                return;
            }
        GridCell current = search.getCurrent();
        if (current == null)
            {
            // handle when current == null is true.
                return;
            }
        int cellSize = GameConfig.PATHFINDING_CELL_SIZE;
        // Compute the center of the current cell for sprite placement.
        double centerX = current.x * cellSize + cellSize / 2.0;
        double centerY = current.y * cellSize + cellSize / 2.0;
        Vector2 anchor = new Vector2(centerX, centerY);
        agent.getKinematic().state.position = anchor;
        agentRenderer.drawAgent(g2, agent, agentFrames, agentFrameIndex, cellSize);
    }

    // Handle number keys for terrain changes.
    private void handleNumberInput(int number)
    {
        GridPos currentPosition = getCurrentPosition();
        switch (number)
        {
            case 0 -> setTerrain(currentPosition, TerrainType.OPEN);
            case 1 -> setTerrain(currentPosition, TerrainType.OPEN);
            case 2 -> setTerrain(currentPosition, TerrainType.GRASSLAND);
            case 3 -> setTerrain(currentPosition, TerrainType.SWAMPLAND);
            default -> { }
        }
    }

    // Handle pathfinding-specific keys that are not part of the base input map.
    private void handleAdditionalKey(int code)
    {
        GridPos currentPosition = getCurrentPosition();
        if (code == KeyEvent.VK_G)
            {
            // handle when code == KeyEvent.VK_G is true.
                setGoal(currentPosition);
                return;
            }
        if (code == KeyEvent.VK_S)
            {
            // handle when code == KeyEvent.VK_S is true.
                setStart(currentPosition);
                return;
            }
        if (code == KeyEvent.VK_O)
            {
            // handle when code == KeyEvent.VK_O is true.
                toggleObstacle(currentPosition);
                return;
            }
        if (code == KeyEvent.VK_OPEN_BRACKET || code == KeyEvent.VK_MINUS)
            {
            // handle when code == KeyEvent.VK_OPEN_BRACKET || code == KeyEvent.VK_MINUS is true.
                setStepsPerTick(getStepsPerTick() - 1);
                return;
            }
        if (code == KeyEvent.VK_CLOSE_BRACKET || code == KeyEvent.VK_EQUALS)
            {
            // handle when code == KeyEvent.VK_CLOSE_BRACKET || code == KeyEvent.VK_EQUALS is true.
                setStepsPerTick(getStepsPerTick() + 1);
                return;
            }
    }
}


package PathApp;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.Map;
import Orchestration.*;
import Data.Vector2;
import Entity.Agent;
import Pathfinding.*;

// PathfindingWorld hosts a step-driven A* search on a grid.
// It coordinates input, search stepping, and rendering with PathApp helpers.
public class PathfindingWorld implements World
{
    private final AStarSearch search;
    private final OverlayRenderer overlayRenderer;
    private final Agent agent;
    private final Style style;
    private final PathfindingSearchState searchState;
    private final PathfindingGridController gridController;
  
    // private boolean finalViewLocked = false;
    private AudioManager audio;
    private final AssetManager assetManager;
    private final java.awt.image.BufferedImage[] agentFrames;
    private int agentFrameIndex = 0;
    private double agentFrameTimer = 0.0;
    private int batchRemaining = 1;
    private boolean batchRandom = false;
    private boolean batchAwaitingAdvance = false;
    private int stepsPerTick = 1;
    private boolean running = false;
  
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

        GridMap configGrid = null;
        GridPos configStart = null;
        GridPos configGoal = null;
        Integer batchCount = null;
        Boolean batchRandomConfig = null;
        // Check to see if config != null.
        if (config != null)
            {
            // handle when config != null is true.
                Object gridObj = config.get(PathfindingConfigKeys.KEY_GRID);
                // Check to see if gridObj instanceof GridMap.
                if (gridObj instanceof GridMap)
                    {
                    // handle when gridObj instanceof GridMap is true.
                        configGrid = (GridMap) gridObj;
                    }
                Object startObj = config.get(PathfindingConfigKeys.KEY_START);
                // Check to see if startObj instanceof GridPos.
                if (startObj instanceof GridPos)
                    {
                    // handle when startObj instanceof GridPos is true.
                        configStart = (GridPos) startObj;
                    }
                Object goalObj = config.get(PathfindingConfigKeys.KEY_GOAL);
                // Check to see if goalObj instanceof GridPos.
                if (goalObj instanceof GridPos)
                    {
                    // handle when goalObj instanceof GridPos is true.
                        configGoal = (GridPos) goalObj;
                    }
                Object batchCountObj = config.get(PathfindingConfigKeys.KEY_BATCH_COUNT);
                // Check to see if batchCountObj instanceof Integer.
                if (batchCountObj instanceof Integer)
                    {
                    // handle when batchCountObj instanceof Integer is true.
                        batchCount = (Integer) batchCountObj;
                    }
                Object batchRandomObj = config.get(PathfindingConfigKeys.KEY_BATCH_RANDOM);
                // Check to see if batchRandomObj instanceof Boolean.
                if (batchRandomObj instanceof Boolean)
                    {
                    // handle when batchRandomObj instanceof Boolean is true.
                        batchRandomConfig = (Boolean) batchRandomObj;
                    }
            }

        int gridWidth = GameConfig.PATHFINDING_DEFAULT_GRID_SIZE;
        int gridHeight = GameConfig.PATHFINDING_DEFAULT_GRID_SIZE;
        // Check to see if configGrid == null.
        if (configGrid == null)
            {
            // handle when configGrid == null is true.
                configGrid = new GridMap(gridWidth, gridHeight);
            }
        this.gridController = new PathfindingGridController(configGrid);

        this.search = new AStarSearch();
        this.searchState = new PathfindingSearchState();
        setAudioManager(audio);

        this.style = new Style();
        this.overlayRenderer = new OverlayRenderer(style);
        setDefaultLayers();

        this.agentFrames = assetManager.loadPlayerFrames(GameConfig.PATHFINDING_PLAYER_FRAME_COUNT, 0);

        gridController.configureInitialPositions(configStart, configGoal);
        batchRemaining = batchCount != null ? Math.max(1, batchCount) : 1;
        batchRandom = batchRandomConfig != null && batchRandomConfig.booleanValue();
        // Check to see if batchRandom.
        if (batchRandom)
            {
            // handle when batchRandom is true.
                applyRandomBatchConfig();
            }

        resetSearch();
        setRunning(true);
    }

    // Assign the audio manager so search events can trigger SFX.
    public void setAudioManager(AudioManager audio)
    {
        this.audio = audio;
        search.setAudioManager(audio);
        // Check to see if audio != null.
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
        stepSearch(dt);
    }

    void stepSearch(double dt)
    {
        // Check to see if !running || search.getStatus() != SearchStatus.RUNNING.
        if (!running || search.getStatus() != SearchStatus.RUNNING)
            {
            // handle when !running || search.getStatus() != SearchStatus.RUNNING is true.
                return;
            }
        for (int i = 0; i < stepsPerTick; i++)
            {
                search.step();
                // Check to see if search.getStatus() != SearchStatus.RUNNING.
                if (search.getStatus() != SearchStatus.RUNNING)
                    {
                    // handle when search.getStatus() != SearchStatus.RUNNING is true.
                        break;
                    }
            }
        updateStatusAudio();
    }

    // Run the render.
    @Override
    public void render(Graphics2D graphics)
    {
        renderFrame(graphics);
    }

    void renderFrame(Graphics2D graphics)
    {
        GridMap grid = gridController.getGrid();
        GridPos start = gridController.getStart();
        GridPos goal = gridController.getGoal();
        overlayRenderer.drawGrid(graphics, new RenderContext.GridContext(grid, search, start, goal));
        drawAgent(graphics);
        int gridPixelWidth = GameConfig.PATHFINDING_DEFAULT_GRID_SIZE * GameConfig.PATHFINDING_CELL_SIZE;
        int viewportWidth = GameConfig.PATHFINDING_MIN_VIEWPORT_WIDTH;
        int viewportHeight = GameConfig.PATHFINDING_MIN_VIEWPORT_HEIGHT;
        int extraWidth = Math.max(0, viewportWidth - gridPixelWidth);
        int padding = style.line;
        int panelWidth = Math.max(0, extraWidth - padding * 2);
        // Check to see if search.getStatus() == SearchStatus.RUNNING.
        if (search.getStatus() == SearchStatus.RUNNING)
            {
            // handle when search.getStatus() == SearchStatus.RUNNING is true.
                String[] lines = search.getLastExpansionLines();
                // Check to see if lines != null && lines.length > 0.
                if (lines != null && lines.length > 0)
                    {
                    // handle when lines != null && lines.length > 0 is true.
                        Vector2 hudAnchor = new Vector2(gridPixelWidth + padding, style.line);
                        RenderContext.HudContext hudContext = new RenderContext.HudContext(
                            hudAnchor,
                            lines,
                            GameConfig.PATHFINDING_HUD_LINE_COUNT,
                            panelWidth
                        );
                        overlayRenderer.drawHud(graphics, hudContext);
                    }
                int hudHeight = GameConfig.PATHFINDING_HUD_LINE_COUNT * style.line + padding * 2;
                Vector2 legendAnchor = new Vector2(
                    gridPixelWidth + padding,
                    style.line + hudHeight + style.line
                );
                RenderContext.LegendContext legendContext = new RenderContext.LegendContext(legendAnchor, panelWidth);
                overlayRenderer.drawLegend(graphics, legendContext);
            }
        // Check to see if search.getStatus() == SearchStatus.FOUND || search.getStatus() == SearchStatus.NO_PATH.
        else if (search.getStatus() == SearchStatus.FOUND || search.getStatus() == SearchStatus.NO_PATH)
            {
            // handle when search.getStatus() == SearchStatus.FOUND || search.getStatus() == SearchStatus.NO_PATH is true.
                Vector2 summaryAnchor = new Vector2(viewportWidth / 2.0, viewportHeight / 2.0);
                RenderContext.SummaryContext summaryContext = new RenderContext.SummaryContext(
                    summaryAnchor,
                    search.getStatus(),
                    goal == null ? Double.POSITIVE_INFINITY : search.getGScore(goal.x, goal.y),
                    getElapsedMs()
                );
                overlayRenderer.drawSummary(graphics, summaryContext);
            }
    }

    // Draw the search agent on the current cell.
    private void drawAgent(Graphics2D graphics)
    {
        GridCell current = search.getCurrent();
        // Check to see if current == null.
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
        RenderContext.AgentContext agentContext = new RenderContext.AgentContext(
            anchor,
            agent,
            agentFrames,
            agentFrameIndex,
            cellSize
        );
        overlayRenderer.drawAgent(graphics, agentContext);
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

    // Update the default layers.
    private void setDefaultLayers()
    {
        // Check to see if renderer == null.
        if (renderer == null)
            {
            // handle when renderer == null is true.
                return;
            }
        renderer.setLayerVisibility(
            true,  // terrain
            true,  // grid lines
            true,  // open/closed
            true,  // parent pointers
            true,  // scores
            true,  // path
            true,  // current
            true  // start/goal
        );
      //  finalViewLocked = false;
    }

    // Update the completion layers.
    private void setCompletionLayers()
    {
        // Check to see if renderer == null.
        if (renderer == null)
            {
            // handle when renderer == null is true.
                return;
            }
        // After a win, keep only the final path + start/goal.
        renderer.setLayerVisibility(
           true,  // terrain
            false,  // grid lines
            false,  // open/closed
            false,  // parent pointers
            false,  // scores
            true,  // path
            false,  // current
            true  // start/goal
        );
      //  finalViewLocked = true;
    }    // Reset the search state without clearing the grid.
    
    // Reset the search.
    private void resetSearch()
    {
        setDefaultLayers();
        GridMap grid = gridController.getGrid();
        GridPos start = gridController.getStart();
        GridPos goal = gridController.getGoal();
        search.start(grid.getCell(start), grid.getCell(goal), grid);
        searchState.beginSearch();
        updateStatusAudio();
    }    // Reset the search and pause stepping.
    
    // Reset the search and stop.
    private void resetSearchAndStop()
    {
        resetSearch();
        setRunning(false);
    }    // Update the start position and reset the search.
    
    // Update the start.
    private void setStart(GridPos pos)
    {
        // Check to see if gridController.setStart(pos).
        if (gridController.setStart(pos))
            {
            // handle when gridController.setStart(pos) is true.
                resetSearchAndStop();
            }
    }    // Update the goal position and reset the search.
    
    // Update the goal.
    private void setGoal(GridPos pos)
    {
        // Check to see if gridController.setGoal(pos).
        if (gridController.setGoal(pos))
            {
            // handle when gridController.setGoal(pos) is true.
                resetSearchAndStop();
            }
    }    // Toggle obstacle at the given grid position.
    
    // Toggle the obstacle.
    private void toggleObstacle(GridPos pos)
    {
        // Check to see if gridController.toggleObstacle(pos).
        if (gridController.toggleObstacle(pos))
            {
            // handle when gridController.toggleObstacle(pos) is true.
                resetSearchAndStop();
            }
    }

    // Run the key pressed.
    public void keyPressed(KeyEvent e)
    {
        // Check to see if e == null.
        if (e == null)
            {
            // handle when e == null is true.
                return;
            }
        int code = e.getKeyCode();
        // Check to see if code == KeyEvent.VK_LEFT.
        if (code == KeyEvent.VK_LEFT)
            {
            // handle when code == KeyEvent.VK_LEFT is true.
                moveCurrentPosition(-1, 0);
                return;
            }
        // Check to see if code == KeyEvent.VK_RIGHT.
        if (code == KeyEvent.VK_RIGHT)
            {
            // handle when code == KeyEvent.VK_RIGHT is true.
                moveCurrentPosition(1, 0);
                return;
            }
        // Check to see if code == KeyEvent.VK_UP.
        if (code == KeyEvent.VK_UP)
            {
            // handle when code == KeyEvent.VK_UP is true.
                moveCurrentPosition(0, -1);
                return;
            }
        // Check to see if code == KeyEvent.VK_DOWN.
        if (code == KeyEvent.VK_DOWN)
            {
            // handle when code == KeyEvent.VK_DOWN is true.
                moveCurrentPosition(0, 1);
                return;
            }
        // Check to see if code == KeyEvent.VK_SPACE.
        if (code == KeyEvent.VK_SPACE)
            {
            // handle when code == KeyEvent.VK_SPACE is true.
                handleStartOrConfirm();
                return;
            }
        // Check to see if code >= KeyEvent.VK_0 && code <= KeyEvent.VK_9.
        if (code >= KeyEvent.VK_0 && code <= KeyEvent.VK_9)
            {
            // handle when code >= KeyEvent.VK_0 && code <= KeyEvent.VK_9 is true.
                handleNumberInput(code - KeyEvent.VK_0);
                return;
            }
        handleAdditionalKey(e);
    }

    // Run the key typed.
    public void keyTyped(KeyEvent e)
    {
    }

    // Run the key released.
    public void keyReleased(KeyEvent e)
    {
    }

    // Restart the main loop music when returning to config.
    public void restartMusic()
    {
        // Check to see if audio != null.
        if (audio != null)
            {
            // handle when audio != null is true.
                audio.loopMusic("main.wav");
            }
    }

    // Handle start/confirm input from the space bar.
    private void handleStartOrConfirm()
    {
        // Check to see if batchAwaitingAdvance.
        if (batchAwaitingAdvance)
            {
            // handle when batchAwaitingAdvance is true.
                advanceBatchRun();
                return;
            }
        // Check to see if search.getStatus() == SearchStatus.RUNNING.
        if (search.getStatus() == SearchStatus.RUNNING)
            {
            // handle when search.getStatus() == SearchStatus.RUNNING is true.
                setRunning(!isRunning());
            }
        // Check to see if search.getStatus() == SearchStatus.FOUND || search.getStatus() == SearchStatus.NO_PATH.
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
    private void handleAdditionalKey(KeyEvent e)
    {
        // Check to see if e == null.
        if (e == null)
            {
            // handle when e == null is true.
                return;
            }
        int code = e.getKeyCode();
        GridPos currentPosition = getCurrentPosition();
        // Check to see if code == KeyEvent.VK_G.
        if (code == KeyEvent.VK_G)
            {
            // handle when code == KeyEvent.VK_G is true.
                setGoal(currentPosition);
                return;
            }
        // Check to see if code == KeyEvent.VK_S.
        if (code == KeyEvent.VK_S)
            {
            // handle when code == KeyEvent.VK_S is true.
                setStart(currentPosition);
                return;
            }
        // Check to see if code == KeyEvent.VK_O.
        if (code == KeyEvent.VK_O)
            {
            // handle when code == KeyEvent.VK_O is true.
                toggleObstacle(currentPosition);
                return;
            }
        // Check to see if code == KeyEvent.VK_OPEN_BRACKET || code == KeyEvent.VK_MINUS.
        if (code == KeyEvent.VK_OPEN_BRACKET || code == KeyEvent.VK_MINUS)
            {
            // handle when code == KeyEvent.VK_OPEN_BRACKET || code == KeyEvent.VK_MINUS is true.
                setStepsPerTick(stepsPerTick - 1);
                return;
            }
        // Check to see if code == KeyEvent.VK_CLOSE_BRACKET || code == KeyEvent.VK_EQUALS.
        if (code == KeyEvent.VK_CLOSE_BRACKET || code == KeyEvent.VK_EQUALS)
            {
            // handle when code == KeyEvent.VK_CLOSE_BRACKET || code == KeyEvent.VK_EQUALS is true.
                setStepsPerTick(stepsPerTick + 1);
                return;
            }
    }

    // Return the current position.
    public GridPos getCurrentPosition()
    {
        return gridController.getCurrentPosition();
    }    // Move the current position by a delta, clamped to grid bounds.
    
    // Move the current position.
    private void moveCurrentPosition(int dx, int dy)
    {
        gridController.moveCurrentPosition(dx, dy);
    }    // Set the terrain at a location, avoiding start/goal overrides.
    
    // Update the terrain.
    private void setTerrain(GridPos pos, TerrainType terrain)
    {
        // Check to see if gridController.setTerrain(pos, terrain).
        if (gridController.setTerrain(pos, terrain))
            {
            // handle when gridController.setTerrain(pos, terrain) is true.
                resetSearchAndStop();
            }
    }

    // Update the status audio.
    private void updateStatusAudio()
    {
        SearchStatus status = search.getStatus();
        // Check to see if status == searchState.getLastStatus().
        if (status == searchState.getLastStatus())
            {
            // handle when status == searchState.getLastStatus() is true.
                return;
            }
        // Check to see if status == SearchStatus.FOUND.
        if (status == SearchStatus.FOUND)
            {
            // handle when status == SearchStatus.FOUND is true.
                markSearchComplete();
                // Check to see if audio != null.
                if (audio != null)
                    {
                    // handle when audio != null is true.
                        audio.playMusicOnce("win.wav");
                    }
                setCompletionLayers();
            }
      
        // Check to see if status == SearchStatus.NO_PATH.
        else if (status == SearchStatus.NO_PATH)
            {
            // handle when status == SearchStatus.NO_PATH is true.
                markSearchComplete();
                // Check to see if audio != null.
                if (audio != null)
                    {
                    // handle when audio != null is true.
                        audio.playMusicOnce("lose.wav");
                    }
            }
       
        // Check to see if status == SearchStatus.RUNNING.
        else if (status == SearchStatus.RUNNING)
            {
            // handle when status == SearchStatus.RUNNING is true.
                // Check to see if audio != null.
                if (audio != null)
                    {
                    // handle when audio != null is true.
                        audio.loopMusic("main.wav");
                    }
                setDefaultLayers();
            }
        searchState.setLastStatus(status);
     
        // Check to see if status == SearchStatus.FOUND || status == SearchStatus.NO_PATH.
        if (status == SearchStatus.FOUND || status == SearchStatus.NO_PATH)
            {
            // handle when status == SearchStatus.FOUND || status == SearchStatus.NO_PATH is true.
                handleBatchCompletion();
            }
    }

    // Run the mark search complete.
    private void markSearchComplete()
    {
        searchState.markComplete();
    }
    
    // Return the elapsed ms.
    private double getElapsedMs()
    {
        return searchState.getElapsedMs();
    }

    // Handle the batch completion.
    private void handleBatchCompletion()
    {
        // Check to see if batchRemaining <= 1.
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
        // Check to see if !batchAwaitingAdvance.
        if (!batchAwaitingAdvance)
            {
            // handle when !batchAwaitingAdvance is true.
                return;
            }
        // Check to see if batchRandom.
        if (batchRandom)
            {
            // handle when batchRandom is true.
                applyRandomBatchConfig();
            }
        resetSearch();
        setRunning(true);
        batchAwaitingAdvance = false;
        // Check to see if audio != null.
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
        style = new Style();
        setDefaultLayers();
    }

    void updateAgentAnimation(double dt)
    {
        // Check to see if agentFrames == null || agentFrames.length == 0.
        if (agentFrames == null || agentFrames.length == 0)
            {
            // handle when agentFrames == null || agentFrames.length == 0 is true.
                return;
            }
        agentFrameTimer += dt;
        // Check to see if agentFrameTimer >= GameConfig.PATHFINDING_PLAYER_FRAME_DELAY_SEC.
        if (agentFrameTimer >= GameConfig.PATHFINDING_PLAYER_FRAME_DELAY_SEC)
            {
            // handle when agentFrameTimer >= GameConfig.PATHFINDING_PLAYER_FRAME_DELAY_SEC is true.
                agentFrameIndex = (agentFrameIndex + 1) % agentFrames.length;
                agentFrameTimer = 0.0;
            }
    }}


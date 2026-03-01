package PathApp;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.util.Map;

import Data.Vector2;
import Entity.Agent;
import Orchestration.AgentRenderer;
import Orchestration.AssetManager;
import Orchestration.AudioManager;
import Orchestration.GameConfig;
import Orchestration.InputHandler;
import Orchestration.Style;
import Orchestration.World;
import Pathfinding.AStarSearch;
import Pathfinding.GridCell;
import Pathfinding.GridMap;
import Pathfinding.GridPos;
import Pathfinding.SearchStatus;
import Pathfinding.StepResult;
import Pathfinding.TerrainType;

// PathfindingWorld coordinates simulation state and delegates update/render/input work.
public class PathfindingWorld implements World, KeyListener, InputHandler, WorldView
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
    private final BufferedImage[] agentFrames;

    private final SystemPipeline systemPipeline;
    private final WorldContext worldContext;
    private final InputController inputController;
    private final RenderPipeline renderPipeline;

    private AudioManager audio;
    private int batchRemaining = 1;
    private boolean batchRandom = false;
    private boolean batchAwaitingAdvance = false;
    private int stepsPerTick = 1;
    private boolean running = false;
    private double agentFrameTimer;
    private int agentFrameIndex;

    public PathfindingWorld()
    {
        this(null, null);
    }

    public PathfindingWorld(Map<String, Object> config)
    {
        this(config, null);
    }

    // Build a world from config and optional audio wiring.
    public PathfindingWorld(Map<String, Object> config, AudioManager audio)
    {
        this.assetManager = new AssetManager();
        this.agent = new Agent(Vector2.zero());
        this.style = new Style();
        this.gridRenderer = new GridRenderer(GameConfig.PATHFINDING_CELL_SIZE, style);
        this.hudRenderer = new HudRenderer(GameConfig.PATHFINDING_HUD_LINE_COUNT);
        this.agentRenderer = new AgentRenderer(GameConfig.PATHFINDING_CELL_SIZE);
        this.search = new AStarSearch();
        this.searchState = new PathfindingSearchState();

        GridMap configGrid = null;
        GridPos configStart = null;
        GridPos configGoal = null;
        Integer batchCount = null;
        Boolean batchRandomConfig = null;
        if (config != null)
        {
            Object gridObj = config.get(PathfindingConfigKeys.KEY_GRID);
            if (gridObj instanceof GridMap)
            {
                configGrid = (GridMap) gridObj;
            }
            Object startObj = config.get(PathfindingConfigKeys.KEY_START);
            if (startObj instanceof GridPos)
            {
                configStart = (GridPos) startObj;
            }
            Object goalObj = config.get(PathfindingConfigKeys.KEY_GOAL);
            if (goalObj instanceof GridPos)
            {
                configGoal = (GridPos) goalObj;
            }
            Object batchCountObj = config.get(PathfindingConfigKeys.KEY_BATCH_COUNT);
            if (batchCountObj instanceof Integer)
            {
                batchCount = (Integer) batchCountObj;
            }
            Object batchRandomObj = config.get(PathfindingConfigKeys.KEY_BATCH_RANDOM);
            if (batchRandomObj instanceof Boolean)
            {
                batchRandomConfig = (Boolean) batchRandomObj;
            }
        }

        if (configGrid == null)
        {
            configGrid = new GridMap(GameConfig.PATHFINDING_DEFAULT_GRID_SIZE, GameConfig.PATHFINDING_DEFAULT_GRID_SIZE);
        }
        this.gridController = new PathfindingGridController(configGrid);
        this.agentFrames = assetManager.loadPlayerFrames(GameConfig.PATHFINDING_PLAYER_FRAME_COUNT, 0);

        this.systemPipeline = new SystemPipeline()
            .add(new AnimationSystem())
            .add(new SearchSystem());
        this.worldContext = new WorldContext(this);
        this.inputController = new InputController();
        this.renderPipeline = new RenderPipeline();

        setAudioManager(audio);
        gridController.configureInitialPositions(configStart, configGoal);
        batchRemaining = batchCount != null ? Math.max(1, batchCount) : 1;
        batchRandom = batchRandomConfig != null && batchRandomConfig.booleanValue();
        if (batchRandom)
        {
            applyRandomBatchConfig();
        }

        setDefaultLayers();
        resetSearch();
        setRunning(true);
    }

    // Assign audio wiring so search events can emit SFX and music transitions.
    public void setAudioManager(AudioManager audio)
    {
        this.audio = audio;
        search.setAudioManager(audio);
        if (audio != null)
        {
            audio.initializeSfxPool(GameConfig.PATHFINDING_SFX_FILES, GameConfig.PATHFINDING_SFX_POOL_SIZE);
        }
    }

    @Override
    public void update(double dt)
    {
        systemPipeline.update(worldContext, dt);
    }

    @Override
    public void render(Graphics2D g2)
    {
        renderPipeline.render(this, g2);
    }

    @Override
    public Dimension getPreferredSize()
    {
        GridMap grid = gridController.getGrid();
        int width = GameConfig.PATHFINDING_DEFAULT_GRID_SIZE;
        int height = GameConfig.PATHFINDING_DEFAULT_GRID_SIZE;
        if (grid != null)
        {
            width = grid.getWidth();
            height = grid.getHeight();
        }
        int minWidth = GameConfig.PATHFINDING_MIN_VIEWPORT_WIDTH;
        int minHeight = GameConfig.PATHFINDING_MIN_VIEWPORT_HEIGHT;
        int pixelWidth = width * GameConfig.PATHFINDING_CELL_SIZE;
        int pixelHeight = height * GameConfig.PATHFINDING_CELL_SIZE;
        return new Dimension(Math.max(minWidth, pixelWidth), Math.max(minHeight, pixelHeight));
    }

    @Override
    public Color getBackgroundColor()
    {
        return style.panelBackgroundColor;
    }

    @Override
    public int getTimerDelayMs()
    {
        return GameConfig.PATHFINDING_TIMER_DELAY_MS;
    }

    @Override
    public double getTimeStep()
    {
        return GameConfig.PATHFINDING_TIME_STEP;
    }

    @Override
    public void keyPressed(KeyEvent e)
    {
        inputController.handleKeyPressed(this, e);
    }

    @Override
    public void keyTyped(KeyEvent e)
    {
    }

    @Override
    public void keyReleased(KeyEvent e)
    {
    }

    @Override
    public boolean handleInput(KeyEvent e)
    {
        if (e == null)
        {
            return false;
        }
        if (e.getKeyCode() == KeyEvent.VK_R)
        {
            restartMusic();
            return true;
        }
        return false;
    }

    // Toggle search stepping.
    public void setRunning(boolean running)
    {
        this.running = running;
    }

    public boolean isRunning()
    {
        return running;
    }

    public void setStepsPerTick(int stepsPerTick)
    {
        this.stepsPerTick = Math.max(1, stepsPerTick);
    }

    public int getStepsPerTick()
    {
        return stepsPerTick;
    }

    private void setDefaultLayers()
    {
        gridRenderer.setLayerVisibility(true, true, true, true, true, true, true, true);
    }

    private void setCompletionLayers()
    {
        gridRenderer.setLayerVisibility(true, false, false, false, false, true, false, true);
    }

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

    private void resetSearchAndStop()
    {
        resetSearch();
        setRunning(false);
    }

    public void setStart(GridPos pos)
    {
        if (gridController.setStart(pos))
        {
            resetSearchAndStop();
        }
    }

    public void setGoal(GridPos pos)
    {
        if (gridController.setGoal(pos))
        {
            resetSearchAndStop();
        }
    }

    public void toggleObstacle(GridPos pos)
    {
        if (gridController.toggleObstacle(pos))
        {
            resetSearchAndStop();
        }
    }

    public void restartMusic()
    {
        if (audio != null)
        {
            audio.loopMusic("main.wav");
        }
    }

    public void handleStartOrConfirm()
    {
        SearchStatus status = search.getStatus();
        if (batchAwaitingAdvance)
        {
            advanceBatchRun();
            return;
        }
        if (status == SearchStatus.RUNNING)
        {
            setRunning(!isRunning());
            return;
        }
        if (status == SearchStatus.FOUND || status == SearchStatus.NO_PATH)
        {
            return;
        }
        resetSearch();
        setRunning(true);
    }

    public GridPos getCurrentPosition()
    {
        return gridController.getCurrentPosition();
    }

    public void moveCurrentPosition(int dx, int dy)
    {
        gridController.moveCurrentPosition(dx, dy);
    }

    public void setTerrain(GridPos pos, TerrainType terrain)
    {
        if (gridController.setTerrain(pos, terrain))
        {
            resetSearchAndStop();
        }
    }

    // Step the search loop and update status transitions.
    void stepSearch(double dt)
    {
        if (!running || search.getStatus() != SearchStatus.RUNNING)
        {
            return;
        }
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

    private void updateSearchStatus(SearchStatus status)
    {
        SearchStatus activeStatus = status != null ? status : search.getStatus();
        if (activeStatus == searchState.getLastStatus())
        {
            return;
        }

        if (activeStatus == SearchStatus.FOUND)
        {
            markSearchComplete();
            if (audio != null)
            {
                audio.playMusicOnce("win.wav");
            }
            setCompletionLayers();
        }
        else if (activeStatus == SearchStatus.NO_PATH)
        {
            markSearchComplete();
            if (audio != null)
            {
                audio.playMusicOnce("lose.wav");
            }
        }
        else if (activeStatus == SearchStatus.RUNNING)
        {
            if (audio != null)
            {
                audio.loopMusic("main.wav");
            }
            setDefaultLayers();
        }

        searchState.setLastStatus(activeStatus);
        if (activeStatus == SearchStatus.FOUND || activeStatus == SearchStatus.NO_PATH)
        {
            handleBatchCompletion();
        }
    }

    private void markSearchComplete()
    {
        searchState.markComplete();
    }

    private void handleBatchCompletion()
    {
        if (batchRemaining <= 1)
        {
            return;
        }
        batchRemaining--;
        setRunning(false);
        batchAwaitingAdvance = true;
    }

    private void advanceBatchRun()
    {
        if (!batchAwaitingAdvance)
        {
            return;
        }
        if (batchRandom)
        {
            applyRandomBatchConfig();
        }
        resetSearch();
        setRunning(true);
        batchAwaitingAdvance = false;
        if (audio != null)
        {
            audio.loopMusic("main.wav");
        }
    }

    private void applyRandomBatchConfig()
    {
        gridController.applyRandomBatchConfig(GameConfig.PATHFINDING_DEFAULT_GRID_SIZE);
        setDefaultLayers();
    }

    // Package-private hook used by AnimationSystem.
    void updateAgentAnimation(double dt)
    {
        if (agentFrames == null || agentFrames.length == 0)
        {
            return;
        }
        agentFrameTimer += dt;
        if (agentFrameTimer >= GameConfig.PATHFINDING_PLAYER_FRAME_DELAY_SEC)
        {
            agentFrameIndex = (agentFrameIndex + 1) % agentFrames.length;
            agentFrameTimer = 0.0;
        }
    }

    // Package-private hook used by RenderPipeline.
    @Override
    public void drawAgentOverlay(Graphics2D g2)
    {
        if (g2 == null)
        {
            return;
        }
        GridCell current = search.getCurrent();
        if (current == null)
        {
            return;
        }
        int cellSize = GameConfig.PATHFINDING_CELL_SIZE;
        double centerX = current.x * cellSize + cellSize / 2.0;
        double centerY = current.y * cellSize + cellSize / 2.0;
        agent.getKinematic().state.position = new Vector2(centerX, centerY);
        agentRenderer.drawAgent(g2, agent, agentFrames, agentFrameIndex, cellSize);
    }

    // Package-private hook used by InputController.
    void handleNumberInput(int number)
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

    // Package-private hook used by InputController.
    void handleAdditionalKey(int code)
    {
        GridPos currentPosition = getCurrentPosition();
        if (code == KeyEvent.VK_G)
        {
            setGoal(currentPosition);
            return;
        }
        if (code == KeyEvent.VK_S)
        {
            setStart(currentPosition);
            return;
        }
        if (code == KeyEvent.VK_O)
        {
            toggleObstacle(currentPosition);
            return;
        }
        if (code == KeyEvent.VK_OPEN_BRACKET || code == KeyEvent.VK_MINUS)
        {
            setStepsPerTick(getStepsPerTick() - 1);
            return;
        }
        if (code == KeyEvent.VK_CLOSE_BRACKET || code == KeyEvent.VK_EQUALS)
        {
            setStepsPerTick(getStepsPerTick() + 1);
        }
    }

    // Package-private accessors for pipeline collaborators.
    @Override
    public AStarSearch getSearch()
    {
        return search;
    }

    @Override
    public SearchStatus getSearchStatus()
    {
        return search.getStatus();
    }

    @Override
    public GridMap getGrid()
    {
        return gridController.getGrid();
    }

    @Override
    public GridPos getStart()
    {
        return gridController.getStart();
    }

    @Override
    public GridPos getGoal()
    {
        return gridController.getGoal();
    }

    @Override
    public GridRenderer getGridRenderer()
    {
        return gridRenderer;
    }

    @Override
    public HudRenderer getHudRenderer()
    {
        return hudRenderer;
    }

    @Override
    public Style getStyle()
    {
        return style;
    }

    @Override
    public int getCellSize()
    {
        return GameConfig.PATHFINDING_CELL_SIZE;
    }

    @Override
    public boolean isBatchAwaitingAdvance()
    {
        return batchAwaitingAdvance;
    }

    @Override
    public double getElapsedMs()
    {
        return searchState.getElapsedMs();
    }

    @Override
    public double getSummaryCost()
    {
        GridPos goal = gridController.getGoal();
        if (goal == null)
        {
            return Double.POSITIVE_INFINITY;
        }
        return search.getGScore(goal.x, goal.y);
    }
}

package Orchestration;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import PathApp.PathfindingConfigKeys;
import PathApp.PathfindingWorld;
import PathApp.RandomGridGenerator;
import Pathfinding.GridMap;
import Pathfinding.GridPos;
import Pathfinding.TerrainType;

// WorldAdmin wraps a start screen, an optional config screen, and the running World.
// It routes input to the active screen and manages world swaps and resets.
public class WorldAdmin implements KeyListener
{
    private enum FlowState
    {
        START,
        CONFIG,
        RUNNING
    }

    private static final int MAX_INPUT_DIGITS = 3;

    private enum ConfigState
    {
        START_GOAL,
        TERRAIN,
        COMPLETE
    }

    private final String title;
    private final String header;
    private final String[] startLines;
    private final WorldFactory worldFactory;
    private java.awt.image.BufferedImage[] startSprites;

    private FlowState state = FlowState.START;
    private World activeWorld;
    private OverlayRenderer overlayRenderer;
    private Style style;

    private ConfigState configState = ConfigState.START_GOAL;
    private final StringBuilder inputBuffer = new StringBuilder();
    private String configErrorMessage;
    private GridMap configGrid;
    private Style configStyle;
    private int configWorldWidth;
    private int configWorldHeight;

    private GridPos configStart;
    private GridPos configGoal;

    private int startGoalStep;
    private Integer startXValue;
    private Integer startYValue;
    private Integer goalXValue;
    private Integer goalYValue;
    private int terrainStep;
    private Integer terrainXValue;
    private Integer terrainYValue;
    private Integer terrainTypeValue;
    private int terrainEdits;
    private String lastTerrainChange;
    private boolean terrainFinalizePrompt;
    private Integer batchCountValue;
    private boolean batchRandom;

    // Store the current configuration snapshot for the world factory.
    private Map<String, Object> config = Collections.emptyMap();

    // Construct the world admin.
    public WorldAdmin(
        String title,
        String header,
        String[] startLines,
        WorldFactory worldFactory)
    {
        this.title = title;
        this.header = header;
        this.startLines = startLines == null ? new String[0] : startLines.clone();
        this.worldFactory = worldFactory;
        resetConfig();
    }

    // Run the update.
    public void update(double dt)
    {
        // Check to see if state == FlowState.CONFIG.
        if (state == FlowState.CONFIG)
            {
            // Outcome: handle when state == FlowState.CONFIG is true.
                // Check to see if the config is complete.
                if (isConfigComplete())
                    {
                    // Outcome: handle when the config is complete is true.
                        startWorldFromConfig();
                    }
                return;
            }
        // Check to see if state == FlowState.RUNNING && activeWorld != null.
        if (state == FlowState.RUNNING && activeWorld != null)
            {
            // Outcome: handle when state == FlowState.RUNNING && activeWorld != null is true.
                activeWorld.update(dt);
            }
    }

    // Run the render.
    public void render(Graphics2D graphics)
    {
        // Check to see if state == FlowState.RUNNING && activeWorld != null.
        if (state == FlowState.RUNNING && activeWorld != null)
            {
            // Outcome: handle when state == FlowState.RUNNING && activeWorld != null is true.
                activeWorld.render(graphics);
                return;
            }

        OverlayRenderer renderer = getOverlayRenderer();
        java.awt.Dimension size = new java.awt.Dimension(GameConfig.PATHFINDING_MIN_VIEWPORT_WIDTH, GameConfig.PATHFINDING_MIN_VIEWPORT_HEIGHT);

        // Check to see if state == FlowState.CONFIG.
        if (state == FlowState.CONFIG)
            {
            // Outcome: handle when state == FlowState.CONFIG is true.
                RenderContext.ConfigContext configContext = buildConfigContext();
                renderer.drawConfig(graphics, configContext);
                return;
            }

        renderer.drawInstructionOverlay(
            graphics,
            size.width,
            size.height,
            title,
            header,
            startLines
        );

        // Check to see if startSprites != null && startSprites.length > 0.
        if (startSprites != null && startSprites.length > 0)
            {
            // Outcome: handle when startSprites != null && startSprites.length > 0 is true.
                int spriteY = size.height / 2;
                int spriteSize = Math.min(96, size.width / 6);
                renderer.drawSpriteRow(graphics, startSprites, spriteY, spriteSize);
            }
    }


    // Run the key pressed.
    @Override
    public void keyPressed(KeyEvent e)
    {
        // Check to see if e == null.
        if (e == null)
            {
            // Outcome: handle when e == null is true.
                return;
            }
        // Check to see if state == FlowState.START.
        if (state == FlowState.START)
            {
            // Outcome: handle when state == FlowState.START is true.
                // Check to see if e.getKeyCode() == KeyEvent.VK_SPACE.
                if (e.getKeyCode() == KeyEvent.VK_SPACE)
                    {
                    // Outcome: handle when e.getKeyCode() == KeyEvent.VK_SPACE is true.
                        resetConfig();
                        state = FlowState.CONFIG;
                    }
                return;
            }
        // Check to see if state == FlowState.CONFIG.
        if (state == FlowState.CONFIG)
            {
            // Outcome: handle when state == FlowState.CONFIG is true.
                handleConfigKeyPressed(e);
                // Check to see if the config is complete.
                if (isConfigComplete())
                    {
                    // Outcome: handle when the config is complete is true.
                        startWorldFromConfig();
                    }
                return;
            }
        // Check to see if state == FlowState.RUNNING && activeWorld != null.
        if (state == FlowState.RUNNING && activeWorld != null)
            {
            // Outcome: handle when state == FlowState.RUNNING && activeWorld != null is true.
                // Check to see if e.getKeyCode() == KeyEvent.VK_R.
                if (e.getKeyCode() == KeyEvent.VK_R)
                    {
                    // Outcome: handle when e.getKeyCode() == KeyEvent.VK_R is true.
                        // Check to see if activeWorld instanceof PathfindingWorld.
                        if (activeWorld instanceof PathfindingWorld)
                            {
                            // Outcome: handle when activeWorld instanceof PathfindingWorld is true.
                                ((PathfindingWorld) activeWorld).restartMusic();
                            }
                        resetToConfig();
                        return;
                    }
                // Check to see if activeWorld instanceof PathfindingWorld.
                if (activeWorld instanceof PathfindingWorld)
                    {
                    // Outcome: handle when activeWorld instanceof PathfindingWorld is true.
                        ((PathfindingWorld) activeWorld).keyPressed(e);
                    }
            }
    }

    // Run the key typed.
    @Override
    public void keyTyped(KeyEvent e)
    {
        // Check to see if state == FlowState.CONFIG.
        if (state == FlowState.CONFIG)
            {
            // Outcome: handle when state == FlowState.CONFIG is true.
                handleConfigKeyTyped(e);
                return;
            }
        // Check to see if state == FlowState.RUNNING && activeWorld instanceof PathfindingWorld.
        if (state == FlowState.RUNNING && activeWorld instanceof PathfindingWorld)
            {
            // Outcome: handle when state == FlowState.RUNNING && activeWorld instanceof PathfindingWorld is true.
                ((PathfindingWorld) activeWorld).keyTyped(e);
            }
    }

    // Run the key released.
    @Override
    public void keyReleased(KeyEvent e)
    {
        // Check to see if state == FlowState.RUNNING && activeWorld instanceof PathfindingWorld.
        if (state == FlowState.RUNNING && activeWorld instanceof PathfindingWorld)
            {
            // Outcome: handle when state == FlowState.RUNNING && activeWorld instanceof PathfindingWorld is true.
                ((PathfindingWorld) activeWorld).keyReleased(e);
            }
    }

    // Run the start world from config.
    private void startWorldFromConfig()
    {
        // Check to see if worldFactory == null.
        if (worldFactory == null)
            {
            // Outcome: handle when worldFactory == null is true.
                return;
            }
        activeWorld = worldFactory.create(config);
        state = FlowState.RUNNING;
    }

    // Reset the to config.
    private void resetToConfig()
    {
        resetConfig();
        activeWorld = null;
        state = FlowState.CONFIG;
    }

    // Return the overlay renderer.
    private OverlayRenderer getOverlayRenderer()
    {
        Style desired = configStyle;
        // Check to see if desired == null.
        if (desired == null)
            {
            // Outcome: handle when desired == null is true.
                desired = new Style();
            }
        // Check to see if overlayRenderer == null || style != desired.
        if (overlayRenderer == null || style != desired)
            {
            // Outcome: handle when overlayRenderer == null || style != desired is true.
                style = desired;
                overlayRenderer = new OverlayRenderer(style);
            }
        return overlayRenderer;
    }

    // Update the start sprites.
    public void setStartSprites(java.awt.image.BufferedImage[] sprites)
    {
        // Check to see if sprites == null || sprites.length == 0.
        if (sprites == null || sprites.length == 0)
            {
            // Outcome: handle when sprites == null || sprites.length == 0 is true.
                this.startSprites = null;
            }
        // Check for the backup condition.
        else
            {
            // Outcome: handle when previous conditions are false.
                this.startSprites = sprites.clone();
            }
    }

    // Return whether the config flow is complete.
    private boolean isConfigComplete()
    {
        return configState == ConfigState.COMPLETE;
    }

    // Build the config render context.
    private RenderContext.ConfigContext buildConfigContext()
    {
        String titleText = "CONFIGURATION";
        String headerText = "Start / Goal";
        String[] lines = new String[0];
        switch (configState)
        {
            case START_GOAL ->
            {
                headerText = "Start / Goal";
                lines = buildStartGoalLines();
            }
            case TERRAIN ->
            {
                headerText = "Terrain";
                lines = buildTerrainLines();
            }
            case COMPLETE ->
            {
                headerText = "Starting";
                lines = new String[] { "Launching search..." };
            }
            default -> { }
        }
        return new RenderContext.ConfigContext(
            configGrid,
            configStart,
            configGoal,
            configWorldWidth,
            configWorldHeight,
            titleText,
            headerText,
            lines
        );
    }

    // Reset the config.
    private void resetConfig()
    {
        applyGridConfig();
        configState = ConfigState.START_GOAL;
        resetStartGoalInputs();
        config = Collections.emptyMap();
    }

    // Run the config key pressed.
    private void handleConfigKeyPressed(KeyEvent e)
    {
        // Check to see if e == null || configState == ConfigState.COMPLETE.
        if (e == null || configState == ConfigState.COMPLETE)
            {
            // Outcome: handle when e == null || configState == ConfigState.COMPLETE is true.
                return;
            }
        int code = e.getKeyCode();
        // Check to see if code == KeyEvent.VK_TAB.
        if (code == KeyEvent.VK_TAB)
            {
            // Outcome: handle when code == KeyEvent.VK_TAB is true.
                handleRandom();
                return;
            }
        // Check to see if code == KeyEvent.VK_ESCAPE.
        if (code == KeyEvent.VK_ESCAPE)
            {
            // Outcome: handle when code == KeyEvent.VK_ESCAPE is true.
                resetCurrentScreen();
                return;
            }
        // Check to see if code == KeyEvent.VK_BACK_SPACE.
        if (code == KeyEvent.VK_BACK_SPACE)
            {
            // Outcome: handle when code == KeyEvent.VK_BACK_SPACE is true.
                backspaceInput();
                return;
            }
        // Check to see if code != KeyEvent.VK_SPACE.
        if (code != KeyEvent.VK_SPACE)
            {
            // Outcome: handle when code != KeyEvent.VK_SPACE is true.
                return;
            }

        switch (configState)
        {
            case START_GOAL -> handleStartGoalSpace();
            case TERRAIN -> handleTerrainSpace();
            default -> { }
        }
    }

    // Run the config key typed.
    private void handleConfigKeyTyped(KeyEvent e)
    {
        // Check to see if e == null || configState == ConfigState.COMPLETE.
        if (e == null || configState == ConfigState.COMPLETE)
            {
            // Outcome: handle when e == null || configState == ConfigState.COMPLETE is true.
                return;
            }
        char c = e.getKeyChar();
        // Check to see if Character.isDigit(c).
        if (Character.isDigit(c))
            {
            // Outcome: handle when Character.isDigit(c) is true.
                // Check to see if inputBuffer.length() < MAX_INPUT_DIGITS.
                if (inputBuffer.length() < MAX_INPUT_DIGITS)
                    {
                    // Outcome: handle when inputBuffer.length() < MAX_INPUT_DIGITS is true.
                        inputBuffer.append(c);
                    }
                return;
            }
        // Check to see if c == '\b'.
        if (c == '\b')
            {
            // Outcome: handle when c == '\b' is true.
                backspaceInput();
            }
    }

    // Reset the current screen.
    private void resetCurrentScreen()
    {
        switch (configState)
        {
            case START_GOAL -> resetStartGoalInputs();
            case TERRAIN -> resetTerrainInputs();
            default -> { }
        }
    }

    // Handle the random.
    private void handleRandom()
    {
        switch (configState)
        {
            case START_GOAL -> applyRandomStartGoal();
            case TERRAIN -> handleTerrainRandom();
            default -> { }
        }
    }

  // Handle the terrain random.
  private void handleTerrainRandom()
    {
        // Check to see if terrainFinalizePrompt.
        if (terrainFinalizePrompt)
            {
            // Outcome: handle when terrainFinalizePrompt is true.
                toggleRandomBatch();
            }
        // Check for the backup condition.
        else
            {
            // Outcome: handle when previous conditions are false.
                applyRandomTerrain();
           }
    }

    // Toggle the random batch.
    private void toggleRandomBatch()
    {
        batchRandom = !batchRandom;
        // Check to see if batchRandom && batchCountValue == null.
        if (batchRandom && batchCountValue == null)
            {
            // Outcome: handle when batchRandom && batchCountValue == null is true.
                batchCountValue = 10;
            }
        clearInputBuffer();
        configErrorMessage = null;
    }

    // Apply the random terrain.
    private void applyRandomTerrain()
    {
        // Check to see if configGrid == null.
        if (configGrid == null)
            {
            // Outcome: handle when configGrid == null is true.
                return;
            }
        RandomGridGenerator.generateRandomTerrain(configGrid, configStart, configGoal);
        terrainStep = 0;
        terrainXValue = null;
        terrainYValue = null;
        terrainTypeValue = null;
        terrainFinalizePrompt = true;
        terrainEdits = 0;
        lastTerrainChange = "Random terrain applied.";
        clearInputBuffer();
        configErrorMessage = null;
    }

    // Apply the random start goal.
    private void applyRandomStartGoal()
    {
       // Check to see if configGrid == null.
       if (configGrid == null)
            {
           // Outcome: handle when configGrid == null is true.
                return;
            }
        GridPos[] pair = RandomGridGenerator.generateRandomStartGoal(configGrid);
        configStart = pair[0];
        configGoal = pair[1];
        configGrid.setTerrain(configStart, TerrainType.OPEN);
        configGrid.setTerrain(configGoal, TerrainType.OPEN);
        startXValue = configStart.x;
        startYValue = configStart.y;
        goalXValue = configGoal.x;
        goalYValue = configGoal.y;
        startGoalStep = 4;
        clearInputBuffer();
        configErrorMessage = null;
    }

    // Handle the start goal space.
    private void handleStartGoalSpace()
    {
        // Check to see if startGoalStep == 0.
        if (startGoalStep == 0)
            {
            // Outcome: handle when startGoalStep == 0 is true.
                Integer value = parseInputValue();
                // Check to see if !isValidGridIndex(value, configGrid.getWidth()).
                if (!isValidGridIndex(value, configGrid.getWidth()))
                    {
                    // Outcome: handle when !isValidGridIndex(value, configGrid.getWidth()) is true.
                        configErrorMessage = "Start X must be 0-" + (configGrid.getWidth() - 1) + ".";
                        return;
                    }
                startXValue = value;
              startGoalStep = 1;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }

        // Check to see if startGoalStep == 1.
        if (startGoalStep == 1)
            {
            // Outcome: handle when startGoalStep == 1 is true.
                Integer value = parseInputValue();
                // Check to see if !isValidGridIndex(value, configGrid.getHeight()).
                if (!isValidGridIndex(value, configGrid.getHeight()))
                    {
                    // Outcome: handle when !isValidGridIndex(value, configGrid.getHeight()) is true.
                       configErrorMessage = "Start Y must be 0-" + (configGrid.getHeight() - 1) + ".";
                        return;
                    }

                startYValue = value;
                startGoalStep = 2;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }

        // Check to see if startGoalStep == 2.
        if (startGoalStep == 2)
            {
            // Outcome: handle when startGoalStep == 2 is true.
                Integer value = parseInputValue();
                // Check to see if !isValidGridIndex(value, configGrid.getWidth()).
                if (!isValidGridIndex(value, configGrid.getWidth()))
                    {
                    // Outcome: handle when !isValidGridIndex(value, configGrid.getWidth()) is true.
                        configErrorMessage = "Goal X must be 0-" + (configGrid.getWidth() - 1) + ".";
                        return;
                    }
                goalXValue = value;

                startGoalStep = 3;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }
        // Check to see if startGoalStep == 3.
        if (startGoalStep == 3)

            {
            // Outcome: handle when startGoalStep == 3 is true.
                Integer value = parseInputValue();
                // Check to see if !isValidGridIndex(value, configGrid.getHeight()).
                if (!isValidGridIndex(value, configGrid.getHeight()))
                    {
                    // Outcome: handle when !isValidGridIndex(value, configGrid.getHeight()) is true.
                        configErrorMessage = "Goal Y must be 0-" + (configGrid.getHeight() - 1) + ".";
                        return;
                    }
                goalYValue = value;
                startGoalStep = 4;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }

        // Check to see if startGoalStep == 4.
        if (startGoalStep == 4)
            {
            // Outcome: handle when startGoalStep == 4 is true.
                // Check to see if startXValue == null || startYValue == null || goalXValue == null || goalYValue == null.
                if (startXValue == null || startYValue == null || goalXValue == null || goalYValue == null)
                    {
                    // Outcome: handle when startXValue == null || startYValue == null || goalXValue == null || goalYValue == null is true.
                        configErrorMessage = "Enter start and goal coordinates.";
                        return;
                    }
                // Check to see if startXValue.equals(goalXValue) && startYValue.equals(goalYValue).
                if (startXValue.equals(goalXValue) && startYValue.equals(goalYValue))
                    {
                    // Outcome: handle when startXValue.equals(goalXValue) && startYValue.equals(goalYValue) is true.
                        configErrorMessage = "Start and goal must differ.";
                        return;
                    }
                configStart = new GridPos(startXValue, startYValue);
                configGoal = new GridPos(goalXValue, goalYValue);
                configGrid.setTerrain(configStart, TerrainType.OPEN);
                configGrid.setTerrain(configGoal, TerrainType.OPEN);
                configState = ConfigState.TERRAIN;
                resetTerrainInputs();
            }
    }

    // Handle the terrain space.
    private void handleTerrainSpace()
    {
        // Check to see if terrainFinalizePrompt.
        if (terrainFinalizePrompt)
            {
            // Outcome: handle when terrainFinalizePrompt is true.
                Integer value = parseInputValue();
                // Check to see if value == null.
                if (value == null)
                    {
                    // Outcome: handle when value == null is true.
                       value = batchCountValue != null ? batchCountValue : 1;
                    }
                // Check to see if value < 1.
                if (value < 1)
                    {
                    // Outcome: handle when value < 1 is true.
                        configErrorMessage = "Batch count must be >= 1.";
                        return;
                    }
                batchCountValue = value;
                finishConfig();
                return;
            }
        // Check to see if terrainStep == 0.
        if (terrainStep == 0)
            {
            // Outcome: handle when terrainStep == 0 is true.
                // Check to see if inputBuffer.length() == 0.
                if (inputBuffer.length() == 0)
                    {
                    // Outcome: handle when inputBuffer.length() == 0 is true.
                        terrainFinalizePrompt = true;
                        configErrorMessage = null;
                        return;
                    }
                Integer value = parseInputValue();
                // Check to see if !isValidGridIndex(value, configGrid.getWidth()).
                if (!isValidGridIndex(value, configGrid.getWidth()))
                    {
                    // Outcome: handle when !isValidGridIndex(value, configGrid.getWidth()) is true.
                        configErrorMessage = "Cell X must be 0-" + (configGrid.getWidth() - 1) + ".";
                        return;
                    }
                terrainXValue = value;
                terrainStep = 1;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }
        // Check to see if terrainStep == 1.
        if (terrainStep == 1)
            {
            // Outcome: handle when terrainStep == 1 is true.
                Integer value = parseInputValue();
                // Check to see if !isValidGridIndex(value, configGrid.getHeight()).
                if (!isValidGridIndex(value, configGrid.getHeight()))
                    {
                    // Outcome: handle when !isValidGridIndex(value, configGrid.getHeight()) is true.
                        configErrorMessage = "Cell Y must be 0-" + (configGrid.getHeight() - 1) + ".";
                        return;
                    }
                terrainYValue = value;
                terrainStep = 2;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }
        // Check to see if terrainStep == 2.
        if (terrainStep == 2)
            {
            // Outcome: handle when terrainStep == 2 is true.
                Integer value = parseInputValue();
                TerrainType type = mapTerrainType(value);
                // Check to see if type == null.
                if (type == null)
                    {
                    // Outcome: handle when type == null is true.
                        configErrorMessage = "Terrain type must be 0-3.";
                        return;
                    }
                terrainTypeValue = value;
                terrainStep = 3;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }
        // Check to see if terrainStep == 3.
        if (terrainStep == 3)
            {
            // Outcome: handle when terrainStep == 3 is true.
                // Check to see if terrainXValue == null || terrainYValue == null || terrainTypeValue == null.
                if (terrainXValue == null || terrainYValue == null || terrainTypeValue == null)
                    {
                    // Outcome: handle when terrainXValue == null || terrainYValue == null || terrainTypeValue == null is true.
                        configErrorMessage = "Enter cell and terrain type.";
                        return;
                    }
                TerrainType type = mapTerrainType(terrainTypeValue);
                // Check to see if !applyTerrainChange(terrainXValue, terrainYValue, type).
                if (!applyTerrainChange(terrainXValue, terrainYValue, type))
                    {
                    // Outcome: handle when !applyTerrainChange(terrainXValue, terrainYValue, type) is true.
                        configErrorMessage = "Start/goal cells must remain open.";
                        return;
                    }
                terrainEdits++;
                lastTerrainChange = "Last: (" + terrainXValue + "," + terrainYValue + ") -> " + type.name();
                terrainStep = 0;
                terrainXValue = null;
                terrainYValue = null;
                terrainTypeValue = null;
                clearInputBuffer();
                configErrorMessage = null;
            }
    }

    // Run the finish config.
    private void finishConfig()
    {
        Map<String, Object> result = new HashMap<>();
        result.put(PathfindingConfigKeys.KEY_GRID, configGrid);
        result.put(PathfindingConfigKeys.KEY_START, configStart);
        result.put(PathfindingConfigKeys.KEY_GOAL, configGoal);
        result.put(PathfindingConfigKeys.KEY_BATCH_COUNT, batchCountValue != null ? batchCountValue : 1);
        result.put(PathfindingConfigKeys.KEY_BATCH_RANDOM, batchRandom);
        config = result;
        configState = ConfigState.COMPLETE;
    }

    // Apply the grid config.
    private void applyGridConfig()
    {
        int gridWidth = Math.max(1, GameConfig.PATHFINDING_DEFAULT_GRID_SIZE);
        int gridHeight = Math.max(1, GameConfig.PATHFINDING_DEFAULT_GRID_SIZE);
        configGrid = new GridMap(gridWidth, gridHeight);

        configWorldWidth = GameConfig.PATHFINDING_MIN_VIEWPORT_WIDTH;
        configWorldHeight = GameConfig.PATHFINDING_MIN_VIEWPORT_HEIGHT;

        configStyle = new Style();

        configStart = new GridPos(0, 0);
        configGoal = new GridPos(gridWidth - 1, gridHeight - 1);
        configGrid.setTerrain(configStart, TerrainType.OPEN);
        configGrid.setTerrain(configGoal, TerrainType.OPEN);

    }

    // Reset the start goal inputs.
    private void resetStartGoalInputs()

    {
        startGoalStep = 0;
        startXValue = null;
        startYValue = null;
        goalXValue = null;
        goalYValue = null;
        clearInputBuffer();
        configErrorMessage = null;
    }

    // Reset the terrain inputs.
    private void resetTerrainInputs()
    {
        terrainStep = 0;
        terrainXValue = null;
        terrainYValue = null;
        terrainTypeValue = null;
        terrainFinalizePrompt = false;
        terrainEdits = 0;
        lastTerrainChange = null;
        batchCountValue = null;
        batchRandom = false;
        clearInputBuffer();
        configErrorMessage = null;
        resetTerrainToOpen();

    }

    // Reset the terrain to open.
    private void resetTerrainToOpen()

    {
        // Check to see if configGrid == null.
        if (configGrid == null)
            {
            // Outcome: handle when configGrid == null is true.
                return;
            }
        for (int x = 0; x < configGrid.getWidth(); x++)
            {
                for (int y = 0; y < configGrid.getHeight(); y++)
                   {
                        configGrid.setTerrain(x, y, TerrainType.OPEN);
                    }
            }
        configGrid.setTerrain(configStart, TerrainType.OPEN);
        configGrid.setTerrain(configGoal, TerrainType.OPEN);
    }

    // Apply the terrain change.
    private boolean applyTerrainChange(int x, int y, TerrainType type)
    {
        // Check to see if configGrid == null.
        if (configGrid == null)
            {
            // Outcome: handle when configGrid == null is true.
                return false;
            }
        // Check to see if configStart != null && configStart.x == x && configStart.y == y.
        if (configStart != null && configStart.x == x && configStart.y == y)
            {
            // Outcome: handle when configStart != null && configStart.x == x && configStart.y == y is true.
                return false;
            }
        // Check to see if configGoal != null && configGoal.x == x && configGoal.y == y.
        if (configGoal != null && configGoal.x == x && configGoal.y == y)
            {
            // Outcome: handle when configGoal != null && configGoal.x == x && configGoal.y == y is true.
                return false;
            }
        configGrid.setTerrain(x, y, type);
        return true;
    }

    // Run the map terrain type.
    private TerrainType mapTerrainType(Integer value)
    {
        // Check to see if value == null.
        if (value == null)
            {
            // Outcome: handle when value == null is true.
                return null;
            }
        return switch (value)
        {
            case 0 -> TerrainType.OPEN;
            case 1 -> TerrainType.GRASSLAND;
            case 2 -> TerrainType.SWAMPLAND;
            case 3 -> TerrainType.OBSTACLE;
            default -> null;
        };

    }

    // Return whether valid grid index.
    private boolean isValidGridIndex(Integer value, int limit)
    {
        return value != null && value >= 0 && value < limit;
    }

    // Run the parse input value.
    private Integer parseInputValue()
    {
        // Check to see if inputBuffer.length() == 0.
        if (inputBuffer.length() == 0)
            {
            // Outcome: handle when inputBuffer.length() == 0 is true.
                return null;
            }
        try
            {
                return Integer.parseInt(inputBuffer.toString());
            }
        catch (NumberFormatException ex)
            {
                return null;

            }
    }

    // Run the clear input buffer.
    private void clearInputBuffer()
    {
        inputBuffer.setLength(0);
    }

    // Run the backspace input.
    private void backspaceInput()
    {
        int len = inputBuffer.length();
        // Check to see if len > 0.
        if (len > 0)
            {
            // Outcome: handle when len > 0 is true.
                inputBuffer.deleteCharAt(len - 1);
            }
    }

    // Run the current input text.
    private String currentInputText()
    {
        return inputBuffer.length() == 0 ? "_" : inputBuffer.toString();
    }

    // Run the format field.
    private String formatField(String label, Integer value, boolean active)
    {
        String display = active ? currentInputText() : (value == null ? "_" : value.toString());
        String prefix = active ? "> " : "  ";
        return prefix + label + ": " + display;
    }

    // Build the start goal lines.
    private String[] buildStartGoalLines()
    {
        String[] lines = new String[11 + (configErrorMessage == null ? 0 : 1)];
        int i = 0;
        lines[i++] = "Grid: " + configGrid.getWidth() + " x " + configGrid.getHeight();
        lines[i++] = "Enter start and goal cells.";
        lines[i++] = "Type digits, BACKSPACE to edit.";
        lines[i++] = "TAB: random start/goal.";
        lines[i++] = formatField("Start X", startXValue, startGoalStep == 0);
        lines[i++] = formatField("Start Y", startYValue, startGoalStep == 1);
        lines[i++] = formatField("Goal X", goalXValue, startGoalStep == 2);
        lines[i++] = formatField("Goal Y", goalYValue, startGoalStep == 3);
        // Check to see if startGoalStep == 4 && startXValue != null && startYValue != null && goalXValue != null && goalYValue != null.
        if (startGoalStep == 4 && startXValue != null && startYValue != null && goalXValue != null && goalYValue != null)
            {
            // Outcome: handle when startGoalStep == 4 && startXValue != null && startYValue != null && goalXValue != null && goalYValue != null is true.
                lines[i++] = "Confirm Start=(" + startXValue + "," + startYValue + ") "
                    + "Goal=(" + goalXValue + "," + goalYValue + ")?";
                lines[i++] = "SPACE: yes | ESC: reset.";
            }
        // Check for the backup condition.
        else
           {
            // Outcome: handle when previous conditions are false.
                lines[i++] = "SPACE: confirm value | ESC: reset.";
            }
        // Check to see if configErrorMessage != null.
        if (configErrorMessage != null)
            {
            // Outcome: handle when configErrorMessage != null is true.
                lines[i++] = "Error: " + configErrorMessage;
            }
        return trimLines(lines, i);
    }

    // Build the terrain lines.
    private String[] buildTerrainLines()
    {
        // Check to see if terrainFinalizePrompt.
        if (terrainFinalizePrompt)
            {
            // Outcome: handle when terrainFinalizePrompt is true.
                String[] lines = new String[9 + (configErrorMessage == null ? 0 : 1)];
                int i = 0;
                lines[i++] = "Grid: " + configGrid.getWidth() + " x " + configGrid.getHeight()
                    + " | Start=(" + configStart.x + "," + configStart.y + ") Goal=(" + configGoal.x + "," + configGoal.y + ")";
                lines[i++] = "Edits: " + terrainEdits;
                // Check to see if lastTerrainChange != null.
                if (lastTerrainChange != null)
                    {
                    // Outcome: handle when lastTerrainChange != null is true.
                        lines[i++] = lastTerrainChange;
                    }
                lines[i++] = formatField("Batch count", batchCountValue, true);
                lines[i++] = "TAB: random batch (random start/goal/terrain).";
                lines[i++] = "SPACE: start | ESC: reset.";
                // Check to see if configErrorMessage != null.
                if (configErrorMessage != null)
                    {
                    // Outcome: handle when configErrorMessage != null is true.
                        lines[i++] = "Error: " + configErrorMessage;
                    }
               return trimLines(lines, i);
            }

        String[] lines = new String[13 + (configErrorMessage == null ? 0 : 1)];
        int i = 0;
        lines[i++] = "Grid: " + configGrid.getWidth() + " x " + configGrid.getHeight()
            + " | Start=(" + configStart.x + "," + configStart.y + ") Goal=(" + configGoal.x + "," + configGoal.y + ")";
        lines[i++] = "Set terrain (0=open, 1=grass, 2=swamp, 3=obstacle).";
        lines[i++] = "Type digits, BACKSPACE to edit.";
        lines[i++] = "TAB: random terrain.";
        lines[i++] = formatField("Cell X", terrainXValue, terrainStep == 0);
        lines[i++] = formatField("Cell Y", terrainYValue, terrainStep == 1);
        lines[i++] = formatField("Type", terrainTypeValue, terrainStep == 2);
       // Check to see if terrainStep == 3 && terrainXValue != null && terrainYValue != null && terrainTypeValue != null.
       if (terrainStep == 3 && terrainXValue != null && terrainYValue != null && terrainTypeValue != null)
            {
           // Outcome: handle when terrainStep == 3 && terrainXValue != null && terrainYValue != null && terrainTypeValue != null is true.
                TerrainType type = mapTerrainType(terrainTypeValue);
                lines[i++] = "Confirm Cell=(" + terrainXValue + "," + terrainYValue + ") -> "
                    + (type == null ? "?" : type.name()) + "?";
                lines[i++] = "SPACE: yes | ESC: reset.";
            }
        // Check for the backup condition.
        else
            {
            // Outcome: handle when previous conditions are false.
                lines[i++] = "SPACE: confirm value | ESC: reset.";
                lines[i++] = "SPACE with empty Cell X: finish setup.";
            }
        // Check to see if lastTerrainChange != null.
        if (lastTerrainChange != null)
            {
            // Outcome: handle when lastTerrainChange != null is true.
                lines[i++] = lastTerrainChange;
            }
        // Check to see if configErrorMessage != null.
        if (configErrorMessage != null)
            {
            // Outcome: handle when configErrorMessage != null is true.
                lines[i++] = "Error: " + configErrorMessage;
            }
        return trimLines(lines, i);
    }

    // Run the trim lines.
    private String[] trimLines(String[] lines, int count)
    {
        // Check to see if count == lines.length.
        if (count == lines.length)
            {
            // Outcome: handle when count == lines.length is true.
                return lines;
            }
        String[] trimmed = new String[count];
        System.arraycopy(lines, 0, trimmed, 0, count);
        return trimmed;
    }
}

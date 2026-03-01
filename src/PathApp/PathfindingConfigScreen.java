package PathApp;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import Orchestration.ConfigScreen;
import Orchestration.GameConfig;
import Orchestration.OverlayRenderer;
import Orchestration.Style;
import Pathfinding.GridMap;
import Pathfinding.GridPos;
import Pathfinding.TerrainType;

// PathfindingConfigScreen manages the configuration flow before a pathfinding run.
public class PathfindingConfigScreen implements ConfigScreen
{
    private enum ConfigState
    {
        START_GOAL,
        TERRAIN,
        COMPLETE
    }

    private static final int MAX_INPUT_DIGITS = 3;

    private ConfigState configState = ConfigState.START_GOAL;
    private final StringBuilder inputBuffer = new StringBuilder();
    private String configErrorMessage;
    private GridMap configGrid;
    private final Style configStyle;
    private final GridRenderer gridRenderer;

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

    private Map<String, Object> config = Collections.emptyMap();

    // Construct the pathfinding config screen.
    public PathfindingConfigScreen()
    {
        this.configStyle = new Style();
        this.gridRenderer = new GridRenderer(GameConfig.PATHFINDING_CELL_SIZE, configStyle);
        reset();
    }

    // Advance the config flow (no-op for now).
    @Override
    public void update(double dt)
    {
    }

    // Render the configuration screen over the grid preview.
    @Override
    public void render(Graphics2D g2, OverlayRenderer overlayRenderer)
    {
        if (g2 == null || overlayRenderer == null)
            {
                return;
            }
        if (configGrid == null)
            {
                applyGridConfig();
            }
        Dimension size = getPreferredSize();
        gridRenderer.setLayerVisibility(
            true,
            true,
            false,
            false,
            false,
            false,
            false,
            true
        );
        gridRenderer.draw(g2, configGrid, null, configStart, configGoal);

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

        overlayRenderer.drawInstructionOverlay(
            g2,
            size.width,
            size.height,
            titleText,
            headerText,
            lines
        );
    }

    // Handle key pressed input for the configuration flow.
    @Override
    public void keyPressed(KeyEvent e)
    {
        if (e == null || configState == ConfigState.COMPLETE)
            {
                return;
            }
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_TAB)
            {
                handleRandom();
                return;
            }
        if (code == KeyEvent.VK_ESCAPE)
            {
                resetCurrentScreen();
                return;
            }
        if (code == KeyEvent.VK_BACK_SPACE)
            {
                backspaceInput();
                return;
            }
        if (code != KeyEvent.VK_SPACE)
            {
                return;
            }

        switch (configState)
        {
            case START_GOAL -> handleStartGoalSpace();
            case TERRAIN -> handleTerrainSpace();
            default -> { }
        }
    }

    // Handle numeric input for the current config prompt.
    @Override
    public void keyTyped(KeyEvent e)
    {
        if (e == null || configState == ConfigState.COMPLETE)
            {
                return;
            }
        char c = e.getKeyChar();
        if (Character.isDigit(c))
            {
                if (inputBuffer.length() < MAX_INPUT_DIGITS)
                    {
                        inputBuffer.append(c);
                    }
                return;
            }
        if (c == '\b')
            {
                backspaceInput();
            }
    }

    // Return whether the config flow is complete.
    @Override
    public boolean isComplete()
    {
        return configState == ConfigState.COMPLETE;
    }

    // Return the finalized configuration map.
    @Override
    public Map<String, Object> getConfig()
    {
        return config;
    }

    // Reset the configuration flow back to defaults.
    @Override
    public void reset()
    {
        applyGridConfig();
        configState = ConfigState.START_GOAL;
        resetStartGoalInputs();
        config = Collections.emptyMap();
    }

    // Return the preferred viewport size for configuration.
    @Override
    public Dimension getPreferredSize()
    {
        return new Dimension(GameConfig.PATHFINDING_MIN_VIEWPORT_WIDTH, GameConfig.PATHFINDING_MIN_VIEWPORT_HEIGHT);
    }

    // Return the background color for the config flow.
    @Override
    public Color getBackgroundColor()
    {
        return configStyle.panelBackgroundColor;
    }

    // Return the UI style for the config overlay.
    @Override
    public Style getUiStyle()
    {
        return configStyle;
    }

    // Handle the randomization hotkey.
    private void handleRandom()
    {
        if (configGrid == null)
            {
                return;
            }
        if (configState == ConfigState.START_GOAL)
            {
                GridPos[] pair = RandomGridGenerator.generateRandomStartGoal(configGrid);
                configStart = pair[0];
                configGoal = pair[1];
                startXValue = configStart.x;
                startYValue = configStart.y;
                goalXValue = configGoal.x;
                goalYValue = configGoal.y;
                startGoalStep = 4;
                configErrorMessage = null;
                return;
            }
        if (configState == ConfigState.TERRAIN)
            {
                if (terrainFinalizePrompt)
                    {
                        batchRandom = !batchRandom;
                        lastTerrainChange = "Batch random: " + (batchRandom ? "ON" : "OFF");
                        return;
                    }
                RandomGridGenerator.generateRandomTerrain(configGrid, configStart, configGoal);
                terrainEdits++;
                lastTerrainChange = "Random terrain applied.";
                configErrorMessage = null;
            }
    }

    // Reset the current screen inputs (start/goal or terrain).
    private void resetCurrentScreen()
    {
        switch (configState)
        {
            case START_GOAL -> resetStartGoalInputs();
            case TERRAIN -> resetTerrainInputs();
            default -> { }
        }
    }

    // Handle the start/goal screen SPACE press.
    private void handleStartGoalSpace()
    {
        if (startGoalStep == 0)
            {
                Integer value = parseInputValue();
                if (!isValidGridIndex(value, configGrid.getWidth()))
                    {
                        configErrorMessage = "Start X must be 0-" + (configGrid.getWidth() - 1) + ".";
                        return;
                    }
                startXValue = value;
                startGoalStep = 1;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }
        if (startGoalStep == 1)
            {
                Integer value = parseInputValue();
                if (!isValidGridIndex(value, configGrid.getHeight()))
                    {
                        configErrorMessage = "Start Y must be 0-" + (configGrid.getHeight() - 1) + ".";
                        return;
                    }
                startYValue = value;
                startGoalStep = 2;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }
        if (startGoalStep == 2)
            {
                Integer value = parseInputValue();
                if (!isValidGridIndex(value, configGrid.getWidth()))
                    {
                        configErrorMessage = "Goal X must be 0-" + (configGrid.getWidth() - 1) + ".";
                        return;
                    }
                goalXValue = value;
                startGoalStep = 3;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }
        if (startGoalStep == 3)
            {
                Integer value = parseInputValue();
                if (!isValidGridIndex(value, configGrid.getHeight()))
                    {
                        configErrorMessage = "Goal Y must be 0-" + (configGrid.getHeight() - 1) + ".";
                        return;
                    }
                goalYValue = value;
                startGoalStep = 4;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }
        if (startGoalStep == 4)
            {
                if (startXValue == null || startYValue == null || goalXValue == null || goalYValue == null)
                    {
                        configErrorMessage = "Enter start and goal coordinates.";
                        return;
                    }
                if (startXValue.equals(goalXValue) && startYValue.equals(goalYValue))
                    {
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

    // Handle the terrain screen SPACE press.
    private void handleTerrainSpace()
    {
        if (terrainFinalizePrompt)
            {
                Integer value = parseInputValue();
                if (value == null)
                    {
                        value = batchCountValue != null ? batchCountValue : 1;
                    }
                if (value < 1)
                    {
                        configErrorMessage = "Batch count must be >= 1.";
                        return;
                    }
                batchCountValue = value;
                finishConfig();
                return;
            }
        if (terrainStep == 0)
            {
                if (inputBuffer.length() == 0)
                    {
                        terrainFinalizePrompt = true;
                        configErrorMessage = null;
                        return;
                    }
                Integer value = parseInputValue();
                if (!isValidGridIndex(value, configGrid.getWidth()))
                    {
                        configErrorMessage = "Cell X must be 0-" + (configGrid.getWidth() - 1) + ".";
                        return;
                    }
                terrainXValue = value;
                terrainStep = 1;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }
        if (terrainStep == 1)
            {
                Integer value = parseInputValue();
                if (!isValidGridIndex(value, configGrid.getHeight()))
                    {
                        configErrorMessage = "Cell Y must be 0-" + (configGrid.getHeight() - 1) + ".";
                        return;
                    }
                terrainYValue = value;
                terrainStep = 2;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }
        if (terrainStep == 2)
            {
                Integer value = parseInputValue();
                TerrainType type = mapTerrainType(value);
                if (type == null)
                    {
                        configErrorMessage = "Terrain type must be 0-3.";
                        return;
                    }
                terrainTypeValue = value;
                terrainStep = 3;
                clearInputBuffer();
                configErrorMessage = null;
                return;
            }
        if (terrainStep == 3)
            {
                if (terrainXValue == null || terrainYValue == null || terrainTypeValue == null)
                    {
                        configErrorMessage = "Enter cell and terrain type.";
                        return;
                    }
                TerrainType type = mapTerrainType(terrainTypeValue);
                if (!applyTerrainChange(terrainXValue, terrainYValue, type))
                    {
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

    // Finalize the config map when input is complete.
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

    // Initialize a fresh grid and defaults.
    private void applyGridConfig()
    {
        int gridWidth = Math.max(1, GameConfig.PATHFINDING_DEFAULT_GRID_SIZE);
        int gridHeight = Math.max(1, GameConfig.PATHFINDING_DEFAULT_GRID_SIZE);
        configGrid = new GridMap(gridWidth, gridHeight);
        configStart = new GridPos(0, 0);
        configGoal = new GridPos(gridWidth - 1, gridHeight - 1);
        configGrid.setTerrain(configStart, TerrainType.OPEN);
        configGrid.setTerrain(configGoal, TerrainType.OPEN);
    }

    // Reset the start/goal input state.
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

    // Reset terrain input state and terrain cells.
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

    // Reset all terrain tiles to open.
    private void resetTerrainToOpen()
    {
        if (configGrid == null)
            {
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

    // Apply a terrain change if it does not override start/goal.
    private boolean applyTerrainChange(int x, int y, TerrainType type)
    {
        if (configGrid == null)
            {
                return false;
            }
        if (configStart != null && configStart.x == x && configStart.y == y)
            {
                return false;
            }
        if (configGoal != null && configGoal.x == x && configGoal.y == y)
            {
                return false;
            }
        configGrid.setTerrain(x, y, type);
        return true;
    }

    // Map numeric input to terrain types.
    private TerrainType mapTerrainType(Integer value)
    {
        if (value == null)
            {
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

    // Return whether a value is a valid grid index.
    private boolean isValidGridIndex(Integer value, int limit)
    {
        return value != null && value >= 0 && value < limit;
    }

    // Parse the current input buffer into an integer.
    private Integer parseInputValue()
    {
        if (inputBuffer.length() == 0)
            {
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

    // Clear the input buffer.
    private void clearInputBuffer()
    {
        inputBuffer.setLength(0);
    }

    // Remove the last character from the input buffer.
    private void backspaceInput()
    {
        int len = inputBuffer.length();
        if (len > 0)
            {
                inputBuffer.deleteCharAt(len - 1);
            }
    }

    // Return the current input text with a placeholder if empty.
    private String currentInputText()
    {
        return inputBuffer.length() == 0 ? "_" : inputBuffer.toString();
    }

    // Format a label + input value for display.
    private String formatField(String label, Integer value, boolean active)
    {
        String display = active ? currentInputText() : (value == null ? "_" : value.toString());
        String prefix = active ? "> " : "  ";
        return prefix + label + ": " + display;
    }

    // Build the lines for the start/goal config screen.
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
        if (startGoalStep == 4 && startXValue != null && startYValue != null && goalXValue != null && goalYValue != null)
            {
                lines[i++] = "Confirm Start=(" + startXValue + "," + startYValue + ") "
                    + "Goal=(" + goalXValue + "," + goalYValue + ")?";
                lines[i++] = "SPACE: yes | ESC: reset.";
            }
        // Check for the backup condition.
        else
            {
                lines[i++] = "SPACE: confirm value | ESC: reset.";
            }
        if (configErrorMessage != null)
            {
                lines[i++] = "Error: " + configErrorMessage;
            }
        return trimLines(lines, i);
    }

    // Build the lines for the terrain config screen.
    private String[] buildTerrainLines()
    {
        if (terrainFinalizePrompt)
            {
                String[] lines = new String[9 + (configErrorMessage == null ? 0 : 1)];
                int i = 0;
                lines[i++] = "Grid: " + configGrid.getWidth() + " x " + configGrid.getHeight()
                    + " | Start=(" + configStart.x + "," + configStart.y + ") Goal=(" + configGoal.x + "," + configGoal.y + ")";
                lines[i++] = "Edits: " + terrainEdits;
                if (lastTerrainChange != null)
                    {
                        lines[i++] = lastTerrainChange;
                    }
                lines[i++] = formatField("Batch count", batchCountValue, true);
                lines[i++] = "TAB: random batch (" + (batchRandom ? "ON" : "OFF") + ").";
                lines[i++] = "SPACE: start | ESC: reset.";
                if (configErrorMessage != null)
                    {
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
        if (terrainStep == 3 && terrainXValue != null && terrainYValue != null && terrainTypeValue != null)
            {
                TerrainType type = mapTerrainType(terrainTypeValue);
                lines[i++] = "Confirm Cell=(" + terrainXValue + "," + terrainYValue + ") -> "
                    + (type == null ? "?" : type.name()) + "?";
                lines[i++] = "SPACE: yes | ESC: reset.";
            }
        // Check for the backup condition.
        else
            {
                lines[i++] = "SPACE: confirm value | ESC: reset.";
                lines[i++] = "SPACE with empty Cell X: finish setup.";
            }
        if (lastTerrainChange != null)
            {
                lines[i++] = lastTerrainChange;
            }
        if (configErrorMessage != null)
            {
                lines[i++] = "Error: " + configErrorMessage;
            }
        return trimLines(lines, i);
    }

    // Trim a line array to the active count.
    private String[] trimLines(String[] lines, int count)
    {
        if (count == lines.length)
            {
                return lines;
            }
        String[] trimmed = new String[count];
        System.arraycopy(lines, 0, trimmed, 0, count);
        return trimmed;
    }
}


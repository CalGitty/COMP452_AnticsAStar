package PathApp;

import java.awt.*;
import java.awt.image.*;
import java.util.List;

import Pathfinding.AStarSearch;
import Pathfinding.CellType;
import Pathfinding.GridCell;
import Pathfinding.GridMap;
import Pathfinding.GridPos;
import Pathfinding.SearchStatus;
import Pathfinding.TerrainType;
import Orchestration.Style;

// GridRenderer draws the grid, terrain, and A* overlays for the pathfinding app.
// It is used by PathfindingWorld and config screens to render grid-based visuals.
public class GridRenderer
{
    private final int cellWidth;
    private final int cellHeight;
    private final Style style;
    private final Font scoreFont;
    private final BasicStroke pathStroke;
    private final BasicStroke pointerStroke;
    private final CellVisualRegistry visualRegistry;

    private boolean showTerrain = true;
    private boolean showGridLines = true;
    private boolean showOpenClosed = true;
    private boolean showParentPointers = true;
    private boolean showScores = true;
    private boolean showPath = true;
    private boolean showCurrent = true;
    private boolean showStartGoal = true;

    // Construct a renderer with square cells and default styling.
    public GridRenderer(int cellSize)
    {
        this(cellSize, cellSize, null);
    }

    // Construct a renderer with square cells and the provided style.
    public GridRenderer(int cellSize, Style style)
    {
        this(cellSize, cellSize, style);
    }

    // Construct a renderer with explicit cell size and optional style.
    public GridRenderer(int cellWidth, int cellHeight, Style style)
    {
        // Compute clamped cell size to avoid zero or negative dimensions.
        this.cellWidth = Math.max(1, cellWidth);
        this.cellHeight = Math.max(1, cellHeight);

        Style activeStyle = style != null ? style : new Style();
        this.style = activeStyle;
        // Compute a minimum readable score size.
        int scoreSize = Math.max(10, activeStyle.fontSizeBody);
        this.scoreFont = activeStyle.buildFont(Font.PLAIN, scoreSize);

        this.pathStroke = new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        this.pointerStroke = new BasicStroke(1f);
        this.visualRegistry = new CellVisualRegistry();
        registerDefaultVisuals();
    }

    // Register default terrain visuals for the base pathfinding tiles.
    private void registerDefaultVisuals()
    {
        visualRegistry.register(TerrainType.OPEN, CellVisual.ofColor(style.gridOpenColor));
        visualRegistry.register(TerrainType.GRASSLAND, CellVisual.ofColor(style.gridGrassColor));
        visualRegistry.register(TerrainType.SWAMPLAND, CellVisual.ofColor(style.gridSwampColor));
        visualRegistry.register(TerrainType.OBSTACLE, CellVisual.ofColor(style.gridObstacleColor));
        visualRegistry.setDefaultColor(style.gridOpenColor);
    }

    // Expose the visual registry so callers can swap terrain visuals.
    // Output: the CellVisualRegistry instance.
    public CellVisualRegistry getVisualRegistry()
    {
        return visualRegistry;
    }

    // Draw the grid, terrain, overlays, and markers.
    public void draw(Graphics2D graphics, GridMap grid, AStarSearch search, GridPos start, GridPos goal)
    {
        if (grid == null)
            {
                return;
            }

        if (showTerrain)
            {
                drawTerrain(graphics, grid);
            }
        if (showGridLines)
            {
                drawGridLines(graphics, grid);
            }
        if (search != null)
            {
                if (showOpenClosed)
                    {
                        drawOpenClosed(graphics, grid, search);
                    }
                if (showParentPointers)
                    {
                        drawParentPointers(graphics, grid, search);
                    }
                if (showScores)
                    {
                        drawScores(graphics, grid, search);
                    }
                if (showPath)
                    {
                        drawPath(graphics, search);
                    }
                if (showCurrent)
                    {
                        drawCurrent(graphics, search);
                    }
            }
        if (showStartGoal)
            {
                drawStartGoal(graphics, start, goal);
            }
    }

    // Toggle which layers are visible for the current render pass.
    public void setLayerVisibility(
        boolean showTerrain,
        boolean showGridLines,
        boolean showOpenClosed,
        boolean showParentPointers,
        boolean showScores,
        boolean showPath,
        boolean showCurrent,
        boolean showStartGoal)
    {
        this.showTerrain = showTerrain;
        this.showGridLines = showGridLines;
        this.showOpenClosed = showOpenClosed;
        this.showParentPointers = showParentPointers;
        this.showScores = showScores;
        this.showPath = showPath;
        this.showCurrent = showCurrent;
        this.showStartGoal = showStartGoal;
    }

    // Draw base terrain tiles or terrain sprites.
    private void drawTerrain(Graphics2D graphics, GridMap grid)
    {
        for (int x = 0; x < grid.getWidth(); x++)
            {
                for (int y = 0; y < grid.getHeight(); y++)
                    {
                        CellType terrain = grid.getTerrain(x, y);
                        CellVisual visual = visualRegistry.get(terrain);
                        BufferedImage sprite = visual != null ? visual.getSprite() : null;
                        if (sprite != null)
                            {
                                graphics.drawImage(sprite, x * cellWidth, y * cellHeight, cellWidth, cellHeight, null);
                            }
                        // Check for the backup condition.
                        else
                            {
                                // Compute the color from the visual or terrain default.
                                Color color = visual != null && visual.getColor() != null
                                    ? visual.getColor()
                                    : getTerrainColor(terrain);
                                graphics.setColor(color);
                                graphics.fillRect(x * cellWidth, y * cellHeight, cellWidth, cellHeight);
                            }
                    }
            }
    }

    // Draw the base grid line overlay.
    private void drawGridLines(Graphics2D graphics, GridMap grid)
    {
        graphics.setColor(style.gridLineColor);
        for (int x = 0; x <= grid.getWidth(); x++)
            {
                // Compute the screen-space X coordinate for the grid line.
                int sx = x * cellWidth;
                graphics.drawLine(sx, 0, sx, grid.getHeight() * cellHeight);
            }
        for (int y = 0; y <= grid.getHeight(); y++)
            {
                // Compute the screen-space Y coordinate for the grid line.
                int sy = y * cellHeight;
                graphics.drawLine(0, sy, grid.getWidth() * cellWidth, sy);
            }
    }

    // Draw open and closed set overlays.
    private void drawOpenClosed(Graphics2D graphics, GridMap grid, AStarSearch search)
    {
        for (int x = 0; x < grid.getWidth(); x++)
            {
                for (int y = 0; y < grid.getHeight(); y++)
                    {
                        if (search.isClosed(x, y))
                            {
                                graphics.setColor(style.gridClosedSetColor);
                                graphics.fillRect(x * cellWidth, y * cellHeight, cellWidth, cellHeight);
                            }
                        else if (search.isInOpen(x, y))
                            {
                                graphics.setColor(style.gridOpenSetColor);
                                graphics.fillRect(x * cellWidth, y * cellHeight, cellWidth, cellHeight);
                            }
                    }
            }
    }

    // Draw the current expanded node highlight.
    private void drawCurrent(Graphics2D graphics, AStarSearch search)
    {
        GridCell current = search.getCurrent();
        if (current == null)
            {
                return;
            }

        graphics.setColor(style.gridCurrentColor);
        java.awt.Stroke prior = graphics.getStroke();
        graphics.setStroke(new BasicStroke(2f));
        graphics.drawRect(current.x * cellWidth, current.y * cellHeight, cellWidth, cellHeight);
        graphics.setStroke(prior);
    }

    // Draw the start and goal markers.
    private void drawStartGoal(Graphics2D graphics, GridPos start, GridPos goal)
    {
        if (start != null)
            {
                graphics.setColor(style.gridStartColor);
                graphics.fillRect(start.x * cellWidth, start.y * cellHeight, cellWidth, cellHeight);
            }
        if (goal != null)
            {
                graphics.setColor(style.gridGoalColor);
                graphics.fillRect(goal.x * cellWidth, goal.y * cellHeight, cellWidth, cellHeight);
            }
    }

    // Draw parent pointer lines for the closed set.
    private void drawParentPointers(Graphics2D graphics, GridMap grid, AStarSearch search)
    {
        graphics.setColor(style.gridPointerColor);
        graphics.setStroke(pointerStroke);
        for (int x = 0; x < grid.getWidth(); x++)
            {
                for (int y = 0; y < grid.getHeight(); y++)
                    {
                        if (!search.isClosed(x, y))
                            {
                                continue;
                            }
                        GridCell parent = search.getCameFrom(x, y);
                        if (parent == null)
                            {
                                continue;
                            }
                        // Compute screen-space endpoints for the pointer line.
                        int x1 = x * cellWidth + cellWidth / 2;
                        int y1 = y * cellHeight + cellHeight / 2;
                        int x2 = parent.x * cellWidth + cellWidth / 2;
                        int y2 = parent.y * cellHeight + cellHeight / 2;
                        graphics.drawLine(x1, y1, x2, y2);
                    }
            }
    }

    // Draw gScore values for visited cells.
    private void drawScores(Graphics2D graphics, GridMap grid, AStarSearch search)
    {
        graphics.setFont(scoreFont);
        graphics.setColor(style.gridScoreColor);
        for (int x = 0; x < grid.getWidth(); x++)
            {
                for (int y = 0; y < grid.getHeight(); y++)
                    {
                        if (!search.isClosed(x, y) && !search.isInOpen(x, y))
                            {
                                continue;
                            }
                        double gScore = search.getGScore(x, y);
                        if (Double.isInfinite(gScore))
                            {
                                continue;
                            }
                        String text = String.format("%.0f", gScore);
                        graphics.drawString(text, x * cellWidth + 3, y * cellHeight + 12);
                    }
            }
    }

    // Draw the final path when the goal is found.
    private void drawPath(Graphics2D graphics, AStarSearch search)
    {
        if (search.getStatus() != SearchStatus.FOUND)
            {
                return;
            }

        List<GridCell> path = search.getPath();
        if (path.isEmpty())
            {
                return;
            }

        graphics.setColor(style.gridPathColor);
        graphics.setStroke(pathStroke);
        for (int i = 1; i < path.size(); i++)
            {
                GridCell a = path.get(i - 1);
                GridCell b = path.get(i);
                // Compute the center points for each path segment.
                int ax = a.x * cellWidth + cellWidth / 2;
                int ay = a.y * cellHeight + cellHeight / 2;
                int bx = b.x * cellWidth + cellWidth / 2;
                int by = b.y * cellHeight + cellHeight / 2;
                graphics.drawLine(ax, ay, bx, by);
            }
    }

    // Map terrain types to their render colors.
    private Color getTerrainColor(CellType terrain)
    {
        if (terrain == null)
            {
                return style.gridOpenColor;
            }
        if (terrain instanceof TerrainType type)
            {
                return switch (type)
                {
                    case OPEN -> style.gridOpenColor;
                    case GRASSLAND -> style.gridGrassColor;
                    case SWAMPLAND -> style.gridSwampColor;
                    case OBSTACLE -> style.gridObstacleColor;
                };
            }
        return style.gridOpenColor;
    }
}


package Orchestration;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import Data.Vector2;
import Entity.Agent;
import PathApp.GridRenderer;
import Pathfinding.SearchStatus;

// OverlayRenderer draws overlay layers on top of the main view.
// Overlay context can be the start screen - draws a transparent rect and strings, covers the full viewport, occurs on start and reset.
// Overlay context can be a config screen - draws a rect and strings, covers the full viewport, done before a round when config exists.
// Overlay context can be an HUD component - draws a rect and strings anchored to a constrained area.
// Overlay context can be summary components - draws a rect and strings anchored to a constrained area.
// Overlay context can be a legend - draws a rect and strings.
// Style standards are used for all of the above in Style.java (spacing, line, font sizes, colors).
// Only the string values vary; layouts are not dynamic.
public class OverlayRenderer
{
    private final Style style;
    private final GridRenderer gridRenderer;
    private final AgentRenderer agentRenderer;

    private static final String[] LEGEND_LABELS = new String[]
    {
        "Start",
        "Goal",
        "Current",
        "Open set",
        "Closed set",
        "Path",
        "Open terrain",
        "Grass",
        "Swamp",
        "Obstacle"
    };

    // Construct the overlay renderer.
    public OverlayRenderer(Style style)
    {
        Style activeStyle = style != null ? style : new Style();
        this.style = activeStyle;
        this.gridRenderer = new GridRenderer(GameConfig.PATHFINDING_CELL_SIZE, activeStyle);
        this.agentRenderer = new AgentRenderer(GameConfig.PATHFINDING_CELL_SIZE);
    }

    // Construct the overlay renderer.
    public OverlayRenderer()
    {
        this(new Style());
    }

    // Draw the grid, terrain, and search overlays.
    public void drawGrid(Graphics2D graphics, RenderContext.GridContext context)
    {
        // Check to see if graphics == null || context == null.
        if (graphics == null || context == null)
            {
            // Outcome: handle when graphics == null || context == null is true.
                return;
            }
        gridRenderer.draw(graphics, context.getGrid(), context.getSearch(), context.getStart(), context.getGoal());
    }

    // Draw the configuration screen (grid + instructions).
    public void drawConfig(Graphics2D graphics, RenderContext.ConfigContext context)
    {
        // Check to see if graphics == null || context == null.
        if (graphics == null || context == null)
            {
            // Outcome: handle when graphics == null || context == null is true.
                return;
            }
        gridRenderer.draw(graphics, context.getGrid(), null, context.getStart(), context.getGoal());
        drawInstructionOverlay(
            graphics,
            context.getWidth(),
            context.getHeight(),
            context.getTitle(),
            context.getHeader(),
            context.getLines()
        );
    }

    // Draw the current search agent as a sprite overlay.
    public void drawAgent(Graphics2D graphics, RenderContext.AgentContext context)
    {
        // Check to see if graphics == null || context == null.
        if (graphics == null || context == null)
            {
            // Outcome: handle when graphics == null || context == null is true.
                return;
            }
        Agent agent = context.getAgent();
        // Check to see if agent == null.
        if (agent == null)
            {
            // Outcome: handle when agent == null is true.
                return;
            }
        agentRenderer.drawAgent(graphics, agent, context.getFrames(), context.getFrameIndex(), context.getRenderSize());
    }

    // Draw the HUD panel and status lines.
    public void drawHud(Graphics2D graphics, RenderContext.HudContext context)
    {
        // Check to see if graphics == null || context == null.
        if (graphics == null || context == null)
            {
            // Outcome: handle when graphics == null || context == null is true.
                return;
            }
        String[] lines = context.getLines();
        // Check to see if lines == null.
        if (lines == null)
            {
            // Outcome: handle when lines == null is true.
                return;
            }
        int panelWidth = context.getPanelWidth();
        // Check to see if panelWidth == 0.
        if (panelWidth == 0)
            {
            // Outcome: handle when panelWidth == 0 is true.
                return;
            }
        Vector2 anchor = context.getAnchor();
        int padding = style.line;
        int height = context.getLineCount() * style.line + padding * 2;
        int x = (int) Math.round(anchor.x);
        int y = (int) Math.round(anchor.y);
        graphics.setColor(style.hudPanelColor);
        graphics.fillRect(x - padding, y - padding, panelWidth + padding * 2, height);
        graphics.setColor(style.hudTextColor);
        graphics.setFont(style.bodyFont);
        int lineY = y;
        for (String line : lines)
            {
            // Check to see if line != null.
                if (line != null)
                    {
                    // Outcome: handle when line != null is true.
                        graphics.drawString(line, x, lineY);
                    }
                lineY += style.line;
            }
    }

    // Draw the legend panel listing terrain and overlay colors.
    public void drawLegend(Graphics2D graphics, RenderContext.LegendContext context)
    {
        // Check to see if graphics == null || context == null.
        if (graphics == null || context == null)
            {
            // Outcome: handle when graphics == null || context == null is true.
                return;
            }
        int panelWidth = context.getPanelWidth();
        // Check to see if panelWidth == 0.
        if (panelWidth == 0)
            {
            // Outcome: handle when panelWidth == 0 is true.
                return;
            }
        Vector2 anchor = context.getAnchor();
        int padding = style.line;
        int x = (int) Math.round(anchor.x);
        int y = (int) Math.round(anchor.y);
        int box = Math.max(10, style.fontSizeBody);
        int height = LEGEND_LABELS.length * style.line + padding * 2;
        graphics.setColor(style.hudPanelColor);
        graphics.fillRect(x - padding, y - padding, panelWidth + padding * 2, height);
        graphics.setFont(style.bodyFont);
        graphics.setColor(style.hudTextColor);
        Color[] colors = new Color[]
        {
            style.gridStartColor,
            style.gridGoalColor,
            style.gridCurrentColor,
            style.gridOpenSetColor,
            style.gridClosedSetColor,
            style.gridPathColor,
            style.gridOpenColor,
            style.gridGrassColor,
            style.gridSwampColor,
            style.gridObstacleColor
        };
        int lineY = y;
        for (int i = 0; i < LEGEND_LABELS.length; i++)
            {
                graphics.setColor(colors[i]);
                graphics.fillRect(x, lineY - box + 2, box, box);
                graphics.setColor(style.hudTextColor);
                graphics.drawString(LEGEND_LABELS[i], x + box + 6, lineY);
                lineY += style.line;
            }
    }

    // Draw the completion summary overlay when the search ends.
    public void drawSummary(Graphics2D graphics, RenderContext.SummaryContext context)
    {
        // Check to see if graphics == null || context == null.
        if (graphics == null || context == null)
            {
            // Outcome: handle when graphics == null || context == null is true.
                return;
            }
        SearchStatus status = context.getStatus();
        // Check to see if status == null.
        if (status == null)
            {
            // Outcome: handle when status == null is true.
                return;
            }
        String costText = status == SearchStatus.FOUND
            ? "Total Cost: " + (Double.isInfinite(context.getCost()) ? "INF" : String.format("%.0f", context.getCost()))
            : "No path found.";
        String timeText = "Time: " + String.format("%.0f ms", context.getElapsedMs());
        String resetText = "Press R to reset.";

        graphics.setFont(style.headerFont);
        FontMetrics titleMetrics = graphics.getFontMetrics(style.headerFont);
        FontMetrics bodyMetrics = graphics.getFontMetrics(style.bodyFont);
        int titleWidth = titleMetrics.stringWidth(costText);
        int timeWidth = bodyMetrics.stringWidth(timeText);
        int resetWidth = bodyMetrics.stringWidth(resetText);

        Vector2 anchor = context.getAnchor();
        int centerX = (int) Math.round(anchor.x);
        int centerY = (int) Math.round(anchor.y);
        int boxWidth = Math.max(titleWidth, Math.max(timeWidth, resetWidth)) + 40;
        int boxHeight = style.line * 4;
        int boxTop = centerY - boxHeight / 2;
        graphics.setColor(style.hudSummaryColor);
        graphics.fillRect(centerX - boxWidth / 2, boxTop, boxWidth, boxHeight);
        int line1Y = boxTop + style.line;
        int line2Y = line1Y + style.line;
        int line3Y = line2Y + style.line;
        graphics.setColor(style.hudTextColor);
        graphics.drawString(costText, centerX - titleWidth / 2, line1Y);
        graphics.setFont(style.bodyFont);
        graphics.drawString(timeText, centerX - timeWidth / 2, line2Y);
        graphics.drawString(resetText, centerX - resetWidth / 2, line3Y);
    }

    // Update grid layer visibility flags for the grid renderer.
    public void setGridLayerVisibility(
        boolean showTerrain,
        boolean showGridLines,
        boolean showOpenClosed,
        boolean showParentPointers,
        boolean showScores,
        boolean showPath,
        boolean showCurrent,
        boolean showStartGoal)
    {
        gridRenderer.setLayerVisibility(
            showTerrain,
            showGridLines,
            showOpenClosed,
            showParentPointers,
            showScores,
            showPath,
            showCurrent,
            showStartGoal
        );
    }

    // Draw a generic instruction overlay with title + optional header + lines.
    public void drawInstructionOverlay(Graphics2D graphics, int width, int height, String title, String header, String[] lines)
    {
        // Check to see if graphics == null.
        if (graphics == null)
            {
            // Outcome: handle when graphics == null is true.
                return;
            }
        graphics.setColor(style.overlayFillColor);
        graphics.fillRect(0, 0, width, height);
        graphics.setColor(style.overlayTextColor);

        int x = style.instructX;
        int y = style.instructY;

        // Check to see if title != null && !title.isEmpty().
        if (title != null && !title.isEmpty())
            {
            // Outcome: handle when title != null && !title.isEmpty() is true.
                graphics.setFont(style.titleFont);
                graphics.drawString(title, x, y - style.line * 2);
            }
        // Check to see if header != null && !header.isEmpty().
        if (header != null && !header.isEmpty())
            {
            // Outcome: handle when header != null && !header.isEmpty() is true.
                graphics.setFont(style.headerFont);
                graphics.drawString(header, x, y - style.line);
            }

        // Check to see if lines == null.
        if (lines == null)
            {
            // Outcome: handle when lines == null is true.
                return;
            }
        graphics.setFont(style.bodyFont);
        int lineY = y;
        for (String line : lines)
            {
                // Check to see if line != null && !line.isEmpty().
                if (line != null && !line.isEmpty())
                    {
                    // Outcome: handle when line != null && !line.isEmpty() is true.
                        graphics.drawString(line, x, lineY);
                    }
                lineY += style.line;
            }
    }

    // Draw a row of sprites centered horizontally.
    public void drawSpriteRow(Graphics2D graphics, java.awt.image.BufferedImage[] sprites, int centerY, int maxSize)
    {
        // Check to see if graphics == null || sprites == null || sprites.length == 0.
        if (graphics == null || sprites == null || sprites.length == 0)
            {
            // Outcome: handle when graphics == null || sprites == null || sprites.length == 0 is true.
                return;
            }
        int size = Math.max(8, maxSize);
        int count = sprites.length;
        int totalWidth = count * size + (count - 1) * size / 4;
        int canvasWidth = GameConfig.WORLD_WIDTH;
        java.awt.Rectangle clip = graphics.getClipBounds();
        // Check to see if clip != null && clip.width > 0.
        if (clip != null && clip.width > 0)
            {
            // Outcome: handle when clip != null && clip.width > 0 is true.
                canvasWidth = clip.width;
            }
        int startX = (canvasWidth - totalWidth) / 2;
        int y = centerY - size / 2;

        for (int i = 0; i < count; i++)
            {
                java.awt.image.BufferedImage sprite = sprites[i];
                // Check to see if sprite != null.
                if (sprite != null)
                    {
                    // Outcome: handle when sprite != null is true.
                        graphics.drawImage(sprite, startX, y, size, size, null);
                    }
                startX += size + size / 4;
            }
    }
}

